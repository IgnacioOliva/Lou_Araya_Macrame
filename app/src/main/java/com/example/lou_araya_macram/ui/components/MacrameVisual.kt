package com.example.lou_araya_macram.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics

@Composable
fun MacrameVisual(
    yarn: Color,
    background: Color,
    seed: Int,
    modifier: Modifier = Modifier,
    contentDescription: String? = null,
) {
    val described = if (contentDescription == null) {
        modifier
    } else {
        modifier.semantics { this.contentDescription = contentDescription }
    }
    Canvas(described.background(background)) {
        val count = 5 + nonNegativeMod(seed, 3)
        val stroke = size.minDimension / 46f
        for (index in 0 until count) {
            val x = size.width * (index + 1f) / (count + 1f)
            drawLine(
                color = yarn,
                start = Offset(x, size.height * 0.06f),
                end = Offset(x, size.height * 0.94f),
                strokeWidth = stroke,
                cap = StrokeCap.Round,
            )
            val knots = 2 + nonNegativeMod(seed + index, 3)
            for (knot in 1..knots) {
                val y = size.height * (0.18f + knot * (0.62f / (knots + 1)))
                drawCircle(color = yarn, radius = stroke * 1.45f, center = Offset(x, y))
            }
            if (index < count - 1) {
                val next = size.width * (index + 2f) / (count + 1f)
                val y1 = size.height * (0.3f + (index % 2) * 0.1f)
                drawLine(
                    color = yarn.copy(alpha = 0.85f),
                    start = Offset(x, y1),
                    end = Offset(next, y1 + size.height * 0.16f),
                    strokeWidth = stroke * 0.7f,
                    cap = StrokeCap.Round,
                )
            }
        }
    }
}

private fun nonNegativeMod(value: Int, divisor: Int): Int {
    val remainder = value % divisor
    return if (remainder < 0) remainder + divisor else remainder
}
