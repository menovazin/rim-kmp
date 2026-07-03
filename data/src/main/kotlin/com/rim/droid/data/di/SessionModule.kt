package com.rim.droid.data.di

import android.content.Context
import com.rim.droid.data.session.SessionRepositoryImpl
import com.rim.droid.domain.repository.SessionRepository
import com.russhwolf.settings.Settings
import com.russhwolf.settings.SharedPreferencesSettings
import org.koin.android.ext.koin.androidContext
import org.koin.core.qualifier.named
import org.koin.dsl.module

val sessionModule = module {

    single<Settings>(qualifier = named(SESSION_SETTINGS_NAME)) {
        val context = androidContext()
        val prefs = context.getSharedPreferences(SESSION_FILE_NAME, Context.MODE_PRIVATE)
        SharedPreferencesSettings(prefs)
    }

    single<SessionRepository> {
        SessionRepositoryImpl(get(qualifier = named(SESSION_SETTINGS_NAME)))
    }
}

private const val SESSION_SETTINGS_NAME = "session_settings"
private const val SESSION_FILE_NAME = "rim_session"
