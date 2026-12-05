package iq.shaghl.shaghl.dev

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.animation.core.animateFloat
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * 4bc splash (his pick #3 from the new-logo sheet): white background, centered brand-blue app-icon
 * tile (rounded square) with the white rings logo, "منصة شغل" in brand blue below, thin blue loading bar.
 * Timing (his word): exactly 5 seconds, fixed.
 */
@Composable
fun SplashScreen(strings: DemoStrings, darkMode: Boolean) {
    Box(
        Modifier.fillMaxSize().background(Color.White),
    ) {
        Column(
            Modifier.align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                Modifier.size(120.dp).clip(RoundedCornerShape(28.dp)).background(Color(0xFF0880BF)),
                contentAlignment = Alignment.Center,
            ) {
                Image(
                    painter = painterResource(R.drawable.shaghl_mark_white),
                    contentDescription = null,
                    modifier = Modifier.fillMaxWidth(0.72f),
                )
            }
            Spacer(Modifier.height(22.dp))
            Text("منصة شغل", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0880BF))
        }
        // thin loading bar: looping brand-blue fill
        val t = androidx.compose.animation.core.rememberInfiniteTransition(label = "splash-bar")
        val p by t.animateFloat(
            0.1f, 1f,
            androidx.compose.animation.core.infiniteRepeatable(androidx.compose.animation.core.tween(1400, easing = androidx.compose.animation.core.LinearEasing)),
            label = "p",
        )
        Box(Modifier.align(Alignment.BottomCenter).padding(bottom = 60.dp).width(120.dp).height(4.dp).clip(CircleShape).background(Color(0xFF0880BF).copy(alpha = 0.20f))) {
            Box(Modifier.fillMaxWidth(p).height(4.dp).clip(CircleShape).background(Color(0xFF0880BF)))
        }
    }
}
