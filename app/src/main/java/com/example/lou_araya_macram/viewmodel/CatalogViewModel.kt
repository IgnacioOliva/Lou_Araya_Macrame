package com.example.lou_araya_macram.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.Factory
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.lou_araya_macram.data.repository.CatalogRepository
import com.example.lou_araya_macram.data.session.UserSession
import com.example.lou_araya_macram.di.AppContainer
import com.example.lou_araya_macram.model.Availability
import com.example.lou_araya_macram.model.Product
import com.example.lou_araya_macram.model.ProductCategory
import com.example.lou_araya_macram.model.UserRole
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
)

class CatalogViewModel(
    private val repository: CatalogRepository,
    private val session: UserSession,
    private val savedStateHandle: SavedStateHandle,
) : ViewModel() {
    private val queryFlow = savedStateHandle.getStateFlow("query", "")
    private val categoryFlow = savedStateHandle.getStateFlow("categoryFilter", "")

    val uiState: StateFlow<CatalogUiState> = combine(
        repository.observeProducts(),
        repository.observeFavoriteIds(session.activeProfileId()),
        session.role,
        queryFlow,
        categoryFlow,
    ) { products, favoriteIds, role, query, categoryName ->
        val category = categoryName.toCategory()
        CatalogUiState(
            loading = false,
            products = products.filter { product ->
                val visible = role == UserRole.ADMINISTRADOR ||
                    product.availability != Availability.INACTIVO
                val matchesCategory = category == null || product.category == category
                val text = query.trim()
                val matchesQuery = text.isEmpty() ||
                    product.name.contains(text, ignoreCase = true) ||
                    product.materials.contains(text, ignoreCase = true) ||
                    product.category.label.contains(text, ignoreCase = true) ||
                    product.collectionName.contains(text, ignoreCase = true)
                matchesCategory && matchesQuery && visible
            },
            favoriteIds = favoriteIds,
            role = role,
            query = query,
            category = category,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), CatalogUiState())

    fun onQueryChange(value: String) {
        savedStateHandle["query"] = value
    }

    fun selectCategory(category: ProductCategory?) {
        savedStateHandle["categoryFilter"] = category?.name.orEmpty()
    }

    fun toggleFavorite(productId: String) {
        if (session.role.value != UserRole.CLIENTE) return
        viewModelScope.launch {
            repository.toggleFavorite(session.activeProfileId(), productId)
        }
    }

    companion object {
        fun factory(container: AppContainer): Factory = viewModelFactory {
            initializer {
                CatalogViewModel(
                    repository = container.repository,
                    session = container.session,
                    savedStateHandle = createSavedStateHandle(),
                )
            }
        }
    }
}

private fun String.toCategory(): ProductCategory? {
    if (isBlank()) return null
    return ProductCategory.entries.firstOrNull { it.name == this }
}
