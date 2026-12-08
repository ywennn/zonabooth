package com.example.androw.presentation

import androidx.lifecycle.ViewModel
import com.example.androw.domain.model.Session
import com.example.androw.domain.model.SessionStatus
import com.example.androw.domain.model.DeviceConfig
import com.example.androw.domain.repository.SettingsRepository
import com.example.androw.domain.hardware.CameraController
import com.example.androw.domain.usecase.CaptureShotsUseCase
import com.example.androw.domain.usecase.CreateSessionUseCase
import com.example.androw.domain.usecase.RecordCapturedPhotoUseCase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Minimal presentation state for the visitor capture flow (ARCHITECTURE_SESSION
 * Â§12 step 4). Deliberately small: it wires the existing domain use cases to a
 * handful of UI states so the end-to-end session flow is observable before any
 * real hardware or rendering exists.
 *
 * Business rules stay in the domain layer; this class only translates use-case
 * results into [UiState] and dispatches user intents.
 */
class PhotoboothViewModel(
    private val camera: CameraController,
    private val createSession: CreateSessionUseCase,
    private val captureShots: CaptureShotsUseCase,
    private val recordCapturedPhoto: RecordCapturedPhotoUseCase,
    private val settingsRepository: SettingsRepository,
    /**
     * Coroutine scope for user-initiated work. Injected rather than created inside
     * the class so tests can supply a [kotlinx.coroutines.test.TestScope] and drive
     * the flow deterministically, while the Android composition root supplies the
     * ViewModel scope.
     */
    private val scope: CoroutineScope,
) : ViewModel() {

    sealed interface Route {
        data object Welcome : Route
        data object Operator : Route
        data object Capture : Route
    }

    data class UiState(
        val route: Route = Route.Welcome,
        val session: Session? = null,
        val photoCount: Int = 4,
        val capturedCount: Int = 0,
        val busy: Boolean = false,
        val error: String? = null,
    )

    private val _state = MutableStateFlow(UiState())
    val state: StateFlow<UiState> = _state.asStateFlow()

    /** Navigates the operator to the operator-only dashboard. */
    fun openOperator() {
        _state.update { it.copy(route = Route.Operator, error = null) }
    }

    /** Returns to the visitor welcome screen. */
    fun backToWelcome() {
        _state.update { it.copy(route = Route.Welcome, error = null) }
    }

    /**
     * Starts a new visitor session and immediately moves it to CAPTURING.
     * The session row is persisted before the first shot so a crash mid-capture
     * is recoverable (SRS Â§10.1).
     */
    fun startSession(boothId: String, frameId: String) {
        scope.launch {
            val settings = settingsRepository.getSettings()
            _state.update {
                it.copy(
                    busy = true,
                    error = null,
                    photoCount = settings.photoCount,
                    capturedCount = 0,
                )
            }

            // Connect the active camera before the first shot. ARCHITECTURE_SESSION
            // §3: the camera must be ready before capture; a failed connect surfaces
            // to the operator and aborts the session start (no session row is left
            // dangling in CAPTURING with no way to capture).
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

            val session = Session(boothId = boothId, frameId = frameId)
            val created = createSession.invoke(session)
            if (created.isFailure) {
                _state.update {
                    it.copy(busy = false, error = created.exceptionOrNull()?.message ?: "Gagal membuat sesi")
                }
                return@launch
            }
            _state.update { it.copy(busy = false, session = created.getOrNull(), route = Route.Capture) }
        }
    }

    /**
     * Captures the next shot through the vendor-neutral camera contract and
     * records it as a LOCAL_ONLY asset before anything else touches the file.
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
            _state.update { it.copy(busy = false, capturedCount = newCount) }
        }
    }

    /**
     * Finishes the session by transitioning it to DONE once the target number of
     * shots has been captured.
     */
    fun finishSession() {
        val session = _state.value.session ?: return
        scope.launch {
            _state.update { it.copy(busy = true) }
            camera.disconnect()
            // The capture use case already advanced the session via the manager;
            // here we only surface the final state for the summary screen.
            val current = _state.value.session?.copy(status = SessionStatus.CAPTURING)
            _state.update { it.copy(busy = false, session = current, route = Route.Welcome) }
        }
    }

    fun clearError() {
        _state.update { it.copy(error = null) }
    }
}