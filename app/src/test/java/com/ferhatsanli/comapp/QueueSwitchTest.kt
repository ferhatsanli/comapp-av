package com.ferhatsanli.comapp

import android.content.Context
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class QueueSwitchTest {
    private fun prefs() = RuntimeEnvironment.getApplication().getSharedPreferences("settings", Context.MODE_PRIVATE)

    @Test
    fun switchIsOffByDefaultAndKeepsItsState() {
        val prefs = prefs()
        assertFalse(QueueSwitch.load(prefs))
        QueueSwitch.save(prefs, true)
        // A new read (an app restart reads the same preferences again) still sees it on.
        assertTrue(QueueSwitch.load(prefs()))
        QueueSwitch.save(prefs, false)
        assertFalse(QueueSwitch.load(prefs()))
    }

    @Test
    fun queuedFieldOnlyWhileOn() {
        val ping = PingProtocol.pendingCommand()
        assertEquals(mapOf("action" to "PING", "status" to "PENDING", "queued" to true), QueueSwitch.mark(ping, on = true))
        assertEquals(ping, QueueSwitch.mark(ping, on = false))
        assertFalse(QueueSwitch.mark(ping, on = false).containsKey("queued"))
        val speak = PingProtocol.speakCommand("hi")
        assertEquals(speak + ("queued" to true), QueueSwitch.mark(speak, on = true))
    }

    @Test
    fun powerCommandsConfirmOnlyWhileOn() {
        for (action in listOf(PingProtocol.SLEEP_ACTION, PingProtocol.SHUTDOWN_ACTION, PingProtocol.RESTART_ACTION)) {
            assertTrue(action, QueueSwitch.confirmsPower(action, on = true))
            assertFalse(action, QueueSwitch.confirmsPower(action, on = false))
        }
        assertFalse(QueueSwitch.confirmsPower(PingProtocol.ACTION, on = true))
        assertFalse(QueueSwitch.confirmsPower(PingProtocol.SPEAK_ACTION, on = true))
    }

    @Test
    fun buttonsStayUsableWhileQueueIsOn() {
        fun canSend(status: String?, asleep: Boolean = false, queue: Boolean = false, connected: Boolean? = true, sending: Boolean = false) =
            QueueSwitch.canSend(connected, sending, status, asleep, queue)
        // Off: as before - a waiting or running command locks, except PENDING while asleep.
        assertTrue(canSend(null))
        assertTrue(canSend("SUCCESS"))
        assertFalse(canSend("PENDING"))
        assertFalse(canSend("PROCESSING"))
        assertTrue(canSend("PENDING", asleep = true))
        assertFalse(canSend("PROCESSING", asleep = true))
        // On: nothing pending locks the buttons.
        assertTrue(canSend("PENDING", queue = true))
        assertTrue(canSend("PROCESSING", queue = true))
        // Still locked without a connection or while the write itself is on its way.
        assertFalse(canSend(null, queue = true, connected = false))
        assertFalse(canSend(null, queue = true, connected = null))
        assertFalse(canSend("PENDING", queue = true, sending = true))
    }

    @Test
    fun recentCommandsShowQueuedWhilePending() {
        assertTrue(RecentCommands.queued(mapOf("queued" to true)))
        assertFalse(RecentCommands.queued(mapOf("queued" to "true")))
        assertFalse(RecentCommands.queued(emptyMap()))
        val command = RecentCommand("id", "PING", "PENDING", null, null, null, emptyList(), queued = true)
        assertTrue(RecentCommands.showsQueuedMark(command))
        assertFalse(RecentCommands.showsQueuedMark(command.copy(status = "PROCESSING")))
        assertFalse(RecentCommands.showsQueuedMark(command.copy(status = "SUCCESS")))
        assertFalse(RecentCommands.showsQueuedMark(command.copy(queued = false)))
    }
}
