package com.example.androw.domain.usecase

import com.example.androw.domain.repository.PinAttemptState
import com.example.androw.domain.repository.SettingsRepository

/**
 * Operator authentication for FR-002 / FR-003 (SRS §4.1) and the addendum
 * requirement FR-212/FR-213 (hashed PIN, attempt lockout).
 *
 * Rules enforced here so no UI decides them:
 * - A missing PIN means the booth is unconfigured: access is refused rather than
 *   silently allowed, so an operator must set one before Visitor Mode relies on it.
 * - Every wrong attempt is recorded; once locked out, further attempts are refused
 *   without consuming more of the budget.
 * - A successful login clears the failure counter so the next shift starts clean.
 */
class AuthenticateOperatorUseCase(
    private val settingsRepository: SettingsRepository,
) {

    sealed interface Outcome {
        /** PIN accepted; the operator session may start. */
        data object Granted : Outcome

        /** Wrong PIN, attempt recorded. [remaining] attempts before lockout. */
        data class Denied(val remaining: Int) : Outcome

        /** Too many failures; [lockoutRemainingMillis] until the next attempt. */
        data class LockedOut(val lockoutRemainingMillis: Long) : Outcome

        /** No PIN configured yet; the operator must set one first. */
        data object NotConfigured : Outcome
    }

    /**
     * Set once the repository reports a lockout. It stays set until the operator
     * resets it, so a correct guess after lockout cannot slip through: lockout is
     * checked before verification.
     */
    private var lockedOut = false

    suspend fun invoke(rawPin: String): Outcome {
        val settings = settingsRepository.getSettings()
        if (settings.pinHash.isNullOrBlank()) return Outcome.NotConfigured

        if (lockedOut) return Outcome.LockedOut(lockoutRemainingMillis = 0L)

        if (settingsRepository.verifyPinHash(rawPin)) {
            settingsRepository.resetPinFailures()
            lockedOut = false
            return Outcome.Granted
        }

        val state: PinAttemptState = settingsRepository.registerPinFailure()
        if (state.lockedOut) {
            lockedOut = true
            return Outcome.LockedOut(lockoutRemainingMillis = 0L)
        }
        return Outcome.Denied(remaining = state.attempts)
    }

    /** Called by the operator settings screen after the lockout window expires. */
    suspend fun clearLockout() {
        settingsRepository.resetPinFailures()
        lockedOut = false
    }
}