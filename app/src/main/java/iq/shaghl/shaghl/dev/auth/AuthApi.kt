package iq.shaghl.shaghl.dev.auth

import iq.shaghl.shaghl.dev.net.ResilientHttp
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import iq.shaghl.shaghl.dev.data.HttpException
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
    /** auth.users.created_at, 0 when unknown. Used to detect brand-new accounts. */
    val userCreatedAtEpochSec: Long = 0,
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
            userCreatedAtEpochSec = parseIsoEpoch(user.optString("created_at")),
        )
    }

    private fun parseIsoEpoch(iso: String): Long = try {
        java.time.Instant.parse(if (iso.endsWith("Z") || iso.contains('+')) iso else iso + "Z").epochSecond
    } catch (_: Exception) { 0L }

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
                .put("data", JSONObject().put("full_name", fullName).put("terms_accepted", true)),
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

    /** Google ID-token exchange. [rawNonce] matches the sha256 nonce sent to Google (HAKAM flow). */
    fun signInWithGoogleIdToken(idToken: String, rawNonce: String? = null): AuthSession {
        val payload = JSONObject().put("provider", "google").put("id_token", idToken)
        if (rawNonce != null) payload.put("nonce", rawNonce)
        val json = post("/auth/v1/token?grant_type=id_token", payload)
        return sessionFrom(json, "")
    }

        /** 4ax stage-2 registration details: age + governorate on the profile. */
    fun updateRegistrationDetails(bearer: String, userId: String, ageYears: Int, governorateId: Int, countryCode: String, areaId: Int) {
        val req = Request.Builder()
            .url("$SUPABASE_URL/rest/v1/profiles?id=eq.$userId")
            .header("apikey", ANON_KEY)
            .header("Authorization", "Bearer $bearer")
            .patch(JSONObject().put("age", ageYears).put("governorate_id", governorateId).put("country_code", countryCode).put("area_id", areaId).toString().toRequestBody(JSON))
            .build()
        try {
            client.newCall(req).execute().use { res ->
                if (!res.isSuccessful) throw AuthException("http_" + res.code, "HTTP ${res.code}")
            }
        } catch (e: java.io.IOException) {
            Thread.sleep(800)
            client.newCall(req).execute().use { res ->
                if (!res.isSuccessful) throw AuthException("http_" + res.code, "HTTP ${res.code}")
            }
        }
    }

/** Sets profiles.account_type ('individual' | 'employer') for the signed-in user. */
    fun updateAccountType(bearer: String, userId: String, accountType: String) {
        val req = Request.Builder()
            .url("$SUPABASE_URL/rest/v1/profiles?id=eq.$userId")
            .header("apikey", ANON_KEY)
            .header("Authorization", "Bearer $bearer")
            .patch(JSONObject().put("account_type", accountType).toString().toRequestBody(JSON))
            .build()
        try {
            client.newCall(req).execute().use { res ->
                if (!res.isSuccessful) throw AuthException("http_" + res.code, "HTTP ${res.code}")
            }
        } catch (e: java.io.IOException) {
            Thread.sleep(800)
            client.newCall(req).execute().use { res ->
                if (!res.isSuccessful) throw AuthException("http_" + res.code, "HTTP ${res.code}")
            }
        }
    }

    fun refresh(refreshToken: String): AuthSession {
        val json = post(
            "/auth/v1/token?grant_type=refresh_token",
            JSONObject().put("refresh_token", refreshToken),
        )
        return sessionFrom(json, "")
    }

    /** Liveness check for a restored session: 4xx = the account is gone (deleted server-side)
     *  or the token is dead; IOException = just offline, keep the cached session. */
    fun getUser(accessToken: String) {
        val req = Request.Builder()
            .url("$SUPABASE_URL/auth/v1/user")
            .header("apikey", ANON_KEY)
            .header("Authorization", "Bearer $accessToken")
            .build()
        client.newCall(req).execute().use { res ->
            if (!res.isSuccessful) throw AuthException("user_gone", "HTTP ${res.code}")
        }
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
