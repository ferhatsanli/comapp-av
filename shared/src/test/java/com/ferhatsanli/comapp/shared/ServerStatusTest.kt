package com.ferhatsanli.comapp.shared

import com.ferhatsanli.comapp.shared.ServerStatusRules.FRESH_MILLIS
import com.ferhatsanli.comapp.shared.ServerStatusRules.status
import org.junit.Assert.assertEquals
import org.junit.Test

class ServerStatusTest {
    private val now = 1_800_000_000_000L

    @Test
    fun freshReportWhileConnectedIsOnline() {
        assertEquals(ServerStatus.ONLINE, status(FirebaseLink.CONNECTED, now - 60_000, now))
        assertEquals(ServerStatus.ONLINE, status(FirebaseLink.CONNECTED, now - FRESH_MILLIS + 1, now))
        // A report slightly ahead of our server-time estimate is still fresh.
        assertEquals(ServerStatus.ONLINE, status(FirebaseLink.CONNECTED, now + 2_000, now))
    }

    @Test
    fun staleOrMissingReportIsOffline() {
        assertEquals(ServerStatus.OFFLINE, status(FirebaseLink.CONNECTED, now - FRESH_MILLIS, now))
        assertEquals(ServerStatus.OFFLINE, status(FirebaseLink.CONNECTED, now - 10 * 60_000, now))
        assertEquals(ServerStatus.OFFLINE, status(FirebaseLink.CONNECTED, null, now))
    }

    @Test
    fun disconnectedIsOfflineEvenWithAFreshReportOrAPendingCommand() {
        assertEquals(ServerStatus.OFFLINE, status(FirebaseLink.DISCONNECTED, now - 1_000, now))
        assertEquals(ServerStatus.OFFLINE, status(FirebaseLink.DISCONNECTED, now - 1_000, now, "PENDING"))
    }

    @Test
    fun connectingIsBusy() {
        assertEquals(ServerStatus.BUSY, status(FirebaseLink.CONNECTING, null, now))
        assertEquals(ServerStatus.BUSY, status(FirebaseLink.CONNECTING, now - 1_000, now))
    }

    @Test
    fun pendingOrProcessingCommandIsBusy() {
        assertEquals(ServerStatus.BUSY, status(FirebaseLink.CONNECTED, now - 1_000, now, "PENDING"))
        assertEquals(ServerStatus.BUSY, status(FirebaseLink.CONNECTED, null, now, "PROCESSING"))
        assertEquals(ServerStatus.ONLINE, status(FirebaseLink.CONNECTED, now - 1_000, now, "SUCCESS"))
        assertEquals(ServerStatus.ONLINE, status(FirebaseLink.CONNECTED, now - 1_000, now, "FAILED"))
    }

    @Test
    fun serverNowAddsTheOffset() {
        assertEquals(1_000L + 250L, ServerStatusRules.serverNow(1_000L, 250L))
        assertEquals(1_000L - 250L, ServerStatusRules.serverNow(1_000L, -250L))
    }
}
