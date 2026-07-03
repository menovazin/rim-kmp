package com.rim.droid.data.di

import com.rim.droid.data.session.SessionRepositoryImpl
import com.rim.droid.domain.repository.SessionRepository
import org.koin.android.ext.koin.androidContext
import org.koin.core.qualifier.named
import org.koin.dsl.module

val sessionModule = module {

    single<SettingsFactory> { AndroidSettingsFactory(androidContext()) }

    single(qualifier = named(SESSION_SETTINGS_NAME)) {
        get<SettingsFactory>().createSettings(SESSION_SETTINGS_NAME)
    }

    single<SessionRepository> {
        SessionRepositoryImpl(get(qualifier = named(SESSION_SETTINGS_NAME)))
    }
}

internal const val SESSION_SETTINGS_NAME = "session_settings"
