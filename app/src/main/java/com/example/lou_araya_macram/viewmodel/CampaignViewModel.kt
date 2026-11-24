package com.example.lou_araya_macram.viewmodel

import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.Factory
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.lou_araya_macram.data.repository.ComunicacionRepository
import com.example.lou_araya_macram.di.AppContainer
import com.example.lou_araya_macram.model.gestion.CollectionCampaign
import com.example.lou_araya_macram.model.gestion.MockData
import kotlinx.coroutines.launch

class CampaignViewModel(
    private val repository: ComunicacionRepository? = null,
) : ViewModel() {
    val campaigns = mutableStateListOf<CollectionCampaign>().apply {
        addAll(MockData.sampleCampaigns)
    }

    init {
        refrescar()
    }

    fun refrescar() {
        val repo = repository ?: return
        viewModelScope.launch {
            repo.obtenerCampanas().onSuccess { remotas ->
                if (remotas.isNotEmpty()) {
                    campaigns.clear()
                    campaigns.addAll(remotas)
                }
            }
        }
    }

    fun sincronizarCampana(campana: CollectionCampaign, existe: Boolean) {
        val repo = repository ?: return
        viewModelScope.launch {
            repo.guardarCampana(campana, existe)
        }
    }

    companion object {
        fun factory(container: AppContainer): Factory = viewModelFactory {
            initializer { CampaignViewModel(container.comunicacionRepository) }
        }
    }
}
