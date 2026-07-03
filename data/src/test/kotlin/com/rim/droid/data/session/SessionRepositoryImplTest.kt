package com.rim.droid.data.session

import com.russhwolf.settings.MapSettings
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class SessionRepositoryImplTest {

    private lateinit var settings: MapSettings
    private lateinit var repository: SessionRepositoryImpl

    @BeforeTest
    fun setUp() {
        settings = MapSettings()
        repository = SessionRepositoryImpl(settings)
    }

    @Test
    fun `no stored token returns null and hasToken is false`() {
        assertNull(repository.getToken())
        assertFalse(repository.hasToken())
    }

    @Test
    fun `saveToken stores token and getToken returns it`() {
        repository.saveToken("fake-token")

        assertEquals("fake-token", repository.getToken())
        assertTrue(repository.hasToken())
    }

    @Test
    fun `clear removes stored token`() {
        repository.saveToken("fake-token")
        repository.clear()

        assertNull(repository.getToken())
        assertFalse(repository.hasToken())
    }
}
