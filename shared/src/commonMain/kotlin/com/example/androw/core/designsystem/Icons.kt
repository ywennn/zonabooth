package com.example.androw.core.designsystem

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Single icon set for the whole app (SKILL-ui-modern-photobooth 2.6).
 *
 * Drawn as vectors instead of pulling in an icon artifact: the kiosk needs a small,
 * fixed vocabulary, and hand-authored paths keep one consistent stroke weight and
 * join style - mixing icon packs is an explicit visual rule violation.
 *
 * Every icon is authored in a 24x24 viewport and scaled by the caller. Icons are
 * decorative: the surrounding label carries the meaning, so an icon never exposes
 * its own contentDescription. A caller that renders an icon as the only label must
 * put the description on its own clickable/semantic wrapper.
 */
enum class BoothIcon {
    Camera, Printer, Storage, Network, License, Cloud,
    Check, Warning, Error, Info,
    Retry, Download, QrCode, Play, Plus, Close, Trash, Duplicate, Pause,
    Settings, Frames, Sessions, Dashboard, Lock, ArrowBack,
}

@Composable
fun BoothIconView(
    icon: BoothIcon,
    modifier: Modifier = Modifier,
    size: Dp = PhotoboothSizes.iconSmall,
    tint: Color = LocalPhotoboothColors.current.textPrimary,
) {
    Canvas(modifier = modifier.then(Modifier.size(size))) {
        val u = this.size.minDimension / 24f
        val stroke = Stroke(width = 1.8f * u, cap = StrokeCap.Round)
        drawBoothIcon(icon, u, stroke, tint)
    }
}

/** Rounded outline box, authored in 24x24 units. */
private fun DrawScope.box(
    tint: Color, stroke: Stroke, u: Float,
    left: Float, top: Float, width: Float, height: Float, radius: Float = 2f,
) {
    drawRoundRect(
        color = tint,
        topLeft = Offset(left * u, top * u),
        size = Size(width * u, height * u),
        cornerRadius = CornerRadius(radius * u, radius * u),
        style = stroke,
    )
}

/** Polyline from flat 24x24 coordinate pairs. */
private fun DrawScope.lines(tint: Color, stroke: Stroke, u: Float, vararg pts: Float) {
    if (pts.size < 4) return
    val path = Path()
    path.moveTo(pts[0] * u, pts[1] * u)
    var i = 2
    while (i + 1 < pts.size) {
        path.lineTo(pts[i] * u, pts[i + 1] * u)
        i += 2
    }
    drawPath(path, tint, style = stroke)
}

/** Disc outline used by several glyphs. */
private fun DrawScope.ring(tint: Color, stroke: Stroke, u: Float, cx: Float, cy: Float, r: Float) {
    drawCircle(tint, radius = r * u, center = Offset(cx * u, cy * u), style = stroke)
}

private fun DrawScope.drawBoothIcon(icon: BoothIcon, u: Float, stroke: Stroke, tint: Color) {
    when (icon) {
        BoothIcon.Camera -> {
            box(tint, stroke, u, 2f, 7f, 20f, 13f, 3f)
            lines(tint, stroke, u, 9f, 7f, 12f, 4f, 15f, 7f)
            ring(tint, stroke, u, 12f, 13.5f, 3.5f)
        }
        BoothIcon.Printer -> {
            box(tint, stroke, u, 4f, 9f, 16f, 8f)
            lines(tint, stroke, u, 7f, 9f, 7f, 4f, 17f, 4f, 17f, 9f)
            lines(tint, stroke, u, 7f, 17f, 7f, 20f, 17f, 20f, 17f, 17f)
        }
        BoothIcon.Storage -> {
            box(tint, stroke, u, 3f, 5f, 18f, 14f)
            lines(tint, stroke, u, 3f, 12f, 21f, 12f)
            ring(tint, stroke, u, 7f, 8.5f, 1f)
        }
        BoothIcon.Network -> {
            lines(tint, stroke, u, 3f, 18f, 21f, 18f)
            lines(tint, stroke, u, 6f, 18f, 12f, 5f, 18f, 18f)
            lines(tint, stroke, u, 12f, 5f, 9f, 12f)
            lines(tint, stroke, u, 12f, 5f, 15f, 12f)
        }
        BoothIcon.License -> {
            box(tint, stroke, u, 3f, 6f, 18f, 12f)
            lines(tint, stroke, u, 7f, 10f, 12f, 10f)
            lines(tint, stroke, u, 7f, 14f, 10f, 14f)
        }
        BoothIcon.Cloud -> {
            lines(tint, stroke, u, 7f, 18f, 17f, 18f)
            lines(tint, stroke, u, 6f, 18f, 4.5f, 15f, 6.5f, 12f, 9.5f, 13f, 11f, 9f, 14f, 10f, 16f, 17.5f, 18f)
        }
        BoothIcon.Check -> lines(tint, stroke, u, 5f, 13f, 10f, 18f, 19f, 7f)
        BoothIcon.Warning -> {
            lines(tint, stroke, u, 12f, 4f, 3f, 19f, 21f, 19f, 12f, 4f)
            lines(tint, stroke, u, 12f, 10f, 12f, 14f)
            ring(tint, stroke, u, 12f, 17f, 0.3f)
        }
        BoothIcon.Error -> {
            ring(tint, stroke, u, 12f, 12f, 9f)
            lines(tint, stroke, u, 9f, 9f, 15f, 15f)
            lines(tint, stroke, u, 15f, 9f, 9f, 15f)
        }
        BoothIcon.Info -> {
            ring(tint, stroke, u, 12f, 12f, 9f)
            lines(tint, stroke, u, 12f, 11f, 12f, 16f)
            ring(tint, stroke, u, 12f, 8f, 0.3f)
        }
        BoothIcon.Retry -> {
            lines(tint, stroke, u, 20f, 12f, 18f, 7f, 14f, 5f, 10f, 5f, 6f, 7f, 4f, 12f, 6f, 17f, 10f, 19f, 14f, 19f, 18f, 17f, 20f, 12f)
            lines(tint, stroke, u, 20f, 12f, 16f, 12f)
        }
        BoothIcon.Download -> {
            lines(tint, stroke, u, 12f, 4f, 12f, 15f)
            lines(tint, stroke, u, 7f, 10f, 12f, 15f, 17f, 10f)
            lines(tint, stroke, u, 4f, 19f, 20f, 19f)
        }
        BoothIcon.QrCode -> {
            box(tint, stroke, u, 4f, 4f, 6f, 6f)
            box(tint, stroke, u, 14f, 4f, 6f, 6f)
            box(tint, stroke, u, 4f, 14f, 6f, 6f)
            lines(tint, stroke, u, 14f, 14f, 14f, 20f)
            lines(tint, stroke, u, 18f, 14f, 20f, 14f, 20f, 17f)
            lines(tint, stroke, u, 17f, 17f, 18f, 17f, 18f, 20f, 14f, 20f)
        }
        BoothIcon.Play -> lines(tint, stroke, u, 8f, 5f, 19f, 12f, 8f, 19f, 8f, 5f)
        BoothIcon.Plus -> {
            lines(tint, stroke, u, 12f, 5f, 12f, 19f)
            lines(tint, stroke, u, 5f, 12f, 19f, 12f)
        }
        BoothIcon.Close -> {
            lines(tint, stroke, u, 6f, 6f, 18f, 18f)
            lines(tint, stroke, u, 18f, 6f, 6f, 18f)
        }
        BoothIcon.Trash -> {
            lines(tint, stroke, u, 4f, 7f, 20f, 7f)
            lines(tint, stroke, u, 9f, 7f, 9f, 4f, 15f, 4f, 15f, 7f)
            lines(tint, stroke, u, 6f, 7f, 7f, 20f, 17f, 20f, 18f, 7f)
        }
        BoothIcon.Duplicate -> {
            box(tint, stroke, u, 4f, 4f, 12f, 12f)
            box(tint, stroke, u, 9f, 9f, 11f, 11f)
        }
        BoothIcon.Pause -> {
            lines(tint, stroke, u, 9f, 5f, 9f, 19f)
            lines(tint, stroke, u, 15f, 5f, 15f, 19f)
        }
        BoothIcon.Settings -> {
            ring(tint, stroke, u, 12f, 12f, 3.2f)
            lines(tint, stroke, u, 12f, 3f, 12f, 6f)
            lines(tint, stroke, u, 12f, 18f, 12f, 21f)
            lines(tint, stroke, u, 3f, 12f, 6f, 12f)
            lines(tint, stroke, u, 18f, 12f, 21f, 12f)
        }
        BoothIcon.Frames -> {
            box(tint, stroke, u, 3f, 5f, 18f, 14f, 3f)
            lines(tint, stroke, u, 3f, 15f, 9f, 9f, 13f, 13f, 16f, 10f, 21f, 15f)
        }
        BoothIcon.Sessions -> {
            box(tint, stroke, u, 3f, 4f, 18f, 16f)
            lines(tint, stroke, u, 3f, 9f, 21f, 9f)
            lines(tint, stroke, u, 8f, 13f, 10f, 13f)
        }
        BoothIcon.Dashboard -> {
            box(tint, stroke, u, 3f, 3f, 8f, 8f)
            box(tint, stroke, u, 13f, 3f, 8f, 8f)
            box(tint, stroke, u, 3f, 13f, 8f, 8f)
            box(tint, stroke, u, 13f, 13f, 8f, 8f)
        }
        BoothIcon.Lock -> {
            box(tint, stroke, u, 5f, 11f, 14f, 9f)
            lines(tint, stroke, u, 8f, 11f, 8f, 7f, 10f, 4f, 14f, 4f, 16f, 7f, 16f, 11f)
        }
        BoothIcon.ArrowBack -> {
            lines(tint, stroke, u, 20f, 12f, 4f, 12f)
            lines(tint, stroke, u, 10f, 6f, 4f, 12f, 10f, 18f)
        }
    }
}
