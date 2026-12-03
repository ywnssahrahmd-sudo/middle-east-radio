package iq.shaghl.shaghl.dev

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

/**
 * Phase-1 static replica of the v62 home screen (from home_ar_light.png), so
 * the design system can be compared against the shipped Flutter build side by
 * side. Buttons are visual only; real screens arrive in later phases.
 */
@Composable
fun HomeScreen(strings: DemoStrings, visitKey: Int, modifier: Modifier = Modifier) {
    var loading by remember(visitKey) { mutableStateOf(true) }
    LaunchedEffect(visitKey) {
        delay(SHIMMER_SWEEP_MS.toLong())
        loading = false
    }
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        HomeTopBar(strings.appName)
        Crossfade(
            targetState = loading,
            animationSpec = tween(durationMillis = SHIMMER_CONTENT_FADE_IN_MS),
            label = "tab-cover",
        ) { isLoading ->
            if (isLoading) {
                ShimmerHomeCover(runKey = visitKey)
            } else {
        Column(
            modifier = Modifier.verticalScroll(rememberScrollState()),
        ) {
        Spacer(Modifier.height(18.dp))
        Text(
            text = strings.welcome,
            style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = strings.homeSubtitle,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(24.dp))

        HomeActionCard(
            title = strings.homeCardSearchTitle,
            subtitle = strings.homeCardSearchSubtitle,
            icon = ShaghlIcons.Search,
            filled = true,
        )
        Spacer(Modifier.height(14.dp))
        HomeActionCard(
            title = strings.homeCardPostTitle,
            subtitle = strings.homeCardPostSubtitle,
            icon = DemoIcons.Document,
            filled = true,
        )
        Spacer(Modifier.height(14.dp))
        HomeActionCard(
            title = strings.homeCardCompaniesTitle,
            subtitle = strings.homeCardCompaniesSubtitle,
            icon = DemoIcons.Buildings,
            filled = false,
        )
        Spacer(Modifier.height(24.dp))
        }
            }
        }
    }
}

@Composable
private fun HomeTopBar(title: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // Start side (right in RTL): requests (paper plane) first, then notifications.
        // Requests uses the filled Cupertino plane so it reads as the distinctive action.
        Icon(ShaghlIcons.PaperplaneFill, contentDescription = null,
            tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(26.6.dp))
        Spacer(Modifier.width(18.dp))
        Icon(ShaghlIcons.BellFill, contentDescription = null,
            tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(26.6.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.weight(1f),
            textAlign = TextAlign.Center,
        )
        // End side (left in RTL): search + settings.
        Icon(ShaghlIcons.Search, contentDescription = null,
            tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(26.6.dp))
        Spacer(Modifier.width(18.dp))
        Icon(ShaghlIcons.GearSolid, contentDescription = null,
            tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(26.6.dp))
    }
}

@Composable
private fun HomeActionCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    filled: Boolean,
) {
    val shape = RoundedCornerShape(22.dp)
    val container = if (filled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface
    val contentColor = if (filled) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
    val tileColor = if (filled) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.secondaryContainer
    val tileIconColor = if (filled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.primary

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clip(shape)
            .then(if (filled) Modifier else Modifier.border(1.dp, MaterialTheme.colorScheme.primary, shape))
            .background(container)
            .padding(horizontal = 18.dp, vertical = 22.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // Icon tile at the start side (right in RTL).
        Box(
            modifier = Modifier
                .size(62.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(tileColor),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, contentDescription = null, tint = tileIconColor, modifier = Modifier.size(30.dp))
        }
        Column(
            modifier = Modifier.weight(1f).padding(horizontal = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(text = title, style = MaterialTheme.typography.headlineSmall, color = contentColor)
            Spacer(Modifier.height(4.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = if (filled) contentColor.copy(alpha = 0.92f) else MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
        Icon(
            Icons.AutoMirrored.Filled.KeyboardArrowLeft,
            contentDescription = null,
            tint = if (filled) contentColor else MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.size(28.dp),
        )
    }
}
