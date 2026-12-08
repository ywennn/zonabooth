package com.example.androw.domain.repository

import com.example.androw.domain.model.SyncJob
import com.example.androw.domain.model.SyncJobStatus
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * In-memory [SyncQueue] that enforces the same idempotency rule as the real
 * implementation: one job per asset id.
 */
class InMemorySyncQueue : SyncQueue {

    private val jobs = LinkedHashMap<String, SyncJob>()
    private val _pending = MutableStateFlow<List<SyncJob>>(emptyList())

    private fun refresh() {
        _pending.value = jobs.values
            .filter { it.status == SyncJobStatus.PENDING || it.status == SyncJobStatus.IN_PROGRESS }
    }

    override suspend fun enqueue(job: SyncJob): Result<Unit> {
        val alreadyQueued = jobs.values.any { it.assetId == job.assetId }
        if (alreadyQueued) return Result.success(Unit)
        jobs[job.id] = job
        refresh()
        return Result.success(Unit)
    }

    override suspend fun getById(id: String): Result<SyncJob?> = Result.success(jobs[id])

    override fun observePending(): Flow<List<SyncJob>> = _pending.asStateFlow()

    override suspend fun pendingCount(): Result<Int> = Result.success(_pending.value.size)

    override suspend fun nextBatch(limit: Int): Result<List<SyncJob>> =
        Result.success(
            jobs.values
                .filter { it.status == SyncJobStatus.PENDING }
                .sortedBy { uploadPriority(it.assetType.name) }
                .take(limit),
        )

    override suspend fun updateStatus(
        id: String,
        status: SyncJobStatus,
        lastError: String?,
        attempts: Int,
        lastAttemptAt: Long?,
    ): Result<Unit> {
        val current = jobs[id]
            ?: return Result.failure(IllegalStateException("SyncJob not found: $id"))
        jobs[id] = current.copy(
            status = status,
            lastError = lastError ?: current.lastError,
            attempts = attempts,
            lastAttemptAt = lastAttemptAt ?: current.lastAttemptAt,
        )
        refresh()
        return Result.success(Unit)
    }

    override suspend fun delete(id: String): Result<Unit> {
        jobs.remove(id)
        refresh()
        return Result.success(Unit)
    }

    private fun uploadPriority(assetType: String): Int = when (assetType) {
        "RENDERED_JPG" -> 0
        "GIF" -> 1
        "ORIGINAL" -> 2
        "MP4" -> 3
        else -> 4
    }
}
