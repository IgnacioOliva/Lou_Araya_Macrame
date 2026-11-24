package com.example.lou_araya_macram.util

import android.content.Context
import android.location.Address
import android.location.Geocoder
import android.os.Build
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.util.Locale
import kotlin.coroutines.resume

/** Un lugar del mapa: nombre, dirección y coordenadas. */
data class Lugar(
    val nombre: String,
    val direccion: String,
    val latitud: Double,
    val longitud: Double
)

/**
 * Convierte texto <-> coordenadas.
 * 1) Usa el Geocoder de Android (viene con el sistema).
 * 2) Si el Geocoder no está disponible o no devuelve nada (pasa mucho en emuladores
 *    sin Google APIs), usa como respaldo el buscador gratuito de OpenStreetMap (Nominatim).
 */
object Buscador {

    private const val NOMINATIM = "https://nominatim.openstreetmap.org"

    // ---------- Texto -> lugares ----------
    suspend fun buscarLugares(context: Context, texto: String, max: Int = 5): List<Lugar> {
        val consulta = texto.trim()
        if (consulta.isEmpty()) return emptyList()

        val delGeocoder = try {
            if (Geocoder.isPresent()) {
                geocoder(context).buscar(consulta, max).mapNotNull { it.aLugar() }
            } else emptyList()
        } catch (e: Exception) {
            emptyList()
        }
        if (delGeocoder.isNotEmpty()) return delGeocoder

        return try {
            nominatimBuscar(consulta, max)
        } catch (e: Exception) {
            emptyList()
        }
    }

    // ---------- Coordenadas -> dirección ----------
    suspend fun buscarDireccion(context: Context, lat: Double, lon: Double): Lugar? {
        val delGeocoder = try {
            if (Geocoder.isPresent()) {
                geocoder(context).invertir(lat, lon)?.aLugar(lat, lon)
            } else null
        } catch (e: Exception) {
            null
        }
        if (delGeocoder != null) return delGeocoder

        return try {
            nominatimInvertir(lat, lon)
        } catch (e: Exception) {
            null
        }
    }

    // ---------- Geocoder (con diferencias entre versiones de Android) ----------
    private fun geocoder(context: Context) = Geocoder(context, Locale.getDefault())

    private suspend fun Geocoder.buscar(texto: String, max: Int): List<Address> =
        if (Build.VERSION.SDK_INT >= 33) {
            suspendCancellableCoroutine { cont ->
                getFromLocationName(texto, max, object : Geocoder.GeocodeListener {
                    override fun onGeocode(addresses: MutableList<Address>) {
                        if (cont.isActive) cont.resume(addresses)
                    }

                    override fun onError(errorMessage: String?) {
                        if (cont.isActive) cont.resume(emptyList())
                    }
                })
            }
        } else {
            withContext(Dispatchers.IO) {
                @Suppress("DEPRECATION")
                getFromLocationName(texto, max) ?: emptyList()
            }
        }

    private suspend fun Geocoder.invertir(lat: Double, lon: Double): Address? =
        if (Build.VERSION.SDK_INT >= 33) {
            suspendCancellableCoroutine { cont ->
                getFromLocation(lat, lon, 1, object : Geocoder.GeocodeListener {
                    override fun onGeocode(addresses: MutableList<Address>) {
                        if (cont.isActive) cont.resume(addresses.firstOrNull())
                    }

                    override fun onError(errorMessage: String?) {
                        if (cont.isActive) cont.resume(null)
                    }
                })
            }
        } else {
            withContext(Dispatchers.IO) {
                @Suppress("DEPRECATION")
                getFromLocation(lat, lon, 1)?.firstOrNull()
            }
        }

    private fun Address.aLugar(latitudFija: Double? = null, longitudFija: Double? = null): Lugar? {
        if (!hasLatitude() && latitudFija == null) return null
        val linea = (0..maxAddressLineIndex).mapNotNull { getAddressLine(it) }.joinToString(", ")
        val nombre = featureName?.takeIf { it.isNotBlank() }
            ?: thoroughfare?.takeIf { it.isNotBlank() }
            ?: locality
            ?: "Lugar"
        return Lugar(
            nombre = nombre,
            direccion = linea.ifBlank { nombre },
            latitud = latitudFija ?: latitude,
            longitud = longitudFija ?: longitude
        )
    }

    // ---------- Respaldo: Nominatim (OpenStreetMap) ----------
    private suspend fun nominatimBuscar(consulta: String, max: Int): List<Lugar> =
        withContext(Dispatchers.IO) {
            val q = URLEncoder.encode(consulta, "UTF-8")
            val json = pedir("$NOMINATIM/search?q=$q&format=json&limit=$max&accept-language=es")
            val arreglo = JSONArray(json)
            (0 until arreglo.length()).map { i ->
                val o = arreglo.getJSONObject(i)
                val completo = o.optString("display_name")
                Lugar(
                    nombre = completo.substringBefore(",").ifBlank { "Lugar" },
                    direccion = completo,
                    latitud = o.getString("lat").toDouble(),
                    longitud = o.getString("lon").toDouble()
                )
            }
        }

    private suspend fun nominatimInvertir(lat: Double, lon: Double): Lugar? =
        withContext(Dispatchers.IO) {
            val json = pedir("$NOMINATIM/reverse?lat=$lat&lon=$lon&format=json&accept-language=es")
            val o = JSONObject(json)
            val completo = o.optString("display_name")
            if (completo.isBlank()) null
            else Lugar(
                nombre = completo.substringBefore(",").ifBlank { "Lugar" },
                direccion = completo,
                latitud = lat,
                longitud = lon
            )
        }

    private fun pedir(url: String): String {
        val c = URL(url).openConnection() as HttpURLConnection
        try {
            c.connectTimeout = 10_000
            c.readTimeout = 10_000
            // Nominatim exige identificar la app
            c.setRequestProperty("User-Agent", "LouArayaMacrame/1.0 (Android)")
            return c.inputStream.bufferedReader().use { it.readText() }
        } finally {
            c.disconnect()
        }
    }
}
