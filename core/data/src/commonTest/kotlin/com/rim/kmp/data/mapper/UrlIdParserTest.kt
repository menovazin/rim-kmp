package com.rim.kmp.data.mapper

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class UrlIdParserTest {

    @Test
    fun `trailingIdOrNull extracts id from valid URL`() {
        assertEquals(12, "https://alpha.syazy.com:1180/api/episode/12".trailingIdOrNull())
    }

    @Test
    fun `trailingIdOrNull returns null for invalid URL`() {
        assertNull("not-a-url".trailingIdOrNull())
    }

    @Test
    fun `toIds converts list of URLs to list of ids`() {
        val urls = listOf(
            "https://alpha.syazy.com:1180/api/character/1",
            "https://alpha.syazy.com:1180/api/character/42",
        )
        assertEquals(listOf(1, 42), urls.toIds())
    }

    @Test
    fun `toIds filters out invalid URLs`() {
        val urls = listOf("https://api.com/1", "invalid", "https://api.com/3")
        assertEquals(listOf(1, 3), urls.toIds())
    }
}
