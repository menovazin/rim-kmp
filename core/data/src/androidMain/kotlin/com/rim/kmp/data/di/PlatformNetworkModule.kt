package com.rim.kmp.data.di

import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.engine.okhttp.OkHttp
import org.koin.dsl.module

val platformNetworkModule = module {
    single<HttpClientEngine> { OkHttp.create() }
}
