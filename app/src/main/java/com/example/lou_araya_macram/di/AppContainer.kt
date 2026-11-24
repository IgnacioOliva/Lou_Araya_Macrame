package com.example.lou_araya_macram.di

import android.content.Context
import com.example.lou_araya_macram.data.local.AppDatabase
import com.example.lou_araya_macram.data.remote.RetrofitInstance
import com.example.lou_araya_macram.data.repository.CatalogRepository
import com.example.lou_araya_macram.data.repository.ComunicacionRepository
import com.example.lou_araya_macram.data.repository.UsuarioRepository
import com.example.lou_araya_macram.data.session.UserSession

class AppContainer(context: Context) {
    val session = UserSession()
    private val database = AppDatabase.create(context)
    val userDao = database.userDao()
    val repository = CatalogRepository(
        database = database,
        apiLocal = RetrofitInstance.apiLocal,
        apiRemota = RetrofitInstance.apiRemota,
    )
    val usuarioRepository = UsuarioRepository(
        userDao = userDao,
        apiLocal = RetrofitInstance.apiLocal,
        apiRemota = RetrofitInstance.apiRemota,
    )
    val comunicacionRepository = ComunicacionRepository(
        apiLocal = RetrofitInstance.apiLocal,
        apiRemota = RetrofitInstance.apiRemota,
    )
}
