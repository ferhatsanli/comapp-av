package com.ferhatsanli.comapp

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AdbConnectTest {
    @Test
    fun ipv4() {
        assertTrue(AdbConnect.validIpv4("192.168.1.23"))
        assertTrue(AdbConnect.validIpv4("100.101.102.103"))
        for (bad in listOf("192.168.1.256", "1.2.3", "01.2.3.4", "phone.local", " 1.2.3.4", "1.2.3.4\n", "")) {
            assertFalse(bad, AdbConnect.validIpv4(bad))
        }
    }

    @Test
    fun magicDnsNames() {
        for (name in listOf("s25", "s25.tailnet-1234.ts.net", "my-phone.ts.net", "100.101.102.103")) {
            assertTrue(name, AdbConnect.validHost(name))
        }
        for (bad in listOf("-H", "s25-", "s25..ts.net", "s25.", "1.2.3", "192.168.1.256", "1.2.3.4.5", "a".repeat(64), "")) {
            assertFalse(bad, AdbConnect.validHost(bad))
        }
        assertEquals("s25.tailnet-1234.ts.net", AdbConnect.ipText(" s25.tailnet-1234.ts.net;\n"))
        val has = mapOf("adb" to true)
        assertNull(AdbConnect.blocked(has, true, "s25.tailnet-1234.ts.net", null))
        assertEquals("s25", AdbConnect.command(AdbConnect.host(true, "s25", null), "41235", "", "")?.get("host"))
    }

    @Test
    fun ports_and_codes() {
        assertEquals(1, AdbConnect.port("1"))
        assertEquals(65535, AdbConnect.port("65535"))
        for (bad in listOf("", "0", "05555", "65536", "99999", "12a")) assertNull(bad, AdbConnect.port(bad))
        assertTrue(AdbConnect.validCode("012345"))
        assertFalse(AdbConnect.validCode("12345"))
        assertFalse(AdbConnect.validCode("12345a"))
        assertEquals("123456", AdbConnect.digits("12 34-56 78", 6))
        assertEquals("100.64.0.1", AdbConnect.ipText("100.64.0.1 "))
    }

    @Test
    fun picks_the_wifi_ipv4_address() {
        assertEquals("192.168.1.23", AdbConnect.pickIpv4(listOf("fe80::1", "169.254.3.4", "192.168.1.23")))
        assertNull(AdbConnect.pickIpv4(listOf("fe80::1", "127.0.0.1")))
    }

    @Test
    fun command_connect_only_or_pair_and_connect() {
        assertEquals(
            mapOf("action" to "ADB_CONNECT", "status" to "PENDING", "host" to "192.168.1.23", "connectPort" to 41235),
            AdbConnect.command("192.168.1.23", "41235", "", ""),
        )
        assertEquals(
            mapOf(
                "action" to "ADB_CONNECT", "status" to "PENDING", "host" to "192.168.1.23", "connectPort" to 41235,
                "pairPort" to 37099, "pairCode" to "123456",
            ),
            AdbConnect.command("192.168.1.23", "41235", "37099", "123456"),
        )
        assertNull("no connect port", AdbConnect.command("192.168.1.23", "", "37099", "123456"))
        assertNull("port without code", AdbConnect.command("192.168.1.23", "41235", "37099", ""))
        assertNull("code without port", AdbConnect.command("192.168.1.23", "41235", "", "123456"))
        assertNull("short code", AdbConnect.command("192.168.1.23", "41235", "37099", "12345"))
        assertNull("no host", AdbConnect.command(null, "41235", "", ""))
    }

    @Test
    fun blocked_reasons() {
        val has = mapOf("adb" to true)
        assertEquals(AdbConnect.Blocked.OLD_AGENT, AdbConnect.blocked(emptyMap(), false, "", "192.168.1.23"))
        assertEquals(AdbConnect.Blocked.NO_ADB, AdbConnect.blocked(mapOf("adb" to false), false, "", "192.168.1.23"))
        assertEquals(AdbConnect.Blocked.NO_WIFI, AdbConnect.blocked(has, false, "", null))
        assertNull("Custom IP works without Wi-Fi", AdbConnect.blocked(has, true, "100.64.0.1", null))
        assertEquals(AdbConnect.Blocked.BAD_IP, AdbConnect.blocked(has, true, "100.64", null))
        assertNull(AdbConnect.blocked(has, false, "", "192.168.1.23"))
        assertEquals("100.64.0.1", AdbConnect.host(true, "100.64.0.1", "192.168.1.23"))
        assertEquals("192.168.1.23", AdbConnect.host(false, "100.64.0.1", "192.168.1.23"))
    }

    @Test
    fun pairCommandNeedsPortAndCode() {
        assertEquals(
            mapOf("action" to "ADB_PAIR", "status" to "PENDING", "host" to "s25", "pairPort" to 37099, "pairCode" to "123456"),
            AdbConnect.pairCommand("s25", "37099", "123456"),
        )
        assertNull(AdbConnect.pairCommand("s25", "", "123456"))
        assertNull(AdbConnect.pairCommand("s25", "37099", "12345"))
        assertNull(AdbConnect.pairCommand(null, "37099", "123456"))
        assertNull(AdbConnect.pairCommand("-H", "37099", "123456"))
    }
}
