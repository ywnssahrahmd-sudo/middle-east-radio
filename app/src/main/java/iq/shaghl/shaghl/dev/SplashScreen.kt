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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.animation.core.animateFloat
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * 4at splash (Younis picked option 2 + the words from option 5): blue gradient with soft circles,
 * the white emblem, small "منصة" above big "شغل", white tagline, then "وظائف  فرص  تواصل",
 * white loading bar. Replaces splash 10 (the globe-in-غ wordmark). Same in light and dark mode.
 */
@Composable
fun SplashScreen(strings: DemoStrings, darkMode: Boolean) {
    Box(
        Modifier.fillMaxSize().background(
            Brush.verticalGradient(listOf(Color(0xFF2FA4D9), Color(0xFF0880BF), Color(0xFF056392))),
        ),
    ) {
        // soft decorative circles, like option 2
        Box(Modifier.align(Alignment.TopEnd).offset(x = 70.dp, y = (-70).dp).size(220.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.10f)))
        Box(Modifier.align(Alignment.BottomStart).offset(x = (-80).dp, y = 80.dp).size(260.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.07f)))
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Image(
                painter = painterResource(R.drawable.shaghl_emblem_white),
                contentDescription = null,
                modifier = Modifier.size(120.dp),
            )
            Spacer(Modifier.height(20.dp))
            Text("منصة", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.White)
            Text("شغل", fontSize = 56.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
            Spacer(Modifier.height(14.dp))
            Text(
                text = "شغلك يبدأ من هنا",
                fontSize = 14.sp,
                color = Color.White.copy(alpha = 0.85f),
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "وظائف  فرص  تواصل",
                fontSize = 12.sp,
                color = Color.White.copy(alpha = 0.65f),
                textAlign = TextAlign.Center,
            )
        }
        // thin loading bar: looping white fill
        val t = androidx.compose.animation.core.rememberInfiniteTransition(label = "splash-bar")
        val p by t.animateFloat(
            0.1f, 1f,
            androidx.compose.animation.core.infiniteRepeatable(androidx.compose.animation.core.tween(1400, easing = androidx.compose.animation.core.LinearEasing)),
            label = "p",
        )
        Box(Modifier.align(Alignment.BottomCenter).padding(bottom = 60.dp).width(120.dp).height(4.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.30f))) {
            Box(Modifier.fillMaxWidth(p).height(4.dp).clip(CircleShape).background(Color.White))
        }
    }
}
