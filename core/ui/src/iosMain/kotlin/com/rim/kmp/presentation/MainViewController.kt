package com.rim.kmp.presentation

import androidx.compose.ui.window.ComposeUIViewController
import coil3.PlatformContext
import coil3.SingletonImageLoader
import com.rim.kmp.data.di.IMAGE_HTTP_CLIENT
import com.rim.kmp.presentation.di.appModule
import com.rim.kmp.presentation.image.createRimImageLoader
import com.rim.kmp.presentation.navigation.CharacterNavType
import com.rim.kmp.presentation.navigation.EpisodeNavType
import com.rim.kmp.presentation.navigation.LocationNavType
import io.ktor.client.HttpClient
import org.koin.core.context.startKoin
import org.koin.core.qualifier.named
import org.koin.mp.KoinPlatformTools
import platform.UIKit.UIViewController

/**
 * Entry point consumed by the CMP-on-iOS Swift/UIKit shell.
 *
 * Bridges the shared [RimApp] Composable to a [UIViewController]. Starts shared
 * Koin DI (Darwin engines + Keychain/NSUserDefaults settings) and wires the Coil
 * singleton image loader to the dedicated image Ktor client on first invocation.
 */
fun MainViewController(): UIViewController {
    startKoinIfNeeded()
    return ComposeUIViewController {
        RimApp(
            characterNavType = CharacterNavType,
            episodeNavType = EpisodeNavType,
            locationNavType = LocationNavType,
        )
    }
}

private fun startKoinIfNeeded() {
    if (KoinPlatformTools.defaultContext().getOrNull() == null) {
        startKoin {
            modules(appModule)
        }
    }

    val imageHttpClient = KoinPlatformTools.defaultContext().get()
        .get<HttpClient>(named(IMAGE_HTTP_CLIENT))
    SingletonImageLoader.setSafe { context: PlatformContext ->
        createRimImageLoader(context, imageHttpClient)
    }
}
