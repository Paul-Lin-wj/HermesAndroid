package com.hermes.app

import android.app.Application
import com.hermes.app.data.local.preferences.PortPreferences

class HermesApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        PortPreferences.initialize(this)
    }
}
