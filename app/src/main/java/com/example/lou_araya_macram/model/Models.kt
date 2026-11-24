package com.example.lou_araya_macram.model

enum class UserRole {
    CLIENTE,
    ADMINISTRADOR,
}

enum class ProductCategory(val label: String, val qrCode: String) {
    MATRIMONIOS("Matrimonios", "COL-MATRIMONIOS"),
    FESTIVALES("Festivales", "COL-FESTIVALES"),
    INTERIORES("Interiores", "COL-INTERIORES"),
    MUEBLES_ESPECIALES("Piezas Especiales", "COL-ESPECIALES"),
}

enum class Availability(val label: String, val explanation: String) {
    DISPONIBLE(
        label = "Disponible",
        explanation = "Pieza disponible. Puedes guardarla o pedir una versión personalizada.",
    ),
    A_PEDIDO(
        label = "Confeccionado a pedido",
        explanation = "Este diseño no está en stock: se teje según las medidas y los colores que indiques.",
    ),
    INACTIVO(
        label = "Desactivado",
        explanation = "Esta pieza no se publica en el catálogo.",
    ),
}

data class Product(
    val id: String,
    val name: String,
    val description: String,
    val category: ProductCategory,
    val priceClp: Int,
    val widthCm: Int,
    val heightCm: Int,
    val materials: String,
    val availability: Availability,
    val qrCode: String,
    val collectionName: String,
    val yarnColor: Int,
    val backgroundColor: Int,
    val imagePath: String = "",
)

sealed interface ScanOutcome {
    data class ProductFound(val productId: String) : ScanOutcome

    data class CollectionFound(val category: ProductCategory) : ScanOutcome

    data class NotFound(val code: String) : ScanOutcome

    data class NotRelated(val message: String) : ScanOutcome
}
