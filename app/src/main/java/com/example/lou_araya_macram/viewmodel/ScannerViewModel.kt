package com.example.lou_araya_macram.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.Factory
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.lou_araya_macram.data.repository.CatalogRepository
import com.example.lou_araya_macram.data.session.UserSession
import com.example.lou_araya_macram.di.AppContainer
import com.example.lou_araya_macram.model.ProductCategory
import com.example.lou_araya_macram.model.ScanOutcome
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ScannerUiState(
    val message: String? = null,
)

sealed interface ScanNavigation {
    data class Product(val productId: String) : ScanNavigation

    data class Collection(val category: ProductCategory) : ScanNavigation
}

class ScannerViewModel(
    private val repository: CatalogRepository,
    private val session: UserSession,
) : ViewModel() {
    private var lastHandled: String? = null
    private val navigation = Channel<ScanNavigation>(Channel.BUFFERED)
    private val _uiState = MutableStateFlow(ScannerUiState())
    val uiState: StateFlow<ScannerUiState> = _uiState.asStateFlow()
    val navigationEvents = navigation.receiveAsFlow()

    fun onCode(raw: String) {
        val code = raw.trim()
        if (code.isEmpty() || code.equals(lastHandled, ignoreCase = true)) return
        lastHandled = code
        viewModelScope.launch {
            when (val outcome = repository.resolveCode(session.activeProfileId(), code)) {
                is ScanOutcome.ProductFound -> {
                    _uiState.update { it.copy(message = null) }
                    navigation.trySend(ScanNavigation.Product(outcome.productId))
                }
                is ScanOutcome.CollectionFound -> {
                    _uiState.update { it.copy(message = null) }
                    navigation.trySend(ScanNavigation.Collection(outcome.category))
                }
                is ScanOutcome.NotFound -> _uiState.update {
                    it.copy(
                        message = "No encontramos la pieza «${outcome.code}» en el catálogo.",
                    )
                }
                is ScanOutcome.NotRelated -> _uiState.update {
                    it.copy(message = outcome.message)
                }
            }
        }
    }

    fun reset() {
        lastHandled = null
        _uiState.update { ScannerUiState() }
    }

    companion object {
        fun factory(container: AppContainer): Factory = viewModelFactory {
            initializer {
                ScannerViewModel(
                    repository = container.repository,
                    session = container.session,
                )
            }
        }
    }
}
