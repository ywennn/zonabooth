package com.example.androw.domain.hardware

import com.example.androw.domain.model.DeviceConfig
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flow

/**
 * In-memory camera used for development without hardware and for automated tests.
 *
 * Reports honest capabilities: it simulates preview and full-resolution capture,
 * but [CameraCapabilities.isVendorVerified] stays false because no physical device
 * has been tested (AGENTS.md, camera-integration skill).
 */
class FakeCameraController(
    private val failCaptures: Boolean = false,
) : CameraController {

    private val _state = MutableStateFlow<CameraState>(CameraState.Disconnected)
    override val state: StateFlow<CameraState> = _state.asStateFlow()

    override val capabilities: CameraCapabilities = CameraCapabilities(
        hasLiveView = true,
        hasFullResolutionTransfer = true,
        hasSettingsControl = false,
        isVendorVerified = false,
        notes = "Fake camera: simulated preview and capture. No hardware attached.",
    )

    private var connected = false

    override suspend fun connect(config: DeviceConfig): Result<Unit> {
        _state.value = CameraState.Connecting
        connected = true
        _state.value = CameraState.Ready
        return Result.success(Unit)
    }

    override fun previewFrames(): Flow<PreviewFrame> = flow {
        while (connected) {
            emit(PreviewFrame(bytes = ByteArray(0)))
        }
    }

    override suspend fun capture(request: CaptureRequest): Result<CapturedPhoto> {
        if (!connected) {
            return Result.failure(IllegalStateException("Camera not connected"))
        }
        if (failCaptures) {
            return Result.failure(IllegalStateException("Simulated capture failure"))
        }
        return Result.success(
            CapturedPhoto(
                sessionId = request.sessionId,
                shotIndex = request.shotIndex,
                localPath = "fake://sessions/${request.sessionId}/originals/shot_${request.shotIndex}.jpg",
                width = 1920,
                height = 1280,
            ),
        )
    }

    override suspend fun disconnect() {
        connected = false
        _state.value = CameraState.Disconnected
    }
}
