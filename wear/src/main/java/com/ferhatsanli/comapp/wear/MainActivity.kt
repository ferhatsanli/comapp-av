package com.ferhatsanli.comapp.wear

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.wear.compose.foundation.lazy.TransformingLazyColumn
import androidx.wear.compose.foundation.lazy.rememberTransformingLazyColumnState
import androidx.wear.compose.material3.AppScaffold
import androidx.wear.compose.material3.Button
import androidx.wear.compose.material3.ListHeader
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.ScreenScaffold
import androidx.wear.compose.material3.Text
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import kotlinx.coroutines.launch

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

/** Google sign-in through Credential Manager ("Sign in with Google"), the same account as on the phone. */
@Composable
private fun SignInScreen(auth: FirebaseAuth) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    val failed = stringResource(R.string.signin_failed)
    val noAccount = stringResource(R.string.signin_no_account)
    val cannotOpen = stringResource(R.string.signin_cannot_open)

    fun signIn() {
        busy = true
        error = null
        // The "Sign in with Google" flow, not GetGoogleIdOption: that one's account picker
        // crashes Samsung's Credential Manager on the Watch7 when "Continue" is tapped.
        val option = GetSignInWithGoogleOption.Builder(context.getString(R.string.default_web_client_id))
            .build()
        val request = GetCredentialRequest.Builder().addCredentialOption(option).build()
        scope.launch {
            try {
                val credential = CredentialManager.create(context).getCredential(context, request).credential
                if (credential is CustomCredential &&
                    credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
                ) {
                    val token = GoogleIdTokenCredential.createFrom(credential.data).idToken
                    auth.signInWithCredential(GoogleAuthProvider.getCredential(token, null))
                        .addOnCompleteListener { task ->
                            busy = false
                            if (task.isSuccessful) {
                                Log.i(TAG, "Signed in with Google")
                            } else {
                                error = task.exception?.localizedMessage ?: failed
                                Log.e(TAG, "Firebase sign-in failed: $error")
                            }
                        }
                } else {
                    busy = false
                    error = noAccount
                    Log.e(TAG, "Unexpected credential type: ${credential.type}")
                }
            } catch (_: GetCredentialCancellationException) {
                busy = false // the user closed the picker: nothing to report
            } catch (failure: GetCredentialException) {
                busy = false
                error = "$cannotOpen (${failure.type}: ${failure.localizedMessage})"
                Log.e(TAG, "Google sign-in could not start: ${failure.type}: ${failure.localizedMessage}")
            }
        }
    }

    val listState = rememberTransformingLazyColumnState()
    ScreenScaffold(scrollState = listState) { contentPadding ->
        TransformingLazyColumn(state = listState, contentPadding = contentPadding) {
            item { ListHeader { Text("ComApp") } }
            item {
                Button(
                    onClick = { if (!busy) signIn() },
                    enabled = !busy,
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text(stringResource(R.string.signin_google)) },
                )
            }
            error?.let { message ->
                item {
                    Text(
                        message,
                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            }
        }
    }
}

/** Phase 0 probe: the computers paired on the phone, read-only, plus sign out. */
@Composable
private fun ComputersScreen(auth: FirebaseAuth, user: FirebaseUser) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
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
                    onClick = {
                        auth.signOut()
                        scope.launch {
                            runCatching { CredentialManager.create(context).clearCredentialState(ClearCredentialStateRequest()) }
                        }
                    },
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
