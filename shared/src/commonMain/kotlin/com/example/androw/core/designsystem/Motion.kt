package com.example.androw.core.designsystem

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.dp

/**
 * Shared design-system pieces referenced by the full PhotoboothTheme.
 * Kept separate from Colors so the file stays reviewable and each token group
 * maps 1:1 to a section of the UI skill.
 */
object PhotoboothSpacing {
    val xs = 4.dp
    val s = 8.dp
    val m = 12.dp
    val l = 16.dp
    val xl = 24.dp
    val xxl = 32.dp
    val xxxl = 48.dp
    val huge = 64.dp

    /** Visitor screens are more generous than operator screens (skill §2.5). */
    val visitorScreenMargin = 48.dp
    val operatorScreenMargin = 32.dp
}

object PhotoboothShapes {
    val small = RoundedCornerShape(8.dp)    // chip, input
    val medium = RoundedCornerShape(14.dp)  // card, panel
    val large = RoundedCornerShape(24.dp)   // modal, frame card
    val action = RoundedCornerShape(16.dp)  // primary kiosk button
}

/** Minimum touch targets (skill §5.1: primary 72dp, everything else >= 56dp). */
object PhotoboothSizes {
    val primaryButton = 72.dp
    val secondaryButton = 56.dp
    val iconSmall = 24.dp
    val iconAction = 32.dp
    val iconStatus = 48.dp
    val minTouchTarget = 56.dp
}

/** Motion tokens (skill §4.2). Exit is faster than enter. */
@Immutable
data class Motion(
    val durationInstant: Int = 90,
    val durationShort: Int = 180,
    val durationMedium: Int = 280,
    val durationLong: Int = 420,
) {
    val easeStandard: Easing = CubicBezierEasing(0.2f, 0.0f, 0.0f, 1.0f)
    val easeEmphasized: Easing = CubicBezierEasing(0.3f, 0.0f, 0.0f, 1.0f)
    val easeExit: Easing = CubicBezierEasing(0.4f, 0.0f, 1.0f, 1.0f)

    companion object {
        val Default = Motion()
    }
}

val LocalMotion = staticCompositionLocalOf { Motion.Default }

/** Accessibility: honour "remove animations" by using short fades (skill §4.4). */
val LocalReduceMotion = staticCompositionLocalOf { false }
