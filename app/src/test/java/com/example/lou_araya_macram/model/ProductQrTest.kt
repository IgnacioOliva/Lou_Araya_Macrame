package com.example.lou_araya_macram.model

import io.kotest.assertions.throwables.shouldThrow
import io.kotest.matchers.shouldBe
import org.junit.Test

class ProductQrTest {
    private val sampleProduct = Product(
        id = "p-aura",
        name = "Arco Aura",
        description = "Arco",
        category = ProductCategory.MATRIMONIOS,
        priceClp = 189_000,
        widthCm = 180,
        heightCm = 220,
        materials = "Algodón",
        availability = Availability.A_PEDIDO,
        qrCode = "LAM-001",
        collectionName = "Votos",
        yarnColor = 1,
        backgroundColor = 2,
    )

    @Test
    fun encodeYParse_productoValido() {
        val raw = ProductQr.encode(sampleProduct)
        val payload = ProductQr.parse(raw)

        payload.tipo shouldBe "producto"
        payload.id shouldBe "p-aura"
        payload.codigo shouldBe "LAM-001"
        payload.categoria shouldBe "MATRIMONIOS"
    }

    @Test
    fun collectionYParse_coleccionValida() {
        val raw = ProductQr.collection(ProductCategory.FESTIVALES)
        val payload = ProductQr.parse(raw)

        payload.tipo shouldBe "coleccion"
        payload.categoria shouldBe "FESTIVALES"
        payload.codigo shouldBe ProductCategory.FESTIVALES.qrCode
    }

    @Test
    fun parse_rechazaVacioNoJsonYAppAjena() {
        shouldThrow<CodigoQrNoRelacionadoException> { ProductQr.parse("") }
        shouldThrow<CodigoQrNoRelacionadoException> { ProductQr.parse("no-es-json") }
        shouldThrow<CodigoQrNoRelacionadoException> { ProductQr.parse("""{"app":"otra","tipo":"producto"}""") }
        shouldThrow<CodigoQrNoRelacionadoException> { ProductQr.parse("""{"app":"lou-araya-macrame","tipo":"otro"}""") }
    }
}
