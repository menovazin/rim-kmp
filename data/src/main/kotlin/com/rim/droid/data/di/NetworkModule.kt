package com.rim.droid.data.di

import com.rim.droid.data.api.RickAndMortyApi
import com.rim.droid.data.api.RickAndMortyApiImpl
import io.ktor.client.HttpClient
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logger
import io.ktor.client.plugins.logging.Logging
import io.ktor.http.takeFrom
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import org.koin.core.qualifier.named
import org.koin.dsl.module

internal const val BASE_URL = "https://rickandmortyapi.com/api/"

val networkModule = module {

    single<Json> {
        Json {
            ignoreUnknownKeys = true
            isLenient = true
        }
    }

    single<HttpClientEngine> {
        OkHttp.create()
    }

    single(named("baseUrl")) { BASE_URL }

    single<HttpClient> {
        val engine = get<HttpClientEngine>()
        val json = get<Json>()
        val baseUrl = get<String>(named("baseUrl"))
        HttpClient(engine) {
            defaultRequest {
                url {
                    takeFrom(baseUrl)
                }
            }

            install(ContentNegotiation) {
                json(json)
            }

            install(Logging) {
                logger = object : Logger {
                    override fun log(message: String) {
                        println(message)
                    }
                }
                level = LogLevel.INFO
            }

            install(HttpTimeout) {
                requestTimeoutMillis = 30_000
                connectTimeoutMillis = 30_000
                socketTimeoutMillis = 30_000
            }
        }
    }

    single<RickAndMortyApi> { RickAndMortyApiImpl(get()) }
}
