package com.example.lou_araya_macram.data.repository

import com.example.lou_araya_macram.data.remote.MindicadorApiService
import com.example.lou_araya_macram.data.remote.MindicadorRetrofitInstance
import java.util.Locale

class IndicadorRepository(
    private val api: MindicadorApiService = MindicadorRetrofitInstance.api,
) {
    suspend fun obtenerValorDolarClp(): Double? {
        return runCatching {
            val respuesta = api.getDolar()
            respuesta.serie.firstOrNull()?.valor?.takeIf { it > 0.0 }
        }.getOrNull()
    }

    companion object {
        fun convertirClpAUsd(precioClp: Int, valorDolarClp: Double): Double {
            if (precioClp <= 0 || valorDolarClp <= 0.0) return 0.0
            return precioClp / valorDolarClp
        }

        fun formatearUsd(precioClp: Int, valorDolarClp: Double): String {
            val usd = convertirClpAUsd(precioClp, valorDolarClp)
            return String.format(Locale.US, "USD $%.2f", usd)
        }
    }
}
