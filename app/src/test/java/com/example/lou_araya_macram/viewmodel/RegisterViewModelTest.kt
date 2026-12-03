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
class RegisterViewModelTest {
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
    fun validaCamposYRegistraContraBackend() = runTest {
        val vm = RegisterViewModel(repository)

        vm.registerUser()
        vm.nameError.shouldNotBeNull()
        vm.emailError.shouldNotBeNull()
        vm.phoneError.shouldNotBeNull()
        vm.passwordError.shouldNotBeNull()
        vm.confirmPasswordError.shouldNotBeNull()

        vm.name = "Ignacio Oliva"
        vm.email = "ignacio@correo.cl"
        vm.phone = "+56912345678"
        vm.password = "Clave123"
        vm.confirmPassword = "Otra"
        vm.registerUser()
        vm.confirmPasswordError shouldBe "Las contraseñas no coinciden"

        vm.confirmPassword = "Clave123"
        coEvery { repository.registrar(any(), any(), any(), any(), any()) } returns AuthOutcome.ConnectionError("Sin conexión")
        vm.registerUser()
        advanceUntilIdle()
        vm.errorMessage shouldBe "Sin conexión"
        vm.isSuccess shouldBe false

        coEvery { repository.registrar(any(), any(), any(), any(), any()) } returns AuthOutcome.EmailError("Duplicado")
        vm.registerUser()
        advanceUntilIdle()
        vm.emailError shouldBe "Duplicado"

        coEvery { repository.registrar(any(), any(), any(), any(), any()) } returns AuthOutcome.Success(
            UserEntity(2L, "Ignacio Oliva", "ignacio@correo.cl", "+56912345678", "", "", "CLIENT"),
        )
        vm.registerUser()
        advanceUntilIdle()
        vm.isSuccess shouldBe true
    }
}
