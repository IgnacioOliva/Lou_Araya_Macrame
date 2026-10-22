package com.example.lou_araya_macram.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.lou_araya_macram.data.CampaignStatus
import com.example.lou_araya_macram.data.ProductStatus
import com.example.lou_araya_macram.data.RequestStatus
import com.example.lou_araya_macram.data.UserRole

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LouArayaHeader(
    title: String,
    subtitle: String? = null,
    activeRole: UserRole,
    onRoleToggle: () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp,
        shadowElevation = 2.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Lou Araya Macramé",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.2.sp
                    )
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (!subtitle.isNull_or_empty()) {
                        Text(
                            text = subtitle ?: "",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                // Role Toggle Chip
                FilterChip(
                    selected = activeRole == UserRole.ADMINISTRADOR,
                    onClick = onRoleToggle,
                    label = {
                        Text(
                            text = if (activeRole == UserRole.ADMINISTRADOR) "Admin" else "Cliente",
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = if (activeRole == UserRole.ADMINISTRADOR)
                                Icons.Default.AdminPanelSettings else Icons.Default.Person,
                            contentDescription = "Rol",
                            modifier = Modifier.size(16.dp)
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                )
            }
        }
    }
}

private fun String?.isNull_or_empty(): Boolean = this == null || this.trim().isEmpty()

@Composable
fun StatusBadge(
    text: String,
    containerColor: Color,
    contentColor: Color
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(containerColor)
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(
            text = text,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            color = contentColor
        )
    }
}

@Composable
fun ProductStatusBadge(status: ProductStatus) {
    val (color, textColor) = when (status) {
        ProductStatus.ACTIVO -> Color(0xFFE8F5E9) to Color(0xFF2E7D32)
        ProductStatus.INACTIVO -> Color(0xFFFFEBEE) to Color(0xFFC62828)
        ProductStatus.A_PEDIDO -> Color(0xFFFFF8E1) to Color(0xFFF57F17)
    }
    StatusBadge(text = status.label, containerColor = color, contentColor = textColor)
}

@Composable
fun CampaignStatusBadge(status: CampaignStatus) {
    val (color, textColor) = when (status) {
        CampaignStatus.PUBLICADA -> Color(0xFFE8F5E9) to Color(0xFF2E7D32)
        CampaignStatus.BORRADOR -> Color(0xFFECEFF1) to Color(0xFF455A64)
        CampaignStatus.FINALIZADA -> Color(0xFFFFEBEE) to Color(0xFFC62828)
    }
    StatusBadge(text = status.displayName, containerColor = color, contentColor = textColor)
}

@Composable
fun RequestStatusBadge(status: RequestStatus) {
    val (color, textColor) = when (status) {
        RequestStatus.PENDIENTE -> Color(0xFFFFF3E0) to Color(0xFFE65100)
        RequestStatus.EN_COTIZACION -> Color(0xFFE3F2FD) to Color(0xFF1565C0)
        RequestStatus.APROBADA -> Color(0xFFE8F5E9) to Color(0xFF2E7D32)
        RequestStatus.EN_PROCESO -> Color(0xFFF3E5F5) to Color(0xFF7B1FA2)
        RequestStatus.COMPLETADA -> Color(0xFFE0F2F1) to Color(0xFF00695C)
        RequestStatus.RECHAZADA -> Color(0xFFFFEBEE) to Color(0xFFC62828)
    }
    StatusBadge(text = status.displayName, containerColor = color, contentColor = textColor)
}
