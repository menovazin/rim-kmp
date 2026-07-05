package com.rim.kmp.data.di

import com.russhwolf.settings.ExperimentalSettingsImplementation
import com.russhwolf.settings.KeychainSettings
import com.russhwolf.settings.NSUserDefaultsSettings
import com.russhwolf.settings.Settings
import platform.Foundation.NSUserDefaults

@OptIn(ExperimentalSettingsImplementation::class)
class IosSettingsFactory : SettingsFactory {

    override fun createSettings(name: String): Settings {
        return when (name) {
            SESSION_SETTINGS_NAME -> KeychainSettings(service = name)
            else -> NSUserDefaultsSettings(NSUserDefaults.standardUserDefaults)
        }
    }
}
