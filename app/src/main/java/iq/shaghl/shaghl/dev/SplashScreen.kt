package iq.shaghl.shaghl.dev

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * 4bf splash (his crop of sheet #1 + "this, with a loading bar, 5 seconds"): navy vertical gradient
 *  with a SUBTLE soft radial glow behind the rings (no visible disc edge), white rings upper-middle,
 *  "منصة شغل" lower, small tagline "شغلك يبدأ من هنا" near the bottom, and a thin loading bar that
 *  fills over the fixed 5 seconds.
 */
@Composable
fun SplashScreen(strings: DemoStrings, darkMode: Boolean) {
    Box(
        Modifier.fillMaxSize().background(
            Brush.verticalGradient(listOf(Color(0xFF0E2A47), Color(0xFF081627))),
        ),
    ) {
        // Subtle radial glow centered on the rings: fades to fully transparent, so no disc edge.
        Canvas(Modifier.fillMaxSize()) {
            drawRect(
                Brush.radialGradient(
                    0.0f to Color(0xFF1B4E7E).copy(alpha = 0.30f),
                    0.55f to Color(0xFF1B4E7E).copy(alpha = 0.12f),
                    1.0f to Color.Transparent,
                    center = Offset(size.width / 2f, size.height * 0.36f),
                    radius = size.width * 0.85f,
                ),
            )
        }
        // Rings in the upper-middle.
        Image(
            // 4bg (Younis sent the blue rings with "هذا"): his exact rings, 10% smaller (108dp).
            painter = painterResource(R.drawable.splash_rings_blue),
            contentDescription = null,
            modifier = Modifier.align(BiasAlignment(0f, -0.30f)).width(108.dp),
        )
        // Title lower.
        Text(
            // 4bg (Younis): bigger title, moved higher.
            "منصة شغل",
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            modifier = Modifier.align(BiasAlignment(0f, -0.02f)),
        )
        // Small tagline near the bottom.
        Text(
            "شغلك يبدأ من هنا",
            fontSize = 12.sp,
            color = Color(0xFF9FC3E0).copy(alpha = 0.8f),
            modifier = Modifier.align(BiasAlignment(0f, 0.55f)),
        )
        // Thin loading bar near the bottom edge, fills over the fixed 5 seconds.
        val progress = remember { Animatable(0f) }
        LaunchedEffect(Unit) { progress.animateTo(1f, tween(durationMillis = 5000, easing = LinearEasing)) }
        Box(
            Modifier.align(BiasAlignment(0f, 0.82f))
                .width(132.dp).height(4.dp).clip(RoundedCornerShape(50))
                .background(Color.White.copy(alpha = 0.14f)),
        ) {
            Box(
                Modifier.fillMaxWidth(progress.value).height(4.dp).clip(RoundedCornerShape(50))
                    .background(Color.White.copy(alpha = 0.9f)),
            )
        }
    }
}
