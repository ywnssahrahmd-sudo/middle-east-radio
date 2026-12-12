package iq.shaghl.shaghl.dev.data

import iq.shaghl.shaghl.dev.auth.AuthApi
import iq.shaghl.shaghl.dev.net.ResilientHttp
import java.io.IOException
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject

/** Localised governorate name as stored on public.governorates. */
data class GovName(val ar: String, val ckb: String, val en: String)

/** One row of public.listings: the real-estate domain the العقارات tab reads. */
data class Listing(
    val id: String,
    val ownerId: String,
    val purpose: String,        // sale | rent
    val propertyType: String,   // apartment | house | land | shop | office
    val title: String,
    val description: String?,
    val price: Long,
    val currency: String,
    val areaSqm: Int?,
    val rooms: Int?,
    val baths: Int?,
    val governorateId: Int?,
    val districtText: String?,
    /** Object paths inside the private listing-media bucket (what the row stores). */
    val photoPaths: List<String> = emptyList(),
    /** Short-lived signed URLs resolved at load time; empty until signed. */
    val photoUrls: List<String> = emptyList(),
    val isPaid: Boolean,
    val createdAtMillis: Long,
)

/**
 * Direct PostgREST + Storage client for listings (no SDK, same pattern as
 * ContentApi). Reads active rows, inserts the owner's own row, and uploads
 * photos to the listing-media bucket.
 */
object ListingsApi {
    private val JSON = "application/json; charset=utf-8".toMediaType()
    private const val SELECT =
        "id,owner_id,purpose,property_type,title,description,price,currency,area_sqm,rooms,baths," +
            "governorate_id,district_text,media,is_paid,created_at"

    private fun getOnce(path: String, bearer: String): String {
        val req = Request.Builder()
            .url("${AuthApi.SUPABASE_URL}/rest/v1$path")
            .header("apikey", AuthApi.ANON_KEY)
            .header("Authorization", "Bearer $bearer")
            .build()
        ResilientHttp.client.newCall(req).execute().use { res ->
            val text = res.body?.string().orEmpty()
            if (!res.isSuccessful) throw HttpException(res.code, text.take(400))
            return text
        }
    }

    private fun get(path: String, bearer: String): String = try {
        getOnce(path, bearer)
    } catch (e: IOException) {
        Thread.sleep(800)
        getOnce(path, bearer) // single retry, same policy as auth/content
    }

    private fun isoMillis(iso: String): Long = try {
        java.time.Instant.parse(if (iso.endsWith("Z") || iso.contains('+')) iso else iso + "Z").toEpochMilli()
    } catch (_: Exception) { 0L }

    private fun parseOne(o: JSONObject): Listing {
        val media = o.optJSONArray("media") ?: JSONArray()
        val paths = ArrayList<String>()
        val urls = ArrayList<String>()
        for (i in 0 until media.length()) {
            val item = media.optJSONObject(i) ?: continue
            val p = item.optString("path")
            if (p.isNotBlank()) paths.add(p)
            val u = item.optString("url")
            if (u.isNotBlank()) urls.add(u)
        }
        return Listing(
            id = o.optString("id"),
            ownerId = o.optString("owner_id"),
            purpose = o.optString("purpose", "sale"),
            propertyType = o.optString("property_type", "apartment"),
            title = o.optString("title"),
            description = o.optString("description").ifBlank { null },
            price = o.optLong("price", 0L),
            currency = o.optString("currency", "IQD"),
            areaSqm = if (o.isNull("area_sqm")) null else o.optInt("area_sqm"),
            rooms = if (o.isNull("rooms")) null else o.optInt("rooms"),
            baths = if (o.isNull("baths")) null else o.optInt("baths"),
            governorateId = if (o.isNull("governorate_id")) null else o.optInt("governorate_id"),
            districtText = o.optString("district_text").ifBlank { null },
            photoPaths = paths,
            photoUrls = urls,
            isPaid = o.optBoolean("is_paid", false),
            createdAtMillis = isoMillis(o.optString("created_at")),
        )
    }

    /** Active listings, newest first. [purpose] null = both; [paidOnly] = home's paid feed. */
    fun list(bearer: String, purpose: String? = null, paidOnly: Boolean = false, limit: Int = 50): List<Listing> {
        val q = StringBuilder("/listings?select=$SELECT&status=eq.active&order=created_at.desc&limit=$limit")
        if (purpose != null) q.append("&purpose=eq.$purpose")
        if (paidOnly) q.append("&is_paid=eq.true")
        val arr = JSONArray(get(q.toString(), bearer))
        val out = ArrayList<Listing>(arr.length())
        for (i in 0 until arr.length()) out.add(parseOne(arr.getJSONObject(i)))
        return out
    }

    /** The viewer's own governorate from profiles (the list filter defaults to it). */
    fun myGovernorate(bearer: String, userId: String): Int? = try {
        val arr = JSONArray(get("/profiles?id=eq.$userId&select=governorate_id&limit=1", bearer))
        if (arr.length() == 0) null else {
            val o = arr.getJSONObject(0)
            if (o.isNull("governorate_id")) null else o.optInt("governorate_id")
        }
    } catch (_: Exception) { null }

    /** id -> localised governorate name. Best effort: an empty map just hides the label. */
    fun governorates(bearer: String): Map<Int, GovName> {
        val map = HashMap<Int, GovName>()
        try {
            val arr = JSONArray(get("/governorates?select=id,name_ar,name_ckb,name_en", bearer))
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                val id = o.optInt("id", -1)
                if (id < 0) continue
                map[id] = GovName(
                    ar = o.optString("name_ar"),
                    ckb = o.optString("name_ckb"),
                    en = o.optString("name_en"),
                )
            }
        } catch (_: Exception) { /* names are cosmetic */ }
        return map
    }

    /**
     * Upload one photo to the PRIVATE bucket at listing-media/<owner>/<listing>/<file>
     * and return the object path. The bucket is private: photos are readable only
     * through a signed URL, and the storage policy only signs photos whose listing
     * row exists and is active (or whose caller is the owner).
     */
    fun uploadPhoto(bearer: String, ownerId: String, listingId: String, bytes: ByteArray, ext: String): String {
        val safeExt = ext.lowercase().ifBlank { "jpg" }
        val path = "$ownerId/$listingId/${System.currentTimeMillis()}-${(1000..9999).random()}.$safeExt"
        val mime = when (safeExt) {
            "png" -> "image/png"
            "webp" -> "image/webp"
            else -> "image/jpeg"
        }.toMediaType()
        val req = Request.Builder()
            .url("${AuthApi.SUPABASE_URL}/storage/v1/object/listing-media/$path")
            .header("apikey", AuthApi.ANON_KEY)
            .header("Authorization", "Bearer $bearer")
            .header("x-upsert", "true")
            .post(bytes.toRequestBody(mime))
            .build()
        ResilientHttp.client.newCall(req).execute().use { res ->
            val text = res.body?.string().orEmpty()
            if (!res.isSuccessful) throw HttpException(res.code, text.take(400))
        }
        return path
    }

    /** Sign photo paths for rendering. Returns path -> absolute URL; failures are skipped. */
    fun signPhotos(bearer: String, paths: List<String>): Map<String, String> {
        if (paths.isEmpty()) return emptyMap()
        // 15 minutes: a signed URL is a capability link, so keep its window short.
        val body = JSONObject().put("expiresIn", 900).put("paths", JSONArray(paths))
        val req = Request.Builder()
            .url("${AuthApi.SUPABASE_URL}/storage/v1/object/sign/listing-media")
            .header("apikey", AuthApi.ANON_KEY)
            .header("Authorization", "Bearer $bearer")
            .post(body.toString().toRequestBody(JSON))
            .build()
        val out = HashMap<String, String>()
        ResilientHttp.client.newCall(req).execute().use { res ->
            val text = res.body?.string().orEmpty()
            if (!res.isSuccessful) throw HttpException(res.code, text.take(400))
            val arr = JSONArray(text)
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                val p = o.optString("path")
                val signed = o.optString("signedURL")
                if (p.isNotBlank() && signed.isNotBlank() && o.isNull("error")) {
                    out[p] = "${AuthApi.SUPABASE_URL}/storage/v1$signed"
                }
            }
        }
        return out
    }

    /** Users the viewer blocked, or who blocked the viewer: their listings stay out of the feeds. */
    fun blockedIds(bearer: String, userId: String): Set<String> {
        val out = HashSet<String>()
        try {
            val arr = JSONArray(
                get("/blocks?or=(blocker_id.eq.$userId,blocked_id.eq.$userId)&select=blocker_id,blocked_id", bearer)
            )
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                val a = o.optString("blocker_id")
                val b = o.optString("blocked_id")
                if (a.isNotBlank() && a != userId) out.add(a)
                if (b.isNotBlank() && b != userId) out.add(b)
            }
        } catch (_: Exception) { /* a failed block lookup must not empty the feed */ }
        return out
    }

    /** Moderation words applied to listing text before it is submitted. */
    fun bannedWords(bearer: String): List<String> {
        val out = ArrayList<String>()
        try {
            val arr = JSONArray(get("/banned_words?select=word", bearer))
            for (i in 0 until arr.length()) {
                val w = arr.getJSONObject(i).optString("word").trim()
                if (w.isNotBlank()) out.add(w)
            }
        } catch (_: Exception) { /* no list, no local pre-check */ }
        return out
    }

    /** Report a listing through the generic reports table (target='listing'). */
    fun reportListing(bearer: String, reporterId: String, listingId: String, reason: String) {
        val body = JSONObject()
            .put("reporter_id", reporterId)
            .put("target", "listing")
            .put("target_id", listingId)
            .put("reason", reason.trim().ifBlank { "بلاغ" })
        val req = Request.Builder()
            .url("${AuthApi.SUPABASE_URL}/rest/v1/reports")
            .header("apikey", AuthApi.ANON_KEY)
            .header("Authorization", "Bearer $bearer")
            .post(body.toString().toRequestBody(JSON))
            .build()
        ResilientHttp.client.newCall(req).execute().use { res ->
            val text = res.body?.string().orEmpty()
            if (!res.isSuccessful) throw HttpException(res.code, text.take(400))
        }
    }

    /** Roll back uploaded photos when the listing insert fails (owner-only delete policy). */
    fun deletePhotos(bearer: String, paths: List<String>) {
        if (paths.isEmpty()) return
        val body = JSONObject().put("prefixes", JSONArray(paths))
        val req = Request.Builder()
            .url("${AuthApi.SUPABASE_URL}/storage/v1/object/listing-media")
            .header("apikey", AuthApi.ANON_KEY)
            .header("Authorization", "Bearer $bearer")
            .delete(body.toString().toRequestBody(JSON))
            .build()
        ResilientHttp.client.newCall(req).execute().use { res ->
            res.body?.string() // best effort: a failed cleanup must not mask the insert error
        }
    }

    /** Insert the owner's listing. Throws HttpException with the PostgREST message on failure. */
    fun create(
        bearer: String,
        listingId: String,
        ownerId: String,
        purpose: String,
        propertyType: String,
        title: String,
        description: String?,
        price: Long,
        areaSqm: Int?,
        rooms: Int?,
        baths: Int?,
        governorateId: Int?,
        areaId: Int?,
        districtText: String?,
        photoPaths: List<String>,
    ) {
        val media = JSONArray()
        photoPaths.forEach { media.put(JSONObject().put("path", it).put("kind", "photo")) }
        val body = JSONObject()
            .put("id", listingId)
            .put("owner_id", ownerId)
            .put("purpose", purpose)
            .put("property_type", propertyType)
            .put("title", title.trim())
            .put("price", price)
            .put("currency", "IQD")
            .put("media", media)
        if (!description.isNullOrBlank()) body.put("description", description.trim())
        if (areaSqm != null) body.put("area_sqm", areaSqm)
        if (rooms != null) body.put("rooms", rooms)
        if (baths != null) body.put("baths", baths)
        if (governorateId != null) body.put("governorate_id", governorateId)
        if (areaId != null) body.put("area_id", areaId)
        if (!districtText.isNullOrBlank()) body.put("district_text", districtText.trim())
        val req = Request.Builder()
            .url("${AuthApi.SUPABASE_URL}/rest/v1/listings")
            .header("apikey", AuthApi.ANON_KEY)
            .header("Authorization", "Bearer $bearer")
            .header("Prefer", "return=representation")
            .post(body.toString().toRequestBody(JSON))
            .build()
        ResilientHttp.client.newCall(req).execute().use { res ->
            val text = res.body?.string().orEmpty()
            if (!res.isSuccessful) throw HttpException(res.code, text.take(400))
        }
    }
}
