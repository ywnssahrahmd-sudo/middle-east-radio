package iq.shaghl.core.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import coil.compose.AsyncImage
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView

/**
 * One banner slot, one visible banner (user's instruction, Dec 12 2026).
 *
 * The slot is swappable: AdMob fills it by default, an admin-managed in-house
 * paid banner can fill it instead (image, target, active flag served from
 * Supabase), and when neither is available it collapses to nothing so the
 * layout does not leave a hole. Never both at once.
 *
 * Ad IDs live in [BannerConfig] only, so swapping the test IDs for his real
 * ones is a one-line change.
 */
object BannerConfig {
    /** Google's official AdMob test app id and banner unit id. Replace with his real ones. */
    const val ADMOB_APP_ID = "ca-app-pub-3940256099942544~3347511713"
    const val ADMOB_BANNER_UNIT_ID = "ca-app-pub-3940256099942544/6300978111"
}

/** What the slot shows right now. Exactly one of these is live at a time. */
sealed interface BannerFill {
    /** AdMob banner fill, the default provider. */
    data class AdMob(val unitId: String = BannerConfig.ADMOB_BANNER_UNIT_ID) : BannerFill

    /** In-house paid banner, managed from the admin panel. */
    data class InHouse(val id: String, val imageUrl: String, val targetUrl: String? = null) : BannerFill

    /** Nothing to show: the slot takes no space. */
    data object None : BannerFill
}

/**
 * The slot itself: 56dp tall, flat, hairline border, 16dp radius, matching the
 * card language of the dark theme. Sits above the floating capsule bottom bar.
 */
@Composable
fun ShaghlBannerSlot(
    fill: BannerFill,
    modifier: Modifier = Modifier,
    onInHouseClick: (BannerFill.InHouse) -> Unit = {},
) {
    if (fill is BannerFill.None) return
    val shape = RoundedCornerShape(16.dp)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp)
            .clip(shape)
            .background(ShaghlColors.Surface)
            .border(BorderStroke(1.dp, ShaghlColors.Hairline), shape),
    ) {
        when (fill) {
            is BannerFill.AdMob -> AdMobBanner(fill.unitId)
            is BannerFill.InHouse -> InHouseBanner(fill, onInHouseClick)
            BannerFill.None -> Unit
        }
    }
}

@Composable
private fun AdMobBanner(unitId: String) {
    val context = LocalContext.current
    val adView = remember(unitId) {
        AdView(context).apply {
            setAdSize(AdSize.BANNER)
            this.adUnitId = unitId
        }
    }
    // Pause/resume with the host lifecycle so the SDK never polls in the background.
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner, adView) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> adView.resume()
                Lifecycle.Event.ON_PAUSE -> adView.pause()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        adView.loadAd(AdRequest.Builder().build())
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            adView.pause()
            adView.destroy()
        }
    }
    AndroidView(factory = { adView }, modifier = Modifier.fillMaxSize())
}

@Composable
private fun InHouseBanner(fill: BannerFill.InHouse, onClick: (BannerFill.InHouse) -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .clickable(enabled = fill.targetUrl != null) { onClick(fill) },
    ) {
        AsyncImage(
            model = fill.imageUrl,
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
        )
        if (fill.targetUrl == null) {
            Text(
                text = "",
                color = Color.Transparent,
                maxLines = 1,
                overflow = TextOverflow.Clip,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(4.dp),
            )
        }
    }
}
