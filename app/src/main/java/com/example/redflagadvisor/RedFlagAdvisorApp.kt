package com.example.redflagadvisor

import android.app.Application
import com.example.redflagadvisor.di.AppContainer

class RedFlagAdvisorApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
