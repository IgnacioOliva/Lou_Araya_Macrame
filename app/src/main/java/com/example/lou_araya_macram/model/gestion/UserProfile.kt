package com.example.lou_araya_macram.model.gestion

enum class UserRole(val displayName: String) {
    ADMINISTRADOR("Administrador"),
    CLIENTE("Cliente")
}

data class UserProfile(
    val id: String,
    val name: String,
    val alias: String,
    val email: String,
    val phone: String,
    val avatarUrl: String = "",
    val role: UserRole = UserRole.CLIENTE,
    val pushEnabled: Boolean = true,
    val darkThemeEnabled: Boolean = false,
    val cameraPermissionGranted: Boolean = true,
    val locationPermissionGranted: Boolean = true,
    val catalogCurrency: String = "CLP ($)"
)
