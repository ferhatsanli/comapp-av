package com.ferhatsanli.comapp

// Plain Kotlin with no Android dependency on purpose, so it can be unit-tested on the JVM.

/** One of the phone's latest commands, as read back from /commands. */
internal data class RecentCommand(
    val id: String,
    val action: String,
    val status: String,
    val result: String?,
    val errorCode: String?,
    /** When the phone sent it, from the push ID; null if the ID isn't a push ID. */
    val sentAtMs: Long?,
    /** The command's own fields worth showing (text, mode, link, ...), label to value. */
    val details: List<Pair<String, String>>,
    /** Sent with the queue switch on (`queued: true`): it waits until the computer wakes. */
    val queued: Boolean = false,
)

internal object RecentCommands {
    const val CANCELLED = "CANCELLED"

    /** Not finished yet, so it can still be cancelled: waiting for the agent, or claimed by it. */
    fun cancellable(status: String?): Boolean = status == "PENDING" || status == "PROCESSING"

    /** The ids of every command that can still be cancelled, from /commands as id to status. */
    fun unfinished(statuses: Map<String, String?>): List<String> =
        statuses.filterValues(::cancellable).keys.sorted()

    /** The command's `queued` field: only a boolean true counts. */
    fun queued(fields: Map<String, Any?>): Boolean = fields[QueueSwitch.FIELD] == true

    /** The small "Queued" mark next to the status: a queued command still waiting for the agent. */
    fun showsQueuedMark(command: RecentCommand): Boolean = command.queued && command.status == "PENDING"

    /** What a cancel writes: only the status changes, and a claim's time goes (see the Rules). */
    fun cancelUpdate(): Map<String, Any?> = mapOf("status" to CANCELLED, "processingAt" to null)

    /** How many of the latest commands the card shows. */
    const val SHOWN = 5

    private const val PUSH_CHARS = "-0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZ_abcdefghijklmnopqrstuvwxyz"

    /**
     * Firebase push IDs start with 8 characters that encode the creation time in milliseconds
     * (base 64, in [PUSH_CHARS] order), which is when the phone sent the command.
     */
    fun pushIdTimeMs(id: String): Long? {
        if (id.length < 8) return null
        var time = 0L
        for (char in id.substring(0, 8)) {
            val digit = PUSH_CHARS.indexOf(char)
            if (digit < 0) return null
            time = time * 64 + digit
        }
        return time
    }

    /** The extra fields of a command, in a readable order; anything empty is left out. */
    fun details(fields: Map<String, Any?>): List<Pair<String, String>> {
        val labels = listOf(
            "text" to "Text",
            "language" to "Language",
            "mode" to "Mode",
            "state" to "Turn",
            "app" to "App",
            "source" to "Source",
            "url" to "Link",
            "durationMinutes" to "Duration",
            "media" to "Button",
            "volume" to "Volume",
        )
        return labels.mapNotNull { (key, label) ->
            val value = fields[key] ?: return@mapNotNull null
            val text = when (key) {
                "language" -> if (value == PingProtocol.LANGUAGE_EN) "English" else "Turkish"
                "state" -> if (value == "UP" || value == "ON") "On" else "Off"
                "media" -> when (value) {
                    PingProtocol.MEDIA_PREVIOUS -> "Previous"
                    PingProtocol.MEDIA_PLAY_PAUSE -> "Play/Pause"
                    PingProtocol.MEDIA_NEXT -> "Next"
                    PingProtocol.MEDIA_VOLUME -> "Volume"
                    else -> value.toString()
                }
                "volume" -> "${(value as? Number)?.toInt() ?: value}%"
                "durationMinutes" -> (value as? Number)?.toInt()?.let(::englishDuration) ?: value.toString()
                else -> value.toString()
            }
            if (text.isBlank()) null else label to text
        }
    }

    /** The status line of an expanded row. */
    fun outcome(command: RecentCommand): String = when (command.status) {
        "SUCCESS" -> "Done" + (command.result?.let { " ($it)" } ?: "")
        "FAILED" -> "Failed" + (command.errorCode?.let { " ($it)" } ?: "")
        "PROCESSING" -> "The agent is working on it"
        "PENDING" -> "Waiting for the agent"
        CANCELLED -> "Cancelled from this phone"
        else -> command.status
    }
}

/** Recent commands are a developer view and stay in English: 80 -> "1 h 20 min". */
private fun englishDuration(totalMinutes: Int): String {
    val hours = totalMinutes / 60
    val minutes = totalMinutes % 60
    return when {
        hours > 0 && minutes > 0 -> "$hours h $minutes min"
        hours > 0 -> "$hours h"
        else -> "$minutes min"
    }
}
