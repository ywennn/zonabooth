package com.example.androw.domain.session

import com.example.androw.domain.model.SessionStatus

/**
 * Pure rules for session lifecycle transitions (SRS §3.3, ARCHITECTURE_SESSION §5).
 *
 * Kept free of I/O and coroutines so every rule is unit-testable and reusable by
 * [SessionManager], the single authority that applies these transitions.
 *
 * State machine:
 * ```
 * CREATED -> CAPTURING -> PAUSED  <-> CAPTURING
 * CAPTURING -> REVIEW <-> RETAKE
 * REVIEW -> RENDERING -> DONE
 * (any active) -> FAILED
 * (any non-terminal) -> RECOVERY_REQUIRED
 * ```
 */
object SessionStateMachine {

    /** Active states that represent an in-flight visitor session. */
    val activeStates: Set<SessionStatus> = setOf(
        SessionStatus.CREATED,
        SessionStatus.CAPTURING,
        SessionStatus.PAUSED,
        SessionStatus.REVIEW,
        SessionStatus.RETAKE,
        SessionStatus.RENDERING,
    )

    /** Terminal states: no further automatic transitions. */
    val terminalStates: Set<SessionStatus> = setOf(
        SessionStatus.DONE,
        SessionStatus.FAILED,
    )

    fun isTerminal(status: SessionStatus): Boolean = status in terminalStates

    fun isActive(status: SessionStatus): Boolean = status in activeStates

    /**
     * Returns the next state if `current -> target` is allowed, or null otherwise.
     * Use when the transition is optional / best-effort.
     */
    fun next(current: SessionStatus, target: SessionStatus): SessionStatus? =
        if (canTransition(current, target)) target else null

    /** Same rules as [next], but raises on an illegal transition. */
    fun transition(current: SessionStatus, target: SessionStatus): Result<SessionStatus> =
        if (canTransition(current, target)) {
            Result.success(target)
        } else {
            Result.failure(
                IllegalStateException(
                    "Illegal session transition: $current -> $target",
                ),
            )
        }

    fun canTransition(current: SessionStatus, target: SessionStatus): Boolean {
        // Recovery can be forced from any non-terminal state after crash/restart.
        if (target == SessionStatus.RECOVERY_REQUIRED) {
            return !isTerminal(current) || current == SessionStatus.DONE
        }
        if (isTerminal(current)) return false

        return when (current) {
            SessionStatus.CREATED ->
                target == SessionStatus.CAPTURING || target == SessionStatus.FAILED

            SessionStatus.CAPTURING ->
                target == SessionStatus.PAUSED ||
                    target == SessionStatus.REVIEW ||
                    target == SessionStatus.FAILED

            SessionStatus.PAUSED ->
                target == SessionStatus.CAPTURING || target == SessionStatus.FAILED

            SessionStatus.REVIEW ->
                target == SessionStatus.RETAKE ||
                    target == SessionStatus.RENDERING ||
                    target == SessionStatus.FAILED

            SessionStatus.RETAKE ->
                target == SessionStatus.REVIEW ||
                    target == SessionStatus.CAPTURING ||
                    target == SessionStatus.FAILED

            SessionStatus.RENDERING ->
                target == SessionStatus.DONE || target == SessionStatus.FAILED

            SessionStatus.DONE,
            SessionStatus.FAILED,
            SessionStatus.RECOVERY_REQUIRED,
            -> false
        }
    }

    /** Marks the state that lets an operator resume after a crash (SRS §10.3). */
    fun requireRecovery(current: SessionStatus): Boolean =
        isActive(current)
}
