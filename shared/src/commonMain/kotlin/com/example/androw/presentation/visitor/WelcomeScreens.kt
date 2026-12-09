package com.example.androw.presentation.visitor

import com.example.androw.core.i18n.VisitorStrings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import com.example.androw.core.designsystem.LocalPhotoboothColors
import com.example.androw.core.designsystem.LocalPhotoboothTypography
import com.example.androw.core.designsystem.PhotoboothShapes
import com.example.androw.core.designsystem.PhotoboothSpacing
import com.example.androw.core.designsystem.OperatorEntryTarget
import com.example.androw.core.designsystem.PrimaryButton
import com.example.androw.core.designsystem.SecondaryButton
import com.example.androw.core.designsystem.TertiaryTextButton

/**
 * Welcome screen (FR-001, skill Â§8).
 *
 * One primary action, a quiet event line above it, and the operator entry kept as
 * a hidden long-press target instead of a visible button: a visitor must not be
 * able to wander into Operator Mode, and the entrance must not advertise itself.
 */
@Composable
fun WelcomeScreen(
    eventName: String?,
    onStart: () -> Unit,
    onOperatorLongPress: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalPhotoboothColors.current
    val typography = LocalPhotoboothTypography.current

    Box(modifier = modifier.fillMaxSize().background(colors.background)) {
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .padding(PhotoboothSpacing.visitorScreenMargin),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            if (eventName != null) {
                Text(text = eventName, style = typography.titleL, color = colors.textSecondary)
                Spacer(Modifier.height(PhotoboothSpacing.l))
            }
            Text(text = VisitorStrings.welcomeTitle, style = typography.displayXL, color = colors.textPrimary)
            Spacer(Modifier.height(PhotoboothSpacing.m))
            Text(
                text = VisitorStrings.welcomeSubtitle,
                style = typography.bodyL,
                color = colors.textSecondary,
            )
            Spacer(Modifier.height(PhotoboothSpacing.huge))
            PrimaryButton(
                text = VisitorStrings.startButton,
                onClick = onStart,
                modifier = Modifier.width(360.dp),
            )
        }

        // Operator entry: long-press 3 s in the bottom-right corner (skill Â§7.2).
        // Deliberately unlabelled so visitors do not discover it by reading.
        OperatorEntryTarget(
            onLongPress = onOperatorLongPress,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(PhotoboothSpacing.xl),
        )
    }
}

/**
 * Consent screen (FR-240, FR-241, addendum Â§3.5).
 *
 * States what is stored, why, and for how long, then offers an explicit accept and
 * a way back. Declining is a real option, not a dead end.
 */
@Composable
fun ConsentScreen(
    retentionDays: Int,
    onAccept: () -> Unit,
    onDecline: () -> Unit,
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
        verticalArrangement = Arrangement.Center,
    ) {
        Text(text = VisitorStrings.consentTitle, style = typography.displayL, color = colors.textPrimary)
        Spacer(Modifier.height(PhotoboothSpacing.xl))

        Column(
            modifier = Modifier
                .width(720.dp)
                .background(colors.surfaceRaised, PhotoboothShapes.large)
                .padding(PhotoboothSpacing.xxl),
        ) {
            Text(
                text = "Foto kamu disimpan sementara di booth ini agar bisa diunduh " +
                    "lewat QR. File dihapus otomatis setelah $retentionDays hari.",
                style = typography.bodyL,
                color = colors.textPrimary,
            )
            Spacer(Modifier.height(PhotoboothSpacing.l))
            Text(
                text = "Kami tidak meminta nama, nomor telepon, atau akun.",
                style = typography.bodyM,
                color = colors.textSecondary,
            )
        }

        Spacer(Modifier.height(PhotoboothSpacing.xxl))
        PrimaryButton(
            text = VisitorStrings.consentAccept,
            onClick = onAccept,
            modifier = Modifier.width(360.dp),
        )
        Spacer(Modifier.height(PhotoboothSpacing.m))
        TertiaryTextButton(text = VisitorStrings.back, onClick = onDecline)
    }
}
