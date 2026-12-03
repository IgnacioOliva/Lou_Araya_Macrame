package com.example.lou_araya_macram.data.remote

import com.example.lou_araya_macram.data.local.QuoteEntity
import com.example.lou_araya_macram.model.Availability
import com.example.lou_araya_macram.model.Product
import com.example.lou_araya_macram.model.ProductCategory
import com.example.lou_araya_macram.model.gestion.CampaignStatus
import com.example.lou_araya_macram.model.gestion.CollectionCampaign
import com.example.lou_araya_macram.model.gestion.NotificationItem
import com.example.lou_araya_macram.model.gestion.NotificationType
import com.example.lou_araya_macram.model.gestion.ProductCategory as GestionCategory
import com.example.lou_araya_macram.model.gestion.UserRole as GestionRole

data class ProductoDto(
    val id: String,
    val name: String,
    val description: String,
    val category: String,
    val priceClp: Int,
    val widthCm: Int,
    val heightCm: Int,
    val materials: String,
    val availability: String,
    val qrCode: String,
    val collectionName: String,
    val yarnColor: Int,
    val backgroundColor: Int,
    val imagePath: String = "",
)

data class SolicitudDto(
    val id: String,
    val profileId: String,
    val productId: String?,
    val eventType: String,
    val measurements: String,
    val material: String,
    val colors: String,
    val requiredDate: String,
    val notes: String,
    val status: String,
    val clientName: String = "",
    val estimatedBudget: Double? = null,
    val adminNotes: String = "",
)

data class UsuarioDto(
    val id: Long,
    val name: String,
    val email: String,
    val phone: String = "",
    val address: String = "",
    val role: String = "CLIENT",
)

data class RegistroUsuarioRequest(
    val name: String,
    val email: String,
    val phone: String,
    val passwordHash: String,
    val address: String = "",
)

data class LoginUsuarioRequest(
    val email: String,
    val passwordHash: String,
    val selectedRole: String,
)

data class ActualizarPerfilRequest(
    val name: String,
    val email: String,
    val phone: String,
    val address: String = "",
)

data class CampanaDto(
    val id: String,
    val title: String,
    val description: String,
    val category: String,
    val startDate: String,
    val endDate: String,
    val status: String,
    val associatedProductIds: List<String> = emptyList(),
    val promoPushMessage: String = "",
    val pushSentCount: Int = 0,
)

data class NotificacionDto(
    val id: String,
    val title: String,
    val message: String,
    val type: String,
    val timestamp: String,
    val isRead: Boolean = false,
    val targetRole: String = "CLIENTE",
    val relatedEntityId: String? = null,
)

data class EventoMapaDto(
    val id: Int,
    val nombre: String,
    val tipo: String,
    val fecha: String,
    val lugar: String,
    val etiquetas: List<String> = emptyList(),
    val latitud: Double,
    val longitud: Double,
    val imagenUrl: String = "",
)

fun Product.toProductoDto(): ProductoDto = ProductoDto(
    id = id,
    name = name,
    description = description,
    category = category.name,
    priceClp = priceClp,
    widthCm = widthCm,
    heightCm = heightCm,
    materials = materials,
    availability = availability.name,
    qrCode = qrCode,
    collectionName = collectionName,
    yarnColor = yarnColor,
    backgroundColor = backgroundColor,
    imagePath = imagePath,
)

fun ProductoDto.toProduct(): Product = Product(
    id = id,
    name = name,
    description = description,
    category = runCatching { ProductCategory.valueOf(category) }.getOrDefault(ProductCategory.INTERIORES),
    priceClp = priceClp,
    widthCm = widthCm,
    heightCm = heightCm,
    materials = materials,
    availability = runCatching { Availability.valueOf(availability) }.getOrDefault(Availability.DISPONIBLE),
    qrCode = qrCode,
    collectionName = collectionName,
    yarnColor = yarnColor,
    backgroundColor = backgroundColor,
    imagePath = imagePath,
)

fun QuoteEntity.toSolicitudDto(): SolicitudDto = SolicitudDto(
    id = id,
    profileId = profileId,
    productId = productId,
    eventType = eventType,
    measurements = measurements,
    material = material,
    colors = colors,
    requiredDate = requiredDate,
    notes = notes,
    status = status,
    clientName = clientName,
    estimatedBudget = estimatedBudget,
    adminNotes = adminNotes,
)

fun SolicitudDto.toQuoteEntity(createdAt: Long): QuoteEntity = QuoteEntity(
    id = id,
    profileId = profileId,
    productId = productId,
    eventType = eventType,
    measurements = measurements,
    material = material,
    colors = colors,
    requiredDate = requiredDate,
    notes = notes,
    status = status,
    createdAt = createdAt,
    clientName = clientName,
    estimatedBudget = estimatedBudget,
    adminNotes = adminNotes,
)

fun CampanaDto.toCollectionCampaign(): CollectionCampaign = CollectionCampaign(
    id = id,
    title = title,
    description = description,
    category = runCatching { GestionCategory.valueOf(category) }.getOrDefault(GestionCategory.INTERIORES),
    startDate = startDate,
    endDate = endDate,
    status = runCatching { CampaignStatus.valueOf(status) }.getOrDefault(CampaignStatus.PUBLICADA),
    associatedProductIds = associatedProductIds,
    promoPushMessage = promoPushMessage,
    pushSentCount = pushSentCount,
)

fun CollectionCampaign.toCampanaDto(): CampanaDto = CampanaDto(
    id = id,
    title = title,
    description = description,
    category = category.name,
    startDate = startDate,
    endDate = endDate,
    status = status.name,
    associatedProductIds = associatedProductIds,
    promoPushMessage = promoPushMessage,
    pushSentCount = pushSentCount,
)

fun NotificacionDto.toNotificationItem(): NotificationItem = NotificationItem(
    id = id,
    title = title,
    message = message,
    type = runCatching { NotificationType.valueOf(type) }.getOrDefault(NotificationType.PROMOCION),
    timestamp = timestamp,
    isRead = isRead,
    targetRole = runCatching { GestionRole.valueOf(targetRole) }.getOrDefault(GestionRole.CLIENTE),
    relatedEntityId = relatedEntityId,
)

fun NotificationItem.toNotificacionDto(): NotificacionDto = NotificacionDto(
    id = id,
    title = title,
    message = message,
    type = type.name,
    timestamp = timestamp,
    isRead = isRead,
    targetRole = targetRole.name,
    relatedEntityId = relatedEntityId,
)
