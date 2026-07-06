package com.rim.kmp.data.util

import com.rim.kmp.data.api.ApiConstants

/**
 * URL substitution utility for Rick and Morty character avatars.
 *
 * Mirrors Flutter `lib/utils/avatar_url_utils.dart`:
 * - [getCustomAvatarUrl] fixes relative image URLs returned by the API.
 * - [avatarUrlFromId] builds an avatar URL from a character id (used on
 *   episode/location detail screens where only character ids are available).
 */
object AvatarUrlUtils {

    /**
     * If [originalUrl] is a relative path (starts with `/`), prepends
     * [ApiConstants.BASE_URL]. Absolute URLs are returned unchanged.
     */
    fun getCustomAvatarUrl(originalUrl: String): String {
        if (originalUrl.startsWith('/')) {
            return "${ApiConstants.BASE_URL.trimEnd('/')}$originalUrl"
        }
        return originalUrl
    }

    /** Returns the avatar URL for the given character id. */
    fun avatarUrlFromId(id: Int): String = "${ApiConstants.BASE_URL}character/avatar/$id.jpeg"
}