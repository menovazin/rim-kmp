import SwiftUI
import UIKit

/// Hero-card gradient matching Flutter `LinearGradient` with a translucent first stop.
///
/// Flutter interpolates unpremultiplied RGB (accent → surface) while alpha goes
/// 0.15 → 1.0, then composites over the scaffold background. SwiftUI alpha stops
/// wash out the glow; this helper bakes the same unpremultiplied composite into
/// opaque color stops (mirrors CMP `rimDetailHeroGradient`).
public enum RimDetailGradient {
    /// Episode: pass `theme.colors.primary`; Location: `theme.colors.secondary`.
    public static func hero(
        accent: Color,
        surface: Color,
        background: Color
    ) -> LinearGradient {
        LinearGradient(
            colors: stops(accent: accent, surface: surface, background: background),
            startPoint: .topLeading,
            endPoint: .bottomTrailing
        )
    }

    private static func stops(accent: Color, surface: Color, background: Color) -> [Color] {
        let a = rgba(accent)
        let s = rgba(surface)
        let b = rgba(background)
        let ts: [CGFloat] = [0, 0.25, 0.5, 0.75]
        var colors = ts.map { t in stop(t: t, accent: a, surface: s, background: b) }
        colors.append(surface)
        return colors
    }

    private static func stop(
        t: CGFloat,
        accent: RGBA,
        surface: RGBA,
        background: RGBA
    ) -> Color {
        let alpha = 0.15 + 0.85 * t
        let r = accent.r + (surface.r - accent.r) * t
        let g = accent.g + (surface.g - accent.g) * t
        let b = accent.b + (surface.b - accent.b) * t
        // src-over composite of translucent fg over opaque background
        let outR = r * alpha + background.r * (1 - alpha)
        let outG = g * alpha + background.g * (1 - alpha)
        let outB = b * alpha + background.b * (1 - alpha)
        return Color(.sRGB, red: outR, green: outG, blue: outB, opacity: 1)
    }

    private struct RGBA {
        let r: CGFloat
        let g: CGFloat
        let b: CGFloat
        let a: CGFloat
    }

    private static func rgba(_ color: Color) -> RGBA {
        let ui = UIColor(color)
        var r: CGFloat = 0
        var g: CGFloat = 0
        var b: CGFloat = 0
        var a: CGFloat = 0
        // Design tokens are sRGB; fall back to white if conversion fails.
        guard ui.getRed(&r, green: &g, blue: &b, alpha: &a) else {
            return RGBA(r: 1, g: 1, b: 1, a: 1)
        }
        return RGBA(r: r, g: g, b: b, a: a)
    }
}
