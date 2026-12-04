package iq.shaghl.shaghl.dev

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Construction
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MailOutline
import androidx.compose.material.icons.filled.Notifications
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import iq.shaghl.core.ui.SHIMMER_CONTENT_FADE_IN_MS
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
private object Ps {
    const val statsApplications = "طلب تقديم"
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
}

private val ProfileBrand = Color(0xFF0880BF)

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
    modifier: Modifier = Modifier,
) {
    val haptics = rememberShaghlHaptics()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var confirmSignOut by remember { mutableStateOf(false) }
    var showLanguageDialog by remember { mutableStateOf(false) }
    var profile by remember(visitKey) { mutableStateOf<MyProfile?>(null) }
    var stats by remember(visitKey) { mutableStateOf(MyStats()) }
    var workEntries by remember(visitKey) { mutableStateOf<List<WorkEntry>>(emptyList()) }
    var colleagues by remember(visitKey) { mutableStateOf<List<Colleague>>(emptyList()) }
    var showAddWork by remember { mutableStateOf(false) }
    var editingField by remember { mutableStateOf<String?>(null) } // "name" | "bio" | "profession" | "city"

    fun soon() {
        haptics.lightTap()
        Toast.makeText(context, Ps.soon, Toast.LENGTH_SHORT).show()
    }

    LaunchedEffect(visitKey) {
        val t = token() ?: return@LaunchedEffect
        withContext(Dispatchers.IO) {
            runCatching { ContentApi.myProfile(t, userId) }.onSuccess { profile = it }
            runCatching { ContentApi.myStats(t, userId) }.onSuccess { stats = it }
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
                OutlinedTextField(value = draft, onValueChange = { draft = it }, singleLine = field != "bio")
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

    if (showAddWork) {
        var wTitle by remember { mutableStateOf("") }
        var wCompany by remember { mutableStateOf("") }
        var wCity by remember { mutableStateOf("") }
        var wFrom by remember { mutableStateOf("") }
        var wTo by remember { mutableStateOf("") }
        var wCurrent by remember { mutableStateOf(true) }
        var wError by remember { mutableStateOf<String?>(null) }
        AlertDialog(
            onDismissRequest = { showAddWork = false },
            title = { Text(Ps.addWork, style = MaterialTheme.typography.titleMedium) },
            text = {
                Column {
                    OutlinedTextField(value = wTitle, onValueChange = { wTitle = it }, label = { Text(Ps.workTitle) }, singleLine = true)
                    Spacer(Modifier.height(6.dp))
                    OutlinedTextField(value = wCompany, onValueChange = { wCompany = it }, label = { Text(Ps.workCompany) }, singleLine = true)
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
                            scope.launch {
                                val t = token() ?: return@launch
                                withContext(Dispatchers.IO) {
                                    runCatching {
                                        ContentApi.addWorkExperience(t, userId, wTitle.trim(), wCompany.trim().ifBlank { null }, wCity.trim().ifBlank { null }, from, to, wCurrent)
                                    }.onSuccess {
                                        runCatching { ContentApi.myWorkExperience(t, userId) }.onSuccess { workEntries = it }
                                    }.onFailure {
                                        Toast.makeText(context, describeError(it as? Exception ?: Exception()), Toast.LENGTH_LONG).show()
                                    }
                                }
                            }
                        }
                    }
                }) { Text(Ps.save, style = MaterialTheme.typography.bodyMedium) }
            },
            dismissButton = {
                TextButton(onClick = { showAddWork = false }) { Text(strings.cancelLabel, style = MaterialTheme.typography.bodyMedium) }
            },
        )
    }

    var loading by remember(visitKey) { mutableStateOf(!ShimmerSkip.active) }
    LaunchedEffect(visitKey) {
        delay(SHIMMER_SWEEP_MS.toLong())
        loading = false
    }

    // Completeness: name, profession, city, bio, avatar, one work entry = 6 parts.
    val p = profile
    val filledParts = listOf(
        !p?.fullName.isNullOrBlank(),
        !p?.profession.isNullOrBlank(),
        !p?.city.isNullOrBlank(),
        !p?.bio.isNullOrBlank(),
        !p?.avatarUrl.isNullOrBlank(),
        workEntries.isNotEmpty(),
    ).count { it }
    val completeness = filledParts / 6f

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF2F2F7)),
    ) {
        Crossfade(
            targetState = loading,
            animationSpec = tween(durationMillis = SHIMMER_CONTENT_FADE_IN_MS),
            label = "tab-cover",
        ) { isLoading ->
            if (isLoading) {
                Box { ShimmerProfileCover(runKey = visitKey) }
            } else {
        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
        ) {
        // Header: blue gradient, avatar + verified badge, name, profession, city.
        Box {
            Column(
                Modifier.fillMaxWidth().background(Brush.verticalGradient(listOf(Color(0xFF2FA4D9), ProfileBrand))).padding(top = 26.dp, bottom = 52.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box {
                    Box(Modifier.size(92.dp).clip(CircleShape).background(Color.White), contentAlignment = Alignment.Center) {
                        Box(Modifier.size(84.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.25f)), contentAlignment = Alignment.Center) {
                            Text((p?.fullName?.firstOrNull() ?: '؟').toString(), fontSize = 34.sp, color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                    Icon(Icons.Filled.CheckCircle, null, tint = Color(0xFF4ADE80), modifier = Modifier.align(Alignment.BottomEnd).offset(x = 2.dp, y = 2.dp).size(26.dp).background(Color.White, CircleShape))
                }
                Spacer(Modifier.height(10.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(p?.fullName?.ifBlank { "—" } ?: "…", fontSize = 21.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    Spacer(Modifier.width(6.dp))
                    Icon(
                        Icons.Filled.Edit, null, tint = Color.White.copy(alpha = 0.85f),
                        modifier = Modifier.size(16.dp).clickable { editingField = "name" },
                    )
                }
                Text(p?.profession ?: "", fontSize = 15.sp, color = Color.White.copy(alpha = 0.92f))
                Spacer(Modifier.height(2.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.LocationOn, null, tint = Color.White.copy(alpha = 0.8f), modifier = Modifier.size(14.dp))
                    Text(p?.city ?: "", fontSize = 13.sp, color = Color.White.copy(alpha = 0.8f))
                }
            }
            // Stats card overlapping the header.
            Surface(
                shape = RoundedCornerShape(18.dp), color = Color.White, shadowElevation = 2.dp,
                modifier = Modifier.fillMaxWidth().align(Alignment.BottomCenter).padding(horizontal = 14.dp).offset(y = 26.dp),
            ) {
                Row(Modifier.fillMaxWidth().padding(vertical = 14.dp)) {
                    listOf(
                        stats.applications.toString() to Ps.statsApplications,
                        stats.posts.toString() to Ps.statsPosts,
                        stats.jobsPosted.toString() to Ps.statsJobs,
                    ).forEachIndexed { i, (n, l) ->
                        Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(n, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = ProfileBrand)
                            Text(l, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        if (i < 2) Box(Modifier.width(1.dp).height(34.dp).background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)))
                    }
                }
            }
        }
        Spacer(Modifier.height(40.dp))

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
            ProfileRow(Icons.Filled.Edit, ProfileBrand, Ps.bio, p?.bio ?: Ps.bioEmpty) { editingField = "bio" }
            ProfileRow(Icons.Filled.Construction, Color(0xFF8B5CF6), Ps.profession, p?.profession ?: "") { editingField = "profession" }
            ProfileRow(Icons.Filled.LocationOn, Color(0xFF22A06B), Ps.city, p?.city ?: "", last = true) { editingField = "city" }
        }

        ProfileSectionTitle(Ps.myWork)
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

        ProfileSectionTitle(Ps.colleagues)
        ProfileCard {
            Row(
                Modifier.fillMaxWidth().clickable { soon() }.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (colleagues.isEmpty()) {
                    Box(Modifier.size(38.dp).clip(CircleShape).background(ProfileBrand.copy(alpha = 0.12f)), contentAlignment = Alignment.Center) {
                        Icon(ShaghlIcons.PersonAdd, null, tint = ProfileBrand, modifier = Modifier.size(20.dp))
                    }
                } else {
                    val palette = listOf(Color(0xFF8B5CF6), Color(0xFF22A06B), Color(0xFFF59E0B), Color(0xFF14B8A6))
                    Row {
                        colleagues.take(4).forEachIndexed { i, c ->
                            Box(Modifier.offset(x = (i * 8).dp).size(38.dp).clip(CircleShape).background(palette[i % palette.size]), contentAlignment = Alignment.Center) {
                                Text((c.fullName.firstOrNull() ?: '؟').toString(), fontSize = 15.sp, color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    Text("${colleagues.size} ${Ps.colleaguesCount}", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    Text(Ps.colleaguesDesc, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Icon(Icons.Filled.KeyboardArrowLeft, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(20.dp))
            }
        }

        ProfileSectionTitle(Ps.activity)
        ProfileCard {
            ProfileRow(Icons.Filled.List, Color(0xFFF59E0B), Ps.myPosts, stats.posts.toString()) { }
            ProfileRow(Icons.Filled.Send, ProfileBrand, Ps.myApplications, stats.applications.toString()) { }
            ProfileRow(ShaghlIcons.Jobs, Color(0xFF14B8A6), Ps.myJobs, stats.jobsPosted.toString(), last = true) { }
        }

        ProfileSectionTitle(Ps.settings)
        ProfileCard {
            Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(36.dp).clip(CircleShape).background(Color(0xFF6B7280).copy(alpha = 0.12f)), contentAlignment = Alignment.Center) {
                    Icon(Icons.Filled.Settings, null, tint = Color(0xFF6B7280), modifier = Modifier.size(20.dp))
                }
                Spacer(Modifier.width(12.dp))
                Text(strings.darkModeLabel, fontSize = 15.sp)
                Spacer(Modifier.weight(1f))
                Switch(
                    checked = darkMode,
                    onCheckedChange = {
                        haptics.lightTap()
                        onDarkModeChange(it)
                    },
                    colors = SwitchDefaults.colors(checkedTrackColor = MaterialTheme.colorScheme.primary),
                )
            }
            ProfileRowDivider()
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
            text = strings.aboutVersion,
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

@Composable
private fun ProfileSectionTitle(title: String) {
    Text(title, fontSize = 13.sp, color = ProfileBrand, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp))
}

@Composable
private fun ProfileCard(content: @Composable () -> Unit) {
    Surface(shape = RoundedCornerShape(18.dp), color = Color.White, shadowElevation = 1.dp, modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp)) {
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
    onClick: () -> Unit,
) {
    Row(Modifier.fillMaxWidth().clickable(onClick = onClick).padding(horizontal = 14.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(36.dp).clip(CircleShape).background(tint.copy(alpha = 0.12f)), contentAlignment = Alignment.Center) {
            Icon(icon, null, tint = tint, modifier = Modifier.size(20.dp))
        }
        Spacer(Modifier.width(12.dp))
        Text(title, fontSize = 15.sp, color = if (danger) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface)
        Spacer(Modifier.weight(1f))
        if (!value.isNullOrBlank()) Text(value, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        if (!danger) Icon(Icons.Filled.KeyboardArrowLeft, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(20.dp))
    }
    if (!last) ProfileRowDivider()
}
