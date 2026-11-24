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

    init {
        viewModelScope.launch {
            usuarioRepository.obtenerPorEmail(session.userEmail)?.let { user ->
                _profile.value = _profile.value.copy(
                    id = "USR-DB-${user.id}",
                    name = user.name,
                    email = user.email,
                    phone = user.phone,
                )
            }
        }
    }

    fun save(updated: UserProfile) {
        val previous = _profile.value
        _profile.value = updated
        val dbId = updated.id.removePrefix("USR-DB-").toLongOrNull()
        if (!updated.id.startsWith("USR-DB-") || dbId == null) return
        viewModelScope.launch {
            val finalEmail = usuarioRepository.actualizarPerfil(
                localId = dbId,
                previousEmail = previous.email,
                name = updated.name,
                email = updated.email,
                phone = updated.phone,
            )
            if (finalEmail != updated.email.trim().lowercase()) {
                _profile.value = _profile.value.copy(email = finalEmail)
            }
            session.userName = updated.name.trim()
            session.userEmail = finalEmail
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
