package com.example.lou_araya_macram.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.Factory
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.lou_araya_macram.data.repository.CatalogRepository
import com.example.lou_araya_macram.data.session.UserSession
import com.example.lou_araya_macram.di.AppContainer
import com.example.lou_araya_macram.model.Product
import com.example.lou_araya_macram.model.UserRole
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class FavoritesUiState(
    val loading: Boolean = true,
    val role: UserRole = UserRole.CLIENTE,
    val products: List<Product> = emptyList(),
    val errorMessage: String? = null,
)

class FavoritesViewModel(
    private val repository: CatalogRepository,
    private val session: UserSession,
) : ViewModel() {
    private val loadingFlow = MutableStateFlow(true)
    private val errorFlow = MutableStateFlow<String?>(null)

    val uiState: StateFlow<FavoritesUiState> = combine(
        session.role,
        repository.observeFavorites(session.activeProfileId()),
        loadingFlow,
        errorFlow,
    ) { role, products, loading, error ->
        FavoritesUiState(loading = loading, role = role, products = products, errorMessage = error)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), FavoritesUiState())

    init {
        refrescar()
    }

    fun refrescar() {
        viewModelScope.launch {
            loadingFlow.value = true
            errorFlow.value = null
            try {
                repository.refrescarProductos()
                repository.refrescarFavoritos(session.activeProfileId())
            } catch (e: Exception) {
                errorFlow.value = "No se pudieron cargar favoritos desde el backend: ${e.message ?: "sin conexión"}"
            }
            loadingFlow.value = false
        }
    }

    fun remove(productId: String) {
        viewModelScope.launch {
            try {
                repository.removeFavorite(session.activeProfileId(), productId)
            } catch (e: Exception) {
                errorFlow.value = "No se pudo quitar de favoritos: ${e.message ?: "sin conexión"}"
            }
        }
    }

    fun restore(productId: String) {
        viewModelScope.launch {
            try {
                repository.addFavorite(session.activeProfileId(), productId)
            } catch (e: Exception) {
                errorFlow.value = "No se pudo restaurar en favoritos: ${e.message ?: "sin conexión"}"
            }
        }
    }

    companion object {
        fun factory(container: AppContainer): Factory = viewModelFactory {
            initializer {
                FavoritesViewModel(
                    repository = container.repository,
                    session = container.session,
                )
            }
        }
    }
}
