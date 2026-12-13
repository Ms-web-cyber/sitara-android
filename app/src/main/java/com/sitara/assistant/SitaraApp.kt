package com.sitara.assistant

import android.app.Application
import com.sitara.assistant.core.AppContainer

class SitaraApp : Application() {

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
