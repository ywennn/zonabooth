package com.example.androw

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.androw.di.AppContainer
import com.example.androw.presentation.PhotoboothViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        val factory = viewModelFactory {
            initializer {
                PhotoboothViewModel(
                    camera = AppContainer.cameraController,
                    createSession = AppContainer.createSessionUseCase,
                    captureShots = AppContainer.captureShotsUseCase,
                    recordCapturedPhoto = AppContainer.recordCapturedPhotoUseCase,
                    renderSession = AppContainer.renderSessionUseCase,
                    loadActiveFrame = AppContainer.loadActiveFrameUseCase,
                    sessionManager = AppContainer.sessionManager,
                    settingsRepository = AppContainer.settingsRepository,
                    printAsset = AppContainer.printAssetUseCase,
                    enqueueUpload = AppContainer.enqueueUploadUseCase,
                    printer = AppContainer.printerController,
                    scope = AppContainer.appScope,
                )
            }
        }

        setContent {
            val viewModel: PhotoboothViewModel = viewModel(factory = factory)
            App(viewModel)
        }
    }
}
