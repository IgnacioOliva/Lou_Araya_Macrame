package com.example.lou_araya_macram.view.auth

import android.util.Patterns

// Un correo válido tiene texto, un "@" y un dominio con punto (ej: nombre@correo.com)
fun esCorreoValido(correo: String): Boolean =
    Patterns.EMAIL_ADDRESS.matcher(correo.trim()).matches()