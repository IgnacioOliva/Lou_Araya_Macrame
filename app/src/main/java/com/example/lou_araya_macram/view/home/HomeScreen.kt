package com.example.lou_araya_macram.view.home

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.lou_araya_macram.R
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.lou_araya_macram.model.Product
import com.example.lou_araya_macram.model.UserRole
import com.example.lou_araya_macram.viewmodel.HomeViewModel
import com.example.lou_araya_macram.view.LocalAppContainer
import com.example.lou_araya_macram.view.components.ProductArtwork
import com.example.lou_araya_macram.view.components.girarSuave
import com.example.lou_araya_macram.view.components.rebotar
import com.example.lou_araya_macram.view.components.formatClp
import com.example.lou_araya_macram.view.components.LouBottomBar
import com.example.lou_araya_macram.view.navigation.Routes
import com.example.lou_araya_macram.view.theme.CreamBackground
import com.example.lou_araya_macram.view.theme.TerracottaPrimary
import com.example.lou_araya_macram.view.theme.TextDark
import com.example.lou_araya_macram.view.theme.TextMedium

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    userName: String,
    role: UserRole,
    onNavigate: (String) -> Unit,
    onNavigateToMap: () -> Unit,
    onNavigateToCatalog: () -> Unit,
    onNavigateToScanner: () -> Unit,
    onNavigateToQuote: () -> Unit,
    onNavigateToManagement: () -> Unit,
    onNavigateToProfile: () -> Unit,
    onNavigateToNotifications: () -> Unit,
) {
    val container = LocalAppContainer.current
    val viewModel: HomeViewModel = viewModel(factory = HomeViewModel.factory(container))
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    HomeScreenContent(
        userName = userName,
        role = role,
        products = state.products,
        errorMessage = state.errorMessage,
        onRetry = viewModel::refrescar,
        onNavigate = onNavigate,
        onNavigateToMap = onNavigateToMap,
        onNavigateToCatalog = onNavigateToCatalog,
        onNavigateToScanner = onNavigateToScanner,
        onNavigateToQuote = onNavigateToQuote,
        onNavigateToManagement = onNavigateToManagement,
        onNavigateToProfile = onNavigateToProfile,
        onNavigateToNotifications = onNavigateToNotifications,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreenContent(
    userName: String,
    role: UserRole,
    products: List<Product>,
    errorMessage: String? = null,
    onRetry: () -> Unit = {},
    onNavigate: (String) -> Unit,
    onNavigateToMap: () -> Unit,
    onNavigateToCatalog: () -> Unit,
    onNavigateToScanner: () -> Unit,
    onNavigateToQuote: () -> Unit,
    onNavigateToManagement: () -> Unit,
    onNavigateToProfile: () -> Unit,
    onNavigateToNotifications: () -> Unit,
) {
    val scrollState = rememberScrollState()
    val featured = products.take(3)
    var tallerAbierto by remember { mutableStateOf(false) }

    Scaffold(
        bottomBar = {
            LouBottomBar(
                role = role,
                currentRoute = Routes.HOME,
                onNavigate = onNavigate,
            )
        },
        containerColor = CreamBackground
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(scrollState)
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            errorMessage?.let { mensaje ->
                Text(
                    text = mensaje,
                    color = Color(0xFFC62828),
                    modifier = Modifier.padding(horizontal = 20.dp),
                )
                TextButton(onClick = onRetry, modifier = Modifier.padding(horizontal = 12.dp)) {
                    Text("Reintentar")
                }
            }

            // 1. Header: Perfil, Saludo y Notificación
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(TerracottaPrimary)
                            .clickable { onNavigateToProfile() },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (userName.isNotEmpty()) userName.take(1).uppercase() else "C",
                            color = Color.White,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column {
                        Text(
                            text = "Bienvenido, $userName",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextDark,
                            modifier = Modifier.girarSuave(),
                        )
                        Text(
                            text = "Qué bueno tenerte aquí 😁",
                            fontSize = 13.sp,
                            color = TextMedium
                        )
                    }
                }

                Box {
                    IconButton(onClick = onNavigateToNotifications) {
                        Icon(
                            imageVector = Icons.Default.Notifications,
                            contentDescription = "Notificaciones",
                            tint = TextDark,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(Color.Red)
                            .align(Alignment.TopEnd)
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // 2. Banner Promocional con Imagen de Fondo
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(170.dp)
                    .padding(horizontal = 20.dp),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = TerracottaPrimary)
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    Image(
                        painter = painterResource(id = R.drawable.banner_bodas),
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.35f))
                    )

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = "Colección\nBodas de Ensueño",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                lineHeight = 24.sp
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Diseños únicos para tu gran día",
                                fontSize = 12.sp,
                                color = Color.White.copy(alpha = 0.9f)
                            )
                        }

                        Button(
                            onClick = onNavigateToCatalog,
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFF8F0)),
                            shape = RoundedCornerShape(20.dp),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = "Ver colección",
                                color = TerracottaPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Card(
                onClick = { tallerAbierto = !tallerAbierto },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .animateContentSize(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.producto_tapiz),
                        contentDescription = "Tapiz de macramé",
                        modifier = Modifier
                            .size(96.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .rebotar(),
                        contentScale = ContentScale.Crop,
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Piezas tejidas a mano",
                            fontWeight = FontWeight.Bold,
                            color = TextDark,
                        )
                        if (tallerAbierto) {
                            Text(
                                text = "Cada nudo se arma en el taller de Lou Araya para bodas, ferias y rincones de la casa.",
                                color = TextMedium,
                                fontSize = 13.sp,
                            )
                        } else {
                            Text(
                                text = "Toca para conocer el taller",
                                color = TextMedium,
                                fontSize = 13.sp,
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // 3. Accesos Rápidos
            Text(
                text = "Accesos rápidos",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = TextDark,
                modifier = Modifier.padding(horizontal = 20.dp)
            )

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                QuickAccessItem(
                    title = "Catálogo",
                    icon = Icons.Default.List,
                    onClick = onNavigateToCatalog
                )
                QuickAccessItem(
                    title = "Mapa",
                    icon = Icons.Default.LocationOn,
                    onClick = { onNavigateToMap() } // Trigger map navigation from quick access
                )
                QuickAccessItem(
                    title = "Escanear\nQR",
                    icon = Icons.Default.Share,
                    onClick = onNavigateToScanner
                )
                QuickAccessItem(
                    title = "Solicitudes",
                    icon = Icons.Default.Email,
                    onClick = onNavigateToQuote
                )
                QuickAccessItem(
                    title = "Gestión",
                    icon = Icons.Default.Settings,
                    onClick = onNavigateToManagement
                )
            }

            Spacer(modifier = Modifier.height(28.dp))

            // 4. Productos Destacados
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Productos destacados",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextDark
                )
                Text(
                    text = "Ver todos",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = TerracottaPrimary,
                    modifier = Modifier.clickable { onNavigateToCatalog() }
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.padding(bottom = 20.dp)
            ) {
                items(featured, key = { it.id }) { product ->
                    ProductCardItem(product = product, onClick = onNavigateToCatalog)
                }
            }
        }
    }
}

@Composable
fun QuickAccessItem(
    title: String,
    icon: ImageVector,
    onClick: () -> Unit = { }
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable { onClick() }
    ) {
        Box(
            modifier = Modifier
                .size(54.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(TerracottaPrimary),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = Color.White,
                modifier = Modifier.size(26.dp)
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = title,
            fontSize = 11.sp,
            color = TextDark,
            fontWeight = FontWeight.Medium,
            lineHeight = 12.sp
        )
    }
}

@Composable
fun ProductCardItem(product: Product, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = Modifier
            .width(160.dp)
            .height(180.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column {
            ProductArtwork(
                imagePath = product.imagePath,
                yarn = Color(product.yarnColor),
                background = Color(product.backgroundColor),
                seed = product.id.hashCode(),
                contentDescription = "Foto de ${product.name}",
                modifier = Modifier
                    .fillMaxWidth()
                    .height(110.dp)
            )
            Column(modifier = Modifier.padding(10.dp)) {
                Text(
                    text = product.name,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextDark,
                    maxLines = 1
                )
                Text(
                    text = formatClp(product.priceClp),
                    fontSize = 12.sp,
                    color = TerracottaPrimary,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@androidx.compose.ui.tooling.preview.Preview(showBackground = true, heightDp = 900)
@Composable
private fun HomeScreenPreview() {
    com.example.lou_araya_macram.view.theme.Lou_Araya_MacraméTheme {
        HomeScreenContent(
            userName = "María",
            role = UserRole.CLIENTE,
            products = com.example.lou_araya_macram.data.local.SampleCatalog.products.take(3),
            onNavigate = {},
            onNavigateToMap = {},
            onNavigateToCatalog = {},
            onNavigateToScanner = {},
            onNavigateToQuote = {},
            onNavigateToManagement = {},
            onNavigateToProfile = {},
            onNavigateToNotifications = {},
        )
    }
}
