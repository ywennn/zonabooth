package com.example.androw.core.designsystem

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider

/**
 * Applies the photobooth design tokens (SKILL-ui-modern-photobooth §2) on top of
 * MaterialTheme. Composables read colours/shapes/motion through
 * [LocalPhotoboothColors] / MaterialTheme / [LocalMotion], never hardcoded.
 *
 * Theme defaults to dark (Visitor + Operator); the light variant is an explicit
 * operator choice for daytime/outdoor events.
 */
@Composable
fun PhotoboothTheme(
    mode: ThemeMode = if (isSystemInDarkTheme()) ThemeMode.Dark else ThemeMode.Light,
    content: @Composable () -> Unit,
) {
    val colors = when (mode) {
        ThemeMode.Dark -> DarkPhotoboothColors
        ThemeMode.Light -> LightPhotoboothColors
    }

    val m3Scheme = when (mode) {
        ThemeMode.Dark -> darkColorScheme(
            primary = colors.accent,
            onPrimary = colors.onAccent,
            secondary = colors.surfaceRaised,
            background = colors.background,
            surface = colors.surface,
            surfaceVariant = colors.surfaceRaised,
            onSurface = colors.textPrimary,
            onSurfaceVariant = colors.textSecondary,
            error = colors.error,
            outline = colors.border,
        )
        ThemeMode.Light -> lightColorScheme(
            primary = colors.accent,
            onPrimary = colors.onAccent,
            secondary = colors.surfaceRaised,
            background = colors.background,
            surface = colors.surface,
            surfaceVariant = colors.surfaceRaised,
            onSurface = colors.textPrimary,
            onSurfaceVariant = colors.textSecondary,
            error = colors.error,
            outline = colors.border,
        )
    }

    CompositionLocalProvider(
        LocalPhotoboothColors provides colors,
        LocalMotion provides Motion.Default,
    ) {
        MaterialTheme(
            colorScheme = m3Scheme,
            shapes = MaterialTheme.shapes.copy(
                small = PhotoboothShapes.small,
                medium = PhotoboothShapes.medium,
                large = PhotoboothShapes.large,
            ),
            content = content,
        )
    }
}

/** Convenience accessor so composables read tokens, not raw constants. */
object PhotoboothThemeTokens {
    val colors: PhotoboothColors
        @Composable get() = LocalPhotoboothColors.current
}
