package com.example.lou_araya_macram.view.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.lou_araya_macram.model.UserRole
import com.example.lou_araya_macram.view.LocalAppContainer
import com.example.lou_araya_macram.view.LouArayaApp
import com.example.lou_araya_macram.view.LouArayaScreen
import com.example.lou_araya_macram.view.auth.LoginScreen
import com.example.lou_araya_macram.view.auth.RegisterScreen
import com.example.lou_araya_macram.view.auth.WelcomeScreen
import com.example.lou_araya_macram.view.catalog.CatalogScreen
import com.example.lou_araya_macram.view.detail.ProductDetailScreen
import com.example.lou_araya_macram.view.detail.ProductEditScreen
import com.example.lou_araya_macram.view.favorites.FavoritesScreen
import com.example.lou_araya_macram.view.home.HomeScreen
import com.example.lou_araya_macram.view.map.MapScreen
import com.example.lou_araya_macram.view.quote.QuoteRequestScreen
import com.example.lou_araya_macram.view.scanner.QrScannerScreen

@Composable
fun LouArayaNavHost(navController: NavHostController = rememberNavController()) {
    val container = LocalAppContainer.current
    val session = container.session
    val role by session.role.collectAsStateWithLifecycle()

    // Navegación entre pestañas de la barra inferior (Inicio, Catálogo, Favoritos, Mapa, Escanear)
    val navigateTab: (String) -> Unit = { route ->
        navController.navigate(route) {
            popUpTo(Routes.HOME) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    NavHost(navController = navController, startDestination = Routes.WELCOME) {
        // ---------- Autenticación ----------
        composable(Routes.WELCOME) {
            WelcomeScreen(
                onNavigateToLogin = { navController.navigate(Routes.LOGIN) },
                onNavigateToRegister = { navController.navigate(Routes.REGISTER) },
            )
        }
        composable(Routes.REGISTER) {
            RegisterScreen(
                onNavigateBack = { navController.popBackStack() },
                onNavigateToLogin = { navController.navigate(Routes.LOGIN) },
                onRegisterSuccess = {
                    navController.navigate(Routes.LOGIN) { popUpTo(Routes.WELCOME) }
                },
            )
        }
        composable(Routes.LOGIN) {
            LoginScreen(
                onNavigateBack = { navController.popBackStack() },
                onNavigateToRegister = { navController.navigate(Routes.REGISTER) },
                onLoginSuccess = { userName, selectedRole, userEmail ->
                    session.userName = userName.ifBlank { "Cliente" }
                    session.userEmail = userEmail
                    session.profileId = userEmail
                    session.setRole(
                        if (selectedRole == "ADMIN") UserRole.ADMINISTRADOR else UserRole.CLIENTE,
                    )
                    navController.navigate(Routes.HOME) {
                        popUpTo(Routes.WELCOME) { inclusive = true }
                    }
                },
            )
        }

        // ---------- Inicio y mapa ----------
        composable(Routes.HOME) {
            HomeScreen(
                userName = session.userName,
                role = role,
                onNavigate = navigateTab,
                onNavigateToMap = { navigateTab(Routes.MAP) },
                onNavigateToCatalog = { navigateTab(Routes.CATALOG) },
                onNavigateToScanner = { navigateTab(Routes.SCANNER) },
                onNavigateToQuote = { navController.navigate(Routes.quote(null)) },
                onNavigateToManagement = {
                    navController.navigate(Routes.management(LouArayaScreen.PRODUCT_MANAGEMENT.name))
                },
                onNavigateToProfile = {
                    navController.navigate(Routes.management(LouArayaScreen.PROFILE_SETTINGS.name))
                },
                onNavigateToNotifications = {
                    navController.navigate(Routes.management(LouArayaScreen.NOTIFICATIONS.name))
                },
            )
        }
        composable(
            route = Routes.MANAGEMENT,
            arguments = listOf(navArgument("screen") { type = NavType.StringType }),
        ) { entry ->
            // Pantallas 11 a 15 (productos, campañas, solicitudes, avisos y perfil)
            val start = runCatching {
                LouArayaScreen.valueOf(entry.arguments?.getString("screen").orEmpty())
            }.getOrDefault(LouArayaScreen.PRODUCT_MANAGEMENT)
            LouArayaApp(
                initialScreen = start,
                onExit = { navController.popBackStack() },
                onLogout = {
                    session.clear()
                    navController.navigate(Routes.WELCOME) { popUpTo(0) }
                },
            )
        }
        composable(Routes.MAP) {
            MapScreen(
                role = role,
                onNavigateBack = { navigateTab(Routes.HOME) },
                onNavigate = navigateTab,
            )
        }

        // ---------- Catálogo, favoritos, escáner, detalle y cotización ----------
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
                    // Si el catálogo ya está en la pila, se le pasa el filtro antes de volver a él.
                    runCatching {
                        navController.getBackStackEntry(Routes.CATALOG)
                            .savedStateHandle["categoryFilter"] = category.name
                    }
                    val popped = navController.popBackStack(Routes.CATALOG, inclusive = false)
                    if (!popped) {
                        // Venimos de otra pestaña (p. ej. Inicio): se abre el catálogo y luego se aplica el filtro.
                        navController.navigate(Routes.CATALOG) { launchSingleTop = true }
                        runCatching {
                            navController.getBackStackEntry(Routes.CATALOG)
                                .savedStateHandle["categoryFilter"] = category.name
                        }
                    }
                },
                onNavigate = navigateTab,
            )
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
                onOpenCatalog = { openCatalog(navController) },
                onOpenProduct = { navController.navigate(Routes.detail(it)) },
            )
        }
        composable(
            route = Routes.QUOTE_FOR_PRODUCT,
            arguments = listOf(navArgument("productId") { type = NavType.StringType }),
        ) {
            QuoteRequestScreen(
                onBack = { navController.popBackStack() },
                onOpenCatalog = { openCatalog(navController) },
                onOpenProduct = { navController.navigate(Routes.detail(it)) },
            )
        }
    }
}

private fun openCatalog(navController: NavHostController) {
    val popped = navController.popBackStack(Routes.CATALOG, inclusive = false)
    if (!popped) navController.navigate(Routes.CATALOG) { launchSingleTop = true }
}
