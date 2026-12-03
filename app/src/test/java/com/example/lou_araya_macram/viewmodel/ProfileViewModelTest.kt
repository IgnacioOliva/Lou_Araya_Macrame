package com.example.lou_araya_macram.viewmodel

import com.example.lou_araya_macram.data.local.UserEntity
import com.example.lou_araya_macram.data.repository.UsuarioRepository
import com.example.lou_araya_macram.data.session.UserSession
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.mockk.coEvery
import io.mockk.mockk
import java.io.IOException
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
class ProfileViewModelTest {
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
    fun cargaYActualizaPerfilContraBackend() = runTest {
        val session = UserSession().apply {
            userName = "María"
            userEmail = "maria@correo.cl"
        }
        coEvery { repository.obtenerPorEmail("maria@correo.cl") } returns UserEntity(
            3L, "María", "maria@correo.cl", "+5691111", "", "Santiago", "CLIENT",
        )
        coEvery { repository.actualizarPerfil(3L, "maria@correo.cl", "María Paz", "maria.paz@correo.cl", "+5692222") } returns "maria.paz@correo.cl"

        val vm = ProfileViewModel(repository, session)
        advanceUntilIdle()
        vm.profile.value.id shouldBe "USR-DB-3"
        vm.profile.value.phone shouldBe "+5691111"

        vm.save(vm.profile.value.copy(name = "María Paz", email = "maria.paz@correo.cl", phone = "+5692222"))
        advanceUntilIdle()
        session.userName shouldBe "María Paz"
        session.userEmail shouldBe "maria.paz@correo.cl"
    }

    @Test
    fun siFallaBackend_guardaMensajeDeError() = runTest {
        val session = UserSession().apply { userEmail = "maria@correo.cl" }
        coEvery { repository.obtenerPorEmail(any()) } throws IOException("Backend caído")

        val vm = ProfileViewModel(repository, session)
        advanceUntilIdle()
        vm.errorMessage.value!! shouldContain "Backend caído"
    }
}
