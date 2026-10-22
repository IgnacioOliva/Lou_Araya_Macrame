package com.example.lou_araya_macram.data.remote

import com.example.lou_araya_macram.domain.QuoteDraft
import retrofit2.http.Body
import retrofit2.http.POST

data class QuotePayload(
    val id: String,
    val perfilId: String,
    val productoId: String?,
    val tipoEvento: String,
    val medidas: String,
    val material: String,
    val colores: String,
    val fechaRequerida: String,
    val observaciones: String,
)

data class QuoteAck(
    val id: String,
    val estado: String,
)

interface QuoteApi {
    @POST("api/solicitudes")
    suspend fun crear(@Body solicitud: QuotePayload): QuoteAck
}

object ApiConfig {
    val baseUrl: String = ""
}

fun QuoteDraft.toPayload(id: String): QuotePayload = QuotePayload(
    id = id,
    perfilId = profileId,
    productoId = productId,
    tipoEvento = eventType,
    medidas = measurements.trim(),
    material = material.trim(),
    colores = colors.trim(),
    fechaRequerida = requiredDate.toString(),
    observaciones = notes.trim(),
)
