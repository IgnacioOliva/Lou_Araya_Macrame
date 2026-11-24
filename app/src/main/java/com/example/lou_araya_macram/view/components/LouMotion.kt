package com.example.lou_araya_macram.view.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer

@Composable
fun Modifier.girarSuave(): Modifier {
    val transition = rememberInfiniteTransition(label = "giro")
    val angle by transition.animateFloat(
        initialValue = -10f,
        targetValue = 10f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1400),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "angulo",
    )
    return graphicsLayer { rotationZ = angle }
}

@Composable
fun Modifier.rebotar(): Modifier {
    val transition = rememberInfiniteTransition(label = "rebote")
    val offset by transition.animateFloat(
        initialValue = 0f,
        targetValue = -16f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 700),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "desplazamiento",
    )
    return graphicsLayer { translationY = offset }
}
