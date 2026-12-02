package com.ferhatsanli.comapp

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.dp
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import kotlin.math.cos
import kotlin.math.sin

/** Real pixels of the restart icon: every part is where it should be, and the gap turns with the arrow. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class AdbRestartIconTest {
    @get:Rule
    val rule = createComposeRule()

    private fun draw(turn: Float = 0f): android.graphics.Bitmap {
        rule.setContent {
            Canvas(Modifier.size(120.dp).background(Color.White).testTag("icon")) { drawAdbRestartIcon(Color.Black, turn) }
        }
        return rule.onNodeWithTag("icon").captureToImage().asAndroidBitmap()
    }

    private fun android.graphics.Bitmap.inked(fx: Float, fy: Float): Boolean {
        val pixel = getPixel(((0.5f + fx) * width).toInt(), ((0.5f + fy) * height).toInt())
        return android.graphics.Color.red(pixel) < 100
    }

    private fun onRing(degrees: Double) = Pair(
        (AdbRestartIcon.RING_RADIUS * cos(Math.toRadians(degrees))).toFloat(),
        (AdbRestartIcon.RING_RADIUS * sin(Math.toRadians(degrees))).toFloat(),
    )

    @Test
    fun everyPartIsDrawn() {
        val icon = draw()
        val i = AdbRestartIcon
        val headY = i.HEAD_CENTER_Y
        assertTrue("ring on the left", icon.inked(-i.RING_RADIUS, 0f))
        val (gx, gy) = onRing(305.0)
        assertTrue("gap at the top right", !icon.inked(gx, gy))
        assertTrue("head between the eyes", icon.inked(0f, headY - 0.03f))
        assertTrue("left eye cut out", !icon.inked(-i.EYE_X, headY - i.EYE_Y))
        assertTrue("right eye cut out", !icon.inked(i.EYE_X, headY - i.EYE_Y))
        assertTrue("nothing above the head's center line on the sides", !icon.inked(-0.25f, headY - 0.02f))
        val serverMid = headY + i.SERVER_GAP + i.SERVER_HEIGHT / 2
        val outerLed = i.SERVER_WIDTH / 2 - i.LED_INSET - i.LED_SIZE / 2
        assertTrue("outer LED", icon.inked(outerLed, serverMid))
        assertTrue("inner LED", icon.inked(outerLed - i.LED_SPACING - i.LED_SIZE, serverMid))
        assertTrue("space between the LEDs", !icon.inked(outerLed - i.LED_SIZE / 2 - i.LED_SPACING / 2, serverMid))
        assertTrue("the server is hollow", !icon.inked(-0.05f, serverMid))
        assertTrue("server outline, top edge", icon.inked(0f, headY + i.SERVER_GAP + i.SERVER_STROKE / 2))
        assertTrue("server outline, left end", icon.inked(-i.SERVER_WIDTH / 2 + i.SERVER_STROKE / 2, serverMid))
    }

    @Test
    fun theGapTurnsWithTheArrow() {
        val icon = draw(turn = 180f)
        val (gx, gy) = onRing(125.0)
        assertTrue("gap turned to the bottom left", !icon.inked(gx, gy))
        val (ox, oy) = onRing(305.0)
        assertTrue("ring where the gap was", icon.inked(ox, oy))
        assertTrue("head stays still", icon.inked(0f, AdbRestartIcon.HEAD_CENTER_Y - 0.03f))
    }
}
