package com.tahfidzku.app

import android.app.Application
import com.tahfidzku.app.data.repository.AppContainer
import com.tahfidzku.app.data.repository.DefaultAppContainer

class TahfidzkuApp : Application() {
    lateinit var container: AppContainer

    override fun onCreate() {
        super.onCreate()
        container = DefaultAppContainer(this)
    }
}
