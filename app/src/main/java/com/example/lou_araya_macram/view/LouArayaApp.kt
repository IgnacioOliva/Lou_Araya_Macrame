package com.example.lou_araya_macram.view

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.lou_araya_macram.data.toManagementProduct
import com.example.lou_araya_macram.model.UserRole as SessionRole
import com.example.lou_araya_macram.model.gestion.UserRole
import com.example.lou_araya_macram.view.screens.*
import com.example.lou_araya_macram.view.theme.Lou_Araya_MacraméTheme
import com.example.lou_araya_macram.viewmodel.CampaignViewModel
import com.example.lou_araya_macram.viewmodel.NotificationViewModel
import com.example.lou_araya_macram.viewmodel.ProductManagementViewModel
import com.example.lou_araya_macram.viewmodel.ProfileViewModel
import com.example.lou_araya_macram.viewmodel.RequestManagementViewModel

enum class LouArayaScreen(
    val title: String,
    val icon: ImageVector,
    val screenNumber: String
) {
    PRODUCT_MANAGEMENT("Productos", Icons.Default.GridOn, "11"),
    CAMPAIGN_MANAGEMENT("Campañas", Icons.Default.Campaign, "12"),
    REQUEST_MANAGEMENT("Solicitudes", Icons.AutoMirrored.Filled.Assignment, "13"),
    NOTIFICATIONS("Avisos", Icons.Default.Notifications, "14"),
    PROFILE_SETTINGS("Perfil", Icons.Default.Person, "15")
}

@Composable
fun LouArayaApp(
    initialScreen: LouArayaScreen = LouArayaScreen.PRODUCT_MANAGEMENT,
    onExit: () -> Unit = {},
    onLogout: () -> Unit = {},
) {
    val container = LocalAppContainer.current
    val session = container.session
    val sessionRole by session.role.collectAsStateWithLifecycle()
    val productosVm: ProductManagementViewModel = viewModel(factory = ProductManagementViewModel.factory(container))
    val solicitudesVm: RequestManagementViewModel = viewModel(factory = RequestManagementViewModel.factory(container))
    val perfilVm: ProfileViewModel = viewModel(factory = ProfileViewModel.factory(container))
    val campanasVm: CampaignViewModel = viewModel(factory = CampaignViewModel.factory(container))
    val avisosVm: NotificationViewModel = viewModel(factory = NotificationViewModel.factory(container))
    val domainProducts by productosVm.productos.collectAsStateWithLifecycle()
    val productList = domainProducts.map { it.toManagementProduct() }
    val requestList by solicitudesVm.solicitudes.collectAsStateWithLifecycle()
    val activeUserProfile by perfilVm.profile.collectAsStateWithLifecycle()
    var currentScreen by remember { mutableStateOf(initialScreen) }

    val activeRole = if (sessionRole == SessionRole.ADMINISTRADOR) {
        UserRole.ADMINISTRADOR
    } else {
        UserRole.CLIENTE
    }

    Lou_Araya_MacraméTheme(darkTheme = activeUserProfile.darkThemeEnabled) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            bottomBar = {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    tonalElevation = 6.dp
                ) {
                    // Vuelve al menú principal de la app
                    NavigationBarItem(
                        selected = false,
                        onClick = onExit,
                        icon = { Icon(imageVector = Icons.Default.Home, contentDescription = "Inicio") },
                        label = { Text(text = "Inicio", style = MaterialTheme.typography.labelSmall) }
                    )
                    // Avisos no va en la barra: se abre solo desde la campana del inicio
                    LouArayaScreen.entries.filter { it != LouArayaScreen.NOTIFICATIONS }.forEach { screen ->
                        val selected = currentScreen == screen
                        NavigationBarItem(
                            selected = selected,
                            onClick = { currentScreen = screen },
                            icon = { Icon(imageVector = screen.icon, contentDescription = screen.title) },
                            label = {
                                Text(
                                    text = screen.title,
                                    style = MaterialTheme.typography.labelSmall
                                )
                            }
                        )
                    }
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                when (currentScreen) {
                    LouArayaScreen.PRODUCT_MANAGEMENT -> {
                        Screen11ProductManagement(
                            productList = productList,
                            activeRole = activeRole,
                            onSaveProduct = productosVm::guardar,
                            onToggleStatus = productosVm::cambiarEstado,
                        )
                    }

                    LouArayaScreen.CAMPAIGN_MANAGEMENT -> {
                        Screen12CampaignManagement(
                            campaignList = campanasVm.campaigns,
                            productList = productList,
                            activeRole = activeRole,
                            onSendPushNotification = avisosVm::publicarPromocion,
                            onSaveCampaign = campanasVm::sincronizarCampana,
                        )
                    }

                    LouArayaScreen.REQUEST_MANAGEMENT -> {
                        Screen13RequestManagement(
                            requestList = requestList,
                            activeRole = activeRole,
                            onCreate = solicitudesVm::crear,
                            onUpdate = solicitudesVm::actualizar,
                        )
                    }

                    LouArayaScreen.NOTIFICATIONS -> {
                        Screen14Notifications(
                            notificationList = avisosVm.notifications,
                            activeRole = activeRole,
                            onNavigateToRelated = { entityId ->
                                if (entityId?.startsWith("REQ") == true) {
                                    currentScreen = LouArayaScreen.REQUEST_MANAGEMENT
                                } else if (entityId?.startsWith("CAMP") == true) {
                                    currentScreen = LouArayaScreen.CAMPAIGN_MANAGEMENT
                                }
                            },
                            onUpdateNotification = avisosVm::sincronizarActualizacion,
                            onDeleteNotification = avisosVm::sincronizarEliminacion,
                        )
                    }

                    LouArayaScreen.PROFILE_SETTINGS -> {
                        Screen15ProfileSettings(
                            userProfile = activeUserProfile,
                            onUpdateProfile = perfilVm::save,
                            activeRole = activeRole,
                            onLogout = {
                                currentScreen = LouArayaScreen.PRODUCT_MANAGEMENT
                                onLogout()
                            }
                        )
                    }
                }
            }
        }
    }
}
