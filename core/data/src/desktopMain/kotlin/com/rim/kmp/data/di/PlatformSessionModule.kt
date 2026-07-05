package com.rim.kmp.data.di

import org.koin.dsl.module

val platformSessionModule = module {
    single<SettingsFactory> { DesktopSettingsFactory() }
}
