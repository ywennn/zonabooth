package com.example.androw.domain.usecase

import com.example.androw.domain.hardware.PrintReceipt
import com.example.androw.domain.hardware.PrinterController
import com.example.androw.domain.model.PaperSize
import com.example.androw.domain.model.PrintJob
import com.example.androw.domain.model.PrintJobStatus
import com.example.androw.domain.repository.PrintJobRepository

/**
 * Sends an existing, already-saved rendered JPG to the printer.
 *
 * Safety rules (SRS FR-035, FR-124, printer-integration skill):
 * - The asset must already exist on disk; this use case never renders or deletes.
 * - The print job is recorded FIRST (PENDING) so a crash mid-print leaves an
 *   auditable, retryable job.
 * - A failed or disconnected printer returns a failure result but never touches
 *   the saved photo. Print status lives on the job, not on the session.
 */
class PrintAssetUseCase(
    private val printer: PrinterController,
    private val printJobs: PrintJobRepository,
) {

    suspend fun invoke(
        sessionId: String,
        assetId: String,
        localPath: String,
        paperSize: PaperSize,
        copies: Int,
    ): Result<PrintReceipt> {
        if (copies < 1) return Result.failure(IllegalArgumentException("copies must be >= 1"))

        val job = PrintJob(
            sessionId = sessionId,
            assetId = assetId,
            printerId = printer.javaClass.simpleName,
            copies = copies,
            paperSize = paperSize,
        )
        printJobs.enqueue(job).getOrElse { return Result.failure(it) }
        printJobs.updateStatus(job.id, PrintJobStatus.PRINTING)
            .getOrElse { return Result.failure(it) }

        val receipt = printer.print(
            com.example.androw.domain.hardware.PrintRequest(
                jobId = job.id,
                localPath = localPath,
                paperSize = paperSize,
                copies = copies,
            ),
        ).getOrElse { error ->
            printJobs.updateStatus(
                job.id,
                PrintJobStatus.FAILED,
                errorMessage = error.message,
            )
            return Result.failure(error)
        }

        if (receipt.success) {
            printJobs.updateStatus(job.id, PrintJobStatus.COMPLETED)
        } else {
            printJobs.updateStatus(
                job.id,
                PrintJobStatus.FAILED,
                errorMessage = receipt.message,
            )
        }
        return Result.success(receipt)
    }

    /** Operator retry for a failed job (FR-034). */
    suspend fun retry(jobId: String): Result<Unit> {
        val job = printJobs.getById(jobId).getOrElse { return Result.failure(it) }
            ?: return Result.failure(IllegalStateException("PrintJob not found: $jobId"))
        printJobs.incrementRetry(jobId).getOrElse { return Result.failure(it) }
        printJobs.updateStatus(jobId, PrintJobStatus.PENDING).getOrElse { return Result.failure(it) }
        return Result.success(Unit)
    }
}
