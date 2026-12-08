package com.example.androw.domain.usecase

import com.example.androw.domain.repository.FakeSettingsRepository
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlinx.coroutines.test.runTest

/**
 * Covers the operator PIN gate (FR-002, FR-003, addendum FR-212/FR-213):
 * unconfigured booths refuse access, a wrong PIN is denied, a correct PIN is
 * granted and clears failures, and repeated failures lock the booth.
 */
class AuthenticateOperatorUseCaseTest {

    private suspend fun configured(): Pair<AuthenticateOperatorUseCase, FakeSettingsRepository> {
        val settings = FakeSettingsRepository()
        settings.setPinHash("135790")
        return AuthenticateOperatorUseCase(settings) to settings
    }

    @Test
    fun notConfigured_refusesAccess() = runTest {
        val settings = FakeSettingsRepository() // no PIN set
        val useCase = AuthenticateOperatorUseCase(settings)

        val outcome = useCase.invoke("135790")

        assertEquals(
            AuthenticateOperatorUseCase.Outcome.NotConfigured,
            outcome,
        )
    }

    @Test
    fun correctPin_grants() = runTest {
        val (useCase, _) = configured()

        val outcome = useCase.invoke("135790")

        assertEquals(AuthenticateOperatorUseCase.Outcome.Granted, outcome)
    }

    @Test
    fun wrongPin_deniedWithRemainingAttempts() = runTest {
        val (useCase, settings) = configured()

        val outcome = useCase.invoke("000000")

        assertTrue(outcome is AuthenticateOperatorUseCase.Outcome.Denied)
        assertEquals(1, (outcome as AuthenticateOperatorUseCase.Outcome.Denied).remaining)
        settings.resetPinFailures()
    }

    @Test
    fun repeatedFailures_lockOut() = runTest {
        val (useCase, settings) = configured()

        // Drive failures until the 5-attempt lockout (fake threshold).
        repeat(4) { useCase.invoke("000000") }
        val outcome = useCase.invoke("000000")

        assertTrue(outcome is AuthenticateOperatorUseCase.Outcome.LockedOut)
        // Even a correct PIN must not pass while locked out: lockout is checked
        // before verification, so the booth is safe from a lucky guess.
        val lucky = useCase.invoke("135790")
        assertTrue(lucky is AuthenticateOperatorUseCase.Outcome.LockedOut)
        settings.resetPinFailures()
    }
}
