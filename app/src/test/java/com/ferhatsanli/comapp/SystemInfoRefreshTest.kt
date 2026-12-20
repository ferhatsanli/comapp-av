package com.ferhatsanli.comapp

import com.ferhatsanli.comapp.SystemInfoRefresh.Decision
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SystemInfoRefreshTest {
    private val now = 1_800_000_000_000L

    private fun decide(
        connected: Boolean? = true,
        serverAsleep: Boolean = false,
        reportedAt: Long? = now - 30_000,
        sending: Boolean = false,
        commandStatus: String? = null,
    ) = SystemInfoRefresh.decide(connected, serverAsleep, reportedAt, now, sending, commandStatus)

    @Test
    fun readySends() {
        assertEquals(Decision.Send, decide())
    }

    @Test
    fun notConnectedSkips() {
        assertTrue(decide(connected = false) is Decision.Skip)
        assertTrue(decide(connected = null) is Decision.Skip)
    }

    @Test
    fun asleepSkips() {
        assertTrue(decide(serverAsleep = true) is Decision.Skip)
        // Even with a command waiting in the queue: nothing is added to it.
        assertTrue(decide(serverAsleep = true, commandStatus = "PENDING") is Decision.Skip)
    }

    @Test
    fun noReportSkips() {
        assertTrue(decide(reportedAt = null) is Decision.Skip)
    }

    @Test
    fun aReportOlderThanThreeMinutesSkips() {
        assertTrue(decide(reportedAt = now - SystemInfoRefresh.MAX_REPORT_AGE_MILLIS - 1) is Decision.Skip)
    }

    @Test
    fun aReportExactlyThreeMinutesOldSends() {
        assertEquals(Decision.Send, decide(reportedAt = now - SystemInfoRefresh.MAX_REPORT_AGE_MILLIS))
    }

    @Test
    fun aReportFromTheFutureCountsAsFresh() {
        assertEquals(Decision.Send, decide(reportedAt = now + 60_000))
    }

    @Test
    fun aCommandOnItsWayWaits() {
        assertEquals(Decision.Wait, decide(sending = true))
        assertEquals(Decision.Wait, decide(commandStatus = "PENDING"))
        assertEquals(Decision.Wait, decide(commandStatus = "PROCESSING"))
    }

    @Test
    fun aFinishedOrNoEarlierCommandSends() {
        listOf("SUCCESS", "FAILED", "CANCELLED", null).forEach { status ->
            assertEquals("status $status", Decision.Send, decide(commandStatus = status))
        }
    }

    @Test
    fun everySkipHasAReason() {
        listOf(
            decide(connected = false),
            decide(serverAsleep = true),
            decide(reportedAt = null),
            decide(reportedAt = now - 10 * 60_000),
        ).forEach { decision ->
            assertTrue((decision as Decision.Skip).reason.isNotBlank())
        }
    }
}
