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

class RegisterViewModel(
    private val usuarioRepository: UsuarioRepository,
) : ViewModel() {

    var name by mutableStateOf("")
    var email by mutableStateOf("")
    var phone by mutableStateOf("")
    var password by mutableStateOf("")
    var confirmPassword by mutableStateOf("")
    var address by mutableStateOf("")

    var errorMessage by mutableStateOf<String?>(null)
    var nameError by mutableStateOf<String?>(null)
    var emailError by mutableStateOf<String?>(null)
    var phoneError by mutableStateOf<String?>(null)
    var passwordError by mutableStateOf<String?>(null)
    var confirmPasswordError by mutableStateOf<String?>(null)
    var isSuccess by mutableStateOf(false)
    var isSaving by mutableStateOf(false)

    fun registerUser() {
        if (isSaving) return

        errorMessage = null
        nameError = null
        emailError = null
        phoneError = null
        passwordError = null
        confirmPasswordError = null

        if (name.isBlank()) nameError = "Ingresa tu nombre completo."
        if (email.isBlank()) {
            emailError = "Ingresa tu correo electrónico."
        } else if (!esCorreoValido(email)) {
            emailError = "Ingresa un correo válido (ej: nombre@correo.com)"
        }
        if (phone.isBlank()) phoneError = "Ingresa tu teléfono."
        if (password.isBlank()) passwordError = "Ingresa una contraseña."
        if (confirmPassword.isBlank()) {
            confirmPasswordError = "Repite la contraseña."
        } else if (password != confirmPassword) {
            confirmPasswordError = "Las contraseñas no coinciden"
        }

        if (nameError != null || emailError != null || phoneError != null ||
            passwordError != null || confirmPasswordError != null
        ) {
            return
        }

        viewModelScope.launch {
            isSaving = true
            try {
                when (
                    val result = usuarioRepository.registrar(
                        name = name,
                        email = email,
                        phone = phone,
                        passwordHash = PasswordHasher.hash(password),
                        address = address,
                    )
                ) {
                    is AuthOutcome.Success -> isSuccess = true
                    is AuthOutcome.EmailError -> emailError = result.message
                    is AuthOutcome.PasswordError -> passwordError = result.message
                    is AuthOutcome.ConnectionError -> errorMessage = result.message
                }
            } catch (e: Exception) {
                errorMessage = null
                emailError = "No se pudo guardar el usuario. Inténtalo nuevamente."
            } finally {
                isSaving = false
            }
        }
    }

    companion object {
        fun factory(container: AppContainer): ViewModelProvider.Factory = viewModelFactory {
            initializer { RegisterViewModel(container.usuarioRepository) }
        }
    }
}
