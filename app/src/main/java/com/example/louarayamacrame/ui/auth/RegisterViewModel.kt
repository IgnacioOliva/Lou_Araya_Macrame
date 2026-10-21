package com.example.louarayamacrame.ui.auth

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel

class RegisterViewModel : ViewModel() {

    var name by mutableStateOf("")
    var email by mutableStateOf("")
    var phone by mutableStateOf("")
    var password by mutableStateOf("")
    var confirmPassword by mutableStateOf("")
    var address by mutableStateOf("")

    var errorMessage by mutableStateOf<String?>(null)
    var emailError by mutableStateOf<String?>(null)
    var confirmPasswordError by mutableStateOf<String?>(null)
    var isSuccess by mutableStateOf(false)

    fun registerUser() {
        errorMessage = null
        emailError = null
        confirmPasswordError = null

        if (name.isBlank() || email.isBlank() || phone.isBlank() ||
            password.isBlank() || confirmPassword.isBlank()
        ) {
            errorMessage = "Por favor completa todos los campos obligatorios."
            return
        }

        if (!esCorreoValido(email)) {
            emailError = "Ingresa un correo válido (ej: nombre@correo.com)"
        }

        if (password != confirmPassword) {
            confirmPasswordError = "Las contraseñas no coinciden"
        }

        if (emailError != null || confirmPasswordError != null) return

        isSuccess = true
    }
}