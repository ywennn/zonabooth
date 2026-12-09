package com.example.androw.core.designsystem

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/**
 * Type scale for a 10" kiosk (SKILL-ui-modern-photobooth §2.4).
 *
 * Rules encoded here:
 * - Visitor text is never below 17sp (`bodyM`); only captions drop lower and they
 *   must not carry critical information.
 * - Display roles use a display font, everything else the body family.
 * - At most these levels are used per screen; no ad-hoc `fontSize =` in Composables.
 *
 * NOTE ON FONTS: the skill requires bundled display/body fonts (Bricolage Grotesque
 * / DM Sans) because the app is offline-first. Bundling binary .ttf resources is a
 * separate step (they cannot be authored as source here). Until those files land the
 * families fall back to the platform sans-serif, but every size/weight/line-height
 * already comes from these tokens, so swapping in the bundled families later is a
 * change to this file only.
 */
@Immutable
data class PhotoboothTypography(
    val display: FontFamily = FontFamily.SansSerif,
    val body: FontFamily = FontFamily.SansSerif,
    val mono: FontFamily = FontFamily.Monospace,
) {
    /** 220sp countdown numeral — the largest element on any screen. */
    val countdown: TextStyle = TextStyle(
        fontFamily = display,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 220.sp,
        lineHeight = 220.sp,
    )

    /** 56sp Welcome title. */
    val displayXL: TextStyle = TextStyle(
        fontFamily = display,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 56.sp,
        lineHeight = 60.sp,
    )

    /** 40sp screen title. */
    val displayL: TextStyle = TextStyle(
        fontFamily = display,
        fontWeight = FontWeight.Bold,
        fontSize = 40.sp,
        lineHeight = 46.sp,
    )

    /** 28sp section title. */
    val titleL: TextStyle = TextStyle(
        fontFamily = display,
        fontWeight = FontWeight.Bold,
        fontSize = 28.sp,
        lineHeight = 34.sp,
    )

    /** 22sp card title / primary button label. */
    val titleM: TextStyle = TextStyle(
        fontFamily = body,
        fontWeight = FontWeight.Bold,
        fontSize = 22.sp,
        lineHeight = 28.sp,
    )

    /** 20sp primary kiosk body. */
    val bodyL: TextStyle = TextStyle(
        fontFamily = body,
        fontWeight = FontWeight.Normal,
        fontSize = 20.sp,
        lineHeight = 28.sp,
    )

    /** 17sp operator body (minimum Visitor size too). */
    val bodyM: TextStyle = TextStyle(
        fontFamily = body,
        fontWeight = FontWeight.Normal,
        fontSize = 17.sp,
        lineHeight = 24.sp,
    )

    /** 15sp secondary button label / chip. */
    val label: TextStyle = TextStyle(
        fontFamily = body,
        fontWeight = FontWeight.Medium,
        fontSize = 15.sp,
        lineHeight = 20.sp,
    )

    /** 13sp fine print — never for critical info. */
    val caption: TextStyle = TextStyle(
        fontFamily = body,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 18.sp,
    )

    /** Operator PIN / session id / log numerals. */
    val numeric: TextStyle = TextStyle(
        fontFamily = mono,
        fontWeight = FontWeight.Medium,
        fontSize = 28.sp,
        lineHeight = 34.sp,
        letterSpacing = 4.sp,
    )
}

val LocalPhotoboothTypography = staticCompositionLocalOf { PhotoboothTypography() }
