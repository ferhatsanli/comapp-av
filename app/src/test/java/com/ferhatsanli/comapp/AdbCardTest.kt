package com.ferhatsanli.comapp

import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isToggleable
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "w411dp-h1400dp")  // the whole card on screen, so taps land
class AdbCardTest {
    @get:Rule
    val rule = createComposeRule()

    private val sent = mutableListOf<Map<String, Any>>()
    private var restarts = 0

    private fun show(
        capabilities: Map<String, Boolean> = mapOf("adb" to true),
        wifiIp: String? = "192.168.1.23",
        outcome: AdbConnect.Outcome? = null,
    ) {
        rule.setContent {
            AdbCard(
                serverName = "fedora",
                capabilities = capabilities,
                wifiIp = wifiIp,
                canSend = true,
                loading = false,
                working = false,
                outcome = outcome,
                onConnect = { sent += it },
                onRestart = { restarts++ },
            )
        }
    }

    private fun connectButton() = rule.onNode(hasText("Connect") and hasClickAction())

    @Test
    fun connectOnlyWithTheWifiAddress() {
        show()
        rule.onNodeWithText("This phone: 192.168.1.23").assertExists()
        connectButton().assertIsNotEnabled()
        rule.onNodeWithTag("adb_connect_port").performTextInput("41235")
        connectButton().assertIsEnabled().performClick()
        assertEquals(
            listOf(mapOf("action" to "ADB_CONNECT", "status" to "PENDING", "host" to "192.168.1.23", "connectPort" to 41235)),
            sent,
        )
    }

    @Test
    fun pairingNeedsBothFields() {
        show()
        rule.onNodeWithTag("adb_connect_port").performTextInput("41235")
        rule.onNodeWithTag("adb_pair_port").performTextInput("37099")
        connectButton().assertIsNotEnabled()
        rule.onNodeWithTag("adb_pair_code").performTextInput("12a3456")  // letters are dropped
        connectButton().assertIsEnabled().performClick()
        assertEquals(37099, sent.single()["pairPort"])
        assertEquals("123456", sent.single()["pairCode"])
    }

    @Test
    fun customIpWorksWithoutWifi() {
        show(wifiIp = null)
        rule.onNodeWithText("This phone isn't on Wi-Fi. Connect to Wi-Fi or turn on Custom IP.").assertExists()
        rule.onNodeWithTag("adb_connect_port").performTextInput("41235")
        connectButton().assertIsNotEnabled()
        rule.onNode(isToggleable()).performClick()
        rule.onNodeWithTag("adb_ip").performTextInput("100.101.102.103")
        connectButton().assertIsEnabled().performClick()
        assertEquals("100.101.102.103", sent.single()["host"])
    }

    @Test
    fun passiveWithoutAdbOrWithAnOldServerApp() {
        show(capabilities = mapOf("adb" to false))
        rule.onNodeWithTag("adb_connect_port").performTextInput("41235")
        connectButton().assertIsNotEnabled()
        rule.onNodeWithTag("adb_blocked").assertExists()
        rule.onNodeWithText("adb isn't installed on fedora", substring = true).assertExists()
    }

    @Test
    fun oldServerApp() {
        show(capabilities = emptyMap())
        rule.onNodeWithText("fedora runs an older server app", substring = true).assertExists()
        connectButton().assertIsNotEnabled()
    }

    @Test
    fun showsTheOutcomeAndAdbsLine() {
        show(outcome = AdbConnect.Outcome(false, "ADB_PAIR_FAILED", "Failed: Wrong password or connection was dropped."))
        rule.onNodeWithText("Pairing failed", substring = true).assertExists()
        rule.onNodeWithText("Failed: Wrong password or connection was dropped.").assertExists()
    }

    @Test
    fun restartButtonRestartsTheAdbServer() {
        show()
        rule.onNodeWithContentDescription("Restart the adb server").assertIsEnabled().performClick()
        assertEquals(1, restarts)
        assertEquals(mapOf("action" to "ADB_RESTART", "status" to "PENDING"), AdbConnect.restartCommand())
    }

    @Test
    fun restartIsPassiveWithoutAdb() {
        show(capabilities = mapOf("adb" to false))
        rule.onNodeWithContentDescription("Restart the adb server").assertIsNotEnabled()
    }

    @Test
    fun restartOutcome() {
        show(outcome = AdbConnect.Outcome(true, null, "* daemon started successfully", AdbConnect.RESTART_ACTION))
        rule.onNodeWithText("adb server restarted. Press Connect again.").assertExists()
        rule.onNodeWithText("* daemon started successfully").assertExists()
    }
}
