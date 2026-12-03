package iq.shaghl.shaghl.dev

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import iq.shaghl.core.ui.SHIMMER_CONTENT_FADE_IN_MS
import iq.shaghl.core.ui.SHIMMER_SWEEP_MS
import iq.shaghl.core.ui.ShaghlEmptyState
import iq.shaghl.core.ui.ShimmerListCover
import kotlinx.coroutines.delay

/**
 * Demo of the shipped loading behavior for list/feed pages: when the tab is
 * opened, an opaque shimmer cover sweeps once (0.6s) then cross-fades out
 * (0.3s) to the kept content. Real lists arrive in later phases; content here
 * is a placeholder empty state.
 */
@Composable
fun ListTabScreen(
    title: String,
    strings: DemoStrings,
    visitKey: Int,
    modifier: Modifier = Modifier,
    skeleton: @Composable (runKey: Int) -> Unit = { ShimmerListCover(runKey = it) },
) {
    var loading by remember(visitKey) { mutableStateOf(true) }
    LaunchedEffect(visitKey) {
        delay(SHIMMER_SWEEP_MS.toLong())
        loading = false
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(text = title, style = MaterialTheme.typography.headlineSmall, textAlign = TextAlign.Center)
        }
        Crossfade(
            targetState = loading,
            animationSpec = tween(durationMillis = SHIMMER_CONTENT_FADE_IN_MS),
            label = "tab-cover",
        ) { isLoading ->
            if (isLoading) {
                skeleton(visitKey)
            } else {
                ShaghlEmptyState(message = strings.placeholderTab)
            }
        }
    }
}
