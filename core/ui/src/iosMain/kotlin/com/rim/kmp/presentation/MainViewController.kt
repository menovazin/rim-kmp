package com.rim.kmp.presentation

import androidx.compose.ui.window.ComposeUIViewController
import coil3.ImageLoader
import coil3.PlatformContext
import coil3.SingletonImageLoader
import coil3.network.ktor2.KtorNetworkFetcherFactory
import com.rim.kmp.presentation.di.appModule
import com.rim.kmp.presentation.navigation.CharacterNavType
import com.rim.kmp.presentation.navigation.EpisodeNavType
import com.rim.kmp.presentation.navigation.LocationNavType
import io.ktor.client.HttpClient
import org.koin.core.context.startKoin
import org.koin.mp.KoinPlatformTools
import platform.UIKit.UIViewController

/**
 * Entry point consumed by the CMP-on-iOS Swift/UIKit shell.
 *
 * Bridges the shared [RimApp] Composable to a [UIViewController]. Starts shared
 * Koin DI (Darwin engine + Keychain/NSUserDefaults settings) and wires the Coil
 * singleton image loader to the shared Ktor client on first invocation.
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
    if (KoinPlatformTools.defaultContext().getOrNull() != null) return

    val koin = startKoin {
        modules(appModule)
    }.koin

    val httpClient = koin.get<HttpClient>()
    SingletonImageLoader.setSafe { context: PlatformContext ->
        ImageLoader.Builder(context)
            .components {
                add(KtorNetworkFetcherFactory(httpClient))
            }
            .build()
    }
}
