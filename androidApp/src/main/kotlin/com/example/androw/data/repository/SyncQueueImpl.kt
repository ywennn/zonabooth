package com.example.androw.data.repository

import com.example.androw.data.db.EntityMappers.toDomain
import com.example.androw.data.db.EntityMappers.toEntity
import com.example.androw.data.db.dao.SyncJobDao
import com.example.androw.domain.model.SyncJob
import com.example.androw.domain.model.SyncJobStatus
import com.example.androw.domain.repository.SyncQueue
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Room-backed [SyncQueue] (the outbox).
 *
 * Idempotency is enforced by the database primary key (`asset_id`), so calling
 * [enqueue] repeatedly for the same asset is a no-op — the row insert uses
 * `INSERT OR IGNORE` (SRS FR-155 / §10.2).
 */
class SyncQueueImpl(
    private val dao: SyncJobDao,
) : SyncQueue {

    override suspend fun enqueue(job: SyncJob): Result<Unit> = wrap("enqueue sync job") {
        dao.insert(job.toEntity())
    }

    override suspend fun getById(id: String): Result<SyncJob?> = wrap("load sync job") {
        dao.getById(id)?.toDomain()
    }

    override fun observePending(): Flow<List<SyncJob>> =
        dao.observePending().map { list -> list.map { it.toDomain() } }

    override suspend fun pendingCount(): Result<Int> = wrap("count pending") {
        dao.pendingCount()
    }

    override suspend fun nextBatch(limit: Int): Result<List<SyncJob>> = wrap("next batch") {
        dao.nextBatch(limit).map { it.toDomain() }
    }

    override suspend fun updateStatus(
        id: String,
        status: SyncJobStatus,
        lastError: String?,
        attempts: Int,
        lastAttemptAt: Long?,
    ): Result<Unit> = wrap("update sync job status") {
        dao.updateStatus(id, status, lastError, attempts, lastAttemptAt)
    }

    override suspend fun delete(id: String): Result<Unit> = wrap("delete sync job") {
        dao.deleteById(id)
    }
}
