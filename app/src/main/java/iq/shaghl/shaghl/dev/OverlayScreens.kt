package iq.shaghl.shaghl.dev

import iq.shaghl.shaghl.dev.R
import androidx.compose.ui.unit.sp
import dev.chrisbanes.haze.hazeSource
import androidx.compose.ui.zIndex
import androidx.compose.ui.layout.layout
import dev.chrisbanes.haze.hazeEffect
import androidx.activity.compose.BackHandler
import androidx.compose.animation.Crossfade
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Language
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import kotlinx.coroutines.launch
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.foundation.layout.absoluteOffset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import iq.shaghl.core.ui.SHIMMER_CONTENT_FADE_IN_MS
import iq.shaghl.core.ui.SHIMMER_SWEEP_MS
import iq.shaghl.core.ui.ShaghlCard
import iq.shaghl.core.ui.ShaghlEmptyState
import iq.shaghl.core.ui.ShaghlErrorState
import iq.shaghl.core.ui.ShaghlIcons
import iq.shaghl.core.ui.ShaghlLanguage
import iq.shaghl.core.ui.ShimmerListCover
import iq.shaghl.shaghl.dev.data.AppNotification
import iq.shaghl.shaghl.dev.data.ApplicationItem
import kotlinx.coroutines.delay

internal val HeaderBrush = androidx.compose.ui.graphics.Brush.linearGradient(
    listOf(androidx.compose.ui.graphics.Color(0xFF06608F), androidx.compose.ui.graphics.Color(0xFF0880BF), androidx.compose.ui.graphics.Color(0xFF34A3DA)),
)

/** 4y: shared state for the glass headers. Scroll containers mark themselves as sources with
 *  Modifier.hazeSource(GlassHaze.state); the header blurs whatever scrolls under it. */
object GlassHaze { val state = dev.chrisbanes.haze.HazeState() }

/** Height reserved at the top of every screen for the floating header (8 top + 50 slim card + 8 bottom). */
val GlassHeaderInset = 66.dp
/** Home has the taller header (8 + 66 + 8). */
val GlassHeaderInsetTall = 82.dp
val GlassInsetChat = 74.dp
val GlassInsetInner = 60.dp
/** 4ab header sizes: Home tall (66), main tabs one shared size (50), Chat its own (58), pushed inner screens their own (44). */
internal enum class HeaderSize(val height: androidx.compose.ui.unit.Dp, val titleSp: Float) {
    HOME(66.dp, 29f), TAB(50.dp, 21.4f), CHAT(58.dp, 24f), INNER(44.dp, 23f)
}
/** 4ae: Noto Kufi Arabic (SIL OFL, bundled in res/font, variable weight) for header titles only. */
@OptIn(androidx.compose.ui.text.ExperimentalTextApi::class)
internal val HeaderKufi = androidx.compose.ui.text.font.FontFamily(
    androidx.compose.ui.text.font.Font(
        R.font.noto_kufi_arabic,
        weight = androidx.compose.ui.text.font.FontWeight.Bold,
        variationSettings = androidx.compose.ui.text.font.FontVariation.Settings(androidx.compose.ui.text.font.FontVariation.weight(700)),
    ),
)
internal val LocalHeaderSize = androidx.compose.runtime.compositionLocalOf { HeaderSize.TAB }

/** 4aj (Younis): pushed screens glide in softly (fade + short slide from the left edge)
 *  instead of snapping instantly "like a web page / HTML". */
@Composable
internal fun smoothEnterModifier(): Modifier {
    // 4ax (Younis): pure fade in when entering a page (no slide).
    val a = remember { androidx.compose.animation.core.Animatable(0f) }
    LaunchedEffect(Unit) { a.animateTo(1f, tween(280)) }
    return Modifier.graphicsLayer { alpha = a.value }
}

/** 4ak (Younis): Back (the on-screen arrow AND the system gesture) must fade the closing
 *  screen out instead of the old instant, web-like swap. `begin` runs the clear action
 *  after a ~240ms fade; the screen stays composed (and fading) until then. */
internal class FadeOutBack internal constructor(private val scope: kotlinx.coroutines.CoroutineScope) {
    var closing by mutableStateOf(false)
        private set
    fun begin(ms: Long = 240L, action: () -> Unit) {
        if (closing) return
        closing = true
        scope.launch {
            kotlinx.coroutines.delay(ms)
            closing = false
            action()
        }
    }
}

@Composable
internal fun rememberFadeOutBack(): FadeOutBack {
    val scope = rememberCoroutineScope()
    return remember { FadeOutBack(scope) }
}

/** Alpha for a screen that is fading out on Back: 1 normally, animates to 0 while closing. */
@Composable
internal fun fadeOutBackAlpha(closing: Boolean): Float {
    val a = androidx.compose.animation.core.animateFloatAsState(
        targetValue = if (closing) 0f else 1f,
        animationSpec = tween(if (closing) 220 else 0), // 4al: snap back to 1 (no fade-IN of the revealed screen over its shimmer/enter animation)
        label = "back-fade",
    )
    return a.value
}

/** 4ap (his notes 4+5): leaving the chat / a post plays the REVERSE of the pushed-screen enter
 *  (smoothEnterModifier): fade out while sliding back 140px to the left, 280ms. */
@Composable
internal fun slideFadeOutModifier(closing: Boolean): Modifier {
    val a = androidx.compose.animation.core.animateFloatAsState(
        targetValue = if (closing) 0f else 1f,
        animationSpec = tween(if (closing) 280 else 0),
        label = "back-slide-fade",
    ).value
    // 4ax (Younis): pure fade out when going back to the previous page (no slide).
    return Modifier.graphicsLayer { alpha = a }
}

/** 4aa: glass header #16 (gradient rim). About 20-40% tinted translucent layers, no blur dependency.
 *  Reports ZERO layout height so the screen content scrolls under it; screens add GlassHeaderInset at their top. */
@Composable
internal fun GradientHeader(
    modifier: Modifier = Modifier,
    size: HeaderSize = HeaderSize.TAB,
    maskColor: androidx.compose.ui.graphics.Color = MaterialTheme.colorScheme.background,
    content: @Composable androidx.compose.foundation.layout.RowScope.() -> Unit,
) {
    val shape = androidx.compose.foundation.shape.RoundedCornerShape(14.dp)
    val blue = androidx.compose.ui.graphics.Color(0xFF0880BF)
    val white = androidx.compose.ui.graphics.Color.White
    androidx.compose.runtime.CompositionLocalProvider(
        androidx.compose.material3.LocalContentColor provides MaterialTheme.colorScheme.onSurface,
        LocalHeaderSize provides size,
    ) {
        Box(
            Modifier
                .zIndex(10f)
                .layout { measurable, constraints ->
                    val p = measurable.measure(constraints)
                    layout(p.width, 0) { p.place(0, 0) }
                }
                .fillMaxWidth()
                .background(maskColor)
                .padding(start = 6.dp, end = 6.dp, top = 8.dp, bottom = 8.dp),
        ) {
            Row(
                modifier = modifier.fillMaxWidth()
                    .height(size.height)
                    .padding(start = 20.dp, end = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                content = content,
            )
        }
    }
}

@Composable
internal fun HeaderTitle(text: String, modifier: Modifier = Modifier, align: TextAlign = TextAlign.Start) {
    val hs = LocalHeaderSize.current
    Text(
        text,
        style = MaterialTheme.typography.titleLarge.copy(
            fontSize = hs.titleSp.sp,
            fontFamily = if (hs == HeaderSize.TAB) HeaderKufi else MaterialTheme.typography.titleLarge.fontFamily,
            // 4ah: line height with headroom so the ي of الملف الشخصي is never clipped.
            lineHeight = (hs.titleSp * 1.3f).sp,
        ),
        fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurface,
        textAlign = align,
        maxLines = 1,
        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
        modifier = modifier,
    )
}

/** Translucent circular action button used inside the gradient header. */
@Composable
internal fun HeaderCircleButton(onClick: () -> Unit, content: @Composable () -> Unit) {
    Box(
        modifier = Modifier.size(40.dp).clip(androidx.compose.foundation.shape.CircleShape)
            .background(MaterialTheme.colorScheme.surfaceVariant).clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) { content() }
}

/** Header bar for pushed screens: back button at the start side, centered title. */
@Composable
internal fun OverlayHeader(title: String, onBack: () -> Unit, trailing: (@Composable () -> Unit)? = null, size: HeaderSize = HeaderSize.INNER, backOffset: androidx.compose.ui.unit.Dp = 5.75.dp, titleShift: androidx.compose.ui.unit.Dp = 0.dp, titleGap: androidx.compose.ui.unit.Dp = 14.dp) {
    GradientHeader(size = size, maskColor = MaterialTheme.colorScheme.surface) {
        // 4ax: every page uses the same back button as تفاصيل الوظيفة (circle + 28dp chevron, x = 5.75dp).
        Box(Modifier.absoluteOffset(x = backOffset)) {
            HeaderCircleButton(onBack) {
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(28.dp))
            }
        }
        Spacer(Modifier.width(titleGap))
        HeaderTitle(title, Modifier.weight(1f).offset(x = -titleShift))
        Box(modifier = Modifier.size(40.dp), contentAlignment = Alignment.Center) { trailing?.invoke() }
    }
}

/** الإعدادات — sections modeled on the Flutter settings screen, only what works today. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsOverlayScreen(
    strings: DemoStrings,
    language: ShaghlLanguage,
    darkMode: Boolean,
    onDarkModeChange: (Boolean) -> Unit,
    onLanguagePicked: (ShaghlLanguage) -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenApplications: () -> Unit,
    onOpenAds: () -> Unit = {},
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    token: (suspend () -> String?)? = null,
    userId: String? = null,
) {
    var langDialog by remember { mutableStateOf(false) }
    // 4ax (Younis): account type, age and governorate shown read-only with a lock icon.
    var lockedProfile by remember { mutableStateOf<iq.shaghl.shaghl.dev.data.MyProfile?>(null) }
    LaunchedEffect(userId) {
        val tk = token; val uid = userId
        if (tk != null && uid != null) {
            val t = runCatching { tk() }.getOrNull()
            if (t != null) {
                kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                    runCatching { iq.shaghl.shaghl.dev.data.ContentApi.myProfile(t, uid) }.onSuccess { lockedProfile = it }
                }
            }
        }
    }
    // 4ah: settings was missing the shimmer placeholder — sweep cover on open, like the tabs.
    var settingsLoading by remember { mutableStateOf(true) }
    LaunchedEffect(Unit) { delay(SHIMMER_SWEEP_MS.toLong()); settingsLoading = false }
    BackHandler(onBack = onBack)
    Column(
        modifier = modifier.fillMaxSize()
            // Flutter parity: the pushed screens sit on the app's white scaffold, not the grouped grey.
            .background(MaterialTheme.colorScheme.surface)
            // The overlay branch skips the Scaffold, so it must take the system-bar insets itself.
            .systemBarsPadding(),
    ) {
        OverlayHeader(strings.settings, onBack, size = HeaderSize.TAB, titleShift = 10.dp)
        Spacer(Modifier.height(GlassHeaderInset + 8.dp))
        Crossfade(
            targetState = settingsLoading,
            animationSpec = tween(durationMillis = SHIMMER_CONTENT_FADE_IN_MS),
            label = "settings-cover",
        ) { isLoading ->
            if (isLoading) {
                ShimmerListCover(runKey = 1, containerColor = MaterialTheme.colorScheme.surface)
            } else Column {
        SettingsSectionLabel(strings.accountSection)
        val lp = lockedProfile
        if (lp != null) {
            val typeLabel = when (lp.accountType) {
                "individual" -> strings.accountTypeSeeker
                "employer", "company" -> strings.accountTypeEmployer
                else -> null
            }
            if (typeLabel != null) SettingsTile(
                icon = { Icon(androidx.compose.material.icons.Icons.Filled.Person, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(24.dp)) },
                label = strings.accountTypeTitle, value = typeLabel, locked = true, onClick = {})
            if (lp.age != null) SettingsTile(
                icon = { Icon(androidx.compose.material.icons.Icons.Filled.DateRange, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(24.dp)) },
                label = strings.regAge, value = lp.age.toString(), locked = true, onClick = {})
            val govName = lp.governorateId?.let { id ->
                iq.shaghl.shaghl.dev.data.ContentApi.governorateOptions().firstOrNull { it.first == id }?.second?.let { g ->
                    when (language) {
                        ShaghlLanguage.Kurdish -> g.second
                        ShaghlLanguage.English -> g.third
                        else -> g.first
                    }
                }
            }
            if (govName != null) SettingsTile(
                icon = { Icon(androidx.compose.material.icons.Icons.Filled.LocationOn, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(24.dp)) },
                label = strings.regGovernorate, value = govName, locked = true, onClick = {})
        }
        SettingsTile(icon = { Icon(ShaghlIcons.BellPh, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(24.dp)) },
            label = strings.notifications, onClick = onOpenNotifications)
        SettingsTile(icon = { Icon(ShaghlIcons.RequestsPlane, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(24.dp)) },
            label = strings.myApplications, onClick = onOpenApplications)
        // 4am TRIAL: الاعلانات section (local sample data only).
        SettingsSectionLabel("الاعلانات")
        SettingsTile(icon = { Icon(ShaghlIcons.RequestsPlane, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(24.dp)) },
            label = "الاعلانات", value = "تجريبي", onClick = onOpenAds)
        SettingsSectionLabel(strings.languageLabel)
        SettingsTile(icon = { Icon(androidx.compose.material.icons.Icons.Filled.Language, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(24.dp)) },
            label = strings.languageLabel,
            value = when (language) {
                ShaghlLanguage.Arabic -> "العربية"
                ShaghlLanguage.Kurdish -> "کوردی"
                ShaghlLanguage.English -> "English"
            },
            onClick = { langDialog = true })
        Spacer(Modifier.height(24.dp))
        Text(
            strings.aboutVersion + " · 4bk",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            textAlign = TextAlign.Center,
        )
        // 4bk: GeoNames CC-BY 4.0 attribution for the areas dataset.
        Text(
            Fs.geoAttribution,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
            textAlign = TextAlign.Center,
        )
            }
        }
    }
    if (langDialog) {
        androidx.compose.material3.ModalBottomSheet(
            onDismissRequest = { langDialog = false },
            containerColor = MaterialTheme.colorScheme.surface,
        ) {
            Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).padding(bottom = 24.dp)) {
                Text(
                    strings.languageLabel,
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                    textAlign = TextAlign.Center,
                )
                // Same order as the HAKAM sheet: Arabic, English, Kurdish.
                for (lang in listOf(ShaghlLanguage.Arabic, ShaghlLanguage.English, ShaghlLanguage.Kurdish)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(androidx.compose.foundation.shape.RoundedCornerShape(12.dp))
                            .clickable {
                                langDialog = false
                                if (lang != language) onLanguagePicked(lang)
                            }
                            .padding(vertical = 12.dp, horizontal = 4.dp),
                    ) {
                        RadioButton(selected = language == lang, onClick = null)
                        Spacer(Modifier.width(12.dp))
                        Text(
                            when (lang) {
                                ShaghlLanguage.Arabic -> "العربية"
                                ShaghlLanguage.Kurdish -> "کوردی"
                                ShaghlLanguage.English -> "English"
                            },
                            style = MaterialTheme.typography.bodyLarge,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsSectionLabel(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
    )
}

@Composable
private fun SettingsTile(
    icon: @Composable () -> Unit,
    label: String,
    value: String? = null,
    locked: Boolean = false,
    onClick: () -> Unit,
) {
    ShaghlCard(modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) { padding ->
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(androidx.compose.foundation.shape.RoundedCornerShape(12.dp))
                .then(if (locked) Modifier else Modifier.clickable(onClick = onClick))
                .padding(padding),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            icon()
            Spacer(Modifier.width(12.dp))
            Text(label, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
            if (value != null) {
                Text(value, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            if (locked) {
                Spacer(Modifier.width(8.dp))
                Icon(androidx.compose.material.icons.Icons.Filled.Lock, null, tint = androidx.compose.ui.graphics.Color.Black, modifier = Modifier.size(14.dp))
            }
        }
    }
}

/** بحث — profiles + jobs search, mirroring Flutter SearchScreen. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchOverlayScreen(
    strings: DemoStrings,
    language: iq.shaghl.core.ui.ShaghlLanguage,
    viewModel: ContentViewModel,
    token: suspend () -> String?,
    refreshToken: suspend () -> String?,
    onOpenJob: (iq.shaghl.shaghl.dev.data.Job) -> Unit,
    onOpenProfile: (iq.shaghl.shaghl.dev.data.ProfileResult) -> Unit = {},
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBack)
    var query by remember { mutableStateOf("") }
    // 4ah: search was missing the shimmer placeholder — sweep cover on open, like the tabs.
    var searchLoading by remember { mutableStateOf(true) }
    LaunchedEffect(Unit) { delay(SHIMMER_SWEEP_MS.toLong()); searchLoading = false }
    val state by viewModel.search.collectAsStateWithLifecycle()

    Column(
        modifier = modifier.fillMaxSize()
            // Flutter parity: the pushed screens sit on the app's white scaffold, not the grouped grey.
            .background(MaterialTheme.colorScheme.surface)
            // The overlay branch skips the Scaffold, so it must take the system-bar insets itself.
            .systemBarsPadding(),
    ) {
        OverlayHeader(strings.search, onBack, titleShift = 10.dp)
        Spacer(Modifier.height(GlassInsetInner))
        Box(modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)) {
            androidx.compose.material3.OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                label = { Text(strings.searchHint) },
                modifier = Modifier.fillMaxWidth(),
                shape = androidx.compose.foundation.shape.RoundedCornerShape(12.dp),
                textStyle = MaterialTheme.typography.bodyLarge,
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { viewModel.runSearch(query, token, refreshToken) }),
                trailingIcon = {
                    Box(
                        modifier = Modifier.size(44.dp).clip(CircleShape)
                            .clickable { viewModel.runSearch(query, token, refreshToken) },
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(ShaghlIcons.SearchPh, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(22.dp))
                    }
                },
            )
        }
        Crossfade(
            targetState = searchLoading,
            animationSpec = tween(durationMillis = SHIMMER_CONTENT_FADE_IN_MS),
            label = "search-cover",
        ) { isLoading ->
        if (isLoading) {
            ShimmerListCover(runKey = 1, containerColor = MaterialTheme.colorScheme.surface)
        } else when {
            state.busy -> ShimmerListCover(runKey = 1, containerColor = MaterialTheme.colorScheme.surface)
            state.searched && state.profiles.isEmpty() && state.jobs.isEmpty() ->
                ShaghlEmptyState(strings.noResults)
            else -> LazyColumn(
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items(state.profiles, key = { "p" + it.id }) { p ->
                    ShaghlCard {
                        Row(modifier = Modifier.clickable { onOpenProfile(p) }.padding(it), verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier.size(40.dp).clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.surfaceContainerHighest),
                                contentAlignment = Alignment.Center,
                            ) {
                                if (p.avatarUrl != null) {
                                    AsyncImage(p.avatarUrl, null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                                } else {
                                    Icon(ShaghlIcons.Profile, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(22.dp))
                                }
                            }
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text(p.fullName, style = MaterialTheme.typography.titleSmall)
                                if (p.profession != null) {
                                    Text(p.profession, style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }
                items(state.jobs, key = { "j" + it.id }) { job ->
                    JobCard(job, strings, language, onClick = { onOpenJob(job) })
                }
            }
        }
        }
    }
}

/** الإشعارات — viewer's notifications, mirroring Flutter NotificationsScreen (colleague requests excluded for now). */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationsOverlayScreen(
    strings: DemoStrings,
    viewModel: ContentViewModel,
    token: suspend () -> String?,
    refreshToken: suspend () -> String?,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBack)
    LaunchedEffect(Unit) { viewModel.loadNotifications(token, refreshToken) }
    val state by viewModel.notifications.collectAsStateWithLifecycle()
    var minShimmer by remember { mutableStateOf(true) }
    LaunchedEffect(Unit) { delay(SHIMMER_SWEEP_MS.toLong()); minShimmer = false }

    Column(
        modifier = modifier.fillMaxSize()
            // Flutter parity: the pushed screens sit on the app's white scaffold, not the grouped grey.
            .background(MaterialTheme.colorScheme.surface)
            // The overlay branch skips the Scaffold, so it must take the system-bar insets itself.
            .systemBarsPadding(),
    ) {
        OverlayHeader(
            strings.notifications,
            onBack,
            trailing = if (state.data?.any { !it.isRead } == true) {
                { Text(
                    strings.markAllRead,
                    style = MaterialTheme.typography.labelSmall,
                    color = androidx.compose.ui.graphics.Color.White,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.clickable { viewModel.markAllNotificationsRead(token, refreshToken) },
                ) }
            } else null,
            titleShift = 10.dp,
        )
        val loading = minShimmer || (state.data == null && !state.error)
        Crossfade(targetState = loading, animationSpec = tween(SHIMMER_CONTENT_FADE_IN_MS), label = "notif-cover") { isLoading ->
            when {
                isLoading -> Box(Modifier.padding(top = GlassInsetInner)) { ShimmerListCover(runKey = 1, containerColor = MaterialTheme.colorScheme.surface) }
                state.error -> Box(Modifier.padding(top = GlassInsetInner)) { ShaghlErrorState(strings.authErrorNetwork, strings.retryLabel,
                    onRetry = { viewModel.loadNotifications(token, refreshToken) }) }
                state.data.isNullOrEmpty() -> Box(Modifier.padding(top = GlassInsetInner)) { ShaghlEmptyState(strings.noNotificationsYet) }
                else -> PullToRefreshBox(
                    isRefreshing = state.refreshing,
                    onRefresh = { viewModel.loadNotifications(token, refreshToken, refreshOnly = true) },
                    modifier = Modifier.fillMaxSize(),
                ) {
                    LazyColumn(
                        modifier = Modifier.hazeSource(GlassHaze.state),
                        contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = GlassInsetInner + 8.dp, bottom = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        items(state.data!!, key = { it.id }) { n -> NotificationCard(n) }
                    }
                }
            }
        }
    }
}

@Composable
private fun NotificationCard(n: AppNotification) {
    val icon = when (n.kind) {
        "application_new", "application_status", "job_match" -> ShaghlIcons.Jobs
        "message_new" -> ShaghlIcons.Messages
        "comment_new", "like_new" -> ShaghlIcons.Platform
        "verification_update" -> ShaghlIcons.Profile
        else -> ShaghlIcons.BellPh
    }
    ShaghlCard {
        Row(modifier = Modifier.padding(it), verticalAlignment = Alignment.CenterVertically) {
            Icon(
                icon, contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(24.dp),
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    n.title,
                    style = if (n.isRead) MaterialTheme.typography.titleSmall
                    else MaterialTheme.typography.titleSmall.copy(fontWeight = androidx.compose.ui.text.font.FontWeight.Bold),
                )
                if (n.body != null) {
                    Text(n.body, style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            if (!n.isRead) {
                Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary))
            }
        }
    }
}

/** طلباتي — own applications with live status, mirroring Flutter MyApplicationsScreen. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ApplicationsOverlayScreen(
    strings: DemoStrings,
    viewModel: ContentViewModel,
    token: suspend () -> String?,
    refreshToken: suspend () -> String?,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBack)
    LaunchedEffect(Unit) { viewModel.loadApplications(token, refreshToken) }
    val state by viewModel.applications.collectAsStateWithLifecycle()
    var minShimmer by remember { mutableStateOf(true) }
    LaunchedEffect(Unit) { delay(SHIMMER_SWEEP_MS.toLong()); minShimmer = false }

    Column(
        modifier = modifier.fillMaxSize()
            // Flutter parity: the pushed screens sit on the app's white scaffold, not the grouped grey.
            .background(MaterialTheme.colorScheme.surface)
            // The overlay branch skips the Scaffold, so it must take the system-bar insets itself.
            .systemBarsPadding(),
    ) {
        OverlayHeader(strings.myApplications, onBack, titleShift = 10.dp)
        val loading = minShimmer || (state.data == null && !state.error)
        Crossfade(targetState = loading, animationSpec = tween(SHIMMER_CONTENT_FADE_IN_MS), label = "apps-cover") { isLoading ->
            when {
                isLoading -> Box(Modifier.padding(top = GlassInsetInner)) { ShimmerListCover(runKey = 1, containerColor = MaterialTheme.colorScheme.surface) }
                state.error -> Box(Modifier.padding(top = GlassInsetInner)) { ShaghlErrorState(strings.authErrorNetwork, strings.retryLabel,
                    onRetry = { viewModel.loadApplications(token, refreshToken) }) }
                state.data.isNullOrEmpty() -> Box(Modifier.padding(top = GlassInsetInner)) { ShaghlEmptyState(strings.noApplicationsYet) }
                else -> PullToRefreshBox(
                    isRefreshing = state.refreshing,
                    onRefresh = { viewModel.loadApplications(token, refreshToken, refreshOnly = true) },
                    modifier = Modifier.fillMaxSize(),
                ) {
                    LazyColumn(
                        modifier = Modifier.hazeSource(GlassHaze.state),
                        contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = GlassInsetInner + 8.dp, bottom = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        items(state.data!!, key = { it.id }) { a -> ApplicationCard(a, strings) }
                    }
                }
            }
        }
    }
}

@Composable
private fun ApplicationCard(a: ApplicationItem, strings: DemoStrings) {
    ShaghlCard {
        Row(modifier = Modifier.padding(it), verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(a.jobTitle ?: "", style = MaterialTheme.typography.titleSmall)
                if (a.companyName != null) {
                    Text(a.companyName, style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            InfoChip(
                when (a.status) {
                    "seen" -> strings.statusSeen
                    "contacted" -> strings.statusContacted
                    "accepted" -> strings.statusAccepted
                    "rejected" -> strings.statusRejected
                    else -> strings.statusUnderReview
                }
            )
        }
    }
}


/** 4ar: after an overlay/details screen closes the tabs are composed again; they must not replay the
 *  loading shimmer. Cleared on the next tab click. */
internal object ShimmerSkip { @Volatile var active = false }

/** 4ar: one-time consent shown to signed-in users whose profile has no terms_accepted_at.
 *  Accept calls accept_terms; "later" only hides it for this session. */
@Composable
internal fun TermsConsentScreen(strings: DemoStrings, onAccept: suspend () -> Result<Unit>, onLater: () -> Unit) {
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    Column(
        Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).statusBarsPadding().padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text("الموافقة على الشروط", style = MaterialTheme.typography.headlineSmall, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
        Spacer(Modifier.height(14.dp))
        Text(
            "للنشر والتعليق والتقديم على الوظائف نحتاج موافقتك مرة واحدة على ${strings.authTerms} و${strings.authPrivacy}.",
            style = MaterialTheme.typography.bodyLarge, textAlign = androidx.compose.ui.text.style.TextAlign.Center,
        )
        Spacer(Modifier.height(22.dp))
        androidx.compose.material3.Button(
            onClick = {
                busy = true; error = null
                scope.launch {
                    val r = onAccept()
                    busy = false
                    r.onFailure { error = "تعذر حفظ الموافقة، حاول مرة اخرى" }
                }
            },
            enabled = !busy, modifier = Modifier.fillMaxWidth(),
        ) { Text(if (busy) "..." else "أوافق وأتابع") }
        androidx.compose.material3.TextButton(onClick = onLater, enabled = !busy) { Text("لاحقا") }
        error?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
    }
}
