package com.example.androw.domain.usecase

import com.example.androw.domain.model.Session
import com.example.androw.domain.model.SessionAsset
import com.example.androw.domain.model.SessionAssetType
import com.example.androw.domain.model.SessionStatus
import com.example.androw.domain.repository.SessionRepository
import com.example.androw.domain.session.SessionManager

/**
 * Creates a new visitor session and moves it into CAPTURING.
 *
 * The session row is written locally FIRST, before any capture starts, so a
 * process death mid-capture still leaves a recoverable record (SRS §10.1).
 */
class CreateSessionUseCase(
    private val sessionManager: SessionManager,
    private val repository: SessionRepository,
) {

    suspend fun invoke(session: Session): Result<Session> {
        val created = sessionManager.create(session).getOrElse { return Result.failure(it) }
        return sessionManager.transition(created.id, SessionStatus.CAPTURING)
    }
}

/**
 * Persists a captured original photo as a LOCAL_ONLY asset.
 *
 * Called per shot, immediately after the camera writes the file, so no photo is
 * ever held only in memory (SRS FR-026, FR-096).
 */
class RecordCapturedPhotoUseCase(
    private val repository: SessionRepository,
) {

    suspend fun invoke(
        sessionId: String,
        localPath: String,
        shotIndex: Int,
        fileSize: Long = 0,
    ): Result<SessionAsset> {
        val asset = SessionAsset(
            sessionId = sessionId,
            type = SessionAssetType.ORIGINAL,
            localPath = localPath,
            mimeType = "image/jpeg",
            fileSize = fileSize,
        )
        return repository.addAsset(asset).map { asset }
    }

    private inline fun <T> Result<Unit>.map(transform: () -> T): Result<T> =
        when {
            isSuccess -> Result.success(transform())
            else -> Result.failure(exceptionOrNull() ?: IllegalStateException("Unknown error"))
        }
}
