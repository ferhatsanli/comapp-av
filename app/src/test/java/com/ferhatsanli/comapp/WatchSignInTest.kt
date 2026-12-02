package com.ferhatsanli.comapp

import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.ferhatsanli.comapp.shared.WatchSignInProtocol
import com.ferhatsanli.comapp.shared.WatchSignInProtocol.WatchRequest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class WatchSignInTest {
    @get:Rule
    val rule = createComposeRule()

    private val payload = WatchSignInProtocol.requestPayload("r1")

    @Test
    fun requestIsShownWhenSignedInWithGoogle() {
        assertEquals(
            WatchRequest("watch", "r1"),
            WatchSignIn.incoming(WatchSignInProtocol.PATH_REQUEST, "watch", payload, listOf("firebase", "google.com")),
        )
    }

    @Test
    fun requestIsIgnoredWithoutGoogleOrOnOtherPaths() {
        assertNull(WatchSignIn.incoming(WatchSignInProtocol.PATH_REQUEST, "watch", payload, listOf("firebase")))
        assertNull(WatchSignIn.incoming(WatchSignInProtocol.PATH_TOKEN, "watch", payload, listOf("google.com")))
    }

    @Test
    fun dialogNamesTheAccountAndRunsTheButtons() {
        var confirmed = 0
        var cancelled = 0
        rule.setContent {
            WatchSignInDialog(
                email = "ceo@example.com",
                busy = false,
                failed = false,
                onCancel = { cancelled++ },
                onConfirm = { confirmed++ },
            )
        }
        rule.onNodeWithText("Sign in on your watch with ceo@example.com?").assertExists()
        rule.onNodeWithText("Sign in").performClick()
        rule.onNodeWithText("Cancel").performClick()
        assertEquals(1, confirmed)
        assertEquals(1, cancelled)
    }

    @Test
    fun busyDialogDisablesButtonsAndFailureShowsAMessage() {
        rule.setContent {
            WatchSignInDialog(email = "a@b.c", busy = true, failed = true, onCancel = {}, onConfirm = {})
        }
        rule.onNodeWithText("Sign in").assertIsNotEnabled()
        rule.onNodeWithText("Cancel").assertIsNotEnabled()
        rule.onNodeWithText("Could not get your Google sign-in for the watch. Please try again.").assertExists()
    }
}
