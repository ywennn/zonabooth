package com.example.androw.core.designsystem

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/**
 * Top bar for operator screens (skill §3 OperatorTopBar): screen title on the
 * left, an at-a-glance booth status in the middle, and the exit to Visitor Mode
 * on the right. Kept to one row so vertical space stays for content.
 */
@Composable
fun OperatorTopBar(
    title: String,
    statusLabel: String,
    statusKind: StatusKind,
    exitLabel: String,
    onExit: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalPhotoboothColors.current
    val typography = LocalPhotoboothTypography.current

    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(colors.surface)
            .padding(
                horizontal = PhotoboothSpacing.operatorScreenMargin,
                vertical = PhotoboothSpacing.m,
            ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title,
            style = typography.titleL,
            color = colors.textPrimary,
            modifier = Modifier.width(240.dp),
        )
        Spacer(Modifier.width(PhotoboothSpacing.xl))
        StatusChip(label = statusLabel, kind = statusKind, modifier = Modifier.weight(1f))
        Spacer(Modifier.width(PhotoboothSpacing.xl))
        SecondaryButton(text = exitLabel, onClick = onExit, modifier = Modifier.width(260.dp))
    }
}

/**
 * Frame preview card at its real aspect ratio (skill §3 FrameCard).
 *
 * Selected state is border 3dp accent + a check badge, not just a colour change;
 * unselected frames stay quiet so the photo is the loudest thing on screen.
 */
@Composable
fun FrameCard(
    name: String,
    aspectWidth: Int,
    aspectHeight: Int,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    preview: (@Composable () -> Unit)? = null,
) {
    val colors = LocalPhotoboothColors.current
    val typography = LocalPhotoboothTypography.current
    val ratio = if (aspectHeight > 0) aspectWidth.toFloat() / aspectHeight.toFloat() else 2f / 3f

    Column(
        modifier = modifier
            .background(colors.surfaceRaised, PhotoboothShapes.large)
            .border(
                width = if (selected) 3.dp else 1.dp,
                color = if (selected) colors.accent else colors.border,
                shape = PhotoboothShapes.large,
            )
            .padding(PhotoboothSpacing.m),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .aspectRatio(ratio)
                .background(colors.surface, PhotoboothShapes.medium),
        ) {
            if (preview != null) preview()
            if (selected) {
                Row(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(PhotoboothSpacing.s),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        Modifier
                            .width(32.dp)
                            .height(32.dp)
                            .background(colors.accent, PhotoboothShapes.small),
                    ) {
                        BoothIconView(
                            icon = BoothIcon.Check,
                            size = PhotoboothSizes.iconSmall,
                            tint = colors.onAccent,
                            modifier = Modifier.align(Alignment.Center),
                        )
                    }
                }
            }
        }
        Spacer(Modifier.height(PhotoboothSpacing.s))
        Text(
            text = name,
            style = typography.label,
            color = colors.textPrimary,
        )
    }
}
