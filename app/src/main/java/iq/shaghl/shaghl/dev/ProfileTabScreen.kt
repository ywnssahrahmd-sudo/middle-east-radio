package iq.shaghl.shaghl.dev

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.absoluteOffset
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Construction
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.MailOutline
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import coil.compose.AsyncImage
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import iq.shaghl.core.ui.NameLengthCounter
import iq.shaghl.core.ui.SHIMMER_CONTENT_FADE_IN_MS
import iq.shaghl.core.ui.capNameInput
import iq.shaghl.core.ui.SHIMMER_SWEEP_MS
import iq.shaghl.core.ui.ShaghlIcons
import iq.shaghl.core.ui.ShaghlLanguage
import iq.shaghl.core.ui.ShimmerProfileCover
import iq.shaghl.core.ui.rememberShaghlHaptics
import iq.shaghl.shaghl.dev.data.ContentApi
import iq.shaghl.shaghl.dev.data.MyProfile
import iq.shaghl.shaghl.dev.data.Colleague
import iq.shaghl.shaghl.dev.data.MyStats
import iq.shaghl.shaghl.dev.data.WorkEntry
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** حسابي page strings (Arabic-first, same pattern as the platform tab's PT). */
/** 4az: governorate label in the app language (null when unset). */
internal fun governorateLabel(id: Int?, language: ShaghlLanguage): String? =
    id?.let { gid ->
        ContentApi.governorateOptions().firstOrNull { it.first == gid }?.second?.let { g ->
            when (language) { ShaghlLanguage.Kurdish -> g.second; ShaghlLanguage.English -> g.third; else -> g.first }
        }
    }

/** 4az (Younis): "المحافظة، القضاء" line shown under the name. */
internal fun locationLine(gov: String?, district: String?, fallbackCity: String?): String =
    listOfNotNull(gov, district?.takeIf { it.isNotBlank() }).joinToString("، ").ifBlank { fallbackCity ?: "" }

internal object Ps {
    const val statsApplications = "طلب تقديم"
    const val worksBoard = "لوحة الأعمال"
    const val ratings = "التقييمات"
    const val jobsStat = "الوظائف"
    const val skillsStat = "المهارات"
    const val colleaguesPlural = "الزملاء"
    const val ratingsEmpty = "لا توجد تقييمات بعد"
    const val connectRequest = "طلب زمالة"
    const val messageAction = "مراسلة"
    const val requestSent = "تم إرسال الطلب"
    const val acceptRequest = "قبول الطلب"
    const val statsPosts = "منشورات"
    const val statsJobs = "وظائف منشورة"
    const val completeness = "اكتمال الملف الشخصي"
    const val completenessHint = "أضف صورة ونبذة لزيادة ظهورك لأصحاب العمل"
    const val about = "عني"
    const val bio = "نبذة عني"
    const val bioEmpty = "اكتب نبذة…"
    const val profession = "مهنتي"
    const val city = "المدينة"
    const val myWork = "أعمالي"
    const val addWork = "أضف عملاً جديداً"
    const val colleagues = "زملائي"
    const val colleaguesDesc = "الأشخاص الذين تواصلت معهم"
    const val activity = "نشاطي"
    const val myPosts = "منشوراتي"
    const val myApplications = "طلبات التقديم"
    const val myJobs = "وظائفي المنشورة"
    const val settings = "الاعدادات"
    const val language = "اللغة"
    const val notifications = "الاشعارات"
    const val general = "عام"
    const val terms = "الشروط والاحكام"
    const val privacy = "سياسة الخصوصية"
    const val contact = "تواصل معنا"
    const val account = "الحساب"
    const val deleteAccount = "حذف الحساب"
    const val soon = "قريبا"
    const val save = "حفظ"
    const val editName = "تعديل الاسم"
    const val colleaguesCount = "زميل"
    const val workTitle = "المسمى الوظيفي"
    const val workCompany = "الجهة / الشركة"
    const val workFrom = "من سنة"
    const val workTo = "إلى سنة"
    const val workCurrent = "أعمل هنا حالياً"
    const val workNow = "الآن"
    const val workErrTitle = "اكتب المسمى الوظيفي"
    const val workErrFrom = "سنة البداية غير صحيحة"
    const val workErrTo = "سنة النهاية يجب أن تكون بعد سنة البداية"
    const val workEdit = "تعديل العمل"
    const val workDeleteConfirm = "حذف هذا العمل؟"
    const val deleteLabel = "حذف"
    const val incomingReqs = "طلبات واردة"
    const val outgoingReqs = "طلبات مرسلة"
    const val accept = "قبول"
    const val decline = "رفض"
    const val cancelReq = "إلغاء"
    const val remove = "إزالة"
    const val noColleagues = "لا يوجد زملاء بعد"
    const val avatarFailed = "تعذر تجهيز الصورة"
    const val accountType = "نوع الحساب"
    const val typeJobSeeker = "باحث عن عمل"
    const val typeEmployer = "صاحب عمل"
}

internal val ProfileBrand = Color(0xFF0880BF)

/**
 * 4av: حسابي page per the approved LinkedIn-style mock (profile_proposal_mock.png):
 * gradient header (avatar + verified badge + name + profession + city), stats card,
 * completeness bar, عني / أعمالي / زملائي / نشاطي / الاعدادات / عام / الحساب sections.
 * أعمالي + زملائي data lands when the new backend tables arrive (4av schema pending);
 * their sections render empty states until then.
 */
@Composable
fun ProfileTabScreen(
    strings: DemoStrings,
    language: ShaghlLanguage,
    onLanguageChange: (ShaghlLanguage) -> Unit,
    darkMode: Boolean,
    onDarkModeChange: (Boolean) -> Unit,
    visitKey: Int,
    accountEmail: String = "",
    fetchAccountName: suspend () -> String = { "" },
    onSignOut: () -> Unit = {},
    token: suspend () -> String? = { null },
    refreshToken: suspend () -> String? = { null },
    userId: String = "",
    onOpenProfile: (String, String, String?) -> Unit = { _, _, _ -> },
    onOpenJob: (iq.shaghl.shaghl.dev.data.Job) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val haptics = rememberShaghlHaptics()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var confirmSignOut by remember { mutableStateOf(false) }
    var showLanguageDialog by remember { mutableStateOf(false) }
    var profile by remember(visitKey) { mutableStateOf<MyProfile?>(null) }

    var workEntries by remember(visitKey) { mutableStateOf<List<WorkEntry>>(emptyList()) }
    var colleagues by remember(visitKey) { mutableStateOf<List<Colleague>>(emptyList()) }
    var showAddWork by remember { mutableStateOf(false) }
    var editingWork by remember { mutableStateOf<WorkEntry?>(null) }
    var deletingWork by remember { mutableStateOf<WorkEntry?>(null) }
    var showColleagues by remember { mutableStateOf(false) }
    // 4bk: followers/following on the live follows RPCs.
    var showFollowers by remember { mutableStateOf(false) }
    var showFollowing by remember { mutableStateOf(false) }
    var followCounts by remember(visitKey) { mutableStateOf<Pair<Int, Int>?>(null) }
    var followersList by remember { mutableStateOf<List<FollowUser>?>(null) }
    var followingList by remember { mutableStateOf<List<FollowUser>?>(null) }

    LaunchedEffect(visitKey, userId) {
        if (userId.isBlank()) return@LaunchedEffect
        val t = runCatching { token() }.getOrNull() ?: return@LaunchedEffect
        runCatching { followCounts = withContext(Dispatchers.IO) { ContentApi.followCounts(t, userId) } }
    }

    fun loadFollowList(followers: Boolean) {
        if (userId.isBlank()) return
        scope.launch {
            val t = runCatching { token() }.getOrNull() ?: return@launch
            runCatching {
                val rows = withContext(Dispatchers.IO) { ContentApi.listFollows(t, userId, followers) }.second
                val mapped = rows.map {
                    FollowUser(it.getString("user_id"), it.optString("full_name"), if (it.isNull("profession")) null else it.optString("profession"),
                        it.optBoolean("i_follow"), if (it.isNull("avatar_url")) null else it.optString("avatar_url"), it.optBoolean("is_verified"), if (it.isNull("country_code")) null else it.optString("country_code"))
                }
                if (followers) followersList = mapped else followingList = mapped
            }
        }
    }

    fun toggleFollowIn(list: List<FollowUser>?, followers: Boolean, id: String) {
        val u = list?.firstOrNull { it.id == id } ?: return
        scope.launch {
            val t = runCatching { token() }.getOrNull() ?: return@launch
            runCatching {
                withContext(Dispatchers.IO) { if (u.isFollowing) ContentApi.unfollowUser(t, id) else ContentApi.followUser(t, id) }
                val updated = list.map { if (it.id == id) it.copy().also { c -> c.isFollowing = !u.isFollowing } else it }
                if (followers) followersList = updated else followingList = updated
            }
        }
    }
    var showWorks by remember(visitKey) { mutableStateOf(false) }
    var showRatings by remember(visitKey) { mutableStateOf(false) }
    var showJobs by remember(visitKey) { mutableStateOf(false) }
    var showSkills by remember(visitKey) { mutableStateOf(false) }
    fun saveSkills(list: List<String>) {
        val prev = profile
        profile = profile?.copy(skills = list)
        scope.launch {
            val t = token() ?: return@launch
            val ok = withContext(Dispatchers.IO) {
                runCatching { ContentApi.updateMyProfile(t, userId, org.json.JSONObject().put("skills", org.json.JSONArray(list))) }.isSuccess
            }
            if (!ok) profile = prev
        }
    }
    var userJobs by remember(visitKey) { mutableStateOf<List<iq.shaghl.shaghl.dev.data.Job>?>(null) }
    LaunchedEffect(visitKey, userId, profile?.accountType) {
        if (userId.isBlank() || !isEmployerType(profile?.accountType)) return@LaunchedEffect
        val t = runCatching { token() }.getOrNull() ?: return@LaunchedEffect
        withContext(Dispatchers.IO) { runCatching { ContentApi.userActiveJobs(t, userId) }.onSuccess { userJobs = it } }
    }
    var ratingItems by remember(visitKey) { mutableStateOf<List<iq.shaghl.shaghl.dev.data.RatingItem>>(emptyList()) }
    var ratingAvg by remember(visitKey) { mutableStateOf(0.0) }
    var ratingCount by remember(visitKey) { mutableStateOf(0) }
    var ratingsLoading by remember(visitKey) { mutableStateOf(false) }
    LaunchedEffect(visitKey, showRatings, userId) {
        if (userId.isBlank()) return@LaunchedEffect
        val t = runCatching { token() }.getOrNull() ?: return@LaunchedEffect
        ratingsLoading = true
        withContext(Dispatchers.IO) {
            runCatching { ContentApi.ratingSummary(t, userId) }.onSuccess { ratingAvg = it.first; ratingCount = it.second }
            if (showRatings) runCatching { ContentApi.userRatings(t, userId) }.onSuccess { ratingItems = it }
        }
        ratingsLoading = false
    }
    var editingField by remember { mutableStateOf<String?>(null) } // "name" | "bio" | "profession" | "city"

    fun soon() {
        haptics.lightTap()
        Toast.makeText(context, Ps.soon, Toast.LENGTH_SHORT).show()
    }

    // 4aw: avatar pick -> compress -> avatars bucket <uid>/ -> profiles.avatar_url.
    val avatarPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) scope.launch {
            val out = java.io.File(context.cacheDir, "avatar_${System.currentTimeMillis()}.jpg")
            val ok = withContext(Dispatchers.IO) { ChatMediaUtil.compressImage(context, uri, out) }
            if (!ok) {
                Toast.makeText(context, Ps.avatarFailed, Toast.LENGTH_SHORT).show()
                return@launch
            }
            val bytes = out.readBytes()
            val t = token()
            val result = if (t == null) null else withContext(Dispatchers.IO) {
                runCatching {
                    val url = ContentApi.uploadAvatar(t, userId, bytes, "image/jpeg")
                    ContentApi.updateMyProfile(t, userId, org.json.JSONObject().put("avatar_url", url))
                    url
                }
            }
            out.delete()
            result?.onSuccess { url -> profile = profile?.copy(avatarUrl = url) }
                ?.onFailure { Toast.makeText(context, describeError(it as? Exception ?: Exception()), Toast.LENGTH_LONG).show() }
        }
    }

    LaunchedEffect(visitKey) {
        val t = token() ?: return@LaunchedEffect
        withContext(Dispatchers.IO) {
            runCatching { ContentApi.myProfile(t, userId) }.onSuccess { profile = it }
            runCatching { ContentApi.myWorkExperience(t, userId) }.onSuccess { workEntries = it }
            runCatching { ContentApi.myColleagues(t) }.onSuccess { colleagues = it }
        }
    }

    if (confirmSignOut) {
        AlertDialog(
            onDismissRequest = { confirmSignOut = false },
            title = { Text(strings.signOutConfirmTitle, style = MaterialTheme.typography.titleMedium) },
            confirmButton = {
                TextButton(onClick = {
                    confirmSignOut = false
                    haptics.lightTap()
                    onSignOut()
                }) {
                    Text(strings.signOutConfirmYes, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmSignOut = false }) { Text(strings.cancelLabel, style = MaterialTheme.typography.bodyMedium) }
            },
        )
    }

    if (showLanguageDialog) {
        AlertDialog(
            onDismissRequest = { showLanguageDialog = false },
            title = { Text(Ps.language, style = MaterialTheme.typography.titleMedium) },
            text = {
                Column {
                    ShaghlLanguage.entries.forEach { lang ->
                        Text(
                            lang.nativeName,
                            style = MaterialTheme.typography.bodyLarge,
                            color = if (lang == language) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.fillMaxWidth().clickable {
                                haptics.lightTap()
                                onLanguageChange(lang)
                                showLanguageDialog = false
                            }.padding(vertical = 12.dp),
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showLanguageDialog = false }) { Text(strings.cancelLabel, style = MaterialTheme.typography.bodyMedium) }
            },
        )
    }

    editingField?.let { field ->
        val (title, initial) = when (field) {
            "name" -> Ps.editName to (profile?.fullName ?: "")
            "bio" -> Ps.bio to (profile?.bio ?: "")
            "profession" -> Ps.profession to (profile?.profession ?: "")
            else -> Ps.city to (profile?.city ?: "")
        }
        var draft by remember(field) { mutableStateOf(initial) }
        AlertDialog(
            onDismissRequest = { editingField = null },
            title = { Text(title, style = MaterialTheme.typography.titleMedium) },
            text = {
                OutlinedTextField(
                    value = draft,
                    onValueChange = { draft = if (field == "name") capNameInput(it) else it },
                    singleLine = field != "bio",
                    supportingText = if (field == "name") {{ NameLengthCounter(draft.length) }} else null,
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    val value = draft.trim()
                    editingField = null
                    scope.launch {
                        val t = token() ?: return@launch
                        val column = when (field) { "name" -> "full_name"; "bio" -> "bio"; "profession" -> "profession"; else -> "city" }
                        withContext(Dispatchers.IO) {
                            runCatching {
                                ContentApi.updateMyProfile(t, userId, org.json.JSONObject().put(column, value))
                            }.onSuccess {
                                profile = when (field) {
                                    "name" -> profile?.copy(fullName = value)
                                    "bio" -> profile?.copy(bio = value.ifBlank { null })
                                    "profession" -> profile?.copy(profession = value.ifBlank { null })
                                    else -> profile?.copy(city = value.ifBlank { null })
                                }
                            }.onFailure {
                                Toast.makeText(context, describeError(it as? Exception ?: Exception()), Toast.LENGTH_LONG).show()
                            }
                        }
                    }
                }) { Text(Ps.save, style = MaterialTheme.typography.bodyMedium) }
            },
            dismissButton = {
                TextButton(onClick = { editingField = null }) { Text(strings.cancelLabel, style = MaterialTheme.typography.bodyMedium) }
            },
        )
    }

    if (showAddWork || editingWork != null) {
        val ew = editingWork
        var wTitle by remember(ew?.id) { mutableStateOf(ew?.title ?: "") }
        var wCompany by remember(ew?.id) { mutableStateOf(ew?.company ?: "") }
        var wCity by remember(ew?.id) { mutableStateOf(ew?.city ?: "") }
        var wFrom by remember(ew?.id) { mutableStateOf(ew?.fromYear?.takeIf { it > 0 }?.toString() ?: "") }
        var wTo by remember(ew?.id) { mutableStateOf(ew?.toYear?.toString() ?: "") }
        var wCurrent by remember(ew?.id) { mutableStateOf(ew?.isCurrent ?: true) }
        var wError by remember { mutableStateOf<String?>(null) }
        AlertDialog(
            onDismissRequest = { showAddWork = false; editingWork = null },
            title = { Text(if (ew == null) Ps.addWork else Ps.workEdit, style = MaterialTheme.typography.titleMedium) },
            text = {
                Column {
                    OutlinedTextField(value = wTitle, onValueChange = { wTitle = it }, label = { Text(Ps.workTitle) }, singleLine = true)
                    Spacer(Modifier.height(6.dp))
                    OutlinedTextField(value = wCompany, onValueChange = { wCompany = capNameInput(it) }, label = { Text(Ps.workCompany) }, singleLine = true, supportingText = { NameLengthCounter(wCompany.length) })
                    Spacer(Modifier.height(6.dp))
                    OutlinedTextField(value = wCity, onValueChange = { wCity = it }, label = { Text(Ps.city) }, singleLine = true)
                    Spacer(Modifier.height(6.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(value = wFrom, onValueChange = { wFrom = it.filter(Char::isDigit).take(4) }, label = { Text(Ps.workFrom) }, singleLine = true, modifier = Modifier.weight(1f))
                        Spacer(Modifier.width(8.dp))
                        if (!wCurrent) OutlinedTextField(value = wTo, onValueChange = { wTo = it.filter(Char::isDigit).take(4) }, label = { Text(Ps.workTo) }, singleLine = true, modifier = Modifier.weight(1f))
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Switch(checked = wCurrent, onCheckedChange = { wCurrent = it })
                        Spacer(Modifier.width(8.dp))
                        Text(Ps.workCurrent, fontSize = 14.sp)
                    }
                    wError?.let { Text(it, color = MaterialTheme.colorScheme.error, fontSize = 12.sp) }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val from = wFrom.toIntOrNull()
                    val to = wTo.toIntOrNull()
                    when {
                        wTitle.isBlank() -> wError = Ps.workErrTitle
                        from == null || from < 1950 || from > 2100 -> wError = Ps.workErrFrom
                        !wCurrent && (to == null || to < from) -> wError = Ps.workErrTo
                        else -> {
                            showAddWork = false
                            editingWork = null
                            scope.launch {
                                val t = token() ?: return@launch
                                val result = withContext(Dispatchers.IO) {
                                    runCatching {
                                        if (ew != null) ContentApi.updateWorkExperience(t, ew.id, wTitle.trim(), wCompany.trim().ifBlank { null }, wCity.trim().ifBlank { null }, from, to, wCurrent)
                                        else ContentApi.addWorkExperience(t, userId, wTitle.trim(), wCompany.trim().ifBlank { null }, wCity.trim().ifBlank { null }, from, to, wCurrent)
                                    }.mapCatching { ContentApi.myWorkExperience(t, userId) }
                                }
                                result.onSuccess { workEntries = it }
                                    .onFailure { Toast.makeText(context, describeError(it as? Exception ?: Exception()), Toast.LENGTH_LONG).show() }
                            }
                        }
                    }
                }) { Text(Ps.save, style = MaterialTheme.typography.bodyMedium) }
            },
            dismissButton = {
                TextButton(onClick = { showAddWork = false; editingWork = null }) { Text(strings.cancelLabel, style = MaterialTheme.typography.bodyMedium) }
            },
        )
    }

    // 4aw: delete-work confirmation.
    deletingWork?.let { w ->
        AlertDialog(
            onDismissRequest = { deletingWork = null },
            title = { Text(Ps.workDeleteConfirm, style = MaterialTheme.typography.titleMedium) },
            text = { Text(w.title) },
            confirmButton = {
                TextButton(onClick = {
                    deletingWork = null
                    scope.launch {
                        val t = token() ?: return@launch
                        val result = withContext(Dispatchers.IO) {
                            runCatching { ContentApi.deleteWorkExperience(t, w.id) }
                                .mapCatching { ContentApi.myWorkExperience(t, userId) }
                        }
                        result.onSuccess { workEntries = it }
                            .onFailure { Toast.makeText(context, describeError(it as? Exception ?: Exception()), Toast.LENGTH_LONG).show() }
                    }
                }) { Text(Ps.deleteLabel, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium) }
            },
            dismissButton = {
                TextButton(onClick = { deletingWork = null }) { Text(strings.cancelLabel, style = MaterialTheme.typography.bodyMedium) }
            },
        )
    }

    var loading by remember(visitKey) { mutableStateOf(!ShimmerSkip.active) }
    LaunchedEffect(visitKey) {
        delay(SHIMMER_SWEEP_MS.toLong())
        loading = false
    }

    // Completeness: name, profession, governorate, bio, avatar, one work entry = 6 parts.
    val p = profile
    val filledParts = listOf(
        !p?.fullName.isNullOrBlank(),
        !p?.profession.isNullOrBlank(),
        p?.governorateId != null,
        !p?.bio.isNullOrBlank(),
        !p?.avatarUrl.isNullOrBlank(),
        workEntries.isNotEmpty(),
    ).count { it }
    val completeness = filledParts / 6f

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        // 4az (Younis): sub-screens (works, ratings, colleagues) fade in and out like the rest
        // of the app; system back closes the open sub-screen with the same fade.
        val subKey = if (loading) -1 else if (showWorks) 1 else if (showRatings) 2 else if (showJobs) 4 else if (showSkills) 5 else if (showColleagues) 3 else if (showFollowers) 6 else if (showFollowing) 7 else 0
        androidx.activity.compose.BackHandler(enabled = subKey > 0) {
            showWorks = false; showRatings = false; showJobs = false; showSkills = false; showColleagues = false; showFollowers = false; showFollowing = false
        }
        Crossfade(
            targetState = subKey,
            animationSpec = tween(durationMillis = if (subKey == -1 || subKey == 0) SHIMMER_CONTENT_FADE_IN_MS else 220),
            label = "tab-cover",
        ) { key ->
            if (key == -1) {
                Box { ShimmerProfileCover(runKey = visitKey) }
            } else if (key == 1) {
                // 4ay: لوحة الأعمال — the works list as its own screen (was the أعمالي card).
                Column(Modifier.fillMaxSize()) {
                    Row(
                        Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.background).padding(start = 26.dp, end = 16.dp, top = 6.dp, bottom = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(Modifier.absoluteOffset(x = 5.75.dp)) {
                            HeaderCircleButton({ showWorks = false }) {
                                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(28.dp))
                            }
                        }
                        Spacer(Modifier.width(24.dp))
                        Text(Ps.worksBoard, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    }
                    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
                        ProfileCard {
                            workEntries.forEach { w ->
                                Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Box(Modifier.size(44.dp).clip(RoundedCornerShape(12.dp)).background(ProfileBrand.copy(alpha = 0.12f)), contentAlignment = Alignment.Center) {
                                        Icon(Icons.Filled.Construction, null, tint = ProfileBrand, modifier = Modifier.size(24.dp))
                                    }
                                    Spacer(Modifier.width(12.dp))
                                    Column(Modifier.weight(1f)) {
                                        Text(w.title, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                                        val place = listOfNotNull(w.company, w.city).filter { it.isNotBlank() }.joinToString(" • ")
                                        if (place.isNotBlank()) Text(place, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text("${w.fromYear} - ${if (w.isCurrent) Ps.workNow else (w.toYear?.toString() ?: "")}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    Icon(Icons.Filled.Edit, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp).clickable { editingWork = w })
                                    Spacer(Modifier.width(10.dp))
                                    Icon(Icons.Filled.Delete, null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp).clickable { deletingWork = w })
                                }
                                Box(Modifier.padding(horizontal = 14.dp).height(1.dp).fillMaxWidth().background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.07f)))
                            }
                            Row(
                                Modifier.fillMaxWidth().clickable { showAddWork = true }.padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Box(Modifier.size(36.dp).clip(CircleShape).background(ProfileBrand.copy(alpha = 0.12f)), contentAlignment = Alignment.Center) {
                                    Text("+", fontSize = 20.sp, color = ProfileBrand, fontWeight = FontWeight.Bold)
                                }
                                Spacer(Modifier.width(12.dp))
                                Text(Ps.addWork, fontSize = 15.sp, color = ProfileBrand)
                            }
                        }
                        Spacer(Modifier.height(24.dp))
                    }
                }
            } else if (key == 2) {
                // 4az: التقييمات — average + list from the backend.
                RatingsScreen(ratingItems, ratingAvg, ratingCount, ratingsLoading, onBack = { showRatings = false }, onOpenProfile = onOpenProfile)
            } else if (key == 5) {
                SkillsScreen(
                    profile?.skills.orEmpty(), editable = true, onBack = { showSkills = false },
                    onAdd = { s -> val cur = profile?.skills.orEmpty(); if (cur.none { it.equals(s, true) } && cur.size < MAX_SKILLS) saveSkills(cur + s) },
                    onRemove = { s -> saveSkills(profile?.skills.orEmpty().filter { it != s }) },
                )
            } else if (key == 4) {
                UserJobsScreen(userJobs.orEmpty(), userJobs == null, strings, language, onBack = { showJobs = false }, onOpenJob = onOpenJob)
            } else if (key == 6) {
                if (followersList == null) loadFollowList(true)
                FollowListScreen(Fs.followers, followersList.orEmpty(), { id -> toggleFollowIn(followersList, true, id) }, { showFollowers = false })
            } else if (key == 7) {
                if (followingList == null) loadFollowList(false)
                FollowListScreen(Fs.following, followingList.orEmpty(), { id -> toggleFollowIn(followingList, false, id) }, { showFollowing = false })
            } else if (key == 3) {
                ColleaguesScreen(
                    token = token,
                    onBack = { showColleagues = false },
                    onOpenProfile = onOpenProfile,
                    onChanged = {
                        scope.launch {
                            val t = token() ?: return@launch
                            withContext(Dispatchers.IO) {
                                runCatching { ContentApi.myColleagues(t) }.onSuccess { colleagues = it }
                            }
                        }
                    },
                )
            } else {
        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
        ) {
        // Header: blue gradient, avatar + verified badge, name, profession, city.
        Box {
            Column(
                // 4ax (Younis): raise the header block and add clearance so the city line never
                // touches the overlapping stats card.
                Modifier.fillMaxWidth().background(Brush.verticalGradient(listOf(Color(0xFF2FA4D9), ProfileBrand))).padding(top = 18.dp, bottom = 52.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box {
                    Box(Modifier.size(92.dp).clip(CircleShape).background(Color.White), contentAlignment = Alignment.Center) {
                        Box(
                            Modifier.size(84.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.25f))
                                .clickable { avatarPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                            contentAlignment = Alignment.Center,
                        ) {
                            val av = p?.avatarUrl
                            if (av != null) AsyncImage(model = av, contentDescription = null, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                            else Text((p?.fullName?.firstOrNull() ?: '؟').toString(), fontSize = 34.sp, color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
                // 4bd (Younis): the NAME stays exactly centered; badge, Admin pill and pencil hang off its side.
                CenteredNameRow(
                    name = p?.fullName?.ifBlank { "—" } ?: "…",
                    modifier = Modifier.padding(horizontal = 16.dp),
                pinned = if (p?.isAdmin == true) ({ AdminPill() }) else null,
                ) {
                    if (p?.isVerified == true) { VerifiedBadge() }
                    if (p?.accountType == "individual" || (p?.accountType == "employer" && p?.isAdmin != true)) { Spacer(Modifier.width(6.dp)); TypeBadge(p?.accountType) }
                    Spacer(Modifier.width(8.dp))
                    Icon(
                        Icons.Filled.Edit, null, tint = Color.White.copy(alpha = 0.85f),
                        modifier = Modifier.size(16.dp).clickable { editingField = "name" },
                    )
                }
                // 4az (Younis): under the name: profession, then bio, then governorate.
                Text(p?.profession ?: "", fontSize = 15.sp, color = Color.White.copy(alpha = 0.92f))
                if (!p?.bio.isNullOrBlank()) {
                    Text(p!!.bio!!, fontSize = 13.sp, color = Color.White.copy(alpha = 0.9f), maxLines = 3, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis, textAlign = androidx.compose.ui.text.style.TextAlign.Center, modifier = Modifier.padding(horizontal = 24.dp))
                }
                Spacer(Modifier.height(2.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.LocationOn, null, tint = Color.White.copy(alpha = 0.8f), modifier = Modifier.size(14.dp))
                    Text(locationLine(governorateLabel(p?.governorateId, language), null, null), fontSize = 13.sp, color = Color.White.copy(alpha = 0.8f), maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
                }
            }
            // Stats card overlapping the header.
            Surface(
                shape = RoundedCornerShape(18.dp), color = MaterialTheme.colorScheme.surface, shadowElevation = 2.dp,
                modifier = Modifier.fillMaxWidth().align(Alignment.BottomCenter).padding(horizontal = 14.dp).offset(y = 44.dp), // 4az: card lowered 18dp (Younis)
            ) {
                // 4ay (Younis): لوحة الأعمال / التقييمات / الزملاء, tappable, right to left.
                Row(Modifier.fillMaxWidth().padding(vertical = 14.dp)) {
                    listOf(
                        Triple(workEntries.size.toString(), Ps.worksBoard, { showWorks = true }),
                        if (isEmployerType(p?.accountType)) Triple(userJobs?.size?.toString() ?: "—", Ps.jobsStat, { showJobs = true }) else Triple(p?.skills?.size?.toString() ?: "0", Ps.skillsStat, { showSkills = true }),
                        Triple(colleagues.size.toString(), Ps.colleaguesPlural, { showColleagues = true }),
                    ).forEachIndexed { i, (n, l, tap) ->
                        Column(
                            Modifier.weight(1f).clickable(onClick = tap),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text(n, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = ProfileBrand)
                            Text(l, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        if (i < 2) Box(Modifier.width(1.dp).height(34.dp).background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)))
                    }
                }
            }
        }
        Spacer(Modifier.height(58.dp))

        // 4bk shell: followers/following counts (mock), tappable to the lists.
        FollowStatsRow(
            followersCount = followCounts?.first ?: 0,
            followingCount = followCounts?.second ?: 0,
            onOpenFollowers = { showFollowers = true },
            onOpenFollowing = { showFollowing = true },
        )
        Spacer(Modifier.height(12.dp))

        // Completeness card.
        ProfileCard {
            Column(Modifier.padding(14.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(Ps.completeness, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.weight(1f))
                    Text("${(completeness * 100).toInt()}%", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = ProfileBrand)
                }
                Spacer(Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { completeness },
                    modifier = Modifier.fillMaxWidth().height(6.dp).clip(CircleShape),
                    color = ProfileBrand,
                    trackColor = ProfileBrand.copy(alpha = 0.15f),
                )
                Spacer(Modifier.height(6.dp))
                Text(Ps.completenessHint, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }

        ProfileSectionTitle(Ps.about)
        ProfileCard {
            // 4az (Younis): order = profession, bio, account type, governorate, age.
            ProfileRow(Icons.Filled.Construction, Color(0xFF8B5CF6), Ps.profession, p?.profession ?: "") { editingField = "profession" }
            ProfileRow(Icons.Filled.Edit, ProfileBrand, Ps.bio, p?.bio ?: Ps.bioEmpty) { editingField = "bio" }
            ProfileRow(
                Icons.Filled.Person, Color(0xFF14B8A6), Ps.accountType,
                when (p?.accountType) { "employer" -> Ps.typeEmployer; "individual" -> Ps.typeJobSeeker; else -> p?.accountType ?: "" },
                locked = true,
            ) { }
            val govLabel = governorateLabel(p?.governorateId, language)
            if (govLabel != null) ProfileRow(
                Icons.Filled.LocationOn, Color(0xFF22A06B), strings.regGovernorate, govLabel, locked = true,
            ) { }
            if (p?.age != null) ProfileRow(
                Icons.Filled.DateRange, Color(0xFFF59E0B), strings.regAge, p?.age?.toString(), locked = true, last = true,
            ) { }
        }

        ProfileSectionTitle(Ps.settings)
        ProfileCard {
            // 4az (Younis): dark-mode toggle removed; app is always light.
            ProfileRow(Icons.Filled.Language, ProfileBrand, Ps.language, language.nativeName) { showLanguageDialog = true }
            ProfileRow(Icons.Filled.Notifications, Color(0xFFF59E0B), Ps.notifications, last = true) { soon() }
        }

        ProfileSectionTitle(Ps.general)
        ProfileCard {
            ProfileRow(Icons.Filled.Security, Color(0xFF6B7280), Ps.terms) { soon() }
            ProfileRow(Icons.Filled.Lock, Color(0xFF6B7280), Ps.privacy) { soon() }
            ProfileRow(Icons.Filled.MailOutline, ProfileBrand, Ps.contact, last = true) { soon() }
        }

        ProfileSectionTitle(Ps.account)
        ProfileCard {
            ProfileRow(Icons.Filled.ExitToApp, MaterialTheme.colorScheme.error, strings.authSignOut, danger = true) {
                confirmSignOut = true
            }
            ProfileRow(Icons.Filled.Delete, MaterialTheme.colorScheme.error, Ps.deleteAccount, danger = true, last = true) { soon() }
        }

        Text(
            text = strings.aboutVersion + " · 4bk",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(14.dp))
        }
            }
        }
    }
}

/** 4ay (Younis): the OLD pre-Kotlin "version 60" verified badge — green circle, white check.
 *  Shown beside the name only when profiles.is_verified is true; the profile refetches on
 *  every tab visit (visitKey), so an admin un-verify drops it on the next view. */
@Composable
internal fun TypeBadge(accountType: String?) {
    // 4bf (Younis): job seeker = gray magnifier, employer = briefcase. The employer badge is
    // suppressed at the call site on admin accounts only. Both sit on the brand-blue header, so
    // the employer circle is white with a brand-blue briefcase (blue-on-blue is invisible).
    val employer = accountType == "employer"
    if (!employer && accountType != "individual") return
    Box(Modifier.size(18.dp).clip(CircleShape).background(if (employer) Color.White else Color(0xFF6B7280)), contentAlignment = Alignment.Center) {
        if (!employer) {
            Icon(Icons.Filled.Search, null, tint = Color.White, modifier = Modifier.size(11.dp))
        } else {
            androidx.compose.foundation.Canvas(Modifier.size(11.dp)) {
                val w = size.width
                // handle
                drawRoundRect(ProfileBrand, topLeft = androidx.compose.ui.geometry.Offset(w * 0.32f, w * 0.06f), size = androidx.compose.ui.geometry.Size(w * 0.36f, w * 0.26f),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(w * 0.08f), style = androidx.compose.ui.graphics.drawscope.Stroke(width = w * 0.12f))
                // body
                drawRoundRect(ProfileBrand, topLeft = androidx.compose.ui.geometry.Offset(0f, w * 0.28f), size = androidx.compose.ui.geometry.Size(w, w * 0.66f),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(w * 0.12f))
            }
        }
    }
}

@Composable
internal fun AdminPill() {
    // 4bc: light-blue capsule is invisible on the brand-blue header, so the capsule is white with
    // brand-blue text + shield (flagged to Younis).
    Row(
        Modifier.clip(RoundedCornerShape(50)).background(Color.White).padding(horizontal = 8.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text("Admin", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = ProfileBrand)
        Spacer(Modifier.width(3.dp))
        Icon(Icons.Filled.Security, null, tint = ProfileBrand, modifier = Modifier.size(12.dp))
    }
}

private val VerifiedSealBlue: ImageVector by lazy {
    // 4bd: his final word - badge #2 EXACTLY as drawn on the sheet: white circle, brand-blue
    // Phosphor seal outline + blue check (the 4ax design verbatim), no green fill.
    ImageVector.Builder("verified_seal_blue", 24.dp, 24.dp, 256f, 256f).apply {
        addPath(addPathNodes("M225.86,102.82c-3.77-3.94-7.67-8-9.14-11.57-1.36-3.27-1.44-8.69-1.52-13.94-.15-9.76-.31-20.82-8-28.51s-18.75-7.85-28.51-8c-5.25-.08-10.67-.16-13.94-1.52-3.56-1.47-7.63-5.37-11.57-9.14C146.28,23.51,138.44,16,128,16s-18.27,7.51-25.18,14.14c-3.94,3.77-8,7.67-11.57,9.14C88,40.64,82.56,40.72,77.31,40.8c-9.76.15-20.82.31-28.51,8S41,67.55,40.8,77.31c-.08,5.25-.16,10.67-1.52,13.94-1.47,3.56-5.37,7.63-9.14,11.57C23.51,109.72,16,117.56,16,128s7.51,18.27,14.14,25.18c3.77,3.94,7.67,8,9.14,11.57,1.36,3.27,1.44,8.69,1.52,13.94.15,9.76.31,20.82,8,28.51s18.75,7.85,28.51,8c5.25.08,10.67.16,13.94,1.52,3.56,1.47,7.63,5.37,11.57,9.14C109.72,232.49,117.56,240,128,240s18.27-7.51,25.18-14.14c3.94-3.77,8-7.67,11.57-9.14,3.27-1.36,8.69-1.44,13.94-1.52,9.76-.15,20.82-.31,28.51-8s7.85-18.75,8-28.51c.08-5.25.16-10.67,1.52-13.94,1.47-3.56,5.37-7.63,9.14-11.57C232.49,146.28,240,138.44,240,128S232.49,109.73,225.86,102.82Zm-11.55,39.29c-4.79,5-9.75,10.17-12.38,16.52-2.52,6.1-2.63,13.07-2.73,19.82-.1,7-.21,14.33-3.32,17.43s-10.39,3.22-17.43,3.32c-6.75.1-13.72.21-19.82,2.73-6.35,2.63-11.52,7.59-16.52,12.38S132,224,128,224s-9.15-4.92-14.11-9.69-10.17-9.75-16.52-12.38c-6.1-2.52-13.07-2.63-19.82-2.73-7-.1-14.33-.21-17.43-3.32s-3.22-10.39-3.32-17.43c-.1-6.75-.21-13.72-2.73-19.82-2.63-6.35-7.59-11.52-12.38-16.52S32,132,32,128s4.92-9.15,9.69-14.11,9.75-10.17,12.38-16.52c2.52-6.1,2.63-13.07,2.73-19.82.1-7,.21-14.33,3.32-17.43S70.51,56.9,77.55,56.8c6.75-.1,13.72-.21,19.82-2.73,6.35-2.63,11.52-7.59,16.52-12.38S124,32,128,32s9.15,4.92,14.11,9.69,10.17,9.75,16.52,12.38c6.1,2.52,13.07,2.63,19.82,2.73,7,.1,14.33.21,17.43,3.32s3.22,10.39,3.32,17.43c.1,6.75.21,13.72,2.73,19.82,2.63,6.35,7.59,11.52,12.38,16.52S224,124,224,128,219.08,137.15,214.31,142.11ZM173.66,98.34a8,8,0,0,1,0,11.32l-56,56a8,8,0,0,1-11.32,0l-24-24a8,8,0,0,1,11.32-11.32L112,148.69l50.34-50.35A8,8,0,0,1,173.66,98.34Z"), pathFillType = androidx.compose.ui.graphics.PathFillType.NonZero, fill = androidx.compose.ui.graphics.SolidColor(ProfileBrand))
    }.build()
}

@Composable
internal fun VerifiedBadge(modifier: Modifier = Modifier) {
    // White circle backing with the blue seal-check on top (sheet #2 verbatim).
    Box(modifier.size(20.dp).clip(CircleShape).background(Color.White), contentAlignment = Alignment.Center) {
        Icon(VerifiedSealBlue, null, tint = Color.Unspecified, modifier = Modifier.size(19.dp))
    }
}

/** 4bd (Younis: "the name creeps"): the NAME stays exactly centered on the header. The badge
 *  cluster hangs off its reading-end side (left in RTL) next to the name, and an invisible
 *  placeholder of the same width balances the other side, so the cluster never pushes the name.
 *  4bg (Younis: "انقل الادمن لليمين"): the Admin pill is pinned to the OPPOSITE edge (far right
 *  in RTL), so it never crowds the name either. */
@Composable
internal fun CenteredNameRow(
    name: String,
    modifier: Modifier = Modifier,
    pinned: @Composable (RowScope.() -> Unit)? = null,
    accessories: @Composable RowScope.() -> Unit = {},
) {
    androidx.compose.ui.layout.Layout(
        modifier = modifier.fillMaxWidth(),
        content = {
            Text(name, fontSize = 21.sp, fontWeight = FontWeight.Bold, color = Color.White, maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
            Row(verticalAlignment = Alignment.CenterVertically) { accessories() }
            if (pinned != null) Row(verticalAlignment = Alignment.CenterVertically) { pinned() }
        },
    ) { measurables, constraints ->
        val gap = 6.dp.roundToPx()
        val acc = measurables[1].measure(constraints.copy(minWidth = 0, minHeight = 0))
        val accW = acc.width
        val pill = if (measurables.size > 2) measurables[2].measure(constraints.copy(minWidth = 0, minHeight = 0)) else null
        val pillW = pill?.width ?: 0
        val side = if (accW > 0) accW + gap else 0
        val pillSide = if (pillW > 0) pillW + gap else 0
        val reserve = maxOf(side, pillSide)
        // 4bh crash fix (his report: IllegalStateException "measure() may not be called multiple
        // times on the same Measurable" when typing a long name): decide the cap from the name's
        // INTRINSIC width, then measure the name exactly ONCE.
        val natural = measurables[0].maxIntrinsicWidth(androidx.compose.ui.unit.Constraints.Infinity)
        val centered = (accW == 0 && pillW == 0) || natural + 2 * reserve <= constraints.maxWidth
        val nameCap = if (centered) constraints.maxWidth else (constraints.maxWidth - side - pillSide).coerceAtLeast(0)
        val nameP = measurables[0].measure(androidx.compose.ui.unit.Constraints(maxWidth = nameCap))
        val h = maxOf(nameP.height, maxOf(acc.height, pill?.height ?: 0))
        val rtl = layoutDirection == androidx.compose.ui.unit.LayoutDirection.Rtl
        val nameX: Int
        val accX: Int
        if (centered) {
            // Symmetric reservation: the name is dead center; cluster and pill never push it.
            nameX = ((constraints.maxWidth - nameP.width) / 2).coerceAtLeast(0)
            accX = if (rtl) nameX - gap - accW else nameX + nameP.width + gap
        } else {
            // Wide cluster + long name: exact centering is geometrically impossible. Keep as much
            // of the name as fits between cluster and pill; shift it only the minimum needed.
            nameX = if (rtl) side else (constraints.maxWidth - side - nameP.width).coerceAtLeast(0)
            accX = if (rtl) nameX - gap - accW else nameX + nameP.width + gap
        }
        layout(constraints.maxWidth, h) {
            nameP.place(nameX, (h - nameP.height) / 2)
            if (accW > 0) acc.place(accX.coerceAtLeast(0), (h - acc.height) / 2)
            // pinned pill on the edge OPPOSITE the cluster (far right in RTL)
            if (pill != null && pillW > 0) {
                val pillX = if (rtl) constraints.maxWidth - pillW else 0
                pill.place(pillX, (h - pill.height) / 2)
            }
        }
    }
}

@Composable
internal fun ProfileSectionTitle(title: String) {
    Text(title, fontSize = 13.sp, color = ProfileBrand, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp))
}

@Composable
internal fun ProfileCard(content: @Composable () -> Unit) {
    Surface(shape = RoundedCornerShape(18.dp), color = MaterialTheme.colorScheme.surface, shadowElevation = 1.dp, modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp)) {
        Column { content() }
    }
}

@Composable
private fun ProfileRowDivider() {
    Box(Modifier.padding(start = 62.dp, end = 14.dp).height(1.dp).fillMaxWidth().background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.07f)))
}

@Composable
private fun ProfileRow(
    icon: ImageVector,
    tint: Color,
    title: String,
    value: String? = null,
    danger: Boolean = false,
    last: Boolean = false,
    showChevron: Boolean = true,
    locked: Boolean = false,
    onClick: () -> Unit,
) {
    // 4ay (Younis): locked rows are read-only and show a small black lock instead of a chevron.
    Row(Modifier.fillMaxWidth().then(if (locked) Modifier else Modifier.clickable(onClick = onClick)).padding(horizontal = 14.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(36.dp).clip(CircleShape).background(tint.copy(alpha = 0.12f)), contentAlignment = Alignment.Center) {
            Icon(icon, null, tint = tint, modifier = Modifier.size(20.dp))
        }
        Spacer(Modifier.width(12.dp))
        Text(title, fontSize = 15.sp, color = if (danger) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface)
        Spacer(Modifier.weight(1f))
        if (!value.isNullOrBlank()) Text(value, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        if (locked) Icon(Icons.Filled.Lock, null, tint = Color.Black, modifier = Modifier.size(14.dp))
        else if (!danger && showChevron) Icon(Icons.Filled.KeyboardArrowLeft, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(20.dp))
    }
    if (!last) ProfileRowDivider()
}

/** 4aw: زملائي management — incoming requests (accept/decline), outgoing (cancel), colleagues (remove). */
@Composable
private fun ColleaguesScreen(
    token: suspend () -> String?,
    onBack: () -> Unit,
    onChanged: () -> Unit,
    onOpenProfile: (String, String, String?) -> Unit = { _, _, _ -> },
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var reload by remember { mutableStateOf(0) }
    var pending by remember { mutableStateOf<List<Colleague>?>(null) }
    var accepted by remember { mutableStateOf<List<Colleague>?>(null) }
    var busyId by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(reload) {
        val t = token() ?: return@LaunchedEffect
        withContext(Dispatchers.IO) {
            runCatching { ContentApi.myColleagues(t, "pending") }.onSuccess { pending = it }
            runCatching { ContentApi.myColleagues(t, "accepted") }.onSuccess { accepted = it }
        }
    }

    fun act(c: Colleague, block: suspend (String) -> Unit) {
        scope.launch {
            busyId = c.connectionId
            val t = token()
            val result = if (t == null) null else withContext(Dispatchers.IO) { runCatching { block(t) } }
            busyId = null
            result?.onSuccess { reload++; onChanged() }
                ?.onFailure { Toast.makeText(context, describeError(it as? Exception ?: Exception()), Toast.LENGTH_LONG).show() }
        }
    }

    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Row(
            Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.background).padding(start = 26.dp, end = 16.dp, top = 6.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // 4ax: same back button style as تفاصيل الوظيفة (circle + chevron).
            Box(Modifier.absoluteOffset(x = 5.75.dp)) {
                HeaderCircleButton(onBack) {
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(28.dp))
                }
            }
            Spacer(Modifier.width(24.dp))
            Text(Ps.colleagues, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        }
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
            val pend = pending
            val acc = accepted
            if (pend == null || acc == null) {
                Text("...", color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(20.dp))
            } else {
                val incoming = pend.filter { it.direction == "incoming" }
                val outgoing = pend.filter { it.direction == "outgoing" }
                if (incoming.isNotEmpty()) {
                    ProfileSectionTitle(Ps.incomingReqs)
                    ProfileCard {
                        incoming.forEachIndexed { i, c ->
                            ColleagueRow(c, busyId == c.connectionId, onOpenProfile = onOpenProfile, last = i == incoming.size - 1) {
                                Row {
                                    TextButton(onClick = { act(c) { t -> ContentApi.respondConnection(t, c.connectionId, true) } }) { Text(Ps.accept, color = ProfileBrand) }
                                    TextButton(onClick = { act(c) { t -> ContentApi.respondConnection(t, c.connectionId, false) } }) { Text(Ps.decline, color = MaterialTheme.colorScheme.error) }
                                }
                            }
                        }
                    }
                }
                if (outgoing.isNotEmpty()) {
                    ProfileSectionTitle(Ps.outgoingReqs)
                    ProfileCard {
                        outgoing.forEachIndexed { i, c ->
                            ColleagueRow(c, busyId == c.connectionId, onOpenProfile = onOpenProfile, last = i == outgoing.size - 1) {
                                TextButton(onClick = { act(c) { t -> ContentApi.removeConnection(t, c.connectionId) } }) { Text(Ps.cancelReq, color = MaterialTheme.colorScheme.error) }
                            }
                        }
                    }
                }
                ProfileSectionTitle(Ps.colleagues)
                ProfileCard {
                    if (acc.isEmpty()) {
                        Text(Ps.noColleagues, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(16.dp))
                    } else {
                        acc.forEachIndexed { i, c ->
                            ColleagueRow(c, busyId == c.connectionId, onOpenProfile = onOpenProfile, last = i == acc.size - 1) {
                                TextButton(onClick = { act(c) { t -> ContentApi.removeConnection(t, c.connectionId) } }) { Text(Ps.remove, color = MaterialTheme.colorScheme.error) }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(20.dp))
            }
        }
    }
}

@Composable
private fun ColleagueRow(c: Colleague, busy: Boolean, last: Boolean, onOpenProfile: (String, String, String?) -> Unit = { _, _, _ -> }, actions: @Composable () -> Unit) {
    Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
        // 4az (Younis): tapping a colleague's avatar or name opens their public profile.
        Box(Modifier.size(42.dp).clip(CircleShape).background(ProfileBrand.copy(alpha = 0.12f)).clickable { onOpenProfile(c.odUserId, c.fullName, c.avatarUrl) }, contentAlignment = Alignment.Center) {
            if (c.avatarUrl != null) AsyncImage(model = c.avatarUrl, contentDescription = null, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
            else Text((c.fullName.firstOrNull() ?: '؟').toString(), fontSize = 17.sp, color = ProfileBrand, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f).clickable { onOpenProfile(c.odUserId, c.fullName, c.avatarUrl) }) {
            Text(c.fullName.ifBlank { "—" }, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            if (!c.profession.isNullOrBlank()) Text(c.profession, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        if (busy) Text("...", color = MaterialTheme.colorScheme.onSurfaceVariant) else actions()
    }
    if (!last) ProfileRowDivider()
}
