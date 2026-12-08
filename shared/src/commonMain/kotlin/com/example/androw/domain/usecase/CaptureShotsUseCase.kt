package com.example.androw.domain.usecase

import com.example.androw.domain.hardware.CameraController
import com.example.androw.domain.hardware.CaptureRequest
import com.example.androw.domain.model.SessionAsset
import com.example.androw.domain.model.SessionAssetType
import com.example.androw.domain.model.nowMillis

/**
 * Orchestrates capture through the vendor-neutral camera contract.
 *
 * Guarantees (SRS FR-026, FR-096, FR-155):
 * - Each shot's local path comes back from the adapter, so the original file is
 *   written to disk before any further step touches it.
 * - A failed capture never advances the session; the operator can retry.
 * - An image whose reported size is not positive is rejected as invalid.
 */
class CaptureShotsUseCase(
    private val camera: CameraController,
) {

    data class CaptureOutcome(
        val sessionId: String,
        val shotIndex: Int,
        val localPath: String,
        val width: Int,
        val height: Int,
    )

    suspend fun captureOne(
        sessionId: String,
        shotIndex: Int,
    ): Result<CaptureOutcome> {
        val photo = camera.capture(CaptureRequest(sessionId, shotIndex))
            .getOrElse { return Result.failure(it) }
        if (photo.width <= 0 || photo.height <= 0) {
            return Result.failure(
                IllegalStateException("Capture returned an invalid image size"),
            )
        }
        return Result.success(
            CaptureOutcome(
                sessionId = photo.sessionId,
                shotIndex = photo.shotIndex,
                localPath = photo.localPath,
                width = photo.width,
                height = photo.height,
            ),
        )
    }
}

/**
 * Builds a rendered asset definition once the composited final JPG exists on disk.
 *
 * Rendering itself (bitmap compositing, JPG encode) is platform code in
 * :androidMain; this domain layer only carries the result so the session cannot
 * lose its JPG when a GIF/MP4 derivative later fails (SRS FR-116, image-processing
 * skill).
 */
object RenderOutputFactory {

    fun renderedJpg(
        sessionId: String,
        localPath: String,
        fileSize: Long,
    ): SessionAsset = SessionAsset(
        sessionId = sessionId,
        type = SessionAssetType.RENDERED_JPG,
        localPath = localPath,
        mimeType = "image/jpeg",
        fileSize = fileSize,
        createdAt = nowMillis(),
    )

    fun derivative(
        sessionId: String,
        type: SessionAssetType,
        localPath: String,
        mimeType: String,
        fileSize: Long,
    ): SessionAsset = SessionAsset(
        sessionId = sessionId,
        type = type,
        localPath = localPath,
        mimeType = mimeType,
        fileSize = fileSize,
        createdAt = nowMillis(),
    )
}
