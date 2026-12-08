package com.example.androw.presentation

import androidx.lifecycle.ViewModel
import com.example.androw.domain.hardware.CameraController
import com.example.androw.domain.hardware.PrinterController
import com.example.androw.domain.model.DeviceConfig
import com.example.androw.domain.model.PaperSize
import com.example.androw.domain.model.Session
import com.example.androw.domain.model.SessionStatus
import com.example.androw.domain.repository.SettingsRepository
import com.example.androw.domain.session.SessionManager
import com.example.androw.domain.usecase.CaptureShotsUseCase
import com.example.androw.domain.usecase.CreateSessionUseCase
import com.example.androw.domain.usecase.EnqueueUploadUseCase
import com.example.androw.domain.usecase.LoadActiveFrameUseCase
import com.example.androw.domain.usecase.PrintAssetUseCase
import com.example.androw.domain.usecase.RecordCapturedPhotoUseCase
import com.example.androw.domain.usecase.RenderSessionUseCase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Visitor capture flow (SKILL-ui-modern-photobooth §7.1):
 * Welcome -> FrameSelect -> Capture -> Review -> Rendering -> Result -> Welcome.
 *
 * The route is the UI projection of the domain session state machine; the
 * ViewModel never invents a transition that the domain does not allow. Business
 * rules stay in the domain layer.
 */
class PhotoboothViewModel(
    private val camera: CameraController,
    private val createSession: CreateSessionUseCase,
    private val captureShots: CaptureShotsUseCase,
    private val recordCapturedPhoto: RecordCapturedPhotoUseCase,
    private val renderSession: RenderSessionUseCase,
    private val loadActiveFrame: LoadActiveFrameUseCase,
    private val sessionManager: SessionManager,
    private val settingsRepository: SettingsRepository,
    private val printAsset: PrintAssetUseCase,
    private val enqueueUpload: EnqueueUploadUseCase,
    private val printer: PrinterController,
    /**
     * Coroutine scope for user-initiated work. Injected so tests can supply a
     * TestScope and drive the flow deterministically.
     */
    private val scope: CoroutineScope,
) : ViewModel() {

    sealed interface Route {
        data object Welcome : Route
        data object Operator : Route
        data object FrameSelect : Route
        data object Capture : Route
        data object Review : Route
        data object Rendering : Route
        data object Result : Route
    }

    data class UiState(
        val route: Route = Route.Welcome,
        val session: Session? = null,
        val frameId: String? = null,
        val photoCount: Int = 4,
        val capturedCount: Int = 0,
        val capturedPaths: List<String> = emptyList(),
        val renderedPath: String? = null,
        val renderedAssetId: String? = null,
        val countdownSeconds: Int = 3,
        val printCopies: Int = 1,
        val paperSize: PaperSize = PaperSize.STRIP_4X6,
        val printStatus: PrintStatus = PrintStatus.Idle,
        val busy: Boolean = false,
        val error: String? = null,
    )

    /**
     * Print progress surfaced to the visitor/operator. Kept separate from the
     * session lifecycle so a printer failure can never invalidate the saved JPG
     * (SRS FR-124).
     */
    sealed interface PrintStatus {
        data object Idle : PrintStatus
        data object Printing : PrintStatus
        data object Done : PrintStatus
        data class Failed(val message: String) : PrintStatus
    }

    private val _state = MutableStateFlow(UiState())
    val state: StateFlow<UiState> = _state.asStateFlow()

    /** Navigates the operator to the operator-only surface (after PIN gate). */
    fun openOperator() {
        _state.update { it.copy(route = Route.Operator, error = null) }
    }

    /** Returns to the visitor welcome screen. */
    fun backToWelcome() {
        _state.update { it.copy(route = Route.Welcome, error = null) }
    }

    /** Opens the frame picker (skill §7.1: one decision per screen). */
    fun openFrameSelect() {
        _state.update { it.copy(route = Route.FrameSelect, error = null) }
    }

    /** Confirms the chosen frame and moves to the capture step. */
    fun confirmFrame(frameId: String) {
        _state.update { it.copy(frameId = frameId, route = Route.Capture, error = null) }
    }

    /**
     * Starts a visitor session: connects the camera, persists the session row, and
     * moves to CAPTURING. The row is written before the first shot so a crash
     * mid-capture stays recoverable (SRS §10.1).
     */
    fun startSession(boothId: String) {
        val frameId = _state.value.frameId
        if (frameId == null) {
            _state.update { it.copy(error = "Belum memilih frame") }
            return
        }

        scope.launch {
            val settings = settingsRepository.getSettings()
            _state.update {
                it.copy(
                    busy = true,
                    error = null,
                    photoCount = settings.photoCount,
                    countdownSeconds = settings.countdownSeconds,
                    printCopies = settings.printCopies,
                    paperSize = settings.paperSize,
                    capturedCount = 0,
                    capturedPaths = emptyList(),
                    renderedPath = null,
                    renderedAssetId = null,
                    printStatus = PrintStatus.Idle,
                )
            }

            // The camera must be ready before capture (ARCHITECTURE_SESSION §3); a
            // failed connect aborts the start so no session is left in CAPTURING
            // with no way to capture.
            val connected = camera.connect(DeviceConfig(cameraMode = settings.cameraMode))
            if (connected.isFailure) {
                _state.update {
                    it.copy(
                        busy = false,
                        error = connected.exceptionOrNull()?.message ?: "Gagal menghubungkan kamera",
                    )
                }
                return@launch
            }

            val created = createSession.invoke(Session(boothId = boothId, frameId = frameId))
            if (created.isFailure) {
                _state.update {
                    it.copy(
                        busy = false,
                        error = created.exceptionOrNull()?.message ?: "Gagal membuat sesi",
                    )
                }
                return@launch
            }
            _state.update { it.copy(busy = false, session = created.getOrNull()) }
        }
    }

    /**
     * Captures the next shot and records it as a LOCAL_ONLY asset before anything
     * else touches the file (FR-026).
     */
    fun captureNextShot() {
        val session = _state.value.session ?: return
        if (_state.value.busy) return
        val shotIndex = _state.value.capturedCount

        scope.launch {
            _state.update { it.copy(busy = true, error = null) }

            val outcome = captureShots.captureOne(session.id, shotIndex)
            if (outcome.isFailure) {
                _state.update {
                    it.copy(
                        busy = false,
                        error = outcome.exceptionOrNull()?.message ?: "Gagal mengambil foto",
                    )
                }
                return@launch
            }

            val result = outcome.getOrThrow()
            val saved = recordCapturedPhoto.invoke(
                sessionId = session.id,
                localPath = result.localPath,
                shotIndex = result.shotIndex,
            )
            if (saved.isFailure) {
                _state.update {
                    it.copy(
                        busy = false,
                        error = saved.exceptionOrNull()?.message ?: "Gagal menyimpan foto",
                    )
                }
                return@launch
            }

            val newCount = shotIndex + 1
            // All shots captured -> the domain session moves to REVIEW before the
            // visitor can render (state machine: CAPTURING -> REVIEW -> RENDERING).
            if (newCount >= _state.value.photoCount) {
                sessionManager.transition(session.id, SessionStatus.REVIEW)
            }
            _state.update {
                it.copy(
                    busy = false,
                    capturedCount = newCount,
                    capturedPaths = it.capturedPaths + result.localPath,
                    route = if (newCount >= it.photoCount) Route.Review else it.route,
                )
            }
        }
    }

    /** Retakes one shot: drops that photo and returns to capture for that index. */
    fun retakeShot(index: Int) {
        val paths = _state.value.capturedPaths
        if (index < 0 || index >= paths.size) return
        _state.update {
            it.copy(
                capturedPaths = paths.filterIndexed { i, _ -> i != index },
                capturedCount = (it.capturedCount - 1).coerceAtLeast(0),
                route = Route.Capture,
                error = null,
            )
        }
    }

    /**
     * Renders the composited JPG from the captured originals. The rendered file is
     * written before the visitor sees the Result screen, so a later print/upload
     * failure cannot lose it (FR-116).
     */
    fun renderResult() {
        val session = _state.value.session ?: return
        val paths = _state.value.capturedPaths
        if (paths.isEmpty()) {
            _state.update { it.copy(error = "Belum ada foto untuk dirender") }
            return
        }

        scope.launch {
            _state.update { it.copy(busy = true, error = null, route = Route.Rendering) }

            val frame = loadActiveFrame.invoke()
            if (frame.isFailure) {
                _state.update {
                    it.copy(
                        busy = false,
                        route = Route.Review,
                        error = frame.exceptionOrNull()?.message ?: "Frame tidak tersedia",
                    )
                }
                return@launch
            }

            val rendered = renderSession.invoke(
                session = session,
                photoPaths = paths,
                frame = frame.getOrThrow(),
                outputPath = renderedPathFor(session.id),
            )
            if (rendered.isFailure) {
                _state.update {
                    it.copy(
                        busy = false,
                        route = Route.Review,
                        error = rendered.exceptionOrNull()?.message ?: "Gagal merender hasil",
                    )
                }
                return@launch
            }

            val renderedResult = rendered.getOrThrow()
            // Queue the rendered JPG for cloud upload immediately: offline-first,
            // the WorkManager job simply waits for connectivity (SRS §10.2). A
            // queue failure must not block the visitor from seeing the result.
            enqueueUpload.invoke(renderedResult)

            _state.update {
                it.copy(
                    busy = false,
                    renderedPath = renderedResult.localPath,
                    renderedAssetId = renderedResult.id,
                    route = Route.Result,
                )
            }
        }
    }

    /**
     * Prints the already-rendered JPG (FR-120, FR-121, FR-122).
     *
     * The rendered file stays on disk regardless of the outcome, so a printer
     * failure still leaves the visitor with a digital result (FR-124). The job
     * row is written by the use case before the printer is touched.
     */
    fun printResult() {
        val assetId = _state.value.renderedAssetId
        val path = _state.value.renderedPath
        val session = _state.value.session
        if (session == null || assetId == null || path == null) {
            _state.update { it.copy(printStatus = PrintStatus.Failed("Hasil belum siap dicetak")) }
            return
        }
        if (_state.value.printStatus == PrintStatus.Printing) return

        scope.launch {
            _state.update { it.copy(printStatus = PrintStatus.Printing, error = null) }

            // The printer must be connected before a job is attempted.
            val connected = printer.connect(DeviceConfig(printerMode = settingsPrinterMode()))
            if (connected.isFailure) {
                _state.update {
                    it.copy(
                        printStatus = PrintStatus.Failed(
                            connected.exceptionOrNull()?.message ?: "Printer tidak terhubung",
                        ),
                    )
                }
                return@launch
            }

            val outcome = printAsset.invoke(
                sessionId = session.id,
                assetId = assetId,
                localPath = path,
                paperSize = _state.value.paperSize,
                copies = _state.value.printCopies.coerceAtLeast(1),
            )
            val receipt = outcome.getOrNull()
            _state.update {
                it.copy(
                    printStatus = when {
                        outcome.isFailure -> PrintStatus.Failed(
                            outcome.exceptionOrNull()?.message ?: "Gagal mencetak",
                        )
                        receipt == null || !receipt.success -> PrintStatus.Failed(
                            receipt?.message ?: "Gagal mencetak",
                        )
                        else -> PrintStatus.Done
                    },
                )
            }
        }
    }

    private suspend fun settingsPrinterMode() = settingsRepository.getSettings().printerMode

    /**
     * Ends the visitor session and returns to Welcome (FR-004). The camera is
     * disconnected; the session row and rendered JPG stay on disk.
     */
    fun finishSession() {
        scope.launch {
            _state.update { it.copy(busy = true) }
            camera.disconnect()
            printer.disconnect()
            _state.update {
                it.copy(
                    busy = false,
                    route = Route.Welcome,
                    session = null,
                    frameId = null,
                    capturedCount = 0,
                    capturedPaths = emptyList(),
                    renderedPath = null,
                    renderedAssetId = null,
                    printStatus = PrintStatus.Idle,
                    error = null,
                )
            }
        }
    }

    fun clearError() {
        _state.update { it.copy(error = null) }
    }

    /** Deterministic rendered-JPG path for a session (SRS §5.1 layout). */
    private fun renderedPathFor(sessionId: String): String =
        "sessions/$sessionId/rendered/final.jpg"
}
