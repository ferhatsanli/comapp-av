package com.ferhatsanli.comapp

/** Whether a pull to refresh also asks the agent for a fresh System Info report (MainActivity). */
internal object SystemInfoRefresh {
    /** The agent reports every 60 s; an older report means it is not running. */
    const val MAX_REPORT_AGE_MILLIS = 3 * 60_000L

    /** How long a pull to refresh waits for another command to finish before it skips. */
    const val COMMAND_WAIT_MILLIS = 8_000L

    sealed interface Decision {
        data object Send : Decision

        /** Another command is still on its way or running. */
        data object Wait : Decision

        /** Nothing is sent; [reason] is an English log line. */
        data class Skip(val reason: String) : Decision
    }

    fun decide(
        connected: Boolean?,
        serverAsleep: Boolean,
        reportedAt: Long?,
        nowMs: Long,
        sending: Boolean,
        commandStatus: String?,
    ): Decision = when {
        connected != true -> Decision.Skip("not connected to Firebase")
        serverAsleep -> Decision.Skip("the server computer is asleep")
        reportedAt == null -> Decision.Skip("the agent has not reported yet")
        // A report from the future (clock difference) counts as fresh.
        nowMs - reportedAt > MAX_REPORT_AGE_MILLIS -> Decision.Skip("the agent's last report is older than 3 minutes")
        sending || commandStatus == "PENDING" || commandStatus == "PROCESSING" -> Decision.Wait
        else -> Decision.Send
    }
}
