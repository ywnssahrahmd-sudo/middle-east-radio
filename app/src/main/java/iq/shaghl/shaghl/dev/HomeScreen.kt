package iq.shaghl.shaghl.dev

import dev.chrisbanes.haze.hazeSource
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.Image
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.Search
import iq.shaghl.core.ui.SHIMMER_CONTENT_FADE_IN_MS
import iq.shaghl.core.ui.SHIMMER_SWEEP_MS
import iq.shaghl.core.ui.ShaghlIcons
import iq.shaghl.core.ui.ShimmerHomeCover
import kotlinx.coroutines.delay
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import iq.shaghl.core.ui.ShaghlLanguage
import iq.shaghl.shaghl.dev.data.Job
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.foundation.layout.offset
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * 4ak (Younis): Home holds ONLY the top bar (notifications, السجل, search, settings) and
 *  the bottom tab bar, plus: (1) an auto-changing featured-jobs carousel (5s), (2) a small
 *  category chips row, (3) the latest jobs list. The old welcome/action cards are gone.
 */
@Composable
fun HomeScreen(
    strings: DemoStrings,
    visitKey: Int,
    modifier: Modifier = Modifier,
    jobs: List<Job> = emptyList(),
    paidListings: List<iq.shaghl.shaghl.dev.data.Listing> = emptyList(),
    onOpenListing: (iq.shaghl.shaghl.dev.data.Listing) -> Unit = {},
    unreadNotifications: Int = 0,
    language: ShaghlLanguage = ShaghlLanguage.Arabic,
    onOpenJob: (Job) -> Unit = {},
    onViewAll: () -> Unit = {},
    startLoaded: Boolean = false, // screenshot tests: skip the shimmer cover
    onOpenRequests: () -> Unit = {},
    onOpenNotifications: () -> Unit = {},
    onOpenSearch: () -> Unit = {},
    onOpenSettings: () -> Unit = {},
) {
    var loading by remember(visitKey) { mutableStateOf(!startLoaded && !ShimmerSkip.active) }
    LaunchedEffect(visitKey) {
        delay(SHIMMER_SWEEP_MS.toLong())
        loading = false
    }
    Column(
        modifier = modifier
            .fillMaxSize(),
    ) {
        HomeTopBar("", onOpenRequests, onOpenNotifications, onOpenSearch, onOpenSettings, unreadNotifications)
        Crossfade(
            targetState = loading,
            animationSpec = tween(durationMillis = SHIMMER_CONTENT_FADE_IN_MS),
            label = "tab-cover",
        ) { isLoading ->
            if (isLoading) {
                Box(Modifier.padding(top = GlassHeaderInsetTall)) { ShimmerHomeCover(runKey = visitKey) }
            } else {
        var selectedCat by remember { mutableStateOf<JobCategory?>(null) }
        val ordered = remember(jobs) { jobs.sortedByDescending { it.createdAtMillis } }
        // Featured source: the newest jobs until the backend featured flag lands (4ak proposal).
        val featured = remember(ordered) { ordered.take(5) }
        val latest = remember(ordered, selectedCat) {
            val base = if (selectedCat == null) ordered else ordered.filter { categoryForTitle(it.title) == selectedCat }
            base.take(8)
        }
        Column(
            modifier = Modifier.hazeSource(GlassHaze.state).fillMaxSize(),
        ) {
        Spacer(Modifier.height(GlassHeaderInsetTall + 12.dp))
        HomeAdSlot() // 4am TRIAL: first card = ad slot (10s per ad, fade right, loop)
        Spacer(Modifier.height(14.dp))
        if (featured.isNotEmpty()) {
            HomeSectionTitle(strings.homeFeaturedTitle)
            Spacer(Modifier.height(8.dp))
            FeaturedJobsCarousel(featured, strings, language, onOpenJob)
            Spacer(Modifier.height(14.dp))
        }
        // 4bn (user, Dec 12 2026): jobs are removed from the app. Home is the
        // paid-ads surface: the rotating ad card on top, then the promoted
        // listings, then an explicit empty state until the listings backend and
        // the paid flag exist. The banner slot sits at the bottom, in MainActivity.
        HomeSectionTitle(
            when (language) {
                ShaghlLanguage.Arabic -> "إعلانات مدفوعة"
                ShaghlLanguage.Kurdish -> "ڕیکلامی پارەدان"
                else -> "Paid ads"
            },
        )
        Spacer(Modifier.height(8.dp))
        if (paidListings.isEmpty()) {
            // Dec 12 2026 (user): the empty state used to sit at the top of the
            // page and leave a dead gap above the banner. It now owns that space
            // and sits centred in it.
            Box(
                modifier = Modifier.fillMaxWidth().weight(1f).padding(horizontal = 16.dp),
                contentAlignment = Alignment.Center,
            ) {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(iq.shaghl.core.ui.ShaghlColors.Surface)
                        .border(1.dp, iq.shaghl.core.ui.ShaghlColors.Hairline, RoundedCornerShape(16.dp))
                        .padding(horizontal = 20.dp, vertical = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = when (language) {
                            ShaghlLanguage.Arabic -> "لا توجد إعلانات مدفوعة حالياً"
                            ShaghlLanguage.Kurdish -> "ئێستا ڕیکلامی پارەدان نییە"
                            else -> "No paid ads yet"
                        },
                        style = MaterialTheme.typography.titleMedium,
                        color = iq.shaghl.core.ui.ShaghlColors.TextPrimary,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = when (language) {
                            ShaghlLanguage.Arabic -> "الإعلان المدفوع يظهر هنا أولاً، فوق بقية العقارات."
                            ShaghlLanguage.Kurdish -> "ڕیکلامی پارەدان لێرەدا یەکەم جار دەردەکەوێت."
                            else -> "A paid listing appears here first, above the rest."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = iq.shaghl.core.ui.ShaghlColors.TextSecondary,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                paidListings.forEach { listing -> PaidListingRow(listing, language, onOpenListing) }
            }
        }
        // The banner slot is anchored over home's bottom edge in MainActivity;
        // this reserves its height so no content ends up hidden under it.
        Spacer(Modifier.height(84.dp))
        }
            }
        }
    }
}

@Composable
private fun HomeSectionTitle(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
    )
}

/** Rectangular featured card: category photo (or company initial) + title, company, salary.
 *  Auto-advances every 5 seconds and loops. Tap opens the job. */
@Composable
private fun FeaturedJobsCarousel(featured: List<Job>, strings: DemoStrings, language: ShaghlLanguage, onOpenJob: (Job) -> Unit) {
    val listState = rememberLazyListState()
    LaunchedEffect(featured.size) {
        if (featured.size > 1) {
            while (true) {
                delay(5000)
                val next = (listState.firstVisibleItemIndex + 1) % featured.size
                listState.animateScrollToItem(next)
            }
        }
    }
    Column {
    LazyRow(
        state = listState,
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        items(featured.size) { i ->
            FeaturedJobCard(featured[i], strings, language, onOpenJob)
        }
    }
    if (featured.size > 1) {
        Spacer(Modifier.height(8.dp))
        val current = listState.firstVisibleItemIndex.coerceIn(0, featured.size - 1)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
            for (i in featured.indices) {
                Box(
                    Modifier.padding(horizontal = 3.dp)
                        .size(width = if (i == current) 18.dp else 6.dp, height = 6.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(if (i == current) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
                )
            }
        }
    }
    }
}

@Composable
private fun FeaturedJobCard(job: Job, strings: DemoStrings, language: ShaghlLanguage, onOpenJob: (Job) -> Unit) {
    val shape = RoundedCornerShape(16.dp)
    val cardWidth = (LocalConfiguration.current.screenWidthDp - 48).dp
    Row(
        modifier = Modifier
            .width(cardWidth)
            .height(158.dp)
            .clip(shape)
            .background(androidx.compose.ui.graphics.Brush.horizontalGradient(listOf(
                MaterialTheme.colorScheme.primary.copy(alpha = 0.10f),
                MaterialTheme.colorScheme.surface,
            )))
            .border(1.5.dp, androidx.compose.ui.graphics.Brush.linearGradient(listOf(
                MaterialTheme.colorScheme.primary,
                MaterialTheme.colorScheme.primary.copy(alpha = 0.35f),
            )), shape)
            .clickable { onOpenJob(job) },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val cat = remember(job.title) { categoryForTitle(job.title) }
        if (cat != null) {
            Image(
                painter = painterResource(cat.photo),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.width(132.dp).fillMaxHeight(),
            )
        } else {
            Box(
                modifier = Modifier.width(132.dp).fillMaxHeight(),
                contentAlignment = Alignment.Center,
            ) {
                CompanyAvatar(job.companyName ?: job.title, 72.dp)
            }
        }
        Column(Modifier.weight(1f).padding(horizontal = 14.dp, vertical = 12.dp)) {
            Box(
                Modifier.clip(RoundedCornerShape(50)).background(MaterialTheme.colorScheme.primary).padding(horizontal = 9.dp, vertical = 2.dp),
            ) {
                Text(
                    text = when (language) { ShaghlLanguage.Arabic -> "مميز"; ShaghlLanguage.Kurdish -> "تایبەت"; else -> "Featured" },
                    fontSize = 11.sp, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimary,
                )
            }
            Spacer(Modifier.height(4.dp))
            Text(
                text = job.title,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            job.companyName?.let {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = it,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(Modifier.weight(1f))
            salaryShown(job.salaryText, strings)?.let {
                Text(text = it, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
            }
        }
    }
}

/** Small category chips row: الكل + every category (label = its first Arabic keyword). */
@Composable
private fun HomeCategoryChips(selected: JobCategory?, allLabel: String, onSelect: (JobCategory?) -> Unit) {
    LazyRow(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        item { HomeChip(allLabel, selected == null) { onSelect(null) } }
        items(JobCategories.size) { i ->
            val c = JobCategories[i]
            HomeChip(c.label, selected == c) { onSelect(if (selected == c) null else c) }
        }
    }
}

@Composable
private fun HomeChip(label: String, selected: Boolean, onClick: () -> Unit) {
    val shape = RoundedCornerShape(50)
    Box(
        modifier = Modifier
            .clip(shape)
            .background(if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface)
            .border(1.dp, if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.14f), shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 6.dp),
    ) {
        Text(
            text = label,
            fontSize = 12.5.sp,
            color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
        )
    }
}

@Composable
private fun HomeTopBar(
    title: String,
    onOpenRequests: () -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenSearch: () -> Unit,
    onOpenSettings: () -> Unit,
    unreadNotifications: Int = 0,
) {
    GradientHeader(size = HeaderSize.HOME) {
        // 4ag: icon row back to the 4ad layout; the requests icon is now a log/record icon.
        Icon(ShaghlIcons.LogPh, contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.size(26.6.dp).offset(y = (-6.6).dp).clip(RoundedCornerShape(8.dp)).clickable(onClick = onOpenRequests))
        Spacer(Modifier.width(18.dp))
        Box {
            Icon(ShaghlIcons.BellPh, contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(26.6.dp).offset(y = (-6.6).dp).clip(RoundedCornerShape(8.dp)).clickable(onClick = onOpenNotifications))
            // Unread badge: red pill with the count on the bell's top corner.
            if (unreadNotifications > 0) {
                Box(
                    Modifier
                        .offset(x = 18.dp, y = (-10).dp)
                        .height(15.dp)
                        .clip(RoundedCornerShape(50))
                        .background(iq.shaghl.core.ui.ShaghlColors.BadgeRed)
                        .padding(horizontal = 4.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = if (unreadNotifications > 9) "9+" else unreadNotifications.toString(),
                        color = androidx.compose.ui.graphics.Color.White,
                        fontSize = 9.sp,
                        lineHeight = 10.sp,
                    )
                }
            }
        }
        HeaderTitle(title, Modifier.weight(1f), align = androidx.compose.ui.text.style.TextAlign.Center)
        Icon(ShaghlIcons.SearchPh, contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.size(26.6.dp).offset(y = (-6.6).dp).clip(RoundedCornerShape(8.dp)).clickable(onClick = onOpenSearch))
        Spacer(Modifier.width(18.dp))
        Icon(ShaghlIcons.GearPh, contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.size(26.6.dp).offset(y = (-6.6).dp).clip(RoundedCornerShape(8.dp)).clickable(onClick = onOpenSettings))
    }
}


/**
 * One paid listing on home: photo thumb, price in blue, title, place.
 * Blue restraint: the price is the only blue element in the row.
 */
@Composable
private fun PaidListingRow(
    listing: iq.shaghl.shaghl.dev.data.Listing,
    language: ShaghlLanguage,
    onClick: (iq.shaghl.shaghl.dev.data.Listing) -> Unit,
) {
    val priceText = "%,d".format(listing.price)
    val currency = if (language == ShaghlLanguage.English) "IQD" else "د.ع"
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(iq.shaghl.core.ui.ShaghlColors.Surface)
            .border(1.dp, iq.shaghl.core.ui.ShaghlColors.Hairline, RoundedCornerShape(14.dp))
            .clickable { onClick(listing) }
            .padding(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier
                .size(72.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(iq.shaghl.core.ui.ShaghlColors.Bg),
        ) {
            listing.photoUrls.firstOrNull()?.let { url ->
                coil.compose.AsyncImage(
                    model = url,
                    contentDescription = listing.title,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                )
            }
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = priceText,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                    color = iq.shaghl.core.ui.ShaghlColors.Primary,
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    text = currency,
                    style = MaterialTheme.typography.labelSmall,
                    color = iq.shaghl.core.ui.ShaghlColors.Primary,
                )
            }
            Spacer(Modifier.height(2.dp))
            Text(
                text = listing.title,
                style = MaterialTheme.typography.bodyMedium,
                color = iq.shaghl.core.ui.ShaghlColors.TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            listing.districtText?.let { place ->
                Spacer(Modifier.height(2.dp))
                Text(
                    text = place,
                    style = MaterialTheme.typography.bodySmall,
                    color = iq.shaghl.core.ui.ShaghlColors.TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}
