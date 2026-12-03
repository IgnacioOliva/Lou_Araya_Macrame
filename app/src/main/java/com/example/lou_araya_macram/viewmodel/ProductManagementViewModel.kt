package com.example.lou_araya_macram.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.Factory
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.lou_araya_macram.data.repository.CatalogRepository
import com.example.lou_araya_macram.data.toCatalogProduct
import com.example.lou_araya_macram.di.AppContainer
import com.example.lou_araya_macram.model.Product
import com.example.lou_araya_macram.model.gestion.Product as GestionProduct
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ProductManagementViewModel(
    private val repository: CatalogRepository,
) : ViewModel() {
    val productos: StateFlow<List<Product>> = repository.observeProducts()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _error = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _error.asStateFlow()

    init {
        refrescar()
    }

    fun refrescar() {
        viewModelScope.launch {
            _error.value = null
            try {
                repository.refrescarProductos()
            } catch (e: Exception) {
                _error.value = "No se pudo cargar el catálogo del backend: ${e.message ?: "sin conexión"}"
            }
        }
    }

    fun guardar(saved: GestionProduct) {
        viewModelScope.launch {
            val existing = productos.value.find { it.id == saved.id }
            val catalogo = saved.toCatalogProduct(existing)
            val resultado = if (existing == null) {
                repository.addProduct(catalogo)
            } else {
                repository.updateProduct(catalogo)
            }
            _error.value = resultado.exceptionOrNull()?.let { error ->
                "No se pudo publicar el producto: ${error.message ?: "error desconocido"}"
            }
        }
    }

    fun cambiarEstado(updated: GestionProduct) {
        viewModelScope.launch {
            val existing = productos.value.find { it.id == updated.id } ?: return@launch
            val resultado = repository.updateProduct(updated.toCatalogProduct(existing))
            _error.value = resultado.exceptionOrNull()?.let { error ->
                "No se pudo actualizar el estado: ${error.message ?: "error desconocido"}"
            }
        }
    }

    companion object {
        fun factory(container: AppContainer): Factory = viewModelFactory {
            initializer { ProductManagementViewModel(container.repository) }
        }
    }
}
