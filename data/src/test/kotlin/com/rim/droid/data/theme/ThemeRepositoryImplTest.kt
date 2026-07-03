package com.rim.droid.data.theme

import com.google.common.truth.Truth.assertThat
import com.rim.droid.domain.entity.ThemeType
import com.russhwolf.settings.MapSettings
import org.junit.Before
import org.junit.Test

class ThemeRepositoryImplTest {

    private lateinit var settings: MapSettings
    private lateinit var repo: ThemeRepositoryImpl

    @Before
    fun setUp() {
        settings = MapSettings()
        repo = ThemeRepositoryImpl(settings)
    }

    @Test
    fun `no stored value defaults to system`() {
        assertThat(repo.getTheme()).isEqualTo(ThemeType.SYSTEM)
    }

    @Test
    fun `round-trip persists light`() {
        repo.setTheme(ThemeType.LIGHT)
        assertThat(repo.getTheme()).isEqualTo(ThemeType.LIGHT)
    }

    @Test
    fun `round-trip persists dark`() {
        repo.setTheme(ThemeType.DARK)
        assertThat(repo.getTheme()).isEqualTo(ThemeType.DARK)
    }
}
