package com.example.lou_araya_macram.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.example.lou_araya_macram.data.*
import com.example.lou_araya_macram.ui.screens.*
import com.example.lou_araya_macram.ui.theme.Lou_Araya_MacraméTheme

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
fun LouArayaApp() {
    // Shared State initialized with Mock Data
    val productList = remember { mutableStateListOf(*MockData.sampleProducts.toTypedArray()) }
    val campaignList = remember { mutableStateListOf(*MockData.sampleCampaigns.toTypedArray()) }
    val requestList = remember { mutableStateListOf(*MockData.sampleRequests.toTypedArray()) }
    val notificationList = remember { mutableStateListOf(*MockData.sampleNotifications.toTypedArray()) }

    var activeUserProfile by remember { mutableStateOf(MockData.defaultAdminProfile) }
    var currentScreen by remember { mutableStateOf(LouArayaScreen.PRODUCT_MANAGEMENT) }

    val activeRole = activeUserProfile.role
    val unreadNotifCount = notificationList.count { !it.isRead && (it.targetRole == activeRole || it.targetRole == UserRole.CLIENTE) }

    fun toggleRole() {
        val newRole = if (activeRole == UserRole.ADMINISTRADOR) UserRole.CLIENTE else UserRole.ADMINISTRADOR
        activeUserProfile = if (newRole == UserRole.ADMINISTRADOR) {
            MockData.defaultAdminProfile
        } else {
            MockData.defaultClientProfile
        }
    }

    Lou_Araya_MacraméTheme(darkTheme = activeUserProfile.darkThemeEnabled) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            bottomBar = {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    tonalElevation = 6.dp
                ) {
                    LouArayaScreen.entries.forEach { screen ->
                        val selected = currentScreen == screen
                        NavigationBarItem(
                            selected = selected,
                            onClick = { currentScreen = screen },
                            icon = {
                                if (screen == LouArayaScreen.NOTIFICATIONS && unreadNotifCount > 0) {
                                    BadgedBox(
                                        badge = {
                                            Badge { Text(unreadNotifCount.toString()) }
                                        }
                                    ) {
                                        Icon(imageVector = screen.icon, contentDescription = screen.title)
                                    }
                                } else {
                                    Icon(imageVector = screen.icon, contentDescription = screen.title)
                                }
                            },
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
                            onRoleToggle = { toggleRole() }
                        )
                    }

                    LouArayaScreen.CAMPAIGN_MANAGEMENT -> {
                        Screen12CampaignManagement(
                            campaignList = campaignList,
                            productList = productList,
                            activeRole = activeRole,
                            onRoleToggle = { toggleRole() },
                            onSendPushNotification = { campaignTitle, promoMsg ->
                                notificationList.add(
                                    0,
                                    NotificationItem(
                                        id = "NOT-${System.currentTimeMillis() % 1000}",
                                        title = "¡Nueva Promoción: $campaignTitle!",
                                        message = promoMsg,
                                        type = NotificationType.PROMOCION,
                                        timestamp = "Ahora",
                                        isRead = false,
                                        targetRole = UserRole.CLIENTE
                                    )
                                )
                            }
                        )
                    }

                    LouArayaScreen.REQUEST_MANAGEMENT -> {
                        Screen13RequestManagement(
                            requestList = requestList,
                            activeRole = activeRole,
                            activeClientAlias = activeUserProfile.alias,
                            onRoleToggle = { toggleRole() }
                        )
                    }

                    LouArayaScreen.NOTIFICATIONS -> {
                        Screen14Notifications(
                            notificationList = notificationList,
                            activeRole = activeRole,
                            onRoleToggle = { toggleRole() },
                            onNavigateToRelated = { entityId ->
                                if (entityId?.startsWith("REQ") == true) {
                                    currentScreen = LouArayaScreen.REQUEST_MANAGEMENT
                                } else if (entityId?.startsWith("CAMP") == true) {
                                    currentScreen = LouArayaScreen.CAMPAIGN_MANAGEMENT
                                }
                            }
                        )
                    }

                    LouArayaScreen.PROFILE_SETTINGS -> {
                        Screen15ProfileSettings(
                            userProfile = activeUserProfile,
                            onUpdateProfile = { updated -> activeUserProfile = updated },
                            onSelectPresetUser = { preset -> activeUserProfile = preset },
                            activeRole = activeRole,
                            onRoleToggle = { toggleRole() },
                            onLogout = {
                                activeUserProfile = MockData.defaultClientProfile
                                currentScreen = LouArayaScreen.PRODUCT_MANAGEMENT
                            }
                        )
                    }
                }
            }
        }
    }
}
