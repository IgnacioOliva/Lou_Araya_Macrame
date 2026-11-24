package com.example.lou_araya_macram.repository

import com.example.lou_araya_macram.data.remote.ApiService
import com.example.lou_araya_macram.data.remote.ProductoDto
import com.example.lou_araya_macram.data.remote.SolicitudDto
import com.example.lou_araya_macram.data.repository.AlmacenLocal
import com.example.lou_araya_macram.data.repository.ProductoRepository
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.matchers.shouldBe
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import java.io.IOException
import kotlinx.coroutines.test.runTest
import org.junit.Test

class ProductoRepositoryTest {
    private val api = mockk<ApiService>()
    private val local = mockk<AlmacenLocal>(relaxed = true)
    private val repository = ProductoRepository(api, local)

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

    private val solicitudes = listOf(
        SolicitudDto(
            id = "s-1",
            profileId = "ana@correo.cl",
            productId = "p-1",
            eventType = "Matrimonio",
            measurements = "180 x 220",
            material = "Algodón",
            colors = "Crudo",
            requiredDate = "2026-12-01",
            notes = "",
            status = "PENDIENTE",
        ),
    )

    @Test
    fun refrescarProductos_guardaLoQueRespondeLaApi() = runTest {
        coEvery { api.getProductos() } returns productos

        val resultado = repository.refrescarProductos()

        resultado shouldBe productos
        coVerify(exactly = 1) { local.guardarProductos(productos) }
    }

    @Test
    fun refrescarSolicitudes_guardaLoQueRespondeLaApi() = runTest {
        coEvery { api.getSolicitudes() } returns solicitudes

        repository.refrescarSolicitudes()

        coVerify(exactly = 1) { local.guardarSolicitudes(solicitudes) }
    }

    @Test
    fun refrescarProductos_cuandoFallaLaRed_noTocaLoLocal() = runTest {
        coEvery { api.getProductos() } throws IOException("Sin conexión")

        val error = shouldThrow<IOException> {
            repository.refrescarProductos()
        }

        error.message shouldBe "Sin conexión"
        coVerify(exactly = 0) { local.guardarProductos(any()) }
    }
}
