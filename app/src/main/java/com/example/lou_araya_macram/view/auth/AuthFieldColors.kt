package com.example.lou_araya_macram.view.auth

import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.TextFieldColors
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.example.lou_araya_macram.view.theme.TerracottaPrimary
import com.example.lou_araya_macram.view.theme.TextDark
import com.example.lou_araya_macram.view.theme.TextMedium

/** Cajas de texto con fondo blanco sólido (antes se veían transparentes sobre el fondo crema). */
@Composable
fun authFieldColors(): TextFieldColors = OutlinedTextFieldDefaults.colors(
    focusedContainerColor = Color.White,
    unfocusedContainerColor = Color.White,
    errorContainerColor = Color.White,
    focusedTextColor = TextDark,
    unfocusedTextColor = TextDark,
    errorTextColor = TextDark,
    cursorColor = TerracottaPrimary,
    focusedBorderColor = TerracottaPrimary,
    unfocusedBorderColor = Color(0xFFD8CBB8),
    focusedLabelColor = TerracottaPrimary,
    unfocusedLabelColor = TextMedium,
    errorSupportingTextColor = Color(0xFFC62828),
    errorLabelColor = Color(0xFFC62828),
    errorBorderColor = Color(0xFFC62828),
    errorCursorColor = Color(0xFFC62828),
)
