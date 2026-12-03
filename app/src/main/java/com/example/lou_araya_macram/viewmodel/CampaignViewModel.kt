package com.example.lou_araya_macram.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.Factory
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.lou_araya_macram.data.repository.ComunicacionRepository
import com.example.lou_araya_macram.di.AppContainer
import com.example.lou_araya_macram.model.gestion.CollectionCampaign
import kotlinx.coroutines.launch

class CampaignViewModel(
    private val repository: ComunicacionRepository,
) : ViewModel() {
    val campaigns = mutableStateListOf<CollectionCampaign>()
    var isLoading by mutableStateOf(false)
        private set
    var errorMessage by mutableStateOf<String?>(null)
        private set

    init {
        refrescar()
    }

    fun refrescar() {
        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            repository.obtenerCampanas()
                .onSuccess { remotas ->
                    campaigns.clear()
                    campaigns.addAll(remotas)
                }
                .onFailure { error ->
                    campaigns.clear()
                    errorMessage = "No se pudieron cargar las campañas del backend: ${error.message ?: "sin conexión"}"
                }
            isLoading = false
        }
    }

    fun sincronizarCampana(campana: CollectionCampaign, existe: Boolean) {
        viewModelScope.launch {
            errorMessage = null
            repository.guardarCampana(campana, existe)
                .onFailure { error ->
                    errorMessage = "No se pudo guardar la campaña en el backend: ${error.message ?: "sin conexión"}"
                }
        }
    }

    companion object {
        fun factory(container: AppContainer): Factory = viewModelFactory {
            initializer { CampaignViewModel(container.comunicacionRepository) }
        }
    }
}
