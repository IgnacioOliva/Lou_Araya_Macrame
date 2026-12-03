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
import com.example.lou_araya_macram.model.gestion.NotificationItem
import com.example.lou_araya_macram.model.gestion.NotificationType
import com.example.lou_araya_macram.model.gestion.UserRole
import kotlinx.coroutines.launch

class NotificationViewModel(
    private val repository: ComunicacionRepository,
) : ViewModel() {
    val notifications = mutableStateListOf<NotificationItem>()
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
            repository.obtenerNotificaciones()
                .onSuccess { remotas ->
                    notifications.clear()
                    notifications.addAll(remotas)
                }
                .onFailure { error ->
                    notifications.clear()
                    errorMessage = "No se pudieron cargar las notificaciones del backend: ${error.message ?: "sin conexión"}"
                }
            isLoading = false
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
        viewModelScope.launch {
            errorMessage = null
            repository.crearNotificacion(item)
                .onSuccess { creada -> notifications.add(0, creada) }
                .onFailure { error ->
                    errorMessage = "No se pudo publicar la notificación en el backend: ${error.message ?: "sin conexión"}"
                }
        }
    }

    fun sincronizarActualizacion(item: NotificationItem) {
        viewModelScope.launch {
            repository.actualizarNotificacion(item)
                .onFailure { error ->
                    errorMessage = "No se pudo actualizar la notificación: ${error.message ?: "sin conexión"}"
                }
        }
    }

    fun sincronizarEliminacion(id: String) {
        viewModelScope.launch {
            repository.eliminarNotificacion(id)
                .onFailure { error ->
                    errorMessage = "No se pudo eliminar la notificación: ${error.message ?: "sin conexión"}"
                }
        }
    }

    companion object {
        fun factory(container: AppContainer): Factory = viewModelFactory {
            initializer { NotificationViewModel(container.comunicacionRepository) }
        }
    }
}
