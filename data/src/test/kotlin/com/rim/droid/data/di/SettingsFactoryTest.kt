package com.rim.droid.data.di

import com.russhwolf.settings.MapSettings
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotSame

class SettingsFactoryTest {

    @Test
    fun `factory produces distinct settings instances for different names`() {
        val factory = TestSettingsFactory()

        val session = factory.createSettings("session_settings")
        val theme = factory.createSettings("theme_settings")

        assertNotSame(session, theme)
    }

    @Test
    fun `factory returns the same instance for the same name`() {
        val factory = TestSettingsFactory()

        val first = factory.createSettings("session_settings")
        val second = factory.createSettings("session_settings")

        assertEquals(first, second)
    }

    private class TestSettingsFactory : SettingsFactory {
        private val cache = mutableMapOf<String, MapSettings>()

        override fun createSettings(name: String): MapSettings =
            cache.getOrPut(name) { MapSettings() }
    }
}
