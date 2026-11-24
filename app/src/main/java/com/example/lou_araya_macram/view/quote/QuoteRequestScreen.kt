@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.example.lou_araya_macram.view.quote

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.lou_araya_macram.model.QuoteOptions
import com.example.lou_araya_macram.view.LocalAppContainer
import com.example.lou_araya_macram.viewmodel.QuoteUiState
import com.example.lou_araya_macram.viewmodel.QuoteViewModel
import com.example.lou_araya_macram.view.components.FieldError
import com.example.lou_araya_macram.view.components.SelectField
import com.example.lou_araya_macram.view.components.fieldErrorSupport
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Locale

private val quoteDateFormatter: DateTimeFormatter =
    DateTimeFormatter.ofPattern("d 'de' MMMM 'de' yyyy", Locale.forLanguageTag("es-CL"))

@Composable
fun QuoteRequestScreen(
    onBack: () -> Unit,
    onOpenCatalog: () -> Unit,
    onOpenProduct: (String) -> Unit,
) {
    val container = LocalAppContainer.current
    val viewModel: QuoteViewModel = viewModel(factory = QuoteViewModel.factory(container))
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var showDatePicker by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Cotización") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                },
            )
        },
    ) { innerPadding ->
        when {
            state.loading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator()
                }
            }
            !state.isClient -> {
                Text(
                    text = "La solicitud de cotización está disponible para el cliente.",
                    modifier = Modifier.padding(innerPadding).padding(24.dp),
                    style = MaterialTheme.typography.bodyLarge,
                )
            }
            else -> {
                AnimatedContent(
                    targetState = state.confirmationId,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    transitionSpec = { fadeIn(tween(400)) togetherWith fadeOut(tween(200)) },
                    label = "confirmacion",
                ) { confirmationId ->
                    if (confirmationId == null) {
                        QuoteForm(
                            state = state,
                            onEventType = viewModel::onEventType,
                            onMeasurements = viewModel::onMeasurements,
                            onMaterial = viewModel::onMaterial,
                            onColors = viewModel::onColors,
                            onNotes = viewModel::onNotes,
                            onPickDate = { showDatePicker = true },
                            onSubmit = viewModel::submit,
                            modifier = Modifier
                                .fillMaxSize()
                                .imePadding()
                                .verticalScroll(rememberScrollState())
                                .padding(16.dp),
                        )
                    } else {
                        QuoteConfirmation(
                            quoteId = confirmationId,
                            productName = state.productName,
                            onCatalog = onOpenCatalog,
                            onOpenProduct = state.productId?.let { id -> { onOpenProduct(id) } },
                        )
                    }
                }
            }
        }
    }

    if (showDatePicker) {
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = state.requiredDate
                ?.atStartOfDay(ZoneOffset.UTC)
                ?.toInstant()
                ?.toEpochMilli(),
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        pickerState.selectedDateMillis?.let { millis ->
                            viewModel.onDate(millis.toLocalDateUtc())
                        }
                        showDatePicker = false
                    },
                ) { Text("Aceptar") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Cancelar") }
            },
        ) {
            DatePicker(state = pickerState)
        }
    }
}

@Composable
private fun QuoteForm(
    state: QuoteUiState,
    onEventType: (String) -> Unit,
    onMeasurements: (String) -> Unit,
    onMaterial: (String) -> Unit,
    onColors: (String) -> Unit,
    onNotes: (String) -> Unit,
    onPickDate: () -> Unit,
    onSubmit: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (state.productName != null) {
            Text(
                text = "Cotización para ${state.productName}",
                style = MaterialTheme.typography.titleLarge,
            )
        } else {
            Text("Diseño personalizado", style = MaterialTheme.typography.titleLarge)
        }
        Text(
            text = state.measureHint
                ?: "Cuéntanos el evento, las medidas y los materiales que imaginas.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        SelectField(
            label = "Tipo de evento",
            value = state.eventType,
            options = QuoteOptions.eventTypes,
            error = state.errors.eventType,
            onValue = onEventType,
            modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
            value = state.measurements,
            onValueChange = onMeasurements,
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Medidas") },
            placeholder = { Text("Ej. 180 cm de ancho × 220 cm de alto") },
            isError = state.errors.measurements != null,
            supportingText = fieldErrorSupport(state.errors.measurements),
        )
        SelectField(
            label = "Material",
            value = state.material,
            options = state.materialOptions,
            error = state.errors.material,
            onValue = onMaterial,
            modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
            value = state.colors,
            onValueChange = onColors,
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Colores") },
            placeholder = { Text("Ej. crudo, olivo y arena") },
            isError = state.errors.colors != null,
            supportingText = fieldErrorSupport(state.errors.colors),
            singleLine = true,
        )
        OutlinedButton(onClick = onPickDate, modifier = Modifier.fillMaxWidth()) {
            Icon(Icons.Filled.CalendarMonth, contentDescription = null)
            Text(
                text = state.requiredDate?.format(quoteDateFormatter) ?: "Elegir fecha requerida",
                modifier = Modifier.padding(start = 8.dp),
            )
        }
        state.errors.requiredDate?.let { error ->
            FieldError(error)
        }
        OutlinedTextField(
            value = state.notes,
            onValueChange = onNotes,
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Observaciones") },
            minLines = 3,
            supportingText = {
                val error = state.errors.notes
                if (error != null) FieldError(error) else Text("${state.notes.length}/400")
            },
            isError = state.errors.notes != null,
        )
        state.formError?.let { error ->
            Text(error, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
        }
        Button(
            onClick = onSubmit,
            enabled = !state.submitting,
            modifier = Modifier.fillMaxWidth(),
        ) {
            if (state.submitting) {
                CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
            } else {
                Text("Enviar solicitud")
            }
        }
    }
}

@Composable
private fun QuoteConfirmation(
    quoteId: String,
    productName: String?,
    onCatalog: () -> Unit,
    onOpenProduct: (() -> Unit)?,
) {
    var play by remember { mutableStateOf(false) }
    LaunchedEffect(quoteId) { play = true }
    val scale by animateFloatAsState(
        targetValue = if (play) 1f else 0.3f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow,
        ),
        label = "escala",
    )
    val alpha by animateFloatAsState(
        targetValue = if (play) 1f else 0f,
        animationSpec = tween(durationMillis = 600),
        label = "opacidad",
    )
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
            .graphicsLayer { this.alpha = alpha },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(
            modifier = Modifier
                .size(112.dp)
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                }
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Filled.Check,
                contentDescription = null,
                modifier = Modifier.size(64.dp),
                tint = MaterialTheme.colorScheme.onPrimaryContainer,
            )
        }
        Spacer(Modifier.height(24.dp))
        Text("Solicitud registrada", style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.height(8.dp))
        Text(
            text = "Guardamos tu cotización. Usa este identificador para consultar el estado más adelante.",
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(16.dp))
        SelectionContainer {
            Text(
                text = quoteId,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary,
            )
        }
        if (productName != null) {
            Spacer(Modifier.height(8.dp))
            Text(productName, style = MaterialTheme.typography.bodyMedium)
        }
        Spacer(Modifier.height(24.dp))
        Button(onClick = onCatalog, modifier = Modifier.fillMaxWidth()) {
            Text("Ir al catálogo")
        }
        if (onOpenProduct != null) {
            Spacer(Modifier.height(8.dp))
            OutlinedButton(onClick = onOpenProduct, modifier = Modifier.fillMaxWidth()) {
                Text("Ver la pieza")
            }
        }
    }
}

private fun Long.toLocalDateUtc(): LocalDate {
    return Instant.ofEpochMilli(this).atZone(ZoneOffset.UTC).toLocalDate()
}

@androidx.compose.ui.tooling.preview.Preview(showBackground = true)
@Composable
private fun QuoteRequestPreview() {
    com.example.lou_araya_macram.view.theme.Lou_Araya_MacraméTheme {
        QuoteForm(
            state = QuoteUiState(
                loading = false,
                eventType = "Matrimonio",
                errors = com.example.lou_araya_macram.model.QuoteErrors(measurements = "Indica las medidas."),
            ),
            onEventType = {},
            onMeasurements = {},
            onMaterial = {},
            onColors = {},
            onNotes = {},
            onPickDate = {},
            onSubmit = {},
            modifier = Modifier.padding(16.dp),
        )
    }
}
