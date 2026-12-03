package com.ferhatsanli.comapp.shared

/**
 * The phone hands its Google sign-in to the watch over the Wearable Data Layer (the watch's own
 * Credential Manager cannot sign in on the Galaxy Watch7):
 *
 * 1. watch -> phone nodes with [PHONE_CAPABILITY]: [PATH_REQUEST], payload = a fresh request id.
 *    A Data Layer message reaches only a listener that is registered right then, so the watch sends
 *    the same request again every [RESEND_INTERVAL_MILLIS] until it gets an answer or times out:
 *    the user may open ComApp on the phone after asking. The phone shows each request id once.
 * 2. phone (MainActivity open, signed in with Google) asks the user, then answers the requesting
 *    node only: [PATH_TOKEN] with request id + Google ID token, or [PATH_CANCEL] with the request id.
 * 3. the watch signs in to Firebase with that ID token; Firebase keeps the session from then on.
 *
 * The request id lets the watch ignore late answers to an older request. The token is never
 * logged or stored; [Reply.toString] hides it.
 */
object WatchSignInProtocol {
    /** Declared by the phone app in `res/values/wear.xml`. */
    const val PHONE_CAPABILITY = "comapp_phone"
    const val PATH_REQUEST = "/comapp/signin/request"
    const val PATH_TOKEN = "/comapp/signin/token"
    const val PATH_CANCEL = "/comapp/signin/cancel"

    /** How long the watch waits for the phone's answer. */
    const val TIMEOUT_MILLIS = 60_000L

    /** How often the watch sends the same request again while it waits. */
    const val RESEND_INTERVAL_MILLIS = 3_000L

    private const val SEPARATOR = '\n'

    /** A message to one node. */
    class Outgoing(val nodeId: String, val path: String, val data: ByteArray) {
        override fun toString() = "Outgoing(nodeId=$nodeId, path=$path, ${data.size} bytes)"
    }

    /** A sign-in request the phone received from a watch. */
    data class WatchRequest(val nodeId: String, val requestId: String)

    /** What the watch got back from the phone. */
    sealed interface Reply {
        val requestId: String

        class Token(override val requestId: String, val idToken: String) : Reply {
            override fun toString() = "Token(requestId=$requestId)"
        }

        data class Cancel(override val requestId: String) : Reply
    }

    fun requestPayload(requestId: String): ByteArray = requestId.toByteArray(Charsets.UTF_8)

    /** The phone's side: a valid request from [sourceNodeId], or null for any other message. */
    fun parseRequest(path: String, sourceNodeId: String, data: ByteArray): WatchRequest? {
        if (path != PATH_REQUEST || sourceNodeId.isBlank()) return null
        val requestId = data.toString(Charsets.UTF_8)
        if (!isValidRequestId(requestId)) return null
        return WatchRequest(sourceNodeId, requestId)
    }

    fun tokenReply(request: WatchRequest, idToken: String): Outgoing {
        require(idToken.isNotEmpty() && SEPARATOR !in idToken) { "invalid ID token" }
        return Outgoing(
            request.nodeId,
            PATH_TOKEN,
            "${request.requestId}$SEPARATOR$idToken".toByteArray(Charsets.UTF_8),
        )
    }

    fun cancelReply(request: WatchRequest): Outgoing =
        Outgoing(request.nodeId, PATH_CANCEL, request.requestId.toByteArray(Charsets.UTF_8))

    /** The watch's side: a token or cancel answer, or null for any other or malformed message. */
    fun parseReply(path: String, data: ByteArray): Reply? {
        val text = data.toString(Charsets.UTF_8)
        return when (path) {
            PATH_TOKEN -> {
                val requestId = text.substringBefore(SEPARATOR, "")
                val token = text.substringAfter(SEPARATOR, "")
                if (isValidRequestId(requestId) && token.isNotEmpty()) Reply.Token(requestId, token) else null
            }
            PATH_CANCEL -> if (isValidRequestId(text)) Reply.Cancel(text) else null
            else -> null
        }
    }

    private fun isValidRequestId(id: String) =
        id.isNotEmpty() && id.length <= 64 && id.all { it.isLetterOrDigit() || it == '-' }
}
