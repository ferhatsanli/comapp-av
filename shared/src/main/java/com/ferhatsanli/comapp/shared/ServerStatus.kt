package com.ferhatsanli.comapp.shared

/** The server computer's state, shown on the watch as the ring color. */
enum class ServerStatus { ONLINE, BUSY, OFFLINE }

/** The app's link to Firebase, from `.info/connected` (CONNECTING until the first answer). */
enum class FirebaseLink { CONNECTING, CONNECTED, DISCONNECTED }

// Plain Kotlin with no Android dependency on purpose, so it can be unit-tested on the JVM.
object ServerStatusRules {
    /** The agent rewrites power/latest every 60 s; three missed reports mean it is gone. */
    const val FRESH_MILLIS = 3 * 60 * 1000L

    /** Server time from the device clock and `.info/serverTimeOffset`. */
    fun serverNow(localNowMillis: Long, serverTimeOffsetMillis: Long): Long =
        localNowMillis + serverTimeOffsetMillis

    /**
     * BUSY while connecting or while a command of ours is PENDING/PROCESSING (connected only:
     * offline, a queued command never reaches the agent). ONLINE when connected and
     * `power/latest/reportedAt` is under [FRESH_MILLIS] old. OFFLINE otherwise.
     */
    fun status(
        link: FirebaseLink,
        reportedAtMillis: Long?,
        serverNowMillis: Long,
        commandStatus: String? = null,
    ): ServerStatus = when {
        link == FirebaseLink.CONNECTING -> ServerStatus.BUSY
        link == FirebaseLink.DISCONNECTED -> ServerStatus.OFFLINE
        commandStatus == "PENDING" || commandStatus == "PROCESSING" -> ServerStatus.BUSY
        reportedAtMillis != null && serverNowMillis - reportedAtMillis < FRESH_MILLIS -> ServerStatus.ONLINE
        else -> ServerStatus.OFFLINE
    }
}
