package com.example.androw.data.camera

import android.content.Context
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.core.content.ContextCompat
import androidx.lifecycle.LifecycleOwner
import com.example.androw.domain.hardware.CameraCapabilities
import com.example.androw.domain.hardware.CameraController
import com.example.androw.domain.hardware.CameraState
import com.example.androw.domain.hardware.CaptureRequest
import com.example.androw.domain.hardware.CapturedPhoto
import com.example.androw.domain.hardware.PreviewFrame
import com.example.androw.domain.model.DeviceConfig
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.suspendCancellableCoroutine
import java.io.File
import java.util.concurrent.Executor
import kotlin.coroutines.resume

/**
 * CameraX adapter for the tablet's BUILT-IN camera only (Redmi Pad 2 target).
 *
 * Scope limits, per AGENTS.md and the camera-integration skill:
 * - This does NOT control a DSLR. CameraX/Camera2 cannot drive arbitrary DSLR
 *   bodies; a real external-camera adapter stays blocked until the exact model,
 *   firmware, connection and official SDK are verified.
 * - [capabilities] reports honest values: capture is available; live-view frame
 *   delivery and settings control are not implemented here, so they report false
 *   rather than pretending.
 *
 * Requires a [LifecycleOwner] because CameraX binds use cases to a lifecycle.
 */
class CameraXController(
    private val context: Context,
    private val lifecycleOwner: LifecycleOwner,
    private val outputDirectory: File,
) : CameraController {

    private val _state = MutableStateFlow<CameraState>(CameraState.Disconnected)
    override val state: StateFlow<CameraState> = _state.asStateFlow()

    /**
     * Honest capability report: no preview stream is exposed through this
     * contract yet and no still-capture settings are tuned, so both stay false.
     * [CameraCapabilities.isVendorVerified] is false because no physical
     * verification of the target tablet's camera has been recorded.
     */
    override val capabilities: CameraCapabilities = CameraCapabilities(
        hasLiveView = false,
        hasFullResolutionTransfer = true,
        hasSettingsControl = false,
        isVendorVerified = false,
        notes = "CameraX adapter for the tablet's built-in camera. Not a DSLR driver.",
    )

    private var imageCapture: ImageCapture? = null
    private var provider: ProcessCameraProvider? = null

    private val executor: Executor = ContextCompat.getMainExecutor(context)

    override suspend fun connect(config: DeviceConfig): Result<Unit> {
        _state.value = CameraState.Connecting
        return try {
            val cameraProvider = ProcessCameraProvider.getInstance(context).await()
            provider = cameraProvider

            if (!cameraProvider.hasCamera(CameraSelector.DEFAULT_BACK_CAMERA)) {
                _state.value = CameraState.Error("No back camera available")
                return Result.failure(IllegalStateException("No back camera available"))
            }

            val capture = ImageCapture.Builder()
                // Photobooth deliverable: prioritise quality over latency.
                .setCaptureMode(ImageCapture.CAPTURE_MODE_MAXIMIZE_QUALITY)
                .build()
            imageCapture = capture

            cameraProvider.unbindAll()
            cameraProvider.bindToLifecycle(
                lifecycleOwner,
                CameraSelector.DEFAULT_BACK_CAMERA,
                capture,
            )
            _state.value = CameraState.Ready
            Result.success(Unit)
        } catch (e: Exception) {
            _state.value = CameraState.Error(e.message ?: "Camera connect failed")
            Result.failure(e)
        }
    }

    /**
     * Live-view frames are not exposed through this adapter yet; returning an
     * empty flow is honest instead of fabricating frames (capability says false).
     */
    override fun previewFrames(): Flow<PreviewFrame> = emptyFlow()

    override suspend fun capture(request: CaptureRequest): Result<CapturedPhoto> {
        val capture = imageCapture
            ?: return Result.failure(IllegalStateException("Camera not connected"))

        outputDirectory.mkdirs()
        val file = File(outputDirectory, "shot_%03d.jpg".format(request.shotIndex))

        return suspendCancellableCoroutine { continuation ->
            val options = ImageCapture.OutputFileOptions.Builder(file).build()
            capture.takePicture(
                options,
                executor,
                object : ImageCapture.OnImageSavedCallback {
                    override fun onImageSaved(output: ImageCapture.OutputFileResults) {
                        val size = readImageSize(file)
                        continuation.resume(
                            Result.success(
                                CapturedPhoto(
                                    sessionId = request.sessionId,
                                    shotIndex = request.shotIndex,
                                    localPath = file.absolutePath,
                                    width = size.first,
                                    height = size.second,
                                ),
                            ),
                        )
                    }

                    override fun onError(exception: ImageCaptureException) {
                        continuation.resume(
                            Result.failure(
                                IllegalStateException(
                                    "Capture failed: ${exception.message}",
                                    exception,
                                ),
                            ),
                        )
                    }
                },
            )
        }
    }

    override suspend fun disconnect() {
        provider?.unbindAll()
        provider = null
        imageCapture = null
        _state.value = CameraState.Disconnected
    }

    /**
     * Reads the captured JPEG dimensions without decoding pixels, so the reported
     * size is real rather than assumed.
     */
    private fun readImageSize(file: File): Pair<Int, Int> {
        val options = android.graphics.BitmapFactory.Options().apply { inJustDecodeBounds = true }
        android.graphics.BitmapFactory.decodeFile(file.absolutePath, options)
        return options.outWidth.coerceAtLeast(0) to options.outHeight.coerceAtLeast(0)
    }

    /** Bridges the Guava ListenableFuture CameraX returns into a suspend call. */
    private suspend fun <T> com.google.common.util.concurrent.ListenableFuture<T>.await(): T =
        suspendCancellableCoroutine { cont ->
            addListener(
                {
                    try {
                        cont.resume(get())
                    } catch (e: Exception) {
                        cont.resumeWith(Result.failure(e))
                    }
                },
                ContextCompat.getMainExecutor(context),
            )
        }
}
