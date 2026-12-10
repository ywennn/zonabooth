package com.example.androw.presentation.operator

import androidx.compose.foundation.background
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
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.androw.core.designsystem.BoothIcon
import com.example.androw.core.designsystem.LocalPhotoboothColors
import com.example.androw.core.designsystem.LocalPhotoboothTypography
import com.example.androw.core.designsystem.OperatorRail
import com.example.androw.core.designsystem.OperatorTopBar
import com.example.androw.core.designsystem.PhotoboothSpacing
import com.example.androw.core.designsystem.RailDestination
import com.example.androw.core.designsystem.SecondaryButton
import com.example.androw.core.designsystem.StatusKind
import com.example.androw.presentation.PhotoboothViewModel

/**
 * The six operator destinations from skill §7.3. Kept in one place so the rail and
 * the routing switch cannot drift apart.
 */
private val railDestinations = listOf(
    RailDestination("dashboard", "Dashboard", BoothIcon.Dashboard),
    RailDestination("devices", "Perangkat", BoothIcon.Camera),
    RailDestination("frames", "Bingkai", BoothIcon.Frames),
    RailDestination("sessions", "Sesi", BoothIcon.Sessions),
    RailDestination("sync", "Sinkron", BoothIcon.Cloud),
    RailDestination("settings", "Pengaturan", BoothIcon.Settings),
)

/**
 * Hosts operator mode: PIN gate first, then the rail shell (skill §7.2, §7.3).
 *
 * Visitor and operator never share a back stack: operator mode is entered only from
 * the hidden long-press on Welcome and left only through "Mulai Visitor Mode".
 */
@Composable
fun OperatorHostScreen(
    viewModel: PhotoboothViewModel,
    operatorViewModel: OperatorViewModel? = null,
    onExitToVisitor: () -> Unit = { viewModel.backToWelcome() },
) {
    if (operatorViewModel == null) {
        OperatorUnavailableScreen(onExit = onExitToVisitor)
        return
    }

    val state by operatorViewModel.state.collectAsStateWithLifecycle()
    if (state.route == OperatorViewModel.Route.PinEntry) {
        OperatorPinScreen(state, operatorViewModel, onExitToVisitor)
        return
    }

    val colors = LocalPhotoboothColors.current

    Column(modifier = Modifier.fillMaxSize().background(colors.background)) {
        OperatorTopBar(
            title = railDestinations.firstOrNull { it.id == state.route.railId }?.label ?: "Dashboard",
            statusLabel = if (state.isReady) "Siap digunakan"
            else "Belum siap: ${state.readiness.count { it.problem != null }} hal perlu diperbaiki",
            statusKind = if (state.isReady) StatusKind.Success else StatusKind.Warning,
            exitLabel = "Mulai Visitor Mode",
            onExit = onExitToVisitor,
        )
        Row(modifier = Modifier.fillMaxSize()) {
            OperatorRail(
                destinations = railDestinations,
                activeId = state.route.railId,
                onSelect = { id -> operatorViewModel.navigate(id.toRoute()) },
                badges = mapOf(
                    "devices" to state.printQueue.size,
                    "sync" to state.uploadQueue.size,
                ),
            )
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(PhotoboothSpacing.operatorScreenMargin),
            ) {
                OperatorNotice(state.notice, operatorViewModel)
                when (state.route) {
                    OperatorViewModel.Route.Dashboard -> OperatorDashboardScreen(state, operatorViewModel, onExitToVisitor)
                    OperatorViewModel.Route.Devices -> OperatorDevicesScreen(state, operatorViewModel)
                    OperatorViewModel.Route.Frames -> OperatorFramesScreen(state)
                    OperatorViewModel.Route.Sessions -> OperatorSessionsScreen(state)
                    OperatorViewModel.Route.Sync -> OperatorSyncScreen(state, operatorViewModel)
                    OperatorViewModel.Route.Settings -> OperatorSettingsScreen(state)
                    OperatorViewModel.Route.PinEntry -> Unit
                }
            }
        }
    }
}

/** Maps a rail id onto its route so the rail stays free of route knowledge. */
private val OperatorViewModel.Route.railId: String
    get() = when (this) {
        OperatorViewModel.Route.Devices -> "devices"
        OperatorViewModel.Route.Frames -> "frames"
        OperatorViewModel.Route.Sessions -> "sessions"
        OperatorViewModel.Route.Sync -> "sync"
        OperatorViewModel.Route.Settings -> "settings"
        else -> "dashboard"
    }

private fun String.toRoute(): OperatorViewModel.Route = when (this) {
    "devices" -> OperatorViewModel.Route.Devices
    "frames" -> OperatorViewModel.Route.Frames
    "sessions" -> OperatorViewModel.Route.Sessions
    "sync" -> OperatorViewModel.Route.Sync
    "settings" -> OperatorViewModel.Route.Settings
    else -> OperatorViewModel.Route.Dashboard
}

@Composable
private fun OperatorNotice(notice: String?, operatorViewModel: OperatorViewModel) {
    if (notice == null) return
    val colors = LocalPhotoboothColors.current
    val typography = LocalPhotoboothTypography.current

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = PhotoboothSpacing.l),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(text = notice, style = typography.bodyM, color = colors.textPrimary)
        Spacer(Modifier.width(PhotoboothSpacing.m))
        SecondaryButton(
            text = "Tutup",
            onClick = operatorViewModel::clearNotice,
            modifier = Modifier.width(140.dp),
        )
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
