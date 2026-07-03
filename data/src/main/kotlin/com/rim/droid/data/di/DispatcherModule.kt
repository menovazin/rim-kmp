package com.rim.droid.data.di

import com.rim.droid.data.util.DispatchersProviderImpl
import com.rim.droid.domain.util.DispatchersProvider
import org.koin.core.module.dsl.bind
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module

val dispatcherModule = module {

    singleOf(::DispatchersProviderImpl) { bind<DispatchersProvider>() }
}
