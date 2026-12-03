package com.example.lou_araya_macram.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.Factory
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.lou_araya_macram.data.repository.CatalogRepository
import com.example.lou_araya_macram.data.repository.IndicadorRepository
import com.example.lou_araya_macram.data.session.UserSession
import com.example.lou_araya_macram.di.AppContainer
import com.example.lou_araya_macram.model.Availability
import com.example.lou_araya_macram.model.Product
import com.example.lou_araya_macram.model.ProductCategory
import com.example.lou_araya_macram.model.UserRole
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class CatalogUiState(
    val loading: Boolean = true,
    val products: List<Product> = emptyList(),
    val favoriteIds: Set<String> = emptySet(),
    val role: UserRole = UserRole.CLIENTE,
    val query: String = "",
    val category: ProductCategory? = null,
    val errorMessage: String? = null,
    val valorDolarClp: Double? = null,
)

class CatalogViewModel(
    private val repository: CatalogRepository,
    private val session: UserSession,
    private val savedStateHandle: SavedStateHandle,
    private val indicadorRepository: IndicadorRepository? = null,
) : ViewModel() {
    private val queryFlow = savedStateHandle.getStateFlow("query", "")
    private val categoryFlow = savedStateHandle.getStateFlow("categoryFilter", "")
    private val loadingFlow = MutableStateFlow(true)
    private val errorFlow = MutableStateFlow<String?>(null)
    private val dolarFlow = MutableStateFlow<Double?>(null)

    private val filtrosFlow = combine(queryFlow, categoryFlow, loadingFlow, errorFlow, dolarFlow) {
        query, categoryName, loading, error, dolar ->
        CatalogMeta(query, categoryName, loading, error, dolar)
    }

    val uiState: StateFlow<CatalogUiState> = combine(
        repository.observeProducts(),
        repository.observeFavoriteIds(session.activeProfileId()),
        session.role,
        filtrosFlow,
    ) { products, favoriteIds, role, meta ->
        val category = meta.categoryName.toCategory()
        CatalogUiState(
            loading = meta.loading,
            products = products.filter { product ->
                val visible = role == UserRole.ADMINISTRADOR ||
                    product.availability != Availability.INACTIVO
                val matchesCategory = category == null || product.category == category
                val text = meta.query.trim()
                val matchesQuery = text.isEmpty() ||
                    product.name.contains(text, ignoreCase = true) ||
                    product.materials.contains(text, ignoreCase = true) ||
                    product.category.label.contains(text, ignoreCase = true) ||
                    product.collectionName.contains(text, ignoreCase = true)
                matchesCategory && matchesQuery && visible
            },
            favoriteIds = favoriteIds,
            role = role,
            query = meta.query,
            category = category,
            errorMessage = meta.errorMessage,
            valorDolarClp = meta.valorDolarClp,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), CatalogUiState())

    init {
        refrescar()
    }

    fun refrescar() {
        viewModelScope.launch {
            loadingFlow.value = true
            errorFlow.value = null
            try {
                repository.refrescarProductos()
                runCatching { repository.refrescarFavoritos(session.activeProfileId()) }
            } catch (e: Exception) {
                errorFlow.value = "No se pudo cargar el catálogo desde el backend: ${e.message ?: "sin conexión"}"
            }
            loadingFlow.value = false
        }
        indicadorRepository?.let { repo ->
            viewModelScope.launch {
                dolarFlow.value = repo.obtenerValorDolarClp()
            }
        }
    }

    fun onQueryChange(value: String) {
        savedStateHandle["query"] = value
    }

    fun selectCategory(category: ProductCategory?) {
        savedStateHandle["categoryFilter"] = category?.name.orEmpty()
    }

    fun toggleFavorite(productId: String) {
        if (session.role.value != UserRole.CLIENTE) return
        viewModelScope.launch {
            try {
                repository.toggleFavorite(session.activeProfileId(), productId)
            } catch (e: Exception) {
                errorFlow.value = "No se pudo actualizar favoritos: ${e.message ?: "sin conexión"}"
            }
        }
    }

    companion object {
        fun factory(container: AppContainer): Factory = viewModelFactory {
            initializer {
                CatalogViewModel(
                    repository = container.repository,
                    session = container.session,
                    savedStateHandle = createSavedStateHandle(),
                    indicadorRepository = container.indicadorRepository,
                )
            }
        }
    }
}

private data class CatalogMeta(
    val query: String,
    val categoryName: String,
    val loading: Boolean,
    val errorMessage: String?,
    val valorDolarClp: Double?,
)

private fun String.toCategory(): ProductCategory? {
    if (isBlank()) return null
    return ProductCategory.entries.firstOrNull { it.name == this }
}
