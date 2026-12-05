package iq.shaghl.shaghl.dev

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.github.takahirom.roborazzi.captureRoboImage
import iq.shaghl.core.ui.ShaghlLanguage
import iq.shaghl.core.ui.ShaghlTheme
import iq.shaghl.shaghl.dev.auth.AuthViewModel
import iq.shaghl.shaghl.dev.data.ProfileResult
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** 4ay: render the new public profile page and the staged registration screens. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w390dp-h844dp-xxhdpi")
class PublicProfileShotTest {

    @Test
    fun public_profile_4ay() {
        ShimmerSkip.active = true
        captureRoboImage("app/build/outputs/roborazzi/public_profile_4ay.png") {
            ShaghlTheme(ShaghlLanguage.Arabic, darkTheme = false) {
                Surface(Modifier.fillMaxSize()) {
                    PublicProfileScreen(
                        strings = stringsFor(ShaghlLanguage.Arabic),
                        language = ShaghlLanguage.Arabic,
                        profile = ProfileResult(id = "u1", fullName = "عادل سعدون", profession = "كهربائي", avatarUrl = null),
                        token = { null },
                        onBack = {},
                        viewerId = "me",
                    )
                }
            }
        }
    }

    @Test
    fun registration_stage2_4ay() {
        captureRoboImage("app/build/outputs/roborazzi/registration_stage2_4ay.png") {
            ShaghlTheme(ShaghlLanguage.Arabic, darkTheme = false) {
                Surface(Modifier.fillMaxSize()) {
                    iq.shaghl.shaghl.dev.auth.RegistrationDetailsScreen(
                        vm = AuthViewModel(org.robolectric.RuntimeEnvironment.getApplication()),
                        strings = stringsFor(ShaghlLanguage.Arabic),
                        language = ShaghlLanguage.Arabic,
                    )
                }
            }
        }
    }
}
