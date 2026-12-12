package iq.shaghl.shaghl.dev

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.Box
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import iq.shaghl.core.ui.ShaghlBottomBar
import iq.shaghl.core.ui.ShaghlIcons
import iq.shaghl.core.ui.ShaghlLanguage
import iq.shaghl.core.ui.ShaghlTab
import iq.shaghl.core.ui.ShaghlTheme
import iq.shaghl.core.ui.ShaghlMotion
import iq.shaghl.core.ui.ShimmerPostsCover
import iq.shaghl.core.ui.BannerFill
import iq.shaghl.core.ui.ShaghlBannerSlot
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import iq.shaghl.shaghl.dev.auth.AuthFlow
import iq.shaghl.shaghl.dev.auth.AuthViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable

class MainActivity : ComponentActivity() {
    override fun onNewIntent(intent: android.content.Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        JobLink.parse(intent)?.let { JobLink.pendingJobId.value = it }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Images (avatars, post media) load through the same resilient DNS client.
        coil.Coil.setImageLoader(
            coil.ImageLoader.Builder(this)
                .okHttpClient(iq.shaghl.shaghl.dev.net.ResilientHttp.client)
                .build(),
        )
        JobLink.parse(intent)?.let { JobLink.pendingJobId.value = it }
        enableEdgeToEdge()
        setContent {
            var language by remember { mutableStateOf(LanguagePrefs.load(this@MainActivity)) }
            val fade = remember { androidx.compose.animation.core.Animatable(0f) }
            val uiScope = androidx.compose.runtime.rememberCoroutineScope()
            // Language switch: the screen fades to the surface colour, swaps language (text + RTL/LTR) at the
            // peak, then fades back in. No restart; overlays and tab state are kept.
            val changeLanguage: (ShaghlLanguage) -> Unit = { next ->
                if (next != language) uiScope.launch {
                    fade.animateTo(1f, androidx.compose.animation.core.tween(160))
                    language = next
                    LanguagePrefs.save(this@MainActivity, next)
                    delay(60)
                    fade.animateTo(0f, androidx.compose.animation.core.tween(240))
                }
            }
            var darkMode by remember { mutableStateOf(false) }
            var showSplash by remember { mutableStateOf(true) }

            LaunchedEffect(Unit) {
                // 4bc (his word): the splash shows for exactly 5 seconds, fixed.
                delay(5000)
                showSplash = false
            }

            ShaghlTheme(language = language, darkTheme = darkMode) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    // 4bp: the night background paints itself, so the root surface is
                    // transparent instead of an opaque theme colour that hid it.
                    color = androidx.compose.ui.graphics.Color.Transparent,
                ) {
                    iq.shaghl.core.ui.ShaghlNightBackground {
                    val authVm: AuthViewModel = viewModel()
                    val session by authVm.session.collectAsStateWithLifecycle()
                    val restored by authVm.restored.collectAsStateWithLifecycle()
                    val needsAccountType by authVm.needsAccountType.collectAsStateWithLifecycle()
                    val needsDetails by authVm.needsDetails.collectAsStateWithLifecycle()
                    LaunchedEffect(Unit) {
                        // Absolute cap: restore must finish inside the 5s splash even if the network hangs.
                        kotlinx.coroutines.withTimeoutOrNull(4_000) { authVm.restore() }
                        authVm.markRestored()
                    }
                    // 4at: distinctive smooth switch between splash, auth and home (and back on logout) — no flash.
                    var lastSession by remember { mutableStateOf(session) }
                    LaunchedEffect(session) { if (session != null) lastSession = session }
                    val rootState = when {
                        showSplash || !restored -> 0
                        session == null -> 1
                        needsDetails -> 4
                        needsAccountType -> 2
                        else -> 3
                    }
                    androidx.compose.animation.AnimatedContent(
                        targetState = rootState,
                        transitionSpec = {
                            (androidx.compose.animation.fadeIn(androidx.compose.animation.core.tween(450)) +
                                androidx.compose.animation.scaleIn(initialScale = 0.96f, animationSpec = androidx.compose.animation.core.tween(450))) togetherWith
                                androidx.compose.animation.fadeOut(androidx.compose.animation.core.tween(300))
                        },
                        label = "root-switch",
                    ) { s ->
                    when (s) {
                        0 -> SplashScreen(stringsFor(language), darkMode)
                        1 -> AuthFlow(authVm, stringsFor(language))
                        2 -> {
                            // Fresh account (email OTP verify or first Google sign-in): pick the type first.
                            iq.shaghl.shaghl.dev.auth.AccountTypeScreen(authVm, stringsFor(language))
                        }
                        4 -> {
                            // 4ax stage-2 registration: age, governorate, district (before the type pick).
                            iq.shaghl.shaghl.dev.auth.RegistrationDetailsScreen(authVm, stringsFor(language), language)
                        }
                        else -> {
                            val eff = session ?: lastSession
                            if (eff != null) MainShell(
                                language = language,
                                onLanguageChange = changeLanguage,
                                darkMode = darkMode,
                                onDarkModeChange = { darkMode = it },
                                accountEmail = eff.email,
                                sessionUserId = eff.userId,
                                authVm = authVm,
                                fetchAccountName = { authVm.fetchFullName() },
                                onSignOut = { authVm.signOut() },
                            )
                        }
                    }
                    }
                    if (fade.value > 0f) {
                        androidx.compose.foundation.layout.Box(
                            Modifier.fillMaxSize()
                                .background(MaterialTheme.colorScheme.background.copy(alpha = fade.value))
                                .clickable(
                                    interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                                    indication = null,
                                ) {},
                        )
                    }
                    }
                }
            }
        }
    }
}

@Composable
internal fun MainShellForTest() {
    var language by remember { mutableStateOf(ShaghlLanguage.Arabic) }
    var darkMode by remember { mutableStateOf(false) }
    MainShell(
        language = language,
        onLanguageChange = { language = it },
        darkMode = darkMode,
        onDarkModeChange = { darkMode = it },
        accountEmail = "demo@shaghl.iq",
        sessionUserId = "demo",
        authVm = null,
        fetchAccountName = { "Demo User" },
        onSignOut = {},
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MainShell(
    language: ShaghlLanguage,
    onLanguageChange: (ShaghlLanguage) -> Unit,
    darkMode: Boolean,
    onDarkModeChange: (Boolean) -> Unit,
    accountEmail: String,
    fetchAccountName: suspend () -> String,
    onSignOut: () -> Unit,
    sessionUserId: String,
    authVm: AuthViewModel?,
) {
    val strings = stringsFor(language)
    var overlay by remember { mutableStateOf<String?>(null) }
    var detailJob by remember { mutableStateOf<iq.shaghl.shaghl.dev.data.Job?>(null) }
    var viewProfile by remember { mutableStateOf<iq.shaghl.shaghl.dev.data.ProfileResult?>(null) }
    var editJob by remember { mutableStateOf<iq.shaghl.shaghl.dev.data.Job?>(null) }
    var applyForJob by remember { mutableStateOf<iq.shaghl.shaghl.dev.data.Job?>(null) }
    val contentVm: ContentViewModel = viewModel()
    // العقارات domain: the listings feed, the paid feed home reads, and posting.
    val listingsVm: ListingsViewModel = viewModel()
    var postListing by remember { mutableStateOf(false) }
    var openListing by remember { mutableStateOf<iq.shaghl.shaghl.dev.data.Listing?>(null) }
    val pendingJobId by JobLink.pendingJobId.collectAsStateWithLifecycle()
    val tokenProvider: suspend () -> String? = { authVm?.validAccessToken() }
    val tokenRefresher: suspend () -> String? = { authVm?.forceRefreshToken() }
    LaunchedEffect(pendingJobId) {
        val id = pendingJobId ?: return@LaunchedEffect
        // Open the linked job: from the loaded list if present, else fetch it by id.
        val job = contentVm.fetchJob(tokenProvider, tokenRefresher, id).getOrNull()
        JobLink.pendingJobId.value = null
        if (job != null) { overlay = null; editJob = null; applyForJob = null; detailJob = job }
    }
    val appliedJobIds by contentVm.appliedJobIds.collectAsStateWithLifecycle()
    val accountType by contentVm.accountType.collectAsStateWithLifecycle()
    val accountTypeError by contentVm.accountTypeError.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) { contentVm.loadAppliedJobIds(tokenProvider, tokenRefresher, sessionUserId) }
    LaunchedEffect(Unit) { contentVm.loadAccountType(tokenProvider, tokenRefresher, sessionUserId) }
    var selectedTab by remember { mutableIntStateOf(0) }
    var pendingChat by remember { mutableStateOf<String?>(null) }
    val uiScope = androidx.compose.runtime.rememberCoroutineScope()
    // 4ak (Younis): Back (arrow + gesture) fades the closing screen out, app-wide.
    val fadeBack = rememberFadeOutBack()
    val fadeBackAlpha = fadeOutBackAlpha(fadeBack.closing)
    // 4ak: Home shows featured + latest jobs, so load them at startup (not only on the Jobs tab).
    val homeJobs by contentVm.jobs.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) { contentVm.loadJobs(tokenProvider, tokenRefresher) }
    // Home's paid surface reads is_paid listings from the العقارات domain.
    val paidListings by listingsVm.paid.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) { listingsVm.loadPaid(tokenProvider, tokenRefresher) }
    // Blocks hide a person's listings from العقارات and from home's paid section.
    LaunchedEffect(sessionUserId) { listingsVm.loadBlocks(tokenProvider, tokenRefresher, sessionUserId) }
    // In-app notifications: realtime signal + 15s poll while the app is in front.
    val unreadNotifications by contentVm.unreadNotifications.collectAsStateWithLifecycle()
    LaunchedEffect(sessionUserId) { contentVm.startNotificationWatch(tokenProvider, tokenRefresher, sessionUserId) }
    val ctx = androidx.compose.ui.platform.LocalContext.current
    // 4u: real messages backend for this signed-in session (not in the "demo" preview shell).
    if (authVm != null) {
        androidx.compose.runtime.DisposableEffect(sessionUserId) {
            val scope = kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.SupervisorJob() + kotlinx.coroutines.Dispatchers.Main.immediate)
            MessagesStore.configure(
                sessionUserId,
                iq.shaghl.shaghl.dev.data.HttpMessagesBackend(tokenProvider, tokenRefresher),
                scope,
                realtime = { l -> iq.shaghl.shaghl.dev.data.RealtimeClient(sessionUserId, tokenProvider, scope, l) },
            )
            onDispose { MessagesStore.reset(); scope.coroutineContext[kotlinx.coroutines.Job]?.cancel() }
        }
    }
    // 4f: Back from any tab returns home first; only the home tab lets the app exit.
    androidx.activity.compose.BackHandler(enabled = selectedTab != 0) { selectedTab = 0 }
    val haze = remember { HazeState() }
    // Bump on every tab switch so list tabs replay their one-shot shimmer cover.
    var visitCounter by remember { mutableIntStateOf(0) }

    val tabs = listOf(
        ShaghlTab(strings.tabHome, ShaghlIcons.House, ShaghlIcons.HouseFill),
        // 4br: the jobs slot is now العقارات, the property listing surface.
        ShaghlTab(
            when (language) { ShaghlLanguage.Arabic -> "العقارات"; ShaghlLanguage.Kurdish -> "خانووبەرەکان"; else -> "Properties" },
            ShaghlIcons.MapPin, ShaghlIcons.MapPin,
        ),
        // 4bd (his final word): المنصة tab rings logo in ONE uniform tone - same gray unselected / same light blue selected as every other tab; size and position unchanged.
        ShaghlTab(strings.tabPlatform, ShaghlIcons.Platform, ShaghlIcons.PlatformFill, iconScale = 1.15f, iconPainter = androidx.compose.ui.res.painterResource(R.drawable.shaghl_mark_white)),
        ShaghlTab(strings.tabMessages, ShaghlIcons.Messages, ShaghlIcons.MessagesFill, badgeCount = MessagesStore.totalUnread),
        ShaghlTab(strings.tabProfile, ShaghlIcons.Profile, ShaghlIcons.ProfileFill, badgeDot = true, iconScale = 1.05f),
    )

    val reportingListing by listingsVm.reporting.collectAsStateWithLifecycle()
    val reportNote by listingsVm.reportNote.collectAsStateWithLifecycle()
    if (reportingListing != null) {
        var reason by remember { mutableStateOf("") }
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { listingsVm.closeReport() },
            title = { Text(when (language) { ShaghlLanguage.Arabic -> "إبلاغ عن الإعلان"; ShaghlLanguage.Kurdish -> "ڕاپۆرت"; else -> "Report listing" }) },
            text = {
                Column {
                    iq.shaghl.core.ui.ShaghlTextField(
                        value = reason,
                        onValueChange = { reason = it },
                        label = when (language) { ShaghlLanguage.Arabic -> "سبب البلاغ"; ShaghlLanguage.Kurdish -> "هۆکار"; else -> "Reason" },
                    )
                    reportNote?.let {
                        Spacer(Modifier.height(8.dp))
                        Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            },
            confirmButton = {
                androidx.compose.material3.TextButton(onClick = {
                    listingsVm.submitReport(tokenProvider, tokenRefresher, sessionUserId, reason)
                }) { Text(when (language) { ShaghlLanguage.Arabic -> "إرسال"; ShaghlLanguage.Kurdish -> "ناردن"; else -> "Send" }) }
            },
            dismissButton = {
                androidx.compose.material3.TextButton(onClick = { listingsVm.closeReport() }) {
                    Text(when (language) { ShaghlLanguage.Arabic -> "إلغاء"; ShaghlLanguage.Kurdish -> "پاشگەزبوون"; else -> "Cancel" })
                }
            },
        )
    }
    if (openListing != null) {
        val l = openListing!!
        androidx.activity.compose.BackHandler { fadeBack.begin { openListing = null } }
        Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).then(smoothEnterModifier()).then(slideFadeOutModifier(fadeBack.closing))) {
            ListingDetailScreen(
                language = language,
                listing = l,
                governorateName = listingsVm.governorates.value[l.governorateId]?.let { g ->
                    when (language) {
                        ShaghlLanguage.Arabic -> g.ar
                        ShaghlLanguage.Kurdish -> g.ckb
                        else -> g.en
                    }
                },
                onBack = { fadeBack.begin { openListing = null } },
                onContact = {
                    openListing = null
                    viewProfile = iq.shaghl.shaghl.dev.data.ProfileResult(l.ownerId, "", null, null)
                },
                onReport = { listingsVm.openReport(l.id) },
            )
        }
        return
    }
    if (postListing) {
        androidx.activity.compose.BackHandler { fadeBack.begin { postListing = false } }
        Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).then(smoothEnterModifier()).then(slideFadeOutModifier(fadeBack.closing))) {
            PostListingScreen(
                language = language,
                viewModel = listingsVm,
                token = tokenProvider,
                refreshToken = tokenRefresher,
                userId = sessionUserId,
                onDone = {
                    postListing = false
                    listingsVm.load(tokenProvider, tokenRefresher)
                },
                onBack = { fadeBack.begin { postListing = false } },
            )
        }
        return
    }
    // 4ar: any overlay/details screen open -> tabs must not replay the shimmer when they come back.
    if (applyForJob != null || editJob != null || detailJob != null || overlay != null) ShimmerSkip.active = true
    // 4ar: consent gate (profiles.terms_accepted_at). No silent accept: the user taps accept.
    val termsRequired by contentVm.termsRequired.collectAsStateWithLifecycle()
    var termsLater by remember { mutableStateOf(false) }
    if (authVm != null) LaunchedEffect(sessionUserId) { contentVm.checkTerms(tokenProvider, tokenRefresher, sessionUserId) }
    val needsAccountTypeNow by (authVm?.needsAccountType ?: kotlinx.coroutines.flow.MutableStateFlow(false)).collectAsStateWithLifecycle()
    if (authVm != null && termsRequired && true && !needsAccountTypeNow) {
        TermsConsentScreen(
            strings = strings,
            onAccept = { contentVm.acceptTermsNow(tokenProvider, tokenRefresher) },
            onLater = { contentVm.termsRequired.value = false },
        )
        return
    }
    if (applyForJob != null) {
        androidx.activity.compose.BackHandler { fadeBack.begin { applyForJob = null } }
        Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).then(smoothEnterModifier()).then(slideFadeOutModifier(fadeBack.closing))) {
        ApplyJobOverlayScreen(
            strings = strings,
            language = language,
            job = applyForJob!!,
            viewModel = contentVm,
            userId = sessionUserId,
            token = tokenProvider,
            refreshToken = tokenRefresher,
            // 4at: after a successful apply, land back on the job details (which now instantly shows
            // قدّمت على هذه الوظيفة + مراسلة صاحب العمل via appliedJobIds), not on the jobs list.
            onDone = { applyForJob = null },
            onBack = { fadeBack.begin { applyForJob = null } },
        )
        }
        return
    }
    if (editJob != null) {
        Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).then(smoothEnterModifier()).then(slideFadeOutModifier(fadeBack.closing))) {
        PostJobOverlayScreen(
            strings = strings,
            language = language,
            viewModel = contentVm,
            userId = sessionUserId,
            token = tokenProvider,
            refreshToken = tokenRefresher,
            onBack = { fadeBack.begin { editJob = null } },
            editJob = editJob,
            onSaved = { detailJob = null },
        )
        }
        return
    }
    if (viewProfile != null) {
        androidx.activity.compose.BackHandler { fadeBack.begin { viewProfile = null } }
        Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).then(smoothEnterModifier()).then(slideFadeOutModifier(fadeBack.closing))) {
        PublicProfileScreen(
            strings = strings,
            language = language,
            profile = viewProfile!!,
            token = tokenProvider,
            onBack = { fadeBack.begin { viewProfile = null } },
            viewerId = sessionUserId,
            onOpenProfile = { id, name, av -> viewProfile = iq.shaghl.shaghl.dev.data.ProfileResult(id, name, null, av) },
            onOpenJob = { detailJob = it },
            onMessage = { pr ->
                uiScope.launch {
                    MessagesStore.startConversation(pr.id, null)
                        .onSuccess { id -> viewProfile = null; selectedTab = 3; pendingChat = id }
                        .onFailure { e ->
                            android.widget.Toast.makeText(
                                ctx, MessagesStore.startError((e as? iq.shaghl.shaghl.dev.data.MessagesException)?.code ?: "unknown"),
                                android.widget.Toast.LENGTH_LONG,
                            ).show()
                        }
                }
            },
        )
        }
        return
    }
    if (detailJob != null) {
        androidx.activity.compose.BackHandler { fadeBack.begin { detailJob = null } } // 4ar: same slide-fade as returning from a post
        Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).then(slideFadeOutModifier(fadeBack.closing))) {
        JobDetailsOverlayScreen(
            strings = strings,
            language = language,
            job = detailJob!!,
            applied = appliedJobIds.contains(detailJob!!.id),
            viewerId = sessionUserId,
            onApply = { applyForJob = detailJob },
            onMessageEmployer = detailJob!!.postedBy?.takeIf { authVm != null && appliedJobIds.contains(detailJob!!.id) }?.let { employerId ->
                {
                    val jobId = detailJob!!.id
                    uiScope.launch {
                        MessagesStore.startConversation(employerId, jobId)
                            .onSuccess { id -> detailJob = null; selectedTab = 3; pendingChat = id }
                            .onFailure { e ->
                                android.widget.Toast.makeText(
                                    ctx, MessagesStore.startError((e as? iq.shaghl.shaghl.dev.data.MessagesException)?.code ?: "unknown"),
                                    android.widget.Toast.LENGTH_LONG,
                                ).show()
                            }
                    }
                }
            },
            onBack = { fadeBack.begin { detailJob = null } },
            onOpenProfile = { id, name, av -> detailJob = null; viewProfile = iq.shaghl.shaghl.dev.data.ProfileResult(id, name ?: "", null, av) },
            viewModel = contentVm,
            token = tokenProvider,
            refreshToken = tokenRefresher,
            onEdit = { editJob = detailJob },
            onDeleted = { detailJob = null },
        )
        }
        return
    }
    if (overlay != null) {
        androidx.activity.compose.BackHandler { fadeBack.begin { overlay = null } }
        val ovl = overlay!!
        val close = { fadeBack.begin { overlay = null } }
        Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).then(smoothEnterModifier()).then(slideFadeOutModifier(fadeBack.closing))) {
        when (ovl) {
            "settings" -> SettingsOverlayScreen(
                strings = strings,
                language = language,
                darkMode = darkMode,
                onDarkModeChange = onDarkModeChange,
                onLanguagePicked = { lang -> onLanguageChange(lang) }, // stay on Settings
                onOpenNotifications = { overlay = "notifications" },
                onOpenApplications = { overlay = "applications" },
                onOpenAds = { overlay = "ads" },
                onBack = close,
                modifier = Modifier,
                token = tokenProvider,
                userId = sessionUserId,
            )
            "search" -> SearchOverlayScreen(
                strings = strings,
                language = language,
                viewModel = contentVm,
                token = tokenProvider,
                refreshToken = tokenRefresher,
                onOpenJob = { detailJob = it },
                onOpenProfile = { viewProfile = it },
                onBack = close,
            )
            "notifications" -> NotificationsOverlayScreen(
                strings = strings,
                viewModel = contentVm,
                token = tokenProvider,
                refreshToken = tokenRefresher,
                onBack = close,
            )
            "applications" -> ApplicationsOverlayScreen(
                strings = strings,
                viewModel = contentVm,
                token = tokenProvider,
                refreshToken = tokenRefresher,
                onBack = close,
            )
            "ads" -> AdsOverlayScreen(onBack = close)
            "postJob" -> PostJobOverlayScreen(
                strings = strings,
                language = language,
                viewModel = contentVm,
                userId = sessionUserId,
                token = tokenProvider,
                refreshToken = tokenRefresher,
                onBack = close,
            )
        }
        }
        return
    }
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            // 4f: hide the bottom bar while the keyboard is open so screens with an input bar
            // (post details comment box) can sit flush on top of the keyboard with zero gap.
            // 4s: always composed (was hidden while the keyboard is open; the pop-in when the
            // keyboard closed shook the post details card on send). The keyboard covers it.
            run {
            ShaghlBottomBar(
                tabs = tabs,
                selectedIndex = selectedTab,
                onTabSelected = { index, isReselect ->
                    selectedTab = index
                    ShimmerSkip.active = false; visitCounter++ // switch or reselect: replay the cover, per v62 tab behavior
                },
                haze = haze,
            )
            }
        },
    ) { padding ->
        androidx.compose.runtime.CompositionLocalProvider(LocalAppBottomInset provides padding.calculateBottomPadding()) {
        AnimatedContent(
            targetState = selectedTab,
            transitionSpec = { ShaghlMotion.page() },
            label = "tab-switch",
            modifier = Modifier.hazeSource(haze),
        ) { tab ->
            when (tab) {
                0 -> Box(Modifier.padding(padding)) {
                    HomeScreen(
                        strings, visitCounter,
                        modifier = Modifier.fillMaxSize(),
                        jobs = homeJobs.data.orEmpty(),
                        paidListings = paidListings.data.orEmpty(),
                        onOpenListing = { openListing = it },
                        unreadNotifications = unreadNotifications,
                        language = language,
                        onOpenJob = { detailJob = it },
                        onViewAll = { ShimmerSkip.active = false; visitCounter++ },
                        onOpenRequests = { overlay = "applications" },
                        onOpenNotifications = { overlay = "notifications" },
                        onOpenSearch = { overlay = "search" },
                        onOpenSettings = { overlay = "settings" },
                    )
                    // Paid-ads slot: one banner, anchored at the bottom of home and
                    // sitting above the floating capsule bar, never covering content
                    // because home's list already reserves the bar inset.
                    ShaghlBannerSlot(
                        fill = BannerFill.AdMob(),
                        modifier = Modifier
                            .align(androidx.compose.ui.Alignment.BottomCenter)
                            .padding(start = 16.dp, end = 16.dp, bottom = 8.dp),
                    )
                }
                1 -> PropertiesTabScreen(
                    language = language,
                    viewModel = listingsVm,
                    token = tokenProvider,
                    refreshToken = tokenRefresher,
                    userId = sessionUserId,
                    onOpenPost = { postListing = true },
                    onOpenListing = { openListing = it },
                    onReport = { listingsVm.openReport(it) },
                    modifier = Modifier.padding(padding),
                )
                2 -> PostsTabScreen(
                    strings = strings,
                    visitKey = visitCounter,
                    viewModel = contentVm,
                    userId = sessionUserId,
                    token = tokenProvider,
                    refreshToken = tokenRefresher,
                    modifier = Modifier.padding(padding),
                    onOpenProfile = { id, name, av -> viewProfile = iq.shaghl.shaghl.dev.data.ProfileResult(id, name ?: "", null, av) },
                )
                3 -> MessagesTabScreen(modifier = Modifier.padding(padding), openRequest = pendingChat, onOpenHandled = { pendingChat = null },
                    onOpenProfile = { id, name, av -> viewProfile = iq.shaghl.shaghl.dev.data.ProfileResult(id, name, null, av) })
                4 -> ProfileTabScreen(
                    strings = strings,
                    language = language,
                    onLanguageChange = onLanguageChange,
                    darkMode = darkMode,
                    onDarkModeChange = onDarkModeChange,
                    visitKey = visitCounter,
                    accountEmail = accountEmail,
                    fetchAccountName = fetchAccountName,
                    onSignOut = onSignOut,
                    token = tokenProvider,
                    refreshToken = tokenRefresher,
                    userId = sessionUserId,
                    onOpenJob = { detailJob = it },
                    onOpenProfile = { id, name, av -> viewProfile = iq.shaghl.shaghl.dev.data.ProfileResult(id, name, null, av) },
                    modifier = Modifier.padding(padding),
                )
        }
        }
        }
    }
}
