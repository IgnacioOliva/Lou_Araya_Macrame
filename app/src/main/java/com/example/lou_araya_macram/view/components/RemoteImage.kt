package com.example.lou_araya_macram.view.components

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BrokenImage
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.unit.dp
import com.example.lou_araya_macram.data.remote.RetrofitInstance
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request

private object RemoteImageLoader {
    val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(5, TimeUnit.SECONDS)
        .readTimeout(8, TimeUnit.SECONDS)
        .build()

    suspend fun fetch(url: String): ImageBitmap? = withContext(Dispatchers.IO) {
        if (url.isBlank()) return@withContext null
        runCatching {
            val request = Request.Builder().url(url).build()
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return@use null
                val bytes = response.body?.bytes() ?: return@use null
                BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap()
            }
        }.getOrNull()
    }
}

/**
 * Carga una imagen directamente desde el backend (API Gateway) por HTTP.
 * No guarda caché en disco: si el backend está desconectado, la carga falla
 * y muestra un indicador de imagen no disponible.
 */
@Composable
fun RemoteImage(
    path: String,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
    placeholderColor: Color = Color(0xFFE9DFD3),
) {
    if (LocalInspectionMode.current) {
        Box(modifier = modifier.background(placeholderColor))
        return
    }
    val url = remember(path) { RetrofitInstance.resolveImageUrl(path) }
    var bitmap by remember(url) { mutableStateOf<ImageBitmap?>(null) }
    var loading by remember(url) { mutableStateOf(url.isNotBlank()) }
    var failed by remember(url) { mutableStateOf(url.isBlank()) }

    LaunchedEffect(url) {
        if (url.isBlank()) {
            bitmap = null
            loading = false
            failed = true
            return@LaunchedEffect
        }
        loading = true
        failed = false
        val loaded = RemoteImageLoader.fetch(url)
        bitmap = loaded
        loading = false
        failed = loaded == null
    }

    when {
        bitmap != null -> {
            Image(
                bitmap = bitmap!!,
                contentDescription = contentDescription,
                modifier = modifier,
                contentScale = contentScale,
            )
        }
        loading -> {
            Box(
                modifier = modifier.background(placeholderColor),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.dp)
            }
        }
        else -> {
            Box(
                modifier = modifier.background(placeholderColor),
                contentAlignment = Alignment.Center,
            ) {
                if (failed) {
                    Icon(
                        imageVector = Icons.Default.BrokenImage,
                        contentDescription = contentDescription ?: "Imagen no disponible",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                    )
                }
            }
        }
    }
}
