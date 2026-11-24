package com.example.lou_araya_macram.view.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val FieldErrorRed = Color(0xFFC62828)

@Composable
fun FieldError(message: String) {
    Text(
        text = message,
        color = FieldErrorRed,
        style = MaterialTheme.typography.bodySmall,
    )
}

@Composable
fun fieldErrorSupport(message: String?): (@Composable () -> Unit)? {
    return message?.let { msg -> { FieldError(msg) } }
}
