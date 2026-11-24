package com.example.lou_araya_macram.model

import org.json.JSONObject

class CodigoQrNoRelacionadoException(
    message: String = "Este código no corresponde a un producto de Lou Araya Macramé.",
) : Exception(message)

data class QrPayload(
    val tipo: String,
    val id: String,
    val codigo: String,
    val categoria: String,
)

object ProductQr {
    const val APP = "lou-araya-macrame"

    fun encode(product: Product): String = JSONObject()
        .put("app", APP)
        .put("tipo", "producto")
        .put("id", product.id)
        .put("nombre", product.name)
        .put("categoria", product.category.name)
        .put("precioClp", product.priceClp)
        .put("anchoCm", product.widthCm)
        .put("altoCm", product.heightCm)
        .put("material", product.materials)
        .put("codigo", product.qrCode)
        .toString()

    fun collection(category: ProductCategory): String = JSONObject()
        .put("app", APP)
        .put("tipo", "coleccion")
        .put("categoria", category.name)
        .put("nombre", category.label)
        .put("codigo", category.qrCode)
        .toString()

    fun parse(raw: String): QrPayload {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) throw CodigoQrNoRelacionadoException()
        val json = try {
            JSONObject(trimmed)
        } catch (_: Exception) {
            throw CodigoQrNoRelacionadoException()
        }
        val app = json.optString("app")
        val tipo = json.optString("tipo")
        if (app != APP || (tipo != "producto" && tipo != "coleccion")) {
            throw CodigoQrNoRelacionadoException()
        }
        return QrPayload(
            tipo = tipo,
            id = json.optString("id"),
            codigo = json.optString("codigo"),
            categoria = json.optString("categoria"),
        )
    }
}
