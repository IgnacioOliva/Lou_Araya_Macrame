package com.example.lou_araya_macram.view.map

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import com.example.lou_araya_macram.R
import com.example.lou_araya_macram.view.theme.TerracottaPrimary

enum class TipoEvento(val etiqueta: String, val plural: String, val color: Color) {
    FERIA("Feria", "Ferias", TerracottaPrimary),
    SHOWROOM("Showroom", "Showrooms", Color(0xFF2E7D5B)),
    EVENTO("Evento", "Eventos", Color(0xFFE08A3C))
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
    @DrawableRes val imagen: Int
)

// Datos de ejemplo. Más adelante vendrán de tu API REST (y se guardarán en Room).
val eventosDemo = listOf(
    EventoMapa(
        1, "Feria Pueblo Artesanal", TipoEvento.FERIA,
        "12 - 14 Nov 2026", "Parque Bicentenario, Vitacura",
        listOf("Feria", "Artesanía local"), -33.4004, -70.5993, R.drawable.feria_artesanal
    ),
    EventoMapa(
        2, "Showroom Macramé Hogar", TipoEvento.SHOWROOM,
        "20 Nov 2026", "Barrio Italia, Providencia",
        listOf("Showroom", "Decoración"), -33.4425, -70.6260, R.drawable.showroom
    ),
    EventoMapa(
        3, "Expo Bodas de Ensueño", TipoEvento.EVENTO,
        "5 - 6 Dic 2026", "Centro de Eventos, Huechuraba",
        listOf("Evento", "Bodas"), -33.3870, -70.6700, R.drawable.expo
    ),
    EventoMapa(
        4, "Feria de Diseño Las Condes", TipoEvento.FERIA,
        "28 Nov 2026", "Parque Araucano, Las Condes",
        listOf("Feria", "Diseño"), -33.4046, -70.5742, R.drawable.feria2
    ),
    EventoMapa(
        5, "Showroom Taller Ñuñoa", TipoEvento.SHOWROOM,
        "Todo noviembre", "Plaza Ñuñoa, Ñuñoa",
        listOf("Showroom", "Taller abierto"), -33.4570, -70.5990, R.drawable.showroom2
    ),
    EventoMapa(
        6, "Feria Navideña Santiago", TipoEvento.FERIA,
        "10 - 20 Dic 2026", "Barrio Lastarria, Santiago",
        listOf("Feria", "Navidad"), -33.4380, -70.6410, R.drawable.feria_nav
    )
)