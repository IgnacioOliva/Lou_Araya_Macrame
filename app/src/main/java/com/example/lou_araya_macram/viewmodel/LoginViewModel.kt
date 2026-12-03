package com.example.lou_araya_macram.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.lou_araya_macram.data.repository.AuthOutcome
import com.example.lou_araya_macram.data.repository.UsuarioRepository
import com.example.lou_araya_macram.di.AppContainer
import com.example.lou_araya_macram.util.PasswordHasher
import com.example.lou_araya_macram.view.auth.esCorreoValido
import kotlinx.coroutines.launch

class LoginViewModel(
    private val usuarioRepository: UsuarioRepository,
) : ViewModel() {

    var email by mutableStateOf("")
    var password by mutableStateOf("")
    var selectedRole by mutableStateOf("CLIENT") // "CLIENT" o "ADMIN"

    var errorMessage by mutableStateOf<String?>(null)
    var emailError by mutableStateOf<String?>(null)
    var passwordError by mutableStateOf<String?>(null)
    var isSuccess by mutableStateOf(false)
    var isLoading by mutableStateOf(false)
    var loggedUserName by mutableStateOf("")
    var loggedUserEmail by mutableStateOf("")
    var loggedRole by mutableStateOf("CLIENT")

    fun loginUser() {
        if (isLoading) return

        errorMessage = null
        emailError = null
        passwordError = null

        if (email.isBlank()) {
            emailError = "Ingresa tu correo electrónico."
        } else if (!esCorreoValido(email)) {
            emailError = "Ingresa un correo válido (ej: nombre@correo.com)"
        }
        if (password.isBlank()) {
            passwordError = "Ingresa tu contraseña."
        }
        if (emailError != null || passwordError != null) return

        val normalizedEmail = email.trim().lowercase()

        viewModelScope.launch {
            isLoading = true
            try {
                when (val result = usuarioRepository.login(normalizedEmail, PasswordHasher.hash(password), selectedRole)) {
                    is AuthOutcome.Success -> {
                        loggedUserName = result.user.name
                        loggedUserEmail = result.user.email
                        loggedRole = result.user.role
                        isSuccess = true
                    }
                    is AuthOutcome.EmailError -> emailError = result.message
                    is AuthOutcome.PasswordError -> passwordError = result.message
                    is AuthOutcome.ConnectionError -> errorMessage = result.message
                }
            } catch (e: Exception) {
                passwordError = "No se pudo iniciar sesión. Inténtalo nuevamente."
            } finally {
                isLoading = false
            }
        }
    }

    companion object {
        fun factory(container: AppContainer): ViewModelProvider.Factory = viewModelFactory {
            initializer { LoginViewModel(container.usuarioRepository) }
        }
    }
}
