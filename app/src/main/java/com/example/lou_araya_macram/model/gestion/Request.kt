package com.example.lou_araya_macram.model.gestion

enum class RequestStatus(val displayName: String) {
    PENDIENTE("Pendiente"),
    EN_COTIZACION("En Cotización"),
    APROBADA("Aprobada"),
    EN_PROCESO("En Proceso"),
    COMPLETADA("Completada"),
    RECHAZADA("Rechazada")
}

data class CustomRequest(
    val id: String,
    val clientName: String,
    val clientAlias: String,
    val eventType: String, // e.g. Matrimonio, Evento Corporativo, Festival
    val dimensions: String,
    val material: String,
    val preferredColors: String,
    val requiredDate: String,
    val observations: String,
    val status: RequestStatus = RequestStatus.PENDIENTE,
    val estimatedBudget: Double? = null,
    val adminNotes: String = "",
    val createdAt: String = "15/10/2025"
)
