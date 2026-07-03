package com.rim.droid.data.di

import com.russhwolf.settings.Settings

/**
 * Factory for creating named [Settings] instances.
 *
 * In a KMP source-set layout this becomes an `expect` interface with an
 * Android `actual` backed by `SharedPreferencesSettings`. Until the modules
 * are converted to `kotlin-multiplatform`, the Android implementation lives
 * in the same source set and is bound in Koin.
 */
interface SettingsFactory {
    fun createSettings(name: String): Settings
}
