package com.rim.kmp.android

import android.app.Application
import coil3.ImageLoader
import coil3.SingletonImageLoader
import coil3.network.ktor2.KtorNetworkFetcherFactory
import com.rim.kmp.presentation.di.appModule
import io.ktor.client.HttpClient
import org.koin.android.ext.android.inject
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class RimApplication : Application() {

    private val httpClient: HttpClient by inject()

    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@RimApplication)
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
