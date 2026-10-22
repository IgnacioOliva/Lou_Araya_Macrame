package com.example.lou_araya_macram.data.repository

import com.example.lou_araya_macram.data.local.AppDatabase
import com.example.lou_araya_macram.data.local.FavoriteEntity
import com.example.lou_araya_macram.data.local.QrScanEntity
import com.example.lou_araya_macram.data.local.SampleCatalog
import com.example.lou_araya_macram.data.local.toDomain
import com.example.lou_araya_macram.data.local.toEntity
import com.example.lou_araya_macram.data.remote.QuoteApi
import com.example.lou_araya_macram.data.remote.toPayload
import com.example.lou_araya_macram.domain.Product
import com.example.lou_araya_macram.domain.ProductCategory
import com.example.lou_araya_macram.domain.QuoteDraft
import com.example.lou_araya_macram.domain.ScanOutcome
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
    private val quoteApi: QuoteApi?,
) {
    private val productDao = database.productDao()
    private val favoriteDao = database.favoriteDao()
    private val qrScanDao = database.qrScanDao()
    private val quoteDao = database.quoteDao()
    private val seedMutex = Mutex()
    private var seeded = false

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

    suspend fun updateProduct(product: Product) {
        productDao.update(product.toEntity())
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
        val code = rawCode.trim().uppercase(Locale.ROOT)
        if (code.isEmpty()) return ScanOutcome.NotFound("")
        val product = productDao.findByQr(code)
        val category = ProductCategory.entries.firstOrNull { it.qrCode.equals(code, ignoreCase = true) }
        val found = product != null || category != null
        recordScan(profileId, code, product?.id, found)
        return when {
            product != null -> ScanOutcome.ProductFound(product.id)
            category != null -> ScanOutcome.CollectionFound(category)
            else -> ScanOutcome.NotFound(code)
        }
    }

    suspend fun submitQuote(draft: QuoteDraft): String {
        val localId = newQuoteId()
        quoteDao.insert(draft.toEntity(localId, System.currentTimeMillis()))
        val api = quoteApi ?: return localId
        val remoteId = runCatching { api.crear(draft.toPayload(localId)).id }.getOrNull()
        if (remoteId != null && remoteId != localId) {
            quoteDao.updateId(localId, remoteId)
            return remoteId
        }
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
