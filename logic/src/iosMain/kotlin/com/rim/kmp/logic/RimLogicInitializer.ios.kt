package com.rim.kmp.logic

import com.rim.kmp.data.di.dispatcherModule
import com.rim.kmp.data.di.networkModule
import com.rim.kmp.data.di.platformNetworkModule
import com.rim.kmp.data.di.platformSessionModule
import com.rim.kmp.data.di.repositoryModule
import com.rim.kmp.data.di.sessionModule
import com.rim.kmp.data.di.themeModule
import com.rim.kmp.data.di.useCaseModule
import org.koin.core.context.startKoin
import org.koin.mp.KoinPlatformTools

/**
 * iOS implementation that starts Koin with the shared `:data` modules and the
 * iOS platform-specific network engine and settings factory.
 *
 * Idempotent: if a Koin context is already active (e.g. `init()` called twice,
 * or the SwiftUI `App.init` runs more than once), this is a no-op — matching
 * the guard in `shared-ui`'s `MainViewController.startKoinIfNeeded()`.
 */
actual object RimLogicInitializer {

    actual fun init() {
        if (KoinPlatformTools.defaultContext().getOrNull() != null) return
        startKoin {
            modules(
                platformNetworkModule,
                platformSessionModule,
                networkModule,
                repositoryModule,
                useCaseModule,
                sessionModule,
                themeModule,
                dispatcherModule,
            )
        }
    }
}
