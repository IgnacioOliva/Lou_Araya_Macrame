package com.example.lou_araya_macram.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.Factory
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.lou_araya_macram.data.repository.CatalogRepository
import com.example.lou_araya_macram.di.AppContainer
import com.example.lou_araya_macram.view.map.EventoMapa
import com.example.lou_araya_macram.view.map.toEventoMapa
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class MapUiState(
    val isLoading: Boolean = false,
    val eventos: List<EventoMapa> = emptyList(),
    val errorMessage: String? = null,
)

class MapViewModel(
    private val repository: CatalogRepository,
) : ViewModel() {
    private val _uiState = MutableStateFlow(MapUiState(isLoading = true))
    val uiState: StateFlow<MapUiState> = _uiState.asStateFlow()

    init {
        refrescar()
    }

    fun refrescar() {
        viewModelScope.launch {
            _uiState.value = MapUiState(isLoading = true)
            try {
                val eventos = repository.obtenerEventos().map { it.toEventoMapa() }
                _uiState.value = MapUiState(isLoading = false, eventos = eventos)
            } catch (e: Exception) {
                _uiState.value = MapUiState(
                    isLoading = false,
                    eventos = emptyList(),
                    errorMessage = "No se pudieron cargar los eventos del backend: ${e.message ?: "sin conexión"}",
                )
            }
        }
    }

    companion object {
        fun factory(container: AppContainer): Factory = viewModelFactory {
            initializer { MapViewModel(container.repository) }
        }
    }
}
