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
import com.example.androw.core.designsystem.EmptyState
import com.example.androw.core.designsystem.LocalPhotoboothColors
import com.example.androw.core.designsystem.LocalPhotoboothTypography
import com.example.androw.core.designsystem.PhotoboothShapes
import com.example.androw.core.designsystem.PhotoboothSizes
import com.example.androw.core.designsystem.PhotoboothSpacing
import com.example.androw.core.designsystem.PrimaryButton
import com.example.androw.core.designsystem.SecondaryButton
import com.example.androw.core.designsystem.StatusKind
import com.example.androw.core.designsystem.StatusChip

/**
 * Perangkat destination: camera, printer and the print queue (FR-012, FR-020..FR-035).
 *
 * Actions that touch hardware are only offered here, never on a visitor screen, and
 * each one states its result in plain text instead of a silent no-op.
 */
@Composable
fun OperatorDevicesScreen(
    state: OperatorViewModel.UiState,
    operatorViewModel: OperatorViewModel,
) {
    val colors = LocalPhotoboothColors.current
    val typography = LocalPhotoboothTypography.current

    Column(modifier = Modifier.fillMaxSize()) {
        SectionCard(title = "Kamera & printer") {
            Row(horizontalArrangement = Arrangement.spacedBy(PhotoboothSpacing.m)) {
                StatusChip(
                    label = if (state.readiness.first { it.id == "camera" }.problem == null) "Kamera tersambung" else "Kamera tidak terdeteksi",
                    kind = if (state.readiness.first { it.id == "camera" }.problem == null) StatusKind.Success else StatusKind.Error,
                )
                StatusChip(
                    label = if (state.readiness.first { it.id == "printer" }.problem == null) "Printer siap" else "Printer tidak merespons",
                    kind = if (state.readiness.first { it.id == "printer" }.problem == null) StatusKind.Success else StatusKind.Error,
                )
            }
            Spacer(Modifier.height(PhotoboothSpacing.l))
            Row(horizontalArrangement = Arrangement.spacedBy(PhotoboothSpacing.m)) {
                SecondaryButton(
                    text = "Cetak halaman uji",
                    onClick = operatorViewModel::runTestPrint,
                    enabled = !state.busy,
                    modifier = Modifier.width(280.dp),
                )
                SecondaryButton(
                    text = "Proses antrean cetak",
                    onClick = operatorViewModel::drainPrintsNow,
                    enabled = !state.busy,
                    modifier = Modifier.width(280.dp),
                )
            }
        }

        Spacer(Modifier.height(PhotoboothSpacing.xl))
        Text(text = "Antrean cetak", style = typography.titleL, color = colors.textPrimary)
        Spacer(Modifier.height(PhotoboothSpacing.m))

        if (state.printQueue.isEmpty()) {
            EmptyState(
                icon = BoothIcon.Check,
                title = "Antrean cetak kosong",
                message = "Semua pekerjaan cetak sudah diproses.",
            )
        } else {
            state.printQueue.forEach { row ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = PhotoboothSpacing.s),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    BoothIconView(icon = BoothIcon.Printer, size = PhotoboothSizes.iconAction, tint = colors.textSecondary)
                    Spacer(Modifier.width(PhotoboothSpacing.m))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = row.statusLabel, style = typography.titleM, color = colors.textPrimary)
                        Text(
                            text = "Sesi ${row.sessionId} • ${row.retries} percobaan" + (row.error?.let { " • $it" } ?: ""),
                            style = typography.caption,
                            color = colors.textSecondary,
                        )
                    }
                }
            }
        }
    }
}

/**
 * Bingkai destination (FR-013, FR-040..FR-049).
 *
 * The Canvas Editor is a separate full-screen surface and is not built yet, so this
 * screen states that plainly rather than offering a button that does nothing.
 */
@Composable
fun OperatorFramesScreen(state: OperatorViewModel.UiState) {
    val colors = LocalPhotoboothColors.current
    val typography = LocalPhotoboothTypography.current

    Column(modifier = Modifier.fillMaxSize()) {
        SectionCard(title = "Bingkai aktif") {
            Text(
                text = "Bingkai yang dipakai Visitor Mode saat ini.",
                style = typography.bodyM,
                color = colors.textSecondary,
            )
            Spacer(Modifier.height(PhotoboothSpacing.m))
            StatusChip(label = "Satu bingkai aktif", kind = StatusKind.Info)
        }
        Spacer(Modifier.height(PhotoboothSpacing.xl))
        EmptyState(
            icon = BoothIcon.Frames,
            title = "Editor bingkai menyusul",
            message = "Impor bingkai dan editor kanvas belum tersedia pada build ini.",
        )
    }
}

/**
 * Sesi destination: history with print and upload state per row (FR-016, FR-140..FR-145).
 *
 * Print and upload are separate columns because they are independent: a failed print
 * does not mean the upload failed (SRS §3.3).
 */
@Composable
fun OperatorSessionsScreen(state: OperatorViewModel.UiState) {
    val colors = LocalPhotoboothColors.current
    val typography = LocalPhotoboothTypography.current

    Column(modifier = Modifier.fillMaxSize()) {
        Text(text = "Riwayat sesi", style = typography.titleL, color = colors.textPrimary)
        Spacer(Modifier.height(PhotoboothSpacing.m))

        if (state.sessions.isEmpty()) {
            EmptyState(
                icon = BoothIcon.Sessions,
                title = "Belum ada sesi",
                message = "Sesi pengunjung akan muncul di sini setelah sesi pertama selesai.",
            )
        } else {
            state.sessions.forEach { row ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = PhotoboothSpacing.s),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = row.id.take(8),
                        style = typography.numeric,
                        color = colors.textPrimary,
                        modifier = Modifier.width(120.dp),
                    )
                    Spacer(Modifier.width(PhotoboothSpacing.m))
                    StatusChip(label = row.statusLabel, kind = StatusKind.Info)
                    Spacer(Modifier.width(PhotoboothSpacing.s))
                    StatusChip(label = "Unduh: ${row.uploadLabel}", kind = StatusKind.Info)
                }
            }
        }
    }
}

/**
 * Sinkron destination: cloud/upload outbox (FR-017, FR-150..FR-157).
 *
 * Offline is stated as waiting, never as failure: the booth stays usable and the
 * outbox keeps its jobs for the next opportunity (SRS §10.1).
 */
@Composable
fun OperatorSyncScreen(
    state: OperatorViewModel.UiState,
    operatorViewModel: OperatorViewModel,
) {
    val colors = LocalPhotoboothColors.current
    val typography = LocalPhotoboothTypography.current

    Column(modifier = Modifier.fillMaxSize()) {
        SectionCard(title = "Antrean unggah") {
            Row(horizontalArrangement = Arrangement.spacedBy(PhotoboothSpacing.m)) {
                StatusChip(
                    label = "${state.uploadQueue.size} file menunggu",
                    kind = if (state.uploadQueue.isEmpty()) StatusKind.Success else StatusKind.Info,
                )
            }
            Spacer(Modifier.height(PhotoboothSpacing.l))
            SecondaryButton(
                text = "Coba unggah sekarang",
                onClick = operatorViewModel::drainUploadsNow,
                enabled = !state.busy && state.uploadQueue.isNotEmpty(),
                modifier = Modifier.width(300.dp),
            )
        }

        Spacer(Modifier.height(PhotoboothSpacing.xl))
        if (state.uploadQueue.isEmpty()) {
            EmptyState(
                icon = BoothIcon.Cloud,
                title = "Semua file sudah terunggah",
                message = "Tidak ada file yang menunggu diunggah.",
            )
        } else {
            state.uploadQueue.forEach { row ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = PhotoboothSpacing.s),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    BoothIconView(icon = BoothIcon.Cloud, size = PhotoboothSizes.iconAction, tint = colors.textSecondary)
                    Spacer(Modifier.width(PhotoboothSpacing.m))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = row.assetTypeLabel, style = typography.titleM, color = colors.textPrimary)
                        Text(
                            text = "${row.statusLabel} • ${row.attempts} percobaan" + (row.lastError?.let { " • $it" } ?: ""),
                            style = typography.caption,
                            color = colors.textSecondary,
                        )
                    }
                }
            }
        }
    }
}

/**
 * Pengaturan destination (FR-015, FR-070..FR-080, addendum FR-261).
 *
 * Read-only summary of the persisted booth settings plus the app version: values are
 * shown with their unit so the operator can confirm what the booth will actually do
 * (skill §5.2). Editing lands here next; it is not faked as working now.
 */
@Composable
fun OperatorSettingsScreen(state: OperatorViewModel.UiState) {
    val colors = LocalPhotoboothColors.current
    val typography = LocalPhotoboothTypography.current
    val settings = state.settings

    Column(modifier = Modifier.fillMaxSize()) {
        SectionCard(title = "Pengaturan sesi") {
            SettingRow("Jumlah foto per sesi", "${settings.photoCount}")
            SettingRow("Countdown", "${settings.countdownSeconds} detik")
            SettingRow("Salinan cetak", "${settings.printCopies}")
            SettingRow("Ukuran kertas", settings.paperSize.name)
            SettingRow("Retensi file lokal", "${settings.retentionDays} hari")
            SettingRow("Maksimal ulangi foto", "${settings.maxRetakes}")
            SettingRow("Mode kamera", settings.cameraMode.name)
            SettingRow("Mode printer", settings.printerMode.name)
        }
        Spacer(Modifier.height(PhotoboothSpacing.xl))
        SectionCard(title = "Keamanan") {
            SettingRow(
                "PIN operator",
                if (settings.pinHash.isNullOrBlank()) "Belum diatur" else "Terpasang (hash)",
            )
            Spacer(Modifier.height(PhotoboothSpacing.s))
            Text(
                text = "PIN disimpan sebagai hash, tidak pernah sebagai teks biasa.",
                style = typography.caption,
                color = colors.textSecondary,
            )
        }
        Spacer(Modifier.height(PhotoboothSpacing.xl))
        SectionCard(title = "Versi") {
            SettingRow("Booth", settings.boothId)
            SettingRow("Aplikasi", "belum disuntik dari BuildConfig")
        }
    }
}

@Composable
private fun SettingRow(label: String, value: String) {
    val colors = LocalPhotoboothColors.current
    val typography = LocalPhotoboothTypography.current

    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = PhotoboothSpacing.xs),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(text = label, style = typography.bodyM, color = colors.textSecondary)
        Text(text = value, style = typography.bodyM, color = colors.textPrimary)
    }
}

/** Shared bordered panel so operator sections share one visual language. */
@Composable
private fun SectionCard(title: String, content: @Composable () -> Unit) {
    val colors = LocalPhotoboothColors.current
    val typography = LocalPhotoboothTypography.current

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(colors.surfaceRaised, PhotoboothShapes.large)
            .border(1.dp, colors.border, PhotoboothShapes.large)
            .padding(PhotoboothSpacing.xl),
    ) {
        Text(text = title, style = typography.titleM, color = colors.textPrimary)
        Spacer(Modifier.height(PhotoboothSpacing.m))
        content()
    }
}
