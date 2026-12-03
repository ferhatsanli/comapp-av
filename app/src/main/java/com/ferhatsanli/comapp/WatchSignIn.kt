package com.ferhatsanli.comapp

import android.content.Context
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.ferhatsanli.comapp.shared.WatchSignInProtocol
import com.ferhatsanli.comapp.shared.WatchSignInProtocol.Outgoing
import com.ferhatsanli.comapp.shared.WatchSignInProtocol.WatchRequest
import com.google.android.gms.wearable.MessageClient
import com.google.android.gms.wearable.Wearable
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import kotlinx.coroutines.launch

/** The phone's part of the watch sign-in hand-over (protocol: [WatchSignInProtocol]). */
internal object WatchSignIn {
    /**
     * A request the phone should show: a valid `/comapp/signin/request`, and only while the
     * phone itself is signed in with Google (its token is what the watch gets).
     */
    fun incoming(path: String, sourceNodeId: String, data: ByteArray, providerIds: List<String>): WatchRequest? {
        if (GoogleAuthProvider.PROVIDER_ID !in providerIds) return null
        return WatchSignInProtocol.parseRequest(path, sourceNodeId, data)
    }

    /**
     * The watch sends the same request again every few seconds until it is answered: only a
     * request id that is neither on screen ([showing]) nor answered already ([handledIds]) is new.
     */
    fun isNew(incoming: WatchRequest, showing: WatchRequest?, handledIds: Set<String>): Boolean =
        incoming.requestId != showing?.requestId && incoming.requestId !in handledIds
}

/**
 * While this screen is on (started) and signed in with Google: listens for a watch asking to
 * sign in, asks the user, and answers the requesting watch only, with a fresh Google ID token or
 * a cancel. The token is never logged or stored.
 */
@Composable
internal fun WatchSignInHandover(user: FirebaseUser) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val scope = rememberCoroutineScope()
    var request by remember { mutableStateOf<WatchRequest?>(null) }
    var busy by remember { mutableStateOf(false) }
    var failed by remember { mutableStateOf(false) }
    // Request ids already answered or replaced, so their resends do not show the dialog again.
    val handledIds = remember { mutableSetOf<String>() }

    DisposableEffect(lifecycleOwner, user.uid) {
        val client = Wearable.getMessageClient(context)
        val listener = MessageClient.OnMessageReceivedListener { event ->
            val incoming = WatchSignIn.incoming(
                event.path, event.sourceNodeId, event.data, user.providerData.map { it.providerId },
            ) ?: return@OnMessageReceivedListener
            if (!WatchSignIn.isNew(incoming, request, handledIds)) return@OnMessageReceivedListener
            AppLog.info("Watch", "The watch asks to sign in")
            request?.let { handledIds += it.requestId }
            request = incoming
            busy = false
            failed = false
        }
        var listening = false
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START -> if (!listening) {
                    client.addListener(listener)
                    listening = true
                }
                Lifecycle.Event.ON_STOP -> if (listening) {
                    client.removeListener(listener)
                    listening = false
                }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            if (listening) client.removeListener(listener)
        }
    }

    fun send(message: Outgoing) {
        Wearable.getMessageClient(context).sendMessage(message.nodeId, message.path, message.data)
            .addOnFailureListener { failure ->
                AppLog.error("Watch", "Could not answer the watch: ${failure.localizedMessage}")
            }
    }

    fun cancel(pending: WatchRequest) {
        handledIds += pending.requestId
        send(WatchSignInProtocol.cancelReply(pending))
        AppLog.info("Watch", "Watch sign-in cancelled")
        request = null
    }

    fun confirm(pending: WatchRequest) {
        busy = true
        failed = false
        scope.launch {
            val token = try {
                freshGoogleIdToken(context)
            } catch (_: GetCredentialCancellationException) {
                // The account choice was closed: the dialog stays, the user can try again or cancel.
                AppLog.info("Watch", "Google account choice for the watch was closed")
                busy = false
                return@launch
            }
            busy = false
            if (request != pending) return@launch // a newer request replaced this one
            if (token == null) {
                failed = true
                return@launch
            }
            handledIds += pending.requestId
            send(WatchSignInProtocol.tokenReply(pending, token))
            AppLog.info("Watch", "Sent the sign-in to the watch")
            request = null
        }
    }

    request?.let { pending ->
        WatchSignInDialog(
            email = user.email.orEmpty(),
            busy = busy,
            failed = failed,
            onCancel = { cancel(pending) },
            onConfirm = { confirm(pending) },
        )
    }
}

/** "Sign in on your watch with <email>?" with Cancel / Sign in. */
@Composable
internal fun WatchSignInDialog(
    email: String,
    busy: Boolean,
    failed: Boolean,
    onCancel: () -> Unit,
    onConfirm: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = { if (!busy) onCancel() },
        title = { Text(stringResource(R.string.watch_signin_title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(stringResource(R.string.watch_signin_text, email))
                if (failed) Text(stringResource(R.string.watch_signin_failed), color = MaterialTheme.colorScheme.error)
            }
        },
        confirmButton = {
            TextButton(onClick = onConfirm, enabled = !busy) { Text(stringResource(R.string.watch_signin_confirm)) }
        },
        dismissButton = {
            TextButton(onClick = onCancel, enabled = !busy) { Text(stringResource(R.string.common_cancel)) }
        },
    )
}

/**
 * A new Google ID token for the account already used on this phone, or null when that fails.
 * Throws [GetCredentialCancellationException] when the user closes the account choice.
 */
private suspend fun freshGoogleIdToken(context: Context): String? {
    val option = GetGoogleIdOption.Builder()
        .setServerClientId(context.getString(R.string.default_web_client_id))
        .setFilterByAuthorizedAccounts(true)
        .setAutoSelectEnabled(true)
        .build()
    val request = GetCredentialRequest.Builder().addCredentialOption(option).build()
    return try {
        val credential = CredentialManager.create(context).getCredential(context, request).credential
        if (credential is CustomCredential && credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
            GoogleIdTokenCredential.createFrom(credential.data).idToken
        } else {
            AppLog.error("Watch", "Unexpected credential type for the watch: ${credential.type}")
            null
        }
    } catch (cancelled: GetCredentialCancellationException) {
        throw cancelled
    } catch (failure: GetCredentialException) {
        AppLog.error("Watch", "Could not get a Google token for the watch: ${failure.type}")
        null
    }
}
