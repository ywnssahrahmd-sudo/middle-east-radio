package iq.shaghl.shaghl.dev

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.github.takahirom.roborazzi.captureRoboImage
import iq.shaghl.core.ui.ShaghlLanguage
import iq.shaghl.core.ui.ShaghlTheme
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

private val Navy = Color(0xFF0E2A47)
private val NavyDeep = Color(0xFF081627)
private val Brand = Color(0xFF0880BF)
private val TagBlue = Color(0xFF9FC3E0)

/** One phone-shaped splash proposal cell (200x430dp) with a number badge. */
@Composable
private fun ProposalCell(number: Int, content: @Composable () -> Unit) {
    Column {
        Box(
            Modifier.size(28.dp).clip(CircleShape).background(Brand),
            contentAlignment = Alignment.Center,
        ) {
            Text("$number", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
        }
        Spacer(Modifier.height(6.dp))
        Box(Modifier.width(200.dp).height(430.dp).clip(RoundedCornerShape(18.dp))) {
            content()
        }
    }
}

@Composable
private fun Rings(width: Dp, alpha: Float = 1f) {
    Image(
        painter = painterResource(R.drawable.splash_rings_blue),
        contentDescription = null,
        alpha = alpha,
        modifier = Modifier.width(width),
    )
}

@Composable
private fun SplashTitle(color: Color, size: Int) {
    Text("منصة شغل", fontSize = size.sp, fontWeight = FontWeight.Bold, color = color)
}

@Composable
private fun SplashTagline(color: Color) {
    Text("شغلك يبدأ من هنا", fontSize = 12.sp, color = color)
}

@Composable
private fun SplashBar(track: Color, fill: Color, width: Dp = 120.dp, height: Dp = 4.dp, fraction: Float = 0.6f) {
    Box(
        Modifier.width(width).height(height).clip(RoundedCornerShape(50)).background(track),
    ) {
        Box(
            Modifier.fillMaxWidth(fraction).height(height).clip(RoundedCornerShape(50)).background(fill),
        )
    }
}

/** 1: light clean - white background, blue rings, navy title. */
@Composable
private fun SplashP1() {
    Box(Modifier.fillMaxSize().background(Color.White), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Rings(92.dp)
            Spacer(Modifier.height(18.dp))
            SplashTitle(Navy, 26)
            Spacer(Modifier.height(120.dp))
            SplashTagline(Color(0xFF5B7A99))
            Spacer(Modifier.height(14.dp))
            SplashBar(Brand.copy(alpha = 0.15f), Brand)
        }
    }
}

/** 2: full brand-blue background, white rings. */
@Composable
private fun SplashP2() {
    Box(Modifier.fillMaxSize().background(Brand), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                Modifier.size(150.dp).clip(CircleShape).background(Color.White),
                contentAlignment = Alignment.Center,
            ) { Rings(96.dp) }
            Spacer(Modifier.height(22.dp))
            SplashTitle(Color.White, 28)
            Spacer(Modifier.height(100.dp))
            SplashTagline(Color.White.copy(alpha = 0.85f))
            Spacer(Modifier.height(14.dp))
            SplashBar(Color.White.copy(alpha = 0.25f), Color.White)
        }
    }
}

/** 3: navy with a frosted glass card holding rings+title. */
@Composable
private fun SplashP3() {
    Box(
        Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Navy, NavyDeep))),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                Modifier.width(160.dp).height(210.dp).clip(RoundedCornerShape(28.dp))
                    .background(Color.White.copy(alpha = 0.08f)),
                contentAlignment = Alignment.Center,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Rings(84.dp)
                    Spacer(Modifier.height(14.dp))
                    SplashTitle(Color.White, 24)
                }
            }
            Spacer(Modifier.height(70.dp))
            SplashTagline(TagBlue.copy(alpha = 0.85f))
            Spacer(Modifier.height(14.dp))
            SplashBar(Color.White.copy(alpha = 0.14f), Color.White.copy(alpha = 0.9f))
        }
    }
}

/** 4: diagonal navy->brand gradient, big rings, thick rounded bar. */
@Composable
private fun SplashP4() {
    Box(
        Modifier.fillMaxSize().background(
            Brush.linearGradient(
                listOf(NavyDeep, Navy, Brand),
                start = Offset(0f, 0f),
                end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY),
            ),
        ),
    ) {
        Box(Modifier.align(BiasAlignment(0f, -0.45f))) { Rings(120.dp) }
        Box(Modifier.align(BiasAlignment(0f, 0.02f))) { SplashTitle(Color.White, 30) }
        Box(Modifier.align(BiasAlignment(0f, 0.42f))) { SplashTagline(Color.White.copy(alpha = 0.85f)) }
        Box(Modifier.align(BiasAlignment(0f, 0.62f))) {
            SplashBar(Color.White.copy(alpha = 0.2f), Color.White, width = 150.dp, height = 6.dp)
        }
    }
}

/** 5: centered tight stack with a giant faint rings watermark behind. */
@Composable
private fun SplashP5() {
    Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Navy, NavyDeep)))) {
        Box(Modifier.align(Alignment.Center), contentAlignment = Alignment.Center) {
            Rings(320.dp, alpha = 0.06f)
        }
        Column(Modifier.align(Alignment.Center), horizontalAlignment = Alignment.CenterHorizontally) {
            Rings(72.dp)
            Spacer(Modifier.height(10.dp))
            SplashTitle(Color.White, 26)
            Spacer(Modifier.height(6.dp))
            SplashTagline(TagBlue.copy(alpha = 0.85f))
            Spacer(Modifier.height(26.dp))
            SplashBar(Color.White.copy(alpha = 0.14f), Color.White.copy(alpha = 0.9f))
        }
    }
}

/** 6: navy with a lighter wave at the bottom, rings upper, title middle. */
@Composable
private fun SplashP6() {
    Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Navy, NavyDeep)))) {
        Canvas(Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val path = androidx.compose.ui.graphics.Path().apply {
                moveTo(0f, h * 0.78f)
                cubicTo(w * 0.3f, h * 0.70f, w * 0.6f, h * 0.86f, w, h * 0.76f)
                lineTo(w, h)
                lineTo(0f, h)
                close()
            }
            drawPath(path, Color(0xFF123A5F))
            val path2 = androidx.compose.ui.graphics.Path().apply {
                moveTo(0f, h * 0.86f)
                cubicTo(w * 0.35f, h * 0.80f, w * 0.65f, h * 0.92f, w, h * 0.84f)
                lineTo(w, h)
                lineTo(0f, h)
                close()
            }
            drawPath(path2, Brand.copy(alpha = 0.35f))
        }
        Box(Modifier.align(BiasAlignment(0f, -0.42f))) { Rings(100.dp) }
        Box(Modifier.align(BiasAlignment(0f, -0.02f))) { SplashTitle(Color.White, 27) }
        Box(Modifier.align(BiasAlignment(0f, 0.22f))) { SplashTagline(TagBlue.copy(alpha = 0.85f)) }
        Box(Modifier.align(BiasAlignment(0f, 0.44f))) {
            SplashBar(Color.White.copy(alpha = 0.14f), Color.White.copy(alpha = 0.9f))
        }
    }
}

/** 4bi: 6 NEW splash proposals for Younis (rings + منصة شغل + tagline + 5s bar in each). */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w480dp-h1500dp-xhdpi")
class SplashProposalsShotTest {
    @Test
    fun splash_proposals_4bi() {
        captureRoboImage("app/build/outputs/roborazzi/splash_proposals_4bi.png") {
            ShaghlTheme(ShaghlLanguage.Arabic, darkTheme = false) {
                Surface(color = Color(0xFF1C1C1E)) {
                    Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(22.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(22.dp)) {
                            ProposalCell(1) { SplashP1() }
                            ProposalCell(2) { SplashP2() }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(22.dp)) {
                            ProposalCell(3) { SplashP3() }
                            ProposalCell(4) { SplashP4() }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(22.dp)) {
                            ProposalCell(5) { SplashP5() }
                            ProposalCell(6) { SplashP6() }
                        }
                    }
                }
            }
        }
    }
}
