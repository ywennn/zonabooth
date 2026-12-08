package com.example.androw

import androidx.compose.runtime.Composable
import com.example.androw.core.designsystem.PhotoboothTheme
import com.example.androw.presentation.PhotoboothScreen
import com.example.androw.presentation.PhotoboothViewModel

/**
 * App root. Receives its [PhotoboothViewModel] from the Android composition root
 * (MainActivity -> AppContainer) so the shared UI stays decoupled from how
 * dependencies are created.
 *
 * Wrapped in [PhotoboothTheme] so every screen reads design tokens instead of
 * hardcoded colours (skill §2).
 */
@Composable
fun App(viewModel: PhotoboothViewModel) {
    PhotoboothTheme {
        PhotoboothScreen(viewModel)
    }
}

