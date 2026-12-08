package com.example.androw.domain.usecase

import com.example.androw.domain.model.Session
import com.example.androw.domain.model.SessionAsset
import com.example.androw.domain.model.SessionAssetType
import com.example.androw.domain.model.SessionStatus
import com.example.androw.domain.model.nowMillis
import com.example.androw.domain.render.FrameSpec
import com.example.androw.domain.render.PhotoCompositor
import com.example.androw.domain.repository.SessionRepository
import com.example.androw.domain.session.SessionManager

/**
 * Composites the session's ORIGINAL photos into the final rendered JPG.
 *
 * Ordering guarantees (SRS FR-026, FR-035, FR-116; image-processing skill):
 * 1. The composited JPG is written to disk (atomically, via the compositor)
 *    BEFORE the session is marked DONE or any upload is queued.
 * 2. Only after the file exists and has a nonzero size does the session record
 *    a RENDERED_JPG asset.
 * 3. A render failure moves the session to FAILED but never touches the
 *    ORIGINALs, so the operator can re-render or at least keep the raw captures.
 * 4. GIF/MP4 derivatives are a later, separate step; their failure cannot
 *    invalidate the JPG that this use case already persisted.
 */
class RenderSessionUseCase(
    private val compositor: PhotoCompositor,
    private val sessionRepository: SessionRepository,
    private val sessionManager: SessionManager,
) {

    suspend fun invoke(
        session: Session,
        photoPaths: List<String>,
        frame: FrameSpec,
        outputPath: String,
    ): Result<SessionAsset> {
        if (photoPaths.isEmpty()) {
            return Result.failure(IllegalArgumentException("No photos to render"))
        }
        if (frame.slots.size < photoPaths.size) {
            return Result.failure(
                IllegalStateException(
                    "Frame has ${frame.slots.size} slots but ${photoPaths.size} photos were supplied",
                ),
            )
        }

        // Move to RENDERING before the heavy work so a crash mid-render leaves a
        // recoverable record rather than a session stuck in REVIEW.
        sessionManager.transition(session.id, SessionStatus.RENDERING)
            .getOrElse { return Result.failure(it) }

        val bytes = compositor.composite(photoPaths, frame, outputPath)
        if (bytes.isFailure) {
            sessionManager.transition(session.id, SessionStatus.FAILED)
            return Result.failure(
                bytes.exceptionOrNull() ?: IllegalStateException("Render failed"),
            )
        }

        val writtenBytes = bytes.getOrThrow()
        if (writtenBytes <= 0L) {
            sessionManager.transition(session.id, SessionStatus.FAILED)
            return Result.failure(IllegalStateException("Render produced an empty file"))
        }

        val asset = SessionAsset(
            sessionId = session.id,
            type = SessionAssetType.RENDERED_JPG,
            localPath = outputPath,
            mimeType = "image/jpeg",
            fileSize = writtenBytes,
            createdAt = nowMillis(),
        )
        val saved = sessionRepository.addAsset(asset)
        if (saved.isFailure) {
            sessionManager.transition(session.id, SessionStatus.FAILED)
            return Result.failure(
                saved.exceptionOrNull() ?: IllegalStateException("Failed to record rendered asset"),
            )
        }

        return Result.success(asset)
    }
}
