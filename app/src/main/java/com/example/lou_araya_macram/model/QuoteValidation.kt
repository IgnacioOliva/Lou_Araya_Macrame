package com.example.lou_araya_macram.model

import java.time.LocalDate

object QuoteOptions {
    val eventTypes = listOf(
        "Matrimonio",
        "Festival",
        "Decoración interior",
        "Evento corporativo",
        "Otro",
    )
    val materials = listOf("Algodón", "Yute", "Lino", "Lana", "Combinado")
}

data class QuoteInput(
    val eventType: String,
    val measurements: String,
    val material: String,
    val colors: String,
    val requiredDate: LocalDate?,
    val notes: String,
)

data class QuoteErrors(
    val eventType: String? = null,
    val measurements: String? = null,
    val material: String? = null,
    val colors: String? = null,
    val requiredDate: String? = null,
    val notes: String? = null,
) {
    val isValid: Boolean
        get() = eventType == null &&
            measurements == null &&
            material == null &&
            colors == null &&
            requiredDate == null &&
            notes == null
}

data class QuoteDraft(
    val profileId: String,
    val clientName: String,
    val productId: String?,
    val eventType: String,
    val measurements: String,
    val material: String,
    val colors: String,
    val requiredDate: LocalDate,
    val notes: String,
)

fun validateQuote(input: QuoteInput, today: LocalDate): QuoteErrors {
    return QuoteErrors(
        eventType = if (input.eventType.isBlank()) "Elige el tipo de evento." else null,
        measurements = when {
            input.measurements.isBlank() -> "Indica las medidas."
            input.measurements.trim().length < 3 -> "Describe las medidas con un poco más de detalle."
            else -> null
        },
        material = if (input.material.isBlank()) "Indica el material." else null,
        colors = if (input.colors.isBlank()) "Indica los colores." else null,
        requiredDate = when {
            input.requiredDate == null -> "Elige la fecha en que lo necesitas."
            input.requiredDate.isBefore(today) -> "La fecha debe ser hoy o posterior."
            else -> null
        },
        notes = if (input.notes.length > 400) {
            "Las observaciones pueden tener hasta 400 caracteres."
        } else {
            null
        },
    )
}
