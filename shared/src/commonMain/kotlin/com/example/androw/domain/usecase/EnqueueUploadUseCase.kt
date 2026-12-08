package com.example.androw.domain.usecase

import com.example.androw.domain.model.SessionAsset
import com.example.androw.domain.model.SessionAssetType
import com.example.androw.domain.model.SyncJob
import com.example.androw.domain.repository.SessionRepository
import com.example.androw.domain.repository.SyncQueue

/**
 * Enqueues an asset for cloud upload.
 *
 * Local-first rule (SRS FR-153, §10.1): the asset must already exist on disk and
 * in the local database. This use case only creates the outbox job, using
 * `asset.id` as the idempotency key so retries never duplicate (FR-155).
 */
class EnqueueUploadUseCase(
    private val syncQueue: SyncQueue,
    private val repository: SessionRepository,
) {

    suspend fun invoke(asset: SessionAsset): Result<Unit> {
        if (asset.remotePath != null) return Result.success(Unit)

        val job = SyncJob(
            assetId = asset.id,
            sessionId = asset.sessionId,
            assetType = asset.type,
            localPath = asset.localPath,
        )
        return syncQueue.enqueue(job)
    }

    /**
     * Enqueues every asset of a session in upload priority order:
     * Final JPG -> GIF -> Originals -> MP4 (SRS FR-157).
     */
    suspend fun invokeAll(sessionId: String): Result<Int> {
        val assets = repository.assetsForSession(sessionId).getOrElse { return Result.failure(it) }
        var queued = 0
        for (asset in assets.sortedBy { uploadPriority(it.type) }) {
            if (invoke(asset).isSuccess) queued++
        }
        return Result.success(queued)
    }

    private fun uploadPriority(type: SessionAssetType): Int = when (type) {
        SessionAssetType.RENDERED_JPG -> 0
        SessionAssetType.GIF -> 1
        SessionAssetType.ORIGINAL -> 2
        SessionAssetType.MP4 -> 3
    }
}
