package com.example.lou_araya_macram.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.Factory
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.lou_araya_macram.data.repository.CatalogRepository
import com.example.lou_araya_macram.data.session.UserSession
import com.example.lou_araya_macram.di.AppContainer
import com.example.lou_araya_macram.model.Availability
import com.example.lou_araya_macram.model.Product
import com.example.lou_araya_macram.model.UserRole
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class HomeUiState(
    val isLoading: Boolean = false,
    val products: List<Product> = emptyList(),
    val errorMessage: String? = null,
)

class HomeViewModel(
    productos: Flow<List<Product>>,
    rol: StateFlow<UserRole>,
    private val sincronizar: suspend () -> Unit,
) : ViewModel() {
    private val cargando = MutableStateFlow(false)
    private val error = MutableStateFlow<String?>(null)

    val uiState: StateFlow<HomeUiState> = combine(productos, rol, cargando, error) { lista, role, loading, mensaje ->
        HomeUiState(
            isLoading = loading,
            products = lista.filter { role == UserRole.ADMINISTRADOR || it.availability != Availability.INACTIVO },
            errorMessage = mensaje,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HomeUiState(isLoading = true))

    init {
        refrescar()
    }

    fun refrescar() {
        viewModelScope.launch {
            cargando.value = true
            error.value = null
            try {
                sincronizar()
            } catch (e: Exception) {
                error.value = "No se pudieron cargar los productos: ${e.message ?: "error desconocido"}"
            }
            cargando.value = false
        }
    }

    companion object {
        fun factory(container: AppContainer): Factory = viewModelFactory {
            initializer {
                val repository = container.repository
                val session = container.session
                HomeViewModel(
                    productos = repository.observeProducts(),
                    rol = session.role,
                    sincronizar = { repository.refrescarProductos() },
                )
            }
        }
    }
}
