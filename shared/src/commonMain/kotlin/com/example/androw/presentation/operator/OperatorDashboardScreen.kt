package com.example.androw.presentation.operator

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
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
/**
 * Operator dashboard (FR-010, FR-011, FR-018, skill Â§8 Operator Dashboard).
 *
 * One screen answers two questions an operator actually asks: "is the booth ready?"
 * and "what needs fixing?". Status is always icon + label, never colour alone.
 */
@Composable
fun OperatorDashboardScreen(
    state: OperatorViewModel.UiState,
    operatorViewModel: OperatorViewModel,
    onExitToVisitor: () -> Unit,
) {
    val colors = LocalPhotoboothColors.current
    val typography = LocalPhotoboothTypography.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background),
    ) {
        OperatorTopBar(
            title = "Dashboard",
            statusLabel = if (state.isReady) "Siap digunakan"
            else "Belum siap: ${state.readiness.count { it.problem != null }} hal perlu diperbaiki",
            statusKind = if (state.isReady) StatusKind.Success else StatusKind.Warning,
            exitLabel = "Mulai Visitor Mode",
            onExit = onExitToVisitor,
        )

        Column(modifier = Modifier.padding(PhotoboothSpacing.operatorScreenMargin)) {
            // Status row: one chip per subsystem so a fault is visible at a glance.
            Row(horizontalArrangement = Arrangement.spacedBy(PhotoboothSpacing.m)) {
                StatusChip(
                    label = "Kamera â€¢ ${if (state.readiness.first { it.id == "camera" }.problem == null) "Tersambung" else "Tidak terdeteksi"}",
                    kind = if (state.readiness.first { it.id == "camera" }.problem == null) StatusKind.Success else StatusKind.Error,
                )
                StatusChip(
                    label = "Printer â€¢ ${if (state.readiness.first { it.id == "printer" }.problem == null) "Siap" else "Tidak merespons"}",
                    kind = if (state.readiness.first { it.id == "printer" }.problem == null) StatusKind.Success else StatusKind.Error,
                )
                StatusChip(
                    label = "Antrean cetak â€¢ ${state.pendingPrintJobs}",
                    kind = if (state.pendingPrintJobs == 0) StatusKind.Success else StatusKind.Warning,
                )
                StatusChip(
                    label = "Antrean upload â€¢ ${state.pendingUploads}",
                    kind = if (state.pendingUploads == 0) StatusKind.Success else StatusKind.Info,
                )
            }

            Spacer(Modifier.height(PhotoboothSpacing.xxl))

            // Readiness checklist: each failing row carries the fix and the screen.
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(colors.surfaceRaised, PhotoboothShapes.large)
                    .border(1.dp, colors.border, PhotoboothShapes.large)
                    .padding(PhotoboothSpacing.xl),
            ) {
                Text(
                    text = "Pemeriksaan kesiapan",
                    style = typography.titleL,
                    color = colors.textPrimary,
                )
                Spacer(Modifier.height(PhotoboothSpacing.l))
                state.readiness.forEach { item ->
                    ReadinessRow(item = item, onFix = { item.fixRoute?.let(operatorViewModel::navigate) })
                    Spacer(Modifier.height(PhotoboothSpacing.m))
                }
            }

            Spacer(Modifier.height(PhotoboothSpacing.xxl))

            PrimaryButton(
                text = "Mulai Visitor Mode",
                onClick = onExitToVisitor,
                enabled = !state.busy,
                modifier = Modifier.width(360.dp),
            )
            Spacer(Modifier.height(PhotoboothSpacing.m))
            Row(horizontalArrangement = Arrangement.spacedBy(PhotoboothSpacing.m)) {
                SecondaryButton(
                    text = "Perangkat",
                    onClick = { operatorViewModel.navigate(OperatorViewModel.Route.Devices) },
                    modifier = Modifier.width(240.dp),
                )
                SecondaryButton(
                    text = "Riwayat sesi",
                    onClick = { operatorViewModel.navigate(OperatorViewModel.Route.Sessions) },
                    modifier = Modifier.width(240.dp),
                )
                SecondaryButton(
                    text = "Segarkan",
                    onClick = operatorViewModel::loadDashboard,
                    modifier = Modifier.width(240.dp),
                )
            }
        }
    }
}

@Composable
private fun ReadinessRow(item: OperatorViewModel.ReadinessItem, onFix: () -> Unit) {
    val colors = LocalPhotoboothColors.current
    val typography = LocalPhotoboothTypography.current
    val ok = item.problem == null

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        BoothIconView(
            icon = if (ok) BoothIcon.Check else BoothIcon.Warning,
            size = PhotoboothSizes.iconAction,
            tint = if (ok) colors.success else colors.warning,
        )
        Spacer(Modifier.width(PhotoboothSpacing.m))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = item.label, style = typography.titleM, color = colors.textPrimary)
            if (!ok) {
                Spacer(Modifier.height(PhotoboothSpacing.xs))
                Text(text = item.problem!!, style = typography.bodyM, color = colors.textSecondary)
            }
        }
        if (!ok) {
            Spacer(Modifier.width(PhotoboothSpacing.m))
            SecondaryButton(text = "Perbaiki", onClick = onFix, modifier = Modifier.width(160.dp))
        }
    }
}
