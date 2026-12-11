package com.ferhatsanli.comapp

import android.content.SharedPreferences

/**
 * "Queue until awake" on the Commands tab: while it is on, the buttons stay usable while a command
 * waits, every command carries `queued: true`, and the agent runs them in order when the computer
 * wakes. It stays on until the user turns it off (kept in the app's settings preferences).
 */
internal object QueueSwitch {
    const val PREF_KEY = "queueUntilAwake"
    const val FIELD = "queued"

    /** Power commands that ask for a confirm first while the switch is on. */
    private val POWER_ACTIONS = setOf(PingProtocol.SLEEP_ACTION, PingProtocol.SHUTDOWN_ACTION, PingProtocol.RESTART_ACTION)

    fun load(prefs: SharedPreferences): Boolean = prefs.getBoolean(PREF_KEY, false)

    fun save(prefs: SharedPreferences, on: Boolean) {
        prefs.edit().putBoolean(PREF_KEY, on).apply()
    }

    /** The command as written: `queued: true` added while [on]; untouched (no field) while off. */
    fun mark(payload: Map<String, Any>, on: Boolean): Map<String, Any> = if (on) payload + (FIELD to true) else payload

    /** True when [action] needs the "runs as soon as the computer wakes" confirm. */
    fun confirmsPower(action: String, on: Boolean): Boolean = on && action in POWER_ACTIONS

    /**
     * Whether the command buttons take a new command. A command still waiting or running locks
     * them, unless the computer's sleep cycle has it asleep (it waits for the wake-up anyway) or
     * the queue switch is [queueOn].
     */
    fun canSend(connected: Boolean?, sending: Boolean, status: String?, serverAsleep: Boolean, queueOn: Boolean): Boolean {
        if (connected != true || sending) return false
        val unfinished = status == "PENDING" || status == "PROCESSING"
        return !unfinished || queueOn || (serverAsleep && status == "PENDING")
    }
}
