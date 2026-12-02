package com.ferhatsanli.comapp

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import kotlin.math.cos
import kotlin.math.sin

/**
 * The ADB card's "restart the adb server" icon: a circular arrow around an Android head,
 * with a thin server box under it whose two LEDs sit at its right end. Every size is a
 * fraction of the icon's side, so it scales cleanly. [arrowTurn] turns only the arrow
 * (degrees), for the spinning state while a restart runs.
 */
internal object AdbRestartIcon {
    // The arrow: a ring with a gap at the top right; the head sits where the ring ends.
    const val RING_RADIUS = 0.43f
    const val RING_STROKE = 0.075f
    const val ARC_START = -40f       // degrees, clockwise from 3 o'clock
    const val ARC_SWEEP = 300f       // ends at 260 degrees, just left of 12 o'clock

    // The Android head: a half disc, two antennae, two eyes cut out of it.
    const val HEAD_RADIUS = 0.155f
    const val HEAD_CENTER_Y = 0.03f  // below the icon's center, so head and server sit centered
    const val EYE_RADIUS = 0.025f
    const val EYE_X = 0.065f
    const val EYE_Y = 0.065f         // above the head's flat edge

    // The server: a thin stadium outline under the head, two square LEDs at its right end.
    const val SERVER_WIDTH = 0.42f
    const val SERVER_HEIGHT = 0.11f
    const val SERVER_GAP = 0.04f     // between the head's flat edge and the server's top
    const val SERVER_STROKE = 0.035f
    const val LED_SIZE = 0.045f
    const val LED_SPACING = 0.025f
    const val LED_INSET = 0.045f     // from the server's right end to the outer LED
}

internal fun DrawScope.drawAdbRestartIcon(tint: Color, arrowTurn: Float = 0f) {
    val s = size.minDimension
    val c = center
    val i = AdbRestartIcon

    rotate(arrowTurn) {
        val r = i.RING_RADIUS * s
        val stroke = i.RING_STROKE * s
        drawArc(
            color = tint,
            startAngle = i.ARC_START,
            sweepAngle = i.ARC_SWEEP,
            useCenter = false,
            topLeft = Offset(c.x - r, c.y - r),
            size = Size(2 * r, 2 * r),
            style = Stroke(width = stroke, cap = StrokeCap.Round),
        )
        // Arrowhead at the end of the arc, pointing on clockwise.
        val end = Math.toRadians((i.ARC_START + i.ARC_SWEEP).toDouble())
        val p = Offset(c.x + r * cos(end).toFloat(), c.y + r * sin(end).toFloat())
        val along = Offset(-sin(end).toFloat(), cos(end).toFloat())
        val out = Offset(cos(end).toFloat(), sin(end).toFloat())
        val length = 0.17f * s
        val half = 0.13f * s
        drawPath(
            Path().apply {
                moveTo(p.x + along.x * length, p.y + along.y * length)
                lineTo(p.x + out.x * half, p.y + out.y * half)
                lineTo(p.x - out.x * half, p.y - out.y * half)
                close()
            },
            tint,
        )
    }

    // Head and eyes in their own layer, so the eyes can be cut out of the head.
    val headCenter = Offset(c.x, c.y + i.HEAD_CENTER_Y * s)
    val hr = i.HEAD_RADIUS * s
    drawContext.canvas.saveLayer(Rect(Offset.Zero, size), Paint())
    drawArc(tint, 180f, 180f, true, Offset(headCenter.x - hr, headCenter.y - hr), Size(2 * hr, 2 * hr))
    val antenna = 0.08f * s
    for (side in listOf(-1f, 1f)) {
        val angle = Math.toRadians(if (side < 0) 235.0 else 305.0)
        val from = Offset(headCenter.x + hr * 0.75f * cos(angle).toFloat(), headCenter.y + hr * 0.75f * sin(angle).toFloat())
        drawLine(
            tint,
            from,
            Offset(from.x + antenna * cos(angle).toFloat(), from.y + antenna * sin(angle).toFloat()),
            strokeWidth = 0.03f * s,
            cap = StrokeCap.Round,
        )
    }
    for (side in listOf(-1f, 1f)) {
        drawCircle(
            Color.Black,
            i.EYE_RADIUS * s,
            Offset(headCenter.x + side * i.EYE_X * s, headCenter.y - i.EYE_Y * s),
            blendMode = BlendMode.Clear,
        )
    }
    drawContext.canvas.restore()

    // The server box and its two LEDs.
    val w = i.SERVER_WIDTH * s
    val h = i.SERVER_HEIGHT * s
    val top = headCenter.y + i.SERVER_GAP * s
    val left = c.x - w / 2
    val serverStroke = i.SERVER_STROKE * s
    drawRoundRect(
        tint,
        Offset(left + serverStroke / 2, top + serverStroke / 2),
        Size(w - serverStroke, h - serverStroke),
        CornerRadius(h / 2, h / 2),
        style = Stroke(width = serverStroke),
    )
    val led = i.LED_SIZE * s
    val ledTop = top + (h - led) / 2
    val outerLeft = left + w - i.LED_INSET * s - led
    for (x in listOf(outerLeft, outerLeft - i.LED_SPACING * s - led)) {
        drawRect(tint, Offset(x, ledTop), Size(led, led))
    }
}
