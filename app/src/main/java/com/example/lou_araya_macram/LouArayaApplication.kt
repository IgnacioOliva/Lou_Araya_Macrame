package com.example.lou_araya_macram

import android.app.Application
import com.example.lou_araya_macram.di.AppContainer

class LouArayaApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
