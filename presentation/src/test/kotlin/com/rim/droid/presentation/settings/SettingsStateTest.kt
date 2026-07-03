package com.rim.droid.presentation.settings

import com.rim.droid.domain.entity.ThemeType
import com.rim.droid.domain.repository.ThemeRepository
import dev.mokkery.MockMode.autoUnit
import dev.mokkery.answering.returns
import dev.mokkery.every
import dev.mokkery.mock
import dev.mokkery.verify
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

class SettingsStateTest {

    private lateinit var repository: ThemeRepository
    private lateinit var state: SettingsState

    @BeforeTest
    fun setUp() {
        repository = mock(autoUnit)
    }

    @Test
    fun `initial value from repository`() {
        every { repository.getTheme() } returns ThemeType.DARK
        state = SettingsState(repository)
        assertEquals(ThemeType.DARK, state.themeType.value)
    }

    @Test
    fun `initial value defaults to system when repository returns system`() {
        every { repository.getTheme() } returns ThemeType.SYSTEM
        state = SettingsState(repository)
        assertEquals(ThemeType.SYSTEM, state.themeType.value)
    }

    @Test
    fun `toggleTheme dark to light`() {
        every { repository.getTheme() } returns ThemeType.DARK
        state = SettingsState(repository)
        state.toggleTheme()
        assertEquals(ThemeType.LIGHT, state.themeType.value)
        verify { repository.setTheme(ThemeType.LIGHT) }
    }

    @Test
    fun `toggleTheme light to dark`() {
        every { repository.getTheme() } returns ThemeType.LIGHT
        state = SettingsState(repository)
        state.toggleTheme()
        assertEquals(ThemeType.DARK, state.themeType.value)
        verify { repository.setTheme(ThemeType.DARK) }
    }

    @Test
    fun `toggleTheme system to dark`() {
        every { repository.getTheme() } returns ThemeType.SYSTEM
        state = SettingsState(repository)
        state.toggleTheme()
        assertEquals(ThemeType.DARK, state.themeType.value)
        verify { repository.setTheme(ThemeType.DARK) }
    }

    @Test
    fun `setTheme persists`() {
        every { repository.getTheme() } returns ThemeType.SYSTEM
        state = SettingsState(repository)
        state.setTheme(ThemeType.LIGHT)
        assertEquals(ThemeType.LIGHT, state.themeType.value)
        verify { repository.setTheme(ThemeType.LIGHT) }
    }
}
