package com.example.lou_araya_macram.data.remote

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET

data class SerieIndicadorDto(
    val fecha: String = "",
    val valor: Double = 0.0,
)

data class MindicadorResponseDto(
    val codigo: String = "",
    val nombre: String = "",
    val unidad_medida: String = "",
    val serie: List<SerieIndicadorDto> = emptyList(),
)

interface MindicadorApiService {
    @GET("api/dolar")
    suspend fun getDolar(): MindicadorResponseDto
}

object MindicadorRetrofitInstance {
    const val BASE_URL = "https://mindicador.cl/"

    val api: MindicadorApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(MindicadorApiService::class.java)
    }
}
