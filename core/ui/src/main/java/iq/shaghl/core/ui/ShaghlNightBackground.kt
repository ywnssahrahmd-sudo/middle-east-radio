package iq.shaghl.core.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource

/**
 * The app background (user, Dec 12 2026): flat #F2F3F5 with the Baghdad skyline
 * he picked held at low opacity along the bottom fifth, so it reads as a quiet
 * silhouette and never fights the content. Cone-topped tower, palms, low city
 * buildings and a hint of a bridge, as a vector so it stays crisp at any width.
 *
 * No gradient and no glow any more: the background is one flat colour, the
 * skyline is the only mark on it.
 */
@Composable
fun ShaghlNightBackground(
    modifier: Modifier = Modifier,
    showSkyline: Boolean = true,
    content: @Composable BoxScope.() -> Unit,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ShaghlColors.Bg),
    ) {
        if (showSkyline) {
            Image(
                painter = painterResource(R.drawable.bg_baghdad_skyline),
                contentDescription = null,
                contentScale = ContentScale.FillWidth,
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(0.18f)
                    .align(Alignment.BottomCenter)
                    // Low contrast on the light background: a watermark, not a graphic.
                    .alpha(0.10f),
            )
        }
        content()
    }
}
