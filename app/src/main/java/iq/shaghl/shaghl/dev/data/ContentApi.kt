package iq.shaghl.shaghl.dev.data

import iq.shaghl.shaghl.dev.auth.AuthApi
import iq.shaghl.shaghl.dev.net.ResilientHttp
import java.io.IOException
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject

class HttpException(val code: Int, val body: String = "") : Exception("HTTP $code")

data class Job(
    val id: String,
    val title: String,
    val description: String,
    val salaryText: String?,
    val jobType: String,
    val companyName: String?,
    val governorateId: Int?,
    val governorateNameAr: String?,
    val governorateNameCkb: String?,
    val governorateNameEn: String?,
    val qualifications: String?,
    val workHours: String?,
    val experienceYears: Int?,
    val skills: List<String>,
    val postedBy: String? = null,
    val areaId: Int? = null,
    val areaNameAr: String? = null,
    val areaNameCkb: String? = null,
    val areaNameEn: String? = null,
    val posterName: String? = null,
    val posterAvatarUrl: String? = null,
    val createdAtMillis: Long = 0L,
)

/** One قضاء (district) row from /areas. */
data class Area(
    val id: Int,
    val nameAr: String,
    val nameCkb: String?,
    val nameEn: String?,
)

/** 4av: own-profile row for the حسابي page. */
data class MyProfile(
    val fullName: String,
    val profession: String? = null,
    val bio: String? = null,
    val city: String? = null,
    val avatarUrl: String? = null,
    val accountType: String? = null,
    val isVerified: Boolean = false,
    val age: Int? = null,
    val governorateId: Int? = null,
    val district: String? = null,
    val skills: List<String> = emptyList(),
    val isAdmin: Boolean = false,
    val countryCode: String? = null,
)

/** 4av: one accepted colleague from list_connections. */
data class Colleague(
    val connectionId: String,
    val odUserId: String,
    val fullName: String,
    val avatarUrl: String? = null,
    val profession: String? = null,
    val direction: String? = null, // pending rows: 'incoming' | 'outgoing'
)

/** 4av: one work_experience row (أعمالي). */
data class WorkEntry(
    val id: String,
    val title: String,
    val company: String? = null,
    val city: String? = null,
    val fromYear: Int = 0,
    val toYear: Int? = null,
    val isCurrent: Boolean = false,
)

/** 4av: حسابي stats card counts. */
data class MyStats(
    val posts: Int = 0,
    val applications: Int = 0,
    val jobsPosted: Int = 0,
)

data class ProfileResult(
    val id: String,
    val fullName: String,
    val profession: String?,
    val avatarUrl: String?,
)

data class RatingItem(
    val raterId: String,
    val raterName: String,
    val raterAvatarUrl: String?,
    val stars: Int,
    val comment: String?,
    val createdAt: String,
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
    val authorId: String?,
    val authorName: String?,
    val authorAvatarUrl: String?,
    val authorIsAdmin: Boolean,
    val likeCount: Int,
    val commentCount: Int,
    val likedByMe: Boolean,
    val createdAtMillis: Long,
)

/** One comment row under a platform post. */
data class PostComment(
    val id: String,
    val postId: String,
    val authorId: String?,
    val authorName: String?,
    val authorAvatarUrl: String?,
    val authorIsAdmin: Boolean,
    val body: String,
    val createdAtMillis: Long,
)

/** The 19 Iraqi governorates, probed live from /governorates (id order). Resolved client-side
 *  so the jobs query stays byte-identical to the Flutter-proven select=*,companies(name). */
private val GOVERNORATES: Map<Int, Triple<String, String, String>> = mapOf(
    1 to Triple("بغداد", "بەغداد", "Baghdad"),
    2 to Triple("نينوى", "نینەوەی", "Nineveh"),
    3 to Triple("البصرة", "بەسرە", "Basra"),
    4 to Triple("أربيل", "هەولێر", "Erbil"),
    5 to Triple("السليمانية", "سلێمانی", "Sulaymaniyah"),
    6 to Triple("دهوك", "دهۆك", "Duhok"),
    7 to Triple("كركوك", "كەركووك", "Kirkuk"),
    8 to Triple("الأنبار", "ئەنبار", "Anbar"),
    9 to Triple("ديالى", "دیالە", "Diyala"),
    10 to Triple("صلاح الدين", "سەلاحەددین", "Salahuddin"),
    11 to Triple("بابل", "بابل", "Babylon"),
    12 to Triple("كربلاء", "كەربەلا", "Karbala"),
    13 to Triple("النجف", "نەجەف", "Najaf"),
    14 to Triple("واسط", "واست", "Wasit"),
    15 to Triple("ميسان", "میسان", "Maysan"),
    16 to Triple("ذي قار", "زیقار", "Dhi Qar"),
    17 to Triple("المثنى", "مەسەن", "Muthanna"),
    18 to Triple("القادسية", "قادسیە", "Qadisiyah"),
    19 to Triple("حلبجة", "هەڵەبجە", "Halabja"),
)

private fun parseJob(j: JSONObject): Job {
    val govId = if (j.has("governorate_id") && !j.isNull("governorate_id")) j.getInt("governorate_id") else null
    val gov = govId?.let { GOVERNORATES[it] }
    val skills = ArrayList<String>()
    val rs = j.optJSONArray("required_skills")
    if (rs != null) for (k in 0 until rs.length()) skills.add(rs.getString(k))
    return Job(
        id = j.getString("id"),
        title = j.optString("title"),
        description = j.optString("description"),
        salaryText = j.optNullableString("salary_text"),
        jobType = j.optString("job_type", "full_time"),
        companyName = j.optJSONObject("companies")?.optNullableString("name"),
        governorateId = govId,
        governorateNameAr = gov?.first,
        governorateNameCkb = gov?.second,
        governorateNameEn = gov?.third,
        qualifications = j.optNullableString("qualifications"),
        workHours = j.optNullableString("work_hours"),
        experienceYears = if (j.has("required_experience_years") && !j.isNull("required_experience_years")) j.getInt("required_experience_years") else null,
        skills = skills,
        postedBy = j.optNullableString("posted_by"),
        areaId = if (j.has("area_id") && !j.isNull("area_id")) j.getInt("area_id") else null,
        areaNameAr = j.optJSONObject("areas")?.optNullableString("name_ar"),
        areaNameCkb = j.optJSONObject("areas")?.optNullableString("name_ckb"),
        areaNameEn = j.optJSONObject("areas")?.optNullableString("name_en"),
        posterName = j.optJSONObject("profiles")?.optNullableString("full_name"),
        posterAvatarUrl = j.optJSONObject("profiles")?.optNullableString("avatar_url"),
        createdAtMillis = iq.shaghl.shaghl.dev.PlatformRules.parseSupabaseTime(j.optNullableString("created_at")),
    )
}

/** Read-side content API against Supabase PostgREST (mirrors Flutter JobService/PostService). */
object ContentApi {
    /** 4bk: viewer's country, cached after myProfile loads; feeds filter with country_code=eq.XX. */
    @Volatile var cachedCountryCode: String? = null

    private fun countryFilter(): String =
        cachedCountryCode?.let { "&country_code=eq.$it" }.orEmpty()

    private const val JOB_SELECT = "*,companies(name),areas(name_ar,name_ckb,name_en),profiles!posted_by(full_name,avatar_url)"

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
            if (!res.isSuccessful) throw HttpException(res.code, text.take(400))
            return text
        }
    }

    /** POST/PATCH that returns the written row(s) (Prefer: return=representation). */
    private fun writeReturning(method: String, path: String, bearer: String, body: JSONObject): String {
        val b = Request.Builder()
            .url("${AuthApi.SUPABASE_URL}/rest/v1$path")
            .header("apikey", AuthApi.ANON_KEY)
            .header("Authorization", "Bearer $bearer")
            .header("Prefer", "return=representation")
        when (method) {
            "POST" -> b.post(body.toString().toRequestBody(JSON))
            "PATCH" -> b.patch(body.toString().toRequestBody(JSON))
            else -> throw IllegalArgumentException(method)
        }
        ResilientHttp.client.newCall(b.build()).execute().use { res ->
            val text = res.body?.string().orEmpty()
            if (!res.isSuccessful) throw HttpException(res.code, text.take(400))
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
            if (!res.isSuccessful) throw HttpException(res.code, (res.body?.string().orEmpty()).take(400))
        }
    }

    /** 4ba: a user's active published jobs (public). */
    fun userActiveJobs(bearer: String, userId: String): List<Job> {
        val arr = JSONArray(get("/jobs?posted_by=eq.$userId&is_active=eq.true&order=created_at.desc&limit=100&select=$JOB_SELECT", bearer))
        return (0 until arr.length()).map { parseJob(arr.getJSONObject(it)) }
    }

    fun listJobs(bearer: String): List<Job> {
        val arr = JSONArray(
            get("/jobs?is_active=eq.true&order=created_at.desc&limit=100&select=$JOB_SELECT" + countryFilter(), bearer)
        )
        val out = ArrayList<Job>()
        for (i in 0 until arr.length()) out.add(parseJob(arr.getJSONObject(i)))
        return out
    }

    /** Ids of jobs the viewer already applied to (for the apply button state). */
    fun myAppliedJobIds(bearer: String, userId: String): Set<String> {
        val arr = JSONArray(
            get("/applications?applicant_id=eq.$userId&limit=200&select=job_id", bearer)
        )
        val out = HashSet<String>()
        for (i in 0 until arr.length()) out.add(arr.getJSONObject(i).getString("job_id"))
        return out
    }

    /** The 19 governorates for the post-a-job city dropdown: id to (ar, ckb, en). */
    fun governorateOptions(): List<Pair<Int, Triple<String, String, String>>> =
        GOVERNORATES.toList().sortedBy { it.first }


    /** 4ay: districts (أقضية) per governorate, bundled from the backend `areas` table
     *  (111 rows, fetched 2026-12-05) so the registration picker opens instantly. */
    private val AREAS: Map<Int, List<Triple<String, String, String>>> = mapOf(
        1 to listOf(Triple("الأعظمية", "الأعظمية", "Adhamiyah"), Triple("الكاظمية", "الكاظمية", "Kadhimiya"), Triple("الكرخ", "الكرخ", "Karkh"), Triple("الرصافة", "الرصافة", "Rusafa"), Triple("الصدر", "الصدر", "Sadr"), Triple("أبو غريب", "أبو غريب", "Abu Ghraib"), Triple("المحمودية", "المحمودية", "Mahmudiya"), Triple("التاجي", "التاجي", "Taji"), Triple("المدائن", "المدائن", "Madain")),
        2 to listOf(Triple("الموصل", "موسڵ", "Mosul"), Triple("الحمدانية", "الحمدانية", "Hamdaniya"), Triple("تلكيف", "تلكيف", "Tel Keppe"), Triple("سنجار", "سنجار", "Sinjar"), Triple("البعاج", "البعاج", "Baaj"), Triple("الحضر", "الحضر", "Hatra"), Triple("تلعفر", "تلعفر", "Tal Afar"), Triple("الشيخان", "الشيخان", "Sheikhan"), Triple("مخمور", "مخمور", "Makhmur")),
        3 to listOf(Triple("البصرة", "بەسرە", "Basra"), Triple("أبو الخصيب", "أبو الخصيب", "Abu Al-Khaseeb"), Triple("الزبير", "الزبير", "Zubair"), Triple("الفاو", "الفاو", "Faw"), Triple("القرنة", "القرنة", "Qurna"), Triple("المدينة", "المدينة", "Medaina"), Triple("شط العرب", "شط العرب", "Shatt Al-Arab"), Triple("الدير", "الدير", "Al-Deir")),
        4 to listOf(Triple("أربيل", "هەولێر", "Erbil"), Triple("كويسنجق", "کۆیە", "Koysinjaq"), Triple("شقلاوة", "شەقڵاوە", "Shaqlawa"), Triple("سوران", "سۆران", "Soran"), Triple("ميركسور", "ميركسور", "Mergasur"), Triple("جومان", "جومان", "Choman")),
        5 to listOf(Triple("السليمانية", "سلێمانی", "Sulaymaniyah"), Triple("جمجمال", "چەمچەماڵ", "Chamchamal"), Triple("دربندخان", "دربندخان", "Darbandikhan"), Triple("دوكان", "دۆکان", "Dokan"), Triple("قرداغو", "قرداغو", "Qaradagh"), Triple("رانية", "ڕانیە", "Ranya"), Triple("كفري", "كفري", "Kifri"), Triple("شاربازير", "شارباژێڕ", "Sharbazher"), Triple("سيد صادق", "سيد صادق", "Said Sadiq"), Triple("بشدر", "بشدر", "Pishdar")),
        6 to listOf(Triple("دهوك", "دهۆک", "Duhok"), Triple("زاخو", "زاخۆ", "Zakho"), Triple("سيميل", "سێمێل", "Semel"), Triple("العمادية", "ئامێدی", "Amedi"), Triple("بردرش", "بردرش", "Bardarash"), Triple("عقرة", "ئاکرێ", "Akre")),
        7 to listOf(Triple("كركوك", "کەرکووک", "Kirkuk"), Triple("الحويجة", "الحويجة", "Hawija"), Triple("داقوق", "داقوق", "Daquq"), Triple("دبس", "دبس", "Dibs")),
        8 to listOf(Triple("الرمادي", "الرمادي", "Ramadi"), Triple("الفلوجة", "الفلوجة", "Fallujah"), Triple("هيت", "هيت", "Hit"), Triple("حديثة", "حديثة", "Haditha"), Triple("القائم", "القائم", "Al-Qaim"), Triple("عنه", "عنه", "Anah"), Triple("راوه", "راوه", "Rawah"), Triple("الرطبة", "الرطبة", "Rutba"), Triple("الكرمة", "الكرمة", "Karma")),
        9 to listOf(Triple("بعقوبة", "بعقوبة", "Baquba"), Triple("الخالص", "الخالص", "Al-Khalis"), Triple("المقدادية", "المقدادية", "Muqdadiya"), Triple("بلدروز", "بلدروز", "Balad Ruz"), Triple("خانقين", "خانقين", "Khanaqin"), Triple("كفري", "كفري", "Kifri")),
        10 to listOf(Triple("تكريت", "تكريت", "Tikrit"), Triple("سامراء", "سامراء", "Samarra"), Triple("بيجي", "بيجي", "Baiji"), Triple("الشرقاط", "الشرقاط", "Shirqat"), Triple("طوز خورماتو", "طوز خورماتو", "Tuz Khurmatu"), Triple("الدجيل", "الدجيل", "Dujail"), Triple("بلد", "بلد", "Balad")),
        11 to listOf(Triple("الحلة", "الحلة", "Hilla"), Triple("المحاويل", "المحاويل", "Mahawil"), Triple("المسيب", "المسيب", "Musayyib"), Triple("الهاشمية", "الهاشمية", "Hashimiya")),
        12 to listOf(Triple("كربلاء", "كربلاء", "Karbala"), Triple("عين التمر", "عين التمر", "Ain Al-Tamr"), Triple("الهندية", "الهندية", "Hindiya")),
        13 to listOf(Triple("النجف", "النجف", "Najaf"), Triple("الكوفة", "الكوفة", "Kufa"), Triple("المناذرة", "المناذرة", "Manathira")),
        14 to listOf(Triple("الكوت", "الكوت", "Kut"), Triple("النعمانية", "النعمانية", "Numaniya"), Triple("الحي", "الحي", "Al-Hay"), Triple("الصويرة", "الصويرة", "Suwayra"), Triple("العزيزية", "العزيزية", "Aziziya"), Triple("بدرة", "بدرة", "Badra")),
        15 to listOf(Triple("العمارة", "العمارة", "Amara"), Triple("علي الغربي", "علي الغربي", "Ali Al-Gharbi"), Triple("المجر الكبير", "المجر الكبير", "Al-Majar Al-Kabir"), Triple("قلعة صالح", "قلعة صالح", "Qalat Salih"), Triple("ميمونة", "ميمونة", "Maimouna"), Triple("الكحلاء", "الكحلاء", "Kahla")),
        16 to listOf(Triple("الناصرية", "الناصرية", "Nasiriya"), Triple("الرفاعي", "الرفاعي", "Rifai"), Triple("سوق الشيوخ", "سوق الشيوخ", "Suq Al-Shuyukh"), Triple("الشطرة", "الشطرة", "Shatra"), Triple("الجبايش", "الجبايش", "Chibayish")),
        17 to listOf(Triple("السماوة", "السماوة", "Samawa"), Triple("الرميثة", "الرميثة", "Rumaitha"), Triple("الخضر", "الخضر", "Al-Khidir"), Triple("الوركاء", "الوركاء", "Warka")),
        18 to listOf(Triple("الديوانية", "الديوانية", "Diwaniya"), Triple("الشامية", "الشامية", "Shamiya"), Triple("عفك", "عفك", "Afak"), Triple("الحمزة", "الحمزة", "Hamza")),
        19 to listOf(Triple("حلبجة", "هەڵەبجە", "Halabja"), Triple("خورمال", "خورماڵ", "Khurmal")),
    )

    /** Districts (ar, ckb, en) of one governorate, in `areas` table order. */
    fun areaOptions(governorateId: Int): List<Triple<String, String, String>> =
        AREAS[governorateId].orEmpty()

    // ---------- 4bk: live geo (countries / governorates / areas) ----------

    /** Active Arab countries: (code, name_ar, name_en), in sort_order. Anon-readable (signup). */
    fun liveCountries(bearer: String): List<Triple<String, String, String>> {
        val arr = JSONArray(get("/countries?is_active=eq.true&order=sort_order&select=code,name_ar,name_en", bearer))
        return (0 until arr.length()).map {
            val j = arr.getJSONObject(it)
            Triple(j.getString("code"), j.getString("name_ar"), j.optString("name_en"))
        }
    }

    /** Governorates of one country: (id, name_ar, name_en). */
    fun liveGovernorates(bearer: String, countryCode: String): List<Triple<Int, String, String>> {
        val arr = JSONArray(get("/governorates?country_code=eq.$countryCode&order=id&select=id,name_ar,name_en", bearer))
        return (0 until arr.length()).map {
            val j = arr.getJSONObject(it)
            Triple(j.getInt("id"), j.getString("name_ar"), j.optString("name_en"))
        }
    }

    /** Areas (أقضية) of one governorate: (id, name_ar, name_en). */
    fun liveAreas(bearer: String, governorateId: Int): List<Triple<Int, String, String>> {
        val arr = JSONArray(get("/areas?governorate_id=eq.$governorateId&order=id&select=id,name_ar,name_en", bearer))
        return (0 until arr.length()).map {
            val j = arr.getJSONObject(it)
            Triple(j.getInt("id"), j.getString("name_ar"), j.optString("name_en"))
        }
    }

    // ---------- 4bk: follows RPCs ----------

    private fun rpc(name: String, bearer: String, params: JSONObject): String =
        writeReturning("POST", "/rpc/$name", bearer, params)

    fun followUser(bearer: String, userId: String) { rpc("follow_user", bearer, JSONObject().put("p_user", userId)) }
    fun unfollowUser(bearer: String, userId: String) { rpc("unfollow_user", bearer, JSONObject().put("p_user", userId)) }

    /** (followers, following) for a user. */
    fun followCounts(bearer: String, userId: String): Pair<Int, Int> {
        val j = JSONObject(rpc("follow_counts", bearer, JSONObject().put("p_user", userId)))
        return j.optInt("followers") to j.optInt("following")
    }

    /** (i_follow, follows_me) between the viewer and a user. */
    fun followStatus(bearer: String, userId: String): Pair<Boolean, Boolean> {
        val j = JSONObject(rpc("follow_status", bearer, JSONObject().put("p_user", userId)))
        return j.optBoolean("i_follow") to j.optBoolean("follows_me")
    }

    /** One follow-list page. Returns (total_count, rows of user_id/full_name/avatar_url/profession/is_verified/i_follow). */
    fun listFollows(bearer: String, userId: String, followers: Boolean, limit: Int = 50, offset: Int = 0): Pair<Int, List<JSONObject>> {
        val arr = JSONArray(rpc(if (followers) "list_followers" else "list_following", bearer,
            JSONObject().put("p_user", userId).put("p_limit", limit).put("p_offset", offset)))
        val rows = (0 until arr.length()).map { arr.getJSONObject(it) }
        return (rows.firstOrNull()?.optInt("total_count") ?: 0) to rows
    }

    /** The viewer's account type (individual|employer|company); null when unknown. */
    fun myAccountType(bearer: String, userId: String): String? {
        val arr = JSONArray(get("/profiles?id=eq.$userId&select=account_type&limit=1", bearer))
        if (arr.length() == 0) return null
        val v = arr.getJSONObject(0).optString("account_type")
        return v.ifBlank { null }
    }

    /** 4ax registration flags for the staged-signup gate. */
    fun myRegistrationFlags(bearer: String, userId: String): JSONObject? {
        val arr = JSONArray(get("/profiles?id=eq.$userId&select=account_type,age,governorate_id&limit=1", bearer))
        return if (arr.length() == 0) null else arr.getJSONObject(0)
    }

    /** True when profiles.terms_accepted_at is set for this user. */
    fun termsAccepted(bearer: String, userId: String): Boolean {
        val arr = JSONArray(get("/profiles?id=eq.$userId&select=terms_accepted_at&limit=1", bearer))
        if (arr.length() == 0) return true
        return !arr.getJSONObject(0).isNull("terms_accepted_at")
    }

    /** Terms gate (migration 0007): sets profiles.terms_accepted_at via the accept_terms RPC. */
    fun acceptTerms(bearer: String) {
        write("POST", "/rpc/accept_terms", bearer, JSONObject())
    }

    /** 4av: the signed-in user's own profile for the حسابي page. city was added with the
     *  profile-page migration; if the column is missing yet (400), retry without it. */
    fun myProfile(bearer: String, userId: String): MyProfile =
        myProfileFetch(bearer, userId).also { cachedCountryCode = it.countryCode }

    private fun myProfileFetch(bearer: String, userId: String): MyProfile {
        val full = "/profiles?id=eq.$userId&select=full_name,profession,bio,city,avatar_url,account_type,is_verified,age,governorate_id,district,skills,is_admin,country_code&limit=1"
        // 4bd: profiles.is_admin does not exist yet on the backend (PostgREST 42703 -> HTTP 400).
        // Fall back WITHOUT ONLY is_admin so skills/age/governorate/district still load; the Admin
        // pill appears by itself once the Supabase agent adds the column.
        val body = try { get(full, bearer) } catch (e: HttpException) {
            if (e.code == 400) get("/profiles?id=eq.$userId&select=full_name,profession,bio,city,avatar_url,account_type,is_verified,age,governorate_id,district,skills,country_code&limit=1", bearer) else throw e
        }
        val arr = JSONArray(body)
        if (arr.length() == 0) return MyProfile("")
        val j = arr.getJSONObject(0)
        return MyProfile(
            fullName = j.optString("full_name", ""),
            profession = j.optNullableString("profession"),
            bio = j.optNullableString("bio"),
            city = j.optNullableString("city"),
            avatarUrl = j.optNullableString("avatar_url"),
            accountType = j.optNullableString("account_type"),
            isVerified = j.optBoolean("is_verified"),
            age = if (j.isNull("age")) null else j.optInt("age"),
            governorateId = if (j.isNull("governorate_id")) null else j.optInt("governorate_id"),
            district = j.optNullableString("district"),
            countryCode = j.optNullableString("country_code"),
            isAdmin = j.optBoolean("is_admin", false),
            skills = j.optJSONArray("skills")?.let { a -> (0 until a.length()).map { a.optString(it) }.filter { it.isNotBlank() } } ?: emptyList(),
        )
    }

    /** 4av: PATCH one or more profiles columns for the signed-in user. */
    fun updateMyProfile(bearer: String, userId: String, fields: JSONObject) {
        write("PATCH", "/profiles?id=eq.$userId", bearer, fields)
    }

    /** 4av/4aw: colleagues via the list_connections RPC (زملائي). status: 'accepted' | 'pending'. */
    fun myColleagues(bearer: String, status: String = "accepted"): List<Colleague> {
        val body = writeReturning("POST", "/rpc/list_connections", bearer, JSONObject().put("p_status", status))
        val arr = JSONArray(body)
        val out = ArrayList<Colleague>(arr.length())
        for (i in 0 until arr.length()) {
            val j = arr.getJSONObject(i)
            out.add(Colleague(
                connectionId = j.optString("connection_id"),
                odUserId = j.optString("user_id"),
                fullName = j.optString("full_name", ""),
                avatarUrl = j.optNullableString("avatar_url"),
                profession = j.optNullableString("profession"),
                direction = j.optNullableString("direction"),
            ))
        }
        return out
    }

    /** 4az: (average stars, count) for a user. */
    fun ratingSummary(bearer: String, userId: String): Pair<Double, Int> {
        val arr = JSONArray(writeReturning("POST", "/rpc/user_rating_summary", bearer, JSONObject().put("p_user", userId)))
        if (arr.length() == 0) return 0.0 to 0
        val j = arr.getJSONObject(0)
        return (if (j.isNull("avg_stars")) 0.0 else j.optDouble("avg_stars", 0.0)) to j.optInt("rating_count", 0)
    }

    /** 4az: ratings received by a user, newest first. */
    fun userRatings(bearer: String, userId: String, limit: Int = 50): List<RatingItem> {
        val arr = JSONArray(writeReturning("POST", "/rpc/user_ratings", bearer,
            JSONObject().put("p_user", userId).put("p_limit", limit).put("p_offset", 0)))
        return (0 until arr.length()).map { i ->
            val j = arr.getJSONObject(i)
            RatingItem(
                raterId = j.optString("rater_id"),
                raterName = j.optString("rater_name"),
                raterAvatarUrl = j.optNullableString("rater_avatar_url"),
                stars = j.optInt("stars", 0),
                comment = j.optNullableString("comment"),
                createdAt = j.optString("created_at"),
            )
        }
    }

    /** 4az: my own rating of a user, or null. */
    fun myRating(bearer: String, userId: String): Pair<Int, String?>? {
        val arr = JSONArray(writeReturning("POST", "/rpc/get_my_rating", bearer, JSONObject().put("p_user", userId)))
        if (arr.length() == 0) return null
        val j = arr.getJSONObject(0)
        return j.optInt("stars", 0) to j.optNullableString("comment")
    }

    /** 4az: rate (or re-rate) a colleague. Throws HttpException; message holds the backend error code. */
    fun rateUser(bearer: String, userId: String, stars: Int, comment: String?) {
        val b = JSONObject().put("p_user", userId).put("p_stars", stars)
        if (!comment.isNullOrBlank()) b.put("p_comment", comment.trim())
        writeReturning("POST", "/rpc/rate_user", bearer, b)
    }

    fun deleteMyRating(bearer: String, userId: String) {
        writeReturning("POST", "/rpc/delete_my_rating", bearer, JSONObject().put("p_user", userId))
    }

    /** 4az: send a connection request. Idempotent (backend); returns the connection id. */
    fun sendConnection(bearer: String, otherId: String): String {
        val body = writeReturning("POST", "/rpc/send_connection_request", bearer, JSONObject().put("p_other", otherId))
        return body.trim().trim('"')
    }

    /** 4az: connection state with another user: (none|pending|accepted, direction, connection_id). */
    fun connectionStatus(bearer: String, otherId: String): Triple<String, String?, String?> {
        val body = writeReturning("POST", "/rpc/connection_status", bearer, JSONObject().put("p_other", otherId))
        val j = JSONObject(body)
        return Triple(
            j.optString("status", "none"),
            j.optNullableString("direction"),
            j.optNullableString("connection_id"),
        )
    }

    /** 4az: another user's accepted-colleagues count. */
    fun userColleaguesCount(bearer: String, userId: String): Long {
        val body = writeReturning("POST", "/rpc/user_colleagues_count", bearer, JSONObject().put("p_user", userId))
        return body.trim().toLongOrNull() ?: 0L
    }

    /** 4az: another user's colleagues (public profile زملاء list). */
    fun userColleagues(bearer: String, userId: String, limit: Int = 50): List<Colleague> {
        val body = writeReturning("POST", "/rpc/user_colleagues", bearer,
            JSONObject().put("p_user", userId).put("p_limit", limit).put("p_offset", 0))
        val arr = JSONArray(body)
        val out = ArrayList<Colleague>(arr.length())
        for (i in 0 until arr.length()) {
            val j = arr.getJSONObject(i)
            out.add(
                Colleague(
                    connectionId = "",
                    odUserId = j.getString("user_id"),
                    fullName = j.optString("full_name"),
                    profession = j.optNullableString("profession"),
                    avatarUrl = j.optNullableString("avatar_url"),
                )
            )
        }
        return out
    }

    /** 4aw: accept/decline a pending incoming request. Decline deletes the row. */
    fun respondConnection(bearer: String, connectionId: String, accept: Boolean) {
        write("POST", "/rpc/respond_connection_request", bearer,
            JSONObject().put("p_id", connectionId).put("p_accept", accept))
    }

    /** 4aw: cancel a pending request or remove a colleague (either side). */
    fun removeConnection(bearer: String, connectionId: String) {
        write("POST", "/rpc/remove_connection", bearer, JSONObject().put("p_id", connectionId))
    }

    /** 4av: own work-experience entries (أعمالي), newest first. */
    fun myWorkExperience(bearer: String, userId: String): List<WorkEntry> {
        val arr = JSONArray(get("/work_experience?user_id=eq.$userId&order=from_year.desc&limit=50", bearer))
        val out = ArrayList<WorkEntry>(arr.length())
        for (i in 0 until arr.length()) {
            val j = arr.getJSONObject(i)
            out.add(WorkEntry(
                id = j.optString("id"),
                title = j.optString("title", ""),
                company = j.optNullableString("company"),
                city = j.optNullableString("city"),
                fromYear = j.optInt("from_year"),
                toYear = if (j.isNull("to_year")) null else j.optInt("to_year"),
                isCurrent = j.optBoolean("is_current"),
            ))
        }
        return out
    }

    /** 4aw: update a work-experience entry (owner only). */
    fun updateWorkExperience(bearer: String, id: String, title: String, company: String?, city: String?, fromYear: Int, toYear: Int?, isCurrent: Boolean) {
        val j = JSONObject()
            .put("title", title)
            .put("from_year", fromYear)
            .put("is_current", isCurrent)
        if (!company.isNullOrBlank()) j.put("company", company) else j.put("company", JSONObject.NULL)
        if (!city.isNullOrBlank()) j.put("city", city) else j.put("city", JSONObject.NULL)
        if (!isCurrent && toYear != null) j.put("to_year", toYear) else j.put("to_year", JSONObject.NULL)
        write("PATCH", "/work_experience?id=eq.$id", bearer, j)
    }

    /** 4aw: delete a work-experience entry (owner only). */
    fun deleteWorkExperience(bearer: String, id: String) = write("DELETE", "/work_experience?id=eq.$id", bearer, null)

    /** 4aw: upload the profile avatar to the avatars bucket under <uid>/ and return its
     *  public URL (cache-busted). Caller saves it to profiles.avatar_url. */
    fun uploadAvatar(bearer: String, userId: String, bytes: ByteArray, mime: String): String {
        val fileName = "$userId/avatar_${System.currentTimeMillis()}.jpg"
        val b = Request.Builder()
            .url("${AuthApi.SUPABASE_URL}/storage/v1/object/avatars/$fileName")
            .header("apikey", AuthApi.ANON_KEY)
            .header("Authorization", "Bearer $bearer")
            .header("x-upsert", "true")
            .post(bytes.toRequestBody(mime.toMediaType()))
        ResilientHttp.client.newCall(b.build()).execute().use { res ->
            val text = res.body?.string().orEmpty()
            if (!res.isSuccessful) throw HttpException(res.code, text.take(400))
        }
        return "${AuthApi.SUPABASE_URL}/storage/v1/object/public/avatars/$fileName"
    }

    /** 4av: add a work-experience entry; returns the new row id. */
    fun addWorkExperience(bearer: String, userId: String, title: String, company: String?, city: String?, fromYear: Int, toYear: Int?, isCurrent: Boolean): String {
        val j = JSONObject()
            .put("user_id", userId)
            .put("title", title)
            .put("from_year", fromYear)
            .put("is_current", isCurrent)
        if (!company.isNullOrBlank()) j.put("company", company)
        if (!city.isNullOrBlank()) j.put("city", city)
        if (!isCurrent && toYear != null) j.put("to_year", toYear)
        return writeReturning("POST", "/work_experience", bearer, j)
    }

    private fun countRows(bearer: String, path: String): Int = JSONArray(get(path, bearer)).length()

    /** 4av: حسابي stats — my posts, my applications, my posted jobs. */
    fun myStats(bearer: String, userId: String): MyStats = MyStats(
        posts = countRows(bearer, "/posts?author_id=eq.$userId&select=id&limit=500"),
        applications = countRows(bearer, "/applications?applicant_id=eq.$userId&select=id&limit=500"),
        jobsPosted = countRows(bearer, "/jobs?posted_by=eq.$userId&select=id&limit=500"),
    )

    fun updateJob(
        bearer: String, jobId: String, title: String, description: String, jobType: String,
        governorateId: Int, areaId: Int?, salaryText: String?, qualifications: String? = null,
        writeQualifications: Boolean = false,
    ) {
        val body = JSONObject()
            .put("title", title.trim())
            .put("description", description.trim())
            .put("job_type", jobType)
            .put("governorate_id", governorateId)
            .put("area_id", areaId ?: JSONObject.NULL)
            .put("salary_text", if (salaryText.isNullOrBlank()) JSONObject.NULL else salaryText.trim())
        if (writeQualifications) {
            body.put("qualifications", if (qualifications.isNullOrBlank()) JSONObject.NULL else qualifications.trim())
        }
        write("PATCH", "/jobs?id=eq.$jobId", bearer, body)
    }

    /** One job by id (deep links); null when it doesn't exist or is hidden by RLS. */
    fun getJob(bearer: String, jobId: String): Job? {
        val arr = JSONArray(get("/jobs?id=eq.$jobId&select=$JOB_SELECT", bearer))
        return if (arr.length() == 0) null else parseJob(arr.getJSONObject(0))
    }

    /** 4at: null when the job is deleted OR no longer active, so the chat job card disappears. */
    fun getActiveJob(bearer: String, jobId: String): Job? {
        val arr = JSONArray(get("/jobs?id=eq.$jobId&is_active=eq.true&select=$JOB_SELECT", bearer))
        return if (arr.length() == 0) null else parseJob(arr.getJSONObject(0))
    }

    fun deleteJob(bearer: String, jobId: String) = write("DELETE", "/jobs?id=eq.$jobId", bearer, null)

    fun reportJob(bearer: String, reporterId: String, jobId: String, reason: String) {
        val body = JSONObject()
            .put("reporter_id", reporterId).put("target", "job")
            .put("target_id", jobId).put("reason", reason.trim())
        write("POST", "/reports", bearer, body)
    }

    /** Districts (أقضية) of one governorate, Arabic-name order. */
    fun listAreas(bearer: String, governorateId: Int): List<Area> {
        val arr = JSONArray(
            get("/areas?governorate_id=eq.$governorateId&select=id,name_ar,name_ckb,name_en&order=name_ar", bearer)
        )
        val out = ArrayList<Area>()
        for (i in 0 until arr.length()) {
            val a = arr.getJSONObject(i)
            out.add(Area(a.getInt("id"), a.getString("name_ar"), a.optNullableString("name_ckb"), a.optNullableString("name_en")))
        }
        return out
    }

    /** The employer's own company row, created on first use (companies_insert: auth.uid()=owner_id). */
    fun findOrCreateCompany(bearer: String, ownerId: String, name: String): String {
        val enc = java.net.URLEncoder.encode(name.trim(), "UTF-8").replace("+", "%20")
        val found = JSONArray(get("/companies?owner_id=eq.$ownerId&name=eq.$enc&select=id&limit=1", bearer))
        if (found.length() > 0) return found.getJSONObject(0).getString("id")
        val created = JSONArray(
            writeReturning(
                "POST", "/companies", bearer,
                JSONObject().put("owner_id", ownerId).put("name", name.trim()),
            )
        )
        return created.getJSONObject(0).getString("id")
    }

    /** Direct jobs insert. jobs_insert policy: auth.uid()=posted_by, not is_featured,
     *  company_id null or a company the user owns. Verified live (201 + cleanup 204). */
    fun postJob(
        bearer: String,
        userId: String,
        companyId: String?,
        title: String,
        description: String,
        jobType: String,
        governorateId: Int,
        areaId: Int?,
        salaryText: String?,
        qualifications: String? = null,
    ) {
        val body = JSONObject()
            .put("posted_by", userId)
            .put("title", title.trim())
            .put("description", description.trim())
            .put("job_type", jobType)
            .put("governorate_id", governorateId)
        if (areaId != null) body.put("area_id", areaId)
        if (companyId != null) body.put("company_id", companyId)
        if (!salaryText.isNullOrBlank()) body.put("salary_text", salaryText.trim())
        if (!qualifications.isNullOrBlank()) body.put("qualifications", qualifications.trim())
        write("POST", "/jobs", bearer, body)
    }

    /** Mirrors Flutter ApplyJobScreen submit: one applications row; 409 = already applied. */
    fun applyToJob(bearer: String, jobId: String, applicantId: String, coverMessage: String?) {
        val body = JSONObject()
            .put("job_id", jobId)
            .put("applicant_id", applicantId)
        if (!coverMessage.isNullOrBlank()) body.put("cover_message", coverMessage.trim())
        write("POST", "/applications", bearer, body)
    }

    fun listPosts(bearer: String, userId: String): List<Post> {
        val arr = JSONArray(
            get(
                "/posts?is_hidden=eq.false&order=created_at.desc&limit=50" +
                    "&select=*,profiles!posts_author_id_fkey(*),likes(count),comments(count)" + countryFilter(),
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
                    authorId = p.optNullableString("author_id"),
                    authorName = profile?.optNullableString("full_name"),
                    authorAvatarUrl = profile?.optNullableString("avatar_url"),
                    // is_admin is read leniently: older backends without the column yield false.
                    authorIsAdmin = profile?.optBoolean("is_admin", false) == true,
                    likeCount = p.optJSONArray("likes")?.optJSONObject(0)?.optInt("count") ?: 0,
                    commentCount = p.optJSONArray("comments")?.optJSONObject(0)?.optInt("count") ?: 0,
                    likedByMe = liked.contains(p.getString("id")),
                    createdAtMillis = iq.shaghl.shaghl.dev.PlatformRules.parseSupabaseTime(p.optNullableString("created_at")),
                )
            )
        }
        return out
    }

    /** Comments of one post, oldest first. Author profiles are fetched in a second
     *  call so the query does not depend on the comments->profiles FK name. Body column
     *  is read leniently (body/text/content). */
    fun listComments(bearer: String, postId: String): List<PostComment> {
        val arr = JSONArray(get("/comments?post_id=eq.$postId&order=created_at.desc&limit=200&select=*", bearer))
        val authorIds = LinkedHashSet<String>()
        for (i in 0 until arr.length()) arr.getJSONObject(i).optNullableString("author_id")?.let { authorIds.add(it) }
        val profiles = HashMap<String, JSONObject>()
        if (authorIds.isNotEmpty()) {
            try {
                val pa = JSONArray(get("/profiles?id=in.(${authorIds.joinToString(",")})&select=*", bearer))
                for (i in 0 until pa.length()) {
                    val pr = pa.getJSONObject(i)
                    profiles[pr.getString("id")] = pr
                }
            } catch (_: Exception) { /* names fall back to blank */ }
        }
        val out = ArrayList<PostComment>()
        for (i in 0 until arr.length()) {
            val c = arr.getJSONObject(i)
            val authorId = c.optNullableString("author_id")
            val pr = authorId?.let { profiles[it] }
            val body = c.optNullableString("body") ?: c.optNullableString("text") ?: c.optNullableString("content") ?: ""
            out.add(
                PostComment(
                    id = c.getString("id"),
                    postId = postId,
                    authorId = authorId,
                    authorName = pr?.optNullableString("full_name"),
                    authorAvatarUrl = pr?.optNullableString("avatar_url"),
                    authorIsAdmin = pr?.optBoolean("is_admin", false) == true,
                    body = body,
                    createdAtMillis = iq.shaghl.shaghl.dev.PlatformRules.parseSupabaseTime(c.optNullableString("created_at")),
                )
            )
        }
        return out
    }

    fun addComment(bearer: String, postId: String, userId: String, body: String) {
        write(
            "POST", "/comments", bearer,
            JSONObject().put("post_id", postId).put("author_id", userId).put("body", body.trim()),
        )
    }

    fun deleteComment(bearer: String, commentId: String) = write("DELETE", "/comments?id=eq.$commentId", bearer, null)

    fun deletePost(bearer: String, postId: String) = write("DELETE", "/posts?id=eq.$postId", bearer, null)

    /** 4f: edit a post's body (server allows editing once). */
    fun updatePost(bearer: String, postId: String, body: String) =
        write("PATCH", "/posts?id=eq.$postId", bearer, JSONObject().put("body", body.trim()))

    fun reportPost(bearer: String, reporterId: String, postId: String, reason: String) {
        val body = JSONObject()
            .put("reporter_id", reporterId).put("target", "post")
            .put("target_id", postId).put("reason", reason.trim())
        write("POST", "/reports", bearer, body)
    }

    /** New platform post. media_urls stays unset when empty (column default). */
    fun createPost(bearer: String, userId: String, body: String?, mediaUrls: List<String>) {
        val j = JSONObject().put("author_id", userId)
        if (!body.isNullOrBlank()) j.put("body", body.trim())
        if (mediaUrls.isNotEmpty()) j.put("media_urls", JSONArray(mediaUrls))
        write("POST", "/posts", bearer, j)
    }

    /** Viewer has the admin flag on their profile. Lenient: any failure (missing
     *  is_admin column, RLS) reads as non-admin. */
    fun myIsAdmin(bearer: String, userId: String): Boolean {
        return try {
            val arr = JSONArray(get("/profiles?id=eq.$userId&select=*&limit=1", bearer))
            arr.length() > 0 && arr.getJSONObject(0).optBoolean("is_admin", false)
        } catch (_: Exception) { false }
    }

    /** Posts the viewer published since the start of the current Iraq day (daily limit). */
    fun myPostsSinceIraqDayStart(bearer: String, userId: String): Int {
        val since = java.net.URLEncoder.encode(iq.shaghl.shaghl.dev.PlatformRules.currentIraqDayStartIso(), "UTF-8")
        val arr = JSONArray(get("/posts?author_id=eq.$userId&created_at=gte.$since&select=id&limit=20", bearer))
        return arr.length()
    }

    /** Upload one media file to the posts storage bucket; returns its public URL.
     *  Bucket name "posts" mirrors the table; a rename shows up as a surfaced error. */
    fun uploadPostMedia(bearer: String, bytes: ByteArray, mime: String, fileName: String): String {
        val b = Request.Builder()
            .url("${AuthApi.SUPABASE_URL}/storage/v1/object/posts/$fileName")
            .header("apikey", AuthApi.ANON_KEY)
            .header("Authorization", "Bearer $bearer")
            .header("x-upsert", "false")
            .post(bytes.toRequestBody(mime.toMediaType()))
        ResilientHttp.client.newCall(b.build()).execute().use { res ->
            val text = res.body?.string().orEmpty()
            if (!res.isSuccessful) throw HttpException(res.code, text.take(400))
        }
        return "${AuthApi.SUPABASE_URL}/storage/v1/object/public/posts/$fileName"
    }

    /** Mirrors Flutter JobService.searchJobs: title/description ilike, active only. */
    fun searchJobs(bearer: String, q: String): List<Job> {
        val t = q.replace(Regex("[%,()*]"), " ").trim()
        if (t.isEmpty()) return emptyList()
        val enc = java.net.URLEncoder.encode(t, "UTF-8")
        val arr = JSONArray(
            get(
                "/jobs?is_active=eq.true&or=(title.ilike.*$enc*,description.ilike.*$enc*)" +
                    "&order=created_at.desc&limit=30&select=$JOB_SELECT",
                bearer,
            )
        )
        val out = ArrayList<Job>()
        for (i in 0 until arr.length()) out.add(parseJob(arr.getJSONObject(i)))
        return out
    }

    /** Mirrors Flutter ProfileService.searchProfiles: name/bio ilike. */
    fun searchProfiles(bearer: String, q: String): List<ProfileResult> {
        val t = q.replace(Regex("[%,()*]"), " ").trim()
        if (t.isEmpty()) return emptyList()
        val enc = java.net.URLEncoder.encode(t, "UTF-8")
        val arr = JSONArray(
            get("/profiles?or=(full_name.ilike.*$enc*,bio.ilike.*$enc*)&limit=30&select=id,full_name,profession,avatar_url", bearer)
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
            // 4j: likes are one-way in the app; a 409 means the row already exists,
            // which IS the desired end state — treat it as success, not a rollback.
            try {
                write(
                    "POST", "/likes", bearer,
                    JSONObject().put("post_id", postId).put("user_id", userId),
                )
            } catch (e: HttpException) {
                if (e.code != 409) throw e
            }
        } else {
            write("DELETE", "/likes?post_id=eq.$postId&user_id=eq.$userId", bearer, null)
        }
    }
}

private fun JSONObject.optNullableString(key: String): String? =
    if (has(key) && !isNull(key)) getString(key) else null
