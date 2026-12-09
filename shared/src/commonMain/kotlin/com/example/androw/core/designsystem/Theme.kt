package com.example.androw.core.designsystem

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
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

    // Material text styles are mapped onto the same token scale so Material widgets
    // (TextField, Snackbar...) cannot introduce off-scale sizes (skill §2.4).
    val typography = PhotoboothTypography()
    val m3Typography = Typography(
        displayLarge = typography.displayXL,
        displayMedium = typography.displayL,
        titleLarge = typography.titleL,
        titleMedium = typography.titleM,
        bodyLarge = typography.bodyL,
        bodyMedium = typography.bodyM,
        labelLarge = typography.label,
        labelMedium = typography.caption,
    )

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
        LocalPhotoboothTypography provides PhotoboothTypography(),
        LocalMotion provides Motion.Default,
    ) {
        MaterialTheme(
            colorScheme = m3Scheme,
            typography = m3Typography,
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
