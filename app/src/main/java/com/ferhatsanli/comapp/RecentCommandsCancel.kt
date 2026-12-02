package com.ferhatsanli.comapp

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ferhatsanli.comapp.ui.glass.GlassButton
import com.ferhatsanli.comapp.ui.glass.GlassColors
import com.ferhatsanli.comapp.ui.glass.LocalGlassPalette
import kotlinx.coroutines.delay

// Recent commands (Console, Developer Mode): cancelling what hasn't finished. Developer texts,
// so English only.

/** How long "Cancel all" waits for its second tap. */
internal const val CANCEL_ALL_CONFIRM_MILLIS = 3_000L

/**
 * "Cancel all unfinished (N)" under the card's title, shown while any command is waiting or
 * claimed. The first tap asks for a second one within a few seconds, so a stray tap can't
 * cancel everything.
 */
@Composable
internal fun CancelAllUnfinished(count: Int, onCancelAll: () -> Unit) {
    if (count <= 0) return
    var confirm by remember { mutableStateOf(false) }
    LaunchedEffect(confirm) {
        if (confirm) {
            delay(CANCEL_ALL_CONFIRM_MILLIS)
            confirm = false
        }
    }
    GlassButton(
        text = if (confirm) "Tap again to cancel $count" else "Cancel all unfinished ($count)",
        accent = GlassColors.Red,
        prominent = confirm,
        onClick = {
            if (confirm) {
                confirm = false
                onCancelAll()
            } else {
                confirm = true
            }
        },
        modifier = Modifier.testTag("cancel_all"),
    )
}

/**
 * The Cancel button inside an expanded row; nothing once the command has finished. A claimed
 * command may already have run on the server, and the note says so.
 */
@Composable
internal fun CancelCommand(command: RecentCommand, onCancel: (String) -> Unit) {
    if (!RecentCommands.cancellable(command.status)) return
    Column(Modifier.fillMaxWidth().padding(top = 6.dp)) {
        if (command.status == "PROCESSING") {
            Text(
                "The server has started it, so it may already have happened there. Cancelling stops the " +
                    "phone waiting and keeps it from being tried again.",
                color = LocalGlassPalette.current.inkMuted,
                fontSize = 12.sp,
            )
        }
        GlassButton(
            text = "Cancel",
            accent = GlassColors.Red,
            prominent = false,
            onClick = { onCancel(command.id) },
            modifier = Modifier.padding(top = 4.dp).testTag("cancel_${command.id}"),
        )
    }
}
