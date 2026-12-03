@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.example.lou_araya_macram.view.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.lou_araya_macram.data.repository.IndicadorRepository
import com.example.lou_araya_macram.model.Availability
import com.example.lou_araya_macram.model.Product
import com.example.lou_araya_macram.model.UserRole
import com.example.lou_araya_macram.view.LocalAppContainer
import com.example.lou_araya_macram.viewmodel.ProductDetailViewModel
import com.example.lou_araya_macram.model.ProductQr
import com.example.lou_araya_macram.view.components.MacrameVisual
import com.example.lou_araya_macram.view.components.ProductArtwork
import com.example.lou_araya_macram.view.components.formatClp

@Composable
fun ProductDetailScreen(
    onBack: () -> Unit,
    onEdit: (String) -> Unit,
    onQuote: (String) -> Unit,
) {
    val container = LocalAppContainer.current
    val viewModel: ProductDetailViewModel = viewModel(factory = ProductDetailViewModel.factory(container))
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val product = state.product

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = product?.name ?: "Detalle",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                },
            )
        },
        bottomBar = {
            if (product != null) {
                DetailActions(
                    product = product,
                    isFavorite = state.isFavorite,
                    isClient = state.role == UserRole.CLIENTE,
                    onToggleFavorite = viewModel::toggleFavorite,
                    onQuote = { onQuote(product.id) },
                    onEdit = { onEdit(product.id) },
                )
            }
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
            state.errorMessage != null && product == null -> {
                Column(
                    modifier = Modifier.padding(innerPadding).padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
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
            product == null -> {
                Text(
                    text = "Este diseño ya no está en el catálogo.",
                    modifier = Modifier.padding(innerPadding).padding(24.dp),
                    style = MaterialTheme.typography.bodyLarge,
                )
            }
            else -> {
                DetailContent(
                    product = product,
                    isClient = state.role == UserRole.CLIENTE,
                    valorDolarClp = state.valorDolarClp,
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
private fun DetailContent(
    product: Product,
    isClient: Boolean,
    valorDolarClp: Double? = null,
    modifier: Modifier = Modifier,
) {
    val pagerState = rememberPagerState(pageCount = { 2 })
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .fillMaxWidth()
                .height(240.dp)
                .clip(RoundedCornerShape(20.dp)),
        ) { page ->
            if (page == 0 && product.imagePath.isNotBlank()) {
                ProductArtwork(
                    imagePath = product.imagePath,
                    yarn = Color(product.yarnColor),
                    background = Color(product.backgroundColor),
                    seed = product.id.hashCode(),
                    contentDescription = "Foto de ${product.name}",
                    modifier = Modifier.fillMaxSize(),
                )
            } else {
                MacrameVisual(
                    yarn = Color(product.yarnColor),
                    background = Color(product.backgroundColor),
                    seed = product.id.hashCode() + page,
                    contentDescription = "Ilustración de ${product.name}",
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
        ) {
            repeat(2) { index ->
                val color = if (pagerState.currentPage == index) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.outlineVariant
                }
                Box(
                    Modifier
                        .padding(horizontal = 4.dp)
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(color),
                )
            }
        }
        Text("Referencia visual del tejido", style = MaterialTheme.typography.bodySmall)
        Text(product.collectionName, style = MaterialTheme.typography.labelLarge)
        Text(product.category.label, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(
            text = formatClp(product.priceClp),
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.primary,
        )
        valorDolarClp?.let { dolar ->
            Text(
                text = "Referencia internacional: ~ ${IndicadorRepository.formatearUsd(product.priceClp, dolar)} (1 USD = ${formatClp(dolar.toInt())} · mindicador.cl)",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Text("Precio referencial", style = MaterialTheme.typography.bodySmall)
        Surface(
            color = if (product.availability == Availability.A_PEDIDO) {
                MaterialTheme.colorScheme.secondaryContainer
            } else {
                MaterialTheme.colorScheme.primaryContainer
            },
            shape = RoundedCornerShape(16.dp),
        ) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(product.availability.label, style = MaterialTheme.typography.titleMedium)
                Text(product.availability.explanation, style = MaterialTheme.typography.bodyMedium)
            }
        }
        if (!isClient) {
            Text(
                text = "Estás revisando los datos publicados.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Text(product.description, style = MaterialTheme.typography.bodyLarge)
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            SpecCard(
                title = "Dimensiones",
                value = "${product.widthCm} × ${product.heightCm} cm",
                modifier = Modifier.weight(1f),
            )
            SpecCard(
                title = "Materiales",
                value = product.materials,
                modifier = Modifier.weight(1f),
            )
        }
        SpecCard(
            title = "Código QR",
            value = ProductQr.encode(product),
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun SpecCard(
    title: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
    ) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(title, style = MaterialTheme.typography.labelLarge)
            Text(value, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
private fun DetailActions(
    product: Product,
    isFavorite: Boolean,
    isClient: Boolean,
    onToggleFavorite: () -> Unit,
    onQuote: () -> Unit,
    onEdit: () -> Unit,
) {
    Surface(tonalElevation = 3.dp) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (isClient) {
                Button(onClick = onQuote, modifier = Modifier.fillMaxWidth()) {
                    Text("Solicitar cotización")
                }
                OutlinedButton(onClick = onToggleFavorite, modifier = Modifier.fillMaxWidth()) {
                    Text(if (isFavorite) "Quitar de favoritos" else "Guardar en favoritos")
                }
            } else {
                Button(onClick = onEdit, modifier = Modifier.fillMaxWidth()) {
                    Text("Editar publicación")
                }
            }
            if (product.availability == Availability.A_PEDIDO && isClient) {
                Text(
                    text = "La cotización define medidas, colores y fecha de este trabajo a pedido.",
                    style = MaterialTheme.typography.bodySmall,
                )
            }
        }
    }
}

@androidx.compose.ui.tooling.preview.Preview(showBackground = true)
@Composable
private fun ProductDetailPreview() {
    com.example.lou_araya_macram.view.theme.Lou_Araya_MacraméTheme {
        DetailContent(
            product = com.example.lou_araya_macram.data.local.SampleCatalog.products.first(),
            isClient = true,
            modifier = Modifier.padding(16.dp),
        )
    }
}
