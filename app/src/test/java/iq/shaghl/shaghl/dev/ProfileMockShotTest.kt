package iq.shaghl.shaghl.dev

import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MailOutline
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Construction
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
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

/** Proposal mock v2 (احترافي, LinkedIn-style) for the real profile page. NOT wired into the app. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w390dp-h844dp-xxhdpi")
class ProfileMockShotTest {
    @Test
    fun profile_proposal_mock() {
        captureRoboImage("app/build/outputs/roborazzi/profile_proposal_mock.png") {
            ShaghlTheme(ShaghlLanguage.Arabic, darkTheme = false) {
                Surface(Modifier.fillMaxSize(), color = Color(0xFFF2F2F7)) {
                    ProfileProposalMock()
                }
            }
        }
    }
}

private val MockBrand = Color(0xFF0880BF)

@Composable
private fun MockRow(icon: ImageVector, tint: Color, title: String, value: String? = null, danger: Boolean = false, toggle: Boolean = false, last: Boolean = false) {
    Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(36.dp).clip(CircleShape).background(tint.copy(alpha = 0.12f)), contentAlignment = Alignment.Center) {
            Icon(icon, null, tint = tint, modifier = Modifier.size(20.dp))
        }
        Spacer(Modifier.width(12.dp))
        Text(title, fontSize = 15.sp, color = if (danger) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface)
        Spacer(Modifier.weight(1f))
        if (value != null) Text(value, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        if (toggle) Switch(checked = true, onCheckedChange = {})
        if (!toggle && !danger) Icon(Icons.Filled.KeyboardArrowLeft, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(20.dp))
    }
    if (!last) Box(Modifier.padding(start = 62.dp, end = 14.dp).height(1.dp).fillMaxWidth().background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.07f)))
}

@Composable
private fun MockCard(content: @Composable () -> Unit) {
    Surface(shape = RoundedCornerShape(18.dp), color = Color.White, shadowElevation = 1.dp, modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp)) {
        Column { content() }
    }
}

@Composable
private fun MockSectionTitle(title: String) {
    Text(title, fontSize = 13.sp, color = MockBrand, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp))
}

@Composable
private fun ProfileProposalMock() {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Box {
            // header
            Column(Modifier.fillMaxWidth().background(androidx.compose.ui.graphics.Brush.verticalGradient(listOf(Color(0xFF2FA4D9), MockBrand))).padding(top = 26.dp, bottom = 52.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Box {
                    Box(Modifier.size(92.dp).clip(CircleShape).background(Color.White), contentAlignment = Alignment.Center) {
                        Box(Modifier.size(84.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.25f)), contentAlignment = Alignment.Center) {
                            Text("ع", fontSize = 34.sp, color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                    Icon(Icons.Filled.CheckCircle, null, tint = Color(0xFF4ADE80), modifier = Modifier.align(Alignment.BottomEnd).offset(x = 2.dp, y = 2.dp).size(26.dp).background(Color.White, CircleShape))
                }
                Spacer(Modifier.height(10.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("عادل سعدون", fontSize = 21.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    Spacer(Modifier.width(6.dp))
                    Icon(Icons.Filled.Edit, null, tint = Color.White.copy(alpha = 0.85f), modifier = Modifier.size(16.dp))
                }
                Text("كاشير", fontSize = 15.sp, color = Color.White.copy(alpha = 0.92f))
                Spacer(Modifier.height(2.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.LocationOn, null, tint = Color.White.copy(alpha = 0.8f), modifier = Modifier.size(14.dp))
                    Text("نينوي، الحمدانية", fontSize = 13.sp, color = Color.White.copy(alpha = 0.8f))
                }
            }
            // stats card overlapping the header
            Surface(shape = RoundedCornerShape(18.dp), color = Color.White, shadowElevation = 2.dp, modifier = Modifier.fillMaxWidth().align(Alignment.BottomCenter).padding(horizontal = 14.dp).offset(y = 26.dp)) {
                Row(Modifier.fillMaxWidth().padding(vertical = 14.dp)) {
                    listOf("12" to "طلب تقديم", "5" to "منشورات", "3" to "وظائف منشورة").forEachIndexed { i, (n, l) ->
                        Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(n, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = MockBrand)
                            Text(l, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        if (i < 2) Box(Modifier.width(1.dp).height(34.dp).background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)))
                    }
                }
            }
        }
        Spacer(Modifier.height(40.dp))
        // completeness card
        MockCard {
            Column(Modifier.padding(14.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("اكتمال الملف الشخصي", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.weight(1f))
                    Text("70%", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = MockBrand)
                }
                Spacer(Modifier.height(8.dp))
                LinearProgressIndicator(progress = { 0.7f }, modifier = Modifier.fillMaxWidth().height(6.dp).clip(CircleShape), color = MockBrand, trackColor = MockBrand.copy(alpha = 0.15f))
                Spacer(Modifier.height(6.dp))
                Text("أضف صورة ونبذة لزيادة ظهورك لأصحاب العمل", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        MockSectionTitle("عني")
        MockCard {
            MockRow(Icons.Filled.Edit, MockBrand, "نبذة عني", "اكتب نبذة…")
            MockRow(Icons.Filled.Construction, Color(0xFF8B5CF6), "مهنتي", "كاشير")
            MockRow(Icons.Filled.LocationOn, Color(0xFF22A06B), "المدينة", "نينوي", last = true)
        }
        MockSectionTitle("أعمالي")
        MockCard {
            Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(44.dp).clip(RoundedCornerShape(12.dp)).background(MockBrand.copy(alpha = 0.12f)), contentAlignment = Alignment.Center) {
                    Icon(Icons.Filled.Construction, null, tint = MockBrand, modifier = Modifier.size(24.dp))
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text("كاشير", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    Text("ماركت الرحمن • بغداد", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("2022 - الآن", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Icon(Icons.Filled.Edit, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
            }
            Box(Modifier.padding(horizontal = 14.dp).height(1.dp).fillMaxWidth().background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.07f)))
            Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(36.dp).clip(CircleShape).background(MockBrand.copy(alpha = 0.12f)), contentAlignment = Alignment.Center) {
                    Text("+", fontSize = 20.sp, color = MockBrand, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.width(12.dp))
                Text("أضف عملاً جديداً", fontSize = 15.sp, color = MockBrand)
            }
        }
        MockSectionTitle("زملائي")
        MockCard {
            Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                Row {
                    listOf("س", "م", "ح", "ر").forEachIndexed { i, ch ->
                        Box(Modifier.offset(x = (i * 8).dp).size(38.dp).clip(CircleShape).background(listOf(Color(0xFF8B5CF6), Color(0xFF22A06B), Color(0xFFF59E0B), Color(0xFF14B8A6))[i]).background(Color.White, CircleShape), contentAlignment = Alignment.Center) {
                            Text(ch, fontSize = 15.sp, color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                Spacer(Modifier.width(22.dp))
                Column(Modifier.weight(1f)) {
                    Text("14 زميل", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    Text("الأشخاص الذين تواصلت معهم", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Icon(Icons.Filled.KeyboardArrowLeft, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(20.dp))
            }
        }
        MockSectionTitle("نشاطي")
        MockCard {
            MockRow(Icons.Filled.List, Color(0xFFF59E0B), "منشوراتي", "5")
            MockRow(Icons.Filled.Send, MockBrand, "طلبات التقديم", "12")
            MockRow(iq.shaghl.core.ui.ShaghlIcons.Jobs, Color(0xFF14B8A6), "وظائفي المنشورة", "3", last = true)
        }
        MockSectionTitle("الاعدادات")
        MockCard {
            MockRow(Icons.Filled.Settings, Color(0xFF6B7280), "الوضع الداكن", toggle = true)
            MockRow(Icons.Filled.Language, MockBrand, "اللغة", "العربية")
            MockRow(Icons.Filled.Notifications, Color(0xFFF59E0B), "الاشعارات", last = true)
        }
        MockSectionTitle("عام")
        MockCard {
            MockRow(Icons.Filled.Security, Color(0xFF6B7280), "الشروط والاحكام")
            MockRow(Icons.Filled.Lock, Color(0xFF6B7280), "سياسة الخصوصية")
            MockRow(Icons.Filled.MailOutline, MockBrand, "تواصل معنا", last = true)
        }
        MockSectionTitle("الحساب")
        MockCard {
            MockRow(Icons.Filled.ExitToApp, MaterialTheme.colorScheme.error, "تسجيل الخروج", danger = true)
            MockRow(Icons.Filled.Delete, MaterialTheme.colorScheme.error, "حذف الحساب", danger = true, last = true)
        }
        Spacer(Modifier.height(30.dp))
    }
}
