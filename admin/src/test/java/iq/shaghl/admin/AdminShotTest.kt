package iq.shaghl.admin

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.github.takahirom.roborazzi.captureRoboImage
import iq.shaghl.core.ui.ShaghlLanguage
import iq.shaghl.core.ui.ShaghlTheme
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w390dp-h844dp-xxhdpi")
class AdminShotTest {
    @Test
    fun login() {
        captureRoboImage("build/outputs/roborazzi/admin_login.png") {
            ShaghlTheme(ShaghlLanguage.Arabic, darkTheme = false) {
                Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) { LoginScreen(null) {} }
            }
        }
    }

    @Test
    fun home() {
        captureRoboImage("build/outputs/roborazzi/admin_home.png") {
            ShaghlTheme(ShaghlLanguage.Arabic, darkTheme = false) {
                Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) { AdminHome(Session("t", "r", "u")) {} }
            }
        }
    }

    @Test
    fun user_detail_v4() {
        val profile = org.json.JSONObject(
            "{" +
                "\"id\":\"u1\",\"full_name\":\"عادل سعدون\",\"account_type\":\"seeker\"," +
                "\"profession\":\"كاشير\",\"is_suspended\":false,\"is_verified\":false" +
                "}",
        )
        captureRoboImage("build/outputs/roborazzi/admin_user_detail_v4.png") {
            ShaghlTheme(ShaghlLanguage.Arabic, darkTheme = false) {
                Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    androidx.compose.foundation.layout.Column(Modifier.padding(24.dp)) {
                        Text("التفاصيل — عادل سعدون", style = MaterialTheme.typography.titleMedium)
                        androidx.compose.foundation.layout.Spacer(Modifier.height(16.dp))
                        DetailActions(userActs(Session("t", "r", "u"), profile, false), false, null) {}
                    }
                }
            }
        }
    }
}
