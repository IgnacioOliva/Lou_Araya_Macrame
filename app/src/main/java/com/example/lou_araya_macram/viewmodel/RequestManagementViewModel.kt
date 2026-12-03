package com.example.lou_araya_macram.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.Factory
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.lou_araya_macram.data.local.toCustomRequest
import com.example.lou_araya_macram.data.repository.CatalogRepository
import com.example.lou_araya_macram.data.session.UserSession
import com.example.lou_araya_macram.di.AppContainer
import com.example.lou_araya_macram.model.UserRole
import com.example.lou_araya_macram.model.gestion.CustomRequest
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class RequestManagementViewModel(
    private val repository: CatalogRepository,
    private val session: UserSession,
) : ViewModel() {
    @OptIn(ExperimentalCoroutinesApi::class)
    val solicitudes: StateFlow<List<CustomRequest>> = session.role
        .flatMapLatest { role ->
            repository.observeQuotes(
                profileId = session.activeProfileId(),
                includeAll = role == UserRole.ADMINISTRADOR,
            )
        }
        .map { quotes -> quotes.map { it.toCustomRequest() } }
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
                repository.refrescarSolicitudes()
            } catch (e: Exception) {
                _error.value = "No se pudieron cargar las solicitudes del backend: ${e.message ?: "sin conexión"}"
            }
        }
    }

    fun crear(request: CustomRequest) {
        viewModelScope.launch {
            _error.value = null
            val result = repository.saveRequest(
                profileId = session.activeProfileId(),
                clientName = session.userName,
                request = request.copy(
                    clientName = session.userName,
                    clientAlias = session.activeProfileId(),
                ),
            )
            _error.value = result.exceptionOrNull()?.let {
                "No se pudo crear la solicitud en el backend: ${it.message ?: "sin conexión"}"
            }
        }
    }

    fun actualizar(request: CustomRequest) {
        viewModelScope.launch {
            _error.value = null
            val result = repository.saveRequest(
                profileId = session.activeProfileId(),
                clientName = request.clientName,
                request = request,
            )
            _error.value = result.exceptionOrNull()?.let {
                "No se pudo actualizar la solicitud en el backend: ${it.message ?: "sin conexión"}"
            }
        }
    }

    companion object {
        fun factory(container: AppContainer): Factory = viewModelFactory {
            initializer {
                RequestManagementViewModel(
                    repository = container.repository,
                    session = container.session,
                )
            }
        }
    }
}
