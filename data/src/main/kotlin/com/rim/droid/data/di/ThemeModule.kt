package com.rim.droid.data.di

import com.rim.droid.data.theme.ThemeRepositoryImpl
import com.rim.droid.domain.repository.ThemeRepository
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

val themeModule = module {

    single<ThemeRepository> { ThemeRepositoryImpl(androidContext()) }
}
