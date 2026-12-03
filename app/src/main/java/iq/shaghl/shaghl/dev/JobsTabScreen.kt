package iq.shaghl.shaghl.dev

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import iq.shaghl.core.ui.SHIMMER_CONTENT_FADE_IN_MS
import iq.shaghl.core.ui.SHIMMER_SWEEP_MS
import iq.shaghl.core.ui.ShaghlEmptyState
import iq.shaghl.core.ui.ShaghlErrorState
import iq.shaghl.core.ui.ShimmerListCover
import iq.shaghl.shaghl.dev.data.Job
import kotlinx.coroutines.delay

/** الوظائف — active job postings from Supabase (parity with Flutter JobsScreen). */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JobsTabScreen(
    strings: DemoStrings,
    visitKey: Int,
    viewModel: ContentViewModel,
    token: suspend () -> String?,
    refreshToken: suspend () -> String?,
    modifier: Modifier = Modifier,
) {
    var minShimmer by remember(visitKey) { mutableStateOf(true) }
    LaunchedEffect(visitKey) {
        delay(SHIMMER_SWEEP_MS.toLong())
        minShimmer = false
    }
    LaunchedEffect(visitKey) { viewModel.loadJobs(token, refreshToken) }
    val state by viewModel.jobs.collectAsStateWithLifecycle()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Box(
            modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(strings.tabJobs, style = MaterialTheme.typography.headlineSmall, textAlign = TextAlign.Center)
        }
        val loading = minShimmer || (state.data == null && !state.error)
        Crossfade(
            targetState = loading,
            animationSpec = tween(durationMillis = SHIMMER_CONTENT_FADE_IN_MS),
            label = "jobs-cover",
        ) { isLoading ->
            when {
                isLoading -> ShimmerListCover(runKey = visitKey)
                state.error -> ShaghlErrorState(
                    message = strings.authErrorNetwork,
                    retryLabel = strings.retryLabel,
                    onRetry = { viewModel.loadJobs(token, refreshToken) },
                )
                state.data.isNullOrEmpty() -> ShaghlEmptyState(strings.jobsEmpty)
                else -> PullToRefreshBox(
                    isRefreshing = state.refreshing,
                    onRefresh = { viewModel.loadJobs(token, refreshToken, refreshOnly = true) },
                    modifier = Modifier.fillMaxSize(),
                ) {
                    LazyColumn(
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        items(state.data!!, key = { it.id }) { job ->
                            JobCard(job, strings)
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun JobCard(job: Job, strings: DemoStrings) {
    iq.shaghl.core.ui.ShaghlCard {
        Column(modifier = Modifier.padding(it)) {
            Text(job.title, style = MaterialTheme.typography.titleSmall)
            if (job.companyName != null) {
                Text(
                    job.companyName,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                InfoChip(jobTypeLabel(strings, job.jobType))
                if (job.salaryText != null) InfoChip(job.salaryText)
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
