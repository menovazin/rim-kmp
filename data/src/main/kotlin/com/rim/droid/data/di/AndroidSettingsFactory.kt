package com.rim.droid.data.di

import android.content.Context
import android.content.Context.MODE_PRIVATE
import com.russhwolf.settings.Settings
import com.russhwolf.settings.SharedPreferencesSettings

/**
 * Android-specific [SettingsFactory] backed by `SharedPreferencesSettings`.
 * This file will move to `androidMain` and become the `actual` implementation
 * once `:data` is converted to Kotlin Multiplatform.
 */
class AndroidSettingsFactory(
    private val context: Context,
) : SettingsFactory {

    override fun createSettings(name: String): Settings {
        val prefs = context.getSharedPreferences(name, MODE_PRIVATE)
        return SharedPreferencesSettings(prefs)
    }
}
