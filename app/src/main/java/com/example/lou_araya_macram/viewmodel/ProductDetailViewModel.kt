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
import com.example.lou_araya_macram.model.Product
import com.example.lou_araya_macram.model.UserRole
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class DetailUiState(
    val loading: Boolean = true,
    val product: Product? = null,
    val isFavorite: Boolean = false,
    val role: UserRole = UserRole.CLIENTE,
    val errorMessage: String? = null,
    val valorDolarClp: Double? = null,
)

class ProductDetailViewModel(
    private val repository: CatalogRepository,
    private val session: UserSession,
    savedStateHandle: SavedStateHandle,
    private val indicadorRepository: IndicadorRepository? = null,
) : ViewModel() {
    private val productId: String = savedStateHandle.get<String>("productId").orEmpty()
    private val loadingFlow = MutableStateFlow(true)
    private val errorFlow = MutableStateFlow<String?>(null)
    private val dolarFlow = MutableStateFlow<Double?>(null)

    private val metaFlow = combine(loadingFlow, errorFlow, dolarFlow) { loading, error, dolar ->
        Triple(loading, error, dolar)
    }

    val uiState: StateFlow<DetailUiState> = combine(
        repository.observeProduct(productId),
        repository.observeIsFavorite(session.activeProfileId(), productId),
        session.role,
        metaFlow,
    ) { product, isFavorite, role, (loading, error, dolar) ->
        DetailUiState(
            loading = loading,
            product = product,
            isFavorite = isFavorite,
            role = role,
            errorMessage = error,
            valorDolarClp = dolar,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DetailUiState())

    init {
        refrescar()
    }

    fun refrescar() {
        viewModelScope.launch {
            loadingFlow.value = true
            errorFlow.value = null
            try {
                if (productId.isNotBlank()) {
                    repository.getProduct(productId)
                }
                runCatching { repository.refrescarFavoritos(session.activeProfileId()) }
            } catch (e: Exception) {
                errorFlow.value = "No se pudo cargar la pieza desde el backend: ${e.message ?: "sin conexión"}"
            }
            loadingFlow.value = false
        }
        indicadorRepository?.let { repo ->
            viewModelScope.launch {
                dolarFlow.value = repo.obtenerValorDolarClp()
            }
        }
    }

    fun toggleFavorite() {
        if (session.role.value != UserRole.CLIENTE || productId.isBlank()) return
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
                ProductDetailViewModel(
                    repository = container.repository,
                    session = container.session,
                    savedStateHandle = createSavedStateHandle(),
                    indicadorRepository = container.indicadorRepository,
                )
            }
        }
    }
}
