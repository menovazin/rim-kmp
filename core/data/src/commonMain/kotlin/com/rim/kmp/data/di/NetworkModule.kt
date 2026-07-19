package com.rim.kmp.data.di

import com.rim.kmp.data.api.ApiConstants
import com.rim.kmp.data.api.RickAndMortyApi
import com.rim.kmp.data.api.RickAndMortyApiImpl
import com.rim.kmp.data.util.platformNetworkLoggingEnabled
import io.ktor.client.HttpClient
import io.ktor.client.engine.HttpClientEngine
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

const val IMAGE_HTTP_CLIENT = "image"

val networkModule = module {

    single<Json> {
        Json {
            ignoreUnknownKeys = true
        }
    }

    single(named("baseUrl")) { ApiConstants.BASE_URL }

    single<HttpClient> {
        val engine = get<HttpClientEngine>()
        val json = get<Json>()
        val baseUrl = get<String>(named("baseUrl"))
        HttpClient(engine) {
            // 4xx/5xx must surface as ResponseException for safeApiCall, not as
            // a cryptic serialization failure while reading an error body.
            expectSuccess = true

            defaultRequest {
                url {
                    takeFrom(baseUrl)
                }
            }

            install(ContentNegotiation) {
                json(json)
            }

            if (platformNetworkLoggingEnabled()) {
                install(Logging) {
                    logger = object : Logger {
                        override fun log(message: String) {
                            println(message)
                        }
                    }
                    level = LogLevel.INFO
                }
            }

            install(HttpTimeout) {
                requestTimeoutMillis = 30_000
                connectTimeoutMillis = 30_000
                socketTimeoutMillis = 30_000
            }
        }
    }

    /**
     * Dedicated client for Coil image downloads.
     *
     * Uses its own engine (see [platformNetworkModule]) so avatar thrash cannot
     * starve JSON API traffic. Minimal config: timeouts only — Coil already has
     * absolute image URLs; concurrency is enforced in the Coil interceptor.
     * No expectSuccess: non-JSON binary responses and image 404s are Coil's job.
     */
    single<HttpClient>(named(IMAGE_HTTP_CLIENT)) {
        val engine = get<HttpClientEngine>(named(IMAGE_HTTP_CLIENT))
        HttpClient(engine) {
            install(HttpTimeout) {
                requestTimeoutMillis = 30_000
                connectTimeoutMillis = 30_000
                socketTimeoutMillis = 30_000
            }
        }
    }

    single<RickAndMortyApi> { RickAndMortyApiImpl(get()) }
}
