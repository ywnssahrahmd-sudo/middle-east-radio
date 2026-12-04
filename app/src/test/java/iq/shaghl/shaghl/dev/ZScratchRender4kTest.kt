package iq.shaghl.shaghl.dev

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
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
class ZScratchRender4kTest {

    @Test
    fun composer_4k() {
        captureRoboImage("app/build/outputs/roborazzi/composer_4k.png") {
            ShaghlTheme(ShaghlLanguage.Arabic, darkTheme = false) {
                Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    PlatformCreate(
                        viewModel = ContentViewModel(),
                        userId = "u1",
                        token = { null },
                        refreshToken = { null },
                        isAdmin = false,
                        remaining = 3,
                        feedback = PlatformFeedback(LocalContext.current),
                        snackbar = remember { SnackbarHostState() },
                        onClose = {},
                        onPublished = {},
                    )
                }
            }
        }
    }
}
