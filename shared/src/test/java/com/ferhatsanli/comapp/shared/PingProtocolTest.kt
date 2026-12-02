package com.ferhatsanli.comapp.shared

import org.junit.Assert.assertEquals
import org.junit.Test

class PingProtocolTest {
    @Test
    fun pendingCommandContainsOnlyTheFixedPingEnvelope() {
        assertEquals(
            mapOf(
                "action" to "PING",
                "status" to "PENDING",
            ),
            PingProtocol.pendingCommand(),
        )
    }

    @Test
    fun systemInfoCommandIsTheBareEnvelopeTheRulesAccept() {
        assertEquals(
            mapOf(
                "action" to "SYSTEM_INFO",
                "status" to "PENDING",
            ),
            PingProtocol.systemInfoCommand(),
        )
    }

    @Test
    fun speakCommandCarriesTheLanguage() {
        val english = PingProtocol.speakCommand("Hello", PingProtocol.LANGUAGE_EN)
        assertEquals("en", english["language"])
        assertEquals("Hello", english["text"])
        assertEquals("tr", PingProtocol.speakCommand("Merhaba")["language"])
        // Anything unknown falls back to Turkish rather than sending a value the Rules refuse.
        assertEquals("tr", PingProtocol.speakCommand("Hallo", "de")["language"])
    }

    @Test
    fun tailscaleAndUpdateCommandsMatchTheRules() {
        assertEquals("UP", PingProtocol.tailscaleCommand(true)["state"])
        assertEquals("DOWN", PingProtocol.tailscaleCommand(false)["state"])
        assertEquals("TAILSCALE", PingProtocol.tailscaleCommand(true)["action"])
        assertEquals(
            mapOf(
                "action" to "SYSTEM_UPDATE",
                "status" to "PENDING",
            ),
            PingProtocol.systemUpdateCommand(),
        )
        assertEquals(
            mapOf("action" to "SYSTEM_UPDATE_CANCEL", "status" to "PENDING"),
            PingProtocol.systemUpdateCancelCommand(),
        )
        assertEquals(
            mapOf("action" to "AGENT_UPDATE", "status" to "PENDING"),
            PingProtocol.agentUpdateCommand(),
        )
    }

    @Test
    fun mediaCommandsCarryVolumeOnlyForVolume() {
        assertEquals(
            mapOf("action" to "MEDIA", "status" to "PENDING", "media" to "PLAY_PAUSE"),
            PingProtocol.mediaCommand(PingProtocol.MEDIA_PLAY_PAUSE),
        )
        // A stray volume on a track button is dropped: the Rules refuse it there.
        assertEquals(null, PingProtocol.mediaCommand(PingProtocol.MEDIA_NEXT, 40)["volume"])
        assertEquals(35, PingProtocol.mediaCommand(PingProtocol.MEDIA_VOLUME, 35)["volume"])
        assertEquals(100, PingProtocol.mediaCommand(PingProtocol.MEDIA_VOLUME, 140)["volume"])
        assertEquals(0, PingProtocol.mediaCommand(PingProtocol.MEDIA_VOLUME, -5)["volume"])
    }

    @Test
    fun caffeinateCommandIsOnOrOff() {
        assertEquals(
            mapOf("action" to "CAFFEINATE", "status" to "PENDING", "state" to "ON"),
            PingProtocol.caffeinateCommand(true),
        )
        assertEquals("OFF", PingProtocol.caffeinateCommand(false)["state"])
    }

    @Test
    fun sleepCommandClampsTheDurationAndStampsTheServerTime() {
        val untilMorning = PingProtocol.sleepCommand()
        assertEquals("SLEEP", untilMorning["action"])
        assertEquals(mapOf(".sv" to "timestamp"), untilMorning["createdAt"])
        assertEquals(null, untilMorning["durationMinutes"])
        assertEquals(PingProtocol.MAX_SLEEP_MINUTES, PingProtocol.sleepCommand(5000)["durationMinutes"])
        assertEquals(1, PingProtocol.sleepCommand(0)["durationMinutes"])
    }
}
