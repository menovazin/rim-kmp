package com.rim.droid.data.theme

import com.rim.droid.domain.entity.ThemeType
import com.russhwolf.settings.MapSettings
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

class ThemeRepositoryImplTest {

    private lateinit var settings: MapSettings
    private lateinit var repo: ThemeRepositoryImpl

    @BeforeTest
    fun setUp() {
        settings = MapSettings()
        repo = ThemeRepositoryImpl(settings)
    }

    @Test
    fun `no stored value defaults to system`() {
        assertEquals(ThemeType.SYSTEM, repo.getTheme())
    }

    @Test
    fun `round-trip persists light`() {
        repo.setTheme(ThemeType.LIGHT)
        assertEquals(ThemeType.LIGHT, repo.getTheme())
    }

    @Test
    fun `round-trip persists dark`() {
        repo.setTheme(ThemeType.DARK)
        assertEquals(ThemeType.DARK, repo.getTheme())
    }
}
