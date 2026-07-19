package com.rim.kmp.presentation.image

import coil3.intercept.Interceptor
import coil3.request.ImageResult
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit

/**
 * Caps concurrent Coil image loads to protect the image origin from request thrash.
 *
 * Coil interceptors run before the engine pipeline (memory cache → fetch/decode).
 * Memory-cache hits release the permit almost immediately; the practical effect is
 * bounding in-flight network (and disk) downloads. Cancelled loads release via
 * [Semaphore.withPermit]'s `finally`.
 *
 * @param maxConcurrent maximum simultaneous loads through this interceptor (default 4).
 */
class ConcurrentImageRequestInterceptor(
    maxConcurrent: Int = MAX_CONCURRENT_IMAGE_REQUESTS,
) : Interceptor {

    private val semaphore = Semaphore(maxConcurrent)

    override suspend fun intercept(chain: Interceptor.Chain): ImageResult {
        return semaphore.withPermit {
            chain.proceed()
        }
    }

    companion object {
        const val MAX_CONCURRENT_IMAGE_REQUESTS = 4
    }
}
