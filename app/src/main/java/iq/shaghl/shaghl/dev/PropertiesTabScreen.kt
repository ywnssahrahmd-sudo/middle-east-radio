package iq.shaghl.shaghl.dev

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import iq.shaghl.core.ui.ShaghlColors
import iq.shaghl.core.ui.ShaghlLanguage

/**
 * العقارات tab (user, Dec 12 2026): the property listing surface that replaces
 * the old jobs tab. Home stays the paid-ads surface.
 *
 * The listings domain does not exist on the backend yet, so this screen shows
 * the real empty state rather than mock properties: once the listings table,
 * media and the paid flag land, this list fills from it and the filter chips
 * become live (sale / rent, governorate, district, property type, price).
 */
@Composable
fun PropertiesTabScreen(
    language: ShaghlLanguage,
    modifier: Modifier = Modifier,
) {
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

    Column(modifier = modifier.fillMaxSize()) {
        Spacer(Modifier.height(28.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall,
            color = ShaghlColors.TextPrimary,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
        )
        Spacer(Modifier.height(14.dp))
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            filters.forEachIndexed { i, label ->
                Box(
                    Modifier
                        .clip(RoundedCornerShape(50))
                        .background(if (i == 0) ShaghlColors.Primary else ShaghlColors.Surface)
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelLarge,
                        color = if (i == 0) ShaghlColors.OnPrimary else ShaghlColors.TextSecondary,
                    )
                }
            }
        }
        Spacer(Modifier.height(20.dp))
        Box(Modifier.fillMaxWidth().padding(horizontal = 20.dp), contentAlignment = Alignment.Center) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(ShaghlColors.Surface)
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
}
