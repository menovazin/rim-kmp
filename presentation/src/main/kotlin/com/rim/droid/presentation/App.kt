package com.rim.droid.presentation

import android.app.Application
import com.rim.droid.presentation.di.appModule
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class RimApp : Application() {

    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@RimApp)
            modules(appModule)
        }
    }
}
