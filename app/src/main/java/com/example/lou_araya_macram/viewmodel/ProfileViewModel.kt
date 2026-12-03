package com.example.lou_araya_macram.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.Factory
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.lou_araya_macram.data.repository.UsuarioRepository
import com.example.lou_araya_macram.data.session.UserSession
import com.example.lou_araya_macram.di.AppContainer
import com.example.lou_araya_macram.model.UserRole
import com.example.lou_araya_macram.model.gestion.UserProfile
import com.example.lou_araya_macram.model.gestion.UserRole as PerfilRole
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ProfileViewModel(
    private val usuarioRepository: UsuarioRepository,
    private val session: UserSession,
) : ViewModel() {
    private val _profile = MutableStateFlow(perfilInicial())
    val profile: StateFlow<UserProfile> = _profile.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    init {
        refrescar()
    }

    fun refrescar() {
        viewModelScope.launch {
            _errorMessage.value = null
            try {
                usuarioRepository.obtenerPorEmail(session.userEmail)?.let { user ->
                    _profile.value = _profile.value.copy(
                        id = "USR-DB-${user.id}",
                        name = user.name,
                        email = user.email,
                        phone = user.phone,
                    )
                }
            } catch (e: Exception) {
                _errorMessage.value = "No se pudo cargar el perfil desde el servidor: ${e.message ?: "sin conexión"}"
            }
        }
    }

    fun save(updated: UserProfile) {
        val previous = _profile.value
        val dbId = updated.id.removePrefix("USR-DB-").toLongOrNull()
        if (!updated.id.startsWith("USR-DB-") || dbId == null) {
            _profile.value = updated
            return
        }
        viewModelScope.launch {
            _errorMessage.value = null
            try {
                val finalEmail = usuarioRepository.actualizarPerfil(
                    remoteId = dbId,
                    previousEmail = previous.email,
                    name = updated.name,
                    email = updated.email,
                    phone = updated.phone,
                )
                _profile.value = updated.copy(email = finalEmail)
                session.userName = updated.name.trim()
                session.userEmail = finalEmail
            } catch (e: Exception) {
                _errorMessage.value = "No se pudo actualizar el perfil en el servidor: ${e.message ?: "sin conexión"}"
            }
        }
    }

    private fun perfilInicial(): UserProfile {
        val admin = session.role.value == UserRole.ADMINISTRADOR
        return UserProfile(
            id = "USR-SESION",
            name = session.userName,
            alias = session.userEmail.substringBefore("@"),
            email = session.userEmail,
            phone = "",
            role = if (admin) PerfilRole.ADMINISTRADOR else PerfilRole.CLIENTE,
        )
    }

    companion object {
        fun factory(container: AppContainer): Factory = viewModelFactory {
            initializer {
                ProfileViewModel(
                    usuarioRepository = container.usuarioRepository,
                    session = container.session,
                )
            }
        }
    }
}
