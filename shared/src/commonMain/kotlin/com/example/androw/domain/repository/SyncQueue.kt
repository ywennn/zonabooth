package com.example.androw.domain.repository

import com.example.androw.domain.model.SyncJob
import com.example.androw.domain.model.SyncJobStatus
import kotlinx.coroutines.flow.Flow

/**
 * Outbox queue for remote synchronization of session assets.
 *
 * Design guarantees (SRS §10.1, §10.2, FR-153..FR-155):
 * - Jobs are enqueued locally AFTER the asset is safely stored on disk.
 * - `assetId` is the idempotency key; re-enqueueing the same asset must not
 *   create a duplicate row.
 * - Upload order: Final JPG -> GIF -> Original Photos -> MP4 (FR-157).
 */
interface SyncQueue {

    /**
     * Inserts a job for the asset if no job with the same idempotency key exists.
     * Safe to call on every retry without creating duplicates.
     */
    suspend fun enqueue(job: SyncJob): Result<Unit>

    suspend fun getById(id: String): Result<SyncJob?>

    fun observePending(): Flow<List<SyncJob>>

    /** Count surfaced to the operator dashboard (FR-156). */
    suspend fun pendingCount(): Result<Int>

    /** Highest priority first, for a worker draining the queue in order. */
    suspend fun nextBatch(limit: Int): Result<List<SyncJob>>

    suspend fun updateStatus(
        id: String,
        status: SyncJobStatus,
        lastError: String? = null,
        attempts: Int = 0,
        lastAttemptAt: Long? = null,
    ): Result<Unit>

    suspend fun delete(id: String): Result<Unit>
}
