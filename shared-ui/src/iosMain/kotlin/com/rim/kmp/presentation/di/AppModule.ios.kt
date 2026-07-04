package com.rim.kmp.presentation.di

import com.rim.kmp.data.di.dispatcherModule
import com.rim.kmp.data.di.networkModule
import com.rim.kmp.data.di.platformNetworkModule
import com.rim.kmp.data.di.platformSessionModule
import com.rim.kmp.data.di.repositoryModule
import com.rim.kmp.data.di.sessionModule
import com.rim.kmp.data.di.themeModule
import com.rim.kmp.data.di.useCaseModule
import org.koin.dsl.module

/**
 * iOS aggregation of all Koin modules for the CMP-on-iOS entry point.
 *
 * Mirrors the Android [appModule] but omits `androidContext`. Includes the
 * shared UI modules (settings + view models) because CMP-on-iOS renders the
 * shared Compose UI, unlike the logic-only `RimLogicInitializer` path.
 */
val appModule = module {
    includes(
        platformNetworkModule,
        platformSessionModule,
        networkModule,
        repositoryModule,
        useCaseModule,
        sessionModule,
        themeModule,
        dispatcherModule,
        sharedUiModule,
    )
}
