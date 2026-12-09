package com.example.androw.core.designsystem

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

/**
 * Hidden operator entrance (skill §7.2): a long-press on a quiet corner target.
 *
 * Two rules make this safe on a kiosk:
 * - It is not labelled and not focusable, so a visitor does not discover it by
 *   reading or by tabbing through the screen.
 * - It requires a deliberate 3 s hold, which accidental palm or sleeve contact on a
 *   tablet edge will not reach.
 *
 * While held, a ring fills so the operator gets feedback without the entrance being
 * obvious to a visitor. Releasing early cancels: the callback only fires once the
 * hold has actually completed.
 */
@Composable
fun OperatorEntryTarget(
    onLongPress: () -> Unit,
    modifier: Modifier = Modifier,
    holdMillis: Long = 3_000L,
) {
    val colors = LocalPhotoboothColors.current
    var holding by remember { mutableStateOf(false) }
    var progress by remember { mutableStateOf(0f) }

    // The countdown runs in a LaunchedEffect so it is tied to composition rather
    // than to a gesture callback that cannot launch coroutines directly.
    LaunchedEffect(holding) {
        if (!holding) {
            progress = 0f
            return@LaunchedEffect
        }
        val step = 50L
        var elapsed = 0L
        while (elapsed < holdMillis) {
            delay(step)
            elapsed += step
            progress = (elapsed.toFloat() / holdMillis).coerceIn(0f, 1f)
        }
        holding = false
        progress = 0f
        onLongPress()
    }

    val ring by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(durationMillis = 60),
        label = "operatorHoldRing",
    )

    Box(
        modifier = modifier
            .size(96.dp)
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = {
                        holding = true
                        tryAwaitRelease()
                        holding = false
                    },
                )
            },
    ) {
        if (ring > 0f) {
            Canvas(Modifier.size(96.dp)) {
                val radius = size.minDimension / 2f - 4f
                drawCircle(
                    color = colors.accent.copy(alpha = 0.20f),
                    radius = radius,
                    center = Offset(size.width / 2f, size.height / 2f),
                )
                drawArc(
                    color = colors.accent,
                    startAngle = -90f,
                    sweepAngle = 360f * ring,
                    useCenter = false,
                    topLeft = Offset(4f, 4f),
                    size = androidx.compose.ui.geometry.Size(radius * 2f, radius * 2f),
                    style = Stroke(width = 4f),
                )
            }
        }
    }
}
