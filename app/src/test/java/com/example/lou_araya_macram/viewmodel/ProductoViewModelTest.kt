package com.example.lou_araya_macram.viewmodel

import com.example.lou_araya_macram.data.remote.ProductoDto
import com.example.lou_araya_macram.data.repository.ProductoRepository
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.mockk.coEvery
import io.mockk.mockk
import java.io.IOException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ProductoViewModelTest {
    private val repository = mockk<ProductoRepository>()
    private val productos = listOf(
        ProductoDto(
            id = "p-1",
            name = "Arco",
            description = "Pieza",
            category = "MATRIMONIOS",
            priceClp = 1000,
            widthCm = 10,
            heightCm = 20,
            materials = "Algodón",
            availability = "DISPONIBLE",
            qrCode = "LAM-1",
            collectionName = "Casa",
            yarnColor = 1,
            backgroundColor = 2,
        ),
    )

    @Before
    fun prepararCorrutinas() {
        Dispatchers.setMain(StandardTestDispatcher())
    }

    @After
    fun restaurarCorrutinas() {
        Dispatchers.resetMain()
    }

    @Test
    fun alCrearse_cargaLosProductos() = runTest {
        coEvery { repository.refrescarProductos() } returns productos

        val viewModel = ProductoViewModel(repository)
        advanceUntilIdle()

        val estado = viewModel.uiState.value
        estado.productos shouldBe productos
        estado.isLoading shouldBe false
        estado.errorMessage.shouldBeNull()
    }

    @Test
    fun mientrasDescarga_estaCargando() = runTest {
        coEvery { repository.refrescarProductos() } coAnswers {
            delay(1_000)
            productos
        }

        val viewModel = ProductoViewModel(repository)
        runCurrent()

        viewModel.uiState.value.isLoading shouldBe true

        advanceUntilIdle()

        viewModel.uiState.value.isLoading shouldBe false
    }

    @Test
    fun siFallaLaRed_guardaElError() = runTest {
        coEvery { repository.refrescarProductos() } throws IOException("Sin conexión")

        val viewModel = ProductoViewModel(repository)
        advanceUntilIdle()

        val estado = viewModel.uiState.value
        estado.errorMessage!! shouldContain "Sin conexión"
        estado.productos.shouldBeEmpty()
        estado.isLoading shouldBe false
    }
}
