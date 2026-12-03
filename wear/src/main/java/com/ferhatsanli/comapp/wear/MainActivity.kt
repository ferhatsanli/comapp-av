package com.ferhatsanli.comapp.wear

import android.os.Bundle
import android.os.SystemClock
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.wear.compose.foundation.lazy.TransformingLazyColumn
import androidx.wear.compose.foundation.lazy.rememberTransformingLazyColumnState
import androidx.wear.compose.material3.AppScaffold
import androidx.wear.compose.material3.Button
import androidx.wear.compose.material3.CircularProgressIndicator
import androidx.wear.compose.material3.ListHeader
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.ScreenScaffold
import androidx.wear.compose.material3.Text
import com.ferhatsanli.comapp.shared.WatchSignInProtocol
import com.google.android.gms.tasks.Tasks
import com.google.android.gms.wearable.CapabilityClient
import com.google.android.gms.wearable.MessageClient
import com.google.android.gms.wearable.Wearable
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import kotlinx.coroutines.delay
import java.util.UUID

private const val TAG = "ComAppWear"

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                AppScaffold {
                    WatchApp()
                }
            }
        }
    }
}

@Composable
private fun WatchApp() {
    val auth = remember { FirebaseAuth.getInstance() }
    var user by remember { mutableStateOf(auth.currentUser?.takeUnless { it.isAnonymous }) }
    DisposableEffect(auth) {
        val listener = FirebaseAuth.AuthStateListener { user = it.currentUser?.takeUnless { u -> u.isAnonymous } }
        auth.addAuthStateListener(listener)
        onDispose { auth.removeAuthStateListener(listener) }
    }
    val signedIn = user
    if (signedIn == null) SignInScreen(auth) else ComputersScreen(auth, signedIn)
}

/**
 * Sign-in handed over from the phone through the Wearable Data Layer (the watch's own Credential
 * Manager cannot sign in on the Galaxy Watch7). The phone answers with a Google ID token, and
 * Firebase keeps the session on the watch from then on. The token is never logged or stored.
 */
@Composable
private fun SignInScreen(auth: FirebaseAuth) {
    val context = LocalContext.current
    var state by remember { mutableStateOf<PhoneSignInState>(PhoneSignInState.Idle) }

    fun signInWith(idToken: String) {
        auth.signInWithCredential(GoogleAuthProvider.getCredential(idToken, null))
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    Log.i(TAG, "Signed in with the phone's Google account")
                } else {
                    state = PhoneSignInState.Failed
                    Log.e(TAG, "Firebase sign-in failed: ${task.exception?.javaClass?.simpleName}")
                }
            }
    }

    DisposableEffect(Unit) {
        val client = Wearable.getMessageClient(context)
        val listener = MessageClient.OnMessageReceivedListener { event ->
            val step = PhoneSignIn.received(state, event.path, event.sourceNodeId, event.data)
            if (step.state != state) Log.i(TAG, "Phone sign-in: ${step.state}")
            state = step.state
            step.idToken?.let(::signInWith)
        }
        client.addListener(listener)
        onDispose { client.removeListener(listener) }
    }

    /**
     * Sends request [requestId] to every reachable phone node. [onNodes] gets the nodes before the
     * send (so even a very quick answer finds them), [onSent] whether any send succeeded.
     */
    fun sendRequest(requestId: String, onNodes: (Set<String>) -> Unit, onSent: (Boolean) -> Unit = {}) {
        Wearable.getCapabilityClient(context)
            .getCapability(WatchSignInProtocol.PHONE_CAPABILITY, CapabilityClient.FILTER_REACHABLE)
            .addOnSuccessListener { info ->
                val nodes = info.nodes.map { it.id }.toSet()
                onNodes(nodes)
                if (nodes.isEmpty()) return@addOnSuccessListener
                val messages = Wearable.getMessageClient(context)
                val sends = nodes.map { node ->
                    messages.sendMessage(node, WatchSignInProtocol.PATH_REQUEST, WatchSignInProtocol.requestPayload(requestId))
                }
                Tasks.whenAllComplete(sends).addOnCompleteListener { onSent(sends.any { it.isSuccessful }) }
            }
            .addOnFailureListener { failure ->
                Log.e(TAG, "Could not look for the phone: ${failure.localizedMessage}")
                onNodes(emptySet())
            }
    }

    // While waiting: the same request again every few seconds (ComApp may not be open on the
    // phone yet, and a Data Layer message only reaches a listener registered right then), and
    // NoAnswer after 60 s.
    val waiting = state as? PhoneSignInState.Waiting
    LaunchedEffect(waiting?.requestId) {
        val requestId = waiting?.requestId ?: return@LaunchedEffect
        while (true) {
            val wait = PhoneSignIn.nextWakeDelay(state, SystemClock.elapsedRealtime()) ?: break
            delay(wait)
            val current = state
            if (current !is PhoneSignInState.Waiting || current.requestId != requestId) break
            state = PhoneSignIn.tick(current, SystemClock.elapsedRealtime())
            if (state == PhoneSignInState.NoAnswer) {
                Log.w(TAG, "No answer from the phone")
                break
            }
            sendRequest(requestId, onNodes = { nodes -> state = PhoneSignIn.resent(state, requestId, nodes) })
        }
    }

    fun start() {
        state = PhoneSignInState.Sending
        val requestId = UUID.randomUUID().toString()
        sendRequest(
            requestId,
            onNodes = { nodes ->
                state = PhoneSignIn.sent(requestId, nodes, SystemClock.elapsedRealtime())
                if (nodes.isEmpty()) Log.w(TAG, "No phone with ComApp is connected")
            },
            onSent = { anySent ->
                val current = state
                if (!anySent && current is PhoneSignInState.Waiting && current.requestId == requestId) {
                    state = PhoneSignInState.NoPhone
                    Log.w(TAG, "The sign-in request reached no phone")
                }
            },
        )
    }

    val busy = PhoneSignIn.busy(state)
    val message = when (state) {
        PhoneSignInState.Sending, is PhoneSignInState.Waiting -> stringResource(R.string.signin_open_phone)
        PhoneSignInState.SigningIn -> stringResource(R.string.signin_signing_in)
        PhoneSignInState.NoPhone -> stringResource(R.string.signin_no_phone)
        PhoneSignInState.NoAnswer -> stringResource(R.string.signin_no_answer)
        PhoneSignInState.CancelledOnPhone -> stringResource(R.string.signin_cancelled)
        PhoneSignInState.Failed -> stringResource(R.string.signin_failed)
        PhoneSignInState.Idle -> null
    }
    val isError = state == PhoneSignInState.NoPhone || state == PhoneSignInState.NoAnswer ||
        state == PhoneSignInState.Failed

    val listState = rememberTransformingLazyColumnState()
    ScreenScaffold(scrollState = listState) { contentPadding ->
        TransformingLazyColumn(state = listState, contentPadding = contentPadding) {
            item { ListHeader { Text("ComApp") } }
            if (busy) {
                item {
                    Box(Modifier.fillMaxWidth().padding(vertical = 8.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(Modifier.size(32.dp))
                    }
                }
            } else {
                item {
                    Button(
                        onClick = { start() },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text(stringResource(R.string.signin_with_phone)) },
                    )
                }
            }
            message?.let { text ->
                item {
                    Text(
                        text,
                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (isError) MaterialTheme.colorScheme.error else Color.Unspecified,
                    )
                }
            }
        }
    }
}

/** Phase 0 probe: the computers paired on the phone, read-only, plus sign out. */
@Composable
private fun ComputersScreen(auth: FirebaseAuth, user: FirebaseUser) {
    var computers by remember { mutableStateOf<List<Computer>?>(null) }
    var failed by remember { mutableStateOf(false) }

    DisposableEffect(user.uid) {
        val ref = FirebaseDatabase.getInstance().getReference("users/${user.uid}/devices")
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                failed = false
                computers = Computers.fromEntries(
                    snapshot.children.mapNotNull { child ->
                        val id = child.key ?: return@mapNotNull null
                        id to child.child("name").getValue(String::class.java)
                    }.toMap(),
                )
            }

            override fun onCancelled(error: DatabaseError) {
                failed = true
                Log.e(TAG, "Could not read the computers: ${error.message}")
            }
        }
        ref.addValueEventListener(listener)
        onDispose { ref.removeEventListener(listener) }
    }

    val listState = rememberTransformingLazyColumnState()
    ScreenScaffold(scrollState = listState) { contentPadding ->
        TransformingLazyColumn(state = listState, contentPadding = contentPadding) {
            item { ListHeader { Text(stringResource(R.string.computers_title)) } }
            val list = computers
            when {
                failed -> item { CenteredText(stringResource(R.string.computers_error)) }
                list == null -> item { CenteredText(stringResource(R.string.computers_loading)) }
                list.isEmpty() -> item { CenteredText(stringResource(R.string.computers_none)) }
                else -> list.forEach { computer -> item(key = computer.id) { CenteredText(computer.name) } }
            }
            item {
                Button(
                    onClick = { auth.signOut() },
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                    label = { Text(stringResource(R.string.account_sign_out)) },
                )
            }
        }
    }
}

@Composable
private fun CenteredText(text: String) {
    Text(
        text,
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        textAlign = TextAlign.Center,
    )
}
