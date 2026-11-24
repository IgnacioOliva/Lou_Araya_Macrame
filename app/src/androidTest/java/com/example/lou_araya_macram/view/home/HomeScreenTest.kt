package com.example.lou_araya_macram.view.home

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import com.example.lou_araya_macram.data.local.SampleCatalog
import com.example.lou_araya_macram.model.UserRole
import com.example.lou_araya_macram.view.theme.Lou_Araya_MacraméTheme
import org.junit.Rule
import org.junit.Test

class HomeScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun conDatos_muestraLaPieza() {
        val producto = SampleCatalog.products.first()
        composeRule.setContent {
            Lou_Araya_MacraméTheme {
                HomeScreenContent(
                    userName = "María",
                    role = UserRole.CLIENTE,
                    products = listOf(producto),
                    onNavigate = {},
                    onNavigateToMap = {},
                    onNavigateToCatalog = {},
                    onNavigateToScanner = {},
                    onNavigateToQuote = {},
                    onNavigateToManagement = {},
                    onNavigateToProfile = {},
                    onNavigateToNotifications = {},
                )
            }
        }

        composeRule.onNodeWithText("María", substring = true).assertIsDisplayed()
        composeRule.onNodeWithText(producto.name).assertIsDisplayed()
    }

    @Test
    fun siFallaLaRed_muestraElError() {
        composeRule.setContent {
            Lou_Araya_MacraméTheme {
                HomeScreenContent(
                    userName = "María",
                    role = UserRole.CLIENTE,
                    products = emptyList(),
                    errorMessage = "No se pudieron cargar los productos: Sin conexión",
                    onNavigate = {},
                    onNavigateToMap = {},
                    onNavigateToCatalog = {},
                    onNavigateToScanner = {},
                    onNavigateToQuote = {},
                    onNavigateToManagement = {},
                    onNavigateToProfile = {},
                    onNavigateToNotifications = {},
                )
            }
        }

        composeRule.onNodeWithText("Reintentar").assertIsDisplayed()
    }
}
