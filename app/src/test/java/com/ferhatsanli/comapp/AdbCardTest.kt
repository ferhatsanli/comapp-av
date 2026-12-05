package com.ferhatsanli.comapp

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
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
    private val paired = mutableListOf<Map<String, Any>>()
    private var restarts = 0
    private var outcome by mutableStateOf<AdbConnect.Outcome?>(null)

    private fun show(
        capabilities: Map<String, Boolean> = mapOf("adb" to true),
        wifiIp: String? = "192.168.1.23",
        initialOutcome: AdbConnect.Outcome? = null,
    ) {
        outcome = initialOutcome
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
                onPair = { paired += it },
            )
        }
    }

    private fun connectButton() = rule.onNode(hasText("Connect") and hasClickAction())
    private fun pairButton() = rule.onNode(hasText("Pair") and hasClickAction())

    @Test
    fun startsOnPairAndTheArrowGoesToConnect() {
        show()
        rule.onNodeWithTag("adb_step_pair").assertExists()
        rule.onNodeWithTag("adb_pair_port").assertExists()
        rule.onNodeWithTag("adb_connect_port").assertDoesNotExist()
        rule.onNodeWithContentDescription("Next: Connect").performClick()
        rule.onNodeWithTag("adb_step_connect").assertExists()
        rule.onNodeWithTag("adb_connect_port").assertExists()
        rule.onNodeWithTag("adb_pair_port").assertDoesNotExist()
        rule.onNodeWithContentDescription("Back: Pair").performClick()
        rule.onNodeWithTag("adb_pair_port").assertExists()
    }

    @Test
    fun pairSendsOnlyThePairing() {
        show()
        rule.onNodeWithText("This phone: 192.168.1.23").assertExists()
        rule.onNodeWithTag("adb_pair_port").performTextInput("37099")
        pairButton().assertIsNotEnabled()
        rule.onNodeWithTag("adb_pair_code").performTextInput("12a3456")  // letters are dropped
        pairButton().assertIsEnabled().performClick()
        assertEquals(
            listOf(mapOf("action" to "ADB_PAIR", "status" to "PENDING", "host" to "192.168.1.23", "pairPort" to 37099,
                "pairCode" to "123456")),
            paired,
        )
        assertEquals(emptyList<Map<String, Any>>(), sent)
    }

    @Test
    fun aSuccessfulPairingMovesOnToConnect() {
        show()
        rule.onNodeWithTag("adb_pair_port").assertExists()
        outcome = AdbConnect.Outcome(true, null, "Successfully paired to 192.168.1.23:37099", AdbConnect.PAIR_ACTION)
        rule.waitForIdle()
        rule.onNodeWithTag("adb_connect_port").assertExists()
        rule.onNodeWithText("Paired. Now type the connect port", substring = true).assertExists()
    }

    @Test
    fun aFailedPairingStaysOnPair() {
        show(initialOutcome = AdbConnect.Outcome(false, "ADB_PAIR_FAILED", "Failed: Wrong password", AdbConnect.PAIR_ACTION))
        rule.onNodeWithTag("adb_pair_port").assertExists()
        rule.onNodeWithText("Pairing failed", substring = true).assertExists()
    }

    @Test
    fun connectSendsOnlyTheConnect() {
        show()
        rule.onNodeWithContentDescription("Next: Connect").performClick()
        connectButton().assertIsNotEnabled()
        rule.onNodeWithTag("adb_connect_port").performTextInput("41235")
        connectButton().assertIsEnabled().performClick()
        assertEquals(
            listOf(mapOf("action" to "ADB_CONNECT", "status" to "PENDING", "host" to "192.168.1.23", "connectPort" to 41235)),
            sent,
        )
    }

    @Test
    fun customIpIsSharedByBothSteps() {
        show(wifiIp = null)
        rule.onNodeWithText("This phone isn't on Wi-Fi. Connect to Wi-Fi or turn on Custom IP.").assertExists()
        rule.onNode(isToggleable()).performClick()
        rule.onNodeWithTag("adb_ip").performTextInput("s25.tailnet-1234.ts.net")
        rule.onNodeWithTag("adb_pair_port").performTextInput("37099")
        rule.onNodeWithTag("adb_pair_code").performTextInput("123456")
        pairButton().performClick()
        rule.onNodeWithContentDescription("Next: Connect").performClick()
        rule.onNodeWithTag("adb_ip").assertExists()  // the address stays above the steps
        rule.onNodeWithTag("adb_connect_port").performTextInput("41235")
        connectButton().performClick()
        assertEquals("s25.tailnet-1234.ts.net", paired.single()["host"])
        assertEquals("s25.tailnet-1234.ts.net", sent.single()["host"])
    }

    @Test
    fun passiveWithoutAdb() {
        show(capabilities = mapOf("adb" to false))
        rule.onNodeWithTag("adb_pair_port").performTextInput("37099")
        rule.onNodeWithTag("adb_pair_code").performTextInput("123456")
        pairButton().assertIsNotEnabled()
        rule.onNodeWithText("adb isn't installed on fedora", substring = true).assertExists()
        rule.onNodeWithContentDescription("Restart the adb server").assertIsNotEnabled()
    }

    @Test
    fun oldServerApp() {
        show(capabilities = emptyMap())
        rule.onNodeWithText("fedora runs an older server app", substring = true).assertExists()
    }

    @Test
    fun restartButtonRestartsTheAdbServer() {
        show()
        rule.onNodeWithContentDescription("Restart the adb server").assertIsEnabled().performClick()
        assertEquals(1, restarts)
        assertEquals(mapOf("action" to "ADB_RESTART", "status" to "PENDING"), AdbConnect.restartCommand())
    }

    @Test
    fun restartOutcome() {
        show(initialOutcome = AdbConnect.Outcome(true, null, "* daemon started successfully", AdbConnect.RESTART_ACTION))
        rule.onNodeWithText("adb server restarted. Press Connect again.").assertExists()
        rule.onNodeWithText("* daemon started successfully").assertExists()
    }
}
