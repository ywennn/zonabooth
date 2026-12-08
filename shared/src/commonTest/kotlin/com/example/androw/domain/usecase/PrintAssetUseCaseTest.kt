package com.example.androw.domain.usecase

import com.example.androw.domain.hardware.FakePrinterController
import com.example.androw.domain.model.DeviceConfig
import com.example.androw.domain.model.PaperSize
import com.example.androw.domain.model.PrintJobStatus
import com.example.androw.domain.repository.InMemoryPrintJobRepository
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class PrintAssetUseCaseTest {

    private suspend fun connectedPrinter(fail: Boolean = false): FakePrinterController =
        FakePrinterController(failPrints = fail).also { it.connect(DeviceConfig()) }

    @Test
    fun `successful print records a completed job`() = runTest {
        val jobs = InMemoryPrintJobRepository()
        val useCase = PrintAssetUseCase(connectedPrinter(), jobs)

        val receipt = useCase.invoke(
            sessionId = "session-1",
            assetId = "asset-1",
            localPath = "path/final.jpg",
            paperSize = PaperSize.STRIP_4X6,
            copies = 2,
        ).getOrThrow()

        assertTrue(receipt.success)
        val stored = jobs.getById(receipt.jobId).getOrThrow()
        assertEquals(PrintJobStatus.COMPLETED, stored?.status)
        assertEquals(2, stored?.copies)
    }

    @Test
    fun `unsuccessful printer result marks job failed but does not throw`() = runTest {
        val jobs = InMemoryPrintJobRepository()
        val useCase = PrintAssetUseCase(connectedPrinter(fail = true), jobs)

        val receipt = useCase.invoke(
            sessionId = "session-1",
            assetId = "asset-1",
            localPath = "path/final.jpg",
            paperSize = PaperSize.FOUR_R,
            copies = 1,
        ).getOrThrow()

        assertEquals(false, receipt.success)
        val stored = jobs.getById(receipt.jobId).getOrThrow()
        assertEquals(PrintJobStatus.FAILED, stored?.status)
    }

    @Test
    fun `disconnected printer fails the call and records the failed job`() = runTest {
        val jobs = InMemoryPrintJobRepository()
        val useCase = PrintAssetUseCase(FakePrinterController(), jobs)

        val result = useCase.invoke(
            sessionId = "session-1",
            assetId = "asset-1",
            localPath = "path/final.jpg",
            paperSize = PaperSize.FOUR_R,
            copies = 1,
        )

        assertTrue(result.isFailure)
        val recorded = jobs.getAll()
        assertEquals(1, recorded.size)
        assertEquals(PrintJobStatus.FAILED, recorded.single().status)
        assertTrue(recorded.single().errorMessage?.contains("connect", ignoreCase = true) == true)
    }

    @Test
    fun `zero copies is rejected before touching the printer`() = runTest {
        val jobs = InMemoryPrintJobRepository()
        val printer = connectedPrinter()
        val useCase = PrintAssetUseCase(printer, jobs)

        val result = useCase.invoke("s", "a", "path.jpg", PaperSize.FOUR_R, copies = 0)

        assertTrue(result.isFailure)
        assertTrue(printer.printedJobs.isEmpty())
    }
}
