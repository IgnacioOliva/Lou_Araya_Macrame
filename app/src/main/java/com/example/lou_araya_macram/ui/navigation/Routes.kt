package com.example.lou_araya_macram.ui.navigation

object Routes {
    const val CATALOG = "catalog"
    const val FAVORITES = "favorites"
    const val SCANNER = "scanner"
    const val DETAIL = "product/{productId}"
    const val EDIT = "product/{productId}/edit"
    const val QUOTE = "quote"
    const val QUOTE_FOR_PRODUCT = "quote/{productId}"
    const val MANAGEMENT = "management"

    fun detail(productId: String) = "product/$productId"

    fun edit(productId: String) = "product/$productId/edit"

    fun quote(productId: String?) = if (productId.isNullOrBlank()) QUOTE else "quote/$productId"
}
