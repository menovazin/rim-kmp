package com.rim.kmp.data.di

import android.content.Context
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import com.russhwolf.settings.Settings
import com.russhwolf.settings.SharedPreferencesSettings

class AndroidSettingsFactory(
    private val context: Context,
) : SettingsFactory {

    override fun createSettings(name: String): Settings {
        return when (name) {
            SESSION_SETTINGS_NAME -> {
                val masterKey = MasterKey.Builder(context)
                    .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                    .build()
                val prefs = EncryptedSharedPreferences.create(
                    context,
                    name,
                    masterKey,
                    EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                    EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM,
                )
                SharedPreferencesSettings(prefs)
            }
            else -> {
                val prefs = context.getSharedPreferences(name, Context.MODE_PRIVATE)
                SharedPreferencesSettings(prefs)
            }
        }
    }
}
