package com.rim.kmp.data.di

import com.russhwolf.settings.Settings

class DesktopSettingsFactory : SettingsFactory {

    override fun createSettings(name: String): Settings {
        return Settings()
    }
}
