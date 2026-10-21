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
    var address by mutableStateOf("")

    var errorMessage by mutableStateOf<String?>(null)
    var isSuccess by mutableStateOf(false)

    fun registerUser() {
        if (name.isBlank() || email.isBlank() || phone.isBlank() || password.isBlank()) {
            errorMessage = "Por favor completa todos los campos obligatorios."
            return
        }

        errorMessage = null
        isSuccess = true
    }
}