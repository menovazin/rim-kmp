package com.rim.droid.data.session

import com.rim.droid.domain.repository.SessionRepository
import com.russhwolf.settings.Settings

/**
 * Fake session token persisted through multiplatform-settings.
 */
class SessionRepositoryImpl(
    private val settings: Settings,
) : SessionRepository {

    override fun saveToken(token: String) {
        settings.putString(KEY_TOKEN, token)
    }

    override fun getToken(): String? = settings.getStringOrNull(KEY_TOKEN)

    override fun hasToken(): Boolean = getToken() != null

    override fun clear() {
        settings.remove(KEY_TOKEN)
    }

    private companion object {
        const val KEY_TOKEN = "token"
    }
}
