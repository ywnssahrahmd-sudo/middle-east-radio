package iq.shaghl.admin

import okhttp3.MediaType.Companion.toMediaType
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject

class ApiError(val code: String, message: String) : Exception(message)
class Session(val access: String, val refresh: String, val userId: String)

/** Admin API: sign-in, GET, and admin PATCH/DELETE (RLS enforces admin). Same Supabase project as the Shaghl app. */
object AdminApi {
    private const val URL = "https://fkcskatjsufgsdweznna.supabase.co"
    private const val KEY = "sb_publishable_kooUI36D6QZZ2PKDQypONA_1dzHqxFt"
    private val JSON = "application/json; charset=utf-8".toMediaType()
    private val client = ResilientHttp.client

    private fun authPost(path: String, body: JSONObject, bearer: String? = null): JSONObject {
        val b = Request.Builder().url("$URL$path").header("apikey", KEY).header("Content-Type", "application/json")
        if (bearer != null) b.header("Authorization", "Bearer $bearer")
        client.newCall(b.post(body.toString().toRequestBody(JSON)).build()).execute().use { res ->
            val text = res.body?.string().orEmpty()
            val j = if (text.startsWith("{")) JSONObject(text) else JSONObject()
            if (!res.isSuccessful) {
                val code = j.optString("error_code", j.optString("error", "http_${res.code}"))
                throw ApiError(code, j.optString("msg", j.optString("message", j.optString("error_description", code))))
            }
            return j
        }
    }

    private fun session(j: JSONObject) = Session(
        j.getString("access_token"), j.optString("refresh_token"), j.getJSONObject("user").getString("id"),
    )

    fun signIn(email: String, password: String) =
        session(authPost("/auth/v1/token?grant_type=password", JSONObject().put("email", email).put("password", password)))

    fun refresh(refreshToken: String) =
        session(authPost("/auth/v1/token?grant_type=refresh_token", JSONObject().put("refresh_token", refreshToken)))

    fun recover(email: String) { authPost("/auth/v1/recover", JSONObject().put("email", email)) }

    fun verifyRecovery(email: String, code: String) =
        session(authPost("/auth/v1/verify", JSONObject().put("type", "recovery").put("email", email).put("token", code)))

    fun setPassword(token: String, password: String) {
        val b = Request.Builder().url("$URL/auth/v1/user").header("apikey", KEY)
            .header("Authorization", "Bearer $token").header("Content-Type", "application/json")
            .put(JSONObject().put("password", password).toString().toRequestBody(JSON))
        client.newCall(b.build()).execute().use { if (!it.isSuccessful) throw ApiError("update_failed", "HTTP ${it.code}") }
    }

    private fun req(path: String, token: String) = Request.Builder().url("$URL/rest/v1$path")
        .header("apikey", KEY).header("Authorization", "Bearer $token")

    fun list(path: String, token: String): List<JSONObject> {
        client.newCall(req(path, token).get().build()).execute().use { res ->
            val text = res.body?.string().orEmpty()
            if (!res.isSuccessful) throw ApiError("http_${res.code}", "HTTP ${res.code}: ${text.take(160)}")
            val arr = JSONArray(text)
            return (0 until arr.length()).map { arr.getJSONObject(it) }
        }
    }

    /** list() that retries once without the ORDER clause (columns differ between tables). */
    fun listSafe(path: String, token: String): List<JSONObject> = try {
        list(path, token)
    } catch (e: ApiError) {
        val p = path.replace(Regex("[&?]order=[^&]*"), "").replace("/?", "?").let { if (it.contains("?&")) it.replace("?&", "?") else it }
        if (p == path) throw e else list(p, token)
    }

    /** Exact row count via Content-Range. Returns -1 when the table or filter is not readable. */
    fun count(table: String, filter: String, token: String): Int = try {
        val q = if (filter.isEmpty()) "?select=id" else "?$filter&select=id"
        client.newCall(req("/$table$q", token).header("Prefer", "count=exact").header("Range", "0-0").get().build()).execute().use { res ->
            if (!res.isSuccessful) -1 else res.header("Content-Range")?.substringAfter("/")?.toIntOrNull() ?: -1
        }
    } catch (e: Exception) { -1 }

    /** PATCH one row by id. Throws unless exactly one row came back (RLS blocks silently with an empty result). */
    fun patch(table: String, id: String, body: JSONObject, token: String) {
        val b = req("/$table?id=eq.${java.net.URLEncoder.encode(id, "UTF-8")}", token).header("Prefer", "return=representation")
            .header("Content-Type", "application/json").patch(body.toString().toRequestBody(JSON)).build()
        client.newCall(b).execute().use { res ->
            val t = res.body?.string().orEmpty()
            if (!res.isSuccessful) throw ApiError("http_${res.code}", "HTTP ${res.code}: ${t.take(200)}")
            if (!t.trim().startsWith("[") || JSONArray(t).length() == 0) throw ApiError("no_rows", "لم يتغير اي صف (الصلاحيات ترفض او الصف غير موجود)")
        }
    }

    fun delete(table: String, id: String, token: String) {
        val b = req("/$table?id=eq.${java.net.URLEncoder.encode(id, "UTF-8")}", token).header("Prefer", "return=representation").delete().build()
        client.newCall(b).execute().use { res ->
            val t = res.body?.string().orEmpty()
            if (!res.isSuccessful) throw ApiError("http_${res.code}", "HTTP ${res.code}: ${t.take(200)}")
            if (!t.trim().startsWith("[") || JSONArray(t).length() == 0) throw ApiError("no_rows", "لم يحذف اي صف (الصلاحيات ترفض او الصف غير موجود)")
        }
    }

    /** POST an RPC; the error body (which carries codes like cannot_delete_admin) is surfaced in the message. */
    fun rpc(name: String, body: JSONObject, token: String): String {
        val b = Request.Builder().url("$URL/rest/v1/rpc/$name").header("apikey", KEY)
            .header("Authorization", "Bearer $token").header("Content-Type", "application/json")
            .post(body.toString().toRequestBody(JSON)).build()
        client.newCall(b).execute().use { res ->
            val t = res.body?.string().orEmpty()
            if (!res.isSuccessful) throw ApiError("rpc_${res.code}", t.take(300))
            return t
        }
    }

    /** v4: admin_delete_user(p_user). Deletes the account permanently, including the other side's
     *  copy of their conversations; storage files stay orphaned (known). Friendly Arabic errors. */
    fun deleteUser(userId: String, token: String) {
        try {
            rpc("admin_delete_user", JSONObject().put("p_user", userId), token)
        } catch (e: ApiError) {
            val m = e.message.orEmpty()
            throw ApiError("delete_user_failed", when {
                m.contains("cannot_delete_admin") -> "لا يمكن حذف حساب ادمن."
                m.contains("cannot_delete_self_via_admin") -> "لا يمكنك حذف حسابك الخاص من لوحة الادمن."
                else -> "فشل حذف الحساب: ${m.take(200)}"
            })
        }
    }

    fun isAdmin(userId: String, token: String): Boolean {
        try {
            val b = Request.Builder().url("$URL/rest/v1/rpc/is_admin").header("apikey", KEY)
                .header("Authorization", "Bearer $token").header("Content-Type", "application/json")
                .post("{}".toRequestBody(JSON)).build()
            client.newCall(b).execute().use { res ->
                val t = res.body?.string().orEmpty().trim()
                if (res.isSuccessful) return t == "true"
            }
        } catch (e: Exception) { }
        return try { list("/admin_users?user_id=eq.$userId&select=user_id&limit=1", token).isNotEmpty() } catch (e: Exception) { false }
    }
}
