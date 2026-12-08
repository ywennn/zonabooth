package com.example.androw.domain.session

import com.example.androw.domain.model.Session
import com.example.androw.domain.model.SessionStatus
import com.example.androw.domain.repository.SessionRepository
import com.example.androw.domain.model.nowMillis
import kotlinx.coroutines.flow.Flow

/**
 * Single authority for applying session state transitions and persisting them
 * (ARCHITECTURE_SESSION §5). Composables/ViewModels never mutate session status
 * directly; they go through this manager so every change is validated and stored.
 *
 * After crash or process death, [recoverUnfinished] marks in-flight sessions as
 * RECOVERY_REQUIRED so the operator can resume or discard them (SRS §10.3).
 */
class SessionManager(
    private val repository: SessionRepository,
    private val clock: () -> Long = { nowMillis() },
) {

    /** Creates and persists a brand-new session in CREATED state. */
    suspend fun create(session: Session): Result<Session> {
        val created = repository.create(session)
        return if (created.isSuccess) {
            Result.success(session)
        } else {
            Result.failure(created.exceptionOrNull() ?: IllegalStateException("Create failed"))
        }
    }

    /** Applies a validated transition and persists it. */
    suspend fun transition(sessionId: String, target: SessionStatus): Result<Session> {
        val current = repository.getById(sessionId).getOrElse { return Result.failure(it) }
            ?: return Result.failure(IllegalStateException("Session not found: $sessionId"))

        if (!SessionStateMachine.canTransition(current.status, target)) {
            return Result.failure(
                IllegalStateException(
                    "Illegal session transition: ${current.status} -> $target",
                ),
            )
        }

        val completedAt = if (target == SessionStatus.DONE) clock() else null
        val updated = repository.updateStatus(sessionId, target, completedAt)
        return if (updated.isSuccess) {
            Result.success(
                current.copy(status = target, completedAt = completedAt ?: current.completedAt),
            )
        } else {
            Result.failure(
                updated.exceptionOrNull() ?: IllegalStateException("Update failed"),
            )
        }
    }

    /** Pauses capture after a camera disconnect, preserving already captured photos. */
    suspend fun pauseForCameraDisconnect(sessionId: String): Result<Session> =
        transition(sessionId, SessionStatus.PAUSED)

    /** Resumes capture after the camera reconnects. */
    suspend fun resumeFromPause(sessionId: String): Result<Session> =
        transition(sessionId, SessionStatus.CAPTURING)

    /** Records a finished session. */
    suspend fun complete(sessionId: String): Result<Session> =
        transition(sessionId, SessionStatus.DONE)

    /**
     * Called at app startup: any session left in an active state becomes
     * RECOVERY_REQUIRED. Returns how many sessions were flagged.
     *
     * Idempotent: a session already in RECOVERY_REQUIRED is no longer in an
     * active state, so a second run reports 0.
     */
    suspend fun recoverUnfinished(): Result<Int> {
        val unfinished = repository.findUnfinished().getOrElse { return Result.failure(it) }
        var flagged = 0
        for (session in unfinished) {
            if (SessionStateMachine.requireRecovery(session.status)) {
                val ok = repository.updateStatus(session.id, SessionStatus.RECOVERY_REQUIRED)
                if (ok.isSuccess) flagged++
            }
        }
        return Result.success(flagged)
    }

    fun observe(sessionId: String): Flow<Session?> = repository.observeById(sessionId)
}
