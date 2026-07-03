package com.rim.droid.data.util

import com.rim.droid.domain.util.Result
import io.ktor.client.plugins.ResponseException
import java.io.IOException

/**
 * Wraps a suspending API call, converting network and HTTP failures into [Result.Error].
 */
suspend fun <T> safeApiCall(apiCall: suspend () -> T): Result<T> = try {
    Result.Success(apiCall())
} catch (e: ResponseException) {
    Result.Error(e)
} catch (e: IOException) {
    Result.Error(e)
} catch (e: Exception) {
    Result.Error(e)
}
