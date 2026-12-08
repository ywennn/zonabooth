package com.example.androw.domain.session

import com.example.androw.domain.model.SessionStatus
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class SessionStateMachineTest {

    @Test
    fun `happy path transitions are allowed`() {
        assertTrue(SessionStateMachine.canTransition(SessionStatus.CREATED, SessionStatus.CAPTURING))
        assertTrue(SessionStateMachine.canTransition(SessionStatus.CAPTURING, SessionStatus.REVIEW))
        assertTrue(SessionStateMachine.canTransition(SessionStatus.REVIEW, SessionStatus.RENDERING))
        assertTrue(SessionStateMachine.canTransition(SessionStatus.RENDERING, SessionStatus.DONE))
    }

    @Test
    fun `camera disconnect pauses and resumes without losing progress`() {
        assertTrue(SessionStateMachine.canTransition(SessionStatus.CAPTURING, SessionStatus.PAUSED))
        assertTrue(SessionStateMachine.canTransition(SessionStatus.PAUSED, SessionStatus.CAPTURING))
    }

    @Test
    fun `retake loop is allowed`() {
        assertTrue(SessionStateMachine.canTransition(SessionStatus.REVIEW, SessionStatus.RETAKE))
        assertTrue(SessionStateMachine.canTransition(SessionStatus.RETAKE, SessionStatus.REVIEW))
        assertTrue(SessionStateMachine.canTransition(SessionStatus.RETAKE, SessionStatus.CAPTURING))
    }

    @Test
    fun `terminal states reject further transitions`() {
        assertFalse(SessionStateMachine.canTransition(SessionStatus.DONE, SessionStatus.CAPTURING))
        assertFalse(SessionStateMachine.canTransition(SessionStatus.DONE, SessionStatus.RENDERING))
        assertFalse(SessionStateMachine.canTransition(SessionStatus.FAILED, SessionStatus.CAPTURING))

        assertTrue(SessionStateMachine.isTerminal(SessionStatus.DONE))
        assertTrue(SessionStateMachine.isTerminal(SessionStatus.FAILED))
        assertFalse(SessionStateMachine.isTerminal(SessionStatus.RENDERING))
    }

    @Test
    fun `session cannot skip rendering before done`() {
        assertFalse(SessionStateMachine.canTransition(SessionStatus.REVIEW, SessionStatus.DONE))
        assertFalse(SessionStateMachine.canTransition(SessionStatus.CREATED, SessionStatus.DONE))
    }

    @Test
    fun `finished session is never skipped back to created`() {
        assertFalse(SessionStateMachine.canTransition(SessionStatus.RENDERING, SessionStatus.CREATED))
        assertFalse(SessionStateMachine.canTransition(SessionStatus.REVIEW, SessionStatus.CREATED))
    }

    @Test
    fun `recovery is allowed from any active state`() {
        for (status in SessionStateMachine.activeStates) {
            assertTrue(
                SessionStateMachine.canTransition(status, SessionStatus.RECOVERY_REQUIRED),
                "Expected recovery allowed from $status",
            )
        }
    }

    @Test
    fun `transition returns failure with message for illegal move`() {
        val result = SessionStateMachine.transition(SessionStatus.DONE, SessionStatus.CAPTURING)
        assertTrue(result.isFailure)
    }

    @Test
    fun `next returns null instead of throwing for illegal move`() {
        assertNull(SessionStateMachine.next(SessionStatus.DONE, SessionStatus.CAPTURING))
        assertEquals(
            SessionStatus.CAPTURING,
            SessionStateMachine.next(SessionStatus.CREATED, SessionStatus.CAPTURING),
        )
    }

    @Test
    fun `requireRecovery only flags in-flight sessions`() {
        assertTrue(SessionStateMachine.requireRecovery(SessionStatus.CAPTURING))
        assertTrue(SessionStateMachine.requireRecovery(SessionStatus.RENDERING))
        assertFalse(SessionStateMachine.requireRecovery(SessionStatus.DONE))
        assertFalse(SessionStateMachine.requireRecovery(SessionStatus.FAILED))
    }
}
