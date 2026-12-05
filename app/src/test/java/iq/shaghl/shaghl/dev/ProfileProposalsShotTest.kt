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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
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

private val PBrand = Color(0xFF0880BF)
private val PNavy = Color(0xFF0E2A47)
private val PNavyDeep = Color(0xFF081627)
private val PBg = Color(0xFFF2F2F7)

@Composable
private fun PAvatar(size: Int, ring: Color? = null) {
    Box(
        Modifier.size(size.dp).clip(CircleShape)
            .background(PBrand.copy(alpha = 0.18f))
            .then(if (ring != null) Modifier.border(3.dp, ring, CircleShape) else Modifier),
        contentAlignment = Alignment.Center,
    ) {
        Text("ع", color = PBrand, fontWeight = FontWeight.Bold, fontSize = (size / 2.4).sp)
    }
}

/** The fixed rule in every proposal: name centered, verified badge beside it, Admin pill far right.
 *  LTR wrapper keeps CenterEnd on the visual right even in the RTL app. */
@Composable
private fun PNameRow(nameColor: Color, pillColor: Color = Color.White, pillText: Color = PBrand, onDark: Boolean = false) {
    CompositionLocalProvider(androidx.compose.ui.platform.LocalLayoutDirection provides androidx.compose.ui.unit.LayoutDirection.Ltr) {
        Box(Modifier.fillMaxWidth()) {
            Row(Modifier.align(Alignment.Center), verticalAlignment = Alignment.CenterVertically) {
                Text("عادل سعدون", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = nameColor,
                    maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                    modifier = Modifier.widthIn(max = 100.dp))
                Spacer(Modifier.width(5.dp))
                Box(Modifier.size(15.dp).clip(CircleShape).background(if (onDark) Color.White else PBrand), contentAlignment = Alignment.Center) {
                    Text("✓", color = if (onDark) PBrand else Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                }
            }
            Box(
                Modifier.align(Alignment.CenterEnd).clip(RoundedCornerShape(50)).background(pillColor).padding(horizontal = 8.dp, vertical = 2.dp),
            ) {
                Text("Admin", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = pillText)
            }
        }
    }
}

@Composable
private fun PStat(label: String, value: String, numColor: Color, labelColor: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = numColor)
        Text(label, fontSize = 10.sp, color = labelColor)
    }
}

@Composable
private fun PMenuRow(label: String, dark: Boolean = false) {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp))
            .background(if (dark) Color.White.copy(alpha = 0.06f) else Color.White)
            .padding(horizontal = 12.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(22.dp).clip(CircleShape).background(PBrand.copy(alpha = 0.14f)), contentAlignment = Alignment.Center) {
            Box(Modifier.size(8.dp).clip(CircleShape).background(PBrand))
        }
        Spacer(Modifier.width(10.dp))
        Text(label, fontSize = 12.sp, color = if (dark) Color.White else Color(0xFF1C1C1E))
    }
}

@Composable
private fun PCell(number: Int, content: @Composable () -> Unit) {
    Column {
        Box(Modifier.size(28.dp).clip(CircleShape).background(PBrand), contentAlignment = Alignment.Center) {
            Text("$number", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
        }
        Spacer(Modifier.height(6.dp))
        Box(Modifier.width(200.dp).height(430.dp).clip(RoundedCornerShape(18.dp)).background(PBg)) { content() }
    }
}

/** 1: blue header with a white card overlapping it; avatar + name + stats inside the card. */
@Composable
private fun ProfileP1() {
    Box(Modifier.fillMaxSize()) {
        Box(Modifier.fillMaxWidth().height(150.dp).background(Brush.verticalGradient(listOf(PBrand, Color(0xFF056199)))))
        Column(Modifier.fillMaxSize().padding(horizontal = 14.dp)) {
            Spacer(Modifier.height(90.dp))
            Column(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(Color.White).padding(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                PAvatar(56, ring = PBrand)
                Spacer(Modifier.height(8.dp))
                PNameRow(Color(0xFF1C1C1E))
                Text("نجار · الموصل", fontSize = 11.sp, color = Color.Gray)
                Spacer(Modifier.height(10.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    PStat("طلب تقديم", "12", PBrand, Color.Gray)
                    PStat("المهارات", "5", PBrand, Color.Gray)
                    PStat("التقييم", "4.8", PBrand, Color.Gray)
                }
            }
            Spacer(Modifier.height(14.dp))
            PMenuRow("تعديل الاسم")
            Spacer(Modifier.height(8.dp))
            PMenuRow("اللغة")
        }
    }
}

/** 2: tall blue header filling the top half; stats as chips under the name. */
@Composable
private fun ProfileP2() {
    Column(Modifier.fillMaxSize()) {
        Column(
            Modifier.fillMaxWidth().height(250.dp).background(Brush.verticalGradient(listOf(Color(0xFF0A6FA8), PBrand))).padding(top = 30.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            PAvatar(64, ring = Color.White)
            Spacer(Modifier.height(8.dp))
            PNameRow(Color.White, pillColor = Color.White, pillText = PBrand, onDark = true)
            Text("نجار · الموصل", fontSize = 11.sp, color = Color.White.copy(alpha = 0.85f))
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("12 طلب", "5 مهارات", "4.8 ★").forEach {
                    Box(Modifier.clip(RoundedCornerShape(50)).background(Color.White.copy(alpha = 0.2f)).padding(horizontal = 10.dp, vertical = 4.dp)) {
                        Text(it, fontSize = 11.sp, color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
        Column(Modifier.padding(14.dp)) {
            PMenuRow("تعديل الاسم")
            Spacer(Modifier.height(8.dp))
            PMenuRow("الوضع الداكن")
        }
    }
}

/** 3: thin blue app bar; light stats band; content in section cards. */
@Composable
private fun ProfileP3() {
    Column(Modifier.fillMaxSize()) {
        Box(Modifier.fillMaxWidth().height(46.dp).background(PBrand), contentAlignment = Alignment.Center) {
            Text("حسابي", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
        }
        Column(Modifier.fillMaxWidth().background(Color.White).padding(vertical = 12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            PAvatar(52)
            Spacer(Modifier.height(6.dp))
            PNameRow(Color(0xFF1C1C1E))
            Text("نجار · الموصل", fontSize = 11.sp, color = Color.Gray)
        }
        Row(Modifier.fillMaxWidth().background(PBrand.copy(alpha = 0.10f)).padding(vertical = 10.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
            PStat("طلب تقديم", "12", PBrand, Color(0xFF3D5A73))
            PStat("المهارات", "5", PBrand, Color(0xFF3D5A73))
            PStat("التقييم", "4.8", PBrand, Color(0xFF3D5A73))
        }
        Column(Modifier.padding(14.dp)) {
            PMenuRow("تعديل الاسم")
            Spacer(Modifier.height(8.dp))
            PMenuRow("تسجيل الخروج")
        }
    }
}

/** 4: dark navy profile with a blue glow behind the avatar. */
@Composable
private fun ProfileP4() {
    Column(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(PNavy, PNavyDeep))).padding(14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Spacer(Modifier.height(26.dp))
        Box(contentAlignment = Alignment.Center) {
            Box(Modifier.size(90.dp).clip(CircleShape).background(PBrand.copy(alpha = 0.25f)))
            PAvatar(58, ring = PBrand)
        }
        Spacer(Modifier.height(10.dp))
        PNameRow(Color.White, pillColor = PBrand, pillText = Color.White, onDark = true)
        Text("نجار · الموصل", fontSize = 11.sp, color = Color(0xFF9FC3E0))
        Spacer(Modifier.height(16.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("12" to "طلب تقديم", "5" to "المهارات", "4.8" to "التقييم").forEach { (v, l) ->
                Column(
                    Modifier.weight(1f).clip(RoundedCornerShape(14.dp)).background(Color.White.copy(alpha = 0.06f)).padding(vertical = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(v, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = PBrand)
                    Text(l, fontSize = 10.sp, color = Color(0xFF9FC3E0))
                }
            }
        }
        Spacer(Modifier.height(14.dp))
        PMenuRow("تعديل الاسم", dark = true)
        Spacer(Modifier.height(8.dp))
        PMenuRow("اللغة", dark = true)
    }
}

/** 5: cover band with diagonal stripes, avatar overlapping, stats as a 2x2 grid. */
@Composable
private fun ProfileP5() {
    Box(Modifier.fillMaxSize()) {
        Column {
            Box(Modifier.fillMaxWidth().height(110.dp).background(PBrand)) {
                Row(Modifier.fillMaxSize(), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) {
                    repeat(6) { Box(Modifier.width(14.dp).height(140.dp).offset(y = (-10).dp).background(Color.White.copy(alpha = 0.07f))) }
                }
            }
            Spacer(Modifier.height(34.dp))
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                PNameRow(Color(0xFF1C1C1E))
                Text("نجار · الموصل", fontSize = 11.sp, color = Color.Gray)
                Spacer(Modifier.height(12.dp))
                Row(Modifier.padding(horizontal = 14.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("12" to "طلب تقديم", "5" to "المهارات").forEach { (v, l) ->
                        Column(Modifier.weight(1f).clip(RoundedCornerShape(14.dp)).background(Color.White).padding(10.dp)) {
                            Text(v, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = PBrand)
                            Text(l, fontSize = 10.sp, color = Color.Gray)
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
                Row(Modifier.padding(horizontal = 14.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("4.8" to "التقييم", "9" to "زملاء").forEach { (v, l) ->
                        Column(Modifier.weight(1f).clip(RoundedCornerShape(14.dp)).background(Color.White).padding(10.dp)) {
                            Text(v, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = PBrand)
                            Text(l, fontSize = 10.sp, color = Color.Gray)
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
                Column(Modifier.padding(horizontal = 14.dp)) { PMenuRow("تعديل الاسم") }
            }
        }
        Box(Modifier.fillMaxWidth().padding(top = 74.dp), contentAlignment = Alignment.Center) { PAvatar(64, ring = Color.White) }
    }
}

/** 6: minimal white, thin blue accent line under the name, big number row, round icon rows. */
@Composable
private fun ProfileP6() {
    Column(Modifier.fillMaxSize().background(Color.White).padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Spacer(Modifier.height(24.dp))
        PAvatar(60)
        Spacer(Modifier.height(8.dp))
        PNameRow(Color(0xFF1C1C1E))
        Text("نجار · الموصل", fontSize = 11.sp, color = Color.Gray)
        Spacer(Modifier.height(6.dp))
        Box(Modifier.width(44.dp).height(3.dp).clip(RoundedCornerShape(50)).background(PBrand))
        Spacer(Modifier.height(16.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
            PStat("طلب تقديم", "12", Color(0xFF1C1C1E), Color.Gray)
            PStat("المهارات", "5", Color(0xFF1C1C1E), Color.Gray)
            PStat("التقييم", "4.8", Color(0xFF1C1C1E), Color.Gray)
        }
        Spacer(Modifier.height(16.dp))
        PMenuRow("تعديل الاسم")
        Spacer(Modifier.height(8.dp))
        PMenuRow("الوضع الداكن")
    }
}

/** 4bi: 6 profile-screen proposals for Younis (name centered + badge + Admin pill right in all). */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w480dp-h1500dp-xhdpi")
class ProfileProposalsShotTest {
    @Test
    fun profile_proposals_4bi() {
        captureRoboImage("app/build/outputs/roborazzi/profile_proposals_4bi.png") {
            ShaghlTheme(ShaghlLanguage.Arabic, darkTheme = false) {
                Surface(color = Color(0xFF1C1C1E)) {
                    Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(22.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(22.dp)) {
                            PCell(1) { ProfileP1() }
                            PCell(2) { ProfileP2() }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(22.dp)) {
                            PCell(3) { ProfileP3() }
                            PCell(4) { ProfileP4() }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(22.dp)) {
                            PCell(5) { ProfileP5() }
                            PCell(6) { ProfileP6() }
                        }
                    }
                }
            }
        }
    }
}
