package com.rim.kmp.data.util

import com.rim.kmp.domain.util.Result
import io.ktor.client.plugins.ResponseException
import io.ktor.utils.io.errors.IOException
import kotlin.coroutines.cancellation.CancellationException

/**
 * Wraps a suspending API call, converting network and HTTP failures into [Result.Error].
 *
 * [CancellationException] is rethrown so structured concurrency keeps working
 * (leaving a screen must not become a fake network error).
 */
suspend fun <T> safeApiCall(apiCall: suspend () -> T): Result<T> = try {
    Result.Success(apiCall())
} catch (e: CancellationException) {
    throw e
} catch (e: ResponseException) {
    Result.Error(e)
} catch (e: IOException) {
    Result.Error(e)
} catch (e: Exception) {
    Result.Error(e)
}
