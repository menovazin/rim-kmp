package com.rim.droid.data.di

import com.rim.droid.data.session.SessionRepositoryImpl
import com.rim.droid.domain.repository.SessionRepository
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

val sessionModule = module {

    single<SessionRepository> { SessionRepositoryImpl(androidContext()) }
}
