package com.rim.droid.data.di

import com.rim.droid.data.theme.ThemeRepositoryImpl
import com.rim.droid.domain.repository.ThemeRepository
import org.koin.core.qualifier.named
import org.koin.dsl.module

val themeModule = module {

    single(qualifier = named(THEME_SETTINGS_NAME)) {
        get<SettingsFactory>().createSettings(THEME_SETTINGS_NAME)
    }

    single<ThemeRepository> {
        ThemeRepositoryImpl(get(qualifier = named(THEME_SETTINGS_NAME)))
    }
}

internal const val THEME_SETTINGS_NAME = "theme_settings"
