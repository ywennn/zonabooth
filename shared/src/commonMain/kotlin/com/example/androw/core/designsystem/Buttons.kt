package com.example.androw.core.designsystem

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Primary kiosk action (skill §3). One per screen, 72dp tall in Visitor Mode.
 *
 * Press feedback is a 0.97 scale over durationInstant (skill §4.3). The caller
 * owns debounce via [enabled]; the button also disables itself while pressed to
 * prevent double fire (skill §5.1 rule 9).
 */
@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    loading: Boolean = false,
    compact: Boolean = false,
) {
    val colors = LocalPhotoboothColors.current
    val motion = LocalMotion.current
    val reduceMotion = LocalReduceMotion.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = if (pressed && !reduceMotion) 0.97f else 1f,
        animationSpec = tween(durationMillis = motion.durationInstant),
        label = "primaryButtonPress",
    )
    val isEnabled = enabled && !loading

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(if (compact) PhotoboothSizes.secondaryButton else PhotoboothSizes.primaryButton)
            .scale(scale)
            .background(
                color = if (isEnabled) colors.accent else colors.border,
                shape = PhotoboothShapes.action,
            )
            .clickableKiosk(
                enabled = isEnabled,
                interactionSource = interaction,
                onClick = onClick,
            )
            .padding(horizontal = PhotoboothSpacing.xl),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = text,
            color = if (isEnabled) colors.onAccent else colors.textSecondary,
            fontSize = if (compact) 22.sp else 22.sp,
            fontWeight = FontWeight.Bold,
        )
    }
}

/** Outline action beside the primary button (skill §3). */
@Composable
fun SecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val colors = LocalPhotoboothColors.current
    val interaction = remember { MutableInteractionSource() }

    Row(
        modifier = modifier
            .defaultMinSize(minHeight = PhotoboothSizes.minTouchTarget)
            .background(Color.Transparent, PhotoboothShapes.action)
            .border(1.dp, colors.border, PhotoboothShapes.action)
            .clickableKiosk(enabled, interaction, onClick)
            .padding(horizontal = PhotoboothSpacing.xl, vertical = PhotoboothSpacing.m),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = text,
            color = if (enabled) colors.textPrimary else colors.textSecondary,
            fontSize = 17.sp,
            fontWeight = FontWeight.Medium,
        )
    }
}

/**
 * Text-only action for "Kembali"/"Lewati" (skill §3). Touch target stays >= 56dp.
 */
@Composable
fun TertiaryTextButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalPhotoboothColors.current
    val interaction = remember { MutableInteractionSource() }

    Row(
        modifier = modifier
            .defaultMinSize(minHeight = PhotoboothSizes.minTouchTarget)
            .clickableKiosk(true, interaction, onClick)
            .padding(horizontal = PhotoboothSpacing.l, vertical = PhotoboothSpacing.m),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = text,
            color = colors.textSecondary,
            fontSize = 17.sp,
            fontWeight = FontWeight.Medium,
        )
    }
}
