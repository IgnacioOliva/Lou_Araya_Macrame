package com.example.lou_araya_macram.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.Factory
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.lou_araya_macram.data.repository.CatalogRepository
import com.example.lou_araya_macram.data.session.UserSession
import com.example.lou_araya_macram.di.AppContainer
import com.example.lou_araya_macram.model.Product
import com.example.lou_araya_macram.model.UserRole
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
)

class ProductDetailViewModel(
    private val repository: CatalogRepository,
    private val session: UserSession,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {
    private val productId: String = savedStateHandle.get<String>("productId").orEmpty()

    val uiState: StateFlow<DetailUiState> = combine(
        repository.observeProduct(productId),
        repository.observeIsFavorite(session.activeProfileId(), productId),
        session.role,
    ) { product, isFavorite, role ->
        DetailUiState(
            loading = false,
            product = product,
            isFavorite = isFavorite,
            role = role,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DetailUiState())

    fun toggleFavorite() {
        if (session.role.value != UserRole.CLIENTE || productId.isBlank()) return
        viewModelScope.launch {
            repository.toggleFavorite(session.activeProfileId(), productId)
        }
    }

    companion object {
        fun factory(container: AppContainer): Factory = viewModelFactory {
            initializer {
                ProductDetailViewModel(
                    repository = container.repository,
                    session = container.session,
                    savedStateHandle = createSavedStateHandle(),
                )
            }
        }
    }
}
