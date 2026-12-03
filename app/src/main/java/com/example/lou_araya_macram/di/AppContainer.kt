package com.example.lou_araya_macram.di

import android.content.Context
import com.example.lou_araya_macram.data.remote.MindicadorRetrofitInstance
import com.example.lou_araya_macram.data.remote.RetrofitInstance
import com.example.lou_araya_macram.data.repository.CatalogRepository
import com.example.lou_araya_macram.data.repository.ComunicacionRepository
import com.example.lou_araya_macram.data.repository.IndicadorRepository
import com.example.lou_araya_macram.data.repository.UsuarioRepository
import com.example.lou_araya_macram.data.session.UserSession

class AppContainer(@Suppress("UNUSED_PARAMETER") context: Context) {
    val session = UserSession()
    val repository = CatalogRepository(
        apiLocal = RetrofitInstance.apiLocal,
        apiRemota = RetrofitInstance.apiRemota,
    )
    val usuarioRepository = UsuarioRepository(
        apiLocal = RetrofitInstance.apiLocal,
        apiRemota = RetrofitInstance.apiRemota,
    )
    val comunicacionRepository = ComunicacionRepository(
        apiLocal = RetrofitInstance.apiLocal,
        apiRemota = RetrofitInstance.apiRemota,
    )
    val indicadorRepository = IndicadorRepository(
        api = MindicadorRetrofitInstance.api,
    )
}
