package com.example.androw.domain.hardware

import com.example.androw.domain.model.DeviceConfig
import com.example.androw.domain.model.PaperSize
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * In-memory printer for development without hardware and for automated tests.
 *
 * No vendor SDK is involved, so it can safely run anywhere. It records every
 * request it accepted so tests can assert on print attempt counts.
 */
class FakePrinterController(
    private val failPrints: Boolean = false,
) : PrinterController {

    private val _state = MutableStateFlow<PrinterState>(PrinterState.Disconnected)
    override val state: StateFlow<PrinterState> = _state.asStateFlow()

    override val capabilities: PrinterCapabilities = PrinterCapabilities(
        supportedSizes = PaperSize.entries.toSet(),
        hasStatusReporting = true,
        isVendorVerified = false,
        notes = "Fake printer: simulated print. No hardware attached.",
    )

    /** Every request this fake accepted, in call order. */
    val printedJobs: MutableList<PrintRequest> = mutableListOf()

    private var connected = false

    override suspend fun connect(config: DeviceConfig): Result<Unit> {
        _state.value = PrinterState.Connecting
        connected = true
        _state.value = PrinterState.Ready
        return Result.success(Unit)
    }

    override suspend fun print(job: PrintRequest): Result<PrintReceipt> {
        if (!connected) {
            return Result.failure(IllegalStateException("Printer not connected"))
        }
        _state.value = PrinterState.Printing
        if (failPrints) {
            _state.value = PrinterState.Ready
            return Result.success(
                PrintReceipt(job.jobId, success = false, message = "Simulated print failure"),
            )
        }
        printedJobs += job
        _state.value = PrinterState.Ready
        return Result.success(
            PrintReceipt(job.jobId, success = true, message = "Simulated print complete"),
        )
    }

    override suspend fun queryStatus(): Result<PrinterStatus> =
        Result.success(
            PrinterStatus(
                isReady = connected,
                paperLow = false,
                message = if (connected) "Ready (fake)" else "Disconnected (fake)",
            ),
        )

    override suspend fun disconnect() {
        connected = false
        _state.value = PrinterState.Disconnected
    }
}
