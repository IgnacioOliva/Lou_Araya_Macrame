package com.example.lou_araya_macram.view.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.lou_araya_macram.model.gestion.*
import com.example.lou_araya_macram.view.components.LouArayaHeader

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Screen14Notifications(
    notificationList: MutableList<NotificationItem>,
    activeRole: UserRole,
    onNavigateToRelated: (String?) -> Unit,
    onUpdateNotification: (NotificationItem) -> Unit = {},
    onDeleteNotification: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    var selectedFilter by remember { mutableStateOf("TODAS") } // TODAS, PROMOCION, SOLICITUD, EVENTO, UNREAD
    var showPreferences by remember { mutableStateOf(false) }
    var pushCampaigns by remember { mutableStateOf(true) }
    var pushRequests by remember { mutableStateOf(true) }
    var pushEvents by remember { mutableStateOf(true) }

    val roleNotifications = notificationList.filter {
        it.targetRole == activeRole || it.targetRole == UserRole.CLIENTE
    }

    val filteredNotifications = roleNotifications.filter { notif ->
        when (selectedFilter) {
            "PROMOCION" -> notif.type == NotificationType.PROMOCION
            "SOLICITUD" -> notif.type == NotificationType.SOLICITUD
            "EVENTO" -> notif.type == NotificationType.EVENTO
            "UNREAD" -> !notif.isRead
            else -> true
        }
    }

    val unreadCount = roleNotifications.count { !it.isRead }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            LouArayaHeader(
                title = "14. Notificaciones Push",
                subtitle = "Alertas de campañas, solicitudes y eventos",
                activeRole = activeRole,
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Preferences expander bar & Mark all read action
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = { showPreferences = !showPreferences }) {
                    Icon(
                        imageVector = if (showPreferences) Icons.Default.ExpandLess else Icons.Default.Tune,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Ajustes de Notificación")
                }

                if (unreadCount > 0) {
                    TextButton(
                        onClick = {
                            val indices = notificationList.indices
                            for (i in indices) {
                                val updated = notificationList[i].copy(isRead = true)
                                notificationList[i] = updated
                                onUpdateNotification(updated)
                            }
                        }
                    ) {
                        Text("Marcar leídas ($unreadCount)", fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Notification Push Preferences Card
            if (showPreferences) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("Preferencias de Notificaciones Push", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("Promociones y nuevas colecciones", style = MaterialTheme.typography.bodySmall)
                            Switch(checked = pushCampaigns, onCheckedChange = { pushCampaigns = it })
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("Estado de cotizaciones y solicitudes", style = MaterialTheme.typography.bodySmall)
                            Switch(checked = pushRequests, onCheckedChange = { pushRequests = it })
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("Recordatorios de Ferias y Showrooms", style = MaterialTheme.typography.bodySmall)
                            Switch(checked = pushEvents, onCheckedChange = { pushEvents = it })
                        }
                    }
                }
            }

            // Filter Chips
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    FilterChip(
                        selected = selectedFilter == "TODAS",
                        onClick = { selectedFilter = "TODAS" },
                        label = { Text("Todas (${roleNotifications.size})") }
                    )
                }
                item {
                    FilterChip(
                        selected = selectedFilter == "UNREAD",
                        onClick = { selectedFilter = "UNREAD" },
                        label = { Text("No leídas ($unreadCount)") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer
                        )
                    )
                }
                item {
                    FilterChip(
                        selected = selectedFilter == "PROMOCION",
                        onClick = { selectedFilter = "PROMOCION" },
                        label = { Text("Promociones") }
                    )
                }
                item {
                    FilterChip(
                        selected = selectedFilter == "SOLICITUD",
                        onClick = { selectedFilter = "SOLICITUD" },
                        label = { Text("Solicitudes") }
                    )
                }
                item {
                    FilterChip(
                        selected = selectedFilter == "EVENTO",
                        onClick = { selectedFilter = "EVENTO" },
                        label = { Text("Eventos") }
                    )
                }
            }

            // Notifications List
            if (filteredNotifications.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.NotificationsNone,
                            contentDescription = null,
                            modifier = Modifier.size(56.dp),
                            tint = MaterialTheme.colorScheme.outline
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "No tienes notificaciones en esta categoría.",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 80.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filteredNotifications, key = { it.id }) { notif ->
                        NotificationCard(
                            notification = notif,
                            onToggleRead = {
                                val index = notificationList.indexOfFirst { n -> n.id == notif.id }
                                if (index != -1) {
                                    val updated = notif.copy(isRead = !notif.isRead)
                                    notificationList[index] = updated
                                    onUpdateNotification(updated)
                                }
                            },
                            onDelete = {
                                notificationList.removeAll { n -> n.id == notif.id }
                                onDeleteNotification(notif.id)
                            },
                            onClick = {
                                val index = notificationList.indexOfFirst { n -> n.id == notif.id }
                                if (index != -1) {
                                    val updated = notif.copy(isRead = true)
                                    notificationList[index] = updated
                                    onUpdateNotification(updated)
                                }
                                onNavigateToRelated(notif.relatedEntityId)
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun NotificationCard(
    notification: NotificationItem,
    onToggleRead: () -> Unit,
    onDelete: () -> Unit,
    onClick: () -> Unit
) {
    val cardColor = if (!notification.isRead)
        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
    else
        MaterialTheme.colorScheme.surface

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = cardColor),
        elevation = CardDefaults.cardElevation(defaultElevation = if (!notification.isRead) 3.dp else 1.dp)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.Top
        ) {
            // Type Icon
            val (icon, iconColor) = when (notification.type) {
                NotificationType.PROMOCION -> Icons.Default.Campaign to MaterialTheme.colorScheme.primary
                NotificationType.SOLICITUD -> Icons.AutoMirrored.Filled.Assignment to MaterialTheme.colorScheme.tertiary
                NotificationType.EVENTO -> Icons.Default.Place to Color(0xFFE65100)
                NotificationType.SISTEMA -> Icons.Default.Info to MaterialTheme.colorScheme.secondary
            }

            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(iconColor.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconColor,
                    modifier = Modifier.size(22.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = notification.title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = if (!notification.isRead) FontWeight.ExtraBold else FontWeight.Bold
                    )

                    if (!notification.isRead) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(2.dp))

                Text(
                    text = notification.timestamp,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = notification.message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onToggleRead) {
                        Text(if (notification.isRead) "Marcar no leída" else "Marcar leída", fontSize = 11.sp)
                    }
                    IconButton(onClick = onDelete, modifier = Modifier.size(28.dp)) {
                        Icon(
                            imageVector = Icons.Default.DeleteOutline,
                            contentDescription = "Eliminar",
                            tint = MaterialTheme.colorScheme.outline,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}
