package com.example.lou_araya_macram.repository

import com.example.lou_araya_macram.data.local.UserDao
import com.example.lou_araya_macram.data.local.UserEntity
import com.example.lou_araya_macram.data.remote.ApiService
import com.example.lou_araya_macram.data.remote.UsuarioDto
import com.example.lou_araya_macram.data.repository.AuthOutcome
import com.example.lou_araya_macram.data.repository.UsuarioRepository
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import java.io.IOException
import kotlinx.coroutines.test.runTest
import org.junit.Test

class UsuarioRepositoryTest {
    private val userDao = mockk<UserDao>(relaxed = true)
    private val apiLocal = mockk<ApiService>()
    private val apiRemota = mockk<ApiService>()
    private val repository = UsuarioRepository(userDao, apiLocal, apiRemota, usarLocal = { true })

    @Test
    fun loginRemotoExitoso_sincronizaEnSqliteLocal() = runTest {
        val dto = UsuarioDto(
            id = 1L,
            name = "Lou Araya",
            email = "admin@louaraya.cl",
            phone = "",
            address = "",
            role = "ADMIN",
        )
        coEvery { apiLocal.loginUsuario(any()) } returns dto
        coEvery { userDao.getUserByEmail("admin@louaraya.cl") } returns null
        coEvery { userDao.insertUser(any()) } returns 1L

        val outcome = repository.login("admin@louaraya.cl", "hash-admin", "ADMIN")

        val success = outcome.shouldBeInstanceOf<AuthOutcome.Success>()
        success.user.email shouldBe "admin@louaraya.cl"
        success.user.role shouldBe "ADMIN"
        coVerify(exactly = 1) { userDao.insertUser(any()) }
    }

    @Test
    fun loginCuandoBackendNoResponde_usaSqliteLocal() = runTest {
        coEvery { apiLocal.loginUsuario(any()) } throws IOException("Sin conexión")
        coEvery { userDao.getUserByEmail("maria@correo.cl") } returns UserEntity(
            id = 2L,
            name = "María",
            email = "maria@correo.cl",
            phone = "+56911112222",
            passwordHash = "hash-ok",
            role = "CLIENT",
        )

        val outcome = repository.login("maria@correo.cl", "hash-ok", "CLIENT")

        val success = outcome.shouldBeInstanceOf<AuthOutcome.Success>()
        success.user.name shouldBe "María"
    }

    @Test
    fun registrarSinRed_guardaUsuarioEnSqliteLocal() = runTest {
        coEvery { userDao.getUserByEmail("nueva@correo.cl") } returns null
        coEvery { apiLocal.registrarUsuario(any()) } throws IOException("Servidor apagado")
        coEvery { userDao.insertUser(any()) } returns 5L

        val outcome = repository.registrar("Nueva", "nueva@correo.cl", "+56900001111", "hash", "Santiago")

        val success = outcome.shouldBeInstanceOf<AuthOutcome.Success>()
        success.user.id shouldBe 5L
        coVerify(exactly = 1) { userDao.insertUser(any()) }
    }
}
