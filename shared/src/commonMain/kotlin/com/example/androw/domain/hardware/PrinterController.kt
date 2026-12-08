package com.example.androw.domain.hardware

import com.example.androw.domain.model.DeviceConfig
import com.example.androw.domain.model.PaperSize
import kotlinx.coroutines.flow.StateFlow

/**
 * Vendor-neutral printer contract.
 * Implementations live in :androidMain (ESC/POS, sublimation SDK).
 * Vendor SDK types must never leak outside the adapter.
 */
interface PrinterController {
    val state: StateFlow<PrinterState>
    val capabilities: PrinterCapabilities

    suspend fun connect(config: DeviceConfig): Result<Unit>
    suspend fun print(job: PrintRequest): Result<PrintReceipt>
    suspend fun queryStatus(): Result<PrinterStatus>
    suspend fun disconnect()
}

data class PrinterCapabilities(
    val supportedSizes: Set<PaperSize>,
    val hasStatusReporting: Boolean,
    val isVendorVerified: Boolean,   // true only after physical print test
    val notes: String = "",
)

sealed interface PrinterState {
    data object Disconnected : PrinterState
    data object Connecting : PrinterState
    data object Ready : PrinterState
    data object Printing : PrinterState
    data class Error(val message: String) : PrinterState
}

data class PrinterStatus(
    val isReady: Boolean,
    val paperLow: Boolean = false,
    val message: String = "",
)

data class PrintRequest(
    val jobId: String,
    val localPath: String,
    val paperSize: PaperSize,
    val copies: Int,
)

data class PrintReceipt(
    val jobId: String,
    val success: Boolean,
    val message: String,
)
