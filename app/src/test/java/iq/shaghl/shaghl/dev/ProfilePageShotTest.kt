package iq.shaghl.shaghl.dev

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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

/** 4av: render the REAL حسابي page (empty state: no token, zero stats). */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w390dp-h844dp-xxhdpi")
class ProfilePageShotTest {
    @Test
    fun profile_page_4av() {
        ShimmerSkip.active = true // skip the loading cover: render the content state
        captureRoboImage("app/build/outputs/roborazzi/profile_page_4av.png") {
            ShaghlTheme(ShaghlLanguage.Arabic, darkTheme = false) {
                Surface(Modifier.fillMaxSize(), color = Color(0xFFF2F2F7)) {
                    ProfileTabScreen(
                        strings = stringsFor(ShaghlLanguage.Arabic),
                        language = ShaghlLanguage.Arabic,
                        onLanguageChange = {},
                        darkMode = false,
                        onDarkModeChange = {},
                        visitKey = 1,
                        accountEmail = "demo@shaghl.iq",
                        fetchAccountName = { "عادل سعدون" },
                    )
                }
            }
        }
    }

    /** 4bc: render the header name-row pieces on the blue header: verified seal + Admin pill + type badges. */
    @Test
    fun badge_row_4bc() {
        captureRoboImage("app/build/outputs/roborazzi/badge_row_4bc.png") {
            ShaghlTheme(ShaghlLanguage.Arabic, darkTheme = false) {
                Surface(color = Color(0xFF0880BF)) {
                    Column(Modifier.padding(24.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("عادل سعدون", color = Color.White, fontSize = 21.sp, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.width(6.dp))
                            VerifiedBadge()
                            Spacer(Modifier.width(6.dp))
                            AdminPill()
                            Spacer(Modifier.width(6.dp))
                            TypeBadge("employer")
                        }
                        Spacer(Modifier.height(16.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("عادل سعدون", color = Color.White, fontSize = 21.sp, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.width(6.dp))
                            VerifiedBadge()
                            Spacer(Modifier.width(6.dp))
                            TypeBadge("individual")
                        }
                    }
                }
            }
        }
    }

    @Test
    fun profile_page_4ax_dark() {
        ShimmerSkip.active = true
        captureRoboImage("app/build/outputs/roborazzi/profile_page_4ax_dark.png") {
            ShaghlTheme(ShaghlLanguage.Arabic, darkTheme = true) {
                Surface(Modifier.fillMaxSize(), color = androidx.compose.material3.MaterialTheme.colorScheme.background) {
                    ProfileTabScreen(
                        strings = stringsFor(ShaghlLanguage.Arabic),
                        language = ShaghlLanguage.Arabic,
                        onLanguageChange = {},
                        darkMode = true,
                        onDarkModeChange = {},
                        visitKey = 1,
                        accountEmail = "demo@shaghl.iq",
                        fetchAccountName = { "عادل سعدون" },
                    )
                }
            }
        }
    }
}
