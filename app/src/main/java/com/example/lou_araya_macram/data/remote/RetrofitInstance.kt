package com.example.lou_araya_macram.data.remote

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitInstance {
    /** API Gateway Spring Boot (enruta a catalogo :8081, solicitudes :8082, usuarios :8083 y comunicaciones :8084). */
    const val BASE_URL_LOCAL = "http://localhost:8080/"
    const val BASE_URL_REMOTA = "https://jsonplaceholder.typicode.com/"

    var usarLocal: Boolean = true

    val apiLocal: ApiService by lazy { crear(BASE_URL_LOCAL) }
    val apiRemota: ApiService by lazy { crear(BASE_URL_REMOTA) }

    val api: ApiService
        get() = if (usarLocal) apiLocal else apiRemota

    fun resolveImageUrl(path: String): String {
        val trimmed = path.trim()
        if (trimmed.isEmpty()) return ""
        if (trimmed.startsWith("http://") || trimmed.startsWith("https://")) return trimmed
        val base = BASE_URL_LOCAL.trimEnd('/')
        return if (trimmed.startsWith("/")) "$base$trimmed" else "$base/$trimmed"
    }

    private fun crear(baseUrl: String): ApiService {
        return Retrofit.Builder()
            .baseUrl(baseUrl)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }
}
