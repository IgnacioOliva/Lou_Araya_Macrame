package com.example.lou_araya_macram.view.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.lou_araya_macram.data.local.SampleCatalog
import com.example.lou_araya_macram.data.repository.IndicadorRepository
import com.example.lou_araya_macram.model.Product
import com.example.lou_araya_macram.view.theme.Lou_Araya_MacraméTheme

@Composable
fun ProductCard(
    product: Product,
    isFavorite: Boolean,
    isAdmin: Boolean,
    onOpen: () -> Unit,
    onToggleFavorite: () -> Unit,
    onEdit: () -> Unit,
    modifier: Modifier = Modifier,
    valorDolarClp: Double? = null,
) {
    Card(onClick = onOpen, modifier = modifier.fillMaxWidth()) {
        Box {
            ProductArtwork(
                imagePath = product.imagePath,
                yarn = Color(product.yarnColor),
                background = Color(product.backgroundColor),
                seed = product.id.hashCode(),
                contentDescription = "Foto de ${product.name}",
                modifier = Modifier
                    .fillMaxWidth()
                    .height(132.dp),
            )
            if (!isAdmin) {
                IconButton(
                    onClick = onToggleFavorite,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp)
                        .background(Color.Black.copy(alpha = 0.35f), CircleShape),
                ) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                        contentDescription = if (isFavorite) {
                            "Quitar ${product.name} de favoritos"
                        } else {
                            "Guardar ${product.name} en favoritos"
                        },
                        tint = Color.White,
                    )
                }
            }
        }
        Column(
            modifier = Modifier.padding(12.dp),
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
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
            )
            valorDolarClp?.let { dolar ->
                Text(
                    text = "~ ${IndicadorRepository.formatearUsd(product.priceClp, dolar)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Text(
                text = product.availability.label,
                style = MaterialTheme.typography.bodySmall,
            )
            if (isAdmin) {
                TextButton(onClick = onEdit, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Filled.Edit, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Editar")
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ProductCardPreview() {
    Lou_Araya_MacraméTheme {
        ProductCard(
            product = SampleCatalog.products.first(),
            isFavorite = true,
            isAdmin = false,
            onOpen = {},
            onToggleFavorite = {},
            onEdit = {},
            modifier = Modifier.padding(16.dp),
        )
    }
}
