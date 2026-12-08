package com.example.androw.presentation

import com.example.androw.domain.hardware.FakeCameraController
import com.example.androw.domain.repository.SettingsRepository
import com.example.androw.domain.session.SessionManager
import com.example.androw.domain.usecase.CaptureShotsUseCase
import com.example.androw.domain.usecase.CreateSessionUseCase
import com.example.androw.domain.usecase.RecordCapturedPhotoUseCase
import com.example.androw.presentation.PhotoboothViewModel.Route
import com.example.androw.domain.repository.FakeSettingsRepository
import com.example.androw.domain.repository.InMemorySessionRepository
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

/**
 * Drives the visitor capture flow through [PhotoboothViewModel] using in-memory
 * fakes and a [TestScope], so the UI milestone is verified without Android or a
 * real camera (ARCHITECTURE_SESSION §12 step 4).
 */
class PhotoboothViewModelTest {

    private fun TestScope.newViewModel(
        camera: FakeCameraController = FakeCameraController(),
    ): PhotoboothViewModel {
        val repo = InMemorySessionRepository()
        val settings = FakeSettingsRepository()
        return PhotoboothViewModel(
            camera = camera,
            createSession = CreateSessionUseCase(SessionManager(repo), repo),
            captureShots = CaptureShotsUseCase(camera),
            recordCapturedPhoto = RecordCapturedPhotoUseCase(repo),
            settingsRepository = settings,
            scope = this,
        )
    }

    @Test
    fun startSession_movesToCaptureRoute() = runTest {
        val vm = newViewModel()

        vm.startSession(boothId = "booth-01", frameId = "frame-1")
        testScheduler.advanceUntilIdle()

        val state = vm.state.value
        assertEquals(Route.Capture, state.route)
        assertNotNull(state.session)
        assertEquals(0, state.capturedCount)
        assertNull(state.error)
    }

    @Test
    fun captureRecordsShotAndAdvancesCount() = runTest {
        val vm = newViewModel()

        vm.startSession(boothId = "booth-01", frameId = "frame-1")
        testScheduler.advanceUntilIdle()
        assertEquals(0, vm.state.value.capturedCount)

        vm.captureNextShot()
        testScheduler.advanceUntilIdle()

        val state = vm.state.value
        assertEquals(1, state.capturedCount)
        assertNull(state.error)
    }

    @Test
    fun failedCaptureSurfacesErrorAndKeepsCount() = runTest {
        val vm = newViewModel(camera = FakeCameraController(failCaptures = true))

        vm.startSession(boothId = "booth-01", frameId = "frame-1")
        testScheduler.advanceUntilIdle()

        vm.captureNextShot()
        testScheduler.advanceUntilIdle()

        val state = vm.state.value
        assertEquals(0, state.capturedCount)
        assertNotNull(state.error)
    }

    @Test
    fun openOperatorAndBackNavigates() = runTest {
        val vm = newViewModel()

        assertEquals(Route.Welcome, vm.state.value.route)
        vm.openOperator()
        assertEquals(Route.Operator, vm.state.value.route)
        vm.backToWelcome()
        assertEquals(Route.Welcome, vm.state.value.route)
    }
}
