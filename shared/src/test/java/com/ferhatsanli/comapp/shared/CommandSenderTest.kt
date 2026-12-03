package com.ferhatsanli.comapp.shared

import org.junit.Assert.assertEquals
import org.junit.Test

class CommandSenderTest {
    private class FakeStore(
        private val key: String? = "k1",
        private val failAt: String? = null,
    ) : CommandStore {
        val writes = mutableListOf<Pair<String, Any>>()

        override fun newKey(path: String): String? = key

        override fun write(path: String, value: Any, onDone: (Exception?) -> Unit) {
            if (path == failAt) return onDone(IllegalStateException("denied"))
            writes += path to value
            onDone(null)
        }
    }

    private val dataPath = "users/u1/data/d1"

    @Test
    fun writesTheCommandUnderANewPushId() {
        val store = FakeStore()
        var result: SendResult? = null
        CommandSender.sendCommand(store, dataPath, PingProtocol.pendingCommand()) { result = it }
        assertEquals(SendResult.Sent("k1"), result)
        assertEquals(listOf("$dataPath/commands/k1" to PingProtocol.pendingCommand()), store.writes)
    }

    @Test
    fun writesTheUploadFirstUnderTheSameId() {
        val store = FakeStore()
        var result: SendResult? = null
        CommandSender.sendCommand(store, dataPath, mapOf("action" to "X"), mapOf("url" to "u")) { result = it }
        assertEquals(SendResult.Sent("k1"), result)
        assertEquals(listOf("$dataPath/uploads/k1", "$dataPath/commands/k1"), store.writes.map { it.first })
    }

    @Test
    fun aFailedUploadSendsNoCommand() {
        val store = FakeStore(failAt = "$dataPath/uploads/k1")
        var result: SendResult? = null
        CommandSender.sendCommand(store, dataPath, mapOf("action" to "X"), mapOf("url" to "u")) { result = it }
        assertEquals("denied", (result as SendResult.Failed).error.message)
        assertEquals(emptyList<Pair<String, Any>>(), store.writes)
    }

    @Test
    fun aFailedCommandWriteIsReported() {
        val store = FakeStore(failAt = "$dataPath/commands/k1")
        var result: SendResult? = null
        CommandSender.sendCommand(store, dataPath, PingProtocol.scanCommand()) { result = it }
        assertEquals("denied", (result as SendResult.Failed).error.message)
    }

    @Test
    fun noPushIdIsReportedWithoutWriting() {
        val store = FakeStore(key = null)
        var result: SendResult? = null
        CommandSender.sendCommand(store, dataPath, PingProtocol.pendingCommand()) { result = it }
        assertEquals(SendResult.NoId, result)
        assertEquals(emptyList<Pair<String, Any>>(), store.writes)
    }
}
