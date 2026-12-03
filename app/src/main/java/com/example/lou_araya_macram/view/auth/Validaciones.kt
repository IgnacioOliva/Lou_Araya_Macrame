package com.example.lou_araya_macram.view.auth

private val EMAIL_REGEX = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")

// Un correo válido tiene texto, un "@" y un dominio con punto (ej: nombre@correo.com)
fun esCorreoValido(correo: String): Boolean = EMAIL_REGEX.matches(correo.trim())
