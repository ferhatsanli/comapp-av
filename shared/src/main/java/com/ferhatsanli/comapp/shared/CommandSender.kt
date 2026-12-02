package com.ferhatsanli.comapp.shared

import com.google.firebase.database.FirebaseDatabase

/** The two database operations sending a command needs; Firebase in the apps, a fake in tests. */
interface CommandStore {
    /** A new push ID under [path], or null if none could be made. */
    fun newKey(path: String): String?

    /** Writes [value] at [path]; [onDone] gets null on success, else the failure. */
    fun write(path: String, value: Any, onDone: (Exception?) -> Unit)
}

class FirebaseCommandStore(private val database: FirebaseDatabase) : CommandStore {
    override fun newKey(path: String): String? = database.getReference(path).push().key

    override fun write(path: String, value: Any, onDone: (Exception?) -> Unit) {
        database.getReference(path).setValue(value)
            .addOnSuccessListener { onDone(null) }
            .addOnFailureListener { onDone(it) }
    }
}

sealed interface SendResult {
    /** The command is in the database with [id]; the agent picks it up from there. */
    data class Sent(val id: String) : SendResult

    data object NoId : SendResult

    data class Failed(val error: Exception) : SendResult
}

/**
 * The one way to send a command (phone, watch, later AppFunctions). [dataPath] is
 * `users/{uid}/data/{deviceId}`; [payload] comes from [PingProtocol]. An [upload] goes first to
 * `uploads/{id}` under the same ID, and the command is written only once that has succeeded.
 */
object CommandSender {
    fun sendCommand(
        store: CommandStore,
        dataPath: String,
        payload: Map<String, Any>,
        upload: Map<String, Any>? = null,
        onResult: (SendResult) -> Unit,
    ) {
        val commandsPath = "$dataPath/commands"
        val id = store.newKey(commandsPath) ?: return onResult(SendResult.NoId)
        val writeCommand = {
            store.write("$commandsPath/$id", payload) { error ->
                onResult(if (error == null) SendResult.Sent(id) else SendResult.Failed(error))
            }
        }
        if (upload == null) {
            writeCommand()
        } else {
            store.write("$dataPath/uploads/$id", upload) { error ->
                if (error == null) writeCommand() else onResult(SendResult.Failed(error))
            }
        }
    }
}
