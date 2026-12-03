package com.example.lou_araya_macram.viewmodel

import com.example.lou_araya_macram.data.local.UserEntity
import com.example.lou_araya_macram.data.repository.AuthOutcome
import com.example.lou_araya_macram.data.repository.UsuarioRepository
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class LoginViewModelTest {
    private val repository = mockk<UsuarioRepository>()

    @Before
    fun setUp() {
        Dispatchers.setMain(StandardTestDispatcher())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun validaCamposYResultadosDeAutenticacion() = runTest {
        val vm = LoginViewModel(repository)

        vm.loginUser()
        vm.emailError.shouldNotBeNull()
        vm.passwordError.shouldNotBeNull()

        vm.email = "correo-invalido"
        vm.password = "1234"
        vm.loginUser()
        vm.emailError.shouldNotBeNull()

        vm.email = "admin@louaraya.cl"
        vm.selectedRole = "ADMIN"
        coEvery { repository.login(any(), any(), "ADMIN") } returns AuthOutcome.ConnectionError("Sin servidor")
        vm.loginUser()
        advanceUntilIdle()
        vm.errorMessage shouldBe "Sin servidor"
        vm.isSuccess shouldBe false

        coEvery { repository.login(any(), any(), "ADMIN") } returns AuthOutcome.EmailError("Rol incorrecto")
        vm.loginUser()
        advanceUntilIdle()
        vm.emailError shouldBe "Rol incorrecto"

        coEvery { repository.login(any(), any(), "ADMIN") } returns AuthOutcome.PasswordError("Clave mala")
        vm.loginUser()
        advanceUntilIdle()
        vm.passwordError shouldBe "Clave mala"

        coEvery { repository.login(any(), any(), "ADMIN") } returns AuthOutcome.Success(
            UserEntity(1L, "Lou Araya", "admin@louaraya.cl", "", "", "", "ADMIN"),
        )
        vm.loginUser()
        advanceUntilIdle()
        vm.isSuccess shouldBe true
        vm.loggedUserName shouldBe "Lou Araya"
        vm.loggedRole shouldBe "ADMIN"
    }
}
