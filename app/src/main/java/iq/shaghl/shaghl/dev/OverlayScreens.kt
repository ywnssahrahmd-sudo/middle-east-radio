package iq.shaghl.shaghl.dev

import dev.chrisbanes.haze.hazeSource
import androidx.compose.ui.zIndex
import androidx.compose.ui.layout.layout
import dev.chrisbanes.haze.hazeEffect
import androidx.activity.compose.BackHandler
import androidx.compose.animation.Crossfade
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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

/** Height reserved at the top of every screen for the floating header (8 top + 52 slim card + 8 bottom). */
val GlassHeaderInset = 68.dp

/** 4y: floating fully-glass header (4x shape and sizes, same blue gradient as a light tint over a live blur).
 *  Reports ZERO layout height so the screen content scrolls under it; screens add GlassHeaderInset at their top. */
@Composable
internal fun GradientHeader(modifier: Modifier = Modifier, content: @Composable androidx.compose.foundation.layout.RowScope.() -> Unit) {
    val shape = androidx.compose.foundation.shape.RoundedCornerShape(12.dp)
    val blue = androidx.compose.ui.graphics.Color(0xFF0880BF)
    val style = dev.chrisbanes.haze.HazeStyle(
        backgroundColor = androidx.compose.ui.graphics.Color(0xFFEAF4FA),
        tints = listOf(dev.chrisbanes.haze.HazeTint(blue.copy(alpha = 0.22f))),
        blurRadius = 28.dp,
        noiseFactor = 0.03f,
        fallbackTint = dev.chrisbanes.haze.HazeTint(blue.copy(alpha = 0.50f)),
    )
    androidx.compose.runtime.CompositionLocalProvider(androidx.compose.material3.LocalContentColor provides androidx.compose.ui.graphics.Color.White) {
        Box(
            Modifier
                .zIndex(10f)
                .layout { measurable, constraints ->
                    val p = measurable.measure(constraints)
                    layout(p.width, 0) { p.place(0, 0) }
                }
                .fillMaxWidth()
                .padding(start = 12.dp, end = 12.dp, top = 8.dp, bottom = 8.dp),
        ) {
            Row(
                modifier = modifier.fillMaxWidth()
                    .shadow(10.dp, shape, ambientColor = blue, spotColor = blue)
                    .clip(shape)
                    .background(
                        androidx.compose.ui.graphics.Brush.linearGradient(
                            listOf(
                                androidx.compose.ui.graphics.Color(0xFF06608F).copy(alpha = 0.92f),
                                blue.copy(alpha = 0.88f),
                                androidx.compose.ui.graphics.Color(0xFF34A3DA).copy(alpha = 0.82f),
                            ),
                        ),
                    )
                    .border(
                        1.dp,
                        androidx.compose.ui.graphics.Brush.verticalGradient(
                            listOf(androidx.compose.ui.graphics.Color.White.copy(alpha = 0.70f), androidx.compose.ui.graphics.Color.White.copy(alpha = 0.16f)),
                        ),
                        shape,
                    )
                    .height(52.dp)
                    .padding(4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                // Mockup 4: inner frosted pill (translucent white, light rim) on the blue band.
                val inner = androidx.compose.foundation.shape.RoundedCornerShape(9.dp)
                Row(
                    Modifier.fillMaxSize()
                        .clip(inner)
                        .background(
                            androidx.compose.ui.graphics.Brush.linearGradient(
                                listOf(
                                    androidx.compose.ui.graphics.Color.White.copy(alpha = 0.30f),
                                    androidx.compose.ui.graphics.Color.White.copy(alpha = 0.12f),
                                ),
                            ),
                        )
                        .background(
                            androidx.compose.ui.graphics.Brush.radialGradient(
                                listOf(androidx.compose.ui.graphics.Color.White.copy(alpha = 0.35f), androidx.compose.ui.graphics.Color.Transparent),
                                center = androidx.compose.ui.geometry.Offset(60f, 0f),
                                radius = 360f,
                            ),
                        )
                        .border(
                            1.dp,
                            androidx.compose.ui.graphics.Brush.verticalGradient(
                                listOf(androidx.compose.ui.graphics.Color.White.copy(alpha = 0.80f), androidx.compose.ui.graphics.Color.White.copy(alpha = 0.20f)),
                            ),
                            inner,
                        )
                        .padding(horizontal = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    content = content,
                )
            }
        }
    }
}

@Composable
internal fun HeaderTitle(text: String, modifier: Modifier = Modifier) {
    Text(text, style = MaterialTheme.typography.titleSmall, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
        color = androidx.compose.ui.graphics.Color.White, textAlign = TextAlign.Center, modifier = modifier)
}

/** Translucent circular action button used inside the gradient header. */
@Composable
internal fun HeaderCircleButton(onClick: () -> Unit, content: @Composable () -> Unit) {
    Box(
        modifier = Modifier.size(40.dp).clip(androidx.compose.foundation.shape.CircleShape)
            .background(androidx.compose.ui.graphics.Color.White.copy(alpha = 0.2f)).clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) { content() }
}

/** Header bar for pushed screens: back button at the start side, centered title. */
@Composable
internal fun OverlayHeader(title: String, onBack: () -> Unit, trailing: (@Composable () -> Unit)? = null) {
    GradientHeader {
        HeaderCircleButton(onBack) {
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = androidx.compose.ui.graphics.Color.White, modifier = Modifier.size(28.dp))
        }
        HeaderTitle(title, Modifier.weight(1f), )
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
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var langDialog by remember { mutableStateOf(false) }
    BackHandler(onBack = onBack)
    Column(
        modifier = modifier.fillMaxSize()
            // Flutter parity: the pushed screens sit on the app's white scaffold, not the grouped grey.
            .background(MaterialTheme.colorScheme.surface)
            // The overlay branch skips the Scaffold, so it must take the system-bar insets itself.
            .systemBarsPadding(),
    ) {
        OverlayHeader(strings.settings, onBack)
        Spacer(Modifier.height(GlassHeaderInset + 8.dp))
        SettingsSectionLabel(strings.accountSection)
        SettingsTile(icon = { Icon(ShaghlIcons.BellPh, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(24.dp)) },
            label = strings.notifications, onClick = onOpenNotifications)
        SettingsTile(icon = { Icon(ShaghlIcons.RequestsPlane, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(24.dp)) },
            label = strings.myApplications, onClick = onOpenApplications)
        SettingsSectionLabel(strings.languageLabel)
        SettingsTile(icon = { Icon(androidx.compose.material.icons.Icons.Filled.Language, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(24.dp)) },
            label = strings.languageLabel,
            value = when (language) {
                ShaghlLanguage.Arabic -> "العربية"
                ShaghlLanguage.Kurdish -> "کوردی"
                ShaghlLanguage.English -> "English"
            },
            onClick = { langDialog = true })
        ShaghlCard(modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(it),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(strings.darkModeLabel, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                Switch(checked = darkMode, onCheckedChange = onDarkModeChange)
            }
        }
        Spacer(Modifier.height(24.dp))
        Text(
            strings.aboutVersion,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            textAlign = TextAlign.Center,
        )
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
    onClick: () -> Unit,
) {
    ShaghlCard(modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) { padding ->
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(androidx.compose.foundation.shape.RoundedCornerShape(12.dp))
                .clickable(onClick = onClick)
                .padding(padding),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            icon()
            Spacer(Modifier.width(12.dp))
            Text(label, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
            if (value != null) {
                Text(value, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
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
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBack)
    var query by remember { mutableStateOf("") }
    val state by viewModel.search.collectAsStateWithLifecycle()

    Column(
        modifier = modifier.fillMaxSize()
            // Flutter parity: the pushed screens sit on the app's white scaffold, not the grouped grey.
            .background(MaterialTheme.colorScheme.surface)
            // The overlay branch skips the Scaffold, so it must take the system-bar insets itself.
            .systemBarsPadding(),
    ) {
        OverlayHeader(strings.search, onBack)
        Spacer(Modifier.height(GlassHeaderInset))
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
        when {
            state.busy -> ShimmerListCover(runKey = 1, containerColor = MaterialTheme.colorScheme.surface)
            state.searched && state.profiles.isEmpty() && state.jobs.isEmpty() ->
                ShaghlEmptyState(strings.noResults)
            else -> LazyColumn(
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items(state.profiles, key = { "p" + it.id }) { p ->
                    ShaghlCard {
                        Row(modifier = Modifier.padding(it), verticalAlignment = Alignment.CenterVertically) {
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
        )
        val loading = minShimmer || (state.data == null && !state.error)
        Crossfade(targetState = loading, animationSpec = tween(SHIMMER_CONTENT_FADE_IN_MS), label = "notif-cover") { isLoading ->
            when {
                isLoading -> Box(Modifier.padding(top = GlassHeaderInset)) { ShimmerListCover(runKey = 1, containerColor = MaterialTheme.colorScheme.surface) }
                state.error -> Box(Modifier.padding(top = GlassHeaderInset)) { ShaghlErrorState(strings.authErrorNetwork, strings.retryLabel,
                    onRetry = { viewModel.loadNotifications(token, refreshToken) }) }
                state.data.isNullOrEmpty() -> Box(Modifier.padding(top = GlassHeaderInset)) { ShaghlEmptyState(strings.noNotificationsYet) }
                else -> PullToRefreshBox(
                    isRefreshing = state.refreshing,
                    onRefresh = { viewModel.loadNotifications(token, refreshToken, refreshOnly = true) },
                    modifier = Modifier.fillMaxSize(),
                ) {
                    LazyColumn(
                        modifier = Modifier.hazeSource(GlassHaze.state),
                        contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = GlassHeaderInset + 8.dp, bottom = 8.dp),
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
        OverlayHeader(strings.myApplications, onBack)
        val loading = minShimmer || (state.data == null && !state.error)
        Crossfade(targetState = loading, animationSpec = tween(SHIMMER_CONTENT_FADE_IN_MS), label = "apps-cover") { isLoading ->
            when {
                isLoading -> Box(Modifier.padding(top = GlassHeaderInset)) { ShimmerListCover(runKey = 1, containerColor = MaterialTheme.colorScheme.surface) }
                state.error -> Box(Modifier.padding(top = GlassHeaderInset)) { ShaghlErrorState(strings.authErrorNetwork, strings.retryLabel,
                    onRetry = { viewModel.loadApplications(token, refreshToken) }) }
                state.data.isNullOrEmpty() -> Box(Modifier.padding(top = GlassHeaderInset)) { ShaghlEmptyState(strings.noApplicationsYet) }
                else -> PullToRefreshBox(
                    isRefreshing = state.refreshing,
                    onRefresh = { viewModel.loadApplications(token, refreshToken, refreshOnly = true) },
                    modifier = Modifier.fillMaxSize(),
                ) {
                    LazyColumn(
                        modifier = Modifier.hazeSource(GlassHaze.state),
                        contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = GlassHeaderInset + 8.dp, bottom = 8.dp),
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
