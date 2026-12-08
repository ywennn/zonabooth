package com.example.androw.domain.usecase

import com.example.androw.domain.model.SyncJob
import com.example.androw.domain.model.SyncJobStatus
import com.example.androw.domain.repository.RemoteSyncDataSource
import com.example.androw.domain.repository.SessionRepository
import com.example.androw.domain.repository.SyncQueue

/**
 * Drains the local outbox by uploading pending assets in priority order.
 *
 * Used by a background worker (WorkManager in :androidMain). This class contains
 * only orchestration rules so they are testable without Android.
 *
 * Idempotency (SRS §10.2, FR-155):
 * - [RemoteSyncDataSource.uploadAsset] writes to a path derived from stable IDs,
 *   so a retry overwrites the same object instead of duplicating it.
 * - A job whose asset no longer exists locally is dropped, not retried forever.
 *
 * Priority (FR-157): Final JPG -> GIF -> Originals -> MP4.
 */
class DrainSyncQueueUseCase(
    private val syncQueue: SyncQueue,
    private val repository: SessionRepository,
    private val remote: RemoteSyncDataSource,
    private val maxBatch: Int = 20,
) {

    sealed interface Outcome {
        data class JobSucceeded(val assetId: String, val remotePath: String) : Outcome
        data class JobFailed(val assetId: String, val reason: String) : Outcome
    }

    suspend fun drain(): Result<List<Outcome>> {
        val batch = syncQueue.nextBatch(maxBatch).getOrElse { return Result.failure(it) }
        val results = mutableListOf<Outcome>()
        for (job in batch) {
            results += process(job)
        }
        return Result.success(results)
    }

    private suspend fun process(job: SyncJob): Outcome {
        syncQueue.updateStatus(
            id = job.id,
            status = SyncJobStatus.IN_PROGRESS,
            attempts = job.attempts + 1,
        )
        val asset = repository.assetsForSession(job.sessionId)
            .getOrDefault(emptyList())
            .firstOrNull { it.id == job.assetId }
        if (asset == null) {
            // Asset was deleted (retention / user request); drop the job.
            syncQueue.delete(job.id)
            return Outcome.JobFailed(job.assetId, "Asset missing locally")
        }

        return remote.uploadAsset(asset).fold(
            onSuccess = { remotePath ->
                syncQueue.updateStatus(
                    id = job.id,
                    status = SyncJobStatus.COMPLETED,
                    attempts = job.attempts + 1,
                )
                repository.updateAsset(asset.copy(remotePath = remotePath, status = asset.status))
                Outcome.JobSucceeded(job.assetId, remotePath)
            },
            onFailure = { error ->
                syncQueue.updateStatus(
                    id = job.id,
                    status = SyncJobStatus.FAILED,
                    lastError = error.message,
                    attempts = job.attempts + 1,
                )
                Outcome.JobFailed(job.assetId, error.message ?: "upload failed")
            },
        )
    }
}
