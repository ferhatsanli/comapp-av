package com.ferhatsanli.comapp.shared

import com.ferhatsanli.comapp.shared.WatchSignInProtocol.Reply
import com.ferhatsanli.comapp.shared.WatchSignInProtocol.WatchRequest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class WatchSignInProtocolTest {
    private val p = WatchSignInProtocol

    @Test
    fun requestRoundTrip() {
        val request = p.parseRequest(p.PATH_REQUEST, "watch-node", p.requestPayload("abc-123"))
        assertEquals(WatchRequest("watch-node", "abc-123"), request)
    }

    @Test
    fun requestOnOtherPathOrBadIdIsIgnored() {
        assertNull(p.parseRequest(p.PATH_TOKEN, "watch-node", p.requestPayload("abc")))
        assertNull(p.parseRequest(p.PATH_REQUEST, "", p.requestPayload("abc")))
        assertNull(p.parseRequest(p.PATH_REQUEST, "watch-node", ByteArray(0)))
        assertNull(p.parseRequest(p.PATH_REQUEST, "watch-node", "a\nb".toByteArray()))
    }

    @Test
    fun tokenGoesOnlyToTheRequestingNodeAndRoundTrips() {
        val out = p.tokenReply(WatchRequest("watch-node", "r1"), "eyJ.token.sig")
        assertEquals("watch-node", out.nodeId)
        assertEquals(p.PATH_TOKEN, out.path)
        val reply = p.parseReply(out.path, out.data)
        assertTrue(reply is Reply.Token)
        reply as Reply.Token
        assertEquals("r1", reply.requestId)
        assertEquals("eyJ.token.sig", reply.idToken)
    }

    @Test
    fun tokenNeverAppearsInToString() {
        val out = p.tokenReply(WatchRequest("n", "r1"), "secret-token")
        assertFalse(out.toString().contains("secret-token"))
        val reply = p.parseReply(out.path, out.data)!!
        assertFalse(reply.toString().contains("secret-token"))
    }

    @Test
    fun cancelRoundTrips() {
        val out = p.cancelReply(WatchRequest("watch-node", "r2"))
        assertEquals("watch-node", out.nodeId)
        assertEquals(p.PATH_CANCEL, out.path)
        assertEquals(Reply.Cancel("r2"), p.parseReply(out.path, out.data))
    }

    @Test
    fun malformedRepliesAreIgnored() {
        assertNull(p.parseReply(p.PATH_TOKEN, "r1".toByteArray()))
        assertNull(p.parseReply(p.PATH_TOKEN, "r1\n".toByteArray()))
        assertNull(p.parseReply(p.PATH_CANCEL, ByteArray(0)))
        assertNull(p.parseReply(p.PATH_REQUEST, p.requestPayload("r1")))
        assertNull(p.parseReply("/other", "r1".toByteArray()))
    }
}
