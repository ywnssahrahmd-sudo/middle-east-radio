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

data class ProfileResult(
    val id: String,
    val fullName: String,
    val profession: String?,
    val avatarUrl: String?,
)

data class ApplicationItem(
    val id: String,
    val jobTitle: String?,
    val companyName: String?,
    val status: String,
)

data class AppNotification(
    val id: Long,
    val kind: String,
    val title: String,
    val body: String?,
    val isRead: Boolean,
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
            "PATCH" -> b.patch((body ?: JSONObject()).toString().toRequestBody(JSON))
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

    /** Mirrors Flutter JobService.searchJobs: title/description ilike, active only. */
    fun searchJobs(bearer: String, q: String): List<Job> {
        val t = q.replace(Regex("[%,()*]"), " ").trim()
        if (t.isEmpty()) return emptyList()
        val enc = java.net.URLEncoder.encode(t, "UTF-8")
        val arr = JSONArray(
            get(
                "/jobs?is_active=eq.true&or=(title.ilike.*\$enc*,description.ilike.*\$enc*)" +
                    "&order=created_at.desc&limit=30&select=*,companies(name)",
                bearer,
            )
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

    /** Mirrors Flutter ProfileService.searchProfiles: name/bio ilike. */
    fun searchProfiles(bearer: String, q: String): List<ProfileResult> {
        val t = q.replace(Regex("[%,()*]"), " ").trim()
        if (t.isEmpty()) return emptyList()
        val enc = java.net.URLEncoder.encode(t, "UTF-8")
        val arr = JSONArray(
            get("/profiles?or=(full_name.ilike.*\$enc*,bio.ilike.*\$enc*)&limit=30&select=id,full_name,profession,avatar_url", bearer)
        )
        val out = ArrayList<ProfileResult>()
        for (i in 0 until arr.length()) {
            val p = arr.getJSONObject(i)
            out.add(
                ProfileResult(
                    id = p.getString("id"),
                    fullName = p.optString("full_name"),
                    profession = p.optNullableString("profession"),
                    avatarUrl = p.optNullableString("avatar_url"),
                )
            )
        }
        return out
    }

    /** Mirrors Flutter JobService.myApplications: own applications with job/company names. */
    fun listApplications(bearer: String): List<ApplicationItem> {
        val arr = JSONArray(
            get("/applications?order=created_at.desc&limit=50&select=*,jobs(title,companies(name))", bearer)
        )
        val out = ArrayList<ApplicationItem>()
        for (i in 0 until arr.length()) {
            val a = arr.getJSONObject(i)
            val job = a.optJSONObject("jobs")
            out.add(
                ApplicationItem(
                    id = a.getString("id"),
                    jobTitle = job?.optNullableString("title"),
                    companyName = job?.optJSONObject("companies")?.optNullableString("name"),
                    status = a.optString("status", "under_review"),
                )
            )
        }
        return out
    }

    /** Mirrors Flutter EngagementService.listNotifications (RLS scopes to the viewer). */
    fun listNotifications(bearer: String): List<AppNotification> {
        val arr = JSONArray(get("/notifications?order=created_at.desc&limit=100&select=*", bearer))
        val out = ArrayList<AppNotification>()
        for (i in 0 until arr.length()) {
            val n = arr.getJSONObject(i)
            out.add(
                AppNotification(
                    id = n.getLong("id"),
                    kind = n.optString("kind"),
                    title = n.optString("title"),
                    body = n.optNullableString("body"),
                    isRead = !n.isNull("read_at"),
                )
            )
        }
        return out
    }

    /** Mirrors Flutter EngagementService.markAllNotificationsRead. */
    fun markAllNotificationsRead(bearer: String) {
        val now = java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", java.util.Locale.US)
            .apply { timeZone = java.util.TimeZone.getTimeZone("UTC") }
            .format(java.util.Date())
        write("PATCH", "/notifications?read_at=is.null", bearer,
            JSONObject().put("read_at", now))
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
