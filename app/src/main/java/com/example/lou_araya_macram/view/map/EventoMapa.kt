package com.example.lou_araya_macram.view.map

import androidx.compose.ui.graphics.Color
import com.example.lou_araya_macram.data.remote.EventoMapaDto
import com.example.lou_araya_macram.view.theme.TerracottaPrimary

enum class TipoEvento(val etiqueta: String, val plural: String, val color: Color) {
    FERIA("Feria", "Ferias", TerracottaPrimary),
    SHOWROOM("Showroom", "Showrooms", Color(0xFF2E7D5B)),
    EVENTO("Evento", "Eventos", Color(0xFFE08A3C)),
}

data class EventoMapa(
    val id: Int,
    val nombre: String,
    val tipo: TipoEvento,
    val fecha: String,
    val lugar: String,
    val etiquetas: List<String>,
    val latitud: Double,
    val longitud: Double,
    val imagenUrl: String,
)

fun EventoMapaDto.toEventoMapa(): EventoMapa = EventoMapa(
    id = id,
    nombre = nombre,
    tipo = runCatching { TipoEvento.valueOf(tipo) }.getOrDefault(TipoEvento.FERIA),
    fecha = fecha,
    lugar = lugar,
    etiquetas = etiquetas,
    latitud = latitud,
    longitud = longitud,
    imagenUrl = imagenUrl,
)
