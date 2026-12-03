package iq.shaghl.shaghl.dev.data

import iq.shaghl.shaghl.dev.auth.AuthApi
import iq.shaghl.shaghl.dev.net.ResilientHttp
import java.io.IOException
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject

class HttpException(val code: Int) : Exception("HTTP $code")

data class Job(
    val id: String,
    val title: String,
    val description: String,
    val salaryText: String?,
    val jobType: String,
    val companyName: String?,
)

data class Post(
    val id: String,
    val body: String?,
    val mediaUrls: List<String>,
    val authorName: String?,
    val authorAvatarUrl: String?,
    val likeCount: Int,
    val commentCount: Int,
    val likedByMe: Boolean,
)

/** Read-side content API against Supabase PostgREST (mirrors Flutter JobService/PostService). */
object ContentApi {
    private val JSON = "application/json; charset=utf-8".toMediaType()

    private fun get(path: String, bearer: String): String {
        try {
            return getOnce(path, bearer)
        } catch (e: IOException) {
            Thread.sleep(800)
            return getOnce(path, bearer) // single retry, same policy as auth
        }
    }

    private fun getOnce(path: String, bearer: String): String {
        val req = Request.Builder()
            .url("${AuthApi.SUPABASE_URL}/rest/v1$path")
            .header("apikey", AuthApi.ANON_KEY)
            .header("Authorization", "Bearer $bearer")
            .build()
        ResilientHttp.client.newCall(req).execute().use { res ->
            val text = res.body?.string().orEmpty()
            if (!res.isSuccessful) throw HttpException(res.code)
            return text
        }
    }

    /** Insert or delete one row (likes). Throws HttpException on failure. */
    private fun write(method: String, path: String, bearer: String, body: JSONObject?) {
        val b = Request.Builder()
            .url("${AuthApi.SUPABASE_URL}/rest/v1$path")
            .header("apikey", AuthApi.ANON_KEY)
            .header("Authorization", "Bearer $bearer")
        when (method) {
            "POST" -> b.post((body ?: JSONObject()).toString().toRequestBody(JSON))
            "DELETE" -> b.delete()
            else -> throw IllegalArgumentException(method)
        }
        ResilientHttp.client.newCall(b.build()).execute().use { res ->
            if (!res.isSuccessful) throw HttpException(res.code)
        }
    }

    fun listJobs(bearer: String): List<Job> {
        val arr = JSONArray(
            get("/jobs?is_active=eq.true&order=created_at.desc&limit=50&select=*,companies(name)", bearer)
        )
        val out = ArrayList<Job>()
        for (i in 0 until arr.length()) {
            val j = arr.getJSONObject(i)
            out.add(
                Job(
                    id = j.getString("id"),
                    title = j.optString("title"),
                    description = j.optString("description"),
                    salaryText = j.optNullableString("salary_text"),
                    jobType = j.optString("job_type", "full_time"),
                    companyName = j.optJSONObject("companies")?.optNullableString("name"),
                )
            )
        }
        return out
    }

    fun listPosts(bearer: String, userId: String): List<Post> {
        val arr = JSONArray(
            get(
                "/posts?is_hidden=eq.false&order=created_at.desc&limit=50" +
                    "&select=*,profiles!posts_author_id_fkey(full_name,avatar_url),likes(count),comments(count)",
                bearer,
            )
        )
        val ids = ArrayList<String>()
        for (i in 0 until arr.length()) ids.add(arr.getJSONObject(i).getString("id"))
        val liked = HashSet<String>()
        if (ids.isNotEmpty()) {
            try {
                val likedRows = JSONArray(
                    get("/likes?user_id=eq.$userId&post_id=in.(${ids.joinToString(",")})&select=post_id", bearer)
                )
                for (i in 0 until likedRows.length()) liked.add(likedRows.getJSONObject(i).getString("post_id"))
            } catch (_: Exception) { /* liked flags stay false; counts still render */ }
        }
        val out = ArrayList<Post>()
        for (i in 0 until arr.length()) {
            val p = arr.getJSONObject(i)
            val profile = p.optJSONObject("profiles")
            val media = ArrayList<String>()
            val mu = p.optJSONArray("media_urls")
            if (mu != null) for (k in 0 until mu.length()) media.add(mu.getString(k))
            out.add(
                Post(
                    id = p.getString("id"),
                    body = p.optNullableString("body"),
                    mediaUrls = media,
                    authorName = profile?.optNullableString("full_name"),
                    authorAvatarUrl = profile?.optNullableString("avatar_url"),
                    likeCount = p.optJSONArray("likes")?.optJSONObject(0)?.optInt("count") ?: 0,
                    commentCount = p.optJSONArray("comments")?.optJSONObject(0)?.optInt("count") ?: 0,
                    likedByMe = liked.contains(p.getString("id")),
                )
            )
        }
        return out
    }

    fun setLiked(bearer: String, userId: String, postId: String, liked: Boolean) {
        if (liked) {
            write(
                "POST", "/likes", bearer,
                JSONObject().put("post_id", postId).put("user_id", userId),
            )
        } else {
            write("DELETE", "/likes?post_id=eq.$postId&user_id=eq.$userId", bearer, null)
        }
    }
}

private fun JSONObject.optNullableString(key: String): String? =
    if (has(key) && !isNull(key)) getString(key) else null
