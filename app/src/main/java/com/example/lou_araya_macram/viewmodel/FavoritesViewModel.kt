package com.example.lou_araya_macram.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.Factory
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

data class FavoritesUiState(
    val loading: Boolean = true,
    val role: UserRole = UserRole.CLIENTE,
    val products: List<Product> = emptyList(),
)

class FavoritesViewModel(
    private val repository: CatalogRepository,
    private val session: UserSession,
) : ViewModel() {
    val uiState: StateFlow<FavoritesUiState> = combine(
        session.role,
        repository.observeFavorites(session.activeProfileId()),
    ) { role, products ->
        FavoritesUiState(loading = false, role = role, products = products)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), FavoritesUiState())

    fun remove(productId: String) {
        viewModelScope.launch {
            repository.removeFavorite(session.activeProfileId(), productId)
        }
    }

    fun restore(productId: String) {
        viewModelScope.launch {
            repository.addFavorite(session.activeProfileId(), productId)
        }
    }

    companion object {
        fun factory(container: AppContainer): Factory = viewModelFactory {
            initializer {
                FavoritesViewModel(
                    repository = container.repository,
                    session = container.session,
                )
            }
        }
    }
}
