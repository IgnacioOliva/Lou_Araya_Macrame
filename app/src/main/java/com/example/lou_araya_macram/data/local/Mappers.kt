package com.example.lou_araya_macram.data.local

import com.example.lou_araya_macram.model.gestion.CustomRequest
import com.example.lou_araya_macram.model.gestion.RequestStatus
import com.example.lou_araya_macram.model.Availability
import com.example.lou_araya_macram.model.Product
import com.example.lou_araya_macram.model.ProductCategory
import com.example.lou_araya_macram.model.QuoteDraft
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

fun ProductEntity.toDomain(): Product = Product(
    id = id,
    name = name,
    description = description,
    category = ProductCategory.valueOf(category),
    priceClp = priceClp,
    widthCm = widthCm,
    heightCm = heightCm,
    materials = materials,
    availability = Availability.valueOf(availability),
    qrCode = qrCode,
    collectionName = collectionName,
    yarnColor = yarnColor,
    backgroundColor = backgroundColor,
    imagePath = imagePath,
)

fun Product.toEntity(): ProductEntity = ProductEntity(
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

fun QuoteDraft.toEntity(id: String, createdAt: Long): QuoteEntity = QuoteEntity(
    id = id,
    profileId = profileId,
    productId = productId,
    eventType = eventType,
    measurements = measurements.trim(),
    material = material.trim(),
    colors = colors.trim(),
    requiredDate = requiredDate.toString(),
    notes = notes.trim(),
    status = RequestStatus.PENDIENTE.name,
    createdAt = createdAt,
    clientName = clientName.trim(),
    estimatedBudget = null,
    adminNotes = "",
)

fun QuoteEntity.toCustomRequest(): CustomRequest = CustomRequest(
    id = id,
    clientName = clientName.ifBlank { profileId },
    clientAlias = profileId,
    eventType = eventType,
    dimensions = measurements,
    material = material,
    preferredColors = colors,
    requiredDate = requiredDate,
    observations = notes,
    status = RequestStatus.entries.firstOrNull { it.name == status } ?: RequestStatus.PENDIENTE,
    estimatedBudget = estimatedBudget,
    adminNotes = adminNotes,
    createdAt = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date(createdAt)),
)

fun CustomRequest.toQuoteEntity(profileId: String, createdAt: Long): QuoteEntity = QuoteEntity(
    id = id,
    profileId = profileId,
    productId = null,
    eventType = eventType,
    measurements = dimensions,
    material = material,
    colors = preferredColors,
    requiredDate = requiredDate,
    notes = observations,
    status = status.name,
    createdAt = createdAt,
    clientName = clientName,
    estimatedBudget = estimatedBudget,
    adminNotes = adminNotes,
)
