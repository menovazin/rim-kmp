package com.rim.kmp.presentation.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider

@Composable
fun TestRimTheme(
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(LocalRimDesignTokens provides RimDesignTokens.dark()) {
        MaterialTheme(content = content)
    }
}
