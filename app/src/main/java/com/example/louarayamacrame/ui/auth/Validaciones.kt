package com.example.louarayamacrame.ui.auth

import android.util.Patterns

// Un correo válido tiene texto, un "@" y un dominio con punto (ej: nombre@correo.com)
fun esCorreoValido(correo: String): Boolean =
    Patterns.EMAIL_ADDRESS.matcher(correo.trim()).matches()