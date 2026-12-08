package com.example.androw.domain.hardware

import com.example.androw.domain.model.DeviceConfig
import com.example.androw.domain.model.nowMillis
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

/**
 * Vendor-neutral camera contract.
 * Implementations live in :androidMain (CameraX, PTP, vendor SDK).
 * Domain and UI only depend on this interface.
 */
interface CameraController {
    val state: StateFlow<CameraState>
    val capabilities: CameraCapabilities

    suspend fun connect(config: DeviceConfig): Result<Unit>
    fun previewFrames(): Flow<PreviewFrame>
    suspend fun capture(request: CaptureRequest): Result<CapturedPhoto>
    suspend fun disconnect()
}

data class CameraCapabilities(
    val hasLiveView: Boolean,
    val hasFullResolutionTransfer: Boolean,
    val hasSettingsControl: Boolean,
    val isVendorVerified: Boolean,   // true only after physical verification
    val notes: String = "",
)

sealed interface CameraState {
    data object Disconnected : CameraState
    data object Connecting : CameraState
    data object Ready : CameraState
    data class Error(val message: String) : CameraState
}

data class PreviewFrame(
    val bytes: ByteArray?,
    val timestamp: Long = nowMillis(),
)

data class CaptureRequest(
    val sessionId: String,
    val shotIndex: Int,
)

data class CapturedPhoto(
    val sessionId: String,
    val shotIndex: Int,
    val localPath: String,
    val width: Int,
    val height: Int,
)
