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
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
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

    fun crear(request: CustomRequest) {
        viewModelScope.launch {
            repository.saveRequest(
                profileId = session.activeProfileId(),
                clientName = session.userName,
                request = request.copy(
                    clientName = session.userName,
                    clientAlias = session.activeProfileId(),
                ),
            )
        }
    }

    fun actualizar(request: CustomRequest) {
        viewModelScope.launch {
            repository.saveRequest(
                profileId = session.activeProfileId(),
                clientName = request.clientName,
                request = request,
            )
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
