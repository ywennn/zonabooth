package com.example.androw.domain.usecase

import com.example.androw.domain.hardware.FakeCameraController
import com.example.androw.domain.repository.InMemorySessionRepository
import com.example.androw.domain.session.SessionManager
import com.example.androw.domain.model.Session
import com.example.androw.domain.model.SessionAssetType
import com.example.androw.domain.model.SessionStatus
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class CreateSessionUseCaseTest {

    @Test
    fun `create session persists row then moves to capturing`() = runTest {
        val repo = InMemorySessionRepository()
        val manager = SessionManager(repo)
        val useCase = CreateSessionUseCase(manager, repo)

        val result = useCase.invoke(Session(boothId = "booth-01", frameId = "frame-1"))
            .getOrThrow()

        assertEquals(SessionStatus.CAPTURING, result.status)
        assertEquals(SessionStatus.CAPTURING, repo.getById(result.id).getOrThrow()?.status)
        assertTrue(result.shareToken.isNotBlank())
    }
}

class RecordCapturedPhotoUseCaseTest {

    @Test
    fun `captured photo is stored as local-only original`() = runTest {
        val repo = InMemorySessionRepository()
        val manager = SessionManager(repo)
        val session = manager.create(
            Session(boothId = "booth-01", frameId = "frame-1"),
        ).getOrThrow()

        val asset = RecordCapturedPhotoUseCase(repo)
            .invoke(session.id, "path/original_0.jpg", shotIndex = 0, fileSize = 2048)
            .getOrThrow()

        assertEquals(SessionAssetType.ORIGINAL, asset.type)
        assertEquals("path/original_0.jpg", asset.localPath)
        assertEquals(null, asset.remotePath)
        assertEquals(1, repo.assetsForSession(session.id).getOrThrow().size)
    }
}

class CaptureShotsUseCaseTest {

    @Test
    fun `capture returns the local path from the adapter`() = runTest {
        val camera = FakeCameraController()
        camera.connect(com.example.androw.domain.model.DeviceConfig())
        val useCase = CaptureShotsUseCase(camera)

        val outcome = useCase.captureOne("session-1", shotIndex = 1).getOrThrow()

        assertEquals("session-1", outcome.sessionId)
        assertEquals(1, outcome.shotIndex)
        assertTrue(outcome.localPath.isNotBlank())
        assertEquals(1920, outcome.width)
    }

    @Test
    fun `capture failure propagates and does not fabricate a path`() = runTest {
        val camera = FakeCameraController(failCaptures = true)
        camera.connect(com.example.androw.domain.model.DeviceConfig())
        val useCase = CaptureShotsUseCase(camera)

        val result = useCase.captureOne("session-1", shotIndex = 0)

        assertTrue(result.isFailure)
    }

    @Test
    fun `capture on disconnected camera fails`() = runTest {
        val useCase = CaptureShotsUseCase(FakeCameraController())
        assertTrue(useCase.captureOne("session-1", shotIndex = 0).isFailure)
    }
}
