package iq.shaghl.shaghl.dev

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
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
