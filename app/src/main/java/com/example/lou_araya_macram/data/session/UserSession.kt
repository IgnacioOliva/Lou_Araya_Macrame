package com.example.lou_araya_macram.data.session

import com.example.lou_araya_macram.model.UserRole
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class UserSession {
    var profileId: String = ""

    var userName: String = "Cliente"

    var userEmail: String = ""

    private val _role = MutableStateFlow(UserRole.CLIENTE)
    val role: StateFlow<UserRole> = _role.asStateFlow()

    fun setRole(role: UserRole) {
        _role.value = role
    }

    fun activeProfileId(): String = profileId.ifBlank { "cliente.demo" }

    fun clear() {
        profileId = ""
        userName = "Cliente"
        userEmail = ""
        _role.value = UserRole.CLIENTE
    }
}
