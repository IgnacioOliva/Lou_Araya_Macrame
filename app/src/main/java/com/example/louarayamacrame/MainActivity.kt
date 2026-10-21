package com.example.louarayamacrame

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.preference.PreferenceManager
import com.example.louarayamacrame.navigation.AppNavigation
import com.example.louarayamacrame.ui.theme.LouArayaMacrameTheme
import org.osmdroid.config.Configuration

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Configuración de osmdroid (mapas de OpenStreetMap): debe hacerse antes de crear un MapView
        Configuration.getInstance().apply {
            load(applicationContext, PreferenceManager.getDefaultSharedPreferences(applicationContext))
            // OpenStreetMap bloquea (403) los User-Agent genéricos como "com.example...".
            // Debe ser un nombre propio de la app + un contacto real. Cambia el correo por el tuyo.
            userAgentValue = "LouArayaMacrame/1.0 (Android; contacto: TU_CORREO@gmail.com)"
            osmdroidBasePath = filesDir           // caché de mapas dentro de la app (sin permisos de almacenamiento)
            osmdroidTileCache = filesDir.resolve("tiles")
        }

        setContent {
            LouArayaMacrameTheme {
                AppNavigation()
            }
        }
    }
}
