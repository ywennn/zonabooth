package com.example.androw.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle

/**
 * Minimal visitor + operator UI for the photobooth capture flow
 * (ARCHITECTURE_SESSION §12 step 4).
 *
 * Three states driven by [PhotoboothViewModel.Route]:
 * - Welcome: visitor entry point, starts a session.
 * - Operator: separate operator-only surface (kept distinct from visitor flow,
 *   AGENTS.md product rules).
 * - Capture: countdown-free capture with a Fake camera; shows progress.
 *
 * Business rules are not decided here; every mutation goes through the
 * ViewModel's use cases.
 */
@Composable
fun PhotoboothScreen(viewModel: PhotoboothViewModel) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    when (state.route) {
        PhotoboothViewModel.Route.Welcome -> WelcomeContent(state, viewModel)
        PhotoboothViewModel.Route.Operator -> OperatorContent(state, viewModel)
        PhotoboothViewModel.Route.Capture -> CaptureContent(state, viewModel)
    }
}

@Composable
private fun WelcomeContent(
    state: PhotoboothViewModel.UiState,
    viewModel: PhotoboothViewModel,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = "Fotobooth",
            style = MaterialTheme.typography.headlineMedium,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = "Sentuh untuk memulai sesi",
            style = MaterialTheme.typography.bodyLarge,
        )
        Spacer(Modifier.height(32.dp))

        Button(
            onClick = { viewModel.startSession(boothId = "booth-01", frameId = "frame-default") },
            enabled = !state.busy,
        ) {
            Text("Mulai")
        }

        Spacer(Modifier.height(12.dp))
        OutlinedButton(onClick = { viewModel.openOperator() }) {
            Text("Mode Operator")
        }

        ErrorText(state.error)
    }
}

@Composable
private fun OperatorContent(
    state: PhotoboothViewModel.UiState,
    viewModel: PhotoboothViewModel,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = "Mode Operator",
            style = MaterialTheme.typography.headlineSmall,
        )
        Spacer(Modifier.height(16.dp))
        Text(
            text = "Pengaturan booth, recovery, dan monitoring akan hadir di sini.",
            style = MaterialTheme.typography.bodyMedium,
        )
        Spacer(Modifier.height(32.dp))
        OutlinedButton(onClick = { viewModel.backToWelcome() }) {
            Text("Kembali")
        }
        ErrorText(state.error)
    }
}

@Composable
private fun CaptureContent(
    state: PhotoboothViewModel.UiState,
    viewModel: PhotoboothViewModel,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = "Sesi aktif",
            style = MaterialTheme.typography.headlineSmall,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = "${state.capturedCount} / ${state.photoCount} foto",
            style = MaterialTheme.typography.displaySmall,
        )
        Spacer(Modifier.height(32.dp))

        if (state.busy) {
            CircularProgressIndicator()
        } else {
            val remaining = state.photoCount - state.capturedCount
            if (remaining > 0) {
                Button(
                    onClick = { viewModel.captureNextShot() },
                    enabled = !state.busy,
                ) {
                    Text("Ambil Foto ($remaining)")
                }
            } else {
                Button(
                    onClick = { viewModel.finishSession() },
                    enabled = !state.busy,
                ) {
                    Text("Selesai")
                }
            }
        }

        Spacer(Modifier.height(16.dp))
        ErrorText(state.error)
    }
}

@Composable
private fun ErrorText(message: String?) {
    if (!message.isNullOrBlank()) {
        Spacer(Modifier.height(16.dp))
        Text(
            text = message,
            color = MaterialTheme.colorScheme.error,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}