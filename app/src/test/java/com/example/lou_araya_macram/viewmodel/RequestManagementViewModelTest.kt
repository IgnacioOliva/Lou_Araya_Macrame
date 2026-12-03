package com.example.lou_araya_macram.viewmodel

import com.example.lou_araya_macram.data.local.QuoteEntity
import com.example.lou_araya_macram.data.repository.CatalogRepository
import com.example.lou_araya_macram.data.session.UserSession
import com.example.lou_araya_macram.model.gestion.CustomRequest
import com.example.lou_araya_macram.model.gestion.RequestStatus
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.string.shouldContain
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import java.io.IOException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class RequestManagementViewModelTest {
    private val repository = mockk<CatalogRepository>()
    private val session = UserSession().apply {
        profileId = "ana@correo.cl"
        userName = "Ana"
    }
    private val entity = QuoteEntity("LAM-1", "ana@correo.cl", "p-1", "Boda", "180x220", "Algodón", "Crudo", "2026-12-01", "Nota", "PENDIENTE", 1000L, "Ana")

    @Before
    fun setUp() {
        Dispatchers.setMain(StandardTestDispatcher())
        every { repository.observeQuotes(any(), any()) } returns MutableStateFlow(listOf(entity))
        coEvery { repository.refrescarSolicitudes() } returns listOf(entity)
        coEvery { repository.saveRequest(any(), any(), any()) } returns Result.success(Unit)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun cargaCreaYActualizaSolicitudes() = runTest {
        val vm = RequestManagementViewModel(repository, session)
        val job = backgroundScope.launch { vm.solicitudes.collect {} }

        advanceUntilIdle()
        vm.solicitudes.value shouldHaveSize 1

        val req = CustomRequest("LAM-2", "Ana", "ana@correo.cl", "Boda", "100x100", "Lino", "Blanco", "2026-12-10", "Ok", RequestStatus.PENDIENTE, createdAt = "01/12/2026")
        vm.crear(req)
        vm.actualizar(req.copy(status = RequestStatus.APROBADA))
        advanceUntilIdle()
        coVerify(exactly = 2) { repository.saveRequest(any(), any(), any()) }

        coEvery { repository.refrescarSolicitudes() } throws IOException("Sin servidor")
        vm.refrescar()
        advanceUntilIdle()
        vm.errorMessage.value!! shouldContain "Sin servidor"

        job.cancel()
    }
}
