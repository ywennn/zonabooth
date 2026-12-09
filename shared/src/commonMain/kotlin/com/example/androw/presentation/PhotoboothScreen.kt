package com.example.androw.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.androw.core.designsystem.IdleWarningDialog
import com.example.androw.core.designsystem.LocalPhotoboothColors
import com.example.androw.presentation.operator.OperatorHostScreen
import com.example.androw.presentation.operator.OperatorViewModel
import com.example.androw.presentation.visitor.CameraReadyScreen
import com.example.androw.presentation.visitor.CaptureScreen
import com.example.androw.presentation.visitor.ConsentScreen
import com.example.androw.presentation.visitor.FrameSelectScreen
import com.example.androw.presentation.visitor.RenderingScreen
import com.example.androw.presentation.visitor.ResultScreen
import com.example.androw.presentation.visitor.ReviewScreen
import com.example.androw.presentation.visitor.VisitorDeliveryState
import com.example.androw.presentation.visitor.VisitorPrintState
import com.example.androw.presentation.visitor.WelcomeScreen

/**
 * Screen router for the visitor side of the kiosk (skill §7.1).
 *
 * The router is deliberately thin: it maps the ViewModel route onto a screen and
 * forwards events. No business rule lives here, so the same screens can be
 * previewed and tested with plain state.
 */
@Composable
fun PhotoboothScreen(
    viewModel: PhotoboothViewModel,
    operatorViewModel: OperatorViewModel? = null,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val colors = LocalPhotoboothColors.current

    Box(modifier = Modifier.fillMaxSize().background(colors.background)) {
        when (state.route) {
            PhotoboothViewModel.Route.Welcome -> WelcomeScreen(
                eventName = null,
                onStart = { viewModel.noteVisitorActivity(); viewModel.openConsent() },
                onOperatorLongPress = viewModel::openOperator,
            )
            PhotoboothViewModel.Route.Consent -> ConsentScreen(
                retentionDays = state.retentionDays,
                onAccept = viewModel::acceptConsent,
                onDecline = viewModel::declineConsent,
            )
            PhotoboothViewModel.Route.FrameSelect -> FrameSelectScreen(
                frameName = state.frameName,
                photoCount = state.photoCount,
                loading = state.busy,
                error = state.error,
                stepIndex = state.stepIndex,
                totalSteps = state.visitorFlowSteps,
                onConfirm = { viewModel.confirmFrame(state.frameId ?: "frame-default") },
                onBack = viewModel::backToWelcome,
            )
            PhotoboothViewModel.Route.CameraReady -> CameraReadyScreen(
                photoCount = state.photoCount,
                stepIndex = state.stepIndex,
                totalSteps = state.visitorFlowSteps,
                busy = state.busy,
                error = state.error,
                onStartCapture = { viewModel.startSession(state.boothId) },
                onBack = viewModel::backToFrameSelect,
            )
            PhotoboothViewModel.Route.Capture -> CaptureScreen(
                shotNumber = state.capturedCount + 1,
                photoCount = state.photoCount,
                countdownSeconds = state.countdownRemaining,
                busy = state.busy,
                error = state.error,
                showCancelDialog = state.showCancelDialog,
                onCapture = viewModel::captureNextShot,
                onCancelRequested = viewModel::requestCancelSession,
                onCancelConfirmed = viewModel::confirmCancelSession,
                onCancelDismissed = viewModel::dismissCancelSession,
            )

            PhotoboothViewModel.Route.Review -> ReviewScreen(
                shotCount = state.capturedPaths.size,
                stepIndex = state.stepIndex,
                totalSteps = state.visitorFlowSteps,
                busy = state.busy,
                error = state.error,
                onRetake = viewModel::retakeShot,
                onRetakeAll = viewModel::retakeAllShots,
                onRender = viewModel::renderResult,
            )
            PhotoboothViewModel.Route.Rendering -> RenderingScreen()
            PhotoboothViewModel.Route.Result -> ResultScreen(
                stepIndex = state.stepIndex,
                totalSteps = state.visitorFlowSteps,
                printCopies = state.printCopies,
                printState = when (state.printStatus) {
                    PhotoboothViewModel.PrintStatus.Idle -> VisitorPrintState.Idle
                    PhotoboothViewModel.PrintStatus.Printing -> VisitorPrintState.Printing
                    PhotoboothViewModel.PrintStatus.Done -> VisitorPrintState.Done
                    is PhotoboothViewModel.PrintStatus.Failed -> VisitorPrintState.Failed
                },
                printMessage = (state.printStatus as? PhotoboothViewModel.PrintStatus.Failed)?.message,
                deliveryState = if (state.shareUrl != null) {
                    VisitorDeliveryState.Ready
                } else {
                    VisitorDeliveryState.WaitingUpload
                },
                shareUrl = state.shareUrl,
                busy = state.busy,
                error = state.error,
                onPrint = viewModel::printResult,
                onFinish = viewModel::finishSession,
            )
            PhotoboothViewModel.Route.Operator -> OperatorHostScreen(
                viewModel = viewModel,
                operatorViewModel = operatorViewModel,
                onExitToVisitor = viewModel::backToWelcome,
            )
        }

        // Idle warning sits above every visitor screen (skill §4.3).
        if (state.idleState == PhotoboothViewModel.IdleState.Warning) {
            IdleWarningDialog(
                secondsRemaining = state.idleSecondsRemaining,
                title = "Masih di sini?",
                message = "Layar akan kembali ke awal dalam " +
                    "${state.idleSecondsRemaining} detik.",
                stayLabel = "Saya masih di sini",
                onStay = viewModel::dismissIdleWarning,
            )
        }
    }
}
