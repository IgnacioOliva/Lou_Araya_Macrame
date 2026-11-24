package com.example.lou_araya_macram.view.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.lou_araya_macram.model.UserRole
import com.example.lou_araya_macram.view.navigation.Routes

@Composable
fun LouBottomBar(
    role: UserRole,
    currentRoute: String,
    onNavigate: (String) -> Unit,
) {
    val tabs = buildList {
        add(Tab(Routes.HOME, "Inicio", Icons.Filled.Home))
        add(Tab(Routes.CATALOG, "Catálogo", Icons.Filled.GridView))
        if (role == UserRole.CLIENTE) {
            add(Tab(Routes.FAVORITES, "Favoritos", Icons.Filled.FavoriteBorder))
        }
        add(Tab(Routes.MAP, "Mapa", Icons.Filled.LocationOn))
        add(Tab(Routes.SCANNER, "Escanear", Icons.Filled.QrCodeScanner))
    }
    NavigationBar {
        tabs.forEach { tab ->
            NavigationBarItem(
                selected = currentRoute == tab.route,
                onClick = { onNavigate(tab.route) },
                icon = { Icon(tab.icon, contentDescription = tab.label) },
                label = { Text(tab.label) },
            )
        }
    }
}

private data class Tab(
    val route: String,
    val label: String,
    val icon: ImageVector,
)
