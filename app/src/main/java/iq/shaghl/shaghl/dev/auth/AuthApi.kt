package iq.shaghl.shaghl.dev.auth

import iq.shaghl.shaghl.dev.net.ResilientHttp
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject

/**
 * Direct Supabase auth client (no SDK). All calls go through the shared
 * resilient client (net/ResilientHttp) so auth and content share the same
 * Iraqi-network DNS workaround and timeouts.
 */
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
    private val client = ResilientHttp.client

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
        if (json.has("access_token")) return sessionFrom(json, email)
        // gotrue repeated signup: HTTP 200, no session, and no email is actually sent.
        // The user object comes back with an empty identities array (and on some
        // gotrue versions code = user_repeated_signup). Treat it as already-registered
        // instead of sending the user to a code screen for an email that never arrives.
        val identities = json.optJSONArray("identities")
            ?: json.optJSONObject("user")?.optJSONArray("identities")
        if (json.optString("code") == "user_repeated_signup" ||
            (identities != null && identities.length() == 0)
        ) {
            throw AuthException("email_already_registered", "repeated signup")
        }
        return null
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
