package com.example.lou_araya_macram.model.gestion

enum class ProductCategory(val displayName: String) {
    MATRIMONIOS("Matrimonios"),
    FESTIVALES("Festivales"),
    INTERIORES("Decoración Interior"),
    MUEBLES_ESPECIALES("Piezas Especiales");

    companion object {
        fun fromDisplayName(name: String): ProductCategory {
            return entries.find { it.displayName.equals(name, ignoreCase = true) } ?: INTERIORES
        }
    }
}

enum class ProductStatus(val label: String) {
    ACTIVO("Disponible / Activo"),
    INACTIVO("Desactivado"),
    A_PEDIDO("Confección a Pedido")
}

data class Product(
    val id: String,
    val name: String,
    val category: ProductCategory,
    val dimensions: String,
    val material: String,
    val price: Double,
    val status: ProductStatus = ProductStatus.ACTIVO,
    val description: String = "",
    val imageUrl: String = "",
    val availableStock: Int = 1
)
