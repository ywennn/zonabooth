package com.example.androw.domain.usecase

import com.example.androw.domain.hardware.PrintRequest
import com.example.androw.domain.hardware.PrinterController
import com.example.androw.domain.model.PaperSize
import com.example.androw.domain.model.nowMillis

/**
 * Prints a small operator test page to verify printer connectivity and media
 * alignment without wasting a visitor session (FR-031).
 *
 * Deliberately does NOT create a PrintJob row: a test print is a diagnostic, not
 * a visitor deliverable, so it must not appear in the print queue or affect any
 * session's status. The receipt is returned directly for the operator to see.
 */
class TestPrintUseCase(
    private val printer: PrinterController,
) {

    suspend fun invoke(
        paperSize: PaperSize,
        copies: Int = 1,
    ): Result<String> {
        if (copies < 1) return Result.failure(IllegalArgumentException("copies must be >= 1"))

        val status = printer.queryStatus().getOrElse { return Result.failure(it) }
        if (!status.isReady) {
            return Result.failure(
                IllegalStateException("Printer not ready: ${status.message}"),
            )
        }

        val receipt = printer.print(
            PrintRequest(
                jobId = "test-print-${nowMillis()}",
                localPath = TEST_PAGE_PATH,
                paperSize = paperSize,
                copies = copies,
            ),
        ).getOrElse { return Result.failure(it) }

        return if (receipt.success) {
            Result.success(receipt.message)
        } else {
            Result.failure(IllegalStateException(receipt.message))
        }
    }

    private companion object {
        /**
         * Well-known marker consumed by the active adapter. The Fake accepts any
         * path; a real adapter maps this to its built-in test-page routine.
         */
        const val TEST_PAGE_PATH = "builtin://test-page"
    }
}
