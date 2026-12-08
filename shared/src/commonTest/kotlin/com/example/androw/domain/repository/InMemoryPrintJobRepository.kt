package com.example.androw.domain.repository

import com.example.androw.domain.model.PrintJob
import com.example.androw.domain.model.PrintJobStatus
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * In-memory print queue for domain tests. Mirrors the real repository contract.
 */
class InMemoryPrintJobRepository : PrintJobRepository {

    private val jobs = LinkedHashMap<String, PrintJob>()
    private val _pending = MutableStateFlow<List<PrintJob>>(emptyList())

    private fun refresh() {
        _pending.value = jobs.values.filter {
            it.status == PrintJobStatus.PENDING || it.status == PrintJobStatus.PRINTING
        }
    }

    override suspend fun enqueue(job: PrintJob): Result<Unit> {
        jobs[job.id] = job
        refresh()
        return Result.success(Unit)
    }

    override suspend fun getById(id: String): Result<PrintJob?> = Result.success(jobs[id])

    override fun observeById(id: String): Flow<PrintJob?> = MutableStateFlow(jobs[id])

    override fun observePending(): Flow<List<PrintJob>> = _pending.asStateFlow()

    override fun observeBySession(sessionId: String): Flow<List<PrintJob>> =
        MutableStateFlow(jobs.values.filter { it.sessionId == sessionId })

    override suspend fun updateStatus(
        id: String,
        status: PrintJobStatus,
        errorMessage: String?,
        completedAt: Long?,
    ): Result<Unit> {
        val current = jobs[id]
            ?: return Result.failure(IllegalStateException("PrintJob not found: $id"))
        jobs[id] = current.copy(
            status = status,
            errorMessage = errorMessage ?: current.errorMessage,
            completedAt = completedAt ?: current.completedAt,
        )
        refresh()
        return Result.success(Unit)
    }

    override suspend fun incrementRetry(id: String): Result<Unit> {
        val current = jobs[id]
            ?: return Result.failure(IllegalStateException("PrintJob not found: $id"))
        jobs[id] = current.copy(retryCount = current.retryCount + 1)
        refresh()
        return Result.success(Unit)
    }

    override suspend fun delete(id: String): Result<Unit> {
        jobs.remove(id)
        refresh()
        return Result.success(Unit)
    }

    /** Test helper: snapshot of every job regardless of status. */
    fun getAll(): List<PrintJob> = jobs.values.toList()
}
