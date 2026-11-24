package com.example.lou_araya_macram.data

import com.example.lou_araya_macram.model.Availability
import com.example.lou_araya_macram.model.Product as CatalogProduct
import com.example.lou_araya_macram.model.ProductCategory as CatalogCategory
import com.example.lou_araya_macram.model.gestion.Product
import com.example.lou_araya_macram.model.gestion.ProductCategory
import com.example.lou_araya_macram.model.gestion.ProductStatus

fun CatalogProduct.toManagementProduct(): Product {
    val status = when (availability) {
        Availability.DISPONIBLE -> ProductStatus.ACTIVO
        Availability.A_PEDIDO -> ProductStatus.A_PEDIDO
        Availability.INACTIVO -> ProductStatus.INACTIVO
    }
    val category = ProductCategory.entries.firstOrNull { it.name == this.category.name }
        ?: ProductCategory.INTERIORES
    return Product(
        id = id,
        name = name,
        category = category,
        dimensions = "$widthCm cm x $heightCm cm",
        material = materials,
        price = priceClp.toDouble(),
        status = status,
        description = description,
        imageUrl = imagePath,
    )
}

fun Product.toCatalogProduct(existing: CatalogProduct?): CatalogProduct {
    val (width, height) = parseDimensions(dimensions)
    val category = CatalogCategory.entries.firstOrNull { it.name == this.category.name }
        ?: CatalogCategory.INTERIORES
    val availability = when (status) {
        ProductStatus.ACTIVO -> Availability.DISPONIBLE
        ProductStatus.A_PEDIDO -> Availability.A_PEDIDO
        ProductStatus.INACTIVO -> Availability.INACTIVO
    }
    return CatalogProduct(
        id = existing?.id ?: id.ifBlank { "p-${System.currentTimeMillis()}" },
        name = name.trim(),
        description = description.trim(),
        category = category,
        priceClp = price.toInt(),
        widthCm = width,
        heightCm = height,
        materials = material.trim(),
        availability = availability,
        qrCode = existing?.qrCode ?: "LAM-${(System.currentTimeMillis() % 100000).toString().padStart(5, '0')}",
        collectionName = existing?.collectionName ?: category.label,
        yarnColor = existing?.yarnColor ?: 0xFFF3E6D4.toInt(),
        backgroundColor = existing?.backgroundColor ?: 0xFF6E3B2E.toInt(),
        imagePath = imageUrl,
    )
}

private fun parseDimensions(raw: String): Pair<Int, Int> {
    val match = Regex("(\\d+)\\D+(\\d+)").find(raw)
    val width = match?.groupValues?.getOrNull(1)?.toIntOrNull() ?: 0
    val height = match?.groupValues?.getOrNull(2)?.toIntOrNull() ?: 0
    return width to height
}
