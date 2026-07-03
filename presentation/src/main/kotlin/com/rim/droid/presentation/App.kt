package com.rim.droid.presentation

import android.app.Application
import coil3.ImageLoader
import coil3.SingletonImageLoader
import coil3.network.ktor2.KtorNetworkFetcherFactory
import com.rim.droid.presentation.di.appModule
import io.ktor.client.HttpClient
import org.koin.android.ext.android.inject
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class RimApp : Application() {

    private val httpClient: HttpClient by inject()

    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@RimApp)
            modules(appModule)
        }
        SingletonImageLoader.setSafe { context ->
            ImageLoader.Builder(context)
                .components {
                    add(KtorNetworkFetcherFactory(httpClient))
                }
                .build()
        }
    }
}
