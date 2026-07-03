package com.rim.droid.presentation.navigation

import kotlinx.serialization.KSerializer
import kotlinx.serialization.json.Json

/**
 * Platform-agnostic JSON encode/decode for navigation arguments.
 *
 * The Android `NavType` implementations delegate to this helper so that the
 * serialization logic can live in shared code. Android-specific encoding
 * (e.g., `Uri.encode`) is applied only by the Android `NavType` wrappers.
 */
object NavTypeSerializer {

    private val navJson = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    fun <T> encode(value: T, serializer: KSerializer<T>): String =
        navJson.encodeToString(serializer, value)

    fun <T> decode(value: String, serializer: KSerializer<T>): T =
        navJson.decodeFromString(serializer, value)
}
