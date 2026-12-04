package iq.shaghl.shaghl.dev.data

import iq.shaghl.shaghl.dev.auth.AuthApi
import iq.shaghl.shaghl.dev.net.ResilientHttp
import java.io.IOException
import java.net.URLEncoder
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.Request
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject

data class DbMessage(
    val id: Long,
    val conversationId: String,
    val senderId: String,
    val body: String,
    val replyToId: Long?,
    val reaction: String?,
    val status: String, // sent | delivered | seen
    val createdAt: Long,
    val deleted: Boolean,
    val type: String = "text", // text | image | audio
    val mediaPath: String? = null,
    val mediaDurationMs: Long = 0L,
)

data class DbConversation(
    val id: String,
    val userA: String,
    val userB: String,
    val jobId: String?,
    val lastMessageAt: Long,
) {
    fun other(me: String) = if (userA == me) userB else userA
}

data class PeerInfo(val id: String, val name: String, val avatarUrl: String?, val accountType: String?)

data class JobBrief(val title: String, val company: String, val city: String)

fun parseIsoMillis(s: String?): Long {
    if (s.isNullOrBlank()) return 0L
    return try {
        java.time.OffsetDateTime.parse(s).toInstant().toEpochMilli()
    } catch (_: Exception) {
        try { java.time.Instant.parse(s).toEpochMilli() } catch (_: Exception) { 0L }
    }
}

fun parseDbMessage(o: JSONObject): DbMessage = DbMessage(
    id = o.getLong("id"),
    conversationId = o.getString("conversation_id"),
    senderId = o.getString("sender_id"),
    body = if (o.isNull("body")) "" else o.optString("body"),
    replyToId = if (o.isNull("reply_to_id") || !o.has("reply_to_id")) null else o.getLong("reply_to_id"),
    reaction = if (o.isNull("reaction") || !o.has("reaction")) null else o.optString("reaction").ifEmpty { null },
    status = o.optString("status", "sent").ifEmpty { "sent" },
    createdAt = parseIsoMillis(o.optString("created_at")),
    deleted = o.optBoolean("deleted", false),
    type = o.optString("type", "text").ifEmpty { "text" },
    mediaPath = if (o.isNull("media_path") || !o.has("media_path")) null else o.optString("media_path").ifEmpty { null },
    mediaDurationMs = o.optLong("media_duration_ms", 0L),
)

fun parseDbConversation(o: JSONObject): DbConversation = DbConversation(
    id = o.getString("id"),
    userA = o.getString("user_a"),
    userB = o.getString("user_b"),
    jobId = if (o.isNull("job_id") || !o.has("job_id")) null else o.getString("job_id"),
    lastMessageAt = parseIsoMillis(o.optString("last_message_at")),
)

/** Everything the Messages tab needs from the server. Faked in tests. */
interface MessagesBackend {
    suspend fun conversations(): List<DbConversation>
    suspend fun peers(ids: List<String>): List<PeerInfo>
    suspend fun recentMessages(limit: Int): List<DbMessage>
    /** conversation id -> number of messages from the other side not yet seen. */
    suspend fun unreadCounts(me: String): Map<String, Int>
    /** Oldest first. */
    suspend fun thread(conversationId: String): List<DbMessage>
    suspend fun send(conversationId: String, senderId: String, body: String, replyToId: Long?): DbMessage
    suspend fun markIncoming(conversationId: String, me: String, status: String)
    suspend fun react(messageId: Long, reaction: String?)
    suspend fun delete(messageId: Long)
    suspend fun startConversation(other: String, jobId: String?): String
    suspend fun job(jobId: String): JobBrief?
    /** 4w: upload a local file to the private chat-media bucket, returns the storage path. */
    suspend fun uploadMedia(conversationId: String, file: java.io.File, contentType: String, ext: String): String = throw MessagesException("unsupported")
    /** Insert a media message (the file must already be uploaded). */
    suspend fun sendMedia(conversationId: String, senderId: String, type: String, path: String, durationMs: Long?, replyToId: Long?): DbMessage = throw MessagesException("unsupported")
    suspend fun signedUrl(path: String): String? = null
    suspend fun removeMedia(path: String) {}
}

class MessagesException(val code: String) : Exception(code)

class HttpMessagesBackend(
    private val token: suspend () -> String?,
    private val refresh: suspend () -> String?,
) : MessagesBackend {
    private val json = "application/json; charset=utf-8".toMediaType()

    private suspend fun <T> withAuth(block: (String) -> T): T = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
        val t = token() ?: throw HttpException(401)
        try {
            return@withContext block(t)
        } catch (e: HttpException) {
            if (e.code != 401) throw e
        }
        val t2 = refresh() ?: throw HttpException(401)
        block(t2)
    }

    private fun call(method: String, path: String, bearer: String, body: JSONObject?, returning: Boolean = false): String {
        val b = Request.Builder()
            .url("${AuthApi.SUPABASE_URL}/rest/v1$path")
            .header("apikey", AuthApi.ANON_KEY)
            .header("Authorization", "Bearer $bearer")
        if (returning) b.header("Prefer", "return=representation")
        when (method) {
            "GET" -> b.get()
            "POST" -> b.post((body ?: JSONObject()).toString().toRequestBody(json))
            "PATCH" -> b.patch((body ?: JSONObject()).toString().toRequestBody(json))
            else -> throw IllegalArgumentException(method)
        }
        fun once(): String = ResilientHttp.client.newCall(b.build()).execute().use { res ->
            val text = res.body?.string().orEmpty()
            if (!res.isSuccessful) throw HttpException(res.code, text.take(400))
            text
        }
        if (method != "GET") return once()
        return try { once() } catch (e: IOException) { Thread.sleep(800); once() }
    }

    private fun enc(s: String) = URLEncoder.encode(s, "UTF-8")

    override suspend fun conversations(): List<DbConversation> = withAuth { t ->
        val arr = JSONArray(call("GET", "/conversations?select=*&order=last_message_at.desc", t, null))
        (0 until arr.length()).map { parseDbConversation(arr.getJSONObject(it)) }
    }

    override suspend fun peers(ids: List<String>): List<PeerInfo> {
        if (ids.isEmpty()) return emptyList()
        return withAuth { t ->
            val arr = JSONArray(call("GET", "/profiles?id=in.(${ids.joinToString(",")})&select=id,full_name,avatar_url,account_type", t, null))
            (0 until arr.length()).map {
                val o = arr.getJSONObject(it)
                PeerInfo(
                    o.getString("id"), o.optString("full_name"),
                    if (o.isNull("avatar_url")) null else o.optString("avatar_url").ifEmpty { null },
                    if (o.isNull("account_type")) null else o.optString("account_type").ifEmpty { null },
                )
            }
        }
    }

    override suspend fun recentMessages(limit: Int): List<DbMessage> = withAuth { t ->
        val arr = JSONArray(call("GET", "/messages?select=*&order=created_at.desc&limit=$limit", t, null))
        (0 until arr.length()).map { parseDbMessage(arr.getJSONObject(it)) }
    }

    override suspend fun unreadCounts(me: String): Map<String, Int> = withAuth { t ->
        val arr = JSONArray(call("GET", "/messages?select=conversation_id&sender_id=neq.$me&status=neq.seen&deleted=eq.false&limit=1000", t, null))
        val out = HashMap<String, Int>()
        for (i in 0 until arr.length()) {
            val c = arr.getJSONObject(i).getString("conversation_id")
            out[c] = (out[c] ?: 0) + 1
        }
        out
    }

    override suspend fun thread(conversationId: String): List<DbMessage> = withAuth { t ->
        val arr = JSONArray(call("GET", "/messages?conversation_id=eq.$conversationId&select=*&order=created_at.desc&limit=50", t, null))
        (0 until arr.length()).map { parseDbMessage(arr.getJSONObject(it)) }.reversed()
    }

    override suspend fun send(conversationId: String, senderId: String, body: String, replyToId: Long?): DbMessage = withAuth { t ->
        val o = JSONObject().put("conversation_id", conversationId).put("sender_id", senderId).put("body", body)
        if (replyToId != null) o.put("reply_to_id", replyToId)
        val arr = JSONArray(call("POST", "/messages", t, o, returning = true))
        parseDbMessage(arr.getJSONObject(0))
    }

    override suspend fun markIncoming(conversationId: String, me: String, status: String) {
        withAuth { t ->
            val extra = if (status == "delivered") "&status=eq.sent" else "&status=neq.seen"
            call("PATCH", "/messages?conversation_id=eq.$conversationId&sender_id=neq.$me$extra", t, JSONObject().put("status", status))
        }
    }

    override suspend fun react(messageId: Long, reaction: String?) {
        withAuth { t -> call("PATCH", "/messages?id=eq.$messageId", t, JSONObject().put("reaction", reaction ?: JSONObject.NULL)) }
    }

    override suspend fun delete(messageId: Long) {
        withAuth { t -> call("PATCH", "/messages?id=eq.$messageId", t, JSONObject().put("deleted", true)) }
    }

    override suspend fun startConversation(other: String, jobId: String?): String = withAuth { t ->
        val body = JSONObject().put("p_other", other).put("p_job", jobId ?: JSONObject.NULL)
        val req = Request.Builder()
            .url("${AuthApi.SUPABASE_URL}/rest/v1/rpc/start_conversation")
            .header("apikey", AuthApi.ANON_KEY)
            .header("Authorization", "Bearer $t")
            .post(body.toString().toRequestBody(json))
            .build()
        ResilientHttp.client.newCall(req).execute().use { res ->
            val text = res.body?.string().orEmpty()
            if (res.code == 401) throw HttpException(401, text.take(200))
            if (!res.isSuccessful) throw MessagesException(rpcErrorCode(text))
            // PostgREST returns the uuid as a JSON string.
            text.trim().trim('"')
        }
    }

    override suspend fun uploadMedia(conversationId: String, file: java.io.File, contentType: String, ext: String): String {
        val path = "conversations/$conversationId/${java.util.UUID.randomUUID()}.$ext"
        withAuth { t ->
            val req = Request.Builder()
                .url("${AuthApi.SUPABASE_URL}/storage/v1/object/chat-media/$path")
                .header("apikey", AuthApi.ANON_KEY)
                .header("Authorization", "Bearer $t")
                .header("x-upsert", "false")
                .post(file.asRequestBody(contentType.toMediaType()))
                .build()
            ResilientHttp.client.newCall(req).execute().use { res ->
                val text = res.body?.string().orEmpty()
                if (!res.isSuccessful) throw HttpException(res.code, text.take(300))
            }
        }
        return path
    }

    override suspend fun sendMedia(conversationId: String, senderId: String, type: String, path: String, durationMs: Long?, replyToId: Long?): DbMessage = withAuth { t ->
        val o = JSONObject().put("conversation_id", conversationId).put("sender_id", senderId).put("body", "")
            .put("type", type).put("media_path", path)
        if (durationMs != null) o.put("media_duration_ms", durationMs)
        if (replyToId != null) o.put("reply_to_id", replyToId)
        parseDbMessage(JSONArray(call("POST", "/messages", t, o, returning = true)).getJSONObject(0))
    }

    override suspend fun signedUrl(path: String): String? = withAuth { t ->
        val req = Request.Builder()
            .url("${AuthApi.SUPABASE_URL}/storage/v1/object/sign/chat-media/$path")
            .header("apikey", AuthApi.ANON_KEY)
            .header("Authorization", "Bearer $t")
            .post(JSONObject().put("expiresIn", 3600).toString().toRequestBody(json))
            .build()
        ResilientHttp.client.newCall(req).execute().use { res ->
            val text = res.body?.string().orEmpty()
            if (res.code == 401) throw HttpException(401, text.take(200))
            if (!res.isSuccessful) return@use null
            val u = JSONObject(text).optString("signedURL").ifEmpty { return@use null }
            if (u.startsWith("http")) u else if (u.startsWith("/storage/v1")) AuthApi.SUPABASE_URL + u else AuthApi.SUPABASE_URL + "/storage/v1" + u
        }
    }

    override suspend fun removeMedia(path: String) {
        withAuth { t ->
            val req = Request.Builder()
                .url("${AuthApi.SUPABASE_URL}/storage/v1/object/chat-media/$path")
                .header("apikey", AuthApi.ANON_KEY)
                .header("Authorization", "Bearer $t")
                .delete().build()
            ResilientHttp.client.newCall(req).execute().use { res -> if (!res.isSuccessful && res.code == 401) throw HttpException(401) }
        }
    }

    override suspend fun job(jobId: String): JobBrief? = withAuth { t ->
        val j = ContentApi.getActiveJob(t, jobId) ?: return@withAuth null
        JobBrief(j.title, j.companyName.orEmpty(), (j.areaNameAr ?: j.governorateNameAr).orEmpty())
    }
}

/** The RPC raises plain codes (not_authenticated, blocked, ...). Pull the first known one out. */
fun rpcErrorCode(body: String): String {
    val known = listOf("not_authenticated", "invalid_user", "user_not_found", "blocked", "job_not_found", "not_job_participants")
    return known.firstOrNull { body.contains(it) } ?: "unknown"
}
