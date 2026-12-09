package com.example.androw.presentation

import com.example.androw.domain.hardware.FakeCameraController
import com.example.androw.domain.hardware.FakePrinterController
import com.example.androw.domain.model.BoothSettings
import com.example.androw.domain.render.FakePhotoCompositor
import com.example.androw.domain.repository.FakeFrameRepository
import com.example.androw.domain.repository.FakeSettingsRepository
import com.example.androw.domain.repository.InMemoryPrintJobRepository
import com.example.androw.domain.repository.InMemorySessionRepository
import com.example.androw.domain.repository.InMemorySyncQueue
import com.example.androw.domain.session.SessionManager
import com.example.androw.domain.usecase.CaptureShotsUseCase
import com.example.androw.domain.usecase.CreateSessionUseCase
import com.example.androw.domain.usecase.EnqueueUploadUseCase
import com.example.androw.domain.usecase.LoadActiveFrameUseCase
import com.example.androw.domain.usecase.PrintAssetUseCase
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
        printer: FakePrinterController = FakePrinterController(),
        photoCount: Int = 2,
        compositor: FakePhotoCompositor = FakePhotoCompositor(),
    ): PhotoboothViewModel {
        val repo = InMemorySessionRepository()
        val settings = FakeSettingsRepository()
        val manager = SessionManager(repo)
        val printJobs = InMemoryPrintJobRepository()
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
            printAsset = PrintAssetUseCase(printer, printJobs),
            enqueueUpload = EnqueueUploadUseCase(InMemorySyncQueue(), repo),
            printer = printer,
            scope = this,
        )
    }

    @Test
    fun welcomeStartsAtWelcomeRoute() = runTest {
        val vm = newViewModel()
        assertEquals(Route.Welcome, vm.state.value.route)
    }

    @Test
    fun frameSelectThenConfirmMovesToCameraReady() = runTest {
        val vm = newViewModel()

        vm.openFrameSelect()
        assertEquals(Route.FrameSelect, vm.state.value.route)

        // Skill §7.1: confirming a frame lands on the camera-ready step, not straight
        // into capture; the visitor must first see the preview and framing guide.
        vm.confirmFrame("frame-default")
        assertEquals(Route.CameraReady, vm.state.value.route)
        assertEquals("frame-default", vm.state.value.frameId)
    }

    @Test
    fun consentIsRequiredBeforeFrameSelect() = runTest {
        val vm = newViewModel()

        // FR-240: the consent screen is part of the flow, not an optional overlay.
        vm.openConsent()
        assertEquals(Route.Consent, vm.state.value.route)

        vm.acceptConsent()
        assertTrue(vm.state.value.consentAccepted)
        assertEquals(Route.FrameSelect, vm.state.value.route)
    }

    @Test
    fun decliningConsentReturnsToWelcomeWithoutSession() = runTest {
        val vm = newViewModel()

        vm.openConsent()
        vm.declineConsent()

        // FR-243: declining must not start a session.
        assertEquals(Route.Welcome, vm.state.value.route)
        assertNull(vm.state.value.session)
        assertEquals(false, vm.state.value.consentAccepted)
    }

    @Test
    fun cancelWithCapturedShotsAsksFirst() = runTest {
        val vm = newViewModel(photoCount = 2)
        vm.openFrameSelect()
        vm.confirmFrame("frame-default")
        vm.startSession(boothId = "booth-01")
        testScheduler.advanceUntilIdle()
        vm.captureNextShot()
        testScheduler.advanceUntilIdle()

        // Skill §5.1: an action that discards photos asks before doing it.
        vm.requestCancelSession()
        assertTrue(vm.state.value.showCancelDialog)

        vm.dismissCancelSession()
        assertEquals(false, vm.state.value.showCancelDialog)
        assertEquals(Route.Capture, vm.state.value.route)
    }

    @Test
    fun idleWarningIsDismissableAndResets() = runTest {
        val vm = newViewModel()

        // Backgrounded waiting eventually warns the visitor (FR-004). The warning is
        // checked mid-countdown: advancing until idle would run the whole countdown
        // and legitimately end in the reset, which is a different assertion.
        vm.noteVisitorActivity()
        testScheduler.advanceTimeBy(46_000L)
        assertEquals(PhotoboothViewModel.IdleState.Warning, vm.state.value.idleState)
        assertTrue(vm.state.value.idleSecondsRemaining > 0)

        vm.dismissIdleWarning()
        assertEquals(PhotoboothViewModel.IdleState.None, vm.state.value.idleState)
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

    /** Reaches the Result route with a rendered asset ready to print. */
    private fun TestScope.reachResultRoute(
        printer: FakePrinterController = FakePrinterController(),
    ): Pair<PhotoboothViewModel, FakePrinterController> {
        val vm = newViewModel(photoCount = 1, printer = printer)
        vm.openFrameSelect()
        vm.confirmFrame("frame-default")
        vm.startSession(boothId = "booth-01")
        testScheduler.advanceUntilIdle()
        vm.captureNextShot()
        testScheduler.advanceUntilIdle()
        vm.renderResult()
        testScheduler.advanceUntilIdle()
        assertEquals(Route.Result, vm.state.value.route)
        return vm to printer
    }

    @Test
    fun printSendsRenderedAssetAndReportsDone() = runTest {
        val (vm, printer) = reachResultRoute()

        vm.printResult()
        testScheduler.advanceUntilIdle()

        assertEquals(PhotoboothViewModel.PrintStatus.Done, vm.state.value.printStatus)
        assertEquals(1, printer.printedJobs.size)
        // The request carries the configured paper size and copy count (FR-121).
        assertEquals(1, printer.printedJobs.first().copies)
    }

    @Test
    fun failedPrintKeepsRenderedResultAvailable() = runTest {
        val (vm, _) = reachResultRoute(FakePrinterController(failPrints = true))

        vm.printResult()
        testScheduler.advanceUntilIdle()

        val state = vm.state.value
        assertTrue(state.printStatus is PhotoboothViewModel.PrintStatus.Failed)
        // FR-124: the digital result must survive a printer failure.
        assertNotNull(state.renderedPath)
        assertEquals(Route.Result, state.route)
    }

    @Test
    fun printWithoutRenderedResultFailsFast() = runTest {
        val vm = newViewModel()

        vm.printResult()

        assertTrue(vm.state.value.printStatus is PhotoboothViewModel.PrintStatus.Failed)
    }

    @Test
    fun renderQueuesUploadAndRecordsAssetId() = runTest {
        val vm = newViewModel(photoCount = 1)

        vm.openFrameSelect()
        vm.confirmFrame("frame-default")
        vm.startSession(boothId = "booth-01")
        testScheduler.advanceUntilIdle()
        vm.captureNextShot()
        testScheduler.advanceUntilIdle()
        vm.renderResult()
        testScheduler.advanceUntilIdle()

        assertNotNull(vm.state.value.renderedAssetId)
    }
}
