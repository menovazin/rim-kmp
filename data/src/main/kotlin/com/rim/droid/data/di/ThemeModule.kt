package com.rim.droid.data.di

import android.content.Context
import com.rim.droid.data.theme.ThemeRepositoryImpl
import com.rim.droid.domain.repository.ThemeRepository
import com.russhwolf.settings.Settings
import com.russhwolf.settings.SharedPreferencesSettings
import org.koin.android.ext.koin.androidContext
import org.koin.core.qualifier.named
import org.koin.dsl.module

val themeModule = module {

    single<Settings>(qualifier = named(THEME_SETTINGS_NAME)) {
        val context = androidContext()
        val prefs = context.getSharedPreferences(THEME_FILE_NAME, Context.MODE_PRIVATE)
        SharedPreferencesSettings(prefs)
    }

    single<ThemeRepository> {
        ThemeRepositoryImpl(get(qualifier = named(THEME_SETTINGS_NAME)))
    }
}

private const val THEME_SETTINGS_NAME = "theme_settings"
private const val THEME_FILE_NAME = "rim_settings"
