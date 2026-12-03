package iq.shaghl.shaghl.dev.auth

import java.net.InetAddress
import java.util.concurrent.TimeUnit
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject

/**
 * Direct Supabase auth client (no SDK) so the build stays lean and the Iraqi-
 * network DNS workaround from the Flutter app (lib/core/network.dart) ports
 * cleanly: some Iraqi ISPs fail to resolve *.supabase.co, so on a system-DNS
 * failure we resolve through Cloudflare's DNS-over-HTTPS endpoint by IP.
 */
private class IraqiFriendlyDns : okhttp3.Dns {
    private val dohClient = OkHttpClient.Builder()
        .connectTimeout(6, TimeUnit.SECONDS)
        .readTimeout(8, TimeUnit.SECONDS)
        .build()

    // Cached pool: a hung system lookup parks one thread without queueing later lookups.
    private val executor = java.util.concurrent.Executors.newCachedThreadPool()
    private val cache = java.util.concurrent.ConcurrentHashMap<String, List<InetAddress>>()

    // Same DoH fallback chain as the Flutter app's ResilientHttpOverrides (queried by IP literal).
    private val dohEndpoints = listOf(
        "https://1.1.1.1/dns-query",
        "https://8.8.8.8/resolve",
        "https://9.9.9.9:5053/dns-query",
    )

    override fun lookup(hostname: String): List<InetAddress> {
        cache[hostname]?.let { return it }
        try {
            val r = executor.submit<List<InetAddress>> { okhttp3.Dns.SYSTEM.lookup(hostname) }
                .get(4, TimeUnit.SECONDS)
            if (r.isNotEmpty()) {
                cache[hostname] = r
                return r
            }
        } catch (e: Exception) {
            if (!hostname.endsWith("supabase.co")) throw java.net.UnknownHostException(hostname)
        }
        for (base in dohEndpoints) {
            try {
                val req = Request.Builder()
                    .url("$base?name=$hostname&type=A")
                    .header("accept", "application/dns-json")
                    .build()
                dohClient.newCall(req).execute().use { res ->
                    val body = res.body?.string() ?: return@use
                    val answers = JSONObject(body).optJSONArray("Answer") ?: return@use
                    val out = ArrayList<InetAddress>()
                    for (i in 0 until answers.length()) {
                        val a = answers.optJSONObject(i) ?: continue
                        if (a.optInt("type") == 1) out.add(InetAddress.getByName(a.getString("data")))
                    }
                    if (out.isNotEmpty()) {
                        cache[hostname] = out
                        return out
                    }
                }
            } catch (_: Exception) { /* try the next resolver */ }
        }
        throw java.net.UnknownHostException(hostname)
    }
}

data class AuthSession(
    val accessToken: String,
    val refreshToken: String,
    val expiresAtEpochSec: Long,
    val userId: String,
    val email: String,
)

class AuthException(val code: String, message: String) : Exception(message)

object AuthApi {
    const val SUPABASE_URL = "https://fkcskatjsufgsdweznna.supabase.co"
    const val ANON_KEY = "sb_publishable_kooUI36D6QZZ2PKDQypONA_1dzHqxFt"
    const val GOOGLE_SERVER_CLIENT_ID =
        "140386596909-fm1rm261fnv5c481rn0tu11m439k2hkj.apps.googleusercontent.com"

    private val JSON = "application/json; charset=utf-8".toMediaType()
    private val client = OkHttpClient.Builder()
        .dns(IraqiFriendlyDns())
        .connectTimeout(8, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()

    private fun post(path: String, payload: JSONObject, bearer: String? = null): JSONObject {
        try {
            return postOnce(path, payload, bearer)
        } catch (e: java.io.IOException) {
            Thread.sleep(800)
            return postOnce(path, payload, bearer) // single retry: flaky Iraqi mobile data
        }
    }

    private fun postOnce(path: String, payload: JSONObject, bearer: String? = null): JSONObject {
        val b = Request.Builder()
            .url("$SUPABASE_URL$path")
            .header("apikey", ANON_KEY)
            .header("Content-Type", "application/json")
        if (bearer != null) b.header("Authorization", "Bearer $bearer")
        val req = b.post(payload.toString().toRequestBody(JSON)).build()
        client.newCall(req).execute().use { res ->
            val text = res.body?.string().orEmpty()
            val json = if (text.startsWith("{")) JSONObject(text) else JSONObject()
            if (!res.isSuccessful) {
                val code = json.optString("error_code", json.optString("error", "http_${res.code}"))
                val msg = json.optString("msg", json.optString("message", json.optString("error_description", code)))
                throw AuthException(code, msg)
            }
            return json
        }
    }

    private fun sessionFrom(json: JSONObject, fallbackEmail: String): AuthSession {
        val user = json.optJSONObject("user") ?: JSONObject()
        return AuthSession(
            accessToken = json.getString("access_token"),
            refreshToken = json.getString("refresh_token"),
            expiresAtEpochSec = System.currentTimeMillis() / 1000 + json.optLong("expires_in", 3600),
            userId = user.optString("id"),
            email = user.optString("email", fallbackEmail),
        )
    }

    /** Email+password login. Throws AuthException("email_not_confirmed") for unverified signups. */
    fun signIn(email: String, password: String): AuthSession {
        val json = post(
            "/auth/v1/token?grant_type=password",
            JSONObject().put("email", email).put("password", password),
        )
        return sessionFrom(json, email)
    }

    /** Signup. Returns a session only if email confirmation is off; otherwise null -> OTP screen. */
    fun signUp(fullName: String, email: String, password: String): AuthSession? {
        val json = post(
            "/auth/v1/signup",
            JSONObject()
                .put("email", email)
                .put("password", password)
                .put("data", JSONObject().put("full_name", fullName)),
        )
        return if (json.has("access_token")) sessionFrom(json, email) else null
    }

    fun verifySignupOtp(email: String, token: String): AuthSession {
        val json = post(
            "/auth/v1/verify",
            JSONObject().put("type", "signup").put("email", email).put("token", token),
        )
        return sessionFrom(json, email)
    }

    fun resendSignupOtp(email: String) {
        post("/auth/v1/resend", JSONObject().put("type", "signup").put("email", email))
    }

    fun requestPasswordRecovery(email: String) {
        post("/auth/v1/recover", JSONObject().put("email", email))
    }

    fun verifyRecoveryOtp(email: String, token: String): AuthSession {
        val json = post(
            "/auth/v1/verify",
            JSONObject().put("type", "recovery").put("email", email).put("token", token),
        )
        return sessionFrom(json, email)
    }

    fun updatePassword(accessToken: String, newPassword: String) {
        val b = Request.Builder()
            .url("$SUPABASE_URL/auth/v1/user")
            .header("apikey", ANON_KEY)
            .header("Authorization", "Bearer $accessToken")
            .header("Content-Type", "application/json")
            .put(JSONObject().put("password", newPassword).toString().toRequestBody(JSON))
        client.newCall(b.build()).execute().use { res ->
            if (!res.isSuccessful) throw AuthException("update_failed", "HTTP ${res.code}")
        }
    }

    fun signInWithGoogleIdToken(idToken: String): AuthSession {
        val json = post(
            "/auth/v1/token?grant_type=id_token",
            JSONObject().put("provider", "google").put("id_token", idToken),
        )
        return sessionFrom(json, "")
    }

    fun refresh(refreshToken: String): AuthSession {
        val json = post(
            "/auth/v1/token?grant_type=refresh_token",
            JSONObject().put("refresh_token", refreshToken),
        )
        return sessionFrom(json, "")
    }

    fun signOut(accessToken: String) {
        try {
            val b = Request.Builder()
                .url("$SUPABASE_URL/auth/v1/logout")
                .header("apikey", ANON_KEY)
                .header("Authorization", "Bearer $accessToken")
                .post("".toRequestBody(null))
            client.newCall(b.build()).execute().close()
        } catch (_: Exception) { /* local sign-out proceeds regardless */ }
    }

    fun fetchFullName(accessToken: String, userId: String): String {
        val req = Request.Builder()
            .url("$SUPABASE_URL/rest/v1/profiles?id=eq.$userId&select=full_name")
            .header("apikey", ANON_KEY)
            .header("Authorization", "Bearer $accessToken")
            .build()
        client.newCall(req).execute().use { res ->
            val text = res.body?.string().orEmpty()
            if (!res.isSuccessful || !text.startsWith("[")) return ""
            val arr = JSONArray(text)
            return if (arr.length() > 0) arr.getJSONObject(0).optString("full_name", "") else ""
        }
    }
}
