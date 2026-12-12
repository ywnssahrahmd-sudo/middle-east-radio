package iq.shaghl.shaghl.dev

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import iq.shaghl.core.ui.ShaghlColors
import iq.shaghl.core.ui.ShaghlLanguage
import iq.shaghl.core.ui.ShaghlPrimaryButton
import iq.shaghl.shaghl.dev.data.GovName
import iq.shaghl.shaghl.dev.data.Listing

/**
 * العقارات tab: the real listing feed from public.listings.
 *
 * States are real, not decorative: loading skeletons while the first page
 * loads, the live empty state when nothing active exists, and a retryable
 * error when the request fails (Iraqi mobile data drops; a silent blank screen
 * would read as "no properties").
 *
 * Blue restraint: #0099DA only on the add action, the active filter chip and
 * the price figure. Cards, borders and labels stay neutral.
 */
@Composable
fun PropertiesTabScreen(
    language: ShaghlLanguage,
    viewModel: ListingsViewModel,
    token: suspend () -> String?,
    refreshToken: suspend () -> String?,
    userId: String?,
    onOpenPost: () -> Unit,
    onOpenListing: (Listing) -> Unit = {},
    onReport: (String) -> Unit = {},
    modifier: Modifier = Modifier,
    refreshKey: Int = 0,
) {
    val state by viewModel.listings.collectAsStateWithLifecycle()
    val govs by viewModel.governorates.collectAsStateWithLifecycle()
    val myGov by viewModel.myGovernorate.collectAsStateWithLifecycle()
    var filter by remember { mutableIntStateOf(0) }
    var govFilter by remember { mutableStateOf<Int?>(null) }
    var govTouched by remember { mutableStateOf(false) }

    LaunchedEffect(refreshKey) {
        viewModel.load(token, refreshToken)
        viewModel.loadGovernorates(token, refreshToken)
        viewModel.loadMyGovernorate(token, refreshToken, userId)
    }
    // Iraq-wide app: the list opens on the viewer's own governorate, and any
    // explicit pick (including "all") wins from then on.
    LaunchedEffect(myGov) { if (!govTouched && myGov != null) govFilter = myGov }

    val title = when (language) {
        ShaghlLanguage.Arabic -> "العقارات"
        ShaghlLanguage.Kurdish -> "خانووبەرەکان"
        else -> "Properties"
    }
    val empty = when (language) {
        ShaghlLanguage.Arabic -> "لا توجد عقارات منشورة بعد"
        ShaghlLanguage.Kurdish -> "هێشتا خانووبەرە بڵاونەکراوەتەوە"
        else -> "No properties listed yet"
    }
    val hint = when (language) {
        ShaghlLanguage.Arabic -> "أول ما ينشر عقار راح يظهر هنا: للبيع أو للإيجار، بالصور والسعر والمنطقة."
        ShaghlLanguage.Kurdish -> "یەکەم خانووبەرە لێرە دەردەکەوێت."
        else -> "The first listing appears here: for sale or rent, with photos, price and area."
    }
    val filters = when (language) {
        ShaghlLanguage.Arabic -> listOf("الكل", "للبيع", "للإيجار")
        ShaghlLanguage.Kurdish -> listOf("هەموو", "بۆ فرۆشتن", "بۆ بەکرێدان")
        else -> listOf("All", "For sale", "For rent")
    }
    val postLabel = when (language) {
        ShaghlLanguage.Arabic -> "أضف عقار"
        ShaghlLanguage.Kurdish -> "خانووبەرە زیاد بکە"
        else -> "Add a property"
    }
    val retryLabel = when (language) {
        ShaghlLanguage.Arabic -> "إعادة المحاولة"
        ShaghlLanguage.Kurdish -> "دووبارە هەوڵ بدە"
        else -> "Try again"
    }
    val errorTitle = when (language) {
        ShaghlLanguage.Arabic -> "تعذّر تحميل العقارات"
        ShaghlLanguage.Kurdish -> "نەتوانرا خانووبەرەکان باربکرێن"
        else -> "Could not load properties"
    }

    fun govLabel(g: GovName): String = when (language) {
        ShaghlLanguage.Arabic -> g.ar
        ShaghlLanguage.Kurdish -> g.ckb
        else -> g.en
    }.ifBlank { g.ar }

    val allLabel = when (language) {
        ShaghlLanguage.Arabic -> "كل المحافظات"
        ShaghlLanguage.Kurdish -> "هەموو پارێزگاکان"
        else -> "All governorates"
    }
    val govLabelText = when (language) {
        ShaghlLanguage.Arabic -> "المحافظة"
        ShaghlLanguage.Kurdish -> "پارێزگا"
        else -> "Governorate"
    }
    val govOptions = govs.toSortedMap().map { entry -> entry.key to govLabel(entry.value) }
    val govPickLabels = listOf(allLabel) + govOptions.map { it.second }

    val purposeFilter = when (filter) {
        1 -> "sale"
        2 -> "rent"
        else -> null
    }
    val rows = state.data.orEmpty().filter { row ->
        (purposeFilter == null || row.purpose == purposeFilter) &&
            (govFilter == null || row.governorateId == govFilter)
    }

    Column(modifier = modifier.fillMaxSize()) {
        Spacer(Modifier.height(28.dp))
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall,
                color = ShaghlColors.TextPrimary,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = postLabel,
                style = MaterialTheme.typography.labelLarge,
                color = ShaghlColors.Primary,
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .clickable { onOpenPost() }
                    .padding(horizontal = 10.dp, vertical = 6.dp),
            )
        }
        Spacer(Modifier.height(14.dp))
        Box(Modifier.fillMaxWidth().padding(horizontal = 20.dp)) {
            GeoOptionsField(
                selected = if (govFilter == null) allLabel else (govOptions.firstOrNull { it.first == govFilter }?.second ?: allLabel),
                placeholder = allLabel,
                options = govPickLabels,
                label = govLabelText,
            ) { picked ->
                govTouched = true
                govFilter = if (picked == allLabel) null else govOptions.firstOrNull { it.second == picked }?.first
            }
        }
        Spacer(Modifier.height(14.dp))
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            filters.forEachIndexed { i, label ->
                val active = i == filter
                Box(
                    Modifier
                        .clip(RoundedCornerShape(50))
                        .background(if (active) ShaghlColors.Primary else ShaghlColors.Surface)
                        .border(1.dp, if (active) ShaghlColors.Primary else ShaghlColors.Hairline, RoundedCornerShape(50))
                        .clickable { filter = i }
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelLarge,
                        color = if (active) ShaghlColors.OnPrimary else ShaghlColors.TextSecondary,
                    )
                }
            }
        }
        Spacer(Modifier.height(18.dp))

        when {
            state.data == null && !state.error -> {
                Column(Modifier.padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    repeat(3) { ListingSkeleton() }
                }
            }

            state.error -> {
                Column(
                    Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = errorTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = ShaghlColors.TextPrimary,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = state.errorDetail.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        color = ShaghlColors.TextSecondary,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(Modifier.height(14.dp))
                    ShaghlPrimaryButton(text = retryLabel, onClick = { viewModel.load(token, refreshToken) })
                }
            }

            rows.isEmpty() -> {
                Box(Modifier.fillMaxWidth().padding(horizontal = 20.dp), contentAlignment = Alignment.Center) {
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(ShaghlColors.Surface)
                            .border(1.dp, ShaghlColors.Hairline, RoundedCornerShape(16.dp))
                            .padding(horizontal = 20.dp, vertical = 28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            text = empty,
                            style = MaterialTheme.typography.titleMedium,
                            color = ShaghlColors.TextPrimary,
                            textAlign = TextAlign.Center,
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = hint,
                            style = MaterialTheme.typography.bodyMedium,
                            color = ShaghlColors.TextSecondary,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            }

            else -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 2.dp, bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    items(rows, key = { it.id }) { listing ->
                        ListingCard(
                            listing = listing,
                            language = language,
                            govs = govs,
                            onClick = { onOpenListing(listing) },
                            onReport = { onReport(listing.id) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ListingSkeleton() {
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(ShaghlColors.Surface)
            .border(1.dp, ShaghlColors.Hairline, RoundedCornerShape(16.dp)),
    ) {
        Box(Modifier.fillMaxWidth().height(170.dp).background(ShaghlColors.Bg))
        Column(Modifier.padding(14.dp)) {
            Box(Modifier.width(120.dp).height(18.dp).clip(RoundedCornerShape(6.dp)).background(ShaghlColors.Bg))
            Spacer(Modifier.height(10.dp))
            Box(Modifier.fillMaxWidth().height(14.dp).clip(RoundedCornerShape(6.dp)).background(ShaghlColors.Bg))
            Spacer(Modifier.height(8.dp))
            Box(Modifier.width(160.dp).height(12.dp).clip(RoundedCornerShape(6.dp)).background(ShaghlColors.Bg))
        }
    }
}

/** Photos lead the card; the price is the only blue figure on it. */
@Composable
private fun ListingCard(
    listing: Listing,
    language: ShaghlLanguage,
    govs: Map<Int, GovName>,
    onClick: () -> Unit,
    onReport: () -> Unit,
) {
    val photo = listing.photoUrls.firstOrNull()
    val govName = listing.governorateId?.let { id ->
        govs[id]?.let { g ->
            when (language) {
                ShaghlLanguage.Arabic -> g.ar
                ShaghlLanguage.Kurdish -> g.ckb
                else -> g.en
            }.ifBlank { null }
        }
    }
    val place = listOfNotNull(govName, listing.districtText).joinToString(" · ")
    val facts = listOfNotNull(
        listing.areaSqm?.let { "$it م²" },
        listing.rooms?.let { "$it غرف" },
        listing.baths?.let { "$it حمام" },
    ).joinToString(" · ")
    val priceText = "%,d".format(listing.price)
    val currency = if (listing.currency == "IQD") {
        when (language) {
            ShaghlLanguage.Arabic -> "د.ع"
            ShaghlLanguage.Kurdish -> "دینار"
            else -> "IQD"
        }
    } else listing.currency

    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(ShaghlColors.Surface)
            .border(1.dp, ShaghlColors.Hairline, RoundedCornerShape(16.dp))
            .clickable { onClick() },
    ) {
        Box(Modifier.fillMaxWidth().height(170.dp).background(ShaghlColors.Bg)) {
            if (photo != null) {
                coil.compose.AsyncImage(
                    model = photo,
                    contentDescription = listing.title,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop,
                )
            }
        }
        Column(Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = priceText,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = ShaghlColors.Primary,
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = currency,
                    style = MaterialTheme.typography.labelMedium,
                    color = ShaghlColors.Primary,
                )
            }
            Spacer(Modifier.height(4.dp))
            Text(
                text = listing.title,
                style = MaterialTheme.typography.titleSmall,
                color = ShaghlColors.TextPrimary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            if (place.isNotBlank() || facts.isNotBlank()) {
                Spacer(Modifier.height(6.dp))
                Text(
                    text = listOf(place, facts).filter { it.isNotBlank() }.joinToString("  ·  "),
                    style = MaterialTheme.typography.bodySmall,
                    color = ShaghlColors.TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                Text(
                    text = when (language) {
                        ShaghlLanguage.Arabic -> "إبلاغ"
                        ShaghlLanguage.Kurdish -> "ڕاپۆرت"
                        else -> "Report"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = ShaghlColors.TextSecondary,
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .clickable { onReport() }
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                )
            }
        }
    }
}
