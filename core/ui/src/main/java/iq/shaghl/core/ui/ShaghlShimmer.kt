package iq.shaghl.core.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp

/**
 * Shimmer exactly as shipped in v62: ONE left-to-right sweep over 0.6s, then
 * it stops. No loop, no opacity change. Base = surfaceVariant (skeleton grey),
 * highlight = surface (white / dark card).
 */
const val SHIMMER_SWEEP_MS = 600
const val SHIMMER_CROSS_FADE_OUT_MS = 300
const val SHIMMER_CONTENT_FADE_IN_MS = 400

@Composable
fun shimmerBrush(progress: Float, sweepWidthPx: Float): Brush {
    val base = MaterialTheme.colorScheme.surfaceVariant
    val highlight = MaterialTheme.colorScheme.surface
    val band = sweepWidthPx * 0.3f
    val center = progress * (sweepWidthPx + 2f * band) - band
    return Brush.linearGradient(
        colorStops = arrayOf(
            0.0f to base,
            ((center - band) / sweepWidthPx).coerceIn(0f, 1f) to base,
            (center / sweepWidthPx).coerceIn(0f, 1f) to highlight,
            ((center + band) / sweepWidthPx).coerceIn(0f, 1f) to base,
            1.0f to base,
        ),
        start = Offset.Zero,
        end = Offset(sweepWidthPx, 0f),
    )
}

/** Runs the single 0.6s sweep once when [runKey] changes, then holds the end. */
@Composable
fun rememberOneShotShimmer(runKey: Any = Unit, sweepMs: Int = SHIMMER_SWEEP_MS): Float {
    val progress = remember(runKey) { Animatable(0f) }
    LaunchedEffect(runKey) {
        progress.snapTo(0f)
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = sweepMs, easing = LinearEasing),
        )
    }
    return progress.value
}

@Composable
fun SkeletonBox(
    progress: Float,
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(6.dp),
) {
    var size by remember { mutableStateOf(IntSize(1, 1)) }
    Box(
        modifier = modifier
            .onSizeChanged { size = it }
            .clip(shape)
            .background(shimmerBrush(progress, size.width.toFloat().coerceAtLeast(1f))),
    )
}

/**
 * One skeleton list card, per v62: surface card (radius 14, padding 14) with a
 * 42dp round avatar and two bars (13dp and 11dp high, radius 6).
 */
@Composable
fun SkeletonCardRow(progress: Float, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 5.dp),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            SkeletonBox(progress, modifier = Modifier.size(42.dp), shape = CircleShape)
            Column(
                modifier = Modifier.padding(top = 4.dp),
                verticalArrangement = Arrangement.spacedBy(9.dp),
            ) {
                SkeletonBox(progress, modifier = Modifier.height(13.dp).fillMaxWidth(0.55f))
                SkeletonBox(progress, modifier = Modifier.height(11.dp).fillMaxWidth(0.85f))
            }
        }
    }
}

/**
 * Opaque loading cover shown 0.6s when a list page opens: scaffold-colored,
 * with skeleton rows sweeping once. Starts below the toolbar.
 */
@Composable
fun ShimmerListCover(runKey: Any = Unit, rows: Int = 7, modifier: Modifier = Modifier, containerColor: Color? = null, sweepMs: Int = SHIMMER_SWEEP_MS) {
    val progress = rememberOneShotShimmer(runKey, sweepMs)
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(containerColor ?: MaterialTheme.colorScheme.background),
    ) {
        Spacer(Modifier.height(8.dp))
        repeat(rows) { SkeletonCardRow(progress) }
    }
}

/** One post card skeleton for the Platform feed: header (avatar + 2 bars),
 *  image block, and an action bar row. */
@Composable
fun SkeletonPostCard(progress: Float, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 6.dp),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                SkeletonBox(progress, modifier = Modifier.size(40.dp), shape = CircleShape)
                Column(
                    modifier = Modifier.padding(top = 3.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    SkeletonBox(progress, modifier = Modifier.height(12.dp).fillMaxWidth(0.4f))
                    SkeletonBox(progress, modifier = Modifier.height(10.dp).fillMaxWidth(0.25f))
                }
            }
            Spacer(Modifier.height(12.dp))
            SkeletonBox(progress, modifier = Modifier.fillMaxWidth().height(150.dp), shape = RoundedCornerShape(12.dp))
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                SkeletonBox(progress, modifier = Modifier.width(56.dp).height(12.dp))
                SkeletonBox(progress, modifier = Modifier.width(56.dp).height(12.dp))
                SkeletonBox(progress, modifier = Modifier.width(56.dp).height(12.dp))
            }
        }
    }
}

/** Posts-feed loading cover for the Platform tab: one 0.6s sweep, then stops. */
@Composable
fun ShimmerPostsCover(runKey: Any = Unit, cards: Int = 3, modifier: Modifier = Modifier) {
    val progress = rememberOneShotShimmer(runKey)
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        Spacer(Modifier.height(6.dp))
        repeat(cards) { SkeletonPostCard(progress) }
    }
}

/** Profile-shaped loading cover: avatar, name, stats row, then section bars. */
@Composable
fun ShimmerProfileCover(runKey: Any = Unit, modifier: Modifier = Modifier) {
    val progress = rememberOneShotShimmer(runKey)
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(Modifier.height(18.dp))
        SkeletonBox(progress, modifier = Modifier.size(84.dp), shape = CircleShape)
        Spacer(Modifier.height(14.dp))
        SkeletonBox(progress, modifier = Modifier.height(16.dp).fillMaxWidth(0.45f))
        Spacer(Modifier.height(9.dp))
        SkeletonBox(progress, modifier = Modifier.height(12.dp).fillMaxWidth(0.3f))
        Spacer(Modifier.height(22.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
        ) {
            repeat(3) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    SkeletonBox(progress, modifier = Modifier.width(44.dp).height(17.dp))
                    Spacer(Modifier.height(7.dp))
                    SkeletonBox(progress, modifier = Modifier.width(60.dp).height(11.dp))
                }
            }
        }
        Spacer(Modifier.height(26.dp))
        repeat(3) {
            SkeletonBox(progress, modifier = Modifier.fillMaxWidth().height(54.dp), shape = RoundedCornerShape(12.dp))
            Spacer(Modifier.height(10.dp))
        }
    }
}

/** Home-shaped loading cover: greeting bar, wide action cards, then list rows. */
@Composable
fun ShimmerHomeCover(runKey: Any = Unit, modifier: Modifier = Modifier) {
    val progress = rememberOneShotShimmer(runKey)
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(Modifier.height(16.dp))
        SkeletonBox(progress, modifier = Modifier.height(18.dp).fillMaxWidth(0.5f))
        Spacer(Modifier.height(9.dp))
        SkeletonBox(progress, modifier = Modifier.height(13.dp).fillMaxWidth(0.7f))
        Spacer(Modifier.height(24.dp))
        repeat(3) {
            SkeletonBox(progress, modifier = Modifier.fillMaxWidth().height(72.dp), shape = RoundedCornerShape(16.dp))
            Spacer(Modifier.height(14.dp))
        }
    }
}
