package com.rim.kmp.presentation.image

import coil3.ImageLoader
import coil3.PlatformContext
import coil3.network.ktor2.KtorNetworkFetcherFactory
import com.rim.kmp.data.di.IMAGE_HTTP_CLIENT
import io.ktor.client.HttpClient

/**
 * Koin qualifier name for the image-only [HttpClient].
 * Mirrors [IMAGE_HTTP_CLIENT] so app entry points can inject without depending on :data types.
 */
const val IMAGE_HTTP_CLIENT_NAME: String = IMAGE_HTTP_CLIENT

/**
 * Builds the app-wide Coil [ImageLoader] with:
 * - dedicated image [HttpClient] (isolated from the JSON API client)
 * - [ConcurrentImageRequestInterceptor] (global cap of 4 concurrent loads)
 */
fun createRimImageLoader(
    context: PlatformContext,
    imageHttpClient: HttpClient,
): ImageLoader {
    return ImageLoader.Builder(context)
        .components {
            add(ConcurrentImageRequestInterceptor())
            add(KtorNetworkFetcherFactory(imageHttpClient))
        }
        .build()
}
