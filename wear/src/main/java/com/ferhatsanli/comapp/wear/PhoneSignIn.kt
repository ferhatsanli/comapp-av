package com.ferhatsanli.comapp.wear

import com.ferhatsanli.comapp.shared.WatchSignInProtocol
import com.ferhatsanli.comapp.shared.WatchSignInProtocol.Reply

/** Where "Sign in with phone" stands on the watch. */
internal sealed interface PhoneSignInState {
    /** Nothing asked yet (or the last try ended); the button is shown. */
    data object Idle : PhoneSignInState

    /** Looking for the phone and sending the request. */
    data object Sending : PhoneSignInState

    /**
     * Request [requestId] was first sent at [sentAtMillis] and has gone to [nodes] so far (it is
     * sent again while waiting); waiting for the phone's answer.
     */
    data class Waiting(val requestId: String, val nodes: Set<String>, val sentAtMillis: Long) : PhoneSignInState

    /** The phone sent a token; Firebase sign-in is running. */
    data object SigningIn : PhoneSignInState

    data object NoPhone : PhoneSignInState
    data object NoAnswer : PhoneSignInState
    data object CancelledOnPhone : PhoneSignInState
    data object Failed : PhoneSignInState
}

/** The result of an incoming message: the next state, plus the ID token when one arrived. */
internal class PhoneSignInStep(val state: PhoneSignInState, val idToken: String? = null) {
    override fun toString() = "PhoneSignInStep(state=$state, token=${idToken != null})"
}

/** Pure state rules for the phone hand-over, kept free of Android so they run as plain JUnit. */
internal object PhoneSignIn {
    /** After asking the Data Layer for phone nodes and sending the request to them. */
    fun sent(requestId: String, reachedNodes: Set<String>, nowMillis: Long): PhoneSignInState =
        if (reachedNodes.isEmpty()) PhoneSignInState.NoPhone
        else PhoneSignInState.Waiting(requestId, reachedNodes, nowMillis)

    /** A resend of [requestId] went to [reachedNodes]: answers from those count too. */
    fun resent(state: PhoneSignInState, requestId: String, reachedNodes: Set<String>): PhoneSignInState =
        if (state is PhoneSignInState.Waiting && state.requestId == requestId) {
            state.copy(nodes = state.nodes + reachedNodes)
        } else {
            state
        }

    /**
     * How long to wait before the next resend or the timeout, whichever comes first; null when
     * no request is waiting.
     */
    fun nextWakeDelay(state: PhoneSignInState, nowMillis: Long): Long? {
        if (state !is PhoneSignInState.Waiting) return null
        val left = WatchSignInProtocol.TIMEOUT_MILLIS - (nowMillis - state.sentAtMillis)
        return minOf(WatchSignInProtocol.RESEND_INTERVAL_MILLIS, left).coerceAtLeast(0L)
    }

    /** Waiting longer than [WatchSignInProtocol.TIMEOUT_MILLIS] ends in NoAnswer. */
    fun tick(state: PhoneSignInState, nowMillis: Long): PhoneSignInState =
        if (state is PhoneSignInState.Waiting && nowMillis - state.sentAtMillis >= WatchSignInProtocol.TIMEOUT_MILLIS) {
            PhoneSignInState.NoAnswer
        } else {
            state
        }

    /**
     * A message from [sourceNodeId]. Only an answer to the current request, from a node it went
     * to, counts; everything else leaves the state as it is.
     */
    fun received(state: PhoneSignInState, path: String, sourceNodeId: String, data: ByteArray): PhoneSignInStep {
        if (state !is PhoneSignInState.Waiting || sourceNodeId !in state.nodes) return PhoneSignInStep(state)
        val reply = WatchSignInProtocol.parseReply(path, data) ?: return PhoneSignInStep(state)
        if (reply.requestId != state.requestId) return PhoneSignInStep(state)
        return when (reply) {
            is Reply.Token -> PhoneSignInStep(PhoneSignInState.SigningIn, reply.idToken)
            is Reply.Cancel -> PhoneSignInStep(PhoneSignInState.CancelledOnPhone)
        }
    }

    /** True while a new request must not be started. */
    fun busy(state: PhoneSignInState): Boolean =
        state is PhoneSignInState.Sending || state is PhoneSignInState.Waiting || state is PhoneSignInState.SigningIn
}
