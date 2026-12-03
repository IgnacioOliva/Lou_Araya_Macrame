package com.example.lou_araya_macram.view.map

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.drawable.Drawable
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.core.graphics.drawable.DrawableCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.lou_araya_macram.R
import com.example.lou_araya_macram.model.UserRole
import com.example.lou_araya_macram.view.LocalAppContainer
import com.example.lou_araya_macram.view.components.LouBottomBar
import com.example.lou_araya_macram.view.components.RemoteImage
import com.example.lou_araya_macram.view.navigation.Routes
import com.example.lou_araya_macram.view.theme.CreamBackground
import com.example.lou_araya_macram.view.theme.TerracottaPrimary
import com.example.lou_araya_macram.view.theme.TextDark
import com.example.lou_araya_macram.view.theme.TextMedium
import com.example.lou_araya_macram.viewmodel.MapViewModel
import org.osmdroid.events.MapEventsReceiver
import org.osmdroid.tileprovider.tilesource.OnlineTileSourceBase
import org.osmdroid.util.GeoPoint
import org.osmdroid.util.MapTileIndex
import org.osmdroid.views.CustomZoomButtonsController
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.MapEventsOverlay
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.mylocation.GpsMyLocationProvider
import org.osmdroid.views.overlay.mylocation.MyLocationNewOverlay

// Punto donde arranca el mapa (Santiago, Chile)
private val PUNTO_INICIAL = GeoPoint(-33.4300, -70.6200)
private const val ZOOM_INICIAL = 12.0
private const val ZOOM_EVENTO = 15.0

// Mapa de calles de Esri: gratis y sin API key para pruebas.
private val MAPA_CARTO = object : OnlineTileSourceBase(
    "EsriWorldStreet", 0, 19, 256, "",
    arrayOf("https://server.arcgisonline.com/ArcGIS/rest/services/World_Street_Map/MapServer/tile/"),
    "© Esri"
) {
    override fun getTileURLString(pMapTileIndex: Long): String =
        baseUrl + MapTileIndex.getZoom(pMapTileIndex) + "/" +
                MapTileIndex.getY(pMapTileIndex) + "/" + MapTileIndex.getX(pMapTileIndex)
}

// Marcador rojo pintado del color del tipo de evento
private fun crearPin(context: Context, color: Int): Drawable {
    val base = ContextCompat.getDrawable(context, R.drawable.ic_marcador)!!.mutate()
    val pin = DrawableCompat.wrap(base)
    DrawableCompat.setTint(pin, color)
    return pin
}

@Composable
fun MapScreen(
    role: UserRole,
    onNavigateBack: () -> Unit,
    onNavigate: (String) -> Unit,
) {
    if (androidx.compose.ui.platform.LocalInspectionMode.current) {
        Column(Modifier.padding(16.dp)) {
            Text("Mapa de ferias y showrooms", fontWeight = FontWeight.Bold, color = TextDark)
        }
        return
    }
    val container = LocalAppContainer.current
    val mapViewModel: MapViewModel = viewModel(factory = MapViewModel.factory(container))
    val mapState by mapViewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    // ---------- Estado ----------
    var filtro by remember { mutableStateOf<TipoEvento?>(null) }   // null = "Todos"
    var seleccionado by remember { mutableStateOf<EventoMapa?>(null) }
    val ubicacionActiva = remember { mutableStateOf(false) }
    val marcadores = remember { mutableListOf<Marker>() }

    // ---------- Mapa y capas ----------
    val mapView = remember {
        MapView(context).apply {
            setTileSource(MAPA_CARTO)
            setMultiTouchControls(true)
            zoomController.setVisibility(CustomZoomButtonsController.Visibility.NEVER)
            minZoomLevel = 3.0
            controller.setZoom(ZOOM_INICIAL)
            controller.setCenter(PUNTO_INICIAL)
        }
    }
    val capaUbicacion = remember { MyLocationNewOverlay(GpsMyLocationProvider(context), mapView) }

    // Tocar un espacio vacío del mapa cierra la tarjeta
    LaunchedEffect(Unit) {
        val receptor = object : MapEventsReceiver {
            override fun singleTapConfirmedHelper(p: GeoPoint): Boolean {
                seleccionado = null
                return false
            }

            override fun longPressHelper(p: GeoPoint): Boolean = false
        }
        mapView.overlays.add(0, MapEventsOverlay(receptor))
    }

    // Cada vez que cambia el filtro o los eventos remotos, se redibujan los marcadores
    LaunchedEffect(filtro, mapState.eventos) {
        marcadores.forEach { mapView.overlays.remove(it) }
        marcadores.clear()

        val visibles = mapState.eventos.filter { filtro == null || it.tipo == filtro }
        visibles.forEach { evento ->
            val marcador = Marker(mapView).apply {
                position = GeoPoint(evento.latitud, evento.longitud)
                icon = crearPin(context, evento.tipo.color.toArgb())
                setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                setOnMarkerClickListener { _, _ ->
                    seleccionado = evento
                    mapView.controller.animateTo(position)
                    true // true = no abrir el globo por defecto, usamos nuestra tarjeta
                }
            }
            mapView.overlays.add(marcador)
            marcadores.add(marcador)
        }
        if (seleccionado != null && seleccionado !in visibles) seleccionado = null
        mapView.invalidate()
    }

    // ---------- Mi ubicación ----------
    fun activarUbicacion() {
        ubicacionActiva.value = true
        capaUbicacion.enableMyLocation()
        if (!mapView.overlays.contains(capaUbicacion)) mapView.overlays.add(capaUbicacion)

        fun irAMiPosicion() {
            val p = capaUbicacion.myLocation ?: return
            mapView.controller.animateTo(GeoPoint(p.latitude, p.longitude), 16.0, 1000L)
        }

        if (capaUbicacion.myLocation != null) {
            irAMiPosicion()
        } else {
            Toast.makeText(context, "Buscando tu ubicación…", Toast.LENGTH_SHORT).show()
            capaUbicacion.runOnFirstFix { mapView.post { irAMiPosicion() } }
        }
    }

    val pedirPermiso = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permisos ->
        if (permisos.values.any { it }) activarUbicacion()
        else Toast.makeText(context, "Sin permiso no puedo mostrar tu ubicación", Toast.LENGTH_LONG).show()
    }

    fun alTocarMiUbicacion() {
        val fina = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION)
        val gruesa = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION)
        if (fina == PackageManager.PERMISSION_GRANTED || gruesa == PackageManager.PERMISSION_GRANTED) {
            activarUbicacion()
        } else {
            pedirPermiso.launch(
                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
            )
        }
    }

    // ---------- Ciclo de vida del mapa ----------
    DisposableEffect(lifecycleOwner) {
        val observador = LifecycleEventObserver { _, evento ->
            when (evento) {
                Lifecycle.Event.ON_RESUME -> {
                    mapView.onResume()
                    if (ubicacionActiva.value) capaUbicacion.enableMyLocation()
                }
                Lifecycle.Event.ON_PAUSE -> {
                    capaUbicacion.disableMyLocation()
                    mapView.onPause()
                }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observador)
        mapView.onResume()
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observador)
            capaUbicacion.disableMyLocation()
            mapView.onPause()
            mapView.onDetach()
        }
    }

    // ---------- Interfaz ----------
    Scaffold(
        containerColor = CreamBackground,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            LouBottomBar(
                role = role,
                currentRoute = Routes.MAP,
                onNavigate = onNavigate,
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            AndroidView(factory = { mapView }, modifier = Modifier.fillMaxSize())

            // Encabezado + filtros (arriba)
            Column(modifier = Modifier.align(Alignment.TopCenter)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.White)
                        .statusBarsPadding()
                        .padding(horizontal = 4.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Volver", tint = TextDark)
                    }
                    Text(
                        "Ferias y Showrooms",
                        modifier = Modifier.weight(1f),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextDark
                    )
                    IconButton(onClick = { }) {
                        Icon(Icons.Default.Settings, "Ajustes", tint = TextDark)
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ChipFiltro("Todos", filtro == null) { filtro = null }
                    TipoEvento.values().forEach { tipo ->
                        ChipFiltro(tipo.plural, filtro == tipo) { filtro = tipo }
                    }
                }

                mapState.errorMessage?.let { error ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFEBEE)),
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = error,
                                color = Color(0xFFC62828),
                                fontSize = 12.sp,
                                modifier = Modifier.weight(1f),
                            )
                            Button(
                                onClick = { mapViewModel.refrescar() },
                                colors = ButtonDefaults.buttonColors(containerColor = TerracottaPrimary),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            ) {
                                Text("Reintentar", fontSize = 11.sp, color = Color.White)
                            }
                        }
                    }
                }
            }

            // Botón de ubicación + tarjeta del evento (abajo)
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                FloatingActionButton(
                    onClick = { alTocarMiUbicacion() },
                    modifier = Modifier.align(Alignment.End),
                    containerColor = Color.White,
                    contentColor = TerracottaPrimary,
                    shape = CircleShape
                ) {
                    Icon(painterResource(R.drawable.ic_mi_ubicacion), "Mi ubicación", tint = TerracottaPrimary)
                }

                seleccionado?.let { evento ->
                    TarjetaEvento(evento = evento, onCerrar = { seleccionado = null })
                }
            }
        }
    }
}

@Composable
private fun ChipFiltro(texto: String, seleccionado: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(if (seleccionado) TerracottaPrimary else Color.White)
            .border(1.dp, TerracottaPrimary.copy(alpha = 0.4f), RoundedCornerShape(20.dp))
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 7.dp)
    ) {
        Text(
            texto,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            color = if (seleccionado) Color.White else TerracottaPrimary
        )
    }
}

@Composable
private fun TarjetaEvento(evento: EventoMapa, onCerrar: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Row(modifier = Modifier.padding(12.dp)) {
            RemoteImage(
                path = evento.imagenUrl,
                contentDescription = evento.nombre,
                modifier = Modifier
                    .width(96.dp)
                    .height(136.dp)
                    .clip(RoundedCornerShape(14.dp)),
                contentScale = ContentScale.Crop
            )

            Spacer(Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.Top) {
                    Text(
                        evento.nombre,
                        modifier = Modifier.weight(1f),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextDark,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Icon(
                        Icons.Default.Close,
                        contentDescription = "Cerrar",
                        tint = TextMedium,
                        modifier = Modifier
                            .size(20.dp)
                            .clickable { onCerrar() }
                    )
                }

                Spacer(Modifier.height(6.dp))
                FilaDato(Icons.Default.DateRange, evento.fecha)
                Spacer(Modifier.height(3.dp))
                FilaDato(Icons.Default.LocationOn, evento.lugar)

                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    evento.etiquetas.forEach { etiqueta ->
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(evento.tipo.color.copy(alpha = 0.15f))
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            Text(etiqueta, fontSize = 10.sp, color = TextDark)
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))
                Button(
                    onClick = { /* Aquí irá la pantalla de detalle del evento */ },
                    modifier = Modifier.fillMaxWidth().height(36.dp),
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = TerracottaPrimary),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp)
                ) {
                    Text("Ver detalles", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
        }
    }
}

@Composable
private fun FilaDato(icono: androidx.compose.ui.graphics.vector.ImageVector, texto: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icono, null, tint = TextMedium, modifier = Modifier.size(14.dp))
        Spacer(Modifier.width(5.dp))
        Text(
            texto,
            fontSize = 12.sp,
            color = TextMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@androidx.compose.ui.tooling.preview.Preview(showBackground = true)
@Composable
private fun MapScreenPreview() {
    MapScreen(
        role = com.example.lou_araya_macram.model.UserRole.CLIENTE,
        onNavigateBack = {},
        onNavigate = {},
    )
}
