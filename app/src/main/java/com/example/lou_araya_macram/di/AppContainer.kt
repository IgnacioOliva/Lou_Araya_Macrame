package com.example.lou_araya_macram.di

import android.content.Context
import com.example.lou_araya_macram.data.local.AppDatabase
import com.example.lou_araya_macram.data.remote.ApiConfig
import com.example.lou_araya_macram.data.remote.QuoteApi
import com.example.lou_araya_macram.data.repository.CatalogRepository
import com.example.lou_araya_macram.data.session.UserSession
import java.util.concurrent.TimeUnit
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class AppContainer(context: Context) {
    val session = UserSession()
    val repository = CatalogRepository(
        database = AppDatabase.create(context),
        quoteApi = createQuoteApi(ApiConfig.baseUrl),
    )

    private fun createQuoteApi(baseUrl: String): QuoteApi? {
        if (!baseUrl.startsWith("http")) return null
        val normalized = if (baseUrl.endsWith("/")) baseUrl else "$baseUrl/"
        val client = OkHttpClient.Builder()
            .callTimeout(8, TimeUnit.SECONDS)
            .build()
        return Retrofit.Builder()
            .baseUrl(normalized)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(QuoteApi::class.java)
    }
}
