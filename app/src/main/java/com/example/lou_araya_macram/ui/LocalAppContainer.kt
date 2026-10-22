package com.example.lou_araya_macram.ui

import androidx.compose.runtime.staticCompositionLocalOf
import com.example.lou_araya_macram.di.AppContainer

val LocalAppContainer = staticCompositionLocalOf<AppContainer> {
    error("AppContainer no está disponible")
}
