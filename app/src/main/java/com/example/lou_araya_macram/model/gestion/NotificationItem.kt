package com.example.lou_araya_macram.model.gestion

enum class NotificationType(val label: String) {
    PROMOCION("Promoción"),
    SOLICITUD("Solicitud"),
    EVENTO("Feria / Evento"),
    SISTEMA("Sistema")
}

data class NotificationItem(
    val id: String,
    val title: String,
    val message: String,
    val type: NotificationType,
    val timestamp: String,
    val isRead: Boolean = false,
    val targetRole: UserRole = UserRole.CLIENTE,
    val relatedEntityId: String? = null
)
