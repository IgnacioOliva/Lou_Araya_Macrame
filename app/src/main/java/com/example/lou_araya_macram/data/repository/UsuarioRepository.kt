package com.example.lou_araya_macram.data.repository

import com.example.lou_araya_macram.data.local.UserEntity
import com.example.lou_araya_macram.data.remote.ActualizarPerfilRequest
import com.example.lou_araya_macram.data.remote.ApiService
import com.example.lou_araya_macram.data.remote.LoginUsuarioRequest
import com.example.lou_araya_macram.data.remote.RegistroUsuarioRequest
import com.example.lou_araya_macram.data.remote.RetrofitInstance
import retrofit2.HttpException

sealed interface AuthOutcome {
    data class Success(val user: UserEntity) : AuthOutcome
    data class EmailError(val message: String) : AuthOutcome
    data class PasswordError(val message: String) : AuthOutcome
    data class ConnectionError(val message: String) : AuthOutcome
}

/**
 * Repositorio de usuarios 100% conectado al microservicio usuarios-service.
 * No posee respaldo local en SQLite: si el backend está apagado, devuelve ConnectionError.
 */
class UsuarioRepository(
    private val apiLocal: ApiService = RetrofitInstance.apiLocal,
    private val apiRemota: ApiService = RetrofitInstance.apiRemota,
    private val usarLocal: () -> Boolean = { RetrofitInstance.usarLocal },
) {
    private val api: ApiService
        get() = if (usarLocal()) apiLocal else apiRemota

    suspend fun login(email: String, passwordHash: String, selectedRole: String): AuthOutcome {
        val normalizedEmail = email.trim().lowercase()
        return try {
            val dto = api.loginUsuario(
                LoginUsuarioRequest(
                    email = normalizedEmail,
                    passwordHash = passwordHash,
                    selectedRole = selectedRole,
                ),
            )
            AuthOutcome.Success(
                UserEntity(
                    id = dto.id,
                    name = dto.name,
                    email = dto.email,
                    phone = dto.phone,
                    passwordHash = "",
                    address = dto.address,
                    role = dto.role,
                ),
            )
        } catch (http: HttpException) {
            when (http.code()) {
                401 -> AuthOutcome.PasswordError("Correo o contraseña incorrectos.")
                403 -> if (selectedRole == "ADMIN") {
                    AuthOutcome.PasswordError("Esta cuenta no es de administrador.")
                } else {
                    AuthOutcome.EmailError("Esta cuenta es de administrador. Entra con el botón Administrador.")
                }
                else -> AuthOutcome.ConnectionError("Error del servidor (HTTP ${http.code()}).")
            }
        } catch (_: Exception) {
            AuthOutcome.ConnectionError("Sin conexión con el servidor. Verifica que el backend esté activo.")
        }
    }

    suspend fun registrar(
        name: String,
        email: String,
        phone: String,
        passwordHash: String,
        address: String,
    ): AuthOutcome {
        val normalizedEmail = email.trim().lowercase()
        return try {
            val dto = api.registrarUsuario(
                RegistroUsuarioRequest(
                    name = name.trim(),
                    email = normalizedEmail,
                    phone = phone.trim(),
                    passwordHash = passwordHash,
                    address = address.trim(),
                ),
            )
            AuthOutcome.Success(
                UserEntity(
                    id = dto.id,
                    name = dto.name,
                    email = dto.email,
                    phone = dto.phone,
                    passwordHash = "",
                    address = dto.address,
                    role = dto.role,
                ),
            )
        } catch (http: HttpException) {
            if (http.code() == 409) {
                AuthOutcome.EmailError("Este correo ya está registrado")
            } else {
                AuthOutcome.ConnectionError("Error del servidor (HTTP ${http.code()}).")
            }
        } catch (_: Exception) {
            AuthOutcome.ConnectionError("Sin conexión con el servidor. No se pudo registrar la cuenta.")
        }
    }

    suspend fun obtenerPorEmail(email: String): UserEntity? {
        val normalizedEmail = email.trim().lowercase()
        if (normalizedEmail.isBlank()) return null
        val dto = api.getUsuarioPorEmail(normalizedEmail)
        return UserEntity(
            id = dto.id,
            name = dto.name,
            email = dto.email,
            phone = dto.phone,
            passwordHash = "",
            address = dto.address,
            role = dto.role,
        )
    }

    suspend fun actualizarPerfil(
        remoteId: Long,
        previousEmail: String,
        name: String,
        email: String,
        phone: String,
    ): String {
        val finalEmail = email.trim().lowercase()
        val remoteUser = api.getUsuarioPorEmail(previousEmail)
        val updated = api.actualizarUsuario(
            remoteUser.id,
            ActualizarPerfilRequest(
                name = name.trim(),
                email = finalEmail,
                phone = phone.trim(),
                address = remoteUser.address,
            ),
        )
        return updated.email
    }
}
