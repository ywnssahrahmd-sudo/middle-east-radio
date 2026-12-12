package iq.shaghl.shaghl.dev

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import iq.shaghl.core.ui.ShaghlColors

/**
 * 4bp: the splash now sits on the night skyline background, so the name and the
 * sentence are near-white and the loading bar uses the yellow accent.
 * 4bi splash (his pick from the 4bi proposals sheet: #1, white clean, plus "اكتب جملة حلوة
 *  تحت كلمة منصة شغل"; 4bj: he renamed the app منصة شغل -> منصة تواصل): white background, his blue rings, "منصة عقارات العراق" in navy, the sentence
 *  "كل فرصة عمل بالعراق، بمكان واحد" small and muted directly under the name (it replaces the
 *  old bottom tagline), and the thin brand-blue loading bar that fills over the fixed 5 seconds.
 *  Always white, in light and dark mode, exactly as picked.
 */
@Composable
fun SplashScreen(strings: DemoStrings, darkMode: Boolean) {
    Box(
        Modifier.fillMaxSize(),
    ) {
        Column(
            Modifier.align(BiasAlignment(0f, -0.18f)),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Image(
                painter = painterResource(R.drawable.splash_rings_blue),
                contentDescription = null,
                // Same proportion he saw on the sheet: rings ~46% of screen width.
                modifier = Modifier.fillMaxWidth(0.46f),
            )
            Spacer(Modifier.height(22.dp))
            Text(
                "منصة عقارات العراق",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = ShaghlColors.TextPrimary,
            )
            Spacer(Modifier.height(10.dp))
            Text(
                "كل فرصة عمل بالعراق، بمكان واحد",
                fontSize = 13.sp,
                color = ShaghlColors.TextSecondary,
            )
        }
        // Thin brand-blue loading bar near the bottom edge, fills over the fixed 5 seconds.
        val progress = remember { Animatable(0f) }
        LaunchedEffect(Unit) { progress.animateTo(1f, tween(durationMillis = 5000, easing = LinearEasing)) }
        Box(
            Modifier.align(BiasAlignment(0f, 0.80f))
                .width(132.dp).height(4.dp).clip(RoundedCornerShape(50))
                .background(Color(0xFFF0B429).copy(alpha = 0.18f)),
        ) {
            Box(
                Modifier.fillMaxWidth(progress.value).height(4.dp).clip(RoundedCornerShape(50))
                    .background(Color(0xFFF0B429)),
            )
        }
    }
}
