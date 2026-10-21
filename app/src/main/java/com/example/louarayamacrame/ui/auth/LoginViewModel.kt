package com.example.louarayamacrame.ui.auth

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel

class LoginViewModel : ViewModel() {

    var email by mutableStateOf("")
    var password by mutableStateOf("")
    var selectedRole by mutableStateOf("CLIENT") // "CLIENT" o "ADMIN"

    var errorMessage by mutableStateOf<String?>(null)
    var emailError by mutableStateOf<String?>(null)
    var isSuccess by mutableStateOf(false)
    var loggedUserName by mutableStateOf("")

    fun loginUser() {
        errorMessage = null
        emailError = null

        if (email.isBlank() || password.isBlank()) {
            errorMessage = "Por favor ingresa correo y contraseña."
            return
        }

        if (!esCorreoValido(email)) {
            emailError = "Ingresa un correo válido (ej: nombre@correo.com)"
            return
        }

        loggedUserName = "Cliente"
        isSuccess = true
    }
}