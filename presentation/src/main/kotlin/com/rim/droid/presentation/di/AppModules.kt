package com.rim.droid.presentation.di

import com.rim.droid.data.di.dispatcherModule
import com.rim.droid.data.di.networkModule
import com.rim.droid.data.di.repositoryModule
import com.rim.droid.data.di.sessionModule
import com.rim.droid.data.di.themeModule
import com.rim.droid.data.di.useCaseModule
import org.koin.dsl.module

val allModules = listOf(
    networkModule,
    repositoryModule,
    useCaseModule,
    sessionModule,
    themeModule,
    dispatcherModule,
    settingsModule,
    viewModelModule,
)

val appModule = module {
    includes(allModules)
}
