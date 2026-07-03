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
