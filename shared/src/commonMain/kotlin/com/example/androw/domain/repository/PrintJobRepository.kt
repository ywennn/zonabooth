package com.example.androw.domain.repository

import com.example.androw.domain.model.PrintJob
import com.example.androw.domain.model.PrintJobStatus
import kotlinx.coroutines.flow.Flow

/**
 * Persistence contract for the print queue.
 *
 * Print status is tracked independently from session status, so a printer
 * failure can never mark a finished session as failed (SRS §3.3, FR-035).
 */
interface PrintJobRepository {

    suspend fun enqueue(job: PrintJob): Result<Unit>

    suspend fun getById(id: String): Result<PrintJob?>

    fun observeById(id: String): Flow<PrintJob?>

    fun observePending(): Flow<List<PrintJob>>

    fun observeBySession(sessionId: String): Flow<List<PrintJob>>

    suspend fun updateStatus(
        id: String,
        status: PrintJobStatus,
        errorMessage: String? = null,
        completedAt: Long? = null,
    ): Result<Unit>

    /** Bounded retry bookkeeping; the caller decides the retry limit (FR-034). */
    suspend fun incrementRetry(id: String): Result<Unit>

    suspend fun delete(id: String): Result<Unit>
}
