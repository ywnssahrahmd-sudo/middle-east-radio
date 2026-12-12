package iq.shaghl.shaghl.dev

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import iq.shaghl.core.ui.ShaghlColors
import iq.shaghl.core.ui.ShaghlLanguage
import iq.shaghl.core.ui.ShaghlPrimaryButton
import iq.shaghl.shaghl.dev.data.Listing

/**
 * One listing, opened from a card on العقارات or from home's paid section.
 * Blue restraint: the price and the primary contact action only.
 */
@Composable
fun ListingDetailScreen(
    language: ShaghlLanguage,
    listing: Listing,
    governorateName: String?,
    onBack: () -> Unit,
    onContact: () -> Unit,
    onReport: () -> Unit,
) {
    val backLabel = when (language) {
        ShaghlLanguage.Arabic -> "رجوع"
        ShaghlLanguage.Kurdish -> "گەڕانەوە"
        else -> "Back"
    }
    val contactLabel = when (language) {
        ShaghlLanguage.Arabic -> "تواصل مع المعلن"
        ShaghlLanguage.Kurdish -> "پەیوەندی بە خاوەن ڕیکلام"
        else -> "Contact the owner"
    }
    val reportLabel = when (language) {
        ShaghlLanguage.Arabic -> "إبلاغ عن الإعلان"
        ShaghlLanguage.Kurdish -> "ڕاپۆرتکردنی ڕیکلام"
        else -> "Report this listing"
    }
    val detailsTitle = when (language) {
        ShaghlLanguage.Arabic -> "التفاصيل"
        ShaghlLanguage.Kurdish -> "وردەکاری"
        else -> "Details"
    }
    val purposeLabel = if (listing.purpose == "rent") {
        when (language) {
            ShaghlLanguage.Arabic -> "للإيجار"
            ShaghlLanguage.Kurdish -> "بۆ بەکرێدان"
            else -> "For rent"
        }
    } else {
        when (language) {
            ShaghlLanguage.Arabic -> "للبيع"
            ShaghlLanguage.Kurdish -> "بۆ فرۆشتن"
            else -> "For sale"
        }
    }
    val typeLabel = when (listing.propertyType) {
        "house" -> when (language) {
            ShaghlLanguage.Arabic -> "بيت"
            ShaghlLanguage.Kurdish -> "خانوو"
            else -> "House"
        }
        "land" -> when (language) {
            ShaghlLanguage.Arabic -> "أرض"
            ShaghlLanguage.Kurdish -> "زەوی"
            else -> "Land"
        }
        "shop" -> when (language) {
            ShaghlLanguage.Arabic -> "محل"
            ShaghlLanguage.Kurdish -> "دوکان"
            else -> "Shop"
        }
        "office" -> when (language) {
            ShaghlLanguage.Arabic -> "مكتب"
            ShaghlLanguage.Kurdish -> "ئۆفیس"
            else -> "Office"
        }
        else -> when (language) {
            ShaghlLanguage.Arabic -> "شقة"
            ShaghlLanguage.Kurdish -> "شوقە"
            else -> "Apartment"
        }
    }
    val currency = if (listing.currency == "IQD") {
        when (language) {
            ShaghlLanguage.Arabic -> "د.ع"
            ShaghlLanguage.Kurdish -> "دینار"
            else -> "IQD"
        }
    } else listing.currency
    val place = listOfNotNull(governorateName, listing.districtText).joinToString(" · ")
    val facts = listOfNotNull(
        listing.areaSqm?.let { "$it م²" },
        listing.rooms?.let { "$it غرف" },
        listing.baths?.let { "$it حمام" },
        typeLabel,
    ).joinToString(" · ")

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Box(Modifier.fillMaxWidth().height(260.dp).background(ShaghlColors.Bg)) {
            listing.photoUrls.firstOrNull()?.let { url ->
                coil.compose.AsyncImage(
                    model = url,
                    contentDescription = listing.title,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop,
                )
            }
            Text(
                text = backLabel,
                style = MaterialTheme.typography.labelLarge,
                color = ShaghlColors.TextPrimary,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(12.dp)
                    .clip(RoundedCornerShape(50))
                    .background(ShaghlColors.Surface)
                    .border(1.dp, ShaghlColors.Hairline, RoundedCornerShape(50))
                    .clickable { onBack() }
                    .padding(horizontal = 12.dp, vertical = 6.dp),
            )
        }
        if (listing.photoUrls.size > 1) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                listing.photoUrls.drop(1).take(4).forEach { url ->
                    Box(Modifier.size(64.dp).clip(RoundedCornerShape(10.dp)).background(ShaghlColors.Bg)) {
                        coil.compose.AsyncImage(
                            model = url,
                            contentDescription = null,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop,
                        )
                    }
                }
            }
        }
        Column(Modifier.padding(horizontal = 20.dp)) {
            Spacer(Modifier.height(14.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "%,d".format(listing.price),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = ShaghlColors.Primary,
                )
                Spacer(Modifier.width(6.dp))
                Text(currency, style = MaterialTheme.typography.labelLarge, color = ShaghlColors.Primary)
                Spacer(Modifier.width(10.dp))
                Text(purposeLabel, style = MaterialTheme.typography.labelLarge, color = ShaghlColors.TextSecondary)
            }
            Spacer(Modifier.height(8.dp))
            Text(listing.title, style = MaterialTheme.typography.titleLarge, color = ShaghlColors.TextPrimary)
            if (place.isNotBlank()) {
                Spacer(Modifier.height(6.dp))
                Text(place, style = MaterialTheme.typography.bodyMedium, color = ShaghlColors.TextSecondary)
            }
            if (facts.isNotBlank()) {
                Spacer(Modifier.height(4.dp))
                Text(facts, style = MaterialTheme.typography.bodyMedium, color = ShaghlColors.TextSecondary)
            }
            listing.description?.let { desc ->
                Spacer(Modifier.height(18.dp))
                Text(detailsTitle, style = MaterialTheme.typography.titleMedium, color = ShaghlColors.TextPrimary)
                Spacer(Modifier.height(6.dp))
                Text(desc, style = MaterialTheme.typography.bodyMedium, color = ShaghlColors.TextSecondary)
            }
            Spacer(Modifier.height(24.dp))
            ShaghlPrimaryButton(text = contactLabel, onClick = onContact)
            Spacer(Modifier.height(10.dp))
            Text(
                text = reportLabel,
                style = MaterialTheme.typography.labelLarge,
                color = ShaghlColors.TextSecondary,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(50))
                    .clickable { onReport() }
                    .padding(vertical = 10.dp),
            )
            Spacer(Modifier.height(28.dp))
        }
    }
}
