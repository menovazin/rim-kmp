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

/**
 * iOS implementation that starts Koin with the shared `:data` modules and the
 * iOS platform-specific network engine and settings factory.
 */
actual object RimLogicInitializer {

    actual fun init() {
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
