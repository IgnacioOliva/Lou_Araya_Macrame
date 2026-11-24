package com.example.lou_araya_macram.data.repository

import com.example.lou_araya_macram.data.local.UserDao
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
}

class UsuarioRepository(
    private val userDao: UserDao,
    private val apiLocal: ApiService = RetrofitInstance.apiLocal,
    private val apiRemota: ApiService = RetrofitInstance.apiRemota,
    private val usarLocal: () -> Boolean = { RetrofitInstance.usarLocal },
) {
    private val api: ApiService
        get() = if (usarLocal()) apiLocal else apiRemota

    suspend fun login(email: String, passwordHash: String, selectedRole: String): AuthOutcome {
        val normalizedEmail = email.trim().lowercase()
        val remoteOutcome = try {
            val dto = api.loginUsuario(
                LoginUsuarioRequest(
                    email = normalizedEmail,
                    passwordHash = passwordHash,
                    selectedRole = selectedRole,
                ),
            )
            val synced = sincronizarUsuarioLocal(dto.name, dto.email, dto.phone, passwordHash, dto.address, dto.role)
            AuthOutcome.Success(synced)
        } catch (http: HttpException) {
            when (http.code()) {
                401 -> AuthOutcome.PasswordError("Correo o contraseña incorrectos.")
                403 -> if (selectedRole == "ADMIN") {
                    AuthOutcome.PasswordError("Esta cuenta no es de administrador.")
                } else {
                    AuthOutcome.EmailError("Esta cuenta es de administrador. Entra con el botón Administrador.")
                }
                else -> null
            }
        } catch (_: Exception) {
            null
        }
        if (remoteOutcome != null) return remoteOutcome

        val user = userDao.getUserByEmail(normalizedEmail)
        if (user == null || user.passwordHash != passwordHash) {
            return AuthOutcome.PasswordError("Correo o contraseña incorrectos.")
        }
        if (selectedRole == "ADMIN" && user.role != "ADMIN") {
            return AuthOutcome.PasswordError("Esta cuenta no es de administrador.")
        }
        if (selectedRole != "ADMIN" && user.role == "ADMIN") {
            return AuthOutcome.EmailError("Esta cuenta es de administrador. Entra con el botón Administrador.")
        }
        return AuthOutcome.Success(user)
    }

    suspend fun registrar(
        name: String,
        email: String,
        phone: String,
        passwordHash: String,
        address: String,
    ): AuthOutcome {
        val normalizedEmail = email.trim().lowercase()
        if (userDao.getUserByEmail(normalizedEmail) != null) {
            return AuthOutcome.EmailError("Este correo ya está registrado")
        }

        try {
            api.registrarUsuario(
                RegistroUsuarioRequest(
                    name = name.trim(),
                    email = normalizedEmail,
                    phone = phone.trim(),
                    passwordHash = passwordHash,
                    address = address.trim(),
                ),
            )
        } catch (http: HttpException) {
            if (http.code() == 409) {
                return AuthOutcome.EmailError("Este correo ya está registrado")
            }
        } catch (_: Exception) {
            // Si el microservicio está fuera de línea, se respalda en SQLite local (Room).
        }

        val entity = UserEntity(
            name = name.trim(),
            email = normalizedEmail,
            phone = phone.trim(),
            passwordHash = passwordHash,
            address = address.trim(),
            role = "CLIENT",
        )
        val newId = userDao.insertUser(entity)
        return AuthOutcome.Success(entity.copy(id = newId))
    }

    suspend fun obtenerPorEmail(email: String): UserEntity? {
        val normalizedEmail = email.trim().lowercase()
        val local = userDao.getUserByEmail(normalizedEmail)
        val remoto = runCatching { api.getUsuarioPorEmail(normalizedEmail) }.getOrNull()
        if (remoto != null) {
            return sincronizarUsuarioLocal(
                name = remoto.name,
                email = remoto.email,
                phone = remoto.phone,
                passwordHash = local?.passwordHash.orEmpty(),
                address = remoto.address,
                role = remoto.role,
            )
        }
        return local
    }

    suspend fun actualizarPerfil(
        localId: Long,
        previousEmail: String,
        name: String,
        email: String,
        phone: String,
    ): String {
        var finalEmail = email.trim().lowercase()
        val other = userDao.getUserByEmail(finalEmail)
        if (other != null && other.id != localId) {
            finalEmail = previousEmail
        }
        userDao.updateProfile(localId, name.trim(), finalEmail, phone.trim())

        runCatching {
            val remoteUser = api.getUsuarioPorEmail(previousEmail)
            api.actualizarUsuario(
                remoteUser.id,
                ActualizarPerfilRequest(
                    name = name.trim(),
                    email = finalEmail,
                    phone = phone.trim(),
                    address = remoteUser.address,
                ),
            )
        }
        return finalEmail
    }

    private suspend fun sincronizarUsuarioLocal(
        name: String,
        email: String,
        phone: String,
        passwordHash: String,
        address: String,
        role: String,
    ): UserEntity {
        val existing = userDao.getUserByEmail(email.lowercase())
        if (existing != null) {
            userDao.updateProfile(existing.id, name, email.lowercase(), phone)
            return existing.copy(name = name, email = email.lowercase(), phone = phone)
        }
        val entity = UserEntity(
            name = name,
            email = email.lowercase(),
            phone = phone,
            passwordHash = passwordHash,
            address = address,
            role = role,
        )
        val id = userDao.insertUser(entity)
        return entity.copy(id = id)
    }
}
