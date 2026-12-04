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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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

/** Proposal mock for the real profile page (فعل الصفحة الشخصية). NOT wired into the app. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w390dp-h844dp-xxhdpi")
class ProfileMockShotTest {
    @Test
    fun profile_proposal_mock() {
        captureRoboImage("app/build/outputs/roborazzi/profile_proposal_mock.png") {
            ShaghlTheme(ShaghlLanguage.Arabic, darkTheme = false) {
                Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    ProfileProposalMock()
                }
            }
        }
    }
}

private val MockBrand = Color(0xFF0880BF)

@Composable
private fun MockRow(title: String, value: String? = null, danger: Boolean = false, toggle: Boolean = false) {
    Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(title, fontSize = 15.sp, color = if (danger) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface)
        Spacer(Modifier.weight(1f))
        if (value != null) Text(value, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        if (toggle) Switch(checked = true, onCheckedChange = {})
    }
    HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))
}

@Composable
private fun MockSection(title: String, content: @Composable () -> Unit) {
    Text(title, fontSize = 13.sp, color = MockBrand, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp))
    Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surface, tonalElevation = 1.dp, modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp)) {
        Column { content() }
    }
    Spacer(Modifier.height(14.dp))
}

@Composable
private fun ProfileProposalMock() {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(bottom = 24.dp)) {
        Box(Modifier.fillMaxWidth().background(MockBrand).padding(top = 26.dp, bottom = 20.dp), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(Modifier.size(84.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.25f)), contentAlignment = Alignment.Center) {
                    Text("ع", fontSize = 32.sp, color = Color.White, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(4.dp))
                Text("تغيير الصورة", fontSize = 11.sp, color = Color.White.copy(alpha = 0.8f))
                Spacer(Modifier.height(8.dp))
                Text("عادل سعدون  ✎", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.White)
                Text("daolaking@gmail.com", fontSize = 13.sp, color = Color.White.copy(alpha = 0.8f))
            }
        }
        Spacer(Modifier.height(14.dp))
        MockSection("عني") {
            MockRow("نبذة عني", "اكتب نبذة…")
            MockRow("مهنتي", "كاشير")
            MockRow("المدينة", "نينوي، الحمدانية")
        }
        MockSection("نشاطي") {
            MockRow("منشوراتي")
            MockRow("طلبات التقديم")
            MockRow("وظائفي المنشورة")
        }
        MockSection("الاعدادات") {
            MockRow("الوضع الداكن", toggle = true)
            MockRow("اللغة", "العربية")
            MockRow("الاشعارات")
        }
        MockSection("عام") {
            MockRow("الشروط والاحكام")
            MockRow("سياسة الخصوصية")
            MockRow("تواصل معنا")
        }
        MockSection("الحساب") {
            MockRow("تسجيل الخروج", danger = true)
            MockRow("حذف الحساب", danger = true)
        }
    }
}
