package com.example.lou_araya_macram.repository

import com.example.lou_araya_macram.data.remote.ApiService
import com.example.lou_araya_macram.data.remote.UsuarioDto
import com.example.lou_araya_macram.data.repository.AuthOutcome
import com.example.lou_araya_macram.data.repository.UsuarioRepository
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import java.io.IOException
import kotlinx.coroutines.test.runTest
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response

class UsuarioRepositoryTest {
    private val apiLocal = mockk<ApiService>()
    private val apiRemota = mockk<ApiService>()
    private val repository = UsuarioRepository(apiLocal, apiRemota, usarLocal = { true })

    private fun httpError(code: Int): HttpException = HttpException(
        Response.error<Any>(code, "{}".toResponseBody("application/json".toMediaType())),
    )

    @Test
    fun loginRemotoExitoso_retornaUsuarioDelBackend() = runTest {
        val dto = UsuarioDto(1L, "Lou Araya", "admin@louaraya.cl", "+5691", "Santiago", "ADMIN")
        coEvery { apiLocal.loginUsuario(any()) } returns dto

        val outcome = repository.login(" ADMIN@LOUARAYA.CL ", "hash-admin", "ADMIN")

        val success = outcome.shouldBeInstanceOf<AuthOutcome.Success>()
        success.user.email shouldBe "admin@louaraya.cl"
        success.user.role shouldBe "ADMIN"
        coVerify(exactly = 1) { apiLocal.loginUsuario(any()) }
    }

    @Test
    fun login401_retornaPasswordError() = runTest {
        coEvery { apiLocal.loginUsuario(any()) } throws httpError(401)

        val outcome = repository.login("ana@correo.cl", "mal", "CLIENT")

        outcome.shouldBeInstanceOf<AuthOutcome.PasswordError>()
    }

    @Test
    fun login403_diferenciaAdminYCliente() = runTest {
        coEvery { apiLocal.loginUsuario(any()) } throws httpError(403)

        repository.login("cliente@correo.cl", "hash", "ADMIN")
            .shouldBeInstanceOf<AuthOutcome.PasswordError>()
        repository.login("admin@louaraya.cl", "hash", "CLIENT")
            .shouldBeInstanceOf<AuthOutcome.EmailError>()
    }

    @Test
    fun login500ySinRed_retornaConnectionErrorSinFallbackLocal() = runTest {
        coEvery { apiLocal.loginUsuario(any()) } throws httpError(500)
        repository.login("ana@correo.cl", "hash", "CLIENT")
            .shouldBeInstanceOf<AuthOutcome.ConnectionError>()

        coEvery { apiLocal.loginUsuario(any()) } throws IOException("Sin conexión")
        repository.login("ana@correo.cl", "hash", "CLIENT")
            .shouldBeInstanceOf<AuthOutcome.ConnectionError>()
    }

    @Test
    fun registrarExitoso_yErrores409YRed() = runTest {
        val dto = UsuarioDto(5L, "Nueva", "nueva@correo.cl", "+5690", "Santiago", "CLIENT")
        coEvery { apiLocal.registrarUsuario(any()) } returns dto

        val ok = repository.registrar("Nueva", "nueva@correo.cl", "+5690", "hash", "Santiago")
        ok.shouldBeInstanceOf<AuthOutcome.Success>().user.id shouldBe 5L

        coEvery { apiLocal.registrarUsuario(any()) } throws httpError(409)
        repository.registrar("Nueva", "nueva@correo.cl", "+5690", "hash", "Santiago")
            .shouldBeInstanceOf<AuthOutcome.EmailError>()

        coEvery { apiLocal.registrarUsuario(any()) } throws httpError(500)
        repository.registrar("Nueva", "nueva@correo.cl", "+5690", "hash", "Santiago")
            .shouldBeInstanceOf<AuthOutcome.ConnectionError>()

        coEvery { apiLocal.registrarUsuario(any()) } throws IOException("Servidor apagado")
        repository.registrar("Nueva", "nueva@correo.cl", "+5690", "hash", "Santiago")
            .shouldBeInstanceOf<AuthOutcome.ConnectionError>()
    }

    @Test
    fun obtenerPorEmailYActualizarPerfil_consultanBackend() = runTest {
        repository.obtenerPorEmail("   ").shouldBeNull()

        val dto = UsuarioDto(2L, "María", "maria@correo.cl", "+5691", "Providencia", "CLIENT")
        coEvery { apiLocal.getUsuarioPorEmail("maria@correo.cl") } returns dto
        coEvery { apiLocal.actualizarUsuario(2L, any()) } returns dto.copy(
            name = "María Paz",
            email = "maria.paz@correo.cl",
        )

        repository.obtenerPorEmail("MARIA@CORREO.CL")?.name shouldBe "María"
        val nuevoEmail = repository.actualizarPerfil(2L, "maria@correo.cl", "María Paz", "MARIA.PAZ@CORREO.CL", "+5699")
        nuevoEmail shouldBe "maria.paz@correo.cl"

        coEvery { apiLocal.getUsuarioPorEmail("fallo@correo.cl") } throws IOException("Sin red")
        shouldThrow<IOException> { repository.obtenerPorEmail("fallo@correo.cl") }
    }
}
