package com.example.lou_araya_macram.view.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.lou_araya_macram.model.gestion.*
import com.example.lou_araya_macram.view.components.LouArayaHeader
import com.example.lou_araya_macram.view.components.RequestStatusBadge
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Screen13RequestManagement(
    requestList: List<CustomRequest>,
    activeRole: UserRole,
    onCreate: (CustomRequest) -> Unit,
    onUpdate: (CustomRequest) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedStatusFilter by remember { mutableStateOf<RequestStatus?>(null) }
    var showNewRequestDialog by remember { mutableStateOf(false) }
    var selectedRequestForDetail by remember { mutableStateOf<CustomRequest?>(null) }
    var showAdminManageDialog by remember { mutableStateOf<CustomRequest?>(null) }

    val finalFilteredRequests = requestList.filter { req ->
        selectedStatusFilter == null || req.status == selectedStatusFilter
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            LouArayaHeader(
                title = "13. Historial y Gestión de Solicitudes",
                subtitle = if (activeRole == UserRole.ADMINISTRADOR)
                    "Atención y cotización de proyectos" else "Mis solicitudes de personalización",
                activeRole = activeRole,
            )
        },
        floatingActionButton = {
            if (activeRole == UserRole.CLIENTE) {
                ExtendedFloatingActionButton(
                    onClick = { showNewRequestDialog = true },
                    icon = { Icon(Icons.Default.Add, contentDescription = "Solicitar") },
                    text = { Text("Nueva Cotización", fontWeight = FontWeight.Bold) },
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
                        label = { Text("Todas (${requestList.size})") }
                    )
                }
                items(RequestStatus.entries.toTypedArray()) { status ->
                    val count = requestList.count { it.status == status }
                    FilterChip(
                        selected = selectedStatusFilter == status,
                        onClick = {
                            selectedStatusFilter = if (selectedStatusFilter == status) null else status
                        },
                        label = { Text("${status.displayName} ($count)") }
                    )
                }
            }

            // Request List
            if (finalFilteredRequests.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Assignment,
                            contentDescription = null,
                            modifier = Modifier.size(56.dp),
                            tint = MaterialTheme.colorScheme.outline
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "No hay solicitudes registradas en esta vista.",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 80.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(finalFilteredRequests, key = { it.id }) { request ->
                        RequestCard(
                            request = request,
                            activeRole = activeRole,
                            onViewDetail = { selectedRequestForDetail = request },
                            onManageRequest = { showAdminManageDialog = request }
                        )
                    }
                }
            }
        }
    }

    // Detail Dialog
    selectedRequestForDetail?.let { req ->
        RequestDetailDialog(
            request = req,
            onDismiss = { selectedRequestForDetail = null }
        )
    }

    // New Request Dialog (Client)
    if (showNewRequestDialog) {
        NewRequestFormDialog(
            clientAlias = "",
            onDismiss = { showNewRequestDialog = false },
            onSubmit = { newReq ->
                onCreate(newReq)
                showNewRequestDialog = false
            }
        )
    }

    // Admin Manage Dialog
    showAdminManageDialog?.let { req ->
        AdminManageRequestDialog(
            request = req,
            onDismiss = { showAdminManageDialog = null },
            onUpdate = { updatedReq ->
                onUpdate(updatedReq)
                showAdminManageDialog = null
            }
        )
    }
}

@Composable
fun RequestCard(
    request: CustomRequest,
    activeRole: UserRole,
    onViewDetail: () -> Unit,
    onManageRequest: () -> Unit
) {
    val clpFormat = remember { NumberFormat.getCurrencyInstance(Locale.forLanguageTag("es-CL")) }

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
                    text = request.id,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
                RequestStatusBadge(status = request.status)
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = request.eventType,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "Cliente: ${request.clientName} (@${request.clientAlias})",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(text = "Fecha Requerida", style = MaterialTheme.typography.labelSmall)
                    Text(
                        text = request.requiredDate,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(text = "Presupuesto Ref.", style = MaterialTheme.typography.labelSmall)
                    Text(
                        text = request.estimatedBudget?.let { clpFormat.format(it) } ?: "Pendiente Cotizar",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (request.estimatedBudget != null) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)
            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = onViewDetail) {
                    Text("Ver Detalle")
                }

                if (activeRole == UserRole.ADMINISTRADOR) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(onClick = onManageRequest) {
                        Text("Gestionar")
                    }
                }
            }
        }
    }
}

@Composable
fun RequestDetailDialog(
    request: CustomRequest,
    onDismiss: () -> Unit
) {
    val clpFormat = remember { NumberFormat.getCurrencyInstance(Locale.forLanguageTag("es-CL")) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Detalle de Solicitud ${request.id}", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Estado:", fontWeight = FontWeight.Bold)
                    RequestStatusBadge(status = request.status)
                }

                Text("Tipo de Evento: ${request.eventType}", style = MaterialTheme.typography.bodyMedium)
                Text("Cliente: ${request.clientName} (@${request.clientAlias})", style = MaterialTheme.typography.bodyMedium)
                Text("Dimensiones requeridas: ${request.dimensions}", style = MaterialTheme.typography.bodyMedium)
                Text("Material preferido: ${request.material}", style = MaterialTheme.typography.bodyMedium)
                Text("Paleta de Colores: ${request.preferredColors}", style = MaterialTheme.typography.bodyMedium)
                Text("Fecha límite de entrega: ${request.requiredDate}", style = MaterialTheme.typography.bodyMedium)

                if (request.observations.isNotEmpty()) {
                    Text("Observaciones del Cliente:", fontWeight = FontWeight.Bold)
                    Text(request.observations, style = MaterialTheme.typography.bodySmall)
                }

                if (request.estimatedBudget != null) {
                    Text("Presupuesto Cotizado: ${clpFormat.format(request.estimatedBudget)}", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                }

                if (request.adminNotes.isNotEmpty()) {
                    Text("Notas del Administrador / Respuesta:", fontWeight = FontWeight.Bold)
                    Text(request.adminNotes, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            Button(onClick = onDismiss) {
                Text("Cerrar")
            }
        }
    )
}

@Composable
fun NewRequestFormDialog(
    clientAlias: String,
    onDismiss: () -> Unit,
    onSubmit: (CustomRequest) -> Unit
) {
    var eventType by remember { mutableStateOf("Matrimonio al Aire Libre") }
    var dimensions by remember { mutableStateOf("") }
    var material by remember { mutableStateOf("Algodón Orgánico 5mm") }
    var preferredColors by remember { mutableStateOf("Blanco Marfil y Crudo") }
    var requiredDate by remember { mutableStateOf("15/12/2025") }
    var observations by remember { mutableStateOf("") }
    var eventError by remember { mutableStateOf<String?>(null) }
    var dimensionsError by remember { mutableStateOf<String?>(null) }
    var materialError by remember { mutableStateOf<String?>(null) }
    var colorsError by remember { mutableStateOf<String?>(null) }
    var dateError by remember { mutableStateOf<String?>(null) }

    fun validate(): Boolean {
        eventError = if (eventType.isBlank()) "Indica el tipo de evento." else null
        dimensionsError = if (dimensions.isBlank()) "Indica las medidas." else null
        materialError = if (material.isBlank()) "Indica el material." else null
        colorsError = if (preferredColors.isBlank()) "Indica los colores." else null
        dateError = if (requiredDate.isBlank()) "Indica la fecha." else null
        return eventError == null && dimensionsError == null && materialError == null &&
            colorsError == null && dateError == null
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Nueva Solicitud de Cotización", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = eventType,
                    onValueChange = { eventType = it; eventError = null },
                    label = { Text("Tipo de Evento / Uso *") },
                    isError = eventError != null,
                    supportingText = { eventError?.let { com.example.lou_araya_macram.view.components.FieldError(it) } },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = dimensions,
                    onValueChange = { dimensions = it; dimensionsError = null },
                    label = { Text("Medidas aproximadas *") },
                    placeholder = { Text("ej: 200 cm x 150 cm") },
                    isError = dimensionsError != null,
                    supportingText = { dimensionsError?.let { com.example.lou_araya_macram.view.components.FieldError(it) } },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = material,
                    onValueChange = { material = it; materialError = null },
                    label = { Text("Material deseado") },
                    isError = materialError != null,
                    supportingText = { materialError?.let { com.example.lou_araya_macram.view.components.FieldError(it) } },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = preferredColors,
                    onValueChange = { preferredColors = it; colorsError = null },
                    label = { Text("Colores preferidos") },
                    isError = colorsError != null,
                    supportingText = { colorsError?.let { com.example.lou_araya_macram.view.components.FieldError(it) } },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = requiredDate,
                    onValueChange = { requiredDate = it; dateError = null },
                    label = { Text("Fecha requerida") },
                    isError = dateError != null,
                    supportingText = { dateError?.let { com.example.lou_araya_macram.view.components.FieldError(it) } },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = observations,
                    onValueChange = { observations = it },
                    label = { Text("Observaciones / Detalles") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (!validate()) return@Button
                    val req = CustomRequest(
                        id = "REQ-${System.currentTimeMillis() % 1000}",
                        clientName = "Cliente Activo",
                        clientAlias = clientAlias,
                        eventType = eventType.trim(),
                        dimensions = dimensions.trim().ifEmpty { "A convenir" },
                        material = material.trim(),
                        preferredColors = preferredColors.trim(),
                        requiredDate = requiredDate.trim(),
                        observations = observations.trim()
                    )
                    onSubmit(req)
                }
            ) {
                Text("Enviar Solicitud")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar") }
        }
    )
}

@Composable
fun AdminManageRequestDialog(
    request: CustomRequest,
    onDismiss: () -> Unit,
    onUpdate: (CustomRequest) -> Unit
) {
    var selectedStatus by remember { mutableStateOf(request.status) }
    var budgetText by remember { mutableStateOf(request.estimatedBudget?.toInt()?.toString() ?: "") }
    var adminNotes by remember { mutableStateOf(request.adminNotes) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Gestionar Solicitud ${request.id}", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Cambiar Estado de Atención", style = MaterialTheme.typography.labelMedium)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    items(RequestStatus.entries.toTypedArray()) { status ->
                        FilterChip(
                            selected = selectedStatus == status,
                            onClick = { selectedStatus = status },
                            label = { Text(status.displayName, fontSize = 11.sp) }
                        )
                    }
                }

                OutlinedTextField(
                    value = budgetText,
                    onValueChange = { budgetText = it },
                    label = { Text("Presupuesto Cotizado CLP ($)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                OutlinedTextField(
                    value = adminNotes,
                    onValueChange = { adminNotes = it },
                    label = { Text("Respuesta / Notas del Administrador") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 3
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val updated = request.copy(
                        status = selectedStatus,
                        estimatedBudget = budgetText.toDoubleOrNull() ?: request.estimatedBudget,
                        adminNotes = adminNotes.trim()
                    )
                    onUpdate(updated)
                }
            ) {
                Text("Guardar Cambios")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar") }
        }
    )
}
