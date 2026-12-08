package com.example.androw.core.designsystem

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Severity of a status item. Status is never colour alone (skill §2.1). */
enum class StatusKind { Success, Warning, Error, Info }

@Composable
private fun colorFor(kind: StatusKind): Color {
    val c = LocalPhotoboothColors.current
    return when (kind) {
        StatusKind.Success -> c.success
        StatusKind.Warning -> c.warning
        StatusKind.Error -> c.error
        StatusKind.Info -> c.info
    }
}

/**
 * Icon + label + colour chip (skill §3). The leading dot keeps the meaning
 * readable without relying on colour perception alone.
 */
@Composable
fun StatusChip(
    label: String,
    kind: StatusKind,
    modifier: Modifier = Modifier,
) {
    val colors = LocalPhotoboothColors.current
    val tint = colorFor(kind)

    Row(
        modifier = modifier
            .background(colors.surfaceRaised, CircleShape)
            .border(1.dp, colors.border, CircleShape)
            .padding(horizontal = PhotoboothSpacing.m, vertical = PhotoboothSpacing.s),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Spacer(
            Modifier
                .size(8.dp)
                .background(tint, CircleShape),
        )
        Spacer(Modifier.width(PhotoboothSpacing.s))
        Text(
            text = label,
            color = colors.textPrimary,
            fontSize = 15.sp,
            fontWeight = FontWeight.Medium,
        )
    }
}

/**
 * Photo progress as filled/empty dots plus explicit text (skill §3, §4.3).
 * Never rely on the dots alone: the "n dari m" text carries the meaning.
 */
@Composable
fun ProgressDots(
    total: Int,
    filled: Int,
    modifier: Modifier = Modifier,
) {
    val colors = LocalPhotoboothColors.current

    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(PhotoboothSpacing.s),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        repeat(total.coerceAtLeast(0)) { index ->
            val isFilled = index < filled
            Spacer(
                Modifier
                    .size(12.dp)
                    .background(
                        color = if (isFilled) colors.accent else colors.border,
                        shape = CircleShape,
                    ),
            )
        }
        Spacer(Modifier.width(PhotoboothSpacing.s))
        Text(
            text = "$filled dari $total",
            color = colors.textSecondary,
            fontSize = 15.sp,
        )
    }
}

/** Contextual message block (skill §3 InlineBanner). Always states what to do. */
@Composable
fun InlineBanner(
    message: String,
    kind: StatusKind,
    modifier: Modifier = Modifier,
) {
    val colors = LocalPhotoboothColors.current
    val tint = colorFor(kind)

    Row(
        modifier = modifier
            .background(colors.surfaceRaised, PhotoboothShapes.medium)
            .border(1.dp, tint, PhotoboothShapes.medium)
            .padding(PhotoboothSpacing.l),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Spacer(
            Modifier
                .size(10.dp)
                .background(tint, CircleShape),
        )
        Spacer(Modifier.width(PhotoboothSpacing.m))
        Text(
            text = message,
            color = colors.textPrimary,
            fontSize = 17.sp,
        )
    }
}
