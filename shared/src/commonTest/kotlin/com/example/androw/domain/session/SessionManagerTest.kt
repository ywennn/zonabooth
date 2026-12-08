package com.example.androw.domain.session

import com.example.androw.domain.model.Session
import com.example.androw.domain.model.SessionStatus
import com.example.androw.domain.repository.InMemorySessionRepository
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class SessionManagerTest {

    private fun newSession(id: String = "session-1") = Session(
        id = id,
        boothId = "booth-01",
        frameId = "frame-1",
    )

    @Test
    fun `transition persists new status to repository`() = runTest {
        val repo = InMemorySessionRepository()
        val manager = SessionManager(repo)
        val session = newSession()

        manager.create(session).getOrThrow()
        manager.transition(session.id, SessionStatus.CAPTURING).getOrThrow()

        val stored = repo.getById(session.id).getOrThrow()
        assertEquals(SessionStatus.CAPTURING, stored?.status)
    }

    @Test
    fun `illegal transition is rejected and stored status is unchanged`() = runTest {
        val repo = InMemorySessionRepository()
        val manager = SessionManager(repo)
        val session = newSession()

        manager.create(session).getOrThrow()
        val result = manager.transition(session.id, SessionStatus.DONE)

        assertTrue(result.isFailure)
        val stored = repo.getById(session.id).getOrThrow()
        assertEquals(SessionStatus.CREATED, stored?.status)
    }

    @Test
    fun `transition on missing session fails`() = runTest {
        val manager = SessionManager(InMemorySessionRepository())
        val result = manager.transition("missing", SessionStatus.CAPTURING)
        assertTrue(result.isFailure)
    }

    @Test
    fun `complete stamps completedAt from the injected clock`() = runTest {
        val repo = InMemorySessionRepository()
        val fixedNow = 1_700_000_000_000L
        val manager = SessionManager(repo) { fixedNow }

        val session = newSession()
        manager.create(session).getOrThrow()
        manager.transition(session.id, SessionStatus.CAPTURING).getOrThrow()
        manager.transition(session.id, SessionStatus.REVIEW).getOrThrow()
        manager.transition(session.id, SessionStatus.RENDERING).getOrThrow()
        val done = manager.complete(session.id).getOrThrow()

        assertEquals(SessionStatus.DONE, done.status)
        assertEquals(fixedNow, done.completedAt)
        assertEquals(fixedNow, repo.getById(session.id).getOrThrow()?.completedAt)
    }

    @Test
    fun `camera disconnect pauses and reconnect resumes`() = runTest {
        val repo = InMemorySessionRepository()
        val manager = SessionManager(repo)
        val session = newSession()

        manager.create(session).getOrThrow()
        manager.transition(session.id, SessionStatus.CAPTURING).getOrThrow()

        val paused = manager.pauseForCameraDisconnect(session.id).getOrThrow()
        assertEquals(SessionStatus.PAUSED, paused.status)

        val resumed = manager.resumeFromPause(session.id).getOrThrow()
        assertEquals(SessionStatus.CAPTURING, resumed.status)
    }

    @Test
    fun `recoverUnfinished flags in-flight sessions only`() = runTest {
        val repo = InMemorySessionRepository()
        val manager = SessionManager(repo)

        val active = newSession("active")
        val finished = newSession("finished")

        manager.create(active).getOrThrow()
        manager.transition(active.id, SessionStatus.CAPTURING).getOrThrow()

        manager.create(finished).getOrThrow()
        manager.transition(finished.id, SessionStatus.CAPTURING).getOrThrow()
        manager.transition(finished.id, SessionStatus.REVIEW).getOrThrow()
        manager.transition(finished.id, SessionStatus.RENDERING).getOrThrow()
        manager.complete(finished.id).getOrThrow()

        val flagged = manager.recoverUnfinished().getOrThrow()

        assertEquals(1, flagged)
        assertEquals(
            SessionStatus.RECOVERY_REQUIRED,
            repo.getById("active").getOrThrow()?.status,
        )
        assertEquals(SessionStatus.DONE, repo.getById("finished").getOrThrow()?.status)
    }

    @Test
    fun `recovery is idempotent - recovered sessions are not re-flagged`() = runTest {
        val repo = InMemorySessionRepository()
        val manager = SessionManager(repo)
        val session = newSession()

        manager.create(session).getOrThrow()
        manager.transition(session.id, SessionStatus.CAPTURING).getOrThrow()
        manager.transition(session.id, SessionStatus.REVIEW).getOrThrow()
        manager.transition(session.id, SessionStatus.RENDERING).getOrThrow()

        // First run flags the one in-flight session.
        assertEquals(1, manager.recoverUnfinished().getOrThrow())

        // Second run is idempotent: it is now RECOVERY_REQUIRED (not an active
        // state), so nothing new is flagged.
        assertEquals(0, manager.recoverUnfinished().getOrThrow())

        // Its status is stable at RECOVERY_REQUIRED.
        assertEquals(
            SessionStatus.RECOVERY_REQUIRED,
            repo.getById(session.id).getOrThrow()?.status,
        )
    }
}
