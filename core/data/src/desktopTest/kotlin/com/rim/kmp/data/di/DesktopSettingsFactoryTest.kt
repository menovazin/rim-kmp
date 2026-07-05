package com.rim.kmp.data.di

import com.russhwolf.settings.Settings
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull

class DesktopSettingsFactoryTest {

    @Test
    fun `settings are created and round-trip`() {
        val factory = DesktopSettingsFactory()

        val settings: Settings = factory.createSettings(SESSION_SETTINGS_NAME)
        assertNotNull(settings)

        settings.putString("token", "secret")
        assertEquals("secret", settings.getStringOrNull("token"))
    }
}
