@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.example.lou_araya_macram.view.catalog

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.lou_araya_macram.data.local.SampleCatalog
import com.example.lou_araya_macram.model.ProductCategory
import com.example.lou_araya_macram.model.UserRole
import com.example.lou_araya_macram.view.LocalAppContainer
import com.example.lou_araya_macram.viewmodel.CatalogViewModel
import com.example.lou_araya_macram.view.components.LouBottomBar
import com.example.lou_araya_macram.view.components.ProductCard
import com.example.lou_araya_macram.view.components.formatClp
import com.example.lou_araya_macram.view.navigation.Routes

@Composable
fun CatalogScreen(
    onOpenProduct: (String) -> Unit,
    onEditProduct: (String) -> Unit,
    onNavigate: (String) -> Unit,
) {
    if (LocalInspectionMode.current) {
        CatalogPreview()
        return
    }
    val container = LocalAppContainer.current
    val viewModel: CatalogViewModel = viewModel(factory = CatalogViewModel.factory(container))
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = { TopAppBar(title = { Text("Catálogo") }) },
        bottomBar = {
            LouBottomBar(
                role = state.role,
                currentRoute = Routes.CATALOG,
                onNavigate = onNavigate,
            )
        },
    ) { innerPadding ->
        LazyVerticalGrid(
            columns = GridCells.Adaptive(168.dp),
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                CatalogHeader(
                    query = state.query,
                    category = state.category,
                    valorDolarClp = state.valorDolarClp,
                    onQueryChange = viewModel::onQueryChange,
                    onCategory = viewModel::selectCategory,
                )
            }
            when {
                state.loading -> {
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(32.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            CircularProgressIndicator()
                        }
                    }
                }
                state.errorMessage != null -> {
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(
                                text = state.errorMessage.orEmpty(),
                                color = Color(0xFFC62828),
                                style = MaterialTheme.typography.bodyMedium,
                            )
                            Button(onClick = viewModel::refrescar) {
                                Text("Reintentar")
                            }
                        }
                    }
                }
                state.products.isEmpty() -> {
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        Text(
                            text = "Ningún diseño coincide con tu búsqueda.",
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.padding(top = 12.dp),
                        )
                    }
                }
                else -> {
                    items(state.products, key = { it.id }) { product ->
                        ProductCard(
                            product = product,
                            isFavorite = product.id in state.favoriteIds,
                            isAdmin = state.role == UserRole.ADMINISTRADOR,
                            onOpen = { onOpenProduct(product.id) },
                            onToggleFavorite = { viewModel.toggleFavorite(product.id) },
                            onEdit = { onEditProduct(product.id) },
                            valorDolarClp = state.valorDolarClp,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CatalogHeader(
    query: String,
    category: ProductCategory?,
    valorDolarClp: Double?,
    onQueryChange: (String) -> Unit,
    onCategory: (ProductCategory?) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = "Piezas de macramé para matrimonios, festivales e interiores.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        valorDolarClp?.let { dolar ->
            Surface(
                color = MaterialTheme.colorScheme.secondaryContainer,
                shape = MaterialTheme.shapes.small,
            ) {
                Text(
                    text = "Tipo de cambio hoy (mindicador.cl): 1 USD = ${formatClp(dolar.toInt())}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                )
            }
        }
        OutlinedTextField(
            value = query,
            onValueChange = onQueryChange,
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            label = { Text("Buscar pieza, material o colección") },
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
        )
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            item {
                FilterChip(
                    selected = category == null,
                    onClick = { onCategory(null) },
                    label = { Text("Todas") },
                )
            }
            items(ProductCategory.entries) { option ->
                FilterChip(
                    selected = category == option,
                    onClick = { onCategory(option) },
                    label = { Text(option.label) },
                )
            }
        }
    }
}

@Composable
private fun CatalogPreview() {
    Column(
        modifier = Modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("Catálogo", style = MaterialTheme.typography.headlineSmall)
        SampleCatalog.products.take(2).forEach { product ->
            ProductCard(
                product = product,
                isFavorite = false,
                isAdmin = false,
                onOpen = {},
                onToggleFavorite = {},
                onEdit = {},
            )
        }
    }
}

@androidx.compose.ui.tooling.preview.Preview(showBackground = true)
@Composable
private fun CatalogScreenPreview() {
    com.example.lou_araya_macram.view.theme.Lou_Araya_MacraméTheme {
        CatalogScreen(onOpenProduct = {}, onEditProduct = {}, onNavigate = {})
    }
}
