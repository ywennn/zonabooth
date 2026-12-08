package com.example.androw.domain.usecase

import com.example.androw.domain.hardware.FakePrinterController
import com.example.androw.domain.model.PaperSize
import com.example.androw.domain.model.PrintJob
import com.example.androw.domain.model.PrintJobStatus
import com.example.androw.domain.model.Session
import com.example.androw.domain.model.SessionAsset
import com.example.androw.domain.model.SessionAssetType
import com.example.androw.domain.repository.InMemoryPrintJobRepository
import com.example.androw.domain.repository.InMemorySessionRepository
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class DrainPrintQueueUseCaseTest {

    private suspend fun seed(
        sessions: InMemorySessionRepository,
        jobs: InMemoryPrintJobRepository,
        jobCount: Int = 1,
        includeAsset: Boolean = true,
    ): List<PrintJob> {
        sessions.create(Session(id = "s1", boothId = "b", frameId = "f")).getOrThrow()
        if (includeAsset) {
            sessions.addAsset(
                SessionAsset(
                    id = "a1",
                    sessionId = "s1",
                    type = SessionAssetType.RENDERED_JPG,
                    localPath = "sessions/s1/rendered/final.jpg",
                    mimeType = "image/jpeg",
                ),
            ).getOrThrow()
        }
        val created = (1..jobCount).map { index ->
            PrintJob(
                id = "job-$index",
                sessionId = "s1",
                assetId = "a1",
                printerId = "fake",
                paperSize = PaperSize.STRIP_4X6,
                copies = 1,
            ).also { jobs.enqueue(it).getOrThrow() }
        }
        return created
    }

    @Test
    fun `prints a queued job and marks it completed`() = runTest {
        val sessions = InMemorySessionRepository()
        val jobs = InMemoryPrintJobRepository()
        val printer = FakePrinterController()
        printer.connect(com.example.androw.domain.model.DeviceConfig()).getOrThrow()
        seed(sessions, jobs)

        val outcomes = DrainPrintQueueUseCase(printer, jobs, sessions).drain().getOrThrow()

        assertEquals(1, outcomes.size)
        assertTrue(outcomes[0] is DrainPrintQueueUseCase.Outcome.Printed)
        assertEquals(PrintJobStatus.COMPLETED, jobs.getById("job-1").getOrThrow()?.status)
        assertEquals(1, printer.printedJobs.size)
        assertEquals("sessions/s1/rendered/final.jpg", printer.printedJobs[0].localPath)
    }

    @Test
    fun `a failed print requeues the job while retries remain`() = runTest {
        val sessions = InMemorySessionRepository()
        val jobs = InMemoryPrintJobRepository()
        val printer = FakePrinterController(failPrints = true)
        printer.connect(com.example.androw.domain.model.DeviceConfig()).getOrThrow()
        seed(sessions, jobs)

        val outcomes = DrainPrintQueueUseCase(printer, jobs, sessions, maxRetries = 3)
            .drain().getOrThrow()

        assertTrue(outcomes[0] is DrainPrintQueueUseCase.Outcome.Requeued)
        val job = jobs.getById("job-1").getOrThrow()!!
        assertEquals(PrintJobStatus.PENDING, job.status)
        assertEquals(1, job.retryCount)
        assertTrue(job.errorMessage != null)
    }

    @Test
    fun `gives up after the retry limit and parks the job as failed`() = runTest {
        val sessions = InMemorySessionRepository()
        val jobs = InMemoryPrintJobRepository()
        val printer = FakePrinterController(failPrints = true)
        printer.connect(com.example.androw.domain.model.DeviceConfig()).getOrThrow()
        seed(sessions, jobs)

        // maxRetries = 1 means the very first failure is terminal.
        val outcomes = DrainPrintQueueUseCase(printer, jobs, sessions, maxRetries = 1)
            .drain().getOrThrow()

        assertTrue(outcomes[0] is DrainPrintQueueUseCase.Outcome.GaveUp)
        assertEquals(PrintJobStatus.FAILED, jobs.getById("job-1").getOrThrow()?.status)
    }

    @Test
    fun `a job whose rendered file is gone is failed without touching the printer`() = runTest {
        val sessions = InMemorySessionRepository()
        val jobs = InMemoryPrintJobRepository()
        val printer = FakePrinterController()
        printer.connect(com.example.androw.domain.model.DeviceConfig()).getOrThrow()
        seed(sessions, jobs, includeAsset = false)

        val outcomes = DrainPrintQueueUseCase(printer, jobs, sessions).drain().getOrThrow()

        assertTrue(outcomes[0] is DrainPrintQueueUseCase.Outcome.GaveUp)
        assertEquals(PrintJobStatus.FAILED, jobs.getById("job-1").getOrThrow()?.status)
        assertEquals(0, printer.printedJobs.size)
    }
}
