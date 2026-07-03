package com.rim.kmp.presentation.di

import com.rim.kmp.presentation.settings.SettingsState
import org.koin.dsl.module

val settingsModule = module {

    single { SettingsState(get()) }
}
