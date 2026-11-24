package com.example.lou_araya_macram.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.lou_araya_macram.data.remote.ProductoDto
import com.example.lou_araya_macram.data.repository.ProductoRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ProductoUiState(
    val isLoading: Boolean = false,
    val productos: List<ProductoDto> = emptyList(),
    val errorMessage: String? = null,
)

class ProductoViewModel(
    private val repository: ProductoRepository,
) : ViewModel() {
    private val _uiState = MutableStateFlow(ProductoUiState())
    val uiState: StateFlow<ProductoUiState> = _uiState.asStateFlow()

    init {
        fetchProductos()
    }

    fun fetchProductos() {
        viewModelScope.launch {
            _uiState.value = ProductoUiState(isLoading = true)
            try {
                val productos = repository.refrescarProductos()
                _uiState.value = ProductoUiState(productos = productos)
            } catch (e: Exception) {
                _uiState.value = ProductoUiState(
                    errorMessage = "No se pudieron cargar los productos: ${e.message ?: "error desconocido"}",
                )
            }
        }
    }
}
