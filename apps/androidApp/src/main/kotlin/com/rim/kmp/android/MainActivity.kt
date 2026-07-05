package com.rim.kmp.android

import android.content.res.Configuration
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.core.view.WindowCompat
import com.rim.kmp.domain.entity.ThemeType
import com.rim.kmp.presentation.RimApp
import com.rim.kmp.presentation.navigation.CharacterNavType
import com.rim.kmp.presentation.navigation.EpisodeNavType
import com.rim.kmp.presentation.navigation.LocationNavType
import com.rim.kmp.presentation.settings.SettingsState
import org.koin.android.ext.android.inject

class MainActivity : ComponentActivity() {

    private val settingsState: SettingsState by inject()

    override fun onCreate(savedInstanceState: Bundle?) {
        setTheme(com.rim.kmp.R.style.Theme_RIM)
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val themeType = settingsState.themeType.collectAsState().value
            val isLight = if (themeType == ThemeType.SYSTEM) {
                resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK !=
                    Configuration.UI_MODE_NIGHT_YES
            } else {
                themeType == ThemeType.LIGHT
            }
            SideEffect {
                WindowCompat.getInsetsController(window, window.decorView)
                    .isAppearanceLightStatusBars = isLight
            }
            RimApp(
                characterNavType = CharacterNavType,
                episodeNavType = EpisodeNavType,
                locationNavType = LocationNavType,
            )
        }
    }
}
