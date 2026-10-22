package com.example.lou_araya_macram.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.lou_araya_macram.ui.LouArayaApp
import com.example.lou_araya_macram.ui.catalog.CatalogScreen
import com.example.lou_araya_macram.ui.detail.ProductDetailScreen
import com.example.lou_araya_macram.ui.detail.ProductEditScreen
import com.example.lou_araya_macram.ui.favorites.FavoritesScreen
import com.example.lou_araya_macram.ui.quote.QuoteRequestScreen
import com.example.lou_araya_macram.ui.scanner.QrScannerScreen

@Composable
fun LouArayaNavHost(navController: NavHostController = rememberNavController()) {
    val navigateTab: (String) -> Unit = { route ->
        navController.navigate(route) {
            popUpTo(Routes.CATALOG) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }
    NavHost(navController = navController, startDestination = Routes.CATALOG) {
        composable(Routes.CATALOG) {
            CatalogScreen(
                onOpenProduct = { navController.navigate(Routes.detail(it)) },
                onEditProduct = { navController.navigate(Routes.edit(it)) },
                onNavigate = navigateTab,
            )
        }
        composable(Routes.FAVORITES) {
            FavoritesScreen(
                onOpenProduct = { navController.navigate(Routes.detail(it)) },
                onQuote = { navController.navigate(Routes.quote(it)) },
                onNavigate = navigateTab,
            )
        }
        composable(Routes.SCANNER) {
            QrScannerScreen(
                onOpenProduct = { navController.navigate(Routes.detail(it)) },
                onOpenCollection = { category ->
                    runCatching {
                        navController.getBackStackEntry(Routes.CATALOG)
                            .savedStateHandle["categoryFilter"] = category.name
                    }
                    val popped = navController.popBackStack(Routes.CATALOG, inclusive = false)
                    if (!popped) {
                        navController.navigate(Routes.CATALOG) { launchSingleTop = true }
                    }
                },
                onNavigate = navigateTab,
            )
        }
        composable(Routes.MANAGEMENT) {
            LouArayaApp()
        }
        composable(
            route = Routes.DETAIL,
            arguments = listOf(navArgument("productId") { type = NavType.StringType }),
        ) {
            ProductDetailScreen(
                onBack = { navController.popBackStack() },
                onEdit = { navController.navigate(Routes.edit(it)) },
                onQuote = { navController.navigate(Routes.quote(it)) },
            )
        }
        composable(
            route = Routes.EDIT,
            arguments = listOf(navArgument("productId") { type = NavType.StringType }),
        ) {
            ProductEditScreen(onBack = { navController.popBackStack() })
        }
        composable(Routes.QUOTE) {
            QuoteRequestScreen(
                onBack = { navController.popBackStack() },
                onOpenCatalog = {
                    val popped = navController.popBackStack(Routes.CATALOG, inclusive = false)
                    if (!popped) navController.navigate(Routes.CATALOG)
                },
                onOpenProduct = { navController.navigate(Routes.detail(it)) },
            )
        }
        composable(
            route = Routes.QUOTE_FOR_PRODUCT,
            arguments = listOf(navArgument("productId") { type = NavType.StringType }),
        ) {
            QuoteRequestScreen(
                onBack = { navController.popBackStack() },
                onOpenCatalog = {
                    val popped = navController.popBackStack(Routes.CATALOG, inclusive = false)
                    if (!popped) navController.navigate(Routes.CATALOG)
                },
                onOpenProduct = { navController.navigate(Routes.detail(it)) },
            )
        }
    }
}
