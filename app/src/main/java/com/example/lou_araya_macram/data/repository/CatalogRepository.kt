package com.example.lou_araya_macram.data.repository

import com.example.lou_araya_macram.data.local.AppDatabase
import com.example.lou_araya_macram.data.local.FavoriteEntity
import com.example.lou_araya_macram.data.local.QrScanEntity
import com.example.lou_araya_macram.data.local.SampleCatalog
import com.example.lou_araya_macram.data.local.toDomain
import com.example.lou_araya_macram.data.local.toEntity
import com.example.lou_araya_macram.data.local.toQuoteEntity
import com.example.lou_araya_macram.data.remote.ApiService
import com.example.lou_araya_macram.data.remote.RetrofitInstance
import com.example.lou_araya_macram.data.remote.toProductoDto
import com.example.lou_araya_macram.data.remote.toProduct
import com.example.lou_araya_macram.data.remote.toQuoteEntity as solicitudAEntidad
import com.example.lou_araya_macram.data.remote.toSolicitudDto
import com.example.lou_araya_macram.model.gestion.CustomRequest
import com.example.lou_araya_macram.model.CodigoQrNoRelacionadoException
import com.example.lou_araya_macram.model.Product
import com.example.lou_araya_macram.model.ProductCategory
import com.example.lou_araya_macram.model.ProductQr
import com.example.lou_araya_macram.model.QuoteDraft
import com.example.lou_araya_macram.model.ScanOutcome
import java.util.Locale
import java.util.UUID
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class CatalogRepository(
    database: AppDatabase,
    private val apiLocal: ApiService,
    private val apiRemota: ApiService,
    private val usarLocal: () -> Boolean = { RetrofitInstance.usarLocal },
) {
    private val api: ApiService
        get() = if (usarLocal()) apiLocal else apiRemota

    private val productDao = database.productDao()
    private val favoriteDao = database.favoriteDao()
    private val qrScanDao = database.qrScanDao()
    private val quoteDao = database.quoteDao()
    private val seedMutex = Mutex()
    private var seeded = false

    private val productoRepository = ProductoRepository(
        api = api,
        local = object : AlmacenLocal {
            override suspend fun guardarProductos(productos: List<com.example.lou_araya_macram.data.remote.ProductoDto>) {
                productDao.insertAll(productos.map { it.toProduct().toEntity() })
            }

            override suspend fun guardarSolicitudes(solicitudes: List<com.example.lou_araya_macram.data.remote.SolicitudDto>) {
                solicitudes.forEach { dto ->
                    val existente = quoteDao.getById(dto.id)
                    val entity = dto.solicitudAEntidad(existente?.createdAt ?: System.currentTimeMillis())
                    if (existente == null) quoteDao.insert(entity) else quoteDao.update(entity)
                }
            }
        },
    )

    fun observeProducts(): Flow<List<Product>> = flow {
        ensureSeeded()
        emitAll(productDao.observeAll().map { products -> products.map { it.toDomain() } })
    }.flowOn(Dispatchers.IO)

    fun observeProduct(id: String): Flow<Product?> = flow {
        ensureSeeded()
        emitAll(productDao.observeById(id).map { product -> product?.toDomain() })
    }.flowOn(Dispatchers.IO)

    fun observeFavoriteIds(profileId: String): Flow<Set<String>> {
        return favoriteDao.observeIds(profileId).map { it.toSet() }
    }

    fun observeIsFavorite(profileId: String, productId: String): Flow<Boolean> {
        return favoriteDao.observeIsFavorite(profileId, productId)
    }

    fun observeFavorites(profileId: String): Flow<List<Product>> = flow {
        ensureSeeded()
        emitAll(favoriteDao.observeFavorites(profileId).map { products -> products.map { it.toDomain() } })
    }.flowOn(Dispatchers.IO)

    suspend fun getProduct(id: String): Product? {
        ensureSeeded()
        return productDao.getById(id)?.toDomain()
    }

    suspend fun updateProduct(product: Product): Result<Unit> {
        productDao.update(product.toEntity())
        return runCatching { api.updateProducto(product.id, product.toProductoDto()) }.map { }
    }

    suspend fun addProduct(product: Product): Result<Unit> {
        ensureSeeded()
        productDao.insert(product.toEntity())
        return runCatching { api.createProducto(product.toProductoDto()) }.map { }
    }

    suspend fun refrescarProductos() {
        ensureSeeded()
        productoRepository.refrescarProductos()
    }

    suspend fun refrescarSolicitudes() {
        productoRepository.refrescarSolicitudes()
    }

    suspend fun addFavorite(profileId: String, productId: String) {
        favoriteDao.insert(
            FavoriteEntity(
                profileId = profileId,
                productId = productId,
                savedAt = System.currentTimeMillis(),
            ),
        )
    }

    suspend fun removeFavorite(profileId: String, productId: String) {
        favoriteDao.delete(profileId, productId)
    }

    suspend fun toggleFavorite(profileId: String, productId: String) {
        if (productId in favoriteDao.findIds(profileId)) {
            removeFavorite(profileId, productId)
        } else {
            addFavorite(profileId, productId)
        }
    }

    suspend fun resolveCode(profileId: String, rawCode: String): ScanOutcome {
        ensureSeeded()
        val payload = try {
            ProductQr.parse(rawCode)
        } catch (error: CodigoQrNoRelacionadoException) {
            recordScan(profileId, rawCode.trim().take(180), null, false)
            return ScanOutcome.NotRelated(error.message ?: "Este código no corresponde a un producto de Lou Araya Macramé.")
        }
        if (payload.tipo == "coleccion") {
            val category = ProductCategory.entries.firstOrNull {
                it.name.equals(payload.categoria, ignoreCase = true) ||
                    it.qrCode.equals(payload.codigo, ignoreCase = true)
            }
            recordScan(profileId, payload.codigo.ifBlank { payload.categoria }, null, category != null)
            return if (category != null) {
                ScanOutcome.CollectionFound(category)
            } else {
                ScanOutcome.NotFound(payload.codigo.ifBlank { payload.categoria })
            }
        }
        val product = when {
            payload.codigo.isNotBlank() -> productDao.findByQr(payload.codigo)
            payload.id.isNotBlank() -> productDao.getById(payload.id)
            else -> null
        } ?: payload.id.takeIf { it.isNotBlank() }?.let { productDao.getById(it) }
        val found = product != null
        recordScan(profileId, payload.codigo.ifBlank { payload.id }, product?.id, found)
        return if (product != null) {
            ScanOutcome.ProductFound(product.id)
        } else {
            ScanOutcome.NotFound(payload.codigo.ifBlank { "sin código" })
        }
    }

    fun observeQuotes(profileId: String, includeAll: Boolean): Flow<List<com.example.lou_araya_macram.data.local.QuoteEntity>> {
        val source = if (includeAll) quoteDao.observeAll() else quoteDao.observeByProfile(profileId)
        return source.flowOn(Dispatchers.IO)
    }

    suspend fun saveRequest(profileId: String, clientName: String, request: CustomRequest): Result<Unit> {
        val existing = quoteDao.getById(request.id)
        val entity = if (existing == null) {
            request.copy(clientName = clientName.ifBlank { request.clientName })
                .toQuoteEntity(profileId, System.currentTimeMillis())
                .also { quoteDao.insert(it) }
        } else {
            request.toQuoteEntity(
                profileId = existing.profileId,
                createdAt = existing.createdAt,
            ).also { quoteDao.update(it) }
        }
        return runCatching {
            if (existing == null) api.createSolicitud(entity.toSolicitudDto())
            else api.updateSolicitud(entity.id, entity.toSolicitudDto())
        }.map { }
    }

    suspend fun submitQuote(draft: QuoteDraft): String {
        val localId = newQuoteId()
        val entity = draft.toEntity(localId, System.currentTimeMillis())
        quoteDao.insert(entity)
        runCatching { api.createSolicitud(entity.toSolicitudDto()) }
        return localId
    }

    private suspend fun recordScan(
        profileId: String,
        code: String,
        productId: String?,
        found: Boolean,
    ) {
        val existing = qrScanDao.find(profileId, code)
        val now = System.currentTimeMillis()
        if (existing == null) {
            qrScanDao.insert(
                QrScanEntity(
                    profileId = profileId,
                    code = code,
                    productId = productId,
                    found = found,
                    scannedAt = now,
                ),
            )
        } else {
            qrScanDao.updateStamp(existing.id, now, found, productId)
        }
    }

    private suspend fun ensureSeeded() {
        seedMutex.withLock {
            if (seeded) return
            if (productDao.count() == 0) {
                productDao.insertAll(SampleCatalog.products.map { it.toEntity() })
            }
            seeded = true
        }
    }

    private fun newQuoteId(): String {
        val suffix = UUID.randomUUID().toString().replace("-", "").take(6).uppercase(Locale.ROOT)
        return "LAM-COT-$suffix"
    }
}
