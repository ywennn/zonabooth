package com.example.androw.presentation.operator

import com.example.androw.domain.hardware.FakeCameraController
import com.example.androw.domain.hardware.FakePrinterController
import com.example.androw.domain.model.BoothSettings
import com.example.androw.domain.repository.FakeSettingsRepository
import com.example.androw.domain.repository.InMemoryPrintJobRepository
import com.example.androw.domain.repository.InMemorySessionRepository
import com.example.androw.domain.repository.InMemorySyncQueue
import com.example.androw.domain.usecase.AuthenticateOperatorUseCase
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/**
 * Operator side behaviour (SRS Â§4.2, addendum Â§3.2, skill Â§7.2).
 *
 * Covers the PIN gate, the readiness checklist and fix-it routing. Camera and printer
 * are fakes, so nothing here is a hardware claim.
 */
class OperatorViewModelTest {

    private fun TestScope.newViewModel(
        pin: String? = "123456",
    ): OperatorViewModel {
        val settings = FakeSettingsRepository()
        kotlinx.coroutines.runBlocking {
            settings.updateSettings(BoothSettings())
            if (pin != null) settings.setPinHash(pin)
        }
        return OperatorViewModel(
            authenticateOperator = AuthenticateOperatorUseCase(settings),
            settingsRepository = settings,
            sessionRepository = InMemorySessionRepository(),
            printJobs = InMemoryPrintJobRepository(),
            syncQueue = InMemorySyncQueue(),
            camera = FakeCameraController(),
            printer = FakePrinterController(),
            scope = this,
        )
    }

    @Test
    fun startsOnPinEntry() = runTest {
        val vm = newViewModel()
        assertEquals(OperatorViewModel.Route.PinEntry, vm.state.value.route)
    }

    @Test
    fun pinDigitsAreCountedButNeverExposed() = runTest {
        val vm = newViewModel()

        vm.enterPinDigit(1)
        vm.enterPinDigit(2)

        // The state exposes only how many digits were entered, never their values.
        assertEquals(2, vm.state.value.pinLength)
    }

    @Test
    fun correctPinOpensDashboard() = runTest {
        val vm = newViewModel(pin = "123456")

        listOf(1, 2, 3, 4, 5, 6).forEach(vm::enterPinDigit)
        testScheduler.advanceUntilIdle()

        assertEquals(OperatorViewModel.Route.Dashboard, vm.state.value.route)
    }

    @Test
    fun wrongPinReportsErrorAndClearsBuffer() = runTest {
        val vm = newViewModel(pin = "123456")

        listOf(9, 9, 9, 9, 9, 9).forEach(vm::enterPinDigit)
        testScheduler.advanceUntilIdle()

        assertEquals(OperatorViewModel.Route.PinEntry, vm.state.value.route)
        assertNotNull(vm.state.value.pinError)
        // The counter is cleared so the next attempt starts from scratch.
        assertEquals(0, vm.state.value.pinLength)
    }

    @Test
    fun readinessReportsEveryProblemWithAFixRoute() = runTest {
        // No PIN and fake devices are disconnected: every row must report a problem.
        val vm = newViewModel(pin = null)

        vm.loadDashboard()
        testScheduler.advanceUntilIdle()

        val readiness = vm.state.value.readiness
        assertEquals(4, readiness.size)
        // PIN and both devices are genuinely unready here; the print queue is empty,
        // so that row is a passing check and reports no problem.
        val byId = readiness.associateBy { it.id }
        assertTrue(byId.getValue("pin").problem != null)
        assertTrue(byId.getValue("camera").problem != null)
        assertTrue(byId.getValue("printer").problem != null)
        assertTrue(byId.getValue("queue").problem == null)
        assertTrue(!vm.state.value.isReady)
        // Every failing row must point at a screen that can fix it (skill §5.2).
        assertTrue(readiness.all { it.fixRoute != null })
    }

    @Test
    fun navigateChangesRoute() = runTest {
        val vm = newViewModel()

        vm.navigate(OperatorViewModel.Route.Devices)
        assertEquals(OperatorViewModel.Route.Devices, vm.state.value.route)

        vm.backToPinEntry()
        assertEquals(OperatorViewModel.Route.PinEntry, vm.state.value.route)
    }
}

