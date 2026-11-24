package com.example.lou_araya_macram

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.CompositionLocalProvider
import androidx.preference.PreferenceManager
import com.example.lou_araya_macram.view.LocalAppContainer
import com.example.lou_araya_macram.view.navigation.LouArayaNavHost
import com.example.lou_araya_macram.view.theme.Lou_Araya_MacraméTheme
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

        enableEdgeToEdge()
        setContent {
            val container = (application as LouArayaApplication).container
            CompositionLocalProvider(LocalAppContainer provides container) {
                Lou_Araya_MacraméTheme {
                    LouArayaNavHost()
                }
            }
        }
    }
}
