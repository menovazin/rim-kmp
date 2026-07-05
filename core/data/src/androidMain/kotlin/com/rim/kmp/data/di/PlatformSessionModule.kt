package com.rim.kmp.data.di

import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

val platformSessionModule = module {
    single<SettingsFactory> { AndroidSettingsFactory(androidContext()) }
}
