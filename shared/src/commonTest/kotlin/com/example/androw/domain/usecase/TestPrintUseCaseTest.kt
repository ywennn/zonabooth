package com.example.androw.domain.usecase

import com.example.androw.domain.hardware.FakePrinterController
import com.example.androw.domain.model.DeviceConfig
import com.example.androw.domain.model.PaperSize
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class TestPrintUseCaseTest {

    @Test
    fun `test print fails when the printer is not connected`() = runTest {
        val printer = FakePrinterController()

        val result = TestPrintUseCase(printer).invoke(PaperSize.STRIP_4X6)

        assertTrue(result.isFailure)
        assertEquals(0, printer.printedJobs.size)
    }

    @Test
    fun `test print succeeds on a ready printer and is not queued`() = runTest {
        val printer = FakePrinterController()
        printer.connect(DeviceConfig()).getOrThrow()

        val message = TestPrintUseCase(printer).invoke(PaperSize.STRIP_4X6, copies = 2)
            .getOrThrow()

        assertTrue(message.isNotEmpty())
        assertEquals(1, printer.printedJobs.size)
        assertEquals(2, printer.printedJobs[0].copies)
        // A diagnostic print must never look like a visitor job id.
        assertTrue(printer.printedJobs[0].jobId.startsWith("test-print-"))
    }

    @Test
    fun `test print rejects a non-positive copy count`() = runTest {
        val printer = FakePrinterController()
        printer.connect(DeviceConfig()).getOrThrow()

        val result = TestPrintUseCase(printer).invoke(PaperSize.STRIP_4X6, copies = 0)

        assertTrue(result.isFailure)
        assertEquals(0, printer.printedJobs.size)
    }
}
