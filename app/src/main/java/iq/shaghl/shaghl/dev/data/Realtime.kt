package iq.shaghl.shaghl.dev.data

import android.os.Handler
import android.os.Looper
import iq.shaghl.shaghl.dev.auth.AuthApi
import iq.shaghl.shaghl.dev.net.ResilientHttp
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import org.json.JSONObject

/** What the store needs from the realtime layer. */
interface RealtimeGateway {
    fun joinConversation(id: String)
    fun sendTyping(conversationId: String, typing: Boolean)
    fun close()
}

/** Callbacks, always invoked on the main thread. */
interface RealtimeListener {
    fun onMessageChange(type: String, message: DbMessage)
    fun onConversationChange()
    fun onTyping(conversationId: String, userId: String, typing: Boolean)
    fun onPresence(conversationId: String, onlineUserIds: Set<String>)
}

class Frame(val topic: String, val event: String, val payload: JSONObject, val ref: String?)

/** Phoenix v1 wire format helpers (pure, unit tested). */
object RealtimeProtocol {
    const val PUBLIC_TOPIC = "realtime:public-messaging"
    fun convTopic(conversationId: String) = "realtime:conv:$conversationId"

    fun parse(text: String): Frame? = try {
        val o = JSONObject(text)
        Frame(o.getString("topic"), o.getString("event"), o.optJSONObject("payload") ?: JSONObject(), o.optString("ref").ifEmpty { null })
    } catch (_: Exception) { null }

    fun frame(topic: String, event: String, payload: JSONObject, ref: String, joinRef: String? = null): String {
        val o = JSONObject().put("topic", topic).put("event", event).put("payload", payload).put("ref", ref)
        if (joinRef != null) o.put("join_ref", joinRef)
        return o.toString()
    }

    fun publicJoinPayload(token: String): JSONObject {
        val changes = org.json.JSONArray()
            .put(JSONObject().put("event", "*").put("schema", "public").put("table", "messages"))
            .put(JSONObject().put("event", "*").put("schema", "public").put("table", "conversations"))
        val config = JSONObject()
            .put("broadcast", JSONObject().put("ack", false).put("self", false))
            .put("presence", JSONObject().put("key", ""))
            .put("postgres_changes", changes)
            .put("private", false)
        return JSONObject().put("config", config).put("access_token", token)
    }

    fun convJoinPayload(token: String, userId: String): JSONObject {
        val config = JSONObject()
            .put("broadcast", JSONObject().put("ack", false).put("self", false))
            .put("presence", JSONObject().put("key", userId))
            .put("postgres_changes", org.json.JSONArray())
            .put("private", true)
        return JSONObject().put("config", config).put("access_token", token)
    }

    fun typingPayload(userId: String, typing: Boolean): JSONObject =
        JSONObject().put("type", "broadcast").put("event", "typing")
            .put("payload", JSONObject().put("user_id", userId).put("typing", typing))

    fun presenceTrackPayload(userId: String): JSONObject =
        JSONObject().put("type", "presence").put("event", "track").put("payload", JSONObject().put("user_id", userId))

    /** postgres_changes frame -> (table, type, record) or null. */
    fun parseChange(f: Frame): Triple<String, String, JSONObject>? {
        if (f.event != "postgres_changes") return null
        val data = f.payload.optJSONObject("data") ?: return null
        val record = data.optJSONObject("record") ?: return null
        return Triple(data.optString("table"), data.optString("type"), record)
    }

    /** presence_state frame -> user ids present (keys). */
    fun presenceStateKeys(f: Frame): Set<String> = f.payload.keys().asSequence().toSet()
}

/**
 * Minimal Supabase Realtime (Phoenix) client over one OkHttp WebSocket.
 * NOT yet exercised against the live server: the pure frame helpers are unit tested,
 * the socket itself needs a real-device check. A polling fallback in the store covers gaps.
 */
class RealtimeClient(
    private val myId: String,
    private val token: suspend () -> String?,
    private val scope: CoroutineScope,
    private val listener: RealtimeListener,
) : RealtimeGateway {
    private val main = Handler(Looper.getMainLooper())
    private val http: OkHttpClient = ResilientHttp.client.newBuilder()
        .readTimeout(0, TimeUnit.MILLISECONDS)
        .pingInterval(25, TimeUnit.SECONDS)
        .build()
    private var ws: WebSocket? = null
    private var closed = false
    private var attempt = 0
    private var refCounter = 1
    private val wanted = LinkedHashSet<String>()
    private val joined = HashSet<String>()
    private var lastToken: String? = null
    private var loop: Job? = null

    private fun nextRef() = (refCounter++).toString()

    fun start() {
        closed = false
        loop = scope.launch { connectLoop() }
    }

    private suspend fun connectLoop() {
        while (scope.isActive && !closed) {
            val t = try { token() } catch (_: Exception) { null }
            if (t == null) { delay(5_000); continue }
            lastToken = t
            val wsUrl = AuthApi.SUPABASE_URL.replaceFirst("https://", "wss://") +
                "/realtime/v1/websocket?apikey=${AuthApi.ANON_KEY}&vsn=1.0.0"
            val done = kotlinx.coroutines.CompletableDeferred<Unit>()
            synchronized(joined) { joined.clear() }
            ws = http.newWebSocket(Request.Builder().url(wsUrl).build(), object : WebSocketListener() {
                override fun onOpen(webSocket: WebSocket, response: Response) {
                    attempt = 0
                    val ref = nextRef()
                    webSocket.send(RealtimeProtocol.frame(RealtimeProtocol.PUBLIC_TOPIC, "phx_join", RealtimeProtocol.publicJoinPayload(t), ref, ref))
                    val ids = synchronized(wanted) { wanted.toList() }
                    ids.forEach { join(webSocket, it, t) }
                }
                override fun onMessage(webSocket: WebSocket, text: String) { handle(text) }
                override fun onClosed(webSocket: WebSocket, code: Int, reason: String) { done.complete(Unit) }
                override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) { done.complete(Unit) }
            })
            // heartbeat + token refresh while this socket lives
            val hb = scope.launch {
                var n = 0
                while (isActive) {
                    delay(25_000); n++
                    ws?.send(RealtimeProtocol.frame("phoenix", "heartbeat", JSONObject(), nextRef()))
                    if (n % 96 == 0) refreshToken() // ~40 min
                }
            }
            done.await()
            hb.cancel()
            if (closed) return
            attempt++
            delay(minOf(30_000L, 1_000L shl minOf(attempt, 5)))
        }
    }

    private suspend fun refreshToken() {
        val t = try { token() } catch (_: Exception) { null } ?: return
        lastToken = t
        val topics = synchronized(joined) { joined.toList() } + RealtimeProtocol.PUBLIC_TOPIC
        topics.forEach { ws?.send(RealtimeProtocol.frame(it, "access_token", JSONObject().put("access_token", t), nextRef())) }
    }

    private fun join(socket: WebSocket, conversationId: String, t: String) {
        val topic = RealtimeProtocol.convTopic(conversationId)
        val ref = nextRef()
        socket.send(RealtimeProtocol.frame(topic, "phx_join", RealtimeProtocol.convJoinPayload(t, myId), ref, ref))
        synchronized(joined) { joined.add(topic) }
        socket.send(RealtimeProtocol.frame(topic, "presence", RealtimeProtocol.presenceTrackPayload(myId), nextRef()))
    }

    override fun joinConversation(id: String) {
        val isNew = synchronized(wanted) { wanted.add(id) }
        val s = ws
        val t = lastToken
        if (isNew && s != null && t != null) join(s, id, t)
    }

    override fun sendTyping(conversationId: String, typing: Boolean) {
        val topic = RealtimeProtocol.convTopic(conversationId)
        if (!synchronized(joined) { joined.contains(topic) }) return
        ws?.send(RealtimeProtocol.frame(topic, "broadcast", RealtimeProtocol.typingPayload(myId, typing), nextRef()))
    }

    private fun handle(text: String) {
        val f = RealtimeProtocol.parse(text) ?: return
        val convPrefix = "realtime:conv:"
        when {
            f.event == "postgres_changes" -> {
                val (table, type, record) = RealtimeProtocol.parseChange(f) ?: return
                try {
                    if (table == "messages") {
                        val m = parseDbMessage(record)
                        main.post { listener.onMessageChange(type, m) }
                    } else if (table == "conversations") {
                        main.post { listener.onConversationChange() }
                    }
                } catch (_: Exception) { /* partial record (e.g. DELETE): ignore */ }
            }
            f.topic.startsWith(convPrefix) && f.event == "broadcast" -> {
                val conv = f.topic.removePrefix(convPrefix)
                val inner = f.payload.optJSONObject("payload") ?: return
                if (f.payload.optString("event") != "typing") return
                val uid = inner.optString("user_id")
                if (uid.isEmpty() || uid == myId) return
                main.post { listener.onTyping(conv, uid, inner.optBoolean("typing")) }
            }
            f.topic.startsWith(convPrefix) && f.event == "presence_state" -> {
                val conv = f.topic.removePrefix(convPrefix)
                val keys = RealtimeProtocol.presenceStateKeys(f)
                presence.getOrPut(conv) { HashSet() }.apply { clear(); addAll(keys) }
                main.post { listener.onPresence(conv, presence[conv]!!.toSet()) }
            }
            f.topic.startsWith(convPrefix) && f.event == "presence_diff" -> {
                val conv = f.topic.removePrefix(convPrefix)
                val set = presence.getOrPut(conv) { HashSet() }
                f.payload.optJSONObject("joins")?.keys()?.forEach { set.add(it) }
                f.payload.optJSONObject("leaves")?.keys()?.forEach { set.remove(it) }
                main.post { listener.onPresence(conv, set.toSet()) }
            }
        }
    }

    private val presence = HashMap<String, HashSet<String>>()

    override fun close() {
        closed = true
        loop?.cancel()
        ws?.close(1000, null)
        ws = null
    }
}
