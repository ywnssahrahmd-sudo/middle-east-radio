package iq.shaghl.shaghl.dev

import androidx.compose.material.icons.filled.*
import androidx.compose.animation.Crossfade
import androidx.compose.ui.unit.sp
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import iq.shaghl.shaghl.dev.R
import iq.shaghl.core.ui.SHIMMER_CONTENT_FADE_IN_MS
import iq.shaghl.core.ui.SHIMMER_SWEEP_MS
import iq.shaghl.core.ui.ShaghlEmptyState
import iq.shaghl.core.ui.ShaghlErrorState
import iq.shaghl.core.ui.ShaghlIcons
import iq.shaghl.core.ui.ShaghlLanguage
import iq.shaghl.core.ui.ShaghlTonalButton
import iq.shaghl.core.ui.ShimmerListCover
import iq.shaghl.shaghl.dev.data.Job
import kotlin.math.abs
import kotlinx.coroutines.delay

/** Colored company-initial avatars, per the user's approved design mock. */
internal val CompanyAvatarColors = listOf(
    Color(0xFF0880BF), // blue
    Color(0xFF22A06B), // green
    Color(0xFF8B5CF6), // purple
    Color(0xFFF59E0B), // orange
    Color(0xFF14B8A6), // teal
)

internal fun companyAvatarColor(companyName: String?): Color {
    val key = companyName ?: ""
    return CompanyAvatarColors[abs(key.hashCode()) % CompanyAvatarColors.size]
}

@Composable
internal fun CompanyAvatar(companyName: String?, size: androidx.compose.ui.unit.Dp = 52.dp) {
    Box(
        modifier = Modifier.size(size).clip(RoundedCornerShape(size / 3)).background(companyAvatarColor(companyName)),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = companyName?.firstOrNull()?.toString() ?: "ش",
            style = MaterialTheme.typography.titleLarge,
            color = Color.White,
        )
    }
}

internal data class JobCategory(val photo: Int, val icon: androidx.compose.ui.graphics.vector.ImageVector, val color: Color, val words: List<String>)

/** Arabic spelling variants folded together so "أسنان"/"اسنان", "صيدلة"/"صيدله" both match. */
private fun normTitle(s: String): String = s.lowercase()
    .replace('أ', 'ا').replace('إ', 'ا').replace('آ', 'ا').replace('ى', 'ي').replace('ة', 'ه')
    .replace("ـ", "")

private val kwWordSep = Regex("\\s+")
private val kwEdgePunct = Regex("^[^\\p{L}]+|[^\\p{L}]+$")

/** Drops the Arabic definite article so "الطبيب" still matches "طبيب". */
private fun kwStripArticle(w: String): String {
    if (w.startsWith("وال") && w.length > 4) return w.substring(1)
    if (w.startsWith("ال") && w.length > 3) return w.substring(2)
    return w
}

/** Word-aware keyword match (replaces raw substring): a single-word keyword must start at a word
 *  start (after dropping ال) and may run into the word's suffix (صيدلي، مبرمجة، صيانة); a keyword
 *  ending in a space ("lab ") requires the exact word; a multi-word keyword matches as a phrase
 *  starting at a word start. Fixes "طبي" firing inside "تطبيقات". */
internal fun keywordMatches(titleNorm: String, kwNorm: String): Boolean {
    val tokens = titleNorm.split(kwWordSep).filter { it.isNotEmpty() }
        .map { kwStripArticle(it.replace(kwEdgePunct, "")) }
    val kw = kwNorm.trim()
    if (kw.isEmpty()) return false
    if (' ' !in kw) {
        if (kwNorm.endsWith(" ")) return tokens.any { it == kw }
        val k = kwStripArticle(kw)
        return tokens.any { k.isNotEmpty() && it.startsWith(k) }
    }
    val phrase = kw.split(kwWordSep).filter { it.isNotEmpty() }.joinToString(" ") { kwStripArticle(it) }
    val text = tokens.joinToString(" ")
    var i = text.indexOf(phrase)
    while (i >= 0) {
        if (i == 0 || text[i - 1] == ' ') return true
        i = text.indexOf(phrase, i + 1)
    }
    return false
}

/** The first matching category, or null. Ordered: specific trades before generic ones,
 *  catch-all "عامل/worker" last. */
internal fun categoryForTitle(title: String): JobCategory? {
    val t = normTitle(title)
    return JobCategories.firstOrNull { c -> c.words.any { keywordMatches(t, it) } }
}

/** Ordered: the first category whose keyword is in the title wins, so specific trades come before
 *  generic ones and the catch-all "عامل/worker" is last. Keywords are ar / ckb / en. */
private val JobCategories: List<JobCategory> by lazy {
    fun c(photo: Int, icon: androidx.compose.ui.graphics.vector.ImageVector, color: Long, vararg w: String) =
        JobCategory(photo, icon, Color(color), w.map { normTitle(it) })
    listOf(
        c(R.drawable.cat_01, Icons.Filled.ContentCut, 0xFFD6336C, "حلاق", "كوافير", "صالون", "تجميل", "مكياج", "barber", "hair", "salon", "beauty", "makeup", "سەرتاش", "ئارایش"),
        c(R.drawable.cat_02, Icons.Filled.Medication, 0xFF0CA678, "صيدل", "pharm", "دەرمانساز"),
        c(R.drawable.cat_03, Icons.Filled.Science, 0xFF7048E8, "مختبر", "تحليل", "lab ", "laborator", "تاقیگە"),
        c(R.drawable.cat_04, Icons.Filled.MedicalServices, 0xFF1C7ED6, "اسنان", "dent", "ددان"),
        c(R.drawable.cat_05, Icons.Filled.Healing, 0xFFE8590C, "ممرض", "تمريض", "nurse", "پەرستار"),
        c(R.drawable.cat_n14, Icons.Filled.Healing, 0xFFB5651D, "بيطر", "veterin"),
        c(R.drawable.cat_n12, Icons.Filled.Healing, 0xFF2F9E8F, "علاج طبيعي", "فيزيو", "physio"),
        c(R.drawable.cat_n13, Icons.Filled.MedicalServices, 0xFF495057, "فني اشعه", "فني أشعة", "اشعه", "radiolog", "x-ray", "سونار"),
        c(R.drawable.cat_n11, Icons.Filled.LocalHospital, 0xFFD6336C, "مسعف", "اسعاف", "paramedic", "ambulance"),
        c(R.drawable.cat_06, Icons.Filled.LocalHospital, 0xFFE5484D, "طبيب", "دكتور", "طبي", "مسعف", "doctor", "medical", "paramedic", "پزیشک"),
        c(R.drawable.cat_n03, Icons.Filled.School, 0xFF9C36B5, "مدرس خصوصي", "دروس خصوصيه", "private tutor", "home tutor"),
        c(R.drawable.cat_n02, Icons.Filled.School, 0xFF6741D9, "تدريسي", "استاذ جامعي", "اكاديمي", "محاضر", "جامعي", "lecturer", "professor", "university"),
        c(R.drawable.cat_n04, Icons.Filled.School, 0xFF2B8A3E, "مدرب", "كوتش", "trainer", "coach", "gym", "fitness"),
        c(R.drawable.cat_n05, Icons.Filled.School, 0xFFE8590C, "روضه", "حضانه", "مربيه", "kindergarten", "nanny", "nursery"),
        c(R.drawable.cat_07, Icons.Filled.School, 0xFFAE3EC9, "معلم", "مدرس", "teacher", "tutor", "ماموستا", "instructor"),
        c(R.drawable.cat_08, Icons.Filled.Security, 0xFF3D4A5C, "حارس", "امن", "security", "guard", "پاسەوان"),
        c(R.drawable.cat_n16, Icons.Filled.SupportAgent, 0xFF0B7285, "سكرتير", "استقبال", "reception", "secretary"),
        c(R.drawable.cat_09, Icons.Filled.SupportAgent, 0xFF14A3A3, "خدمه عملاء", "كول", "استقبال", "call center", "support", "reception", "customer"),
        c(R.drawable.cat_n23, Icons.Filled.Code, 0xFF1971C2, "فني حاسوب", "فني كمبيوتر", "صيانه حاسوب", "صيانه كمبيوتر", "شبكات", "network", "it support", "help desk", "computer technician", "computer repair"),
        c(R.drawable.cat_n29, Icons.Filled.Construction, 0xFF364FC7, "مهندس مدني", "مهندس معماري", "معماري", "civil engineer", "architect"),
        c(R.drawable.cat_n39, Icons.Filled.Construction, 0xFF5C7CFA, "مساح", "مساحه", "رسام هندسي", "survey", "draftsman", "autocad"),
        c(R.drawable.cat_10, Icons.Filled.Code, 0xFF4C6EF5, "مبرمج", "برمج", "مطور", "مهندس", "تقني", "developer", "programmer", "engineer", "software"),
        c(R.drawable.cat_n25, Icons.Filled.CameraAlt, 0xFF7048E8, "مونتير", "مونتاج", "video edit", "editor"),
        c(R.drawable.cat_11, Icons.Filled.CameraAlt, 0xFF9C36B5, "مصمم", "تصميم", "مونتاج", "مصور", "تصوير", "design", "photograph", "video", "editor", "دیزاین"),
        c(R.drawable.cat_n21, Icons.Filled.Calculate, 0xFF0C8599, "مترجم", "ترجم", "translat", "interpreter"),
        c(R.drawable.cat_n27, Icons.Filled.Calculate, 0xFF5F3DC4, "كاتب", "محتوى", "content writer", "copywriter", "writer"),
        c(R.drawable.cat_n28, Icons.Filled.CameraAlt, 0xFFC2255C, "مقدم برامج", "مذيع", "اعلام", "presenter", "broadcast", "anchor"),
        c(R.drawable.cat_n26, Icons.Filled.ShoppingCart, 0xFF1C7ED6, "تسويق رقمي", "سوشيال", "social media", "digital marketing", "marketing", "تسويق"),
        c(R.drawable.cat_n18, Icons.Filled.Calculate, 0xFF3B5BDB, "موارد بشريه", "شؤون الموظفين", "human resources", "recruit", "توظيف"),
        c(R.drawable.cat_n19, Icons.Filled.Security, 0xFF343A40, "محامي", "قانون", "lawyer", "attorney", "legal"),
        c(R.drawable.cat_n20, Icons.Filled.Calculate, 0xFF2B8A3E, "بنك", "مصرف", "صرافه", "bank", "teller", "exchange"),
        c(R.drawable.cat_12, Icons.Filled.Calculate, 0xFF0880BF, "محاسب", "اداري", "سكرتير", "موظف", "accountant", "admin", "office", "secretary", "clerk"),
        c(R.drawable.cat_n46, Icons.Filled.ShoppingCart, 0xFF1E9E62, "مندوب مبيعات", "مندوب تسويق", "مندوب شركه", "sales rep", "sales representative", "medical rep"),
        c(R.drawable.cat_n43, Icons.Filled.LocalShipping, 0xFF495057, "سائق شاحنه", "شاحنه", "لوري", "تريلا", "truck", "lorry"),
        c(R.drawable.cat_n44, Icons.Filled.LocalShipping, 0xFFF59F00, "تكسي", "اجره", "سائق باص", "سواق باص", "taxi", "bus driver"),
        c(R.drawable.cat_13, Icons.Filled.LocalShipping, 0xFFE5732B, "سائق", "توصيل", "دلفري", "مندوب", "driver", "delivery", "courier", "شوفێر", "سواق"),
        c(R.drawable.cat_14, Icons.Filled.AcUnit, 0xFF1098AD, "تكييف", "تبريد", "مكيف", "hvac"),
        c(R.drawable.cat_n38, Icons.Filled.ElectricalServices, 0xFFF08C00, "طاقه شمسيه", "شمسي", "solar", "مصعد", "elevator", "lift"),
        c(R.drawable.cat_n42, Icons.Filled.CarRepair, 0xFF1098AD, "سمكر", "فني سيارات", "كهربائي سيارات", "غسيل سيار", "car wash", "auto body"),
        c(R.drawable.cat_15, Icons.Filled.ElectricalServices, 0xFFF59F00, "كهرب", "electric", "کارەبا"),
        c(R.drawable.cat_16, Icons.Filled.Plumbing, 0xFF1971C2, "سباك", "plumb", "صحيات"),
        c(R.drawable.cat_17, Icons.Filled.Carpenter, 0xFF8D5524, "نجار", "carpent", "wood", "دارتاش"),
        c(R.drawable.cat_n36, Icons.Filled.Construction, 0xFFE8590C, "مقاول", "مشرف موقع", "contractor", "site supervisor", "foreman"),
        c(R.drawable.cat_n37, Icons.Filled.FormatPaint, 0xFFA9752A, "عامل بناء", "بنائ", "mason", "bricklayer"),
        c(R.drawable.cat_18, Icons.Filled.FormatPaint, 0xFFF76707, "مبلط", "بلاط", "سيراميك", "صباغ", "دهان", "جص", "بناء", "عمار", "tile", "paint", "plaster", "builder", "بیناکار"),
        c(R.drawable.cat_19, Icons.Filled.Construction, 0xFF6C5CE7, "حداد", "لحام", "المنيوم", "welder", "smith", "construction"),
        c(R.drawable.cat_20, Icons.Filled.CarRepair, 0xFF495057, "ميكانيك", "تصليح", "كراج", "غسيل سيار", "mechanic", "garage", "car wash"),
        c(R.drawable.cat_21, Icons.Filled.Checkroom, 0xFFC2255C, "خياط", "ملابس", "tailor", "clothes", "دورمان"),
        c(R.drawable.cat_22, Icons.Filled.BakeryDining, 0xFFD9822B, "مخبز", "خباز", "حلويات", "صمون", "baker", "pastry"),
        c(R.drawable.cat_n50, Icons.Filled.Restaurant, 0xFF8D5524, "نادل", "كافيه", "كوفي", "كافتريا", "جرسون", "barista", "waiter", "waitress", "cafe", "coffee", "قهوه"),
        c(R.drawable.cat_n52, Icons.Filled.Restaurant, 0xFFC92A2A, "جزار", "قصاب", "لحوم", "butcher", "meat"),
        c(R.drawable.cat_23, Icons.Filled.Restaurant, 0xFFB97A0F, "طباخ", "طبخ", "مطعم", "شيف", "كافيه", "كوفي", "نادل", "cook", "chef", "restaurant", "cafe", "waiter", "چێشتلێنەر"),
        c(R.drawable.cat_n56, Icons.Filled.CleaningServices, 0xFF2F9E8F, "عامله منزل", "خادمه", "رعايه مسنين", "رعايه", "مسنين", "caregiver", "maid", "housekeeper", "elderly care"),
        c(R.drawable.cat_24, Icons.Filled.CleaningServices, 0xFF2B8A3E, "تنظيف", "نظافه", "عامله", "cleaner", "housekeep", "پاکژکردنەوە"),
        c(R.drawable.cat_n59, Icons.Filled.Agriculture, 0xFF74B816, "مواشي", "دواجن", "مربي", "ماشيه", "اغنام", "livestock", "poultry", "dairy", "cattle"),
        c(R.drawable.cat_25, Icons.Filled.Agriculture, 0xFF5C940D, "زراع", "مزارع", "مزرعه", "فلاح", "رعي", "agri", "farm"),
        c(R.drawable.cat_26, Icons.Filled.Inventory2, 0xFF846358, "مخزن", "عتال", "تحميل", "مستودع", "warehouse", "loader", "storekeeper"),
        c(R.drawable.cat_n47, Icons.Filled.ShoppingCart, 0xFF2B8A3E, "بائع", "ماركت", "سوبرماركت", "محل", "shop assistant", "grocery", "supermarket", "seller"),
        c(R.drawable.cat_27, Icons.Filled.ShoppingCart, 0xFF1E9E62, "كاشير", "بائع", "مبيع", "محل", "ماركت", "تسويق", "cashier", "sales", "seller", "shop", "market", "فرۆش"),
        c(R.drawable.cat_n60, Icons.Filled.Build, 0xFF495057, "عامل مصنع", "مصنع", "معمل", "factory", "production line"),
        c(R.drawable.cat_n62, Icons.Filled.Inventory2, 0xFF0B7285, "فندق", "فنادق", "سياحه", "سياحي", "مرشد", "hotel", "tourism", "concierge", "resort"),
        c(R.drawable.cat_28, Icons.Filled.Build, 0xFF6C5CE7, "فني", "صيانه", "ميكانيك", "technician", "handyman", "عامل", "worker", "کرێکار"),
    )
}

/** The job's square: a category icon picked from keywords in the title (ar/ckb/en); the first
 *  letter on the company color when nothing matches. Offline, no backend. */
@Composable
internal fun JobSquare(job: Job, size: androidx.compose.ui.unit.Dp = 52.dp) {
    val cat = remember(job.title) { categoryForTitle(job.title) }
    if (cat == null) {
        CompanyAvatar(job.companyName ?: job.title, size)
    } else {
        // The category photo (offline, bundled WebP) replaces the old colored icon square.
        androidx.compose.foundation.Image(
            painter = androidx.compose.ui.res.painterResource(cat.photo),
            contentDescription = null,
            contentScale = androidx.compose.ui.layout.ContentScale.Crop,
            modifier = Modifier.size(size).clip(RoundedCornerShape(size / 3)),
        )
    }
}

/** Salary for display: digits-only values get the currency suffix; old free text shows as is. */
internal fun salaryShown(raw: String?, strings: DemoStrings): String? {
    val t = raw?.trim().orEmpty()
    if (t.isEmpty()) return null
    return if (t.all { it.isDigit() }) "$t ${strings.currencyIqd}" else t
}

/** Poster account name, medium size, shown above the job title (no photo). */
@Composable
internal fun PosterName(name: String?) {
    if (name.isNullOrBlank()) return
    // 4b: label "اسم الناشر:" + the name in a small rounded rectangle (not a pill).
    // 4c: the rectangle wraps the name text only; no fixed or minimum width.
    Row(modifier = Modifier.padding(bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(
            "اسم الناشر:",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.width(6.dp))
        Surface(
            shape = RoundedCornerShape(8.dp),
            color = Color(0xFFE8F4FB),
        ) {
            Text(
                name,
                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 16.sp, lineHeight = 20.sp),
                color = MaterialTheme.colorScheme.primary,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 0.dp),
            )
        }
    }
}

/** Poster (account that published the job): round photo (initial if none) + name. */
@Composable
internal fun PosterRow(name: String?, avatarUrl: String?, size: androidx.compose.ui.unit.Dp = 24.dp) {
    if (name.isNullOrBlank()) return
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier.size(size).clip(androidx.compose.foundation.shape.CircleShape)
                .background(companyAvatarColor(name)),
            contentAlignment = Alignment.Center,
        ) {
            if (!avatarUrl.isNullOrBlank()) {
                coil.compose.AsyncImage(
                    avatarUrl, null, Modifier.fillMaxSize(),
                    contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                )
            } else {
                Text(name.first().toString(), style = MaterialTheme.typography.labelMedium, color = Color.White)
            }
        }
        Spacer(Modifier.width(8.dp))
        Text(
            name,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

/** Job-type chip tinted by kind, per the mock (blue full-time, green remote, orange part-time). */
@Composable
internal fun JobTypeChip(strings: DemoStrings, jobType: String) {
    val (bg, fg) = when (jobType) {
        "remote" -> Color(0xFFE6F7EE) to Color(0xFF1E9E62)
        "part_time", "daily" -> Color(0xFFFDF1E0) to Color(0xFFB97A0F)
        "full_time" -> Color(0xFFE8F4FB) to Color(0xFF0880BF)
        else -> MaterialTheme.colorScheme.surfaceContainerHighest to MaterialTheme.colorScheme.onSurfaceVariant
    }
    Surface(shape = RoundedCornerShape(11.dp), color = bg) {
        Text(
            jobTypeLabel(strings, jobType),
            style = MaterialTheme.typography.labelMedium,
            color = fg,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
        )
    }
}

/** الوظائف — mock-aligned: white page, grey search pill, filter chips, avatar job cards. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JobsTabScreen(
    strings: DemoStrings,
    language: ShaghlLanguage,
    visitKey: Int,
    viewModel: ContentViewModel,
    token: suspend () -> String?,
    refreshToken: suspend () -> String?,
    onOpenDetails: (Job) -> Unit,
    accountType: String?,
    accountTypeError: String?,
    onRetryAccountType: () -> Unit,
    onPostJob: () -> Unit,
    viewerId: String = "",
    onEditJob: (Job) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    var minShimmer by remember(visitKey) { mutableStateOf(true) }
    LaunchedEffect(visitKey) {
        delay(SHIMMER_SWEEP_MS.toLong())
        minShimmer = false
    }
    LaunchedEffect(visitKey) { viewModel.loadJobs(token, refreshToken) }
    val state by viewModel.jobs.collectAsStateWithLifecycle()

    var query by remember { mutableStateOf("") }
    var typeFilter by remember { mutableStateOf<String?>(null) }
    var govFilter by remember { mutableStateOf<Int?>(null) }
    var areaFilter by remember { mutableStateOf<Int?>(null) }
    var myOnly by remember { mutableStateOf(false) }
    var areaOptions by remember { mutableStateOf<List<iq.shaghl.shaghl.dev.data.Area>>(emptyList()) }
    // Districts of the picked governorate (single-select row under the governorate row).
    androidx.compose.runtime.LaunchedEffect(govFilter) {
        val g = govFilter
        areaOptions = emptyList()
        if (g != null) viewModel.loadAreas(token, refreshToken, g).onSuccess { if (govFilter == g) areaOptions = it }
    }

    Box(modifier = modifier.fillMaxSize()) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
    ) {
        GradientHeader { HeaderTitle(strings.tabJobs, Modifier.weight(1f)) }
        Spacer(Modifier.height(GlassHeaderInset))
        val loading = minShimmer || (state.data == null && !state.error)
        Crossfade(
            targetState = loading,
            animationSpec = tween(durationMillis = SHIMMER_CONTENT_FADE_IN_MS),
            label = "jobs-cover",
        ) { isLoading ->
            when {
                isLoading -> ShimmerListCover(runKey = visitKey, containerColor = MaterialTheme.colorScheme.surface)
                state.error -> ShaghlErrorState(
                    message = strings.authErrorNetwork,
                    retryLabel = strings.retryLabel,
                    onRetry = { viewModel.loadJobs(token, refreshToken) },
                    detail = state.errorDetail,
                )
                state.data.isNullOrEmpty() -> JobsServerEmpty(
                    strings = strings,
                    canPost = accountType == "employer" || accountType == "company",
                    onPostJob = onPostJob,
                )
                else -> {
                    val all = state.data!!
                    val allGovs = remember { iq.shaghl.shaghl.dev.data.ContentApi.governorateOptions() }
                    fun govName(n: Triple<String, String, String>) = when (language) {
                        ShaghlLanguage.Arabic -> n.first
                        ShaghlLanguage.Kurdish -> n.second
                        ShaghlLanguage.English -> n.third
                    }
                    val filtered = all.filter { j ->
                        (typeFilter == null || j.jobType == typeFilter) &&
                            (govFilter == null || j.governorateId == govFilter) &&
                            (areaFilter == null || j.areaId == areaFilter) &&
                            (!myOnly || j.postedBy == viewerId) &&
                            (
                                query.isBlank() ||
                                    j.title.contains(query, ignoreCase = true) ||
                                    j.description.contains(query, ignoreCase = true) ||
                                    j.companyName?.contains(query, ignoreCase = true) == true
                                )
                    }
                    Column(modifier = Modifier.fillMaxSize()) {
                        // 4ai: spacing between the titles and the search bar.
                        Spacer(Modifier.height(10.dp))
                        OutlinedTextField(
                            value = query,
                            onValueChange = { query = it },
                            placeholder = { Text(strings.searchJobsHint) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                            keyboardActions = KeyboardActions(onSearch = {}),
                            trailingIcon = {
                                if (query.isNotEmpty()) {
                                androidx.compose.material3.IconButton(onClick = { query = "" }) {
                                    Icon(
                                        androidx.compose.material.icons.Icons.Filled.Close,
                                        contentDescription = strings.clearSearchLabel,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            } else {
                                Icon(ShaghlIcons.SearchPh, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        },
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                unfocusedContainerColor = MaterialTheme.colorScheme.background,
                                focusedContainerColor = MaterialTheme.colorScheme.background,
                                unfocusedBorderColor = Color.Transparent,
                                focusedBorderColor = Color.Transparent,
                            ),
                            modifier = Modifier.padding(horizontal = 16.dp).fillMaxWidth(0.9f).heightIn(min = 50.dp).align(Alignment.CenterHorizontally),
                        )
                        Spacer(Modifier.height(10.dp))
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            item {
                                SelectableChip(strings.filterAll, typeFilter == null) { typeFilter = null }
                            }
                            items(listOf("full_time", "part_time", "daily", "temporary", "internship", "remote")) { t ->
                                SelectableChip(jobTypeLabel(strings, t), typeFilter == t) {
                                    typeFilter = if (typeFilter == t) null else t
                                }
                            }
                        }
                        // Governorate row: all 19, single-select.
                        Spacer(Modifier.height(8.dp))
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            item {
                                SelectableChip(strings.filterAll, govFilter == null) {
                                    govFilter = null; areaFilter = null
                                }
                            }
                            items(allGovs) { (id, names) ->
                                SelectableChip(govName(names), govFilter == id) {
                                    val next = if (govFilter == id) null else id
                                    govFilter = next
                                    areaFilter = null // district list changes with the governorate
                                }
                            }
                        }
                        // District (qadha) row: shown under a picked governorate, from the areas table.
                        if (govFilter != null && areaOptions.isNotEmpty()) {
                            Spacer(Modifier.height(8.dp))
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 16.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                item {
                                    SelectableChip(strings.filterAll, areaFilter == null) { areaFilter = null }
                                }
                                items(areaOptions) { a ->
                                    SelectableChip(
                                        when (language) {
                                            ShaghlLanguage.Arabic -> a.nameAr
                                            ShaghlLanguage.Kurdish -> a.nameCkb ?: a.nameAr
                                            ShaghlLanguage.English -> a.nameEn ?: a.nameAr
                                        },
                                        areaFilter == a.id,
                                    ) { areaFilter = if (areaFilter == a.id) null else a.id }
                                }
                            }
                        }
                        // "My jobs": its own last row, only for accounts that have posted jobs.
                        if (viewerId.isNotEmpty() && all.any { it.postedBy == viewerId }) {
                            Spacer(Modifier.height(8.dp))
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 16.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                item { SelectableChip(strings.myJobsFilter, myOnly) { myOnly = !myOnly } }
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        if (filtered.isEmpty()) {
                            JobsEmptyFiltered(
                                strings = strings,
                                onBrowseAll = { query = ""; typeFilter = null; govFilter = null; areaFilter = null; myOnly = false },
                            )
                        } else {
                            Text(
                                "${filtered.size} " + if (filtered.size == 1) strings.jobsAvailableOne else strings.jobsAvailableMany,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 2.dp),
                            )
                            PullToRefreshBox(
                                isRefreshing = state.refreshing,
                                onRefresh = { viewModel.loadJobs(token, refreshToken, refreshOnly = true) },
                                modifier = Modifier.fillMaxSize(),
                            ) {
                                LazyColumn(
                                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    items(filtered, key = { it.id }) { job ->
                                        JobCard(
                                            job, strings, language,
                                            onClick = { onOpenDetails(job) },
                                            menu = {
                                                JobActionsMenu(job, strings, viewerId, viewModel, token, refreshToken, onEditJob)
                                            },
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
    // Post-a-job entry: employer and company accounts only (per the user's rule).
    val noJobsAtAll = state.data?.isEmpty() == true
    if ((accountType == "employer" || accountType == "company") && !noJobsAtAll) {
        ExtendedFloatingActionButton(
            onClick = onPostJob,
            shape = RoundedCornerShape(25.dp),
            modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp),
        ) {
            Icon(Icons.Filled.Add, contentDescription = null)
            Spacer(Modifier.width(6.dp))
            Text(strings.postJobEntry)
        }
    }
    // The account-type fetch failed: the entry can't be decided, so say why on screen
    // (the user screenshots the exact reason) with a retry.
    if (accountType == null && accountTypeError != null) {
        Surface(
            color = MaterialTheme.colorScheme.errorContainer,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.align(Alignment.BottomCenter).padding(16.dp).fillMaxWidth(),
        ) {
            Column(Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                Text(
                    strings.accountTypeLoadFailed,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onErrorContainer,
                )
                Text(
                    accountTypeError,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onErrorContainer,
                )
                Text(
                    strings.retryLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.clickable(onClick = onRetryAccountType).padding(vertical = 6.dp),
                )
            }
        }
    }
    }
}

/** No active jobs at all: centered briefcase, text, and (employer/company only) a post-first-job button. */
@Composable
internal fun JobsServerEmpty(strings: DemoStrings, canPost: Boolean, onPostJob: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(
            modifier = Modifier.size(86.dp).clip(CircleShape).background(Color(0xFFE8F4FB)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                ShaghlIcons.Jobs,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(40.dp),
            )
        }
        Spacer(Modifier.height(18.dp))
        Text(
            strings.jobsEmpty,
            style = MaterialTheme.typography.titleLarge,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
        )
        if (canPost) {
            Spacer(Modifier.height(18.dp))
            // 4b: identical to the platform "انشر أول منشور" button (plain
            // ShaghlButtonShape button, titleMedium text, default padding).
            androidx.compose.material3.Button(onClick = onPostJob, shape = iq.shaghl.core.ui.ShaghlButtonShape) {
                Text(strings.postFirstJob, style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}

/** Empty search/filter result, per the mock: circled briefcase, title, hint, browse-all button. */
@Composable
private fun JobsEmptyFiltered(strings: DemoStrings, onBrowseAll: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(
            modifier = Modifier.size(96.dp).clip(CircleShape).background(Color(0xFFE8F4FB)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                ShaghlIcons.Jobs,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(44.dp),
            )
        }
        Spacer(Modifier.height(18.dp))
        Text(strings.jobsEmpty, style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(8.dp))
        Text(
            strings.noJobsBody,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.fillMaxWidth(),
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
        )
        Spacer(Modifier.height(18.dp))
        ShaghlTonalButton(text = strings.browseAllJobs, onClick = onBrowseAll)
    }
}

@Composable
internal fun JobCard(
    job: Job,
    strings: DemoStrings,
    language: ShaghlLanguage,
    onClick: () -> Unit,
    menu: (@Composable () -> Unit)? = null,
) {
    iq.shaghl.core.ui.ShaghlCard {
        Column(
            modifier = Modifier.padding(it).clickable(
                interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                indication = null,
                onClick = onClick,
            ),
        ) {
            // 4b: three-dots menu moved up, aligned with the publisher name row at the end edge.
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.weight(1f)) { PosterName(job.posterName) }
                if (menu != null) menu()
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                JobSquare(job)
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(job.title, style = MaterialTheme.typography.titleMedium)
                    if (job.companyName != null) {
                        Text(
                            job.companyName,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                val gov = job.governorateLabel(language)
                val area = job.areaLabel(language)
                if (gov != null || area != null) {
                    Icon(
                        ShaghlIcons.MapPin,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(15.dp),
                    )
                    Spacer(Modifier.width(3.dp))
                    Text(
                        listOfNotNull(gov, area).joinToString("، "),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.width(10.dp))
                }
                salaryShown(job.salaryText, strings)?.let {
                    Text(it, style = MaterialTheme.typography.titleSmall)
                }
                Spacer(Modifier.weight(1f))
                JobTypeChip(strings, job.jobType)
            }
            if (job.createdAtMillis > 0L) {
                Spacer(Modifier.height(8.dp))
                Text(
                    "نُشرت " + PlatformRules.formatBaghdadFull(job.createdAtMillis),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
internal fun InfoChip(text: String) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHighest,
    ) {
        Text(
            text,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
        )
    }
}

internal fun jobTypeLabel(strings: DemoStrings, jobType: String): String = when (jobType) {
    "part_time" -> strings.jobTypePartTime
    "daily" -> strings.jobTypeDaily
    "temporary" -> strings.jobTypeTemporary
    "internship" -> strings.jobTypeInternship
    "remote" -> strings.jobTypeRemote
    else -> strings.jobTypeFullTime
}
