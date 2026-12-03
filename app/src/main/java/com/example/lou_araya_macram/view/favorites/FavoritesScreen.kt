@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.example.lou_araya_macram.view.favorites

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.lou_araya_macram.model.Product
import com.example.lou_araya_macram.model.UserRole
import com.example.lou_araya_macram.view.LocalAppContainer
import com.example.lou_araya_macram.viewmodel.FavoritesViewModel
import com.example.lou_araya_macram.view.components.LouBottomBar
import com.example.lou_araya_macram.view.components.ProductArtwork
import com.example.lou_araya_macram.view.components.formatClp
import com.example.lou_araya_macram.view.navigation.Routes
import kotlinx.coroutines.launch

@Composable
fun FavoritesScreen(
    onOpenProduct: (String) -> Unit,
    onQuote: (String) -> Unit,
    onNavigate: (String) -> Unit,
) {
    val container = LocalAppContainer.current
    val viewModel: FavoritesViewModel = viewModel(factory = FavoritesViewModel.factory(container))
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    Scaffold(
        topBar = { TopAppBar(title = { Text("Favoritos") }) },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            LouBottomBar(
                role = state.role,
                currentRoute = Routes.FAVORITES,
                onNavigate = onNavigate,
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
            state.role != UserRole.CLIENTE -> {
                Text(
                    text = "La colección de favoritos está disponible para el perfil de cliente.",
                    modifier = Modifier.padding(innerPadding).padding(24.dp),
                    style = MaterialTheme.typography.bodyLarge,
                )
            }
            state.errorMessage != null -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = state.errorMessage.orEmpty(),
                        color = Color(0xFFC62828),
                        style = MaterialTheme.typography.bodyLarge,
                    )
                    Button(onClick = viewModel::refrescar) {
                        Text("Reintentar")
                    }
                }
            }
            state.products.isEmpty() -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = "Aún no guardas diseños. Márcalos con el corazón en el catálogo.",
                        style = MaterialTheme.typography.bodyLarge,
                    )
                    Button(onClick = { onNavigate(Routes.CATALOG) }) {
                        Text("Ir al catálogo")
                    }
                }
            }
            else -> {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    item {
                        Text(
                            text = "Tus favoritos se sincronizan directamente con el backend de Lou Araya Macramé.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    items(state.products, key = { it.id }) { product ->
                        FavoriteCard(
                            product = product,
                            onOpen = { onOpenProduct(product.id) },
                            onQuote = { onQuote(product.id) },
                            onRemove = {
                                viewModel.remove(product.id)
                                scope.launch {
                                    val result = snackbarHostState.showSnackbar(
                                        message = "Quitaste ${product.name} de tus favoritos",
                                        actionLabel = "Deshacer",
                                    )
                                    if (result == SnackbarResult.ActionPerformed) {
                                        viewModel.restore(product.id)
                                    }
                                }
                            },
                            modifier = Modifier.animateItem(),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FavoriteCard(
    product: Product,
    onOpen: () -> Unit,
    onQuote: () -> Unit,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(onClick = onOpen, modifier = modifier.fillMaxWidth()) {
        Row {
            ProductArtwork(
                imagePath = product.imagePath,
                yarn = Color(product.yarnColor),
                background = Color(product.backgroundColor),
                seed = product.id.hashCode(),
                contentDescription = "Foto de ${product.name}",
                modifier = Modifier.size(112.dp),
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = product.name,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = product.category.label,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = formatClp(product.priceClp),
                    color = MaterialTheme.colorScheme.primary,
                    style = MaterialTheme.typography.titleMedium,
                )
                Row {
                    TextButton(onClick = onQuote) { Text("Cotizar") }
                    TextButton(onClick = onRemove) { Text("Quitar") }
                }
            }
        }
    }
}

@androidx.compose.ui.tooling.preview.Preview(showBackground = true)
@Composable
private fun FavoritesScreenPreview() {
    com.example.lou_araya_macram.view.theme.Lou_Araya_MacraméTheme {
        FavoriteCard(
            product = com.example.lou_araya_macram.data.local.SampleCatalog.products.first(),
            onOpen = {},
            onQuote = {},
            onRemove = {},
            modifier = Modifier.padding(16.dp),
        )
    }
}
