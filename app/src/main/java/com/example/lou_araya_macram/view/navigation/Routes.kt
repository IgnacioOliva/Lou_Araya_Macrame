package com.example.lou_araya_macram.view.navigation

object Routes {
    const val WELCOME = "welcome"
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val HOME = "home"
    const val MAP = "map"
    const val MANAGEMENT = "management/{screen}"
    const val CATALOG = "catalog"
    const val FAVORITES = "favorites"
    const val SCANNER = "scanner"
    const val DETAIL = "product/{productId}"
    const val EDIT = "product/{productId}/edit"
    const val QUOTE = "quote"
    const val QUOTE_FOR_PRODUCT = "quote/{productId}"

    fun management(screen: String) = "management/$screen"

    fun detail(productId: String) = "product/$productId"

    fun edit(productId: String) = "product/$productId/edit"

    fun quote(productId: String?) = if (productId.isNullOrBlank()) QUOTE else "quote/$productId"
}
