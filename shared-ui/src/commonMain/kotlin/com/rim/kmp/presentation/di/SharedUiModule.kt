package com.rim.kmp.presentation.di

import org.koin.dsl.module

val sharedUiModule = module {
    includes(settingsModule, viewModelModule)
}