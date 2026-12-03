package iq.shaghl.shaghl.dev

import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.AccountBox
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Settings
import androidx.compose.animation.Crossfade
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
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

private data class JobCategory(val icon: androidx.compose.ui.graphics.vector.ImageVector, val color: Color, val words: List<String>)

private val JobCategories: List<JobCategory> by lazy {
    listOf(
        JobCategory(Icons.Filled.ShoppingCart, Color(0xFF1E9E62), listOf("كاشير", "بائع", "مبيع", "محل", "ماركت", "تسويق", "cashier", "sales", "seller", "shop", "market", "فرۆش")),
        JobCategory(Icons.Filled.LocationOn, Color(0xFFE5732B), listOf("سائق", "توصيل", "دلفري", "مندوب", "driver", "delivery", "courier", "شوفێر")),
        JobCategory(Icons.Filled.Build, Color(0xFF6C5CE7), listOf("فني", "صيانة", "ميكانيك", "كهرب", "نجار", "حداد", "سباك", "بناء", "عامل", "technician", "mechanic", "electric", "plumb", "builder", "worker", "carpent")),
        JobCategory(Icons.Filled.AccountBox, Color(0xFF0880BF), listOf("محاسب", "اداري", "إداري", "سكرتير", "موظف", "accountant", "admin", "office", "secretary", "clerk")),
        JobCategory(Icons.Filled.Face, Color(0xFFD6336C), listOf("معلم", "مدرس", "مدرّس", "teacher", "tutor", "ماموستا", "instructor")),
        JobCategory(Icons.Filled.Favorite, Color(0xFFE5484D), listOf("طبيب", "دكتور", "ممرض", "صيدل", "مسعف", "doctor", "nurse", "pharm", "medical")),
        JobCategory(Icons.Filled.Lock, Color(0xFF3D4A5C), listOf("حارس", "أمن", "امن", "security", "guard")),
        JobCategory(Icons.Filled.Home, Color(0xFFB97A0F), listOf("تنظيف", "نظافة", "طباخ", "طبخ", "مطعم", "شيف", "عاملة", "cleaner", "cook", "chef", "restaurant", "housekeep")),
        JobCategory(Icons.Filled.Call, Color(0xFF14A3A3), listOf("خدمة عملاء", "كول", "استقبال", "call", "support", "reception", "customer")),
        JobCategory(Icons.Filled.Settings, Color(0xFF4C6EF5), listOf("مبرمج", "برمج", "مطور", "تقني", "مهندس", "developer", "programmer", "engineer", "software", "it ")),
    )
}

/** The job's square: a category icon picked from keywords in the title (ar/ckb/en); the first
 *  letter on the company color when nothing matches. Offline, no backend. */
@Composable
internal fun JobSquare(job: Job, size: androidx.compose.ui.unit.Dp = 52.dp) {
    val title = job.title.lowercase()
    val cat = JobCategories.firstOrNull { c -> c.words.any { title.contains(it) } }
    if (cat == null) {
        CompanyAvatar(job.companyName ?: job.title, size)
    } else {
        Box(
            modifier = Modifier.size(size).clip(RoundedCornerShape(size / 3)).background(cat.color),
            contentAlignment = Alignment.Center,
        ) {
            Icon(cat.icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(size * 0.5f))
        }
    }
}

/** Poster account name, medium size, shown above the job title (no photo). */
@Composable
internal fun PosterName(name: String?) {
    if (name.isNullOrBlank()) return
    Text(
        name,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(bottom = 8.dp),
    )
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
    Surface(shape = RoundedCornerShape(10.dp), color = bg) {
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
        Text(
            strings.tabJobs,
            style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
        )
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
                state.data.isNullOrEmpty() -> ShaghlEmptyState(strings.jobsEmpty)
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
                        OutlinedTextField(
                            value = query,
                            onValueChange = { query = it },
                            placeholder = { Text(strings.searchJobsHint) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                            keyboardActions = KeyboardActions(onSearch = {}),
                            trailingIcon = {
                                Icon(ShaghlIcons.SearchPh, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                            },
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                unfocusedContainerColor = MaterialTheme.colorScheme.background,
                                focusedContainerColor = MaterialTheme.colorScheme.background,
                                unfocusedBorderColor = Color.Transparent,
                                focusedBorderColor = Color.Transparent,
                            ),
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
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
    if (accountType == "employer" || accountType == "company") {
        ExtendedFloatingActionButton(
            onClick = onPostJob,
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
        Column(modifier = Modifier.padding(it).clickable(onClick = onClick)) {
            PosterName(job.posterName)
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
                if (menu != null) {
                    Spacer(Modifier.weight(1f))
                    menu()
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
                if (job.salaryText != null) {
                    Text(job.salaryText, style = MaterialTheme.typography.titleSmall)
                }
                Spacer(Modifier.weight(1f))
                JobTypeChip(strings, job.jobType)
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
