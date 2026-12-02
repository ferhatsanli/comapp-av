package com.ferhatsanli.comapp

// Plain Kotlin with no Android dependency on purpose, so it can be unit-tested on the JVM.

/**
 * Developer Mode's ADB card: the server computer runs `adb pair` (when a pairing port and code
 * are given) and `adb connect` to this phone. The Rules accept exactly the shape built here;
 * see tools/build_rules.py (ADB_CONNECT).
 */
internal object AdbConnect {
    const val ACTION = "ADB_CONNECT"
    const val RESULT = "ADB_CONNECTED"
    const val RESTART_ACTION = "ADB_RESTART"
    const val RESTART_RESULT = "ADB_RESTARTED"
    const val CAPABILITY = "adb"
    const val CODE_LENGTH = 6
    const val PORT_LENGTH = 5

    private val OCTET = "(25[0-5]|2[0-4][0-9]|1[0-9][0-9]|[1-9]?[0-9])"
    private val IPV4 = Regex("^$OCTET(\\.$OCTET){3}$")

    fun validIpv4(text: String): Boolean = IPV4.matches(text)

    /** A port typed into a field: digits only, 1 to 65535, no leading zero. */
    fun port(text: String): Int? {
        if (text.isEmpty() || text.length > PORT_LENGTH || text.startsWith("0") || !text.all { it in '0'..'9' }) return null
        return text.toInt().takeIf { it in 1..65535 }
    }

    fun validCode(text: String): Boolean = text.length == CODE_LENGTH && text.all { it in '0'..'9' }

    /** What a port or code field keeps of what was typed or pasted: its digits, up to its length. */
    fun digits(text: String, max: Int): String = text.filter { it in '0'..'9' }.take(max)

    /** What an IP field keeps: digits and dots, up to 15 characters. */
    fun ipText(text: String): String = text.filter { it in '0'..'9' || it == '.' }.take(15)

    /** The phone's own Wi-Fi address among a network's addresses: the first usable IPv4 one. */
    fun pickIpv4(addresses: List<String>): String? =
        addresses.firstOrNull { validIpv4(it) && !it.startsWith("127.") && !it.startsWith("169.254.") }

    /** Why the card can't send, or null when it can. */
    enum class Blocked { NO_ADB, OLD_AGENT, NO_WIFI, BAD_IP }

    fun blocked(capabilities: Map<String, Boolean>, customIp: Boolean, typedIp: String, wifiIp: String?): Blocked? = when {
        capabilities[CAPABILITY] == null -> Blocked.OLD_AGENT
        capabilities[CAPABILITY] == false -> Blocked.NO_ADB
        customIp && !validIpv4(typedIp) -> Blocked.BAD_IP
        !customIp && wifiIp == null -> Blocked.NO_WIFI
        else -> null
    }

    /** The address the server connects to. */
    fun host(customIp: Boolean, typedIp: String, wifiIp: String?): String? =
        if (customIp) typedIp.takeIf(::validIpv4) else wifiIp

    /**
     * The command, or null while the fields don't make one: the connect port is required, and
     * the pairing port and code are both empty (connect only) or both valid.
     */
    fun command(host: String?, connectPort: String, pairPort: String, pairCode: String): Map<String, Any>? {
        if (host == null || !validIpv4(host)) return null
        val connect = port(connectPort) ?: return null
        val command = mutableMapOf<String, Any>("action" to ACTION, "status" to "PENDING", "host" to host, "connectPort" to connect)
        if (pairPort.isEmpty() && pairCode.isEmpty()) return command
        val pair = port(pairPort) ?: return null
        if (!validCode(pairCode)) return null
        command["pairPort"] = pair
        command["pairCode"] = pairCode
        return command
    }

    /** adb kill-server, then adb start-server on the server; the Rules allow no other field. */
    fun restartCommand(): Map<String, Any> = mapOf("action" to RESTART_ACTION, "status" to "PENDING")

    /** How the last ADB_CONNECT or ADB_RESTART ([action]) ended: success, the error code, adb's last line. */
    data class Outcome(val success: Boolean, val errorCode: String?, val detail: String?, val action: String = ACTION)
}
