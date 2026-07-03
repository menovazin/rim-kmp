package com.rim.droid.data.theme

import com.rim.droid.domain.entity.ThemeType
import com.rim.droid.domain.repository.ThemeRepository
import com.russhwolf.settings.Settings

class ThemeRepositoryImpl(
    private val settings: Settings,
) : ThemeRepository {

    override fun getTheme(): ThemeType {
        val raw = settings.getStringOrNull(KEY_THEME)
        return ThemeType.fromString(raw)
    }

    override fun setTheme(type: ThemeType) {
        settings.putString(KEY_THEME, type.serialize())
    }

    private companion object {
        const val KEY_THEME = "theme"
    }
}
