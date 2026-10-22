package com.example.lou_araya_macram.data.session

import com.example.lou_araya_macram.domain.UserRole
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class UserSession {
    val clientProfileId: String = "cliente.demo"

    private val _role = MutableStateFlow(UserRole.CLIENTE)
    val role: StateFlow<UserRole> = _role.asStateFlow()

    fun setRole(role: UserRole) {
        _role.value = role
    }

    fun profileIdFor(role: UserRole = _role.value): String = when (role) {
        UserRole.CLIENTE -> clientProfileId
        UserRole.ADMINISTRADOR -> "admin.demo"
    }
}
