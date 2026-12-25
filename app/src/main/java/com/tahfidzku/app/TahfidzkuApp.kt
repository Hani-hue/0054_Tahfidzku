package com.tahfidzku.app

import android.app.Application
import com.tahfidzku.app.data.remote.RetrofitClient
import com.tahfidzku.app.data.repository.AppContainer
import com.tahfidzku.app.data.repository.DefaultAppContainer
import kotlinx.coroutines.runBlocking

class TahfidzkuApp : Application() {
    lateinit var container: AppContainer

    override fun onCreate() {
        super.onCreate()
        container = DefaultAppContainer(this)
        val savedBaseUrl = runBlocking { container.tokenDataStore.getBaseUrl() }
        if (!savedBaseUrl.isNullOrBlank()) {
            RetrofitClient.BASE_URL = savedBaseUrl
        }
    }
}
