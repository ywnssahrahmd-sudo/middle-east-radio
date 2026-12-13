package com.younis.hakam.admin.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.longOrNull
import kotlinx.serialization.json.put
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.util.concurrent.TimeUnit

/** The HAKAM Supabase project the app and the web panel already use. Only the public publishable key is here. */
object Cfg {
    const val BASE = "https://edicrsjkrahrnfbgpexe.supabase.co"
    const val KEY = "sb_publishable_tjOO4UgrneFgqeYDdXX9Jw_LsZxfIqM"
}

class ApiException(val status: Int, val code: String?, val serverMessage: String?) :
    Exception(serverMessage ?: "HTTP $status")

class Api(private val session: SessionStore) {

    private val client = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(40, TimeUnit.SECONDS)
        .build()

    private val jsonMedia = "application/json; charset=utf-8".toMediaType()
    private val refreshMutex = Mutex()

    val json = Json { ignoreUnknownKeys = true; explicitNulls = false; isLenient = true }

    // ---------- auth ----------

    suspend fun signIn(email: String, password: String): Unit = withContext(Dispatchers.IO) {
        val body = buildJsonObject {
            put("email", email.trim())
            put("password", password)
        }
        val (code, text) = send(request("/auth/v1/token?grant_type=password", null, body, "POST"))
        if (code !in 200..299) throw parseError(code, text)
        applyToken(text)
    }

    suspend fun signOut() {
        withContext(Dispatchers.IO) {
            val token = session.access
            if (token != null) runCatching { send(request("/auth/v1/logout", token, null, "POST")) }
        }
        session.clear()
    }

    private fun applyToken(text: String) {
        val o = json.parseToJsonElement(text).obj()
        val access = o.str("access_token")
        val refresh = o.str("refresh_token")
        val expiresIn = o["expires_in"]?.jsonPrimitive?.longOrNull ?: 3600L
        val user = o["user"]?.obj() ?: JsonObject(emptyMap())
        val email = user.str("email").ifBlank { null }
        val role = (user["app_metadata"] as? JsonObject)?.str("role")?.ifBlank { null }
        session.save(access, refresh, email, role, System.currentTimeMillis() + expiresIn * 1000L)
    }

    private fun refreshBlocking(): Boolean {
        val rt = session.refresh ?: return false
        val body = buildJsonObject { put("refresh_token", rt) }
        val (code, text) = send(request("/auth/v1/token?grant_type=refresh_token", null, body, "POST"))
        if (code !in 200..299) return false
        applyToken(text)
        return true
    }

    private suspend fun freshToken(force: Boolean = false): String? = refreshMutex.withLock {
        val current = session.access ?: return null
        val stale = session.expiresAt - System.currentTimeMillis() < 60_000L
        if (force || stale) {
            if (refreshBlocking()) session.access else current
        } else current
    }

    // ---------- rest ----------

    suspend fun rpc(name: String, body: JsonObject = JsonObject(emptyMap())): JsonElement =
        call("POST", "/rest/v1/rpc/$name", body)

    suspend fun table(pathAndQuery: String): JsonElement = call("GET", "/rest/v1/$pathAndQuery", null)

    private suspend fun call(method: String, path: String, body: JsonElement?): JsonElement =
        withContext(Dispatchers.IO) {
            val token = freshToken() ?: throw ApiException(401, "not_authenticated", "not_authenticated")
            var (code, text) = send(request(path, token, body, method))
            if (code == 401) {
                val renewed = refreshMutex.withLock { refreshBlocking() }
                if (renewed) {
                    val again = send(request(path, session.access, body, method))
                    code = again.first
                    text = again.second
                }
            }
            if (code !in 200..299) throw parseError(code, text)
            if (text.isBlank()) JsonNull else json.parseToJsonElement(text)
        }

    private fun request(path: String, token: String?, body: JsonElement?, method: String): Request {
        val b = Request.Builder().url(Cfg.BASE + path)
            .header("apikey", Cfg.KEY)
            .header("Accept", "application/json")
        if (token != null) b.header("Authorization", "Bearer $token")
        when (method) {
            "GET" -> b.get()
            else -> b.post((body?.toString() ?: "{}").toRequestBody(jsonMedia))
        }
        return b.build()
    }

    private fun send(r: Request): Pair<Int, String> =
        client.newCall(r).execute().use { res -> res.code to (res.body?.string() ?: "") }

    private fun parseError(status: Int, body: String): ApiException {
        val o = runCatching { json.parseToJsonElement(body) as? JsonObject }.getOrNull()
        val code = (o?.get("code") as? JsonPrimitive)?.contentOrNull
        val msg = (o?.get("message") as? JsonPrimitive)?.contentOrNull
            ?: (o?.get("error_description") as? JsonPrimitive)?.contentOrNull
            ?: (o?.get("msg") as? JsonPrimitive)?.contentOrNull
        return ApiException(status, code, msg)
    }
}

// ---------- json helpers ----------

fun JsonElement?.obj(): JsonObject = this as? JsonObject ?: JsonObject(emptyMap())

fun JsonElement?.arr(): List<JsonObject> = (this as? JsonArray)?.mapNotNull { it as? JsonObject } ?: emptyList()

fun JsonObject.str(key: String): String {
    val v = this[key] ?: return ""
    if (v is JsonNull) return ""
    return (v as? JsonPrimitive)?.contentOrNull ?: v.toString()
}

fun JsonObject.long(key: String): Long? = (this[key] as? JsonPrimitive)?.longOrNull

fun JsonObject.int(key: String): Int = long(key)?.toInt() ?: 0

fun JsonObject.bool(key: String): Boolean = (this[key] as? JsonPrimitive)?.booleanOrNull ?: false

fun JsonObject.has(key: String): Boolean = this[key] != null && this[key] !is JsonNull
