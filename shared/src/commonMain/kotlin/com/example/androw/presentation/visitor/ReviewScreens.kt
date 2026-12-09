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
import com.example.androw.core.designsystem.InlineBanner
import com.example.androw.core.designsystem.LoadingState
import com.example.androw.core.designsystem.LocalPhotoboothColors
import com.example.androw.core.designsystem.LocalPhotoboothTypography
import com.example.androw.core.designsystem.PhotoboothShapes
import com.example.androw.core.designsystem.PhotoboothSpacing
import com.example.androw.core.designsystem.PrimaryButton
import com.example.androw.core.designsystem.SecondaryButton
import com.example.androw.core.designsystem.StatusKind
import com.example.androw.core.designsystem.StepIndicator
import com.example.androw.core.designsystem.TertiaryTextButton

/**
 * Review screen (FR-100, FR-101, FR-102, FR-103, skill Â§8 Review).
 *
 * Each captured shot is shown with a single retake action beneath it, so the
 * visitor can fix one bad shot without redoing all of them. The primary action
 * advances to the final render.
 */
@Composable
fun ReviewScreen(
    shotCount: Int,
    stepIndex: Int,
    totalSteps: Int,
    busy: Boolean,
    error: String?,
    onRetake: (Int) -> Unit,
    onRetakeAll: () -> Unit,
    onRender: () -> Unit,
    modifier: Modifier = Modifier,
    shotPreviews: List<(@Composable () -> Unit)> = emptyList(),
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
            label = "Langkah $stepIndex dari $totalSteps: Tinjau",
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(PhotoboothSpacing.xxl))

        Text(text = VisitorStrings.reviewTitle, style = typography.displayL, color = colors.textPrimary)
        Spacer(Modifier.height(PhotoboothSpacing.s))
        Text(
            text = VisitorStrings.reviewSubtitle,
            style = typography.bodyL,
            color = colors.textSecondary,
        )
        Spacer(Modifier.height(PhotoboothSpacing.xxl))

        Row(horizontalArrangement = Arrangement.spacedBy(PhotoboothSpacing.m)) {
            repeat(shotCount) { index ->
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .width(120.dp)
                            .height(160.dp)
                            .background(colors.surfaceRaised, PhotoboothShapes.medium),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (index < shotPreviews.size) shotPreviews[index]()
                        else Text(
                            text = "${index + 1}",
                            style = typography.titleM,
                            color = colors.textSecondary,
                        )
                    }
                    Spacer(Modifier.height(PhotoboothSpacing.s))
                    TertiaryTextButton(text = VisitorStrings.retake, onClick = { onRetake(index) })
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
            text = VisitorStrings.renderButton,
            onClick = onRender,
            loading = busy,
            modifier = Modifier.width(360.dp),
        )
        Spacer(Modifier.height(PhotoboothSpacing.m))
        SecondaryButton(text = VisitorStrings.retakeAll, onClick = onRetakeAll, modifier = Modifier.width(360.dp))
    }
}

/**
 * Rendering screen (FR-110, skill Â§8 Rendering).
 *
 * A bare spinner is not enough here because rendering can take several seconds, so
 * the screen states what is happening and offers nothing destructive to tap.
 */
@Composable
fun RenderingScreen(
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(LocalPhotoboothColors.current.background)
            .padding(PhotoboothSpacing.visitorScreenMargin),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        LoadingState(
            label = "Menyusun fotomuâ€¦",
            detail = "Menyiapkan hasil cetak. Mohon tunggu.",
        )
    }
}

