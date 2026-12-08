package com.example.androw.domain.usecase

import com.example.androw.domain.hardware.PrintRequest
import com.example.androw.domain.hardware.PrinterController
import com.example.androw.domain.model.PrintJob
import com.example.androw.domain.model.PrintJobStatus
import com.example.androw.domain.model.SessionAssetType
import com.example.androw.domain.model.nowMillis
import com.example.androw.domain.repository.PrintJobRepository
import com.example.androw.domain.repository.SessionRepository
import kotlinx.coroutines.flow.first

/**
 * Drains the print queue by sending PENDING jobs to the printer.
 *
 * SRS coverage:
 * - FR-033: every job status is persisted (PENDING -> PRINTING -> COMPLETED or
 *   FAILED) so an operator screen can show print progress.
 * - FR-034 / FR-123: a failed job is retried up to [maxRetries], then parked as
 *   FAILED for an explicit operator retry instead of looping forever.
 * - FR-035 / FR-124: a print failure never touches the saved JPG. This class
 *   only reads asset paths and writes job status; it never deletes files and
 *   never changes session status.
 */
class DrainPrintQueueUseCase(
    private val printer: PrinterController,
    private val printJobs: PrintJobRepository,
    private val sessions: SessionRepository,
    private val maxRetries: Int = DEFAULT_MAX_RETRIES,
) {

    sealed interface Outcome {
        data class Printed(val jobId: String) : Outcome
        data class Requeued(val jobId: String, val reason: String) : Outcome
        data class GaveUp(val jobId: String, val reason: String) : Outcome
    }

    /**
     * Processes at most [limit] queued jobs. Returns per-job outcomes so the
     * caller does not have to re-read the database to know what happened.
     */
    suspend fun drain(limit: Int = 1): Result<List<Outcome>> {
        val pending = runCatching { printJobs.observePending().first() }
            .getOrElse { return Result.failure(it) }
            .take(limit)
        val results = mutableListOf<Outcome>()
        for (job in pending) {
            results += process(job)
        }
        return Result.success(results)
    }

    private suspend fun process(job: PrintJob): Outcome {
        val path = resolveLocalPath(job)
        if (path == null) {
            // The file is gone (retention cleanup or manual delete). Nothing can
            // be printed and retrying will never help, so park it immediately.
            printJobs.updateStatus(
                id = job.id,
                status = PrintJobStatus.FAILED,
                errorMessage = "Rendered file missing on device",
            )
            return Outcome.GaveUp(job.id, "Rendered file missing on device")
        }

        printJobs.updateStatus(job.id, PrintJobStatus.PRINTING)
            .getOrElse { return Outcome.GaveUp(job.id, it.message ?: "cannot mark PRINTING") }

        val receipt = printer.print(
            PrintRequest(
                jobId = job.id,
                localPath = path,
                paperSize = job.paperSize,
                copies = job.copies,
            ),
        )

        val error = receipt.exceptionOrNull()
        if (error != null) {
            return handleFailure(job, error.message ?: "printer error")
        }

        val result = receipt.getOrThrow()
        if (result.success) {
            printJobs.updateStatus(
                id = job.id,
                status = PrintJobStatus.COMPLETED,
                completedAt = nowMillis(),
            )
            return Outcome.Printed(job.id)
        }
        return handleFailure(job, result.message)
    }

    /**
     * Resolves the rendered JPG for a job. PrintJob stores the asset id (not a
     * path) so a moved file cannot leave a stale path in the queue.
     */
    private suspend fun resolveLocalPath(job: PrintJob): String? {
        val assets = sessions.assetsForSession(job.sessionId).getOrNull().orEmpty()
        return assets.firstOrNull { it.id == job.assetId }?.localPath
            ?: assets.firstOrNull { it.type == SessionAssetType.RENDERED_JPG }?.localPath
    }

    /**
     * Bounded retry (FR-034). While attempts remain the job returns to PENDING so
     * the next drain picks it up; afterwards it stays FAILED awaiting a manual
     * operator retry.
     */
    private suspend fun handleFailure(job: PrintJob, reason: String): Outcome {
        printJobs.incrementRetry(job.id)
        val attemptsUsed = job.retryCount + 1
        return if (attemptsUsed < maxRetries) {
            printJobs.updateStatus(job.id, PrintJobStatus.PENDING, errorMessage = reason)
            Outcome.Requeued(job.id, reason)
        } else {
            printJobs.updateStatus(job.id, PrintJobStatus.FAILED, errorMessage = reason)
            Outcome.GaveUp(job.id, reason)
        }
    }

    companion object {
        /** Attempts before a job is parked as FAILED for manual retry. */
        const val DEFAULT_MAX_RETRIES = 3
    }
}
