package iq.shaghl.shaghl.dev

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.absoluteOffset
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.Image
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.foundation.BorderStroke
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import iq.shaghl.core.ui.SHIMMER_CONTENT_FADE_IN_MS
import iq.shaghl.core.ui.SHIMMER_SWEEP_MS
import iq.shaghl.core.ui.ShaghlIcons
import iq.shaghl.core.ui.ShaghlButtonShape
import iq.shaghl.core.ui.ShaghlErrorState
import iq.shaghl.core.ui.ShimmerPostsCover
import iq.shaghl.shaghl.dev.data.Post
import iq.shaghl.shaghl.dev.data.PostComment
import android.media.MediaMetadataRetriever
import android.widget.MediaController
import android.widget.Toast
import android.widget.VideoView
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Platform tab texts — Arabic only for now (Kurdish/English pending, same as the
 *  old app's platform screen). Centralized so a later localization pass is one edit. */
private object PT {
    const val publish = "نشر"
    const val newPost = "منشور جديد"
    const val postFirst = "انشر أول منشور"
    const val emptyTitle = "المنصة بانتظار أول مشاركة!"
    const val emptyBody = "شارك أفكارك، أعمالك، أو اسأل المجتمع. يمكنك نشر حتى 3 منشورات يومياً."
    const val report = "ابلاغ"
    const val reportTitle = "ابلاغ عن المنشور"
    const val reportPick = "اختر سبب الإبلاغ لمراجعته من قبل الإدارة:"
    const val reportSend = "إرسال البلاغ"
    const val cancel = "إلغاء"
    const val reported = "تم إرسال البلاغ بنجاح. سيراجعه فريق المنصة."
    const val supportIt = "ادعمه"
    const val comments = "تعليق"
    const val commentsTitle = "التعليقات"
    const val noComments = "لا توجد تعليقات بعد. كن أول من يعلّق!"
    const val commentHint = "اكتب تعليقك هنا..."
    const val sendComment = "إرسال التعليق"
    const val commentDeleted = "تم حذف التعليق."
    const val postDeleted = "تم حذف المنشور."
    const val published = "تم النشر بنجاح في المنصة!"
    const val details = "تفاصيل المنشور"
    const val back = "رجوع"
    const val close = "إغلاق"
    const val adminBadge = "إدارة"
    const val postTextHint = "بماذا تفكر؟ شارك تجربتك أو سؤالك مع مجتمع المنصة..."
    fun addMedia() = "إضافة صور أو فيديو (حتى ${PlatformRules.MAX_IMAGES_PER_POST} صور و ${PlatformRules.MAX_VIDEOS_PER_POST} فيديو)"
    const val needContent = "اكتب نصاً أو أضف صوراً/فيديو قبل النشر."
    const val mediaPickFailed = "تعذّرت قراءة الملفات المختارة. جرّب اختيارها مرة أخرى."
    const val editPost = "تعديل المنشور"
    const val copyText = "نسخ النص"
    const val textCopied = "تم نسخ النص."
    const val postEdited = "تم تعديل المنشور."
    const val saveImage = "حفظ الصورة"
    const val saveAllImages = "حفظ الكل"
    const val savedToGallery = "تم الحفظ في المعرض."
    const val saveFailed = "تعذّر الحفظ. حاول مرة أخرى."
    fun savedCount(done: Int, total: Int) = "تم حفظ $done من $total في المعرض."
    const val saveAction = "حفظ"
    const val cancelAction = "إلغاء"
    const val editPostHint = "عدّل نص المنشور..."
    const val savePost = "حفظ المنشور"
    const val addPost = "إضافة منشور"
    const val filterNewest = "الأحدث"
    const val filterAll = "الكل"
    const val filterMostSupported = "الأكثر دعماً"
    const val filterMine = "منشوراتي"
    const val filterSaved = "محفوظاتي"
    const val noMinePosts = "لا توجد منشورات لك بعد."
    const val noSavedPosts = "لا توجد منشورات محفوظة بعد."
    const val postTooLong = "النص طويل جداً: الحد الأقصى 1000 كلمة."
    // 4k (Younis): plain publishing indicator — spinner + this text, NO counters.
    const val publishing = "جاري النشر..."
    const val deletePost = "حذف المنشور"
    const val deleteConfirmTitle = "تأكيد حذف المنشور"
    const val deleteConfirmBody = "هل أنت متأكد من حذف هذا المنشور؟ لا يمكن التراجع."
    const val deleteAction = "حذف"
    const val showMore = "عرض المزيد"
    const val showLess = "عرض أقل"
    const val deleteComment = "حذف التعليق"
    fun remainingToday(remaining: Int) = "المتبقي اليوم: $remaining/${PlatformRules.MAX_DAILY_POSTS}"
    fun remainingForYou(remaining: Int) = "المتبقي لك اليوم: $remaining من ${PlatformRules.MAX_DAILY_POSTS} منشورات"
    fun dailyLimitReached() = "لقد وصلت للحد اليومي (${PlatformRules.MAX_DAILY_POSTS} منشورات في اليوم). يتجدد العداد الساعة 12:00 منتصف الليل بتوقيت العراق."
    fun bannedInPost(word: String) = "لا يمكن النشر: النص يحتوي على كلمة محظورة ($word)."
    fun bannedInComment(word: String) = "يحتوي التعليق على كلمة محظورة ($word). يرجى تعديله."
    fun mediaLimit() = "الحد الأقصى لكل منشور هو ${PlatformRules.MAX_IMAGES_PER_POST} صور و ${PlatformRules.MAX_VIDEOS_PER_POST} فيديو."
    fun attachments(images: Int, videos: Int) = "المرفقات ($images/${PlatformRules.MAX_IMAGES_PER_POST} صور • $videos/${PlatformRules.MAX_VIDEOS_PER_POST} فيديو)"
    val reportReasons = listOf("محتوى غير لائق", "احتيال أو تضليل", "إساءة أو كراهية", "محتوى مكرر (سبام)")
}

private sealed interface PlatformRoute {
    data object Feed : PlatformRoute
    data class Details(val postId: String) : PlatformRoute
    data object Create : PlatformRoute
}

/** منصة — community feed: old app's platform logic (pre-v60) on the new design system. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PostsTabScreen(
    strings: DemoStrings,
    visitKey: Int,
    viewModel: ContentViewModel,
    userId: String,
    token: suspend () -> String?,
    refreshToken: suspend () -> String?,
    modifier: Modifier = Modifier,
    onOpenProfile: (String, String?, String?) -> Unit = { _, _, _ -> },
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbar = remember { SnackbarHostState() }
    val feedback = remember { PlatformFeedback(context) }
    DisposableEffect(Unit) { onDispose { feedback.release() } }

    var route by remember(visitKey) { mutableStateOf<PlatformRoute>(PlatformRoute.Feed) }
    var viewerMedia by remember { mutableStateOf<Pair<List<String>, Int>?>(null) }
    var reportPostId by remember { mutableStateOf<String?>(null) }
    var editPostTarget by remember { mutableStateOf<Post?>(null) }
    var deletePostTarget by remember { mutableStateOf<Post?>(null) }

    // 4f: the system Back arrow/gesture must go one screen back, not exit the app.
    // (The viewer and dialogs are Dialogs and dismiss on Back by themselves.)
    // 4ak: that back navigation fades the closing screen out instead of snapping.
    val routeFade = rememberFadeOutBack()
    val routeFadeAlpha = fadeOutBackAlpha(routeFade.closing)
    BackHandler(enabled = route != PlatformRoute.Feed) { routeFade.begin(280L) { route = PlatformRoute.Feed } }

    var minShimmer by remember(visitKey) { mutableStateOf(!ShimmerSkip.active) }
    LaunchedEffect(visitKey) {
        delay(SHIMMER_SWEEP_MS.toLong())
        minShimmer = false
    }
    LaunchedEffect(visitKey) {
        viewModel.loadPosts(token, refreshToken, userId)
        viewModel.loadPlatformMeta(token, refreshToken, userId)
        viewModel.loadSavedPosts(context, userId)
    }
    val state by viewModel.posts.collectAsStateWithLifecycle()
    val isAdmin by viewModel.isPlatformAdmin.collectAsStateWithLifecycle()
    val usedToday by viewModel.postsUsedToday.collectAsStateWithLifecycle()
    val savedIds by viewModel.savedPostIds.collectAsStateWithLifecycle()
    val remaining = (PlatformRules.MAX_DAILY_POSTS - (usedToday ?: 0)).coerceAtLeast(0)

    fun show(msg: String) = scope.launch { snackbar.showSnackbar(msg) }

    Box(modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).then(slideFadeOutModifier(routeFade.closing))) {
        when (val r = route) {
            PlatformRoute.Feed -> PlatformFeed(
                strings = strings,
                state = state,
                loading = minShimmer || (state.data == null && !state.error),
                visitKey = visitKey,
                isAdmin = isAdmin,
                userId = userId,
                remaining = remaining,
                showRemaining = usedToday != null,
                onRefresh = { viewModel.loadPosts(token, refreshToken, userId, refreshOnly = true) },
                onRetry = { viewModel.loadPosts(token, refreshToken, userId) },
                onOpenPost = { route = PlatformRoute.Details(it) },
                onCreate = { route = PlatformRoute.Create },
                onSupport = { post ->
                    // 4h: sound + haptic only after the server confirms, and only when
                    // support is ADDED — never on un-like (old behavior).
                    viewModel.toggleLike(post.id, userId, token, refreshToken) { liked ->
                        if (liked) feedback.playSupport()
                    }
                },
                onDelete = { post -> deletePostTarget = post },
                onReport = { reportPostId = it },
                onEdit = { editPostTarget = it },
                onOpenMedia = { urls, index -> viewerMedia = urls to index },
                savedIds = savedIds,
                onToggleSave = { viewModel.toggleSavedPost(context, userId, it.id) },
                onOpenProfile = onOpenProfile,
            )
            is PlatformRoute.Details -> {
                val post = state.data?.firstOrNull { it.id == r.postId }
                if (post == null) {
                    LaunchedEffect(Unit) { route = PlatformRoute.Feed }
                } else {
                    PlatformDetails(
                        post = post,
                        viewModel = viewModel,
                        userId = userId,
                        isAdmin = isAdmin,
                        token = token,
                        refreshToken = refreshToken,
                        feedback = feedback,
                        snackbar = snackbar,
                        onBack = { routeFade.begin(280L) { route = PlatformRoute.Feed } },
                        isSaved = post.id in savedIds,
                        onToggleSave = { viewModel.toggleSavedPost(context, userId, post.id) },
                        onDelete = { deletePostTarget = post },
                        onReport = { reportPostId = post.id },
                        onEdit = { editPostTarget = post },
                        onOpenMedia = { urls, index -> viewerMedia = urls to index },
                        onSupport = {
                            viewModel.toggleLike(post.id, userId, token, refreshToken) { liked ->
                                if (liked) feedback.playSupport()
                            }
                        },
                        onOpenProfile = onOpenProfile,
                    )
                }
            }
            PlatformRoute.Create -> Box(Modifier.fillMaxSize().then(smoothEnterModifier())) { PlatformCreate(
                viewModel = viewModel,
                userId = userId,
                token = token,
                refreshToken = refreshToken,
                isAdmin = isAdmin,
                remaining = remaining,
                feedback = feedback,
                snackbar = snackbar,
                onClose = { routeFade.begin(280L) { route = PlatformRoute.Feed } },
                onPublished = {
                    feedback.playPublished()
                    show(PT.published)
                    routeFade.begin(280L) { route = PlatformRoute.Feed }
                },
            ) }
        }

        SnackbarHost(snackbar, Modifier.align(Alignment.BottomCenter))

        viewerMedia?.let { (urls, index) ->
            FullScreenMediaDialog(urls = urls, initialIndex = index, onDismiss = { viewerMedia = null })
        }
        // 4f: edit-post dialog (server allows editing once).
        // 4h: confirmation before ANY post delete (feed menu, details, admin) (Younis).
        deletePostTarget?.let { target ->
            androidx.compose.material3.AlertDialog(
                onDismissRequest = { deletePostTarget = null },
                title = { Text(PT.deleteConfirmTitle, fontWeight = FontWeight.Bold) },
                text = { Text(PT.deleteConfirmBody) },
                confirmButton = {
                    Button(
                        onClick = {
                            deletePostTarget = null
                            scope.launch {
                                viewModel.removePost(token, refreshToken, userId, target.id)
                                    .onSuccess {
                                        show(PT.postDeleted)
                                        if (route is PlatformRoute.Details) route = PlatformRoute.Feed
                                    }
                                    .onFailure { show(describeError(it as? Exception ?: Exception())) }
                            }
                        },
                        shape = ShaghlButtonShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.error,
                            contentColor = MaterialTheme.colorScheme.onError,
                        ),
                    ) { Text(PT.deleteAction) }
                },
                dismissButton = { TextButton(onClick = { deletePostTarget = null }) { Text(PT.cancelAction) } },
            )
        }
        editPostTarget?.let { target ->
            var draft by remember(target.id) { mutableStateOf(target.body.orEmpty()) }
            var saving by remember(target.id) { mutableStateOf(false) }
            AlertDialog(
                onDismissRequest = { if (!saving) editPostTarget = null },
                title = { Text(PT.editPost, fontWeight = FontWeight.Bold) },
                text = {
                    OutlinedTextField(
                        value = draft,
                        onValueChange = { draft = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text(PT.editPostHint) },
                        minLines = 3,
                        shape = RoundedCornerShape(16.dp),
                    )
                },
                confirmButton = {
                    Button(
                        enabled = !saving && draft.isNotBlank(),
                        shape = ShaghlButtonShape,
                        onClick = {
                            saving = true
                            scope.launch {
                                viewModel.editPost(token, refreshToken, target.id, draft)
                                    .onSuccess { saving = false; editPostTarget = null; show(PT.postEdited) }
                                    .onFailure { saving = false; show(describeError(it as? Exception ?: Exception())) }
                            }
                        },
                    ) { Text(PT.saveAction) }
                },
                dismissButton = {
                    TextButton(enabled = !saving, onClick = { editPostTarget = null }) { Text(PT.cancelAction) }
                },
            )
        }
        reportPostId?.let { pid ->
            ReportPostDialog(
                onDismiss = { reportPostId = null },
                onConfirm = { reason ->
                    reportPostId = null
                    scope.launch {
                        viewModel.reportPlatformPost(token, refreshToken, userId, pid, reason)
                            .onSuccess { show(PT.reported) }
                            .onFailure { show(describeError(it as? Exception ?: Exception())) }
                    }
                },
            )
        }
    }
}

// ---------------------------------------------------------------------------
// Feed
// ---------------------------------------------------------------------------

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun PlatformFeed(
    strings: DemoStrings,
    state: ListState<Post>,
    loading: Boolean,
    visitKey: Int,
    isAdmin: Boolean,
    userId: String,
    remaining: Int,
    showRemaining: Boolean,
    onRefresh: () -> Unit,
    onRetry: () -> Unit,
    onOpenPost: (String) -> Unit,
    onCreate: () -> Unit,
    onSupport: (Post) -> Unit,
    onDelete: (Post) -> Unit,
    onReport: (String) -> Unit,
    onEdit: (Post) -> Unit,
    onOpenMedia: (List<String>, Int) -> Unit,
    savedIds: Set<String>,
    onToggleSave: (Post) -> Unit,
    onOpenProfile: (String, String?, String?) -> Unit = { _, _, _ -> },
) {
    Scaffold(
        // 4j: zero content window insets — the parent Scaffold already padded this tab
        // for the status bar, and the default systemBars insets were adding it a SECOND
        // time, leaving an empty strip above the header on device (Younis's 4j shot).
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        // 4n (Younis brief): floating button to create a post (replaces the header button).
        floatingActionButton = {
            androidx.compose.material3.FloatingActionButton(
                onClick = onCreate,
                shape = androidx.compose.foundation.shape.CircleShape,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
            ) {
                Icon(Icons.Rounded.Add, contentDescription = PT.newPost, modifier = Modifier.size(28.dp))
            }
        },
        // 4h: no TopAppBar — a plain header row like the jobs screen (whose title position
        // Younis marked correct). The "المتبقي اليوم" counter pill was removed (UI only;
        // the 3/day limit stays enforced in the composer).
    ) { innerPadding ->
        // 4f: feed filter chips (Younis): الأحدث، الكل (default)، الأكثر دعماً، منشوراتي، محفوظاتي.
        // Client-side on the already-fetched list (no extra server round-trips).
        // 4l (Younis): newest is the DEFAULT filter.
        var feedFilter by remember(visitKey) { mutableStateOf(PlatformFeedFilter.NEWEST) }
        Column(modifier = Modifier.padding(innerPadding)) {
        // Header, same padding as the jobs screen title (horizontal 16, vertical 10).
        // 4j: solid background so scrolled cards can never show through it.
        // 4l (Younis): title style + vertical position IDENTICAL to the jobs tab —
        // same plain headlineSmall (no Bold), and the row aligns to the TOP so the
        // taller add-post button can't push the title's offset down (his video).
        GradientHeader {
            HeaderTitle(strings.tabPlatform, Modifier.padding(vertical = 6.dp))
            if (isAdmin) {
                Spacer(Modifier.width(8.dp))
                AdminBadge()
            }
            Spacer(Modifier.weight(1f))
        }
        Spacer(Modifier.height(GlassHeaderInset))
        PlatformFilterRow(feedFilter) { feedFilter = it }
        Crossfade(
            targetState = loading,
            animationSpec = tween(durationMillis = SHIMMER_CONTENT_FADE_IN_MS),
            label = "posts-cover",
        ) { isLoading ->
            when {
                isLoading -> ShimmerPostsCover(runKey = visitKey)
                state.error -> ShaghlErrorState(
                    message = strings.authErrorNetwork,
                    retryLabel = strings.retryLabel,
                    onRetry = onRetry,
                )
                state.data.isNullOrEmpty() -> PlatformEmptyState(onCreate = onCreate)
                else -> {
                    val shown = remember(state.data, feedFilter, savedIds, userId) {
                        val base = state.data.orEmpty()
                        when (feedFilter) {
                            PlatformFeedFilter.ALL -> base
                            PlatformFeedFilter.NEWEST -> base.sortedByDescending { it.createdAtMillis }
                            PlatformFeedFilter.MOST_SUPPORTED -> base.sortedByDescending { it.likeCount }
                            PlatformFeedFilter.MINE -> base.filter { it.authorId == userId }
                            PlatformFeedFilter.SAVED -> base.filter { it.id in savedIds }
                        }
                    }
                    if (shown.isEmpty()) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text(
                                if (feedFilter == PlatformFeedFilter.SAVED) PT.noSavedPosts else PT.noMinePosts,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    } else PullToRefreshBox(
                        isRefreshing = state.refreshing,
                        onRefresh = onRefresh,
                        modifier = Modifier.fillMaxSize(),
                    ) {
                        LazyColumn(
                            contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 8.dp, bottom = 96.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            items(shown, key = { it.id }) { post ->
                                PostCard(
                                    post = post,
                                    viewerId = userId,
                                    isAdmin = isAdmin,
                                    onCardClick = { onOpenPost(post.id) },
                                    onSupport = { onSupport(post) },
                                    onOpenComments = { onOpenPost(post.id) },
                                    onReport = { onReport(post.id) },
                                    onDelete = { onDelete(post) },
                                    onEdit = { onEdit(post) },
                                    onMediaClick = { index -> onOpenMedia(post.mediaUrls, index) },
                                    isSaved = post.id in savedIds,
                                    onToggleSave = { onToggleSave(post) },
                                    onOpenProfile = onOpenProfile,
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

/** 4f: platform feed filters. 4l order (Younis): الأحدث (default)، الأكثر دعماً، الكل، منشوراتي، محفوظاتي. */
internal enum class PlatformFeedFilter(val label: () -> String) {
    NEWEST({ PT.filterNewest }),
    MOST_SUPPORTED({ PT.filterMostSupported }),
    ALL({ PT.filterAll }),
    MINE({ PT.filterMine }),
    SAVED({ PT.filterSaved }),
}

@Composable
internal fun PlatformEmptyState(onCreate: () -> Unit) {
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
                iq.shaghl.core.ui.ShaghlIcons.Platform,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(44.dp),
            )
        }
        Spacer(Modifier.height(18.dp))
        Text(PT.emptyTitle, style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center)
        Spacer(Modifier.height(8.dp))
        Text(
            PT.emptyBody,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(18.dp))
        Button(onClick = onCreate, shape = ShaghlButtonShape) {
            Text(PT.postFirst, style = MaterialTheme.typography.titleMedium)
        }
    }
}

// ---------------------------------------------------------------------------
// Post card + media grid
// ---------------------------------------------------------------------------

@Composable
internal fun PostCard(
    post: Post,
    viewerId: String,
    isAdmin: Boolean,
    onCardClick: () -> Unit,
    onSupport: () -> Unit,
    onOpenComments: () -> Unit,
    onReport: () -> Unit,
    onDelete: () -> Unit,
    onEdit: () -> Unit,
    onMediaClick: (Int) -> Unit,
    isDetailsMode: Boolean = false,
    isSaved: Boolean = false,
    onToggleSave: () -> Unit = {},
    onOpenProfile: (String, String?, String?) -> Unit = { _, _, _ -> },
) {
    iq.shaghl.core.ui.ShaghlCard {
        Column(
            modifier = Modifier
                .padding(it)
                .then(if (!isDetailsMode) Modifier.clickable(
                    interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                    indication = null,
                    onClick = onCardClick,
                ) else Modifier),
        ) {
            PostCardHead(post, viewerId, isAdmin, onEdit, onDelete, onReport, onMediaClick, isDetailsMode, showAllMedia = isDetailsMode, onOpenProfile = onOpenProfile)
            PostCardActions(post, onSupport, onOpenComments, isSaved, onToggleSave, showReport = post.authorId != viewerId, onReport = onReport)
        }
    }
}

/** The bottom strip of a post card: divider + support/comments/save actions. Extracted
 *  in 4k so the details screen can pin it as a sticky header while the content scrolls. */
@Composable
private fun PostCardActions(
    post: Post,
    onSupport: () -> Unit,
    onOpenComments: () -> Unit,
    isSaved: Boolean,
    onToggleSave: () -> Unit,
    showReport: Boolean = false,
    onReport: () -> Unit = {},
) {
    Column {
        Spacer(Modifier.height(14.dp))
            androidx.compose.material3.HorizontalDivider(
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f),
            )
            Spacer(Modifier.height(8.dp))
            // 4al (Younis, Model 9 without the underline): one inline row, icon + label + count
            // side by side. Counter color never changes on support; only the heart pops to red.
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(22.dp),
            ) {
                InlineActionItem(
                    onClick = onSupport,
                    icon = if (post.likedByMe) ContentIcons.HeartFill else ContentIcons.Heart,
                    iconTint = if (post.likedByMe) iq.shaghl.core.ui.ShaghlColors.LogoBlue else MaterialTheme.colorScheme.primary,
                    label = PT.supportIt,
                    count = post.likeCount,
                    textTint = MaterialTheme.colorScheme.primary,
                    popOnChange = post.likedByMe,
                )
                InlineActionItem(
                    onClick = onOpenComments,
                    icon = ContentIcons.ChatCircle,
                    iconTint = MaterialTheme.colorScheme.primary,
                    label = "تعليق",
                    count = post.commentCount,
                    textTint = MaterialTheme.colorScheme.primary,
                    popOnChange = false,
                )
                Spacer(Modifier.weight(1f))
                if (showReport) {
                    Row(
                        modifier = Modifier.clip(RoundedCornerShape(10.dp)).clickable(onClick = onReport).padding(4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(ContentIcons.Flag, contentDescription = PT.report, modifier = Modifier.size(18.dp), tint = MaterialTheme.colorScheme.error)
                        Spacer(Modifier.width(4.dp))
                        Text(PT.report, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.error)
                    }
                }
                Icon(
                    if (isSaved) ContentIcons.BookmarkFill else ContentIcons.Bookmark,
                    contentDescription = PT.savePost,
                    tint = if (isSaved) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.clip(RoundedCornerShape(10.dp)).clickable(onClick = onToggleSave).padding(4.dp).size(22.dp),
                )
            }
    }
}

/** 4al: inline action item (icon, label, count). When `popOnChange` turns true the icon
 *  pops (1 -> 1.35 -> 1 spring) like the Instagram heart; the text color is constant. */
@Composable
private fun InlineActionItem(
    onClick: () -> Unit,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconTint: Color,
    label: String,
    count: Int,
    textTint: Color,
    popOnChange: Boolean,
) {
    val scale = remember { androidx.compose.animation.core.Animatable(1f) }
    var first by remember { mutableStateOf(true) }
    LaunchedEffect(popOnChange) {
        if (first) { first = false; return@LaunchedEffect }
        if (popOnChange) {
            scale.animateTo(1.4f, androidx.compose.animation.core.tween(110))
            scale.animateTo(1f, androidx.compose.animation.core.spring(dampingRatio = 0.45f, stiffness = 500f))
        } else scale.snapTo(1f)
    }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .clickable(
                interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                indication = null,
                onClick = onClick,
            )
            .padding(vertical = 4.dp),
    ) {
        Icon(icon, contentDescription = label, tint = iconTint,
            modifier = Modifier.size(24.dp).graphicsLayer { scaleX = scale.value; scaleY = scale.value })
        Spacer(Modifier.width(5.dp))
        Text(label, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = textTint)
        Spacer(Modifier.width(4.dp))
        Text("$count", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = textTint)
    }
}

/** The upper content of a post card: author row + three-dots menu, the body text with
 *  the 500-char collapse toggle, and the media grid. Extracted in 4j so the details
 *  screen can collapse it behind the pinned action row. */
@Composable
private fun PostCardHead(
    post: Post,
    viewerId: String,
    isAdmin: Boolean,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onReport: () -> Unit,
    onMediaClick: (Int) -> Unit,
    isDetailsMode: Boolean,
    showAllMedia: Boolean,
    // 4k: external expansion control for the pinned+capped details card. When
    // bodyExpanded is non-null the internal 500-char collapse + toggle are skipped —
    // the caller caps the preview to cappedBodyLines and renders its own toggle.
    bodyExpanded: Boolean? = null,
    cappedBodyLines: Int = 4,
    onOpenProfile: (String, String?, String?) -> Unit = { _, _, _ -> },
    // 4l: collapsed-details media control. -1 (default) = the normal square grid;
    // 0 = media hidden entirely (too tight — keyboard open); >0 = a compact
    // fixed-height grid of 3 columns x rows, so the capped card never clips a tile
    // mid-row (the device overlap Younis reported).
    detailsMediaRows: Int = -1,
    detailsMediaRowHeight: androidx.compose.ui.unit.Dp = 72.dp,
    // 4l (Younis): عرض المزيد/عرض أقل applies to the TEXT ONLY — rendered under the
    // text and only when the text is actually cut. The caller owns the expand state.
    onToggleBody: () -> Unit = {},
) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.clickable(enabled = post.authorId != null) { onOpenProfile(post.authorId!!, post.authorName, post.authorAvatarUrl) }) {
                PlatformAvatar(post.authorName, post.authorAvatarUrl, 44)
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        post.authorName.orEmpty(),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (post.authorIsAdmin) {
                        Spacer(Modifier.width(6.dp))
                        AdminBadge()
                    }
                }
                Text(
                    PlatformRules.formatBaghdadFull(post.createdAtMillis),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            // 4f: three-dots menu (edit / delete / copy text / report).
            // The red report option is hidden from the post owner.
            PostActionsMenu(post, viewerId, isAdmin, onEdit, onDelete, onReport)
        }
        if (!post.body.isNullOrBlank()) {
            Spacer(Modifier.height(12.dp))
            val fullBody = post.body
            if (bodyExpanded == null) {
                // 4i: long posts collapse to the first 500 chars with عرض المزيد / عرض أقل
                // (Younis) — in the feed AND whole (uncapped) cards.
                var localExpanded by remember(post.id) { mutableStateOf(false) }
                val collapsed = fullBody.length > 500 && !localExpanded && !isDetailsMode
                Text(
                    if (collapsed) fullBody.take(500).trimEnd() + "…" else fullBody,
                    style = MaterialTheme.typography.bodyLarge,
                )
                if (fullBody.length > 500 && !isDetailsMode) {
                    Text(
                        if (collapsed) PT.showMore else PT.showLess,
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { localExpanded = !localExpanded }
                            .padding(vertical = 4.dp),
                    )
                }
            } else {
                // 4l (Younis): عرض المزيد/عرض أقل is a TEXT-ONLY toggle — it sits under
                // the text (never over the images) and appears only when the text is
                // actually cut by the line cap (real truncation, not a length guess).
                var textCut by remember(post.id) { mutableStateOf(false) }
                Text(
                    fullBody,
                    style = MaterialTheme.typography.bodyLarge,
                    maxLines = if (bodyExpanded) Int.MAX_VALUE else cappedBodyLines,
                    overflow = TextOverflow.Ellipsis,
                    onTextLayout = { if (!bodyExpanded) textCut = it.hasVisualOverflow },
                )
                if (bodyExpanded || textCut) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)),
                        modifier = Modifier.padding(top = 6.dp),
                    ) {
                        Text(
                            if (bodyExpanded) PT.showLess else PT.showMore,
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable { onToggleBody() }
                                .padding(horizontal = 10.dp, vertical = 4.dp),
                        )
                    }
                }
            }
        }
        if (post.mediaUrls.isNotEmpty() && detailsMediaRows != 0) {
            Spacer(Modifier.height(12.dp))
            if (detailsMediaRows > 0) {
                DetailsMediaGrid(post.mediaUrls, detailsMediaRows, detailsMediaRowHeight, onMediaClick)
            } else {
                SquareMediaGrid(mediaList = post.mediaUrls, showAll = showAllMedia, onMediaClick = onMediaClick)
            }
        }
}

/** 4l (Younis): compact media grid for the pinned details card — 3 columns x up to
 *  2 rows ("زيد المنشور 6 صور +3" = grid 3×2, "+N" on the 6th tile, tap opens the
 *  viewer with all media). Fixed row height so the capped card never clips mid-tile. */
@Composable
private fun DetailsMediaGrid(mediaList: List<String>, rows: Int, rowHeight: androidx.compose.ui.unit.Dp, onMediaClick: (Int) -> Unit) {
    val visible = mediaList.take(rows * 3)
    val overflow = (mediaList.size - visible.size).coerceAtLeast(0)
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        visible.chunked(3).forEachIndexed { rowIndex, rowItems ->
            Row(modifier = Modifier.fillMaxWidth().height(rowHeight), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                rowItems.forEachIndexed { colIndex, url ->
                    val flatIndex = rowIndex * 3 + colIndex
                    val isOverflowTile = overflow > 0 && flatIndex == visible.lastIndex
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .clickable { onMediaClick(flatIndex) },
                        contentAlignment = Alignment.Center,
                    ) {
                        if (isVideoUrl(url)) {
                            VideoThumbnail(url = url, modifier = Modifier.fillMaxSize())
                            Box(
                                modifier = Modifier.size(32.dp).clip(CircleShape).background(Color.Black.copy(alpha = 0.65f)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(Icons.Filled.PlayArrow, contentDescription = "فيديو", tint = Color.White, modifier = Modifier.size(22.dp))
                            }
                        } else {
                            AsyncImage(
                                model = url,
                                contentDescription = null,
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop,
                            )
                        }
                        if (isOverflowTile) {
                            Box(
                                modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.6f)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    "+$overflow",
                                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White,
                                )
                            }
                        }
                    }
                }
                repeat(3 - rowItems.size) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

/** 4l: compact single-row media strip for the pinned (collapsed) details card —
 *  first 3 tiles at a FIXED height (never clipped mid-tile), "+N" overlay on the
 *  third, tap opens the viewer with all media. */
@Composable
private fun DetailsMediaStrip(mediaList: List<String>, height: androidx.compose.ui.unit.Dp, onMediaClick: (Int) -> Unit) {
    val visible = mediaList.take(3)
    val overflow = (mediaList.size - 3).coerceAtLeast(0)
    Row(
        modifier = Modifier.fillMaxWidth().height(height),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        visible.forEachIndexed { index, url ->
            val isOverflowTile = index == visible.lastIndex && overflow > 0
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .clickable { onMediaClick(index) },
                contentAlignment = Alignment.Center,
            ) {
                if (isVideoUrl(url)) {
                    VideoThumbnail(url = url, modifier = Modifier.fillMaxSize())
                    Box(
                        modifier = Modifier.size(32.dp).clip(CircleShape).background(Color.Black.copy(alpha = 0.65f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Filled.PlayArrow, contentDescription = "فيديو", tint = Color.White, modifier = Modifier.size(22.dp))
                    }
                } else {
                    AsyncImage(
                        model = url,
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop,
                    )
                }
                if (isOverflowTile) {
                    Box(
                        modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.6f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            "+$overflow",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = Color.White,
                        )
                    }
                }
            }
        }
    }
}

/** 4f: three-dots menu on a post card. Owner: edit + delete. Admin: delete.
 *  Everyone (except owner): report (red). Copy text: everyone when the post has text. */
@Composable
private fun PostActionsMenu(
    post: Post,
    viewerId: String,
    isAdmin: Boolean,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onReport: () -> Unit,
) {
    val isOwn = post.authorId != null && post.authorId == viewerId
    val ctx = LocalContext.current
    val clipboard = LocalClipboardManager.current
    var open by remember { mutableStateOf(false) }
    Box {
        IconButton(onClick = { open = true }, modifier = Modifier.size(36.dp)) {
            Icon(
                Icons.Filled.MoreVert,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp),
            )
        }
        if (open) ActionMenuDialog(
            items = buildList {
                if (isOwn) add(ActionMenuItem(PT.editPost) { onEdit() })
                if (isOwn || isAdmin) add(ActionMenuItem(PT.deletePost) { onDelete() })
                if (!post.body.isNullOrBlank()) add(ActionMenuItem(PT.copyText) {
                    clipboard.setText(AnnotatedString(post.body))
                    Toast.makeText(ctx, PT.textCopied, Toast.LENGTH_SHORT).show()
                })
                if (!isOwn) add(ActionMenuItem(PT.report, danger = true) { onReport() })
            },
            onDismiss = { open = false },
        )
    }
}

@Composable
private fun SupportActionButton(isSupported: Boolean, count: Int, onClick: () -> Unit) {
    // 4j (Younis's final word): like/unlike toggle STAYS as in 4i, but the style switch
    // must be INSTANT — a plain Surface with no color animation and no ripple, so
    // un-liking never shows the fading light shade/flash he disliked. The liked look is
    // unchanged: solid primary fill + filled heart.
    // 4q (Younis): pressing ادعمه smoothly fills with a primary-tinted color like the
    // HAKAM segment selection (no check mark). The fill animates IN (~260ms); un-liking
    // stays instant (no fading shade).
    // 4s (Younis): idle = unfilled heart with the same outline as the comments button;
    // pressed = smooth fill (260ms) with the solid brand blue, white content, no check mark.
    // Un-supporting is instant (no fading shade).
    // 4w (Younis picked mockup 5, floating chips): white pill with a soft shadow. Idle = blue
    // outline heart, liked = filled red heart. Un-supporting stays instant.
    // 4ai (Younis): a supported post fills heart + label + count with the identity blue, not red.
    val tint = MaterialTheme.colorScheme.primary
    // 4aj: counter back under the label; heart and comment icon balanced at 26dp.
    StackedActionChip(
        onClick = onClick,
        icon = if (isSupported) ContentIcons.HeartFill else ContentIcons.Heart,
        label = PT.supportIt,
        count = count,
        tint = tint,
        contentDescription = PT.supportIt,
        iconSize = 26.dp,
    )
}

/** 4ai (Younis): flat action item — icon on top, its label under it. 4aj: the counter
 *  sits under each item again, and the two items stand ~1cm apart (see PostCardActions). */
@Composable
private fun StackedActionChip(
    onClick: () -> Unit,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    count: Int,
    tint: Color,
    contentDescription: String?,
    iconSize: androidx.compose.ui.unit.Dp = 26.dp,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(
                interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                indication = null,
                onClick = onClick,
            )
            .padding(vertical = 4.dp),
    ) {
        Icon(icon, contentDescription = contentDescription, modifier = Modifier.size(iconSize), tint = tint)
        Spacer(Modifier.height(2.dp))
        Text(label, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = tint)
        Text("($count)", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = tint)
    }
}

/** 4w: the floating white chip used by the post action bar. */
@Composable
private fun FloatChip(onClick: () -> Unit, padH: androidx.compose.ui.unit.Dp = 14.dp, content: @Composable androidx.compose.foundation.layout.RowScope.() -> Unit) {
    Surface(
        shape = RoundedCornerShape(50),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 4.dp,
        modifier = Modifier.clip(RoundedCornerShape(50)).clickable(
            interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
            indication = null,
            onClick = onClick,
        ),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = padH, vertical = 9.dp), content = content)
    }
}

/** 4h: video thumbnail — grabs a frame (at 1s) off the UI thread; dark fallback behind
 *  the play overlay while it loads or if extraction fails. */
@Composable
private fun VideoThumbnail(url: String, modifier: Modifier = Modifier) {
    var frame by remember(url) { mutableStateOf<android.graphics.Bitmap?>(null) }
    LaunchedEffect(url) {
        withContext(Dispatchers.IO) {
            try {
                val retriever = MediaMetadataRetriever()
                retriever.setDataSource(url, HashMap<String, String>())
                frame = retriever.getFrameAtTime(1_000_000)
                retriever.release()
            } catch (_: Exception) { /* fallback stays */ }
        }
    }
    val bmp = frame
    if (bmp != null) {
        Image(
            bitmap = bmp.asImageBitmap(),
            contentDescription = null,
            modifier = modifier,
            contentScale = ContentScale.Crop,
        )
    } else {
        Box(modifier = modifier.background(Color(0xFF1B1B1F)))
    }
}

private fun isVideoUrl(url: String): Boolean {
    val u = url.substringBefore('?').lowercase()
    return u.endsWith(".mp4") || u.endsWith(".mov") || u.endsWith(".webm") || u.endsWith(".3gp")
}

@Composable
private fun SquareMediaGrid(mediaList: List<String>, showAll: Boolean, onMediaClick: (Int) -> Unit) {
    // Feed (4b spec): up to 6 square thumbnails (3x2); the 6th carries "+N" (total-6).
    val visibleItems = if (showAll) mediaList else mediaList.take(6)
    val overflowCount = if (showAll) 0 else (mediaList.size - 6).coerceAtLeast(0)
    val columns = when (visibleItems.size) {
        1 -> 1
        2 -> 2
        else -> 3
    }
    val rows = visibleItems.chunked(columns)
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        rows.forEachIndexed { rowIndex, rowItems ->
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                rowItems.forEachIndexed { colIndex, url ->
                    val flatIndex = rowIndex * columns + colIndex
                    val isLastOverflowTile = !showAll && overflowCount > 0 && flatIndex == visibleItems.lastIndex
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(1f)
                            .clip(RoundedCornerShape(16.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .clickable { onMediaClick(flatIndex) },
                        contentAlignment = Alignment.Center,
                    ) {
                        if (isVideoUrl(url)) {
                            // 4h: extract a real frame for the thumbnail (was a bare gray box).
                            VideoThumbnail(url = url, modifier = Modifier.fillMaxSize())
                            Box(
                                modifier = Modifier.size(40.dp).clip(CircleShape).background(Color.Black.copy(alpha = 0.65f)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(Icons.Filled.PlayArrow, contentDescription = "فيديو", tint = Color.White, modifier = Modifier.size(26.dp))
                            }
                        } else {
                            AsyncImage(
                                model = url,
                                contentDescription = null,
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop,
                            )
                        }
                        if (isLastOverflowTile) {
                            Box(
                                modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.6f)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    "+$overflowCount",
                                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White,
                                )
                            }
                        }
                    }
                }
                repeat(columns - rowItems.size) {
                    Spacer(modifier = Modifier.weight(1f).aspectRatio(1f))
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------
// Details + comments
// ---------------------------------------------------------------------------

/** 4s: bottom padding the app Scaffold gives tab content (app bar + nav). The bar now stays
 *  composed while the keyboard is open (no pop-in on keyboard close = no card shake). */
internal val LocalAppBottomInset = androidx.compose.runtime.compositionLocalOf { 0.dp }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun PlatformDetails(
    post: Post,
    viewModel: ContentViewModel,
    userId: String,
    isAdmin: Boolean,
    token: suspend () -> String?,
    refreshToken: suspend () -> String?,
    feedback: PlatformFeedback,
    snackbar: SnackbarHostState,
    onBack: () -> Unit,
    isSaved: Boolean,
    onToggleSave: () -> Unit,
    onDelete: () -> Unit,
    onReport: () -> Unit,
    onEdit: () -> Unit,
    onOpenMedia: (List<String>, Int) -> Unit,
    onSupport: () -> Unit,
    onOpenProfile: (String, String?, String?) -> Unit = { _, _, _ -> },
) {
    val scope = rememberCoroutineScope()
    var commentDraft by remember { mutableStateOf("") }
    val focusManager = LocalFocusManager.current
    val keyboard = LocalSoftwareKeyboardController.current
    val commentsState by viewModel.postComments.collectAsStateWithLifecycle()
    LaunchedEffect(post.id) { viewModel.loadComments(token, refreshToken, post.id) }

    fun show(msg: String) = scope.launch { snackbar.showSnackbar(msg) }

    Scaffold(
        modifier = smoothEnterModifier(),
        // 4j: zero content window insets — parent Scaffold already handles the status
        // bar; the defaults doubled it and pushed the header down (Younis's 4j shot).
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        // 4i: no TopAppBar (it left a big empty gap above the title) — a tight header row
        // like the jobs screen instead, inside the content below.
        bottomBar = {
            // 4f: compact, consistent bar. With the keyboard CLOSED the lift is zero and the
            // bar sits right above the app bottom bar. With the keyboard OPEN the app bottom
            // bar hides (MainActivity) and the lift (ime minus system nav) puts the bar
            // exactly on top of the keyboard with zero gap.
            val insetDensity = LocalDensity.current
            val imeBottom = WindowInsets.ime.getBottom(insetDensity)
            val appBottomInset = LocalAppBottomInset.current
            val keyboardLift = with(insetDensity) { (imeBottom - appBottomInset.roundToPx()).coerceAtLeast(0).toDp() }
            Surface(
                tonalElevation = 2.dp,
                modifier = Modifier.fillMaxWidth().padding(bottom = keyboardLift),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f)) {
                        OutlinedTextField(
                            value = commentDraft,
                            // 4av (Younis): cap at the DB limit so the raw 400 never happens.
                            onValueChange = { if (it.length <= COMMENT_MAX_LEN) commentDraft = it },
                            placeholder = { Text(PT.commentHint) },
                            maxLines = 3,
                            shape = RoundedCornerShape(20.dp),
                        )
                        // 4av: live counter, only near the cap so it stays out of the way.
                        if (commentDraft.length >= COMMENT_MAX_LEN - 50) {
                            Text(
                                "${commentDraft.length}/$COMMENT_MAX_LEN",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (commentDraft.length >= COMMENT_MAX_LEN) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(top = 2.dp, start = 12.dp),
                            )
                        }
                    }
                    Spacer(Modifier.width(8.dp))
                    FilledIconButton(
                        onClick = {
                            val text = commentDraft.trim()
                            if (text.isEmpty()) return@FilledIconButton
                            PlatformRules.findBannedWord(text)?.let { show(PT.bannedInComment(it)); return@FilledIconButton }
                            scope.launch {
                                viewModel.addPostComment(token, refreshToken, userId, post.id, text)
                                    .onSuccess {
                                        feedback.playComment()
                                        commentDraft = ""
                                        focusManager.clearFocus(force = true)
                                        keyboard?.hide()
                                    }
                                    .onFailure { show(describeError(it as? Exception ?: Exception())) }
                            }
                        },
                        // 4f: always blue/active (the grey disabled look read as broken); an
                        // empty draft is a no-op instead of disabling the button.
                        enabled = true,
                        modifier = Modifier.size(48.dp),
                    ) {
                        // 4g: paper plane pointing UP inside the blue circle (Younis);
                        // the globe + plus overlay was removed.
                        Icon(
                            ContentIcons.PaperPlane,
                            contentDescription = PT.sendComment,
                            modifier = Modifier.size(20.dp).rotate(-45f),
                        )
                    }
                }
            }
        },
    ) { innerPadding ->
        // 4k FINAL (Younis): the card stays PINNED at the top, but its height is
        // capped so at least 3 comments are always visible below it; only the comments
        // scroll. Tall content fits inside the cap: the text preview is line-capped and
        // the media grid shrinks to one row (3 tiles + "+N"); the "عرض المزيد" pill
        // expands the card temporarily (full text + full grid, internally scrollable)
        // and "عرض أقل" collapses it back. The action row is always visible.
        Column(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
        PostDetailsHeader(onBack)
        // Shared comment items for both layouts. In these lists each item adds its own
        // top gap (the long-post list uses spacedBy(0) so the two card halves touch).
        val commentItems: LazyListScope.() -> Unit = {
            val comments = commentsState.data
            when {
                comments == null && !commentsState.error -> item(key = "comments_loading") {
                    Text("...", color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(vertical = 16.dp))
                }
                commentsState.error -> item(key = "comments_error") {
                    Box(modifier = Modifier.padding(top = 12.dp)) {
                        TextButton(onClick = { viewModel.loadComments(token, refreshToken, post.id) }) { Text("أعد المحاولة") }
                    }
                }
                comments.isNullOrEmpty() -> item(key = "comments_empty") {
                    Text(
                        PT.noComments,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 12.dp, bottom = 16.dp),
                    )
                }
                else -> items(comments, key = { it.id }) { comment ->
                    Box(modifier = Modifier.padding(top = 12.dp)) {
                        CommentRow(
                            comment = comment,
                            canDelete = isAdmin || comment.authorId == userId,
                            onOpenProfile = onOpenProfile,
                            onDelete = {
                                // Old bug fix kept: hide keyboard BEFORE deleting.
                                focusManager.clearFocus(force = true)
                                keyboard?.hide()
                                scope.launch {
                                    viewModel.deletePostComment(token, refreshToken, post.id, comment.id)
                                        .onSuccess { show(PT.commentDeleted) }
                                        .onFailure { show(describeError(it as? Exception ?: Exception())) }
                                }
                            },
                        )
                    }
                }
            }
        }
        // 4o: ONE scrolling list (full post with all square thumbnails, then comments).
        // The comment box is the pinned bottomBar, lifted above the keyboard, so nothing
        // can be crushed or overlapped at any height.
        LazyColumn(
            modifier = Modifier.fillMaxWidth().weight(1f),
            contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 4.dp, bottom = 24.dp),
        ) {
            item(key = "post_card") {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        PostCardHead(
                            post, userId, isAdmin, onEdit, onDelete, onReport,
                            { index -> onOpenMedia(post.mediaUrls, index) },
                            isDetailsMode = true,
                            showAllMedia = true,
                            onOpenProfile = onOpenProfile,
                        )
                        PostCardActions(post, onSupport, {}, isSaved, onToggleSave, showReport = post.authorId != userId, onReport = onReport)
                    }
                }
            }
            item(key = "comments_title") {
                Text(
                    "${PT.commentsTitle} (${post.commentCount})",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    modifier = Modifier.padding(top = 16.dp, bottom = 2.dp),
                )
            }
            commentItems()
        }
        }
    }
}

@Composable
private fun CommentRow(comment: PostComment, canDelete: Boolean, onDelete: () -> Unit, onOpenProfile: (String, String?, String?) -> Unit = { _, _, _ -> }) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.Top) {
            Box(Modifier.clickable(enabled = comment.authorId != null) { onOpenProfile(comment.authorId!!, comment.authorName, comment.authorAvatarUrl) }) { PlatformAvatar(comment.authorName, comment.authorAvatarUrl, 36) }
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        comment.authorName.orEmpty(),
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    )
                    if (comment.authorIsAdmin) {
                        Spacer(Modifier.width(6.dp))
                        AdminBadge()
                    }
                    Spacer(Modifier.width(6.dp))
                    Text(
                        PlatformRules.formatBaghdadCompact(comment.createdAtMillis),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Spacer(Modifier.height(4.dp))
                Text(comment.body, style = MaterialTheme.typography.bodyMedium)
            }
            if (canDelete) {
                IconButton(onClick = onDelete, modifier = Modifier.size(32.dp)) {
                    Icon(
                        Icons.Outlined.Delete,
                        contentDescription = PT.deleteComment,
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------
// Create post
// ---------------------------------------------------------------------------

private data class PickedMedia(val uri: android.net.Uri, val isVideo: Boolean)

/** 4d: read a picked media item for upload. Big camera photos are downscaled to max 1600px JPEG
 *  so reading 9 of them into memory cannot OOM the app; videos pass through as-is. Falls back to
 *  the raw bytes when decoding fails. */
private fun readMediaForUpload(context: android.content.Context, pm: PickedMedia): Pair<ByteArray, String> {
    val resolver = context.contentResolver
    val mime = try { resolver.getType(pm.uri) } catch (_: Exception) { null } ?: if (pm.isVideo) "video/mp4" else "image/jpeg"
    fun rawBytes(): ByteArray = resolver.openInputStream(pm.uri)?.use { it.readBytes() } ?: ByteArray(0)
    if (pm.isVideo) return rawBytes() to mime
    val bounds = android.graphics.BitmapFactory.Options().apply { inJustDecodeBounds = true }
    try {
        resolver.openInputStream(pm.uri)?.use { android.graphics.BitmapFactory.decodeStream(it, null, bounds) }
    } catch (_: Exception) { }
    val w = bounds.outWidth
    val h = bounds.outHeight
    if (w <= 0 || h <= 0) return rawBytes() to mime
    var sample = 1
    while (w / sample > 1600 || h / sample > 1600) sample *= 2
    val opts = android.graphics.BitmapFactory.Options().apply { inSampleSize = sample }
    val bmp = try {
        resolver.openInputStream(pm.uri)?.use { android.graphics.BitmapFactory.decodeStream(it, null, opts) }
    } catch (_: Exception) { null } ?: return rawBytes() to mime
    val out = java.io.ByteArrayOutputStream()
    bmp.compress(android.graphics.Bitmap.CompressFormat.JPEG, 88, out)
    bmp.recycle()
    return out.toByteArray() to "image/jpeg"
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun PlatformCreate(
    viewModel: ContentViewModel,
    userId: String,
    token: suspend () -> String?,
    refreshToken: suspend () -> String?,
    isAdmin: Boolean,
    remaining: Int,
    feedback: PlatformFeedback,
    snackbar: SnackbarHostState,
    onClose: () -> Unit,
    onPublished: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var postText by remember { mutableStateOf("") }
    var selected by remember { mutableStateOf<List<PickedMedia>>(emptyList()) }
    var busy by remember { mutableStateOf(false) }

    val imageCount = selected.count { !it.isVideo }
    val videoCount = selected.count { it.isVideo }

    fun show(msg: String) = scope.launch { snackbar.showSnackbar(msg) }

    // 4e: ONE add-media button (Younis). Primary: the system photo picker (gallery UI) with
    // ImageAndVideo so both images and videos show. Fallback when no photo picker exists on the
    // device: ACTION_OPEN_DOCUMENT multi-select (may show the Files UI on some devices) — still
    // functional, never crashes. 4d guards kept: guarded callback, best-effort persistable
    // permission, selection capped to the remaining slots.
    fun acceptPicked(uris: List<android.net.Uri>) {
        if (uris.isEmpty()) return
        try {
            var curImages = selected.count { !it.isVideo }
            var curVideos = selected.count { it.isVideo }
            val accepted = ArrayList<PickedMedia>()
            var hitLimit = false
            for (uri in uris) {
                try {
                    context.contentResolver.takePersistableUriPermission(uri, android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION)
                } catch (_: Exception) { }
                val mime = try { context.contentResolver.getType(uri).orEmpty() } catch (_: Exception) { "" }
                val isVideo = mime.startsWith("video/")
                if (isVideo) {
                    if (curVideos < PlatformRules.MAX_VIDEOS_PER_POST) { curVideos++; accepted.add(PickedMedia(uri, true)) } else hitLimit = true
                } else {
                    if (curImages < PlatformRules.MAX_IMAGES_PER_POST) { curImages++; accepted.add(PickedMedia(uri, false)) } else hitLimit = true
                }
            }
            selected = selected + accepted
            if (hitLimit) show(PT.mediaLimit())
        } catch (e: Exception) {
            show(PT.mediaPickFailed)
        }
    }

    val galleryPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickMultipleVisualMedia(PlatformRules.MAX_IMAGES_PER_POST + PlatformRules.MAX_VIDEOS_PER_POST),
    ) { uris: List<android.net.Uri> -> acceptPicked(uris) }
    val documentsPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenMultipleDocuments(),
    ) { uris: List<android.net.Uri> -> acceptPicked(uris) }

    fun openMediaPicker() {
        try {
            if (ActivityResultContracts.PickVisualMedia.isPhotoPickerAvailable(context)) {
                galleryPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo))
            } else {
                documentsPicker.launch(arrayOf("image/*", "video/*"))
            }
        } catch (e: Exception) {
            // Extremely defensive: a launch itself must never crash the screen.
            try {
                documentsPicker.launch(arrayOf("image/*", "video/*"))
            } catch (_: Exception) {
                show(PT.mediaPickFailed)
            }
        }
    }

    fun publish() {
        // 4k: no double publish — a second tap while busy is ignored (the button is also
        // disabled and the overlay blocks touches, this is the belt-and-braces guard).
        if (busy) return
        val text = postText.trim()
        if (text.isEmpty() && selected.isEmpty()) { show(PT.needContent); return }
        PlatformRules.findBannedWord(text)?.let { show(PT.bannedInPost(it)); return }
        if (imageCount > PlatformRules.MAX_IMAGES_PER_POST || videoCount > PlatformRules.MAX_VIDEOS_PER_POST) { show(PT.mediaLimit()); return }
        if (remaining <= 0) { show(PT.dailyLimitReached()); return }
        // 4e: server rejects bodies over 1000 words — check client-side first.
        val wordCount = text.split(Regex("\\s+")).count { it.isNotEmpty() }
        if (wordCount > PlatformRules.MAX_POST_WORDS) { show(PT.postTooLong); return }
        busy = true
        scope.launch {
            // 4d: guard the whole coroutine — an uncaught exception here (expired URI permission,
            // unreadable file, OOM while reading) crashed the app instead of showing an error.
            try {
                val media = selected.map { pm -> readMediaForUpload(context, pm) }
                viewModel.publishPost(token, refreshToken, userId, text.ifBlank { null }, media, onProgress = { _, _ -> })
                    .onSuccess { busy = false; onPublished() }
                    .onFailure { busy = false; show(describeError(it as? Exception ?: Exception())) }
            } catch (e: Exception) {
                busy = false
                show(describeError(e))
            }
        }
    }

    Scaffold(
        // 4j: zero content window insets — same doubled-status-bar fix as the other
        // platform screens (parent already applies the inset once).
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
    ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
        Column(
            modifier = Modifier.fillMaxSize(),
        ) {
        // 4i: tight jobs-style header row (no TopAppBar = no empty gap above the title).
        // 4j: solid background so scrolled form content can never show through it.
        Row(
            modifier = Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.background).padding(start = 4.dp, end = 16.dp, top = 2.dp, bottom = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onClose) {
                Icon(Icons.Default.Close, contentDescription = PT.close)
            }
            Spacer(Modifier.width(4.dp))
            Text(PT.newPost, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Spacer(Modifier.weight(1f))
            // 4k (Younis): publish is a SOLID filled blue rectangle with 15% corners,
            // same blue + white label as the "+ إضافة منشور" button (was a thin outlined
            // pill that only filled once there was content). publish() itself still
            // validates empties, limits and banned words.
            // 4p (Younis): rounded RECTANGLE (8dp corners); the BOX is 40% smaller than 4o
            // (94x44dp -> ~56x26dp); the label keeps its 17sp size.
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    // 4au (Younis): move the publish button ~16dp down and ~16dp toward
                    // the physical right (RTL end padding = physical left side space).
                    .padding(top = 16.dp, end = 16.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(enabled = !busy) { publish() },
            ) {
                Box(modifier = Modifier.height(34.dp).padding(horizontal = 23.dp), contentAlignment = Alignment.Center) {
                    Text(
                        PT.publish,
                        style = MaterialTheme.typography.labelLarge.copy(fontSize = 17.sp, lineHeight = 17.sp),
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onPrimary,
                    )
                }
            }
        }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
        ) {
            if (remaining <= 0) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.errorContainer,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.Info, contentDescription = null, tint = MaterialTheme.colorScheme.onErrorContainer)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            PT.dailyLimitReached(),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
            }

            OutlinedTextField(
                value = postText,
                onValueChange = { postText = it },
                modifier = Modifier.fillMaxWidth().heightIn(min = 160.dp),
                placeholder = { Text(PT.postTextHint) },
                shape = RoundedCornerShape(16.dp),
            )

            Spacer(Modifier.height(16.dp))

            if (selected.isNotEmpty()) {
                Text(
                    PT.attachments(imageCount, videoCount),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    // 4d: index in the key — picking the same image twice must not crash the LazyRow.
                    itemsIndexed(selected, key = { index, media -> "$index:${media.uri}" }) { _, media ->
                        Box(modifier = Modifier.size(96.dp).clip(RoundedCornerShape(16.dp))) {
                            AsyncImage(
                                model = media.uri,
                                contentDescription = null,
                                modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surfaceVariant),
                                contentScale = ContentScale.Crop,
                            )
                            if (media.isVideo) {
                                Box(
                                    modifier = Modifier.align(Alignment.Center).size(32.dp).clip(CircleShape).background(Color.Black.copy(alpha = 0.65f)),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(Icons.Filled.PlayArrow, contentDescription = "فيديو", tint = Color.White, modifier = Modifier.size(20.dp))
                                }
                            }
                            IconButton(
                                onClick = { selected = selected.filterNot { it.uri == media.uri } },
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(4.dp)
                                    .size(24.dp)
                                    .background(Color.Black.copy(alpha = 0.65f), CircleShape),
                            ) {
                                Icon(Icons.Default.Close, contentDescription = "إزالة", tint = Color.White, modifier = Modifier.size(14.dp))
                            }
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))
            }

            // 4e: one gallery button for images and videos together.
            OutlinedButton(
                onClick = ::openMediaPicker,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                contentPadding = PaddingValues(vertical = 14.dp),
            ) {
                Icon(ContentIcons.ImagesSquare, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(PT.addMedia())
            }
        }
        // 4e/4k: publishing overlay — spinner + plain "جاري النشر..." text (Younis: no
        // numeric counters); blocks touches while busy so publish can't be tapped twice.
        if (busy) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.45f))
                    .clickable(enabled = true, onClick = {}),
                contentAlignment = Alignment.Center,
            ) {
                Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surface) {
                    Column(
                        modifier = Modifier.padding(horizontal = 28.dp, vertical = 20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        CircularProgressIndicator()
                        Spacer(Modifier.height(12.dp))
                        Text(PT.publishing, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }
        }
        }
    }
}

// ---------------------------------------------------------------------------
// Full-screen viewer, report dialog, shared bits
// ---------------------------------------------------------------------------

@Composable
private fun FullScreenMediaDialog(urls: List<String>, initialIndex: Int, onDismiss: () -> Unit) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        val pagerState = rememberPagerState(initialPage = initialIndex.coerceIn(0, urls.lastIndex), pageCount = { urls.size })
        Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {
            HorizontalPager(state = pagerState, modifier = Modifier.fillMaxSize()) { page ->
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    val pageUrl = urls[page]
                    if (isVideoUrl(pageUrl)) {
                        // 4h: real video playback (was a broken AsyncImage = gray screen).
                        // Plain platform VideoView + MediaController — no new dependency.
                        AndroidView(
                            factory = { ctx ->
                                VideoView(ctx).apply {
                                    val mc = MediaController(ctx)
                                    mc.setAnchorView(this)
                                    setMediaController(mc)
                                    setVideoPath(pageUrl)
                                    setOnPreparedListener { mp ->
                                        mp.setOnVideoSizeChangedListener { _, _, _ -> mc.setAnchorView(this) }
                                        start()
                                    }
                                }
                            },
                            onRelease = { it.stopPlayback() },
                            modifier = Modifier.fillMaxSize(),
                        )
                    } else {
                        AsyncImage(
                            model = pageUrl,
                            contentDescription = null,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Fit,
                        )
                    }
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.background(Color.White.copy(alpha = 0.18f), CircleShape),
                ) {
                    Icon(Icons.Default.Close, contentDescription = PT.close, tint = Color.White)
                }
                Spacer(Modifier.width(12.dp))
                Surface(shape = CircleShape, color = Color.White.copy(alpha = 0.18f)) {
                    Text(
                        "${pagerState.currentPage + 1} / ${urls.size}",
                        color = Color.White,
                        style = MaterialTheme.typography.labelLarge,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                    )
                }
                Spacer(Modifier.weight(1f))
                // 4f: save current image / save all images to the gallery (Younis).
                val ctx = LocalContext.current
                val scope = rememberCoroutineScope()
                var saving by remember { mutableStateOf(false) }
                TextButton(
                    enabled = !saving,
                    onClick = {
                        val url = urls.getOrNull(pagerState.currentPage) ?: return@TextButton
                        saving = true
                        scope.launch {
                            val ok = withContext(Dispatchers.IO) { MediaSaver.save(ctx, url) }
                            saving = false
                            Toast.makeText(ctx, if (ok) PT.savedToGallery else PT.saveFailed, Toast.LENGTH_SHORT).show()
                        }
                    },
                    // 4i: SOLID contrasting background — the 18% white wash blended into
                    // bright photos and the button looked invisible (Younis).
                    modifier = Modifier
                        .background(Color.Black.copy(alpha = 0.72f), RoundedCornerShape(20.dp))
                        .border(1.dp, Color.White.copy(alpha = 0.65f), RoundedCornerShape(20.dp)),
                ) { Text(PT.saveImage, color = Color.White, style = MaterialTheme.typography.labelLarge) }
                if (urls.size > 1) {
                    Spacer(Modifier.width(8.dp))
                    TextButton(
                        enabled = !saving,
                        onClick = {
                            saving = true
                            scope.launch {
                                var done = 0
                                for (u in urls) {
                                    if (withContext(Dispatchers.IO) { MediaSaver.save(ctx, u) }) done++
                                }
                                saving = false
                                Toast.makeText(ctx, if (done > 0) PT.savedCount(done, urls.size) else PT.saveFailed, Toast.LENGTH_SHORT).show()
                            }
                        },
                        modifier = Modifier
                            .background(Color.Black.copy(alpha = 0.72f), RoundedCornerShape(20.dp))
                            .border(1.dp, Color.White.copy(alpha = 0.65f), RoundedCornerShape(20.dp)),
                    ) { Text(PT.saveAllImages, color = Color.White, style = MaterialTheme.typography.labelLarge) }
                }
            }
        }
    }
}

@Composable
private fun ReportPostDialog(onDismiss: () -> Unit, onConfirm: (String) -> Unit) {
    var selectedReason by remember { mutableStateOf(PT.reportReasons.first()) }
    androidx.compose.material3.AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(PT.reportTitle, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(PT.reportPick)
                PT.reportReasons.forEach { reason ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { selectedReason = reason }
                            .padding(vertical = 6.dp, horizontal = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RadioButton(selected = selectedReason == reason, onClick = { selectedReason = reason })
                        Spacer(Modifier.width(8.dp))
                        Text(reason, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        },
        confirmButton = { Button(onClick = { onConfirm(selectedReason) }, shape = ShaghlButtonShape) { Text(PT.reportSend) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(PT.cancel) } },
    )
}

@Composable
private fun AdminBadge() {
    Surface(
        shape = RoundedCornerShape(6.dp),
        color = Color(0xFF0F766E).copy(alpha = 0.14f),
        modifier = Modifier.border(1.dp, Color(0xFF0F766E), RoundedCornerShape(6.dp)),
    ) {
        Row(modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(
                ContentIcons.SealCheck,
                contentDescription = "إدارة المنصة",
                tint = Color(0xFF0F766E),
                modifier = Modifier.size(13.dp),
            )
            Spacer(Modifier.width(3.dp))
            Text(
                PT.adminBadge,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 11.sp),
                color = Color(0xFF0F766E),
            )
        }
    }
}

@Composable
private fun PlatformAvatar(name: String?, avatarUrl: String?, sizeDp: Int) {
    Box(
        modifier = Modifier
            .size(sizeDp.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surfaceContainerHighest),
        contentAlignment = Alignment.Center,
    ) {
        if (!avatarUrl.isNullOrBlank()) {
            AsyncImage(
                model = avatarUrl,
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
            )
        } else {
            Text(
                name?.trim()?.firstOrNull()?.toString() ?: "م",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}


/** 4ae: Platform filter row, same chips as the Jobs tab (SelectableChip: outline + check mark when selected). */
@Composable
internal fun PlatformFilterRow(selected: PlatformFeedFilter, onSelect: (PlatformFeedFilter) -> Unit) {
    Spacer(Modifier.height(4.dp))
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items(PlatformFeedFilter.entries.toList()) { f ->
            SelectableChip(f.label(), selected == f) { onSelect(f) }
        }
    }
    Spacer(Modifier.height(6.dp))
}


/** Tight header (jobs-style) of the post details screen: back arrow + title, no empty gap above.
 *  4j: solid background so scrolled content can never show through it (Younis's video).
 *  4bf (Younis): back arrow inset = card margin 16dp; it used to sit past the right edge
 *  (4dp start padding minus a 5.75dp rightward absoluteOffset = -1.75dp). */
@Composable
internal fun PostDetailsHeader(onBack: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.background).padding(start = 16.dp, end = 16.dp, top = 2.dp, bottom = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        HeaderCircleButton(onBack) {
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = PT.back, modifier = Modifier.size(28.dp))
        }
        Spacer(Modifier.width(14.dp))
        Text(PT.details, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
    }
}
