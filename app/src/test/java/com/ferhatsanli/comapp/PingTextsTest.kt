package com.ferhatsanli.comapp

import com.ferhatsanli.comapp.shared.PingProtocol
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class PingTextsTest {
    private val res get() = RuntimeEnvironment.getApplication().resources

    @Test
    fun cancelWithoutPermissionPointsToTheMacScript() {
        assert(
            PingTexts.describeError(res, "NOT_PERMITTED", PingProtocol.SYSTEM_UPDATE_CANCEL_ACTION)!!
                .contains("install-macos-admin.sh on it again"),
        )
    }

    @Test
    fun sharedErrorsAndTailscaleStatesHaveWords() {
        for (code in listOf("NOT_PERMITTED", "UPDATE_RUNNING", "SLEEP_CYCLE_ACTIVE")) {
            assert(PingTexts.describeError(res, code) != null) { code }
        }
        assertEquals(null, PingTexts.describeError(res, "AGENT_ERROR"))
        for (state in listOf("RUNNING", "STOPPED", "STARTING", "NEEDS_LOGIN", "DAEMON_OFF", "NOT_INSTALLED", "UNKNOWN")) {
            assert(PingTexts.tailscaleLabel(res, state) != null) { state }
        }
        assertEquals(null, PingTexts.tailscaleLabel(res, null))
    }

    @Test
    fun notPermittedExplainsAccessibilityForMedia() {
        val media = PingTexts.describeError(res, "NOT_PERMITTED", PingProtocol.MEDIA_ACTION)!!
        assertEquals(true, media.contains("Accessibility"))
        val other = PingTexts.describeError(res, "NOT_PERMITTED", PingProtocol.SHUTDOWN_ACTION)!!
        assertEquals(true, other.contains("install-remote-admin.sh"))
        assertEquals(other, PingTexts.describeError(res, "NOT_PERMITTED"))
    }

    @Test
    fun timedSleepWithoutTheAdminSetupPointsToTheMacScript() {
        assertEquals(true, PingTexts.describeError(res, "NOT_PERMITTED", PingProtocol.SLEEP_ACTION)!!.contains("install-macos-admin.sh"))
        val update = PingTexts.describeError(res, "NOT_PERMITTED", PingProtocol.SYSTEM_UPDATE_ACTION)!!
        assertEquals(true, update.contains("install-macos-admin.sh") && update.contains("install-remote-admin.sh"))
    }
}
