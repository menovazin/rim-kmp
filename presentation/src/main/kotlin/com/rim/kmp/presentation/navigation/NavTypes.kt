package com.rim.kmp.presentation.navigation

import android.net.Uri
import android.os.Bundle
import androidx.navigation.NavType
import com.rim.kmp.domain.entity.Character
import com.rim.kmp.domain.entity.Episode
import com.rim.kmp.domain.entity.Location

// These Android-specific NavType implementations move to androidMain during the source-set migration.
// The shared serialization logic lives in NavTypeSerializer.

val CharacterNavType = object : NavType<Character>(isNullableAllowed = false) {
    override fun parseValue(value: String): Character =
        NavTypeSerializer.decode(Uri.decode(value), Character.serializer())

    override fun serializeAsValue(value: Character): String =
        Uri.encode(NavTypeSerializer.encode(value, Character.serializer()))

    override fun get(bundle: Bundle, key: String): Character? =
        bundle.getString(key)?.let { parseValue(it) }

    override fun put(bundle: Bundle, key: String, value: Character) {
        bundle.putString(key, serializeAsValue(value))
    }
}

val EpisodeNavType = object : NavType<Episode>(isNullableAllowed = false) {
    override fun parseValue(value: String): Episode =
        NavTypeSerializer.decode(Uri.decode(value), Episode.serializer())

    override fun serializeAsValue(value: Episode): String =
        Uri.encode(NavTypeSerializer.encode(value, Episode.serializer()))

    override fun get(bundle: Bundle, key: String): Episode? =
        bundle.getString(key)?.let { parseValue(it) }

    override fun put(bundle: Bundle, key: String, value: Episode) {
        bundle.putString(key, serializeAsValue(value))
    }
}

val LocationNavType = object : NavType<Location>(isNullableAllowed = false) {
    override fun parseValue(value: String): Location =
        NavTypeSerializer.decode(Uri.decode(value), Location.serializer())

    override fun serializeAsValue(value: Location): String =
        Uri.encode(NavTypeSerializer.encode(value, Location.serializer()))

    override fun get(bundle: Bundle, key: String): Location? =
        bundle.getString(key)?.let { parseValue(it) }

    override fun put(bundle: Bundle, key: String, value: Location) {
        bundle.putString(key, serializeAsValue(value))
    }
}
