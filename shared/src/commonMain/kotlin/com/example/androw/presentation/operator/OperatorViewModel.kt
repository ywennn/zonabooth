package com.example.androw.presentation.operator

import androidx.lifecycle.ViewModel
import com.example.androw.domain.hardware.CameraController
import com.example.androw.domain.hardware.CameraState
import com.example.androw.domain.hardware.PrinterController
import com.example.androw.domain.hardware.PrinterState
import com.example.androw.domain.model.BoothSettings
import com.example.androw.domain.repository.PrintJobRepository
import com.example.androw.domain.repository.SessionRepository
import com.example.androw.domain.repository.SettingsRepository
import com.example.androw.domain.repository.SyncQueue
import com.example.androw.domain.usecase.AuthenticateOperatorUseCase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch


/**
 * Operator side of the kiosk (SRS Â§4.2, skill Â§5.2, Â§7.2, Â§7.3).
 *
 * The ViewModel owns: the PIN gate (never trusted to the UI), the aggregated booth
 * health for the dashboard, and navigation inside operator mode. Every check runs
 * through injected interfaces so the whole thing is testable without hardware.
 */
class OperatorViewModel(
    private val authenticateOperator: AuthenticateOperatorUseCase,
    private val settingsRepository: SettingsRepository,
    private val sessionRepository: SessionRepository,
    private val printJobs: PrintJobRepository,
    private val syncQueue: SyncQueue,
    private val camera: CameraController,
    private val printer: PrinterController,
    private val scope: CoroutineScope,
) : ViewModel() {

    /** Where the operator is; PIN entry is its own route (skill Â§7.2). */
    sealed interface Route {
        data object PinEntry : Route
        data object Dashboard : Route
        data object Devices : Route
        data object SessionSettings : Route
        data object History : Route
    }

    /** One row of the readiness checklist on the dashboard (FR-018). */
    data class ReadinessItem(
        val id: String,
        val label: String,
        /** Null when the check passed; otherwise the fix-it text. */
        val problem: String?,
        val fixRoute: Route?,
    )

    data class UiState(
        val route: Route = Route.PinEntry,
        /** PIN digits collected so far, shown as dots. */
        val pinLength: Int = 0,
        val pinError: String? = null,
        val lockedOut: Boolean = false,
        /** Aggregated dashboard health (FR-011). */
        val settings: BoothSettings = BoothSettings(),
        val pendingPrintJobs: Int = 0,
        val pendingUploads: Int = 0,
        val sessionsCount: Int = 0,
        val readiness: List<ReadinessItem> = emptyList(),
        val busy: Boolean = false,
    ) {
        val isReady: Boolean get() = readiness.all { it.problem == null }
    }

    private val _state = MutableStateFlow(UiState())
    val state: StateFlow<UiState> = _state.asStateFlow()
/** Raw digits collected for the current attempt; never persisted or logged. */
    private var pinBuffer = StringBuilder()

    fun enterPinDigit(digit: Int) {
        if (_state.value.lockedOut || _state.value.busy) return
        if (pinBuffer.length >= PIN_LENGTH) return
        pinBuffer.append(digit)
        _state.update { it.copy(pinLength = pinBuffer.length, pinError = null) }
        if (pinBuffer.length == PIN_LENGTH) submitPin()
    }

    fun clearPin() {
        if (_state.value.lockedOut) return
        pinBuffer = StringBuilder()
        _state.update { it.copy(pinLength = 0, pinError = null) }
    }

    /**
     * Verifies the collected PIN through the use case, which owns hashing, attempt
     * counting and lockout (FR-212, FR-213). The buffer is cleared on every path so
     * a wrong entry cannot be silently amended into a right one.
     */
    private fun submitPin() {
        val candidate = pinBuffer.toString()
        pinBuffer = StringBuilder()

        scope.launch {
            _state.update { it.copy(busy = true, pinLength = 0) }
            val outcome = authenticateOperator.invoke(candidate)
            when (outcome) {
                is AuthenticateOperatorUseCase.Outcome.Granted -> loadDashboard()
                is AuthenticateOperatorUseCase.Outcome.Denied -> _state.update {
                    it.copy(busy = false, pinError = "PIN salah. Sisa ${outcome.remaining} percobaan.")
                }
                is AuthenticateOperatorUseCase.Outcome.LockedOut -> _state.update {
                    it.copy(busy = false, lockedOut = true, pinError = "Terlalu banyak percobaan. Coba lagi nanti.")
                }
                is AuthenticateOperatorUseCase.Outcome.NotConfigured -> _state.update {
                    it.copy(
                        busy = false,
                        pinError = "PIN operator belum diatur. Atur PIN lebih dulu.",
                    )
                }
            }
        }
    }

    /** Loads the aggregated health snapshot and moves to the dashboard (FR-011). */
    fun loadDashboard() {
        scope.launch {
            _state.update { it.copy(busy = true) }
            val settings = settingsRepository.getSettings()
            val pendingPrints = printJobs.observePending().let { flow ->
                runCatching { flow.first().size }.getOrDefault(0)
            }
            val pendingUploads = syncQueue.pendingCount().getOrDefault(0)
            val sessions = runCatching { sessionRepository.observeAll().first().size }.getOrDefault(0)
            _state.update {
                it.copy(
                    busy = false,
                    settings = settings,
                    pendingPrintJobs = pendingPrints,
                    pendingUploads = pendingUploads,
                    sessionsCount = sessions,
                    readiness = buildReadiness(settings, pendingPrints),
                    route = Route.Dashboard,
                    pinError = null,
                )
            }
        }
    }

    /**
     * Builds the readiness checklist (FR-018). Every failing row carries the exact
     * sentence an operator needs plus the screen that fixes it (skill Â§5.2).
     */
    private fun buildReadiness(settings: BoothSettings, pendingPrints: Int): List<ReadinessItem> {
        val cameraReady = camera.state.value is CameraState.Ready
        val printerReady = printer.state.value is PrinterState.Ready
        return listOf(
            ReadinessItem(
                id = "pin",
                label = "PIN operator terpasang",
                problem = if (settings.pinHash.isNullOrBlank()) {
                    "PIN operator belum diatur. Visitor Mode belum bisa dikunci."
                } else {
                    null
                },
                fixRoute = Route.SessionSettings,
            ),
            ReadinessItem(
                id = "camera",
                label = "Kamera tersambung",
                problem = if (cameraReady) {
                    null
                } else {
                    "Kamera tidak terdeteksi. Periksa kabel/koneksi lalu tekan Hubungkan ulang."
                },
                fixRoute = Route.Devices,
            ),
            ReadinessItem(
                id = "printer",
                label = "Printer siap",
                problem = if (printerReady) {
                    null
                } else {
                    "Printer tidak merespons. Pastikan menyala dan terhubung."
                },
                fixRoute = Route.Devices,
            ),
            ReadinessItem(
                id = "queue",
                label = "Antrean cetak bersih",
                problem = if (pendingPrints == 0) {
                    null
                } else {
                    "$pendingPrints pekerjaan cetak menunggu diproses."
                },
                fixRoute = Route.Devices,
            ),
        )
    }

    fun navigate(route: Route) {
        _state.update { it.copy(route = route) }
    }

    fun backToPinEntry() {
        pinBuffer = StringBuilder()
        _state.update { it.copy(route = Route.PinEntry, pinLength = 0, pinError = null) }
    }

    companion object {
        /** Six digits: short enough to type on a kiosk keypad, long enough to matter. */
        const val PIN_LENGTH = 6
    }
}
