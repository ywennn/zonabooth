package com.example.androw.presentation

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.androw.core.designsystem.InlineBanner
import com.example.androw.core.designsystem.LocalPhotoboothColors
import com.example.androw.core.designsystem.PhotoboothShapes
import com.example.androw.core.designsystem.PhotoboothSpacing
import com.example.androw.core.designsystem.PrimaryButton
import com.example.androw.core.designsystem.ProgressDots
import com.example.androw.core.designsystem.SecondaryButton
import com.example.androw.core.designsystem.StatusKind
import com.example.androw.core.designsystem.TertiaryTextButton

/**
 * Visitor + operator screens wired to [PhotoboothViewModel].
 *
 * Layout and copy follow SKILL-ui-modern-photobooth §7.1 and §8: one primary
 * action per screen, progress always visible, every state reachable and every
 * error carrying a next step. Colours and spacing come from the design tokens.
 */
@Composable
fun PhotoboothScreen(viewModel: PhotoboothViewModel) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val colors = LocalPhotoboothColors.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background),
    ) {
        when (state.route) {
            PhotoboothViewModel.Route.Welcome -> WelcomeScreen(state, viewModel)
            PhotoboothViewModel.Route.Operator -> OperatorScreen(state, viewModel)
            PhotoboothViewModel.Route.FrameSelect -> FrameSelectScreen(state, viewModel)
            PhotoboothViewModel.Route.Capture -> CaptureScreen(state, viewModel)
            PhotoboothViewModel.Route.Review -> ReviewScreen(state, viewModel)
            PhotoboothViewModel.Route.Rendering -> RenderingScreen(state)
            PhotoboothViewModel.Route.Result -> ResultScreen(state, viewModel)
        }
    }
}

@Composable
private fun ScreenColumn(content: @Composable () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(PhotoboothSpacing.visitorScreenMargin),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        content()
    }
}

@Composable
private fun Heading(text: String) {
    val colors = LocalPhotoboothColors.current
    Text(text = text, color = colors.textPrimary, fontSize = 40.sp, fontWeight = FontWeight.Bold)
}

@Composable
private fun Body(text: String) {
    val colors = LocalPhotoboothColors.current
    Text(text = text, color = colors.textSecondary, fontSize = 20.sp)
}

@Composable
private fun ErrorBanner(message: String?) {
    if (!message.isNullOrBlank()) {
        Spacer(Modifier.height(PhotoboothSpacing.l))
        InlineBanner(message = message, kind = StatusKind.Error, modifier = Modifier.fillMaxWidth())
    }
}

@Composable
private fun WelcomeScreen(
    state: PhotoboothViewModel.UiState,
    viewModel: PhotoboothViewModel,
) {
    ScreenColumn {
        Heading("Siap difoto?")
        Spacer(Modifier.height(PhotoboothSpacing.s))
        Body("Sentuh layar untuk mulai.")
        Spacer(Modifier.height(PhotoboothSpacing.xxxl))

        PrimaryButton(
            text = "Mulai",
            onClick = { viewModel.openFrameSelect() },
            modifier = Modifier.width(320.dp),
        )
        Spacer(Modifier.height(PhotoboothSpacing.l))
        SecondaryButton(
            text = "Mode Operator",
            onClick = { viewModel.openOperator() },
            modifier = Modifier.width(320.dp),
        )
        ErrorBanner(state.error)
    }
}

@Composable
private fun FrameSelectScreen(
    state: PhotoboothViewModel.UiState,
    viewModel: PhotoboothViewModel,
) {
    ScreenColumn {
        Heading("Pilih bingkai")
        Spacer(Modifier.height(PhotoboothSpacing.s))
        Body("Satu bingkai tersedia untuk booth ini.")
        Spacer(Modifier.height(PhotoboothSpacing.xxl))

        // Single active frame (FR-090). The card shows the real aspect ratio so the
        // visitor knows what the result will look like.
        Row(
            modifier = Modifier
                .background(LocalPhotoboothColors.current.surfaceRaised, PhotoboothShapes.large)
                .padding(PhotoboothSpacing.xl),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .width(120.dp)
                    .height(180.dp)
                    .background(LocalPhotoboothColors.current.surface, PhotoboothShapes.medium),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "2:3",
                    color = LocalPhotoboothColors.current.textSecondary,
                    fontSize = 15.sp,
                )
            }
            Spacer(Modifier.width(PhotoboothSpacing.xl))
            Column {
                Text(
                    text = "Bingkai standar",
                    color = LocalPhotoboothColors.current.textPrimary,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                )
                Spacer(Modifier.height(PhotoboothSpacing.xs))
                Text(
                    text = "${state.photoCount} foto per sesi",
                    color = LocalPhotoboothColors.current.textSecondary,
                    fontSize = 17.sp,
                )
            }
        }

        Spacer(Modifier.height(PhotoboothSpacing.xxl))
        PrimaryButton(
            text = "Pakai bingkai ini",
            onClick = {
                viewModel.confirmFrame("frame-default")
                viewModel.startSession(boothId = "booth-01")
            },
            enabled = !state.busy,
            modifier = Modifier.width(320.dp),
        )
        Spacer(Modifier.height(PhotoboothSpacing.m))
        TertiaryTextButton(text = "Kembali", onClick = { viewModel.backToWelcome() })
        ErrorBanner(state.error)
    }
}

@Composable
private fun CaptureScreen(
    state: PhotoboothViewModel.UiState,
    viewModel: PhotoboothViewModel,
) {
    ScreenColumn {
        ProgressDots(total = state.photoCount, filled = state.capturedCount)
        Spacer(Modifier.height(PhotoboothSpacing.xxl))
        Heading("Foto ${state.capturedCount + 1} dari ${state.photoCount}")
        Spacer(Modifier.height(PhotoboothSpacing.s))
        Body("Lihat ke kamera dan atur posisi.")
        Spacer(Modifier.height(PhotoboothSpacing.xxl))

        if (state.busy) {
            CircularProgressIndicator(color = LocalPhotoboothColors.current.accent)
        } else {
            PrimaryButton(
                text = "Ambil foto",
                onClick = { viewModel.captureNextShot() },
                modifier = Modifier.width(320.dp),
            )
        }
        Spacer(Modifier.height(PhotoboothSpacing.l))
        TertiaryTextButton(text = "Batalkan sesi", onClick = { viewModel.finishSession() })
        ErrorBanner(state.error)
    }
}
@Composable
private fun ReviewScreen(
    state: PhotoboothViewModel.UiState,
    viewModel: PhotoboothViewModel,
) {
    ScreenColumn {
        Heading("Cek hasilmu")
        Spacer(Modifier.height(PhotoboothSpacing.s))
        Body("Sentuh foto untuk mengulang yang itu saja.")
        Spacer(Modifier.height(PhotoboothSpacing.xxl))

        Row(horizontalArrangement = Arrangement.spacedBy(PhotoboothSpacing.m)) {
            state.capturedPaths.forEachIndexed { index, _ ->
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .width(96.dp)
                            .height(128.dp)
                            .background(
                                LocalPhotoboothColors.current.surfaceRaised,
                                PhotoboothShapes.medium,
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "${index + 1}",
                            color = LocalPhotoboothColors.current.textSecondary,
                            fontSize = 22.sp,
                        )
                    }
                    Spacer(Modifier.height(PhotoboothSpacing.xs))
                    TertiaryTextButton(
                        text = "Ulangi",
                        onClick = { viewModel.retakeShot(index) },
                    )
                }
            }
        }

        Spacer(Modifier.height(PhotoboothSpacing.xxl))
        PrimaryButton(
            text = "Lihat hasil akhir",
            onClick = { viewModel.renderResult() },
            enabled = !state.busy,
            modifier = Modifier.width(320.dp),
        )
        ErrorBanner(state.error)
    }
}

@Composable
private fun RenderingScreen(state: PhotoboothViewModel.UiState) {
    ScreenColumn {
        CircularProgressIndicator(color = LocalPhotoboothColors.current.accent)
        Spacer(Modifier.height(PhotoboothSpacing.xl))
        Heading("Menyusun fotomu…")
        Spacer(Modifier.height(PhotoboothSpacing.s))
        Body("Menyiapkan hasil cetak. Mohon tunggu.")
        ErrorBanner(state.error)
    }
}
@Composable
private fun ResultScreen(
    state: PhotoboothViewModel.UiState,
    viewModel: PhotoboothViewModel,
) {
    ScreenColumn {
        Heading("Fotomu sudah jadi.")
        Spacer(Modifier.height(PhotoboothSpacing.s))
        Body("Simpan hasilmu atau minta cetak ke petugas.")
        Spacer(Modifier.height(PhotoboothSpacing.xxl))

        Box(
            modifier = Modifier
                .width(220.dp)
                .height(330.dp)
                .background(LocalPhotoboothColors.current.surfaceRaised, PhotoboothShapes.large),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = "Hasil akhir",
                color = LocalPhotoboothColors.current.textSecondary,
                fontSize = 17.sp,
            )
        }

        Spacer(Modifier.height(PhotoboothSpacing.xxl))
        when (val ps = state.printStatus) {
            PhotoboothViewModel.PrintStatus.Idle -> Unit
            PhotoboothViewModel.PrintStatus.Printing -> {
                CircularProgressIndicator(color = LocalPhotoboothColors.current.accent)
                Spacer(Modifier.height(PhotoboothSpacing.m))
                Body("Mencetak ${state.printCopies} salinan…")
            }
            PhotoboothViewModel.PrintStatus.Done -> {
                InlineBanner(
                    message = "Cetak selesai. Ambil hasil di petugas.",
                    kind = StatusKind.Success,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            is PhotoboothViewModel.PrintStatus.Failed -> {
                InlineBanner(
                    message = "Cetak gagal: ${ps.message}. Hasil digital tetap tersimpan.",
                    kind = StatusKind.Error,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
        Spacer(Modifier.height(PhotoboothSpacing.xl))

        PrimaryButton(
            text = when (state.printStatus) {
                PhotoboothViewModel.PrintStatus.Done -> "Cetak lagi"
                else -> "Cetak hasil"
            },
            onClick = { viewModel.printResult() },
            enabled = !state.busy && state.printStatus != PhotoboothViewModel.PrintStatus.Printing,
            modifier = Modifier.width(320.dp),
        )
        Spacer(Modifier.height(PhotoboothSpacing.m))
        PrimaryButton(
            text = "Selesai",
            onClick = { viewModel.finishSession() },
            enabled = !state.busy,
            modifier = Modifier.width(320.dp),
        )
        ErrorBanner(state.error)
    }
}

@Composable
private fun OperatorScreen(
    state: PhotoboothViewModel.UiState,
    viewModel: PhotoboothViewModel,
) {
    ScreenColumn {
        Heading("Mode Operator")
        Spacer(Modifier.height(PhotoboothSpacing.s))
        Body("Dashboard, perangkat, bingkai, dan pengaturan ada di tahap berikutnya.")
        Spacer(Modifier.height(PhotoboothSpacing.xxl))
        SecondaryButton(
            text = "Kembali",
            onClick = { viewModel.backToWelcome() },
            modifier = Modifier.width(320.dp),
        )
        ErrorBanner(state.error)
    }
}