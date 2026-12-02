package com.ferhatsanli.comapp

import android.content.res.Resources
import com.ferhatsanli.comapp.shared.PingProtocol

/** The phone's words for [PingProtocol] values (the command shapes live in `:shared`). */
internal object PingTexts {
    /** Error codes shared by several commands, in words; null for ones that need no explanation. */
    fun describeError(res: Resources, code: String?, action: String? = null): String? = when (code) {
        "BAD_INPUT" -> if (action == PingProtocol.OPEN_APP_ACTION) res.getString(R.string.cmd_err_app_gone) else null
        "NOT_PERMITTED" -> res.getString(
            when (action) {
                PingProtocol.MEDIA_ACTION -> R.string.cmd_err_media_permission
                PingProtocol.SLEEP_ACTION -> R.string.cmd_err_sleep_permission
                PingProtocol.SYSTEM_UPDATE_CANCEL_ACTION -> R.string.cmd_err_cancel_permission
                else -> R.string.cmd_err_admin_setup
            },
        )
        "UPDATE_RUNNING" -> res.getString(R.string.cmd_err_update_running)
        "SLEEP_CYCLE_ACTIVE" -> res.getString(R.string.cmd_err_sleep_cycle)
        else -> null
    }

    /** "Tailscale" line of System Info for a /power/latest tailscale value. */
    fun tailscaleLabel(res: Resources, state: String?): String? = when (state) {
        "RUNNING" -> R.string.ts_connected
        "STOPPED" -> R.string.ts_off
        "STARTING" -> R.string.ts_starting
        "NEEDS_LOGIN" -> R.string.ts_needs_login
        "DAEMON_OFF" -> R.string.ts_daemon_off
        "NOT_INSTALLED" -> R.string.ts_not_installed
        "UNKNOWN" -> R.string.common_unknown
        else -> null
    }?.let(res::getString)

    /** 80 -> "1 h 20 min", 120 -> "2 h", 2 -> "2 min" (in English). */
    fun formatDuration(res: Resources, totalMinutes: Int): String {
        val hours = totalMinutes / 60
        val minutes = totalMinutes % 60
        return when {
            hours > 0 && minutes > 0 -> res.getString(R.string.duration_h_min, hours, minutes)
            hours > 0 -> res.getString(R.string.duration_h, hours)
            else -> res.getString(R.string.duration_min, minutes)
        }
    }
}
