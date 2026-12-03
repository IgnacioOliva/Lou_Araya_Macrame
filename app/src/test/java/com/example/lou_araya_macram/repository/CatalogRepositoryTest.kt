package com.example.lou_araya_macram.repository

import com.example.lou_araya_macram.data.remote.ApiService
import com.example.lou_araya_macram.data.remote.EventoMapaDto
import com.example.lou_araya_macram.data.remote.ProductoDto
import com.example.lou_araya_macram.data.remote.SolicitudDto
import com.example.lou_araya_macram.data.repository.CatalogRepository
import com.example.lou_araya_macram.model.Availability
import com.example.lou_araya_macram.model.Product
import com.example.lou_araya_macram.model.ProductCategory
import com.example.lou_araya_macram.model.ProductQr
import com.example.lou_araya_macram.model.QuoteDraft
import com.example.lou_araya_macram.model.ScanOutcome
import com.example.lou_araya_macram.model.gestion.CustomRequest
import com.example.lou_araya_macram.model.gestion.RequestStatus
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import java.io.IOException
import java.time.LocalDate
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response

class CatalogRepositoryTest {
    private val apiLocal = mockk<ApiService>()
    private val apiRemota = mockk<ApiService>()
    private val repository = CatalogRepository(apiLocal, apiRemota, usarLocal = { true })

    private val dto1 = ProductoDto(
        id = "p-aura",
        name = "Arco nupcial Aura",
        description = "Arco de algodón",
        category = "MATRIMONIOS",
        priceClp = 189000,
        widthCm = 180,
        heightCm = 220,
        materials = "Algodón",
        availability = "A_PEDIDO",
        qrCode = "LAM-001",
        collectionName = "Votos",
        yarnColor = 1,
        backgroundColor = 2,
        imagePath = "/imagenes/producto_arco.png",
    )

    private val product1 = Product(
        id = "p-aura",
        name = "Arco nupcial Aura",
        description = "Arco de algodón",
        category = ProductCategory.MATRIMONIOS,
        priceClp = 189000,
        widthCm = 180,
        heightCm = 220,
        materials = "Algodón",
        availability = Availability.A_PEDIDO,
        qrCode = "LAM-001",
        collectionName = "Votos",
        yarnColor = 1,
        backgroundColor = 2,
        imagePath = "/imagenes/producto_arco.png",
    )

    private val solicitudDto = SolicitudDto(
        id = "LAM-COT-001",
        profileId = "ana@correo.cl",
        productId = "p-aura",
        eventType = "Matrimonio",
        measurements = "180 x 220",
        material = "Algodón",
        colors = "Crudo",
        requiredDate = "2026-12-15",
        notes = "Al aire libre",
        status = "PENDIENTE",
        clientName = "Ana",
    )

    @Test
    fun refrescarProductos_actualizaFlujoYLimpiaSiFalla() = runTest {
        coEvery { apiLocal.getProductos() } returns listOf(dto1)

        val result = repository.refrescarProductos()
        result shouldHaveSize 1
        repository.observeProducts().first() shouldHaveSize 1
        repository.observeProduct("p-aura").first()?.name shouldBe "Arco nupcial Aura"

        coEvery { apiLocal.getProductos() } throws IOException("Backend caído")
        shouldThrow<IOException> { repository.refrescarProductos() }
        repository.observeProducts().first().shouldBeEmpty()
    }

    @Test
    fun getAddUpdateDeleteProducto_operanContraBackend() = runTest {
        coEvery { apiLocal.getProducto("p-aura") } returns dto1
        repository.getProduct("p-aura")?.id shouldBe "p-aura"

        val notFound = HttpException(Response.error<Any>(404, "{}".toResponseBody("application/json".toMediaType())))
        coEvery { apiLocal.getProducto("inexistente") } throws notFound
        repository.getProduct("inexistente").shouldBeNull()

        coEvery { apiLocal.createProducto(any()) } returns dto1
        repository.addProduct(product1).isSuccess shouldBe true

        coEvery { apiLocal.updateProducto("p-aura", any()) } returns dto1.copy(priceClp = 200000)
        repository.updateProduct(product1.copy(priceClp = 200000)).isSuccess shouldBe true
        repository.observeProduct("p-aura").first()?.priceClp shouldBe 200000

        coEvery { apiLocal.deleteProducto("p-aura") } returns Response.success(Unit)
        repository.deleteProduct("p-aura").isSuccess shouldBe true
        repository.observeProducts().first().shouldBeEmpty()
    }

    @Test
    fun favoritos_refrescarToggleYObservacion() = runTest {
        coEvery { apiLocal.getProductos() } returns listOf(dto1)
        coEvery { apiLocal.getFavoritos("ana@correo.cl") } returns listOf("p-aura")
        coEvery { apiLocal.removeFavorito("ana@correo.cl", "p-aura") } returns Response.success(Unit)
        coEvery { apiLocal.addFavorito("ana@correo.cl", "p-aura") } returns Response.success(Unit)

        repository.refrescarProductos()
        repository.refrescarFavoritos("ana@correo.cl") shouldBe setOf("p-aura")
        repository.observeIsFavorite("ana@correo.cl", "p-aura").first() shouldBe true
        repository.observeFavorites("ana@correo.cl").first() shouldHaveSize 1

        repository.toggleFavorite("ana@correo.cl", "p-aura")
        repository.observeIsFavorite("ana@correo.cl", "p-aura").first() shouldBe false

        repository.toggleFavorite("ana@correo.cl", "p-aura")
        repository.observeIsFavorite("ana@correo.cl", "p-aura").first() shouldBe true
    }

    @Test
    fun resolveCode_productoColeccionAjenoYSinConexion() = runTest {
        coEvery { apiLocal.getProductoPorQr("LAM-001") } returns dto1
        val qrProducto = ProductQr.encode(product1)
        repository.resolveCode("ana", qrProducto)
            .shouldBeInstanceOf<ScanOutcome.ProductFound>().productId shouldBe "p-aura"

        val qrColeccion = ProductQr.collection(ProductCategory.MATRIMONIOS)
        repository.resolveCode("ana", qrColeccion)
            .shouldBeInstanceOf<ScanOutcome.CollectionFound>().category shouldBe ProductCategory.MATRIMONIOS

        repository.resolveCode("ana", "https://ajeno.com")
            .shouldBeInstanceOf<ScanOutcome.NotRelated>()

        coEvery { apiLocal.getProductoPorQr("LAM-001") } throws IOException("Sin conexión")
        repository.resolveCode("ana", qrProducto)
            .shouldBeInstanceOf<ScanOutcome.NotFound>()
    }

    @Test
    fun solicitudesYEventos_flujoCompleto() = runTest {
        coEvery { apiLocal.getSolicitudes() } returns listOf(solicitudDto)
        coEvery { apiLocal.createSolicitud(any()) } returns solicitudDto.copy(id = "LAM-COT-NEW")
        coEvery { apiLocal.updateSolicitud("LAM-COT-001", any()) } returns solicitudDto.copy(status = "APROBADA")
        coEvery { apiLocal.getEventos() } returns listOf(
            EventoMapaDto(1, "Feria", "FERIA", "Nov", "Vitacura", listOf("Feria"), -33.4, -70.6, "/imagenes/feria2.png"),
        )

        repository.refrescarSolicitudes() shouldHaveSize 1
        repository.observeQuotes("ana@correo.cl", includeAll = false).first() shouldHaveSize 1
        repository.observeQuotes("otro@correo.cl", includeAll = false).first().shouldBeEmpty()
        repository.observeQuotes("otro@correo.cl", includeAll = true).first() shouldHaveSize 1

        val req = CustomRequest(
            id = "LAM-COT-001",
            clientName = "Ana",
            clientAlias = "ana@correo.cl",
            eventType = "Matrimonio",
            dimensions = "180 x 220",
            material = "Algodón",
            preferredColors = "Crudo",
            requiredDate = "2026-12-15",
            observations = "OK",
            status = RequestStatus.APROBADA,
            createdAt = "01/11/2026",
        )
        repository.saveRequest("ana@correo.cl", "Ana", req).isSuccess shouldBe true

        val draft = QuoteDraft("ana@correo.cl", "Ana", "p-aura", "Matrimonio", "180x220", "Algodón", "Crudo", LocalDate.of(2026, 12, 20), "Nota")
        repository.submitQuote(draft) shouldBe "LAM-COT-NEW"

        repository.obtenerEventos() shouldHaveSize 1
        coVerify(exactly = 1) { apiLocal.getEventos() }
    }
}
