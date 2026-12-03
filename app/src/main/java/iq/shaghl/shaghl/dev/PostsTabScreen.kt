package iq.shaghl.shaghl.dev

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
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import iq.shaghl.core.ui.SHIMMER_CONTENT_FADE_IN_MS
import iq.shaghl.core.ui.SHIMMER_SWEEP_MS
import iq.shaghl.core.ui.ShaghlEmptyState
import iq.shaghl.core.ui.ShaghlErrorState
import iq.shaghl.core.ui.ShimmerPostsCover
import iq.shaghl.shaghl.dev.data.Post
import kotlinx.coroutines.delay

/** المنصة — community feed from Supabase (parity with Flutter PostsScreen). */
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
    var minShimmer by remember(visitKey) { mutableStateOf(true) }
    LaunchedEffect(visitKey) {
        delay(SHIMMER_SWEEP_MS.toLong())
        minShimmer = false
    }
    LaunchedEffect(visitKey) { viewModel.loadPosts(token, refreshToken, userId) }
    val state by viewModel.posts.collectAsStateWithLifecycle()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Box(
            modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(strings.tabPlatform, style = MaterialTheme.typography.headlineSmall, textAlign = TextAlign.Center)
        }
        val loading = minShimmer || (state.data == null && !state.error)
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
                    onRetry = { viewModel.loadPosts(token, refreshToken, userId) },
                )
                state.data.isNullOrEmpty() -> ShaghlEmptyState(strings.postsEmpty)
                else -> PullToRefreshBox(
                    isRefreshing = state.refreshing,
                    onRefresh = { viewModel.loadPosts(token, refreshToken, userId, refreshOnly = true) },
                    modifier = Modifier.fillMaxSize(),
                ) {
                    LazyColumn(
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        items(state.data!!, key = { it.id }) { post ->
                            PostCard(
                                post = post,
                                onLike = { viewModel.toggleLike(post.id, userId, token, refreshToken) },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PostCard(post: Post, onLike: () -> Unit) {
    iq.shaghl.core.ui.ShaghlCard {
        Column(modifier = Modifier.padding(it)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceContainerHighest),
                    contentAlignment = Alignment.Center,
                ) {
                    if (post.authorAvatarUrl != null) {
                        AsyncImage(
                            model = post.authorAvatarUrl,
                            contentDescription = null,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop,
                        )
                    } else {
                        Icon(
                            ShaghlIconsSafe.profile(),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                }
                Spacer(Modifier.width(8.dp))
                Text(
                    post.authorName.orEmpty(),
                    style = MaterialTheme.typography.titleSmall,
                )
            }
            if (!post.body.isNullOrEmpty()) {
                Spacer(Modifier.height(8.dp))
                Text(post.body, style = MaterialTheme.typography.bodyMedium)
            }
            if (post.mediaUrls.isNotEmpty()) {
                Spacer(Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(post.mediaUrls) { url ->
                        AsyncImage(
                            model = url,
                            contentDescription = null,
                            modifier = Modifier
                                .size(120.dp)
                                .clip(RoundedCornerShape(12.dp)),
                            contentScale = ContentScale.Crop,
                        )
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(onClick = onLike)
                        .padding(horizontal = 6.dp, vertical = 4.dp),
                ) {
                    Icon(
                        if (post.likedByMe) ContentIcons.HeartFill else ContentIcons.Heart,
                        contentDescription = null,
                        tint = if (post.likedByMe) MaterialTheme.colorScheme.error
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        "${post.likeCount}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Spacer(Modifier.width(16.dp))
                Icon(
                    ContentIcons.ChatCircle,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    "${post.commentCount}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

/** Fallback avatar glyph: reuse the tab profile icon. */
private object ShaghlIconsSafe {
    fun profile() = iq.shaghl.core.ui.ShaghlIcons.Profile
}
