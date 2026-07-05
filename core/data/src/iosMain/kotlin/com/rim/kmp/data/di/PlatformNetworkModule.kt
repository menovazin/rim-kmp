package com.rim.kmp.data.di

import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.engine.darwin.Darwin
import org.koin.dsl.module

val platformNetworkModule = module {
    single<HttpClientEngine> { Darwin.create() }
}
