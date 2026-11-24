package com.example.lou_araya_macram.view.auth

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.lou_araya_macram.R
import com.example.lou_araya_macram.view.components.girarSuave
import com.example.lou_araya_macram.view.components.rebotar
import com.example.lou_araya_macram.view.theme.TerracottaPrimary
import com.example.lou_araya_macram.view.theme.TextDark
import com.example.lou_araya_macram.view.theme.TextMedium

@Composable
fun WelcomeScreen(
    onNavigateToLogin: () -> Unit,
    onNavigateToRegister: () -> Unit
) {
    var mostrarMas by remember { mutableStateOf(false) }
    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        // Imagen de fondo local desde la carpeta drawable
        Image(
            painter = painterResource(id = R.drawable.fondo_macrame), // Cambia "fondo_macrame" si tu archivo se llama diferente
            contentDescription = "Fondo Macramé",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        // Capa de degradado translúcido para que los textos se lean perfecto
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFFFAF5E9).copy(alpha = 0.85f),
                            Color(0xFFFAF5E9).copy(alpha = 0.95f)
                        )
                    )
                )
        )

        // Contenido de la pantalla
        Column(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding() // respeta la barra de estado y la de navegación (edge-to-edge)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Spacer(modifier = Modifier.height(32.dp))

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "Lou Araya\nMacramé",
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextDark,
                    textAlign = TextAlign.Center,
                    lineHeight = 36.sp,
                    modifier = Modifier.girarSuave(),
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Arte en fibras que\ndecora tus historias",
                    fontSize = 18.sp,
                    color = TextMedium,
                    textAlign = TextAlign.Center
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .animateContentSize(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.producto_colgante),
                    contentDescription = "Colgante de macramé",
                    modifier = Modifier
                        .size(120.dp)
                        .align(Alignment.CenterHorizontally)
                        .rebotar(),
                    contentScale = ContentScale.Fit,
                )
                FeatureItem(text = "Diseños artesanales únicos")
                FeatureItem(text = "Para hogares, eventos y más")
                if (mostrarMas) {
                    FeatureItem(text = "Encuentra en ferias y showrooms")
                    FeatureItem(text = "Solicita diseños personalizados")
                }
                TextButton(onClick = { mostrarMas = !mostrarMas }) {
                    Text(if (mostrarMas) "Ver menos" else "Ver más", color = TerracottaPrimary)
                }
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = onNavigateToRegister,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = TerracottaPrimary),
                    shape = RoundedCornerShape(25.dp)
                ) {
                    Text(text = "Comenzar", fontSize = 16.sp, color = Color.White)
                }

                OutlinedButton(
                    onClick = onNavigateToLogin,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(25.dp)
                ) {
                    Text(text = "Ya tengo cuenta", fontSize = 16.sp, color = TerracottaPrimary)
                }
            }
        }
    }
}

@Composable
fun FeatureItem(text: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(vertical = 4.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = TerracottaPrimary.copy(alpha = 0.2f),
            modifier = Modifier.size(24.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text("✓", color = TerracottaPrimary, fontWeight = FontWeight.Bold)
            }
        }
        Spacer(modifier = Modifier.width(12.dp))
        Text(text = text, fontSize = 15.sp, color = TextDark)
    }
}

@androidx.compose.ui.tooling.preview.Preview(showBackground = true)
@Composable
private fun WelcomeScreenPreview() {
    WelcomeScreen(onNavigateToLogin = {}, onNavigateToRegister = {})
}