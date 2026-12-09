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
import com.example.androw.core.designsystem.BoothIcon
import com.example.androw.core.designsystem.BoothIconView
import com.example.androw.core.designsystem.InlineBanner
import com.example.androw.core.designsystem.LocalPhotoboothColors
import com.example.androw.core.designsystem.LocalPhotoboothTypography
import com.example.androw.core.designsystem.PhotoboothShapes
import com.example.androw.core.designsystem.PhotoboothSpacing
import com.example.androw.core.designsystem.PrimaryButton
import com.example.androw.core.designsystem.SecondaryButton
import com.example.androw.core.designsystem.StatusKind
import com.example.androw.core.designsystem.StepIndicator
import com.example.androw.core.designsystem.TertiaryTextButton

/** Status of the print job as shown to the visitor (FR-033, FR-124). */
enum class VisitorPrintState { Idle, Printing, Done, Failed }

/** Status of the digital delivery as shown to the visitor (FR-130..FR-136). */
enum class VisitorDeliveryState { WaitingUpload, Ready, Unavailable }
/**
 * Result screen (skill Â§8 Result).
 *
 * Print status and download status are shown as two separate lines because they are
 * independent: a dead printer must not imply the download failed, and an offline
 * booth must not imply the print is missing. Copy follows the skill's honesty rule -
 * "Menunggu upload" instead of a fake check mark.
 */
@Composable
fun ResultScreen(
    stepIndex: Int,
    totalSteps: Int,
    printCopies: Int,
    printState: VisitorPrintState,
    printMessage: String?,
    deliveryState: VisitorDeliveryState,
    shareUrl: String?,
    busy: Boolean,
    error: String?,
    onPrint: () -> Unit,
    onFinish: () -> Unit,
    modifier: Modifier = Modifier,
    resultPreview: (@Composable () -> Unit)? = null,
    qrContent: (@Composable () -> Unit)? = null,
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
            label = "Langkah $stepIndex dari $totalSteps: Hasil",
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(PhotoboothSpacing.xl))

        Text(text = VisitorStrings.resultTitle, style = typography.displayL, color = colors.textPrimary)
        Spacer(Modifier.height(PhotoboothSpacing.xl))

        Row(
            horizontalArrangement = Arrangement.spacedBy(PhotoboothSpacing.xxl),
            verticalAlignment = Alignment.Top,
        ) {
            Box(
                modifier = Modifier
                    .width(300.dp)
                    .height(450.dp)
                    .background(colors.surfaceRaised, PhotoboothShapes.large),
                contentAlignment = Alignment.Center,
            ) {
                if (resultPreview != null) {
                    resultPreview()
                } else {
                    Text(
                        text = "Hasil akhir",
                        style = typography.bodyM,
                        color = colors.textSecondary,
                    )
                }
            }

            Column(modifier = Modifier.width(420.dp)) {
                PrintStatusLine(state = printState, copies = printCopies, message = printMessage)
                Spacer(Modifier.height(PhotoboothSpacing.xl))
                DeliveryBlock(state = deliveryState, shareUrl = shareUrl, qrContent = qrContent)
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

        Spacer(Modifier.height(PhotoboothSpacing.xl))
        Row(horizontalArrangement = Arrangement.spacedBy(PhotoboothSpacing.m)) {
            SecondaryButton(
                text = if (printState == VisitorPrintState.Done) "Cetak lagi" else "Cetak hasil",
                onClick = onPrint,
                enabled = !busy && printState != VisitorPrintState.Printing,
                modifier = Modifier.width(300.dp),
            )
            PrimaryButton(
                text = VisitorStrings.finishButton,
                onClick = onFinish,
                enabled = !busy,
                modifier = Modifier.width(300.dp),
            )
        }
    }
}

@Composable
private fun PrintStatusLine(
    state: VisitorPrintState,
    copies: Int,
    message: String?,
) {
    val colors = LocalPhotoboothColors.current
    val typography = LocalPhotoboothTypography.current
    val iconSize = com.example.androw.core.designsystem.PhotoboothSizes.iconAction

    Row(verticalAlignment = Alignment.CenterVertically) {
        BoothIconView(
            icon = when (state) {
                VisitorPrintState.Idle, VisitorPrintState.Printing -> BoothIcon.Printer
                VisitorPrintState.Done -> BoothIcon.Check
                VisitorPrintState.Failed -> BoothIcon.Warning
            },
            size = iconSize,
            tint = when (state) {
                VisitorPrintState.Idle -> colors.textSecondary
                VisitorPrintState.Printing -> colors.info
                VisitorPrintState.Done -> colors.success
                VisitorPrintState.Failed -> colors.warning
            },
        )
        Spacer(Modifier.width(PhotoboothSpacing.m))
        Column {
            Text(
                text = when (state) {
                    VisitorPrintState.Idle -> "Siap dicetak"
                    VisitorPrintState.Printing -> "Sedang mencetak $copies salinanâ€¦"
                    VisitorPrintState.Done -> "Cetak selesai"
                    VisitorPrintState.Failed -> "Cetakan belum bisa keluar"
                },
                style = typography.titleM,
                color = colors.textPrimary,
            )
            if (message != null) {
                Spacer(Modifier.height(PhotoboothSpacing.xs))
                Text(text = message, style = typography.bodyM, color = colors.textSecondary)
            }
            if (state == VisitorPrintState.Failed) {
                Spacer(Modifier.height(PhotoboothSpacing.xs))
                Text(
                    text = "Fotomu aman tersimpan. Panggil petugas untuk bantuan.",
                    style = typography.bodyM,
                    color = colors.textSecondary,
                )
            }
        }
    }
}

@Composable
private fun DeliveryBlock(
    state: VisitorDeliveryState,
    shareUrl: String?,
    qrContent: (@Composable () -> Unit)?,
) {
    val colors = LocalPhotoboothColors.current
    val typography = LocalPhotoboothTypography.current
    val iconSize = com.example.androw.core.designsystem.PhotoboothSizes.iconAction

    Column {
        Text(text = VisitorStrings.downloadSection, style = typography.label, color = colors.textSecondary)
        Spacer(Modifier.height(PhotoboothSpacing.s))
        when (state) {
            VisitorDeliveryState.Ready -> {
                Box(
                    modifier = Modifier
                        .background(androidx.compose.ui.graphics.Color.White, PhotoboothShapes.medium)
                        .padding(PhotoboothSpacing.l),
                ) {
                    if (qrContent != null) {
                        qrContent()
                    } else {
                        BoothIconView(
                            icon = BoothIcon.QrCode,
                            size = 160.dp,
                            tint = androidx.compose.ui.graphics.Color.Black,
                        )
                    }
                }
                Spacer(Modifier.height(PhotoboothSpacing.s))
                Text(
                    text = "Pindai untuk unduh fotomu.",
                    style = typography.bodyM,
                    color = colors.textPrimary,
                )
                if (shareUrl != null) {
                    Spacer(Modifier.height(PhotoboothSpacing.xs))
                    Text(text = shareUrl, style = typography.caption, color = colors.textSecondary)
                }
            }
            VisitorDeliveryState.WaitingUpload -> {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    BoothIconView(icon = BoothIcon.Cloud, size = iconSize, tint = colors.info)
                    Spacer(Modifier.width(PhotoboothSpacing.m))
                    Text(
                        text = "Link unduh sedang disiapkan.",
                        style = typography.bodyM,
                        color = colors.textPrimary,
                    )
                }
                Spacer(Modifier.height(PhotoboothSpacing.xs))
                Text(
                    text = "QR akan aktif sebentar lagi. Fotomu sudah tersimpan.",
                    style = typography.bodyM,
                    color = colors.textSecondary,
                )
            }
            VisitorDeliveryState.Unavailable -> {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    BoothIconView(icon = BoothIcon.Warning, size = iconSize, tint = colors.warning)
                    Spacer(Modifier.width(PhotoboothSpacing.m))
                    Text(
                        text = "Unduh belum tersedia",
                        style = typography.bodyM,
                        color = colors.textPrimary,
                    )
                }
                Spacer(Modifier.height(PhotoboothSpacing.xs))
                Text(
                    text = "Link unduh akan aktif begitu booth terhubung. Fotomu sudah tersimpan.",
                    style = typography.bodyM,
                    color = colors.textSecondary,
                )
            }
        }
    }
}


