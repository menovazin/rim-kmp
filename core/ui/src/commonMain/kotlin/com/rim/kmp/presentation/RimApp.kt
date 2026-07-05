package com.rim.kmp.presentation

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.navigation.NavType
import com.rim.kmp.domain.entity.Character
import com.rim.kmp.domain.entity.Episode
import com.rim.kmp.domain.entity.Location
import com.rim.kmp.domain.entity.ThemeType
import com.rim.kmp.domain.repository.SessionRepository
import com.rim.kmp.presentation.navigation.RimNavHost
import com.rim.kmp.presentation.settings.SettingsState
import com.rim.kmp.presentation.theme.RimTheme
import org.koin.compose.koinInject

@Composable
fun RimApp(
    characterNavType: NavType<Character>,
    episodeNavType: NavType<Episode>,
    locationNavType: NavType<Location>,
) {
    val sessionRepository: SessionRepository = koinInject()
    val settingsState: SettingsState = koinInject()

    val themeType by settingsState.themeType.collectAsState()
    val isLight = when (themeType) {
        ThemeType.LIGHT -> true
        ThemeType.DARK -> false
        ThemeType.SYSTEM -> !isSystemInDarkTheme()
    }

    RimTheme(themeType = themeType) {
        RimNavHost(
            hasToken = sessionRepository.hasToken(),
            onLogout = { sessionRepository.clear() },
            onToggleTheme = { settingsState.toggleTheme() },
            characterNavType = characterNavType,
            episodeNavType = episodeNavType,
            locationNavType = locationNavType,
        )
    }
}