package com.example.lou_araya_macram.viewmodel

import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.Factory
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.lou_araya_macram.data.repository.ComunicacionRepository
import com.example.lou_araya_macram.di.AppContainer
import com.example.lou_araya_macram.model.gestion.MockData
import com.example.lou_araya_macram.model.gestion.NotificationItem
import com.example.lou_araya_macram.model.gestion.NotificationType
import com.example.lou_araya_macram.model.gestion.UserRole
import kotlinx.coroutines.launch

class NotificationViewModel(
    private val repository: ComunicacionRepository? = null,
) : ViewModel() {
    val notifications = mutableStateListOf<NotificationItem>().apply {
        addAll(MockData.sampleNotifications)
    }

    init {
        refrescar()
    }

    fun refrescar() {
        val repo = repository ?: return
        viewModelScope.launch {
            repo.obtenerNotificaciones().onSuccess { remotas ->
                if (remotas.isNotEmpty()) {
                    notifications.clear()
                    notifications.addAll(remotas)
                }
            }
        }
    }

    fun publicarPromocion(titulo: String, mensaje: String) {
        val item = NotificationItem(
            id = "NOT-${System.currentTimeMillis() % 1000}",
            title = "¡Nueva Promoción: $titulo!",
            message = mensaje,
            type = NotificationType.PROMOCION,
            timestamp = "Ahora",
            isRead = false,
            targetRole = UserRole.CLIENTE,
        )
        notifications.add(0, item)
        repository?.let { repo ->
            viewModelScope.launch { repo.crearNotificacion(item) }
        }
    }

    fun sincronizarActualizacion(item: NotificationItem) {
        repository?.let { repo ->
            viewModelScope.launch { repo.actualizarNotificacion(item) }
        }
    }

    fun sincronizarEliminacion(id: String) {
        repository?.let { repo ->
            viewModelScope.launch { repo.eliminarNotificacion(id) }
        }
    }

    companion object {
        fun factory(container: AppContainer): Factory = viewModelFactory {
            initializer { NotificationViewModel(container.comunicacionRepository) }
        }
    }
}
