package com.example.androw

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.androw.presentation.PhotoboothScreen
import com.example.androw.presentation.PhotoboothViewModel

/**
 * App root. Receives its [PhotoboothViewModel] from the Android composition root
 * (MainActivity -> AppContainer) so the shared UI stays decoupled from how
 * dependencies are created.
 */
@Composable
fun App(viewModel: PhotoboothViewModel) {
    MaterialTheme {
        PhotoboothScreen(viewModel)
    }
}
