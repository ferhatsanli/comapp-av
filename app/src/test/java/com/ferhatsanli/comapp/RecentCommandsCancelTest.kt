package com.ferhatsanli.comapp

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class RecentCommandsCancelTest {
    @get:Rule
    val rule = createComposeRule()

    private fun command(status: String) = RecentCommand("cmd1", "SYSTEM_INFO", status, null, null, null, emptyList())

    @Test
    fun cancelAPendingCommand() {
        val cancelled = mutableListOf<String>()
        rule.setContent { CancelCommand(command("PENDING")) { cancelled += it } }
        rule.onNodeWithText("Cancel").performClick()
        assertEquals(listOf("cmd1"), cancelled)
    }

    @Test
    fun aClaimedCommandWarnsItMayHaveRun() {
        rule.setContent { CancelCommand(command("PROCESSING")) {} }
        rule.onNodeWithText("may already have happened", substring = true).assertExists()
        rule.onNodeWithText("Cancel").assertExists()
    }

    @Test
    fun noButtonOnceFinished() {
        rule.setContent {
            androidx.compose.foundation.layout.Column {
                for (status in listOf("SUCCESS", "FAILED", "CANCELLED")) CancelCommand(command(status)) {}
            }
        }
        rule.onNodeWithText("Cancel").assertDoesNotExist()
    }

    @Test
    fun cancelAllNeedsASecondTap() {
        var calls = 0
        rule.mainClock.autoAdvance = false  // the confirm window is timed; step the clock by hand
        rule.setContent { CancelAllUnfinished(3) { calls++ } }
        rule.mainClock.advanceTimeByFrame()
        rule.onNodeWithText("Cancel all unfinished (3)").performClick()
        rule.mainClock.advanceTimeBy(500)
        assertEquals("the first tap only asks", 0, calls)
        rule.onNodeWithText("Tap again to cancel 3").performClick()
        rule.mainClock.advanceTimeByFrame()
        assertEquals(1, calls)
    }

    @Test
    fun cancelAllForgetsTheFirstTapAfterAWhile() {
        var calls = 0
        rule.mainClock.autoAdvance = false
        rule.setContent { CancelAllUnfinished(2) { calls++ } }
        rule.mainClock.advanceTimeByFrame()
        rule.onNodeWithText("Cancel all unfinished (2)").performClick()
        rule.mainClock.advanceTimeBy(CANCEL_ALL_CONFIRM_MILLIS + 500)
        rule.onNodeWithText("Cancel all unfinished (2)").performClick()
        assertEquals(0, calls)
    }

    @Test
    fun cancelAllHiddenWhenNothingIsUnfinished() {
        rule.setContent { CancelAllUnfinished(0) {} }
        rule.onNodeWithTag("cancel_all").assertDoesNotExist()
    }
}
