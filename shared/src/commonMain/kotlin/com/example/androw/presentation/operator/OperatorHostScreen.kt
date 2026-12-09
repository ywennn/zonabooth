package com.example.androw.presentation.operator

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
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.androw.core.designsystem.BoothIcon
import com.example.androw.core.designsystem.BoothIconView
import com.example.androw.core.designsystem.InlineBanner
import com.example.androw.core.designsystem.LocalPhotoboothColors
import com.example.androw.core.designsystem.LocalPhotoboothTypography
import com.example.androw.core.designsystem.OperatorTopBar
import com.example.androw.core.designsystem.PhotoboothShapes
import com.example.androw.core.designsystem.PhotoboothSizes
import com.example.androw.core.designsystem.PhotoboothSpacing
import com.example.androw.core.designsystem.PrimaryButton
import com.example.androw.core.designsystem.SecondaryButton
import com.example.androw.core.designsystem.StatusChip
import com.example.androw.core.designsystem.StatusKind
import com.example.androw.core.designsystem.TertiaryTextButton
import com.example.androw.presentation.PhotoboothViewModel
/**
 * Hosts operator mode: PIN gate first, dashboard after (skill §7.2).
 *
 * The operator surface is reached only from the hidden long-press on Welcome, so a
 * visitor can never arrive here by navigating.
 */
@Composable
fun OperatorHostScreen(
    viewModel: PhotoboothViewModel,
    operatorViewModel: OperatorViewModel? = null,
    onExitToVisitor: () -> Unit = { viewModel.backToWelcome() },
) {
    if (operatorViewModel == null) {
        // Operator state is not wired yet in this build; the screen still offers a
        // way out instead of becoming a dead end (skill §5.1 rule 4).
        OperatorUnavailableScreen(onExit = onExitToVisitor)
        return
    }

    val state by operatorViewModel.state.collectAsStateWithLifecycle()
    when (state.route) {
        OperatorViewModel.Route.PinEntry -> OperatorPinScreen(state, operatorViewModel, onExitToVisitor)
        OperatorViewModel.Route.Dashboard -> OperatorDashboardScreen(state, operatorViewModel, onExitToVisitor)
        else -> OperatorPlaceholderScreen(state, operatorViewModel, onExitToVisitor)
    }
}

@Composable
private fun OperatorUnavailableScreen(onExit: () -> Unit) {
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
        Text(text = "Mode Operator", style = typography.displayL, color = colors.textPrimary)
        Spacer(Modifier.height(PhotoboothSpacing.m))
        Text(
            text = "Mode operator belum tersambung pada build ini.",
            style = typography.bodyM,
            color = colors.textSecondary,
        )
        Spacer(Modifier.height(PhotoboothSpacing.xxl))
        SecondaryButton(text = "Mulai Visitor Mode", onClick = onExit, modifier = Modifier.width(360.dp))
    }
}

@Composable
private fun OperatorPlaceholderScreen(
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
    ) {
        OperatorTopBar(
            title = "Perangkat",
            statusLabel = if (state.isReady) "Siap digunakan" else "Belum siap",
            statusKind = if (state.isReady) StatusKind.Success else StatusKind.Warning,
            exitLabel = "Mulai Visitor Mode",
            onExit = onExit,
        )
        Spacer(Modifier.height(PhotoboothSpacing.xxl))
        Text(
            text = "Layar ini menyusul di tahap berikutnya.",
            style = typography.bodyM,
            color = colors.textSecondary,
        )
        Spacer(Modifier.height(PhotoboothSpacing.xl))
        TertiaryTextButton(text = "Kembali ke Dashboard", onClick = { operatorViewModel.navigate(OperatorViewModel.Route.Dashboard) })
    }
}
