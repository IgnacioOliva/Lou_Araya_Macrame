package com.example.lou_araya_macram.viewmodel

import com.example.lou_araya_macram.data.remote.EventoMapaDto
import com.example.lou_araya_macram.data.repository.CatalogRepository
import com.example.lou_araya_macram.view.map.TipoEvento
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.nulls.shouldBeNull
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
class MapViewModelTest {
    private val repository = mockk<CatalogRepository>()

    @Before
    fun setUp() {
        Dispatchers.setMain(StandardTestDispatcher())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun cargaEventosDesdeBackendYManejaErrorSinDatosLocales() = runTest {
        coEvery { repository.obtenerEventos() } returns listOf(
            EventoMapaDto(1, "Feria Artesanal", "FERIA", "Nov", "Vitacura", listOf("Feria"), -33.4, -70.6, "/imagenes/feria_artesanal.png"),
        )

        val vm = MapViewModel(repository)
        advanceUntilIdle()
        vm.uiState.value.isLoading shouldBe false
        vm.uiState.value.errorMessage.shouldBeNull()
        vm.uiState.value.eventos shouldHaveSize 1
        vm.uiState.value.eventos.first().tipo shouldBe TipoEvento.FERIA

        coEvery { repository.obtenerEventos() } throws IOException("Sin red")
        vm.refrescar()
        advanceUntilIdle()
        vm.uiState.value.eventos.shouldBeEmpty()
        vm.uiState.value.errorMessage!! shouldContain "Sin red"
    }
}
