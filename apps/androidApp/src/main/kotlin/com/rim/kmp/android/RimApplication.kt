package com.rim.kmp.android

import android.app.Application
import coil3.SingletonImageLoader
import com.rim.kmp.presentation.di.appModule
import com.rim.kmp.presentation.image.IMAGE_HTTP_CLIENT_NAME
import com.rim.kmp.presentation.image.createRimImageLoader
import io.ktor.client.HttpClient
import org.koin.android.ext.android.inject
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin
import org.koin.core.qualifier.named

class RimApplication : Application() {

    private val imageHttpClient: HttpClient by inject(named(IMAGE_HTTP_CLIENT_NAME))

    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@RimApplication)
            modules(appModule)
        }
        SingletonImageLoader.setSafe { context ->
            createRimImageLoader(context, imageHttpClient)
        }
    }
}
