package com.rim.kmp.data.di

import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.engine.cio.CIO
import org.koin.dsl.module

val platformNetworkModule = module {
    single<HttpClientEngine> { CIO.create() }
}
