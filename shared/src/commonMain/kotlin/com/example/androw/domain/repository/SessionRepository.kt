package com.example.androw.domain.repository

import com.example.androw.domain.model.Session
import com.example.androw.domain.model.SessionAsset
import com.example.androw.domain.model.SessionStatus
import com.example.androw.domain.model.UploadStatus
import kotlinx.coroutines.flow.Flow

/**
 * Persistence contract for photobooth sessions and their assets.
 *
 * Implementations live in :androidMain (Room). The domain layer depends only on
 * this interface, so business rules stay testable without Android.
 *
 * Local storage is the source of truth during an event (see SRS §10.1). Remote
 * synchronization is handled separately through [SyncQueue].
 */
interface SessionRepository {

    suspend fun create(session: Session): Result<Unit>

    suspend fun update(session: Session): Result<Unit>

    suspend fun getById(id: String): Result<Session?>

    /** Used by the public download page lookup; token must be unique. */
    suspend fun findByShareToken(shareToken: String): Result<Session?>

    fun observeById(id: String): Flow<Session?>

    fun observeAll(): Flow<List<Session>>

    fun observeByStatus(status: SessionStatus): Flow<List<Session>>

    suspend fun updateStatus(
        id: String,
        status: SessionStatus,
        completedAt: Long? = null,
    ): Result<Unit>

    suspend fun updateUploadStatus(id: String, uploadStatus: UploadStatus): Result<Unit>

    suspend fun addAsset(asset: SessionAsset): Result<Unit>

    suspend fun updateAsset(asset: SessionAsset): Result<Unit>

    suspend fun assetsForSession(sessionId: String): Result<List<SessionAsset>>

    /**
     * Sessions that never reached a terminal state. Read on startup so crash or
     * process-death can be surfaced as RECOVERY_REQUIRED (SRS §5.2, §10.3).
     */
    suspend fun findUnfinished(): Result<List<Session>>

    suspend fun delete(id: String): Result<Unit>
}
