package com.example.lou_araya_macram

import android.app.Application
import com.example.lou_araya_macram.data.local.ensureAdminAccount
import com.example.lou_araya_macram.di.AppContainer
import com.example.lou_araya_macram.util.PasswordHasher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class LouArayaApplication : Application() {
    lateinit var container: AppContainer
        private set

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        appScope.launch {
            container.userDao.ensureAdminAccount(PasswordHasher.hash("Admin1234"))
        }
    }
}
