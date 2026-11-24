@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.example.lou_araya_macram.view.scanner

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.lou_araya_macram.data.local.SampleCatalog
import com.example.lou_araya_macram.model.ProductCategory
import com.example.lou_araya_macram.model.ProductQr
import com.example.lou_araya_macram.view.LocalAppContainer
import com.example.lou_araya_macram.viewmodel.ScanNavigation
import com.example.lou_araya_macram.viewmodel.ScannerViewModel
import com.example.lou_araya_macram.view.components.LouBottomBar
import com.example.lou_araya_macram.view.navigation.Routes

private data class SampleScan(val label: String, val payload: String)

private val sampleScans = listOf(
    SampleScan("Pieza", ProductQr.encode(SampleCatalog.products.first())),
    SampleScan("Colección", ProductQr.collection(ProductCategory.FESTIVALES)),
    SampleScan("Ajeno", "https://ejemplo.com/no-es-un-producto"),
)

@Composable
fun QrScannerScreen(
    onOpenProduct: (String) -> Unit,
    onOpenCollection: (ProductCategory) -> Unit,
    onNavigate: (String) -> Unit,
) {
    if (androidx.compose.ui.platform.LocalInspectionMode.current) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Escáner QR", style = MaterialTheme.typography.headlineSmall)
            Text("El código debe ser un JSON con los datos de la pieza.")
            sampleScans.forEach { Text(it.label) }
        }
        return
    }
    val container = LocalAppContainer.current
    val viewModel: ScannerViewModel = viewModel(factory = ScannerViewModel.factory(container))
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val role by container.session.role.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var granted by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED,
        )
    }
    var denied by remember { mutableStateOf(false) }
    var manualCode by remember { mutableStateOf("") }
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { accepted ->
        granted = accepted
        denied = !accepted
    }

    LaunchedEffect(viewModel) {
        viewModel.navigationEvents.collect { pending ->
            when (pending) {
                is ScanNavigation.Product -> onOpenProduct(pending.productId)
                is ScanNavigation.Collection -> onOpenCollection(pending.category)
            }
        }
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Escáner QR") }) },
        bottomBar = {
            LouBottomBar(
                role = role,
                currentRoute = Routes.SCANNER,
                onNavigate = onNavigate,
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(280.dp)
                    .padding(start = 16.dp, end = 16.dp, top = 8.dp)
                    .clip(RoundedCornerShape(20.dp)),
            ) {
                if (granted) {
                    CameraBarcodePreview(
                        onCode = viewModel::onCode,
                        modifier = Modifier.fillMaxSize(),
                    )
                    Canvas(Modifier.fillMaxSize()) {
                        val rectWidth = size.width * 0.72f
                        val rectHeight = size.height * 0.62f
                        drawRoundRect(
                            color = Color.White,
                            topLeft = Offset((size.width - rectWidth) / 2f, (size.height - rectHeight) / 2f),
                            size = Size(rectWidth, rectHeight),
                            cornerRadius = CornerRadius(28f, 28f),
                            style = Stroke(width = 4f),
                        )
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Text(
                            text = "Activa la cámara para leer el QR de una pieza, una etiqueta o una exhibición.",
                            textAlign = TextAlign.Center,
                            style = MaterialTheme.typography.bodyMedium,
                        )
                        Button(
                            onClick = { permissionLauncher.launch(Manifest.permission.CAMERA) },
                            modifier = Modifier.padding(top = 12.dp),
                        ) {
                            Text("Usar la cámara")
                        }
                        if (denied) {
                            Text(
                                text = "Si bloqueaste el permiso, habilítalo en los ajustes. Igual puedes escribir el código.",
                                textAlign = TextAlign.Center,
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.padding(top = 8.dp),
                            )
                        }
                    }
                }
            }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .imePadding()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                state.message?.let { message ->
                    Text(
                        text = message,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
                Text(
                    text = "O ingresa el código de la etiqueta",
                    style = MaterialTheme.typography.titleMedium,
                )
                OutlinedTextField(
                    value = manualCode,
                    onValueChange = { manualCode = it },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    label = { Text("Código") },
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = { viewModel.onCode(manualCode) }),
                )
                Button(
                    onClick = { viewModel.onCode(manualCode) },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("Buscar código")
                }
                Text("Códigos de prueba", style = MaterialTheme.typography.labelLarge)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    sampleScans.forEach { sample ->
                        AssistChip(
                            onClick = { viewModel.onCode(sample.payload) },
                            label = { Text(sample.label) },
                        )
                    }
                }
                Text(
                    text = "El QR debe ser un JSON de Lou Araya Macramé con los datos de la pieza. «Ajeno» muestra el error si el código no pertenece a la aplicación.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = "Cada acceso queda guardado una sola vez por perfil. Si lees el mismo código otra vez, solo se actualiza la hora.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                TextButton(onClick = viewModel::reset) {
                    Text("Escanear otro código")
                }
            }
        }
    }
}

@androidx.compose.ui.tooling.preview.Preview(showBackground = true)
@Composable
private fun QrScannerPreview() {
    com.example.lou_araya_macram.view.theme.Lou_Araya_MacraméTheme {
        QrScannerScreen(onOpenProduct = {}, onOpenCollection = {}, onNavigate = {})
    }
}
