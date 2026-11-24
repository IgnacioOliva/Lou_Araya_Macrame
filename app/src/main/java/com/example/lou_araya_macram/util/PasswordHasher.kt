package com.example.lou_araya_macram.util

import java.security.MessageDigest

/** Convierte la contraseña en un hash SHA-256 (hexadecimal) para no guardarla en texto plano. */
object PasswordHasher {
    fun hash(password: String): String =
        MessageDigest.getInstance("SHA-256")
            .digest(password.toByteArray(Charsets.UTF_8))
            .joinToString("") { "%02x".format(it) }
}
