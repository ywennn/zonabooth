package com.example.androw.core.designsystem

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/**
 * Design tokens for the photobooth kiosk (SKILL-ui-modern-photobooth §2).
 *
 * Every colour, size, shape and duration used in a Composable must come from
 * here — hardcoding values in a Composable is a review failure. Status colours
 * are always paired with an icon + text in the UI, never colour alone.
 */
@Immutable
data class PhotoboothColors(
    // Neutral (dark theme)
    val background: Color,
    val surface: Color,
    val surfaceRaised: Color,
    val border: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    // Accent — single identity colour
    val accent: Color,
    val onAccent: Color,
    val accentPressed: Color,
    val accentContainer: Color,
    // Status — meaningful, always icon + text
    val success: Color,
    val warning: Color,
    val error: Color,
    val info: Color,
)

/**
 * Dark "Modern Studio" theme (default Visitor + Operator).
 * Latar gelap netral agar foto/preview jadi fokus; satu aksen hangat.
 */
val DarkPhotoboothColors = PhotoboothColors(
    background = Color(0xFF0D0E11),
    surface = Color(0xFF14161A),
    surfaceRaised = Color(0xFF1C1F25),
    border = Color(0xFF363B45),
    textPrimary = Color(0xFFF6F3EE),
    textSecondary = Color(0xFF9AA1AD),
    accent = Color(0xFFFF5A36),
    onAccent = Color(0xFF0D0E11),
    accentPressed = Color(0xFFE8481F),
    accentContainer = Color(0xFF3A1A12),
    success = Color(0xFF2FBF71),
    warning = Color(0xFFF5A524),
    error = Color(0xFFE5484D),
    info = Color(0xFF4C9AFF),
)

/**
 * Light variant for daytime / outdoor events (SKILL-ui-modern-photobooth §2.1).
 * Accent unchanged; surfaces flip to paper/white.
 */
val LightPhotoboothColors = PhotoboothColors(
    background = Color(0xFFF6F3EE),
    surface = Color(0xFFFFFFFF),
    surfaceRaised = Color(0xFFFFFFFF),
    border = Color(0xFFC5CAD3),
    textPrimary = Color(0xFF0D0E11),
    textSecondary = Color(0xFF4A505C),
    accent = Color(0xFFFF5A36),
    onAccent = Color(0xFFFFFFFF),
    accentPressed = Color(0xFFE8481F),
    accentContainer = Color(0xFFFF9A82),
    success = Color(0xFF1E9E58),
    warning = Color(0xFFB87700),
    error = Color(0xFFC0353A),
    info = Color(0xFF2F7AD6),
)

/** Theme mode selection surfaced from operator settings (light/dark). */
enum class ThemeMode { Dark, Light }

val LocalPhotoboothColors = staticCompositionLocalOf<PhotoboothColors> {
    error("PhotoboothColors not provided")
}
