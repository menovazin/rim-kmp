package com.rim.kmp.data.di

import com.rim.kmp.data.util.DispatchersProviderImpl
import com.rim.kmp.domain.util.DispatchersProvider
import org.koin.core.module.dsl.bind
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module

val dispatcherModule = module {

    singleOf(::DispatchersProviderImpl) { bind<DispatchersProvider>() }
}
