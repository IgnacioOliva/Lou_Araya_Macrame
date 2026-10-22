package com.example.lou_araya_macram

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.tooling.preview.Preview
import com.example.lou_araya_macram.ui.LocalAppContainer
import com.example.lou_araya_macram.ui.LouArayaApp
import com.example.lou_araya_macram.ui.navigation.LouArayaNavHost
import com.example.lou_araya_macram.ui.theme.Lou_Araya_MacraméTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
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

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun LouArayaAppPreview() {
    LouArayaApp()
}
