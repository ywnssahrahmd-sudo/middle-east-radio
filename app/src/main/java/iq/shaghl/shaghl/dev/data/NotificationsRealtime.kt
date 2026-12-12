package iq.shaghl.shaghl.dev.data

import iq.shaghl.shaghl.dev.auth.AuthApi
import iq.shaghl.shaghl.dev.net.ResilientHttp
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import okhttp3.Request
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import org.json.JSONArray
import org.json.JSONObject

/**
 * Best-effort realtime signal for the signed-in user's notifications.
 *
 * It only ever says "something changed, reload"; the data always comes from a
 * normal authenticated REST read, so a dropped socket can never lose a row.
 * The caller keeps a short poll running alongside, which is the path that
 * guarantees foreground delivery.
 */
class NotificationsRealtime(
    private val userId: String,
    private val token: suspend () -> String?,
    private val scope: CoroutineScope,
    private val onChange: () -> Unit,
) {
    private val http = ResilientHttp.client.newBuilder()
        .readTimeout(0, TimeUnit.MILLISECONDS)
        .pingInterval(25, TimeUnit.SECONDS)
        .build()
    private var ws: WebSocket? = null
    private var closed = false
    private var ref = 1
    private var loop: Job? = null
    private val topic = "realtime:notifications:$userId"

    fun start() {
        closed = false
        loop = scope.launch { connectLoop() }
    }

    fun stop() {
        closed = true
        ws?.close(1000, null)
        loop?.cancel()
    }

    private fun nextRef() = (ref++).toString()

    private fun joinPayload(t: String): JSONObject {
        val changes = JSONArray().put(
            JSONObject()
                .put("event", "INSERT")
                .put("schema", "public")
                .put("table", "notifications")
                .put("filter", "user_id=eq.$userId"),
        )
        val config = JSONObject()
            .put("broadcast", JSONObject().put("ack", false).put("self", false))
            .put("presence", JSONObject().put("key", ""))
            .put("postgres_changes", changes)
        return JSONObject().put("config", config).put("access_token", t)
    }

    private suspend fun connectLoop() {
        var attempt = 0
        while (scope.isActive && !closed) {
            val t = try { token() } catch (_: Exception) { null }
            if (t == null) { delay(5_000); continue }
            val url = AuthApi.SUPABASE_URL.replaceFirst("https://", "wss://") +
                "/realtime/v1/websocket?apikey=${AuthApi.ANON_KEY}&vsn=1.0.0"
            val done = CompletableDeferred<Unit>()
            ws = http.newWebSocket(Request.Builder().url(url).build(), object : WebSocketListener() {
                override fun onOpen(webSocket: WebSocket, response: Response) {
                    attempt = 0
                    val r = nextRef()
                    webSocket.send(RealtimeProtocol.frame(RealtimeProtocol.PUBLIC_TOPIC, "phx_join", RealtimeProtocol.publicJoinPayload(t), r, r))
                    val jr = nextRef()
                    webSocket.send(RealtimeProtocol.frame(topic, "phx_join", joinPayload(t), jr, jr))
                }

                override fun onMessage(webSocket: WebSocket, text: String) {
                    if (text.contains("postgres_changes") && text.contains("notifications")) onChange()
                }

                override fun onClosed(webSocket: WebSocket, code: Int, reason: String) { done.complete(Unit) }
                override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) { done.complete(Unit) }
            })
            val hb = scope.launch {
                while (isActive) {
                    delay(25_000)
                    ws?.send(RealtimeProtocol.frame("phoenix", "heartbeat", JSONObject(), nextRef()))
                }
            }
            done.await()
            hb.cancel()
            if (closed) return
            attempt++
            delay(minOf(30_000L, 1_000L shl minOf(attempt, 5)))
        }
    }
}
