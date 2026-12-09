package com.example.androw.presentation.visitor

import com.example.androw.core.i18n.VisitorStrings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.androw.core.designsystem.ConfirmDialog
import com.example.androw.core.designsystem.CountdownDisplay
import com.example.androw.core.designsystem.InlineBanner
import com.example.androw.core.designsystem.LocalPhotoboothColors
import com.example.androw.core.designsystem.LocalPhotoboothTypography
import com.example.androw.core.designsystem.PhotoboothShapes
import com.example.androw.core.designsystem.PhotoboothSpacing
import com.example.androw.core.designsystem.PrimaryButton
import com.example.androw.core.designsystem.ProgressDots
import com.example.androw.core.designsystem.SecondaryButton
import com.example.androw.core.designsystem.StatusKind
import com.example.androw.core.designsystem.TertiaryTextButton

/**
 * Capture screen (FR-092, FR-093, FR-094, skill Â§8 Capture).
 *
 * The countdown numeral is the largest element so the visitor understands the
 * moment from a step back. "Batalkan sesi" is deliberately tertiary and requires a
 * confirmation, because cancelling mid-session discards captured shots.
 */
@Composable
fun CaptureScreen(
    shotNumber: Int,
    photoCount: Int,
    countdownSeconds: Int,
    busy: Boolean,
    error: String?,
    showCancelDialog: Boolean,
    onCapture: () -> Unit,
    onCancelRequested: () -> Unit,
    onCancelConfirmed: () -> Unit,
    onCancelDismissed: () -> Unit,
    modifier: Modifier = Modifier,
    previewContent: (@Composable () -> Unit)? = null,
) {
    val colors = LocalPhotoboothColors.current
    val typography = LocalPhotoboothTypography.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
            .padding(PhotoboothSpacing.visitorScreenMargin),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ProgressDots(total = photoCount, filled = shotNumber - 1)
            TertiaryTextButton(text = VisitorStrings.cancelSession, onClick = onCancelRequested)
        }
        Spacer(Modifier.height(PhotoboothSpacing.l))

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .background(colors.surface, PhotoboothShapes.large),
            contentAlignment = Alignment.Center,
        ) {
            if (previewContent != null) {
                previewContent()
            } else {
                Text(
                    text = "Pratinjau kamera",
                    style = typography.bodyL,
                    color = colors.textSecondary,
                )
            }
            if (busy && countdownSeconds > 0) {
                CountdownDisplay(
                    seconds = countdownSeconds,
                    caption = "Foto $shotNumber dari $photoCount",
                )
            }
        }

        if (error != null) {
            Spacer(Modifier.height(PhotoboothSpacing.m))
            InlineBanner(
                message = error,
                kind = StatusKind.Error,
                modifier = Modifier.width(720.dp),
            )
        }

        Spacer(Modifier.height(PhotoboothSpacing.xl))
        Text(
            text = "Foto $shotNumber dari $photoCount",
            style = typography.titleM,
            color = colors.textPrimary,
        )
        Spacer(Modifier.height(PhotoboothSpacing.m))
        PrimaryButton(
            text = VisitorStrings.captureButton,
            onClick = onCapture,
            enabled = !busy,
            modifier = Modifier.width(360.dp),
        )
    }

    if (showCancelDialog) {
        ConfirmDialog(
            title = "Batalkan sesi?",
            message = "Foto yang sudah diambil akan dihapus dari sesi ini. " +
                "Kamu bisa mulai lagi kapan saja.",
            confirmLabel = "Batalkan sesi",
            dismissLabel = "Lanjut foto",
            onConfirm = onCancelConfirmed,
            onDismiss = onCancelDismissed,
            destructive = true,
        )
    }
}