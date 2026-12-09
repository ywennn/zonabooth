package com.example.androw.core.designsystem

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog

/**
 * Empty state (skill §5.4): one icon, one sentence, one action. Never a bare
 * "no data" label.
 */
@Composable
fun EmptyState(
    icon: BoothIcon,
    title: String,
    message: String,
    modifier: Modifier = Modifier,
    action: (@Composable () -> Unit)? = null,
) {
    val colors = LocalPhotoboothColors.current
    val typography = LocalPhotoboothTypography.current

    Column(
        modifier = modifier.padding(PhotoboothSpacing.xl),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        BoothIconView(icon, size = PhotoboothSizes.iconStatus, tint = colors.textSecondary)
        Spacer(Modifier.height(PhotoboothSpacing.l))
        Text(title, style = typography.titleM, color = colors.textPrimary, textAlign = TextAlign.Center)
        Spacer(Modifier.height(PhotoboothSpacing.s))
        Text(message, style = typography.bodyM, color = colors.textSecondary, textAlign = TextAlign.Center)
        if (action != null) {
            Spacer(Modifier.height(PhotoboothSpacing.xl))
            action()
        }
    }
}

/**
 * Loading state with a meaningful label (skill §3): a bare spinner is not enough
 * for anything longer than two seconds.
 */
@Composable
fun LoadingState(
    label: String,
    modifier: Modifier = Modifier,
    detail: String? = null,
) {
    val colors = LocalPhotoboothColors.current
    val typography = LocalPhotoboothTypography.current

    Column(
        modifier = modifier.padding(PhotoboothSpacing.xl),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        CircularProgressIndicator(color = colors.accent)
        Spacer(Modifier.height(PhotoboothSpacing.l))
        Text(label, style = typography.titleM, color = colors.textPrimary, textAlign = TextAlign.Center)
        if (detail != null) {
            Spacer(Modifier.height(PhotoboothSpacing.xs))
            Text(detail, style = typography.bodyM, color = colors.textSecondary, textAlign = TextAlign.Center)
        }
    }
}

/**
 * Confirmation dialog with a specific title and a named action (skill §3).
 *
 * The skill forbids a generic "OK": the confirm label must say what will happen
 * ("Hapus bingkai") and the body must state the consequence.
 */
@Composable
fun ConfirmDialog(
    title: String,
    message: String,
    confirmLabel: String,
    dismissLabel: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    destructive: Boolean = false,
) {
    val colors = LocalPhotoboothColors.current
    val typography = LocalPhotoboothTypography.current

    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .width(480.dp)
                .background(colors.surfaceRaised, PhotoboothShapes.large)
                .border(1.dp, colors.border, PhotoboothShapes.large)
                .padding(PhotoboothSpacing.xxl),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                BoothIconView(
                    icon = if (destructive) BoothIcon.Warning else BoothIcon.Info,
                    size = PhotoboothSizes.iconAction,
                    tint = if (destructive) colors.warning else colors.info,
                )
                Spacer(Modifier.width(PhotoboothSpacing.m))
                Text(title, style = typography.titleL, color = colors.textPrimary)
            }
            Spacer(Modifier.height(PhotoboothSpacing.l))
            Text(message, style = typography.bodyM, color = colors.textSecondary)
            Spacer(Modifier.height(PhotoboothSpacing.xxl))
            Row(horizontalArrangement = Arrangement.spacedBy(PhotoboothSpacing.m)) {
                SecondaryButton(text = dismissLabel, onClick = onDismiss, modifier = Modifier.weight(1f))
                PrimaryButton(
                    text = confirmLabel,
                    onClick = onConfirm,
                    compact = true,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}



/**
 * Idle warning dialog (skill §4.3, §5.1 rule 10): asks "Masih di sini?" with a
 * visible countdown so the visitor is never surprised by a reset.
 */
@Composable
fun IdleWarningDialog(
    secondsRemaining: Int,
    title: String,
    message: String,
    stayLabel: String,
    onStay: () -> Unit,
) {
    val colors = LocalPhotoboothColors.current
    val typography = LocalPhotoboothTypography.current

    Dialog(onDismissRequest = onStay) {
        Column(
            modifier = Modifier
                .width(440.dp)
                .background(colors.surfaceRaised, PhotoboothShapes.large)
                .border(1.dp, colors.border, PhotoboothShapes.large)
                .padding(PhotoboothSpacing.xxl),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = secondsRemaining.coerceAtLeast(0).toString(),
                style = typography.countdown,
                color = colors.accent,
            )
            Spacer(Modifier.height(PhotoboothSpacing.l))
            Text(title, style = typography.titleM, color = colors.textPrimary, textAlign = TextAlign.Center)
            Spacer(Modifier.height(PhotoboothSpacing.s))
            Text(message, style = typography.bodyM, color = colors.textSecondary, textAlign = TextAlign.Center)
            Spacer(Modifier.height(PhotoboothSpacing.xl))
            PrimaryButton(text = stayLabel, onClick = onStay)
        }
    }
}
