package iq.shaghl.shaghl.dev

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
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.Button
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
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
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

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
    const val postTooLong = "النص طويل جداً: الحد الأقصى 1000 كلمة."
    fun publishing(done: Int, total: Int) = if (total > 0) "جاري النشر... $done/$total" else "جاري النشر..."
    const val deletePost = "حذف المنشور"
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
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbar = remember { SnackbarHostState() }
    val feedback = remember { PlatformFeedback(context) }
    DisposableEffect(Unit) { onDispose { feedback.release() } }

    var route by remember(visitKey) { mutableStateOf<PlatformRoute>(PlatformRoute.Feed) }
    var viewerMedia by remember { mutableStateOf<Pair<List<String>, Int>?>(null) }
    var reportPostId by remember { mutableStateOf<String?>(null) }

    var minShimmer by remember(visitKey) { mutableStateOf(true) }
    LaunchedEffect(visitKey) {
        delay(SHIMMER_SWEEP_MS.toLong())
        minShimmer = false
    }
    LaunchedEffect(visitKey) {
        viewModel.loadPosts(token, refreshToken, userId)
        viewModel.loadPlatformMeta(token, refreshToken, userId)
    }
    val state by viewModel.posts.collectAsStateWithLifecycle()
    val isAdmin by viewModel.isPlatformAdmin.collectAsStateWithLifecycle()
    val usedToday by viewModel.postsUsedToday.collectAsStateWithLifecycle()
    val remaining = (PlatformRules.MAX_DAILY_POSTS - (usedToday ?: 0)).coerceAtLeast(0)

    fun show(msg: String) = scope.launch { snackbar.showSnackbar(msg) }

    Box(modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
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
                    // Sound + haptic only when support is ADDED (old behavior).
                    if (!post.likedByMe) feedback.playSupport()
                    viewModel.toggleLike(post.id, userId, token, refreshToken)
                },
                onDelete = { post ->
                    scope.launch {
                        viewModel.removePost(token, refreshToken, userId, post.id)
                            .onSuccess { show(PT.postDeleted) }
                            .onFailure { show(describeError(it as? Exception ?: Exception())) }
                    }
                },
                onReport = { reportPostId = it },
                onOpenMedia = { urls, index -> viewerMedia = urls to index },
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
                        onBack = { route = PlatformRoute.Feed },
                        onDelete = {
                            scope.launch {
                                viewModel.removePost(token, refreshToken, userId, post.id)
                                    .onSuccess { show(PT.postDeleted); route = PlatformRoute.Feed }
                                    .onFailure { show(describeError(it as? Exception ?: Exception())) }
                            }
                        },
                        onReport = { reportPostId = post.id },
                        onOpenMedia = { urls, index -> viewerMedia = urls to index },
                        onSupport = {
                            if (!post.likedByMe) feedback.playSupport()
                            viewModel.toggleLike(post.id, userId, token, refreshToken)
                        },
                    )
                }
            }
            PlatformRoute.Create -> PlatformCreate(
                viewModel = viewModel,
                userId = userId,
                token = token,
                refreshToken = refreshToken,
                isAdmin = isAdmin,
                remaining = remaining,
                feedback = feedback,
                snackbar = snackbar,
                onClose = { route = PlatformRoute.Feed },
                onPublished = {
                    feedback.playPublished()
                    show(PT.published)
                    route = PlatformRoute.Feed
                },
            )
        }

        SnackbarHost(snackbar, Modifier.align(Alignment.BottomCenter))

        viewerMedia?.let { (urls, index) ->
            FullScreenMediaDialog(urls = urls, initialIndex = index, onDismiss = { viewerMedia = null })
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
private fun PlatformFeed(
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
    onOpenMedia: (List<String>, Int) -> Unit,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(strings.tabPlatform, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                        if (isAdmin) {
                            Spacer(Modifier.width(8.dp))
                            AdminBadge()
                        }
                    }
                },
                actions = {
                    if (showRemaining) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            modifier = Modifier.padding(end = 12.dp),
                        ) {
                            Text(
                                PT.remainingToday(remaining),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            )
                        }
                    }
                },
            )
        },
        floatingActionButton = {
            if (!state.data.isNullOrEmpty()) {
                Button(onClick = onCreate, shape = ShaghlButtonShape) { Text(PT.publish, fontWeight = FontWeight.SemiBold) }
            }
        },
    ) { innerPadding ->
        Crossfade(
            targetState = loading,
            animationSpec = tween(durationMillis = SHIMMER_CONTENT_FADE_IN_MS),
            label = "posts-cover",
            modifier = Modifier.padding(innerPadding),
        ) { isLoading ->
            when {
                isLoading -> ShimmerPostsCover(runKey = visitKey)
                state.error -> ShaghlErrorState(
                    message = strings.authErrorNetwork,
                    retryLabel = strings.retryLabel,
                    onRetry = onRetry,
                )
                state.data.isNullOrEmpty() -> PlatformEmptyState(onCreate = onCreate)
                else -> PullToRefreshBox(
                    isRefreshing = state.refreshing,
                    onRefresh = onRefresh,
                    modifier = Modifier.fillMaxSize(),
                ) {
                    LazyColumn(
                        contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 8.dp, bottom = 96.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        items(state.data!!, key = { it.id }) { post ->
                            PostCard(
                                post = post,
                                canDelete = isAdmin || post.authorId == userId,
                                onCardClick = { onOpenPost(post.id) },
                                onSupport = { onSupport(post) },
                                onOpenComments = { onOpenPost(post.id) },
                                onReport = { onReport(post.id) },
                                onDelete = { onDelete(post) },
                                onMediaClick = { index -> onOpenMedia(post.mediaUrls, index) },
                            )
                        }
                    }
                }
            }
        }
    }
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
    canDelete: Boolean,
    onCardClick: () -> Unit,
    onSupport: () -> Unit,
    onOpenComments: () -> Unit,
    onReport: () -> Unit,
    onDelete: () -> Unit,
    onMediaClick: (Int) -> Unit,
    isDetailsMode: Boolean = false,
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
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                PlatformAvatar(post.authorName, post.authorAvatarUrl, 44)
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
                        PlatformRules.formatRelativeTimeArabic(post.createdAtMillis),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                TextButton(onClick = onReport, contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)) {
                    Icon(
                        ContentIcons.Flag,
                        contentDescription = PT.report,
                        modifier = Modifier.size(16.dp),
                        tint = MaterialTheme.colorScheme.error,
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(PT.report, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.error)
                }
                if (canDelete) {
                    IconButton(onClick = onDelete, modifier = Modifier.size(36.dp)) {
                        Icon(
                            Icons.Outlined.Delete,
                            contentDescription = PT.deletePost,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }
            if (!post.body.isNullOrBlank()) {
                Spacer(Modifier.height(12.dp))
                Text(
                    post.body,
                    style = MaterialTheme.typography.bodyLarge,
                    maxLines = if (isDetailsMode) Int.MAX_VALUE else 5,
                    overflow = if (isDetailsMode) TextOverflow.Visible else TextOverflow.Ellipsis,
                )
            }
            if (post.mediaUrls.isNotEmpty()) {
                Spacer(Modifier.height(12.dp))
                SquareMediaGrid(mediaList = post.mediaUrls, showAll = isDetailsMode, onMediaClick = onMediaClick)
            }
            Spacer(Modifier.height(14.dp))
            androidx.compose.material3.HorizontalDivider(
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f),
            )
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                SupportActionButton(isSupported = post.likedByMe, count = post.likeCount, onClick = onSupport)
                OutlinedButton(
                    onClick = onOpenComments,
                    shape = RoundedCornerShape(16.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                ) {
                    Icon(ContentIcons.ChatCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("${post.commentCount} ${PT.comments}", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

@Composable
private fun SupportActionButton(isSupported: Boolean, count: Int, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        colors = androidx.compose.material3.ButtonDefaults.buttonColors(
            containerColor = if (isSupported) MaterialTheme.colorScheme.primary
            else MaterialTheme.colorScheme.secondaryContainer,
            contentColor = if (isSupported) MaterialTheme.colorScheme.onPrimary
            else MaterialTheme.colorScheme.onSecondaryContainer,
        ),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
    ) {
        Icon(
            if (isSupported) ContentIcons.HeartFill else ContentIcons.Heart,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
        )
        Spacer(Modifier.width(6.dp))
        Text("${PT.supportIt} ($count)", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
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
                            AsyncImage(
                                model = url,
                                contentDescription = null,
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop,
                            )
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PlatformDetails(
    post: Post,
    viewModel: ContentViewModel,
    userId: String,
    isAdmin: Boolean,
    token: suspend () -> String?,
    refreshToken: suspend () -> String?,
    feedback: PlatformFeedback,
    snackbar: SnackbarHostState,
    onBack: () -> Unit,
    onDelete: () -> Unit,
    onReport: () -> Unit,
    onOpenMedia: (List<String>, Int) -> Unit,
    onSupport: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    var commentDraft by remember { mutableStateOf("") }
    val focusManager = LocalFocusManager.current
    val keyboard = LocalSoftwareKeyboardController.current
    val commentsState by viewModel.postComments.collectAsStateWithLifecycle()
    LaunchedEffect(post.id) { viewModel.loadComments(token, refreshToken, post.id) }

    fun show(msg: String) = scope.launch { snackbar.showSnackbar(msg) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(PT.details, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = PT.back)
                    }
                },
            )
        },
        bottomBar = {
            Surface(
                tonalElevation = 4.dp,
                shadowElevation = 8.dp,
                // 4e: was navigationBarsPadding().imePadding() — the double inset floated the box
                // mid-screen with a gap below it. Scaffold's bottomBar already sits above the
                // system nav bar; only the keyboard inset is needed here.
                modifier = Modifier.fillMaxWidth().imePadding(),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    OutlinedTextField(
                        value = commentDraft,
                        onValueChange = { commentDraft = it },
                        modifier = Modifier.weight(1f),
                        placeholder = { Text(PT.commentHint) },
                        maxLines = 3,
                        shape = RoundedCornerShape(20.dp),
                    )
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
                        enabled = commentDraft.isNotBlank(),
                        modifier = Modifier.size(48.dp),
                    ) {
                        // 4e: platform globe with a small plus (Younis) instead of the paper plane.
                        Box(contentAlignment = Alignment.Center) {
                            Icon(ShaghlIcons.Platform, contentDescription = PT.sendComment, modifier = Modifier.size(22.dp))
                            Icon(
                                Icons.Default.Add,
                                contentDescription = null,
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .size(11.dp)
                                    .background(MaterialTheme.colorScheme.primary, CircleShape),
                            )
                        }
                    }
                }
            }
        },
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(innerPadding),
            contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 8.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item(key = "post_${post.id}") {
                PostCard(
                    post = post,
                    canDelete = isAdmin || post.authorId == userId,
                    onCardClick = {},
                    onSupport = onSupport,
                    onOpenComments = {},
                    onReport = onReport,
                    onDelete = onDelete,
                    onMediaClick = { index -> onOpenMedia(post.mediaUrls, index) },
                    isDetailsMode = true,
                )
            }
            item(key = "comments_header") {
                Text(
                    "${PT.commentsTitle} (${post.commentCount})",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    modifier = Modifier.padding(top = 4.dp),
                )
            }
            val comments = commentsState.data
            when {
                comments == null && !commentsState.error -> item(key = "comments_loading") {
                    Text("...", color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(vertical = 16.dp))
                }
                commentsState.error -> item(key = "comments_error") {
                    TextButton(onClick = { viewModel.loadComments(token, refreshToken, post.id) }) { Text("أعد المحاولة") }
                }
                comments.isNullOrEmpty() -> item(key = "comments_empty") {
                    Text(
                        PT.noComments,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = 16.dp),
                    )
                }
                else -> items(comments, key = { it.id }) { comment ->
                    CommentRow(
                        comment = comment,
                        canDelete = isAdmin || comment.authorId == userId,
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
}

@Composable
private fun CommentRow(comment: PostComment, canDelete: Boolean, onDelete: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.Top) {
            PlatformAvatar(comment.authorName, comment.authorAvatarUrl, 36)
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
                        PlatformRules.formatRelativeTimeArabic(comment.createdAtMillis),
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
private fun PlatformCreate(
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
    // 4e: per-file upload progress shown in the publishing overlay.
    var uploadDone by remember { mutableStateOf(0) }
    var uploadTotal by remember { mutableStateOf(0) }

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
        val text = postText.trim()
        if (text.isEmpty() && selected.isEmpty()) { show(PT.needContent); return }
        PlatformRules.findBannedWord(text)?.let { show(PT.bannedInPost(it)); return }
        if (imageCount > PlatformRules.MAX_IMAGES_PER_POST || videoCount > PlatformRules.MAX_VIDEOS_PER_POST) { show(PT.mediaLimit()); return }
        if (remaining <= 0) { show(PT.dailyLimitReached()); return }
        // 4e: server rejects bodies over 1000 words — check client-side first.
        val wordCount = text.split(Regex("\\s+")).count { it.isNotEmpty() }
        if (wordCount > PlatformRules.MAX_POST_WORDS) { show(PT.postTooLong); return }
        busy = true
        uploadDone = 0
        uploadTotal = selected.size
        scope.launch {
            // 4d: guard the whole coroutine — an uncaught exception here (expired URI permission,
            // unreadable file, OOM while reading) crashed the app instead of showing an error.
            try {
                val media = selected.map { pm -> readMediaForUpload(context, pm) }
                viewModel.publishPost(token, refreshToken, userId, text.ifBlank { null }, media, onProgress = { done, total ->
                    uploadDone = done
                    uploadTotal = total
                })
                    .onSuccess { busy = false; onPublished() }
                    .onFailure { busy = false; show(describeError(it as? Exception ?: Exception())) }
            } catch (e: Exception) {
                busy = false
                show(describeError(e))
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(PT.newPost, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onClose) {
                        Icon(Icons.Default.Close, contentDescription = PT.close)
                    }
                },
                actions = {
                    Button(
                        onClick = ::publish,
                        enabled = !busy && remaining > 0 && (postText.isNotBlank() || selected.isNotEmpty()),
                        shape = ShaghlButtonShape,
                        modifier = Modifier.padding(end = 12.dp),
                    ) { Text(PT.publish, fontWeight = FontWeight.Bold) }
                },
            )
        },
    ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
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
        // 4e: publishing overlay with per-file progress; blocks touches while busy.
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
                        Text(PT.publishing(uploadDone, uploadTotal), style = MaterialTheme.typography.bodyMedium)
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
                    AsyncImage(
                        model = urls[page],
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Fit,
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.background(Color.White.copy(alpha = 0.18f), CircleShape),
                ) {
                    Icon(Icons.Default.Close, contentDescription = PT.close, tint = Color.White)
                }
                Surface(shape = CircleShape, color = Color.White.copy(alpha = 0.18f)) {
                    Text(
                        "${pagerState.currentPage + 1} / ${urls.size}",
                        color = Color.White,
                        style = MaterialTheme.typography.labelLarge,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                    )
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
