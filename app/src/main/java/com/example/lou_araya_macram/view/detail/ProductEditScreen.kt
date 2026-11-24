@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.example.lou_araya_macram.view.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.lou_araya_macram.model.Availability
import com.example.lou_araya_macram.model.ProductCategory
import com.example.lou_araya_macram.view.LocalAppContainer
import com.example.lou_araya_macram.viewmodel.EditUiState
import com.example.lou_araya_macram.viewmodel.ProductEditViewModel
import com.example.lou_araya_macram.view.components.FieldError
import com.example.lou_araya_macram.view.components.SelectField

@Composable
fun ProductEditScreen(onBack: () -> Unit) {
    val container = LocalAppContainer.current
    val viewModel: ProductEditViewModel = viewModel(factory = ProductEditViewModel.factory(container))
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(state.saved) {
        if (state.saved) onBack()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Editar publicación") },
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
            !state.isAdmin -> {
                Text(
                    text = "Solo el administrador puede editar una publicación.",
                    modifier = Modifier.padding(innerPadding).padding(24.dp),
                    style = MaterialTheme.typography.bodyLarge,
                )
            }
            state.missing -> {
                Text(
                    text = "Este diseño ya no está en el catálogo.",
                    modifier = Modifier.padding(innerPadding).padding(24.dp),
                    style = MaterialTheme.typography.bodyLarge,
                )
            }
            else -> {
                EditForm(
                    state = state,
                    onName = viewModel::onName,
                    onDescription = viewModel::onDescription,
                    onCategory = viewModel::onCategory,
                    onAvailability = viewModel::onAvailability,
                    onPrice = viewModel::onPrice,
                    onWidth = viewModel::onWidth,
                    onHeight = viewModel::onHeight,
                    onMaterials = viewModel::onMaterials,
                    onSave = viewModel::save,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                )
            }
        }
    }
}

@Composable
private fun EditForm(
    state: EditUiState,
    onName: (String) -> Unit,
    onDescription: (String) -> Unit,
    onCategory: (String) -> Unit,
    onAvailability: (String) -> Unit,
    onPrice: (String) -> Unit,
    onWidth: (String) -> Unit,
    onHeight: (String) -> Unit,
    onMaterials: (String) -> Unit,
    onSave: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = "Los cambios se guardan en el catálogo de este dispositivo.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        OutlinedTextField(
            value = state.name,
            onValueChange = onName,
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Nombre") },
            isError = state.nameError != null,
            supportingText = state.nameError?.let { error -> { FieldError(error) } },
            singleLine = true,
        )
        OutlinedTextField(
            value = state.description,
            onValueChange = onDescription,
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Descripción") },
            isError = state.descriptionError != null,
            supportingText = state.descriptionError?.let { error -> { FieldError(error) } },
            minLines = 3,
        )
        SelectField(
            label = "Categoría",
            value = state.categoryLabel,
            options = ProductCategory.entries.map { it.label },
            error = null,
            onValue = onCategory,
            modifier = Modifier.fillMaxWidth(),
        )
        SelectField(
            label = "Disponibilidad",
            value = state.availabilityLabel,
            options = Availability.entries.map { it.label },
            error = null,
            onValue = onAvailability,
            modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
            value = state.priceText,
            onValueChange = onPrice,
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Precio referencial (CLP)") },
            isError = state.priceError != null,
            supportingText = state.priceError?.let { error -> { FieldError(error) } },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
        )
        OutlinedTextField(
            value = state.widthText,
            onValueChange = onWidth,
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Ancho (cm)") },
            isError = state.widthError != null,
            supportingText = state.widthError?.let { error -> { FieldError(error) } },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
        )
        OutlinedTextField(
            value = state.heightText,
            onValueChange = onHeight,
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Alto (cm)") },
            isError = state.heightError != null,
            supportingText = state.heightError?.let { error -> { FieldError(error) } },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
        )
        OutlinedTextField(
            value = state.materials,
            onValueChange = onMaterials,
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Materiales") },
            isError = state.materialsError != null,
            supportingText = state.materialsError?.let { error -> { FieldError(error) } },
            singleLine = true,
        )
        Button(
            onClick = onSave,
            enabled = !state.saving,
            modifier = Modifier.fillMaxWidth(),
        ) {
            if (state.saving) {
                CircularProgressIndicator(
                    modifier = Modifier.size(18.dp),
                    strokeWidth = 2.dp,
                )
            } else {
                Text("Guardar cambios")
            }
        }
    }
}

@androidx.compose.ui.tooling.preview.Preview(showBackground = true)
@Composable
private fun ProductEditPreview() {
    com.example.lou_araya_macram.view.theme.Lou_Araya_MacraméTheme {
        EditForm(
            state = EditUiState(
                loading = false,
                isAdmin = true,
                name = "Arco nupcial",
                description = "Pieza tejida a mano.",
                priceText = "189000",
                widthText = "180",
                heightText = "220",
                materials = "Algodón",
                nameError = "Escribe el nombre.",
            ),
            onName = {},
            onDescription = {},
            onCategory = {},
            onAvailability = {},
            onPrice = {},
            onWidth = {},
            onHeight = {},
            onMaterials = {},
            onSave = {},
            modifier = Modifier.padding(16.dp),
        )
    }
}
