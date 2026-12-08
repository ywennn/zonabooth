package com.example.androw.data.repository

import com.example.androw.data.db.EntityMappers.toDomain
import com.example.androw.data.db.EntityMappers.toEntity
import com.example.androw.data.db.dao.PrintJobDao
import com.example.androw.domain.model.PrintJob
import com.example.androw.domain.model.PrintJobStatus
import com.example.androw.domain.repository.PrintJobRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Room-backed [PrintJobRepository].
 *
 * Print state is persisted here, independent of the session's own status, so a
 * printer failure can never flip a finished session to FAILED (SRS §3.3, FR-035).
 */
class PrintJobRepositoryImpl(
    private val dao: PrintJobDao,
) : PrintJobRepository {

    override suspend fun enqueue(job: PrintJob): Result<Unit> = wrap("enqueue print job") {
        dao.insert(job.toEntity())
    }

    override suspend fun getById(id: String): Result<PrintJob?> = wrap("load print job") {
        dao.getById(id)?.toDomain()
    }

    override fun observeById(id: String): Flow<PrintJob?> =
        dao.observeById(id).map { it?.toDomain() }

    override fun observePending(): Flow<List<PrintJob>> =
        dao.observeByStatus(PrintJobStatus.PENDING).map { list -> list.map { it.toDomain() } }

    override fun observeBySession(sessionId: String): Flow<List<PrintJob>> =
        dao.observeBySession(sessionId).map { list -> list.map { it.toDomain() } }

    override suspend fun updateStatus(
        id: String,
        status: PrintJobStatus,
        errorMessage: String?,
        completedAt: Long?,
    ): Result<Unit> = wrap("update print job status") {
        dao.updateStatus(id, status, errorMessage, completedAt)
    }

    override suspend fun incrementRetry(id: String): Result<Unit> = wrap("increment retry") {
        dao.incrementRetry(id)
    }

    override suspend fun delete(id: String): Result<Unit> = wrap("delete print job") {
        dao.deleteById(id)
    }
}
