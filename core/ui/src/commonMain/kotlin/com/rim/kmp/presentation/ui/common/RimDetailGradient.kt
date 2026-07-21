package com.rim.kmp.presentation.ui.common

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver

/**
 * Hero-card gradient matching Flutter `LinearGradient` with a translucent first stop.
 *
 * Flutter interpolates unpremultiplied RGB (accent → surface) while alpha goes
 * 0.15 → 1.0, then composites over the scaffold background. Compose/SwiftUI
 * premultiplied alpha stops wash out the glow; this helper bakes the same
 * unpremultiplied composite into opaque color stops.
 *
 * @param accent Episode: primary; Location: secondary
 * @param surface Card surface end stop
 * @param background Scaffold background used for compositing translucent stops
 */
fun rimDetailHeroGradient(
    accent: Color,
    surface: Color,
    background: Color,
): Brush {
    fun stop(t: Float): Color {
        val alpha = 0.15f + 0.85f * t
        val r = accent.red + (surface.red - accent.red) * t
        val g = accent.green + (surface.green - accent.green) * t
        val b = accent.blue + (surface.blue - accent.blue) * t
        return Color(red = r, green = g, blue = b, alpha = alpha).compositeOver(background)
    }
    return Brush.linearGradient(
        colorStops = arrayOf(
            0f to stop(0f),
            0.25f to stop(0.25f),
            0.5f to stop(0.5f),
            0.75f to stop(0.75f),
            1f to surface,
        ),
        start = Offset.Zero,
        end = Offset.Infinite,
    )
}
