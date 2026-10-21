package com.example.louarayamacrame.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.louarayamacrame.ui.HomeScreen
import com.example.louarayamacrame.ui.auth.LoginScreen
import com.example.louarayamacrame.ui.auth.RegisterScreen
import com.example.louarayamacrame.ui.auth.WelcomeScreen
import com.example.louarayamacrame.ui.map.MapScreen

@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = "welcome"
    ) {
        // Pantalla 1: Bienvenida
        composable(route = "welcome") {
            WelcomeScreen(
                onNavigateToLogin = {
                    navController.navigate("login")
                },
                onNavigateToRegister = {
                    navController.navigate("register")
                }
            )
        }

        // Pantalla 2: Registro de Cliente
        composable(route = "register") {
            RegisterScreen(
                onNavigateBack = {
                    navController.popBackStack()
                },
                onNavigateToLogin = {
                    navController.navigate("login")
                },
                onRegisterSuccess = {
                    // Al registrarse con éxito, va al Login
                    navController.navigate("login") {
                        popUpTo("welcome")
                    }
                }
            )
        }

        // Pantalla 3: Inicio de Sesión
        composable(route = "login") {
            LoginScreen(
                onNavigateBack = {
                    navController.popBackStack()
                },
                onNavigateToRegister = {
                    navController.navigate("register")
                },
                onLoginSuccess = { userName ->
                    // Al iniciar sesión, navega al Dashboard (HomeScreen)
                    val name = if (userName.isBlank()) "Cliente" else userName
                    navController.navigate("home/$name") {
                        popUpTo("welcome") { inclusive = true }
                    }
                }
            )
        }

        // Pantalla 4 Principal: Dashboard de Cliente (HomeScreen)
        composable(
            route = "home/{userName}",
            arguments = listOf(navArgument("userName") { type = NavType.StringType })
        ) { backStackEntry ->
            val userName = backStackEntry.arguments?.getString("userName") ?: "Cliente"
            HomeScreen(
                userName = userName,
                onLogout = {
                    // Cierra sesión y vuelve a la pantalla de bienvenida
                    navController.navigate("welcome") {
                        popUpTo(0)
                    }
                },
                onNavigateToMap = {
                    // Navega a la Pantalla de Mapa
                    navController.navigate("map")
                }
            )
        }

        // Pantalla 5: Mapa (OpenStreetMap)
        composable(route = "map") {
            MapScreen(
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
    }
}