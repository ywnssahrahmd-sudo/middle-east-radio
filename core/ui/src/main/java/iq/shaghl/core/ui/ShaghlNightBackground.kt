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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource

/**
 * The app's night background (user's pick, Dec 12 2026).
 *
 * A dark navy gradient from #0D1322 at the top through #16203A to #223050 near
 * the horizon, a low-opacity warm glow just above the horizon, and the Baghdad
 * skyline (cone-topped tower, palms, low city buildings, a hint of a bridge) as
 * a black vector silhouette anchored to the bottom fifth of the screen.
 *
 * Content is drawn on top and keeps its contrast because the skyline only
 * occupies the bottom band and the glow is held at 8% alpha. The floating
 * capsule bar and the banner slot sit over the silhouette, which is dark
 * enough for both.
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
            .background(
                Brush.verticalGradient(
                    colorStops = arrayOf(
                        0.00f to Color(0xFF0D1322),
                        0.55f to Color(0xFF16203A),
                        0.86f to Color(0xFF223050),
                        1.00f to Color(0xFF223050),
                    ),
                ),
            ),
    ) {
        if (showSkyline) {
            // Warm glow sitting on the horizon, very low opacity so text stays crisp.
            Box(
                Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(0.38f)
                    .align(Alignment.BottomCenter)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(Color(0x14FFB870), Color(0x00FFB870)),
                        ),
                    ),
            )
            Image(
                painter = painterResource(R.drawable.bg_baghdad_skyline),
                contentDescription = null,
                contentScale = ContentScale.FillWidth,
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(0.20f)
                    .align(Alignment.BottomCenter),
            )
        }
        content()
    }
}
