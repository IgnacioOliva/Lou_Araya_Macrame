package com.example.lou_araya_macram.data.local

import com.example.lou_araya_macram.domain.Availability
import com.example.lou_araya_macram.domain.Product
import com.example.lou_araya_macram.domain.ProductCategory
import com.example.lou_araya_macram.domain.QuoteDraft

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
    status = "Registrada",
    createdAt = createdAt,
)
