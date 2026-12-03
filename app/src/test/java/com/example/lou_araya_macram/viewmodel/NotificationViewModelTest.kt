package com.example.lou_araya_macram.viewmodel

import com.example.lou_araya_macram.data.repository.ComunicacionRepository
import com.example.lou_araya_macram.model.gestion.NotificationItem
import com.example.lou_araya_macram.model.gestion.NotificationType
import com.example.lou_araya_macram.model.gestion.UserRole
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.string.shouldContain
import io.mockk.coEvery
import io.mockk.coVerify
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
class NotificationViewModelTest {
    private val repository = mockk<ComunicacionRepository>()
    private val item = NotificationItem("NOT-1", "Aviso", "Mensaje", NotificationType.PROMOCION, "Ahora", false, UserRole.CLIENTE)

    @Before
    fun setUp() {
        Dispatchers.setMain(StandardTestDispatcher())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun cargaPublicaActualizaEliminaYManejaFallo() = runTest {
        coEvery { repository.obtenerNotificaciones() } returns Result.success(listOf(item))
        coEvery { repository.crearNotificacion(any()) } returns Result.success(item.copy(id = "NOT-2"))
        coEvery { repository.actualizarNotificacion(any()) } returns Result.success(item.copy(isRead = true))
        coEvery { repository.eliminarNotificacion("NOT-1") } returns Result.success(Unit)

        val vm = NotificationViewModel(repository)
        advanceUntilIdle()
        vm.notifications shouldHaveSize 1

        vm.publicarPromocion("Bodas", "Descuento")
        advanceUntilIdle()
        vm.notifications shouldHaveSize 2

        vm.sincronizarActualizacion(item.copy(isRead = true))
        vm.sincronizarEliminacion("NOT-1")
        advanceUntilIdle()
        coVerify(exactly = 1) { repository.actualizarNotificacion(any()) }
        coVerify(exactly = 1) { repository.eliminarNotificacion("NOT-1") }

        coEvery { repository.obtenerNotificaciones() } returns Result.failure(IOException("Sin conexión"))
        vm.refrescar()
        advanceUntilIdle()
        vm.notifications.shouldBeEmpty()
        vm.errorMessage!! shouldContain "Sin conexión"
    }
}
