package com.example.lou_araya_macram.view.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.lou_araya_macram.model.gestion.*
import com.example.lou_araya_macram.view.components.CampaignStatusBadge
import com.example.lou_araya_macram.view.components.LouArayaHeader

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Screen12CampaignManagement(
    campaignList: MutableList<CollectionCampaign>,
    productList: List<Product>,
    activeRole: UserRole,
    onSendPushNotification: (String, String) -> Unit,
    onSaveCampaign: (CollectionCampaign, Boolean) -> Unit = { _, _ -> },
    modifier: Modifier = Modifier
) {
    var selectedStatusFilter by remember { mutableStateOf<CampaignStatus?>(null) }
    var showAddEditDialog by remember { mutableStateOf(false) }
    var editingCampaign by remember { mutableStateOf<CollectionCampaign?>(null) }
    var showPushDialog by remember { mutableStateOf<CollectionCampaign?>(null) }

    val filteredCampaigns = campaignList.filter { campaign ->
        selectedStatusFilter == null || campaign.status == selectedStatusFilter
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            LouArayaHeader(
                title = "12. Gestión de Colecciones y Campañas",
                subtitle = "Campañas temáticas y notificaciones push",
                activeRole = activeRole,
            )
        },
        floatingActionButton = {
            if (activeRole == UserRole.ADMINISTRADOR) {
                ExtendedFloatingActionButton(
                    onClick = {
                        editingCampaign = null
                        showAddEditDialog = true
                    },
                    icon = { Icon(Icons.Default.Add, contentDescription = "Nueva") },
                    text = { Text("Nueva Campaña", fontWeight = FontWeight.Bold) },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Status Filters
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    FilterChip(
                        selected = selectedStatusFilter == null,
                        onClick = { selectedStatusFilter = null },
                        label = { Text("Todas (${campaignList.size})") }
                    )
                }
                items(CampaignStatus.entries.toTypedArray()) { status ->
                    val count = campaignList.count { it.status == status }
                    FilterChip(
                        selected = selectedStatusFilter == status,
                        onClick = {
                            selectedStatusFilter = if (selectedStatusFilter == status) null else status
                        },
                        label = { Text("${status.displayName} ($count)") }
                    )
                }
            }

            // Campaigns List
            if (filteredCampaigns.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No hay colecciones ni campañas en esta sección.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 80.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(filteredCampaigns, key = { it.id }) { campaign ->
                        CampaignAdminCard(
                            campaign = campaign,
                            productList = productList,
                            canManage = activeRole == UserRole.ADMINISTRADOR,
                            onEdit = {
                                editingCampaign = campaign
                                showAddEditDialog = true
                            },
                            onOpenPushDialog = {
                                showPushDialog = campaign
                            },
                            onTogglePublish = {
                                val index = campaignList.indexOfFirst { c -> c.id == campaign.id }
                                if (index != -1) {
                                    val newStatus = if (campaign.status == CampaignStatus.PUBLICADA)
                                        CampaignStatus.BORRADOR else CampaignStatus.PUBLICADA
                                    val updated = campaign.copy(status = newStatus)
                                    campaignList[index] = updated
                                    onSaveCampaign(updated, true)
                                }
                            }
                        )
                    }
                }
            }
        }
    }

    // Add / Edit Campaign Dialog
    if (showAddEditDialog) {
        CampaignFormDialog(
            existingCampaign = editingCampaign,
            productList = productList,
            onDismiss = { showAddEditDialog = false },
            onSave = { savedCampaign ->
                val index = campaignList.indexOfFirst { it.id == savedCampaign.id }
                if (index != -1) {
                    campaignList[index] = savedCampaign
                    onSaveCampaign(savedCampaign, true)
                } else {
                    campaignList.add(0, savedCampaign)
                    onSaveCampaign(savedCampaign, false)
                }
                showAddEditDialog = false
            }
        )
    }

    // Push Notification Dialog
    showPushDialog?.let { campaign ->
        var pushText by remember { mutableStateOf(campaign.promoPushMessage) }
        var pushError by remember { mutableStateOf<String?>(null) }
        AlertDialog(
            onDismissRequest = { showPushDialog = null },
            icon = { Icon(Icons.Default.NotificationsActive, contentDescription = null) },
            title = { Text("Enviar Notificación Push Promo") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Esta acción enviará una notificación a todos los clientes suscritos sobre la campaña '${campaign.title}'.",
                        style = MaterialTheme.typography.bodySmall
                    )
                    OutlinedTextField(
                        value = pushText,
                        onValueChange = { pushText = it; pushError = null },
                        label = { Text("Mensaje de la Notificación Push") },
                        isError = pushError != null,
                        supportingText = { pushError?.let { com.example.lou_araya_macram.view.components.FieldError(it) } },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 3
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (pushText.isBlank()) {
                            pushError = "Escribe el mensaje de la notificación."
                            return@Button
                        }
                        onSendPushNotification(campaign.title, pushText)
                        val index = campaignList.indexOfFirst { c -> c.id == campaign.id }
                        if (index != -1) {
                            val updated = campaign.copy(
                                promoPushMessage = pushText,
                                pushSentCount = campaign.pushSentCount + 1
                            )
                            campaignList[index] = updated
                            onSaveCampaign(updated, true)
                        }
                        showPushDialog = null
                    }
                ) {
                    Text("Enviar Push Ahora")
                }
            },
            dismissButton = {
                TextButton(onClick = { showPushDialog = null }) {
                    Text("Cancelar")
                }
            }
        )
    }
}

@Composable
fun CampaignAdminCard(
    campaign: CollectionCampaign,
    productList: List<Product>,
    canManage: Boolean,
    onEdit: () -> Unit,
    onOpenPushDialog: () -> Unit,
    onTogglePublish: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = campaign.category.displayName,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
                CampaignStatusBadge(status = campaign.status)
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = campaign.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = campaign.description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Dates & Associated Products
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.DateRange,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = MaterialTheme.colorScheme.secondary
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "${campaign.startDate} - ${campaign.endDate}",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium
                    )
                }

                val linkedProductsCount = campaign.associatedProductIds.size
                Text(
                    text = "$linkedProductsCount pieza(s) asociada(s)",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold
                )
            }

            if (campaign.promoPushMessage.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Campaign,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Push Promo: \"${campaign.promoPushMessage}\" (${campaign.pushSentCount} enviados)",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }
            }

            if (canManage) {
                Spacer(modifier = Modifier.height(12.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)
                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onTogglePublish) {
                        Icon(
                            imageVector = if (campaign.status == CampaignStatus.PUBLICADA)
                                Icons.Default.Unpublished else Icons.Default.Publish,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(if (campaign.status == CampaignStatus.PUBLICADA) "Despublicar" else "Publicar")
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = onOpenPushDialog) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Send,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Enviar Push")
                        }

                        IconButton(onClick = onEdit) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = "Editar",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CampaignFormDialog(
    existingCampaign: CollectionCampaign?,
    productList: List<Product>,
    onDismiss: () -> Unit,
    onSave: (CollectionCampaign) -> Unit
) {
    var title by remember { mutableStateOf(existingCampaign?.title ?: "") }
    var description by remember { mutableStateOf(existingCampaign?.description ?: "") }
    var selectedCategory by remember { mutableStateOf(existingCampaign?.category ?: ProductCategory.MATRIMONIOS) }
    var startDate by remember { mutableStateOf(existingCampaign?.startDate ?: "01/11/2025") }
    var endDate by remember { mutableStateOf(existingCampaign?.endDate ?: "30/11/2025") }
    var selectedStatus by remember { mutableStateOf(existingCampaign?.status ?: CampaignStatus.PUBLICADA) }
    var promoPushText by remember { mutableStateOf(existingCampaign?.promoPushMessage ?: "") }
    var selectedProductIds by remember {
        mutableStateOf(existingCampaign?.associatedProductIds?.toSet() ?: emptySet())
    }

    var titleError by remember { mutableStateOf<String?>(null) }
    var descriptionError by remember { mutableStateOf<String?>(null) }
    var startDateError by remember { mutableStateOf<String?>(null) }
    var endDateError by remember { mutableStateOf<String?>(null) }

    fun validate(): Boolean {
        titleError = if (title.isBlank()) "El título de la campaña es obligatorio" else null
        descriptionError = if (description.isBlank()) "Describe la campaña." else null
        startDateError = if (startDate.isBlank()) "Indica la fecha de inicio." else null
        endDateError = if (endDate.isBlank()) "Indica la fecha de término." else null
        return titleError == null && descriptionError == null && startDateError == null && endDateError == null
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (existingCampaign == null) "Nueva Colección / Campaña" else "Editar Campaña",
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Título de la Colección/Campaña *") },
                        isError = titleError != null,
                        supportingText = { titleError?.let { com.example.lou_araya_macram.view.components.FieldError(it) } },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                }

                item {
                    Text("Categoría Temática", style = MaterialTheme.typography.labelMedium)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        ProductCategory.entries.forEach { cat ->
                            FilterChip(
                                selected = selectedCategory == cat,
                                onClick = { selectedCategory = cat },
                                label = { Text(cat.displayName, fontSize = 11.sp) }
                            )
                        }
                    }
                }

                item {
                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it; descriptionError = null },
                        label = { Text("Descripción de la propuesta") },
                        isError = descriptionError != null,
                        supportingText = { descriptionError?.let { com.example.lou_araya_macram.view.components.FieldError(it) } },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 2
                    )
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = startDate,
                            onValueChange = { startDate = it; startDateError = null },
                            label = { Text("Fecha Inicio") },
                            isError = startDateError != null,
                            supportingText = { startDateError?.let { com.example.lou_araya_macram.view.components.FieldError(it) } },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = endDate,
                            onValueChange = { endDate = it; endDateError = null },
                            label = { Text("Fecha Término") },
                            isError = endDateError != null,
                            supportingText = { endDateError?.let { com.example.lou_araya_macram.view.components.FieldError(it) } },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                    }
                }

                item {
                    Text("Asociar Diseños del Catálogo", style = MaterialTheme.typography.labelMedium)
                    Column {
                        productList.forEach { product ->
                            val isChecked = selectedProductIds.contains(product.id)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(
                                    checked = isChecked,
                                    onCheckedChange = { checked ->
                                        selectedProductIds = if (checked) {
                                            selectedProductIds + product.id
                                        } else {
                                            selectedProductIds - product.id
                                        }
                                    }
                                )
                                Text(text = product.name, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                }

                item {
                    OutlinedTextField(
                        value = promoPushText,
                        onValueChange = { promoPushText = it },
                        label = { Text("Mensaje de Notificación Push Promocional") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 2
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (validate()) {
                        val newCampaign = CollectionCampaign(
                            id = existingCampaign?.id ?: "CAMP-${System.currentTimeMillis() % 1000}",
                            title = title.trim(),
                            description = description.trim(),
                            category = selectedCategory,
                            startDate = startDate.trim(),
                            endDate = endDate.trim(),
                            status = selectedStatus,
                            associatedProductIds = selectedProductIds.toList(),
                            promoPushMessage = promoPushText.trim()
                        )
                        onSave(newCampaign)
                    }
                }
            ) {
                Text("Guardar Campaña")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}
