package com.example.androw.presentation.operator

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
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
import com.example.androw.core.designsystem.PhotoboothSizes
import com.example.androw.core.designsystem.PhotoboothSpacing
import com.example.androw.core.designsystem.PrimaryButton
import com.example.androw.core.designsystem.SecondaryButton
import com.example.androw.core.designsystem.StatusKind
import com.example.androw.core.designsystem.TertiaryTextButton

/** A numeric keypad key: large target, unmistakable label (skill §5.1 rule 5). */
@Composable
private fun PinKey(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    SecondaryButton(text = label, onClick = onClick, modifier = modifier.width(120.dp))
}

/**
 * Operator PIN entry (FR-003, FR-212, FR-213, skill §7.2).
 *
 * The screen shows only dots, never the digits, and reports the remaining attempts
 * instead of a generic failure. Lockout is stated plainly because the operator needs
 * to know waiting is required.
 */
@Composable
fun OperatorPinScreen(
    state: OperatorViewModel.UiState,
    operatorViewModel: OperatorViewModel,
    onExit: () -> Unit,
) {
    val colors = LocalPhotoboothColors.current
    val typography = LocalPhotoboothTypography.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .padding(PhotoboothSpacing.operatorScreenMargin),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        BoothIconView(
            icon = BoothIcon.Lock,
            size = PhotoboothSizes.iconStatus,
            tint = colors.textSecondary,
        )
        Spacer(Modifier.height(PhotoboothSpacing.l))
        Text(text = "Mode Operator", style = typography.displayL, color = colors.textPrimary)
        Spacer(Modifier.height(PhotoboothSpacing.s))
        Text(
            text = "Masukkan PIN operator.",
            style = typography.bodyM,
            color = colors.textSecondary,
        )
        Spacer(Modifier.height(PhotoboothSpacing.xxl))

        // Dots only: the entered digits are never rendered.
        Row(horizontalArrangement = Arrangement.spacedBy(PhotoboothSpacing.m)) {
            repeat(OperatorViewModel.PIN_LENGTH) { index ->
                val filled = index < state.pinLength
                Box(
                    modifier = Modifier
                        .size(20.dp)
                        .background(
                            color = if (filled) colors.accent else colors.surfaceRaised,
                            shape = CircleShape,
                        )
                        .border(1.dp, colors.border, CircleShape),
                )
            }
        }

        if (state.pinError != null) {
            Spacer(Modifier.height(PhotoboothSpacing.l))
            InlineBanner(
                message = state.pinError,
                kind = if (state.lockedOut) StatusKind.Error else StatusKind.Warning,
                modifier = Modifier.width(520.dp),
            )
        }

        Spacer(Modifier.height(PhotoboothSpacing.xxl))

        // 3x4 keypad: Android's dialer order, digits only.
        val rows = listOf(listOf("1", "2", "3"), listOf("4", "5", "6"), listOf("7", "8", "9"))
        rows.forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(PhotoboothSpacing.m)) {
                row.forEach { digit ->
                    PinKey(
                        label = digit,
                        onClick = { operatorViewModel.enterPinDigit(digit.toInt()) },
                    )
                }
            }
            Spacer(Modifier.height(PhotoboothSpacing.m))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(PhotoboothSpacing.m)) {
            PinKey(label = "Hapus", onClick = { operatorViewModel.clearPin() })
            PinKey(label = "0", onClick = { operatorViewModel.enterPinDigit(0) })
            Spacer(Modifier.width(120.dp))
        }

        Spacer(Modifier.height(PhotoboothSpacing.xl))
        TertiaryTextButton(text = "Kembali ke Visitor", onClick = onExit)
    }
}
