@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.example.lou_araya_macram.ui.catalog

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
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.lou_araya_macram.domain.ProductCategory
import com.example.lou_araya_macram.domain.UserRole
import com.example.lou_araya_macram.ui.LocalAppContainer
import com.example.lou_araya_macram.ui.components.LouBottomBar
import com.example.lou_araya_macram.ui.components.ProductCard
import com.example.lou_araya_macram.ui.navigation.Routes

@Composable
fun CatalogScreen(
    onOpenProduct: (String) -> Unit,
    onEditProduct: (String) -> Unit,
    onNavigate: (String) -> Unit,
) {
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
                    role = state.role,
                    onQueryChange = viewModel::onQueryChange,
                    onCategory = viewModel::selectCategory,
                    onRole = viewModel::setRole,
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
    role: UserRole,
    onQueryChange: (String) -> Unit,
    onCategory: (ProductCategory?) -> Unit,
    onRole: (UserRole) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = "Piezas de macramé para matrimonios, festivales e interiores.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = "Rol de demostración, hasta que exista el inicio de sesión.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            UserRole.entries.forEachIndexed { index, option ->
                SegmentedButton(
                    selected = role == option,
                    onClick = { onRole(option) },
                    shape = SegmentedButtonDefaults.itemShape(index, UserRole.entries.size),
                    icon = {},
                    label = {
                        Text(if (option == UserRole.CLIENTE) "Cliente" else "Administrador")
                    },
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
