package com.example.lou_araya_macram.data.repository

import com.example.lou_araya_macram.data.local.QuoteEntity
import com.example.lou_araya_macram.data.local.toEntity
import com.example.lou_araya_macram.data.local.toQuoteEntity
import com.example.lou_araya_macram.data.remote.ApiService
import com.example.lou_araya_macram.data.remote.EventoMapaDto
import com.example.lou_araya_macram.data.remote.RetrofitInstance
import com.example.lou_araya_macram.data.remote.toProduct
import com.example.lou_araya_macram.data.remote.toProductoDto
import com.example.lou_araya_macram.data.remote.toQuoteEntity as solicitudAEntidad
import com.example.lou_araya_macram.data.remote.toSolicitudDto
import com.example.lou_araya_macram.model.CodigoQrNoRelacionadoException
import com.example.lou_araya_macram.model.Product
import com.example.lou_araya_macram.model.ProductCategory
import com.example.lou_araya_macram.model.ProductQr
import com.example.lou_araya_macram.model.QuoteDraft
import com.example.lou_araya_macram.model.ScanOutcome
import com.example.lou_araya_macram.model.gestion.CustomRequest
import java.util.Locale
import java.util.UUID
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import retrofit2.HttpException

/**
 * Repositorio 100% conectado al backend (API Gateway + microservicios).
 * No utiliza semillas locales ni respaldo en SQLite local: si el backend se desconecta,
 * las operaciones fallan y la interfaz informa el error de conexión.
 */
class CatalogRepository(
    private val apiLocal: ApiService = RetrofitInstance.apiLocal,
    private val apiRemota: ApiService = RetrofitInstance.apiRemota,
    private val usarLocal: () -> Boolean = { RetrofitInstance.usarLocal },
) {
    private val api: ApiService
        get() = if (usarLocal()) apiLocal else apiRemota

    private val productosState = MutableStateFlow<List<Product>>(emptyList())
    private val favoritosState = MutableStateFlow<Map<String, Set<String>>>(emptyMap())
    private val solicitudesState = MutableStateFlow<List<QuoteEntity>>(emptyList())

    fun observeProducts(): Flow<List<Product>> = productosState

    fun observeProduct(id: String): Flow<Product?> =
        productosState.map { list -> list.firstOrNull { it.id == id } }

    fun observeFavoriteIds(profileId: String): Flow<Set<String>> =
        favoritosState.map { mapa -> mapa[profileId.lowercase()].orEmpty() }

    fun observeIsFavorite(profileId: String, productId: String): Flow<Boolean> =
        observeFavoriteIds(profileId).map { ids -> productId in ids }

    fun observeFavorites(profileId: String): Flow<List<Product>> =
        combine(productosState, observeFavoriteIds(profileId)) { products, favIds ->
            products.filter { it.id in favIds }
        }

    suspend fun getProduct(id: String): Product? {
        return try {
            val product = api.getProducto(id).toProduct()
            upsertLocalInMemory(product)
            product
        } catch (http: HttpException) {
            if (http.code() == 404) null else throw http
        }
    }

    suspend fun refrescarProductos(): List<Product> {
        return try {
            val remotos = api.getProductos().map { it.toProduct() }
            productosState.value = remotos
            remotos
        } catch (e: Exception) {
            productosState.value = emptyList()
            throw e
        }
    }

    suspend fun addProduct(product: Product): Result<Unit> = runCatching {
        val creado = api.createProducto(product.toProductoDto()).toProduct()
        upsertLocalInMemory(creado)
    }

    suspend fun updateProduct(product: Product): Result<Unit> = runCatching {
        val actualizado = api.updateProducto(product.id, product.toProductoDto()).toProduct()
        upsertLocalInMemory(actualizado)
    }

    suspend fun deleteProduct(id: String): Result<Unit> = runCatching {
        val response = api.deleteProducto(id)
        if (!response.isSuccessful) error("Error HTTP ${response.code()} al eliminar producto")
        productosState.update { list -> list.filterNot { it.id == id } }
    }

    suspend fun refrescarFavoritos(profileId: String): Set<String> {
        val key = profileId.lowercase()
        return try {
            val ids = api.getFavoritos(profileId).toSet()
            favoritosState.update { it + (key to ids) }
            ids
        } catch (e: Exception) {
            favoritosState.update { it + (key to emptySet()) }
            throw e
        }
    }

    suspend fun addFavorite(profileId: String, productId: String) {
        api.addFavorito(profileId, productId)
        val key = profileId.lowercase()
        favoritosState.update { mapa ->
            val current = mapa[key].orEmpty()
            mapa + (key to (current + productId))
        }
    }

    suspend fun removeFavorite(profileId: String, productId: String) {
        api.removeFavorito(profileId, productId)
        val key = profileId.lowercase()
        favoritosState.update { mapa ->
            val current = mapa[key].orEmpty()
            mapa + (key to (current - productId))
        }
    }

    suspend fun toggleFavorite(profileId: String, productId: String) {
        val key = profileId.lowercase()
        val actuales = favoritosState.value[key].orEmpty()
        if (productId in actuales) {
            removeFavorite(profileId, productId)
        } else {
            addFavorite(profileId, productId)
        }
    }

    suspend fun resolveCode(profileId: String, rawCode: String): ScanOutcome {
        val payload = try {
            ProductQr.parse(rawCode)
        } catch (error: CodigoQrNoRelacionadoException) {
            return ScanOutcome.NotRelated(
                error.message ?: "Este código no corresponde a un producto de Lou Araya Macramé.",
            )
        }
        if (payload.tipo == "coleccion") {
            val category = ProductCategory.entries.firstOrNull {
                it.name.equals(payload.categoria, ignoreCase = true) ||
                    it.qrCode.equals(payload.codigo, ignoreCase = true)
            }
            return if (category != null) {
                ScanOutcome.CollectionFound(category)
            } else {
                ScanOutcome.NotFound(payload.codigo.ifBlank { payload.categoria })
            }
        }
        val product = try {
            when {
                payload.codigo.isNotBlank() -> api.getProductoPorQr(payload.codigo).toProduct()
                payload.id.isNotBlank() -> api.getProducto(payload.id).toProduct()
                else -> null
            }
        } catch (http: HttpException) {
            if (http.code() == 404) null
            else return ScanOutcome.NotFound("Error del servidor (HTTP ${http.code()})")
        } catch (_: Exception) {
            return ScanOutcome.NotFound("Sin conexión con el servidor")
        }
        return if (product != null) {
            upsertLocalInMemory(product)
            ScanOutcome.ProductFound(product.id)
        } else {
            ScanOutcome.NotFound(payload.codigo.ifBlank { payload.id.ifBlank { "sin código" } })
        }
    }

    fun observeQuotes(profileId: String, includeAll: Boolean): Flow<List<QuoteEntity>> =
        solicitudesState.map { list ->
            if (includeAll) list else list.filter { it.profileId.equals(profileId, ignoreCase = true) }
        }

    suspend fun refrescarSolicitudes(): List<QuoteEntity> {
        return try {
            val now = System.currentTimeMillis()
            val remotos = api.getSolicitudes().mapIndexed { idx, dto ->
                dto.solicitudAEntidad(now - idx)
            }
            solicitudesState.value = remotos
            remotos
        } catch (e: Exception) {
            solicitudesState.value = emptyList()
            throw e
        }
    }

    suspend fun saveRequest(profileId: String, clientName: String, request: CustomRequest): Result<Unit> =
        runCatching {
            val existing = solicitudesState.value.firstOrNull { it.id == request.id }
            val entity = if (existing == null) {
                request.copy(clientName = clientName.ifBlank { request.clientName })
                    .toQuoteEntity(profileId, System.currentTimeMillis())
            } else {
                request.toQuoteEntity(
                    profileId = existing.profileId,
                    createdAt = existing.createdAt,
                )
            }
            val savedDto = if (existing == null) {
                api.createSolicitud(entity.toSolicitudDto())
            } else {
                api.updateSolicitud(entity.id, entity.toSolicitudDto())
            }
            val savedEntity = savedDto.solicitudAEntidad(entity.createdAt)
            solicitudesState.update { list ->
                val without = list.filterNot { it.id == savedEntity.id }
                listOf(savedEntity) + without
            }
        }

    suspend fun submitQuote(draft: QuoteDraft): String {
        val localId = newQuoteId()
        val entity = draft.toEntity(localId, System.currentTimeMillis())
        val created = api.createSolicitud(entity.toSolicitudDto())
        val savedEntity = created.solicitudAEntidad(entity.createdAt)
        solicitudesState.update { list -> listOf(savedEntity) + list.filterNot { it.id == savedEntity.id } }
        return created.id
    }

    suspend fun obtenerEventos(): List<EventoMapaDto> = api.getEventos()

    private fun upsertLocalInMemory(product: Product) {
        productosState.update { list ->
            val idx = list.indexOfFirst { it.id == product.id }
            if (idx >= 0) {
                list.toMutableList().apply { set(idx, product) }
            } else {
                list + product
            }
        }
    }

    private fun newQuoteId(): String {
        val suffix = UUID.randomUUID().toString().replace("-", "").take(6).uppercase(Locale.ROOT)
        return "LAM-COT-$suffix"
    }
}
