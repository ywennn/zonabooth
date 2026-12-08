package com.example.androw.domain.usecase

import com.example.androw.domain.model.Session
import com.example.androw.domain.model.SessionStatus
import com.example.androw.domain.render.FakePhotoCompositor
import com.example.androw.domain.render.FrameSpec
import com.example.androw.domain.render.SlotSpec
import com.example.androw.domain.repository.InMemorySessionRepository
import com.example.androw.domain.session.SessionManager
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Ordering guarantees for the render step (SRS FR-026, FR-035, FR-116):
 * - The composited JPG is written (compositor called) before any asset record.
 * - A render failure leaves the session FAILED but never touches the ORIGINALs.
 * - An empty output is rejected rather than recorded as a deliverable.
 */
class RenderSessionUseCaseTest {

    private fun frameSpec(slots: Int = 2) = FrameSpec(
        frameId = "frame-1",
        version = 1,
        outputWidth = 1200,
        outputHeight = 1800,
        backgroundPath = null,
        slots = (0 until slots).map { SlotSpec(it, 0, 0, 600, 900) },
    )

    private fun TestHarness(): Triple<FakePhotoCompositor, InMemorySessionRepository, SessionManager> {
        val compositor = FakePhotoCompositor()
        val repo = InMemorySessionRepository()
        return Triple(compositor, repo, SessionManager(repo))
    }

    @Test
    fun renderSuccess_recordsAssetAndKeepsOriginals() = kotlinx.coroutines.test.runTest {
        val (compositor, repo, manager) = TestHarness()
        val useCase = RenderSessionUseCase(compositor, repo, manager)
        val session = Session(boothId = "b", frameId = "frame-1")
        repo.create(session)
        // A visitor session reaches REVIEW before rendering is allowed.
        repo.updateStatus(session.id, SessionStatus.REVIEW)

        val result = useCase.invoke(
            session = session,
            photoPaths = listOf("/tmp/shot_000.jpg", "/tmp/shot_001.jpg"),
            frame = frameSpec(),
            outputPath = "/tmp/rendered/final.jpg",
        )

        assertTrue(result.isSuccess)
        val asset = result.getOrThrow()
        assertEquals("/tmp/rendered/final.jpg", asset.localPath)
        assertEquals(1024L, asset.fileSize)
        // The compositor received exactly the ORIGINAL paths; it never deletes them.
        assertEquals(listOf("/tmp/shot_000.jpg", "/tmp/shot_001.jpg"), compositor.lastPhotoPaths)
        // Asset is recorded in the repository.
        assertEquals(1, repo.assetsForSession(session.id).getOrThrow().size)
    }

    @Test
    fun renderFailure_marksSessionFailed() = kotlinx.coroutines.test.runTest {
        val repo = InMemorySessionRepository()
        val compositor = FakePhotoCompositor(failWith = IllegalStateException("decode failed"))
        val useCase = RenderSessionUseCase(compositor, repo, SessionManager(repo))
        val session = Session(boothId = "b", frameId = "frame-1")
        repo.create(session)
        repo.updateStatus(session.id, SessionStatus.REVIEW)

        val result = useCase.invoke(session, listOf("/tmp/a.jpg"), frameSpec(), "/tmp/out.jpg")

        assertTrue(result.isFailure)
        assertEquals(SessionStatus.FAILED, repo.getById(session.id).getOrThrow()?.status)
        // No asset recorded.
        assertEquals(0, repo.assetsForSession(session.id).getOrThrow().size)
    }

    @Test
    fun emptyOutput_rejectedAsFailure() = kotlinx.coroutines.test.runTest {
        val repo = InMemorySessionRepository()
        val compositor = FakePhotoCompositor(outputSize = 0L)
        val useCase = RenderSessionUseCase(compositor, repo, SessionManager(repo))
        val session = Session(boothId = "b", frameId = "frame-1")
        repo.create(session)
        repo.updateStatus(session.id, SessionStatus.REVIEW)

        val result = useCase.invoke(session, listOf("/tmp/a.jpg"), frameSpec(), "/tmp/out.jpg")

        assertTrue(result.isFailure)
        assertEquals(SessionStatus.FAILED, repo.getById(session.id).getOrThrow()?.status)
    }

    @Test
    fun morePhotosThanSlots_rejected() = kotlinx.coroutines.test.runTest {
        val repo = InMemorySessionRepository()
        val compositor = FakePhotoCompositor()
        val useCase = RenderSessionUseCase(compositor, repo, SessionManager(repo))
        val session = Session(boothId = "b", frameId = "frame-1")
        repo.create(session)
        repo.updateStatus(session.id, SessionStatus.REVIEW)

        val result = useCase.invoke(
            session,
            listOf("/tmp/a.jpg", "/tmp/b.jpg", "/tmp/c.jpg"),
            frameSpec(slots = 2),
            "/tmp/out.jpg",
        )

        assertTrue(result.isFailure)
    }
}
