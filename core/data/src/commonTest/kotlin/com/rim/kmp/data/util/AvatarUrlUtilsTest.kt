package com.rim.kmp.data.util

import com.rim.kmp.data.api.ApiConstants
import kotlin.test.Test
import kotlin.test.assertEquals

class AvatarUrlUtilsTest {

    @Test
    fun `getCustomAvatarUrl prepends base url for relative paths`() {
        val relative = "/character/avatar/1.jpeg"

        assertEquals(
            "${ApiConstants.BASE_URL.trimEnd('/')}$relative",
            AvatarUrlUtils.getCustomAvatarUrl(relative),
        )
    }

    @Test
    fun `getCustomAvatarUrl returns absolute url unchanged`() {
        val url = "https://alpha.syazy.com:1180/api/character/avatar/1.jpeg"

        assertEquals(url, AvatarUrlUtils.getCustomAvatarUrl(url))
    }

    @Test
    fun `getCustomAvatarUrl returns empty string unchanged`() {
        assertEquals("", AvatarUrlUtils.getCustomAvatarUrl(""))
    }

    @Test
    fun `avatarUrlFromId returns url based on ApiConstants base url`() {
        assertEquals(
            "${ApiConstants.BASE_URL}character/avatar/42.jpeg",
            AvatarUrlUtils.avatarUrlFromId(42),
        )
    }
}