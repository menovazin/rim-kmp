package com.rim.kmp.data.di

import com.russhwolf.settings.Settings

/**
 * Factory for creating named [Settings] instances.
 *
 * Platform-specific implementations (SharedPreferences/Keychain/Preferences)
 * are provided in `androidMain`, `iosMain`, and `jvmMain` and bound in Koin.
 */
interface SettingsFactory {
    fun createSettings(name: String): Settings
}
