package iq.shaghl.shaghl.dev

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.animation.core.animateFloat
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import iq.shaghl.core.ui.ShaghlIcons

/**
 * 4as splash (Younis picked option 10, colors inverted): light grey background, "منصة" dark teal, "شغل" brand blue,
 * and the blue globe sits in place of the letter غ: منصة ش[globe]ل. Same in light and dark mode.
 */
/** Medium-weight Kufi so the letters ش and ل match the globe's line weight. */
@OptIn(androidx.compose.ui.text.ExperimentalTextApi::class)
private val LineKufi = androidx.compose.ui.text.font.FontFamily(
    androidx.compose.ui.text.font.Font(
        R.font.noto_kufi_arabic,
        weight = FontWeight.Medium,
        variationSettings = androidx.compose.ui.text.font.FontVariation.Settings(androidx.compose.ui.text.font.FontVariation.weight(500)),
    ),
)

@Composable
fun SplashScreen(strings: DemoStrings, darkMode: Boolean) {
    val blue = Color(0xFF0880BF)
    Box(Modifier.fillMaxSize().background(Color(0xFFF2F2F7))) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            androidx.compose.runtime.CompositionLocalProvider(androidx.compose.ui.platform.LocalLayoutDirection provides androidx.compose.ui.unit.LayoutDirection.Rtl) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("منصة ", fontSize = 36.sp, fontWeight = FontWeight.ExtraBold, color = Color.Black)
                    Text("شـ", fontSize = 36.sp, fontFamily = LineKufi, color = blue)
                    Box(Modifier.size(38.dp), contentAlignment = Alignment.Center) {
                        Icon(ShaghlIcons.Platform, null, tint = blue, modifier = Modifier.size(38.dp))
                        // the dot of the letter غ stays above the globe
                        Box(Modifier.align(Alignment.TopCenter).offset(y = (-11).dp).size(7.dp).clip(CircleShape).background(blue))
                    }
                    Text("ـل", fontSize = 36.sp, fontFamily = LineKufi, color = blue)
                }
            }
            Spacer(Modifier.height(14.dp))
            Text(
                text = "شغلك يبدأ من هنا",
                fontSize = 14.sp,
                color = Color(0xFF889099),
                textAlign = TextAlign.Center,
            )
        }
        // thin loading bar (splash 8 style): looping fill
        val t = androidx.compose.animation.core.rememberInfiniteTransition(label = "splash-bar")
        val p by t.animateFloat(
            0.1f, 1f,
            androidx.compose.animation.core.infiniteRepeatable(androidx.compose.animation.core.tween(1400, easing = androidx.compose.animation.core.LinearEasing)),
            label = "p",
        )
        Box(Modifier.align(Alignment.BottomCenter).padding(bottom = 60.dp).width(120.dp).height(4.dp).clip(CircleShape).background(Color(0xFFDBE7EE))) {
            Box(Modifier.fillMaxWidth(p).height(4.dp).clip(CircleShape).background(blue))
        }
    }
}
