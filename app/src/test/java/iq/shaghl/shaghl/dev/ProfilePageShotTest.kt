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

    /** 4bf: the NAME stays exactly centered with the badge cluster hanging off its side; the
     *  employer briefcase is hidden on admin accounts but shown for normal employers. */
    @Test
    fun badge_row_4bf() {
        captureRoboImage("app/build/outputs/roborazzi/badge_row_4bf.png") {
            ShaghlTheme(ShaghlLanguage.Arabic, darkTheme = false) {
                Surface(color = Color(0xFF0880BF)) {
                    Column(Modifier.padding(24.dp)) {
                        // admin account: NO briefcase; Admin pill pinned to the far right edge
                        CenteredNameRow(name = "منصة شغل الرسمي", pinned = { AdminPill() }) {
                            VerifiedBadge()
                        }
                        Spacer(Modifier.height(4.dp))
                        Text("إدارة منصة شغل", color = Color.White, fontSize = 15.sp, modifier = Modifier.align(androidx.compose.ui.Alignment.CenterHorizontally))
                        Spacer(Modifier.height(24.dp))
                        // normal employer: briefcase restored
                        CenteredNameRow(name = "شركة البناء الحديث") {
                            VerifiedBadge()
                            Spacer(Modifier.width(6.dp))
                            TypeBadge("employer")
                        }
                        Spacer(Modifier.height(4.dp))
                        Text("صاحب عمل", color = Color.White, fontSize = 15.sp, modifier = Modifier.align(androidx.compose.ui.Alignment.CenterHorizontally))
                        Spacer(Modifier.height(24.dp))
                        // seeker: gray magnifier
                        CenteredNameRow(name = "عادل سعدون") {
                            VerifiedBadge()
                            Spacer(Modifier.width(6.dp))
                            TypeBadge("individual")
                        }
                        Spacer(Modifier.height(4.dp))
                        Text("نجار", color = Color.White, fontSize = 15.sp, modifier = Modifier.align(androidx.compose.ui.Alignment.CenterHorizontally))
                    }
                }
            }
        }
    }

    /** 4bh regression: a very long name with the full badge cluster used to crash with
     *  "measure() may not be called multiple times on the same Measurable" (double measure in
     *  CenteredNameRow). Renders the fallback path; a crash fails the test. */
    @Test
    fun badge_row_long_name_4bh() {
        captureRoboImage("app/build/outputs/roborazzi/badge_row_long_name_4bh.png") {
            ShaghlTheme(ShaghlLanguage.Arabic, darkTheme = false) {
                Surface(color = Color(0xFF0880BF)) {
                    androidx.compose.foundation.layout.Column(Modifier.padding(24.dp)) {
                        // very long name + seal + magnifier + Admin pill pinned right
                        CenteredNameRow(
                            name = "عادل سعدون محمد عبدالله الجبوري الطائي الكركوكي",
                            pinned = { AdminPill() },
                        ) {
                            VerifiedBadge()
                            Spacer(Modifier.width(6.dp))
                            TypeBadge("individual")
                        }
                        Spacer(Modifier.height(24.dp))
                        // rapid-change simulation: several recompositions with growing names in one pass
                        listOf("ع", "عادل", "عادل سعدون", "عادل سعدون محمد", "عادل سعدون محمد عبدالله الجبوري").forEach { n ->
                            CenteredNameRow(name = n) { VerifiedBadge() }
                            Spacer(Modifier.height(8.dp))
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
