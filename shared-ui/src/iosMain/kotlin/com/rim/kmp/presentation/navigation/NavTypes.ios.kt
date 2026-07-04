package com.rim.kmp.presentation.navigation

import androidx.core.bundle.Bundle
import androidx.navigation.NavType
import com.rim.kmp.domain.entity.Character
import com.rim.kmp.domain.entity.Episode
import com.rim.kmp.domain.entity.Location
import io.ktor.http.decodeURLQueryComponent
import io.ktor.http.encodeURLParameter

// iOS-specific NavType implementations for serializable domain entities.
// The shared serialization logic lives in NavTypeSerializer.
//
// The serialized JSON must be percent-encoded before it becomes a route path
// segment: raw JSON contains '/', '{', '}', '"', etc. (e.g. inside image URLs),
// which the navigation route matcher would otherwise treat as extra path
// segments, making the destination un-matchable. This mirrors the Android
// wrappers' use of Uri.encode/Uri.decode.

private fun encodeArg(json: String): String = json.encodeURLParameter()

private fun decodeArg(value: String): String = value.decodeURLQueryComponent()

val CharacterNavType = object : NavType<Character>(isNullableAllowed = false) {
    override fun parseValue(value: String): Character =
        NavTypeSerializer.decode(decodeArg(value), Character.serializer())

    override fun serializeAsValue(value: Character): String =
        encodeArg(NavTypeSerializer.encode(value, Character.serializer()))

    override fun get(bundle: Bundle, key: String): Character? =
        bundle.getString(key)?.let { parseValue(it) }

    override fun put(bundle: Bundle, key: String, value: Character) {
        bundle.putString(key, serializeAsValue(value))
    }
}

val EpisodeNavType = object : NavType<Episode>(isNullableAllowed = false) {
    override fun parseValue(value: String): Episode =
        NavTypeSerializer.decode(decodeArg(value), Episode.serializer())

    override fun serializeAsValue(value: Episode): String =
        encodeArg(NavTypeSerializer.encode(value, Episode.serializer()))

    override fun get(bundle: Bundle, key: String): Episode? =
        bundle.getString(key)?.let { parseValue(it) }

    override fun put(bundle: Bundle, key: String, value: Episode) {
        bundle.putString(key, serializeAsValue(value))
    }
}

val LocationNavType = object : NavType<Location>(isNullableAllowed = false) {
    override fun parseValue(value: String): Location =
        NavTypeSerializer.decode(decodeArg(value), Location.serializer())

    override fun serializeAsValue(value: Location): String =
        encodeArg(NavTypeSerializer.encode(value, Location.serializer()))

    override fun get(bundle: Bundle, key: String): Location? =
        bundle.getString(key)?.let { parseValue(it) }

    override fun put(bundle: Bundle, key: String, value: Location) {
        bundle.putString(key, serializeAsValue(value))
    }
}
