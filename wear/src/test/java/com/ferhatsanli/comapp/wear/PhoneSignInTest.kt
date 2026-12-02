package com.ferhatsanli.comapp.wear

import com.ferhatsanli.comapp.shared.WatchSignInProtocol
import com.ferhatsanli.comapp.shared.WatchSignInProtocol.WatchRequest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PhoneSignInTest {
    private val waiting = PhoneSignInState.Waiting("r1", setOf("phone"), sentAtMillis = 1_000L)

    @Test
    fun noPhoneNodeMeansNoPhone() {
        assertEquals(PhoneSignInState.NoPhone, PhoneSignIn.sent("r1", emptySet(), 0L))
    }

    @Test
    fun sentToPhoneWaits() {
        assertEquals(waiting, PhoneSignIn.sent("r1", setOf("phone"), 1_000L))
        assertTrue(PhoneSignIn.busy(waiting))
    }

    @Test
    fun timeoutAfterSixtySeconds() {
        assertEquals(waiting, PhoneSignIn.tick(waiting, 1_000L + 59_999L))
        assertEquals(PhoneSignInState.NoAnswer, PhoneSignIn.tick(waiting, 1_000L + 60_000L))
        assertFalse(PhoneSignIn.busy(PhoneSignInState.NoAnswer))
    }

    @Test
    fun timeoutDoesNotTouchOtherStates() {
        assertEquals(PhoneSignInState.SigningIn, PhoneSignIn.tick(PhoneSignInState.SigningIn, Long.MAX_VALUE))
        assertEquals(PhoneSignInState.Idle, PhoneSignIn.tick(PhoneSignInState.Idle, Long.MAX_VALUE))
    }

    @Test
    fun tokenFromThePhoneSignsIn() {
        val out = WatchSignInProtocol.tokenReply(WatchRequest("phone", "r1"), "secret-id-token")
        val step = PhoneSignIn.received(waiting, out.path, "phone", out.data)
        assertEquals(PhoneSignInState.SigningIn, step.state)
        assertEquals("secret-id-token", step.idToken)
        assertFalse(step.toString().contains("secret-id-token"))
    }

    @Test
    fun cancelFromThePhone() {
        val out = WatchSignInProtocol.cancelReply(WatchRequest("phone", "r1"))
        val step = PhoneSignIn.received(waiting, out.path, "phone", out.data)
        assertEquals(PhoneSignInState.CancelledOnPhone, step.state)
        assertNull(step.idToken)
    }

    @Test
    fun answersFromOtherNodesOrOldRequestsAreIgnored() {
        val otherNode = WatchSignInProtocol.tokenReply(WatchRequest("stranger", "r1"), "tok")
        assertEquals(waiting, PhoneSignIn.received(waiting, otherNode.path, "stranger", otherNode.data).state)
        val oldRequest = WatchSignInProtocol.tokenReply(WatchRequest("phone", "r0"), "tok")
        val step = PhoneSignIn.received(waiting, oldRequest.path, "phone", oldRequest.data)
        assertEquals(waiting, step.state)
        assertNull(step.idToken)
    }

    @Test
    fun answerAfterTimeoutIsIgnored() {
        val out = WatchSignInProtocol.tokenReply(WatchRequest("phone", "r1"), "tok")
        val step = PhoneSignIn.received(PhoneSignInState.NoAnswer, out.path, "phone", out.data)
        assertEquals(PhoneSignInState.NoAnswer, step.state)
        assertNull(step.idToken)
    }

    @Test
    fun resendsComeEveryFewSecondsUntilTheTimeout() {
        assertEquals(3_000L, PhoneSignIn.nextWakeDelay(waiting, 1_000L))
        assertEquals(3_000L, PhoneSignIn.nextWakeDelay(waiting, 1_000L + 50_000L))
        // The last wake-up is the timeout itself, not a resend after it.
        assertEquals(1_000L, PhoneSignIn.nextWakeDelay(waiting, 1_000L + 59_000L))
        assertEquals(0L, PhoneSignIn.nextWakeDelay(waiting, 1_000L + 61_000L))
        assertNull(PhoneSignIn.nextWakeDelay(PhoneSignInState.NoAnswer, 0L))
        assertNull(PhoneSignIn.nextWakeDelay(PhoneSignInState.SigningIn, 0L))
    }

    @Test
    fun resendKeepsTheRequestAndAddsNewlyReachedNodes() {
        val resent = PhoneSignIn.resent(waiting, "r1", setOf("phone2"))
        assertEquals(PhoneSignInState.Waiting("r1", setOf("phone", "phone2"), 1_000L), resent)
        // A phone found only by a resend can answer.
        val out = WatchSignInProtocol.cancelReply(WatchRequest("phone2", "r1"))
        assertEquals(PhoneSignInState.CancelledOnPhone, PhoneSignIn.received(resent, out.path, "phone2", out.data).state)
        // No phone reachable right now: keep waiting, the timeout still counts from the first send.
        assertEquals(waiting, PhoneSignIn.resent(waiting, "r1", emptySet()))
    }

    @Test
    fun lateResendResultDoesNotChangeAnotherState() {
        assertEquals(PhoneSignInState.NoAnswer, PhoneSignIn.resent(PhoneSignInState.NoAnswer, "r1", setOf("phone")))
        assertEquals(waiting, PhoneSignIn.resent(waiting, "r0", setOf("phone2")))
    }
}
