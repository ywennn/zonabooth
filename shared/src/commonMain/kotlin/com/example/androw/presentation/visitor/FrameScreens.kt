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
import com.example.androw.core.designsystem.FrameCard
import com.example.androw.core.designsystem.InlineBanner
import com.example.androw.core.designsystem.LoadingState
import com.example.androw.core.designsystem.LocalPhotoboothColors
import com.example.androw.core.designsystem.LocalPhotoboothTypography
import com.example.androw.core.designsystem.PhotoboothShapes
import com.example.androw.core.designsystem.PhotoboothSpacing
import com.example.androw.core.designsystem.PrimaryButton
import com.example.androw.core.designsystem.ProgressDots
import com.example.androw.core.designsystem.SecondaryButton
import com.example.androw.core.designsystem.StatusKind
import com.example.androw.core.designsystem.StepIndicator
import com.example.androw.core.designsystem.TertiaryTextButton


/**
 * Frame selection (FR-090, skill Â§8 FrameSelect).
 *
 * One decision on this screen. The selected card is the only thing carrying the
 * accent border; everything else stays quiet so the preview reads as content.
 */
@Composable
fun FrameSelectScreen(
    frameName: String,
    photoCount: Int,
    loading: Boolean,
    error: String?,
    stepIndex: Int,
    totalSteps: Int,
    onConfirm: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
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
        StepIndicator(
            current = stepIndex,
            total = totalSteps,
            label = "Langkah $stepIndex dari $totalSteps: Bingkai",
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(PhotoboothSpacing.xxl))

        Text(text = VisitorStrings.frameTitle, style = typography.displayL, color = colors.textPrimary)
        Spacer(Modifier.height(PhotoboothSpacing.s))
        Text(
            text = VisitorStrings.frameSubtitle,
            style = typography.bodyL,
            color = colors.textSecondary,
        )
        Spacer(Modifier.height(PhotoboothSpacing.xxl))

        if (loading) {
            LoadingState(label = "Menyiapkan bingkaiâ€¦")
        } else {
            Row(
                horizontalArrangement = Arrangement.spacedBy(PhotoboothSpacing.xl),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                FrameCard(
                    name = frameName,
                    aspectWidth = 2,
                    aspectHeight = 3,
                    selected = true,
                    onClick = {},
                    modifier = Modifier.height(360.dp),
                )
                Column(modifier = Modifier.width(360.dp)) {
                    Text(
                        text = "$photoCount foto per sesi",
                        style = typography.titleM,
                        color = colors.textPrimary,
                    )
                    Spacer(Modifier.height(PhotoboothSpacing.s))
                    Text(
                        text = "Hasil akhir dicetak dan bisa diunduh lewat QR.",
                        style = typography.bodyM,
                        color = colors.textSecondary,
                    )
                }
            }
        }

        if (error != null) {
            Spacer(Modifier.height(PhotoboothSpacing.l))
            InlineBanner(
                message = error,
                kind = StatusKind.Error,
                modifier = Modifier.width(720.dp),
            )
        }

        Spacer(Modifier.height(PhotoboothSpacing.xxl))
        PrimaryButton(
            text = VisitorStrings.frameConfirm,
            onClick = onConfirm,
            enabled = !loading,
            modifier = Modifier.width(360.dp),
        )
        Spacer(Modifier.height(PhotoboothSpacing.m))
        TertiaryTextButton(text = VisitorStrings.back, onClick = onBack)
    }
}

/**
 * Camera-ready step (FR-091, skill Â§8 CameraReady).
 *
 * Shows the framing guide and asks for one action. The preview surface itself is
 * supplied by the platform camera adapter; this screen only owns the chrome around
 * it, so no camera logic lives in the UI layer.
 */
@Composable
fun CameraReadyScreen(
    photoCount: Int,
    stepIndex: Int,
    totalSteps: Int,
    busy: Boolean,
    error: String?,
    onStartCapture: () -> Unit,
    onBack: () -> Unit,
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
        StepIndicator(
            current = stepIndex,
            total = totalSteps,
            label = "Langkah $stepIndex dari $totalSteps: Kamera",
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(PhotoboothSpacing.xl))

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
        }

        Spacer(Modifier.height(PhotoboothSpacing.xl))
        Text(
            text = VisitorStrings.cameraHint,
            style = typography.bodyL,
            color = colors.textPrimary,
        )
        Spacer(Modifier.height(PhotoboothSpacing.s))
        ProgressDots(total = photoCount, filled = 0)

        if (error != null) {
            Spacer(Modifier.height(PhotoboothSpacing.m))
            InlineBanner(
                message = error,
                kind = StatusKind.Error,
                modifier = Modifier.width(720.dp),
            )
        }

        Spacer(Modifier.height(PhotoboothSpacing.xl))
        PrimaryButton(
            text = VisitorStrings.startCapture,
            onClick = onStartCapture,
            loading = busy,
            modifier = Modifier.width(360.dp),
        )
        Spacer(Modifier.height(PhotoboothSpacing.m))
        SecondaryButton(text = VisitorStrings.back, onClick = onBack, modifier = Modifier.width(360.dp))
    }
}

