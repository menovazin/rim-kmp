package com.rim.droid.presentation.di

import com.rim.droid.presentation.settings.SettingsState
import org.koin.dsl.module

val settingsModule = module {

    single { SettingsState(get()) }
}
