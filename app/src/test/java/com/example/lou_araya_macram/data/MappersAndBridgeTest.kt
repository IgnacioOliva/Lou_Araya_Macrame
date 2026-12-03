package com.example.lou_araya_macram.data

import com.example.lou_araya_macram.data.local.QuoteEntity
import com.example.lou_araya_macram.data.local.toCustomRequest
import com.example.lou_araya_macram.data.local.toDomain
import com.example.lou_araya_macram.data.local.toEntity
import com.example.lou_araya_macram.data.local.toQuoteEntity
import com.example.lou_araya_macram.data.remote.CampanaDto
import com.example.lou_araya_macram.data.remote.NotificacionDto
import com.example.lou_araya_macram.data.remote.ProductoDto
import com.example.lou_araya_macram.data.remote.RetrofitInstance
import com.example.lou_araya_macram.data.remote.SolicitudDto
import com.example.lou_araya_macram.data.remote.toCampanaDto
import com.example.lou_araya_macram.data.remote.toCollectionCampaign
import com.example.lou_araya_macram.data.remote.toNotificacionDto
import com.example.lou_araya_macram.data.remote.toNotificationItem
import com.example.lou_araya_macram.data.remote.toProduct
import com.example.lou_araya_macram.data.remote.toProductoDto
import com.example.lou_araya_macram.data.remote.toQuoteEntity as dtoToQuoteEntity
import com.example.lou_araya_macram.data.remote.toSolicitudDto
import com.example.lou_araya_macram.data.session.UserSession
import com.example.lou_araya_macram.model.Availability
import com.example.lou_araya_macram.model.Product
import com.example.lou_araya_macram.model.ProductCategory
import com.example.lou_araya_macram.model.QuoteDraft
import com.example.lou_araya_macram.model.UserRole
import com.example.lou_araya_macram.model.gestion.Product as GestionProduct
import com.example.lou_araya_macram.model.gestion.ProductCategory as GestionCategory
import com.example.lou_araya_macram.model.gestion.ProductStatus
import io.kotest.matchers.shouldBe
import java.time.LocalDate
import org.junit.Test

class MappersAndBridgeTest {
    private val product = Product(
        id = "p-1",
        name = "Tapiz",
        description = "Hecho a mano",
        category = ProductCategory.INTERIORES,
        priceClp = 75_000,
        widthCm = 80,
        heightCm = 120,
        materials = "Algodón",
        availability = Availability.DISPONIBLE,
        qrCode = "LAM-007",
        collectionName = "Casa",
        yarnColor = 10,
        backgroundColor = 20,
        imagePath = "/imagenes/producto_tapiz.png",
    )

    @Test
    fun apiModelsMappers_idaYVuelta() {
        val backProduct = product.toProductoDto().toProduct()
        backProduct shouldBe product

        val fallbackProduct = ProductoDto("p-2", "X", "D", "INVALIDA", 1, 1, 1, "M", "INVALIDA", "Q", "C", 0, 0).toProduct()
        fallbackProduct.category shouldBe ProductCategory.INTERIORES
        fallbackProduct.availability shouldBe Availability.DISPONIBLE

        val quote = QuoteEntity("LAM-1", "ana", "p-1", "Boda", "100x200", "Lino", "Crudo", "2026-12-01", "N", "PENDIENTE", 1000L, "Ana", 50000.0, "Ok")
        val backQuote = quote.toSolicitudDto().dtoToQuoteEntity(1000L)
        backQuote shouldBe quote

        val campana = CampanaDto("C1", "T", "D", "MATRIMONIOS", "01/01", "02/01", "PUBLICADA", listOf("p-1"), "Push", 3)
        campana.toCollectionCampaign().toCampanaDto() shouldBe campana

        val notif = NotificacionDto("N1", "T", "M", "PROMOCION", "Ahora", false, "CLIENTE", "C1")
        notif.toNotificationItem().toNotificacionDto() shouldBe notif
    }

    @Test
    fun localMappersYProductBridge_conviertenCorrectamente() {
        product.toEntity().toDomain() shouldBe product

        val gestion = product.toManagementProduct()
        gestion.dimensions shouldBe "80 cm x 120 cm"
        gestion.status shouldBe ProductStatus.ACTIVO

        val rebuilt = gestion.toCatalogProduct(product)
        rebuilt.widthCm shouldBe 80
        rebuilt.heightCm shouldBe 120
        rebuilt.availability shouldBe Availability.DISPONIBLE

        val nuevoGestion = GestionProduct("", "Nuevo", GestionCategory.FESTIVALES, "sin medidas", "Yute", 40000.0, ProductStatus.INACTIVO, "Desc")
        val nuevoCatalogo = nuevoGestion.toCatalogProduct(null)
        nuevoCatalogo.widthCm shouldBe 0
        nuevoCatalogo.availability shouldBe Availability.INACTIVO

        val draft = QuoteDraft("ana", "Ana", "p-1", "Boda", " 100x100 ", " Lino ", " Blanco ", LocalDate.of(2026, 12, 10), " Nota ")
        val qEntity = draft.toEntity("LAM-99", 5000L)
        val custom = qEntity.toCustomRequest()
        custom.clientName shouldBe "Ana"
        custom.toQuoteEntity("ana", 5000L).eventType shouldBe "Boda"
    }

    @Test
    fun userSessionYResolveImageUrl() {
        val session = UserSession()
        session.activeProfileId() shouldBe "cliente.demo"
        session.profileId = "ana@correo.cl"
        session.userName = "Ana"
        session.userEmail = "ana@correo.cl"
        session.setRole(UserRole.ADMINISTRADOR)

        session.activeProfileId() shouldBe "ana@correo.cl"
        session.role.value shouldBe UserRole.ADMINISTRADOR

        session.clear()
        session.userName shouldBe "Cliente"
        session.role.value shouldBe UserRole.CLIENTE

        RetrofitInstance.resolveImageUrl("") shouldBe ""
        RetrofitInstance.resolveImageUrl("https://ejemplo.cl/a.png") shouldBe "https://ejemplo.cl/a.png"
        RetrofitInstance.resolveImageUrl("/imagenes/a.png") shouldBe "http://localhost:8080/imagenes/a.png"
        RetrofitInstance.resolveImageUrl("imagenes/a.png") shouldBe "http://localhost:8080/imagenes/a.png"
    }
}
