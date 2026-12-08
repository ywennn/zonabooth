package com.example.androw.presentation

import com.example.androw.domain.hardware.FakeCameraController
import com.example.androw.domain.model.BoothSettings
import com.example.androw.domain.render.FakePhotoCompositor
import com.example.androw.domain.repository.FakeFrameRepository
import com.example.androw.domain.repository.FakeSettingsRepository
import com.example.androw.domain.repository.InMemorySessionRepository
import com.example.androw.domain.session.SessionManager
import com.example.androw.domain.usecase.CaptureShotsUseCase
import com.example.androw.domain.usecase.CreateSessionUseCase
import com.example.androw.domain.usecase.LoadActiveFrameUseCase
import com.example.androw.domain.usecase.RecordCapturedPhotoUseCase
import com.example.androw.domain.usecase.RenderSessionUseCase
import com.example.androw.presentation.PhotoboothViewModel.Route
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * Drives the visitor flow (skill §7.1) through [PhotoboothViewModel] with
 * in-memory fakes and a TestScope: Welcome -> FrameSelect -> Capture -> Review
 * -> Result -> Welcome, plus retake and failure paths.
 */
class PhotoboothViewModelTest {

    private fun TestScope.newViewModel(
        camera: FakeCameraController = FakeCameraController(),
        photoCount: Int = 2,
        compositor: FakePhotoCompositor = FakePhotoCompositor(),
    ): PhotoboothViewModel {
        val repo = InMemorySessionRepository()
        val settings = FakeSettingsRepository()
        val manager = SessionManager(repo)
        // Drive photoCount through settings so the flow uses the configured value.
        kotlinx.coroutines.runBlocking {
            settings.updateSettings(BoothSettings(photoCount = photoCount))
        }
        return PhotoboothViewModel(
            camera = camera,
            createSession = CreateSessionUseCase(manager, repo),
            captureShots = CaptureShotsUseCase(camera),
            recordCapturedPhoto = RecordCapturedPhotoUseCase(repo),
            renderSession = RenderSessionUseCase(compositor, repo, manager),
            loadActiveFrame = LoadActiveFrameUseCase(FakeFrameRepository(slotCount = photoCount)),
            sessionManager = manager,
            settingsRepository = settings,
            scope = this,
        )
    }

    @Test
    fun welcomeStartsAtWelcomeRoute() = runTest {
        val vm = newViewModel()
        assertEquals(Route.Welcome, vm.state.value.route)
    }

    @Test
    fun frameSelectThenConfirmMovesToCapture() = runTest {
        val vm = newViewModel()

        vm.openFrameSelect()
        assertEquals(Route.FrameSelect, vm.state.value.route)

        vm.confirmFrame("frame-default")
        assertEquals(Route.Capture, vm.state.value.route)
        assertEquals("frame-default", vm.state.value.frameId)
    }

    @Test
    fun startWithoutFrameReportsError() = runTest {
        val vm = newViewModel()

        vm.startSession(boothId = "booth-01")
        testScheduler.advanceUntilIdle()

        assertNotNull(vm.state.value.error)
        assertNull(vm.state.value.session)
    }

    @Test
    fun startSessionCreatesSessionAfterFrameConfirmed() = runTest {
        val vm = newViewModel()

        vm.openFrameSelect()
        vm.confirmFrame("frame-default")
        vm.startSession(boothId = "booth-01")
        testScheduler.advanceUntilIdle()

        val state = vm.state.value
        assertNotNull(state.session)
        assertNull(state.error)
        assertEquals(0, state.capturedCount)
    }

    @Test
    fun capturingAllShotsMovesToReview() = runTest {
        val vm = newViewModel(photoCount = 2)

        vm.openFrameSelect()
        vm.confirmFrame("frame-default")
        vm.startSession(boothId = "booth-01")
        testScheduler.advanceUntilIdle()

        vm.captureNextShot()
        testScheduler.advanceUntilIdle()
        assertEquals(1, vm.state.value.capturedCount)
        assertEquals(Route.Capture, vm.state.value.route)

        vm.captureNextShot()
        testScheduler.advanceUntilIdle()
        assertEquals(2, vm.state.value.capturedCount)
        assertEquals(Route.Review, vm.state.value.route)
    }

    @Test
    fun failedCaptureSurfacesErrorAndKeepsCount() = runTest {
        val vm = newViewModel(camera = FakeCameraController(failCaptures = true))

        vm.openFrameSelect()
        vm.confirmFrame("frame-default")
        vm.startSession(boothId = "booth-01")
        testScheduler.advanceUntilIdle()

        vm.captureNextShot()
        testScheduler.advanceUntilIdle()

        assertEquals(0, vm.state.value.capturedCount)
        assertNotNull(vm.state.value.error)
    }

    @Test
    fun retakeRemovesShotAndReturnsToCapture() = runTest {
        val vm = newViewModel(photoCount = 2)

        vm.openFrameSelect()
        vm.confirmFrame("frame-default")
        vm.startSession(boothId = "booth-01")
        testScheduler.advanceUntilIdle()
        vm.captureNextShot()
        testScheduler.advanceUntilIdle()

        vm.retakeShot(0)

        assertEquals(0, vm.state.value.capturedCount)
        assertTrue(vm.state.value.capturedPaths.isEmpty())
        assertEquals(Route.Capture, vm.state.value.route)
    }

    @Test
    fun renderProducesRenderedPathOnResultRoute() = runTest {
        val compositor = FakePhotoCompositor()
        val vm = newViewModel(photoCount = 1, compositor = compositor)

        vm.openFrameSelect()
        vm.confirmFrame("frame-default")
        vm.startSession(boothId = "booth-01")
        testScheduler.advanceUntilIdle()
        vm.captureNextShot()
        testScheduler.advanceUntilIdle()
        assertEquals(Route.Review, vm.state.value.route)

        vm.renderResult()
        testScheduler.advanceUntilIdle()

        val state = vm.state.value
        assertEquals(Route.Result, state.route)
        assertNotNull(state.renderedPath)
        assertNull(state.error)
        assertEquals(1, compositor.renderedOutputs.size)
    }

    @Test
    fun finishSessionResetsToWelcome() = runTest {
        val vm = newViewModel(photoCount = 1)

        vm.openFrameSelect()
        vm.confirmFrame("frame-default")
        vm.startSession(boothId = "booth-01")
        testScheduler.advanceUntilIdle()

        vm.finishSession()
        testScheduler.advanceUntilIdle()

        val state = vm.state.value
        assertEquals(Route.Welcome, state.route)
        assertNull(state.session)
        assertNull(state.frameId)
        assertTrue(state.capturedPaths.isEmpty())
    }

    @Test
    fun operatorNavigation() = runTest {
        val vm = newViewModel()

        vm.openOperator()
        assertEquals(Route.Operator, vm.state.value.route)
        vm.backToWelcome()
        assertEquals(Route.Welcome, vm.state.value.route)
    }
}
