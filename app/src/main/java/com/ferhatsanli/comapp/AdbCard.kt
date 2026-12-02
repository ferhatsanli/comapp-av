package com.ferhatsanli.comapp

import android.content.Context
import android.net.ConnectivityManager
import android.net.LinkProperties
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.ferhatsanli.comapp.ui.glass.GlassButton
import com.ferhatsanli.comapp.ui.glass.GlassColors
import com.ferhatsanli.comapp.ui.glass.GlassCommandCard
import com.ferhatsanli.comapp.ui.glass.GlassContentButton
import com.ferhatsanli.comapp.ui.glass.GlassSwitchRow
import com.ferhatsanli.comapp.ui.glass.GlassTextField
import com.ferhatsanli.comapp.ui.glass.LocalGlassPalette

/**
 * Developer Mode's ADB card (INTERACTIVE), in Commands: the server computer pairs (when the
 * pair fields are filled) and connects its adb to this phone over Wireless debugging.
 * Nothing typed here is stored on the phone.
 */
@Composable
internal fun AdbCard(
    serverName: String,
    capabilities: Map<String, Boolean>,
    wifiIp: String?,
    canSend: Boolean,
    loading: Boolean,
    working: Boolean,
    outcome: AdbConnect.Outcome?,
    onConnect: (Map<String, Any>) -> Unit,
    restartWorking: Boolean = false,
    onRestart: () -> Unit = {},
) {
    val palette = LocalGlassPalette.current
    var customIp by rememberSaveable { mutableStateOf(false) }
    var typedIp by rememberSaveable { mutableStateOf("") }
    var pairPort by rememberSaveable { mutableStateOf("") }
    var pairCode by rememberSaveable { mutableStateOf("") }
    var connectPort by rememberSaveable { mutableStateOf("") }

    val blocked = AdbConnect.blocked(capabilities, customIp, typedIp, wifiIp)
    val command = AdbConnect.command(AdbConnect.host(customIp, typedIp, wifiIp), connectPort, pairPort, pairCode)
    val numbers = KeyboardOptions(keyboardType = KeyboardType.Number)

    GlassCommandCard(
        title = stringResource(R.string.adb_title),
        tag = AdbConnect.ACTION,
        description = stringResource(R.string.adb_desc),
        accent = GlassColors.Green,
        headerAction = {
            // adb kill-server + start-server on the server: the usual fix when a paired phone
            // can't be reached. The arrow turns while it runs.
            // Only while it runs: an endless animation would also keep UI tests from going idle.
            val turn = if (restartWorking) {
                rememberInfiniteTransition(label = "adbRestart").animateFloat(
                    initialValue = 0f,
                    targetValue = 360f,
                    animationSpec = infiniteRepeatable(tween(durationMillis = 1000, easing = LinearEasing)),
                    label = "adbRestartTurn",
                ).value
            } else {
                0f
            }
            val tint = palette.ink
            GlassContentButton(
                description = stringResource(R.string.adb_restart),
                enabled = canSend && capabilities[AdbConnect.CAPABILITY] == true && !restartWorking,
                onClick = onRestart,
                modifier = Modifier.testTag("adb_restart"),
            ) {
                Canvas(Modifier.size(24.dp)) { drawAdbRestartIcon(tint, turn) }
            }
        },
    ) {
        Text(stringResource(R.string.adb_hint), style = MaterialTheme.typography.bodySmall, color = palette.inkMuted)
        if (!customIp && wifiIp != null) {
            Text(
                stringResource(R.string.adb_this_phone, wifiIp),
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.testTag("adb_phone_ip"),
            )
        }
        GlassSwitchRow(
            title = stringResource(R.string.adb_custom_ip),
            subtitle = stringResource(R.string.adb_custom_ip_sub),
            checked = customIp,
            onCheckedChange = { customIp = it },
            accent = GlassColors.Green,
            modifier = Modifier.testTag("adb_custom_ip"),
        )
        if (customIp) {
            GlassTextField(
                value = typedIp,
                onValueChange = { typedIp = AdbConnect.ipText(it) },
                label = stringResource(R.string.adb_ip),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                modifier = Modifier.fillMaxWidth().testTag("adb_ip"),
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            GlassTextField(
                value = pairPort,
                onValueChange = { pairPort = AdbConnect.digits(it, AdbConnect.PORT_LENGTH) },
                label = stringResource(R.string.adb_pair_port),
                keyboardOptions = numbers,
                clearable = false,
                modifier = Modifier.weight(1f).testTag("adb_pair_port"),
            )
            GlassTextField(
                value = pairCode,
                onValueChange = { pairCode = AdbConnect.digits(it, AdbConnect.CODE_LENGTH) },
                label = stringResource(R.string.adb_pair_code),
                keyboardOptions = numbers,
                clearable = false,
                modifier = Modifier.weight(1f).testTag("adb_pair_code"),
            )
        }
        Text(stringResource(R.string.adb_pair_note), style = MaterialTheme.typography.labelSmall, color = palette.inkFaint)
        GlassTextField(
            value = connectPort,
            onValueChange = { connectPort = AdbConnect.digits(it, AdbConnect.PORT_LENGTH) },
            label = stringResource(R.string.adb_connect_port),
            keyboardOptions = numbers,
            clearable = false,
            modifier = Modifier.fillMaxWidth().testTag("adb_connect_port"),
        )
        GlassButton(
            text = stringResource(R.string.adb_connect),
            accent = GlassColors.Green,
            enabled = canSend && blocked == null && command != null,
            loading = loading,
            working = working,
            onClick = { command?.let(onConnect) },
            modifier = Modifier.testTag("adb_connect"),
        )
        blocked?.let {
            Text(
                when (it) {
                    AdbConnect.Blocked.NO_ADB -> stringResource(R.string.adb_no_adb, serverName)
                    AdbConnect.Blocked.OLD_AGENT -> stringResource(R.string.adb_old_agent, serverName)
                    AdbConnect.Blocked.NO_WIFI -> stringResource(R.string.adb_no_wifi)
                    AdbConnect.Blocked.BAD_IP -> stringResource(R.string.adb_bad_ip)
                },
                style = MaterialTheme.typography.bodySmall,
                color = GlassColors.Amber,
                modifier = Modifier.testTag("adb_blocked"),
            )
        }
        outcome?.let {
            val restart = it.action == AdbConnect.RESTART_ACTION
            Text(
                when {
                    restart && it.success -> stringResource(R.string.adb_restarted)
                    restart && it.errorCode == "ADB_RESTART_FAILED" -> stringResource(R.string.adb_restart_failed)
                    it.success -> stringResource(R.string.adb_connected)
                    it.errorCode == "ADB_PAIR_FAILED" -> stringResource(R.string.adb_pair_failed)
                    it.errorCode == "ADB_CONNECT_FAILED" -> stringResource(R.string.adb_connect_failed)
                    it.errorCode == "NOT_SUPPORTED" -> stringResource(R.string.adb_no_adb, serverName)
                    it.errorCode == "NOT_PERMITTED" -> stringResource(R.string.adb_not_permitted)
                    it.errorCode == "BAD_INPUT" -> stringResource(R.string.adb_bad_input)
                    else -> stringResource(R.string.adb_error)
                },
                style = MaterialTheme.typography.bodySmall,
                color = if (it.success) palette.inkMuted else GlassColors.Amber,
                modifier = Modifier.testTag("adb_outcome"),
            )
            it.detail?.let { detail ->
                Text(
                    detail,
                    style = MaterialTheme.typography.labelSmall,
                    fontFamily = FontFamily.Monospace,
                    color = palette.inkMuted,
                    modifier = Modifier.testTag("adb_detail"),
                )
            }
        }
    }
}

/**
 * This phone's IPv4 address on Wi-Fi, kept up to date; null when it isn't on Wi-Fi. Watches
 * the Wi-Fi network itself, so a VPN in front of it (Tailscale) doesn't hide it.
 */
@Composable
internal fun rememberWifiIpv4(): String? {
    val context = LocalContext.current
    var ip by remember { mutableStateOf<String?>(null) }
    DisposableEffect(context) {
        val manager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
        val main = ContextCompat.getMainExecutor(context)
        val addresses = mutableMapOf<Network, String?>()
        fun publish() {
            // Callbacks arrive one at a time on the connectivity thread; hand the main thread a copy.
            val value = addresses.values.firstOrNull { it != null }
            main.execute { ip = value }
        }
        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onLinkPropertiesChanged(network: Network, linkProperties: LinkProperties) {
                addresses[network] = AdbConnect.pickIpv4(linkProperties.linkAddresses.mapNotNull { it.address.hostAddress })
                publish()
            }

            override fun onLost(network: Network) {
                addresses.remove(network)
                publish()
            }
        }
        val registered = try {
            manager?.registerNetworkCallback(
                NetworkRequest.Builder().addTransportType(NetworkCapabilities.TRANSPORT_WIFI).build(),
                callback,
            )
            manager != null
        } catch (exception: SecurityException) {
            AppLog.warn("ADB", "Can't watch the Wi-Fi network: ${exception.message}")
            false
        }
        onDispose { if (registered) manager?.unregisterNetworkCallback(callback) }
    }
    return ip
}
