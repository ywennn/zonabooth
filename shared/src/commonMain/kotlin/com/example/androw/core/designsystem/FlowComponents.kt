package com.example.androw.core.designsystem

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

/**
 * Step indicator for the visitor flow (skill §5.1 rule 2: always know where you
 * are). Dots plus an explicit text label carry the meaning; dots alone never do.
 */
@Composable
fun StepIndicator(
    current: Int,
    total: Int,
    label: String,
    modifier: Modifier = Modifier,
) {
    val colors = LocalPhotoboothColors.current
    val typography = LocalPhotoboothTypography.current
    val safeTotal = total.coerceAtLeast(1)
    val safeCurrent = current.coerceIn(1, safeTotal)

    Column(modifier = modifier) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(PhotoboothSpacing.s),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            repeat(safeTotal) { index ->
                val done = index < safeCurrent
                val active = index == safeCurrent - 1
                Box(
                    Modifier
                        .size(width = if (active) 28.dp else 12.dp, height = 12.dp)
                        .background(
                            color = when {
                                active -> colors.accent
                                done -> colors.accentContainer
                                else -> colors.border
                            },
                            shape = CircleShape,
                        ),
                )
            }
        }
        Spacer(Modifier.height(PhotoboothSpacing.s))
        Text(text = label, style = typography.label, color = colors.textSecondary)
    }
}

/**
 * Countdown numeral over the camera preview (skill §4.3, §8).
 *
 * The semi-transparent plate keeps the number readable on a bright preview, and
 * the numeral is the largest element on the screen so a visitor understands what
 * is happening from a step back.
 */
@Composable
fun CountdownDisplay(
    seconds: Int,
    modifier: Modifier = Modifier,
    caption: String? = null,
) {
    val colors = LocalPhotoboothColors.current
    val typography = LocalPhotoboothTypography.current

    Column(
        modifier = modifier
            .background(colors.background.copy(alpha = 0.40f), PhotoboothShapes.large)
            .padding(horizontal = PhotoboothSpacing.xxl, vertical = PhotoboothSpacing.xl),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = seconds.coerceAtLeast(0).toString(),
            style = typography.countdown,
            color = colors.accent,
            textAlign = TextAlign.Center,
        )
        if (caption != null) {
            Text(
                text = caption,
                style = typography.bodyL,
                color = colors.textPrimary,
                textAlign = TextAlign.Center,
            )
        }
    }
}
