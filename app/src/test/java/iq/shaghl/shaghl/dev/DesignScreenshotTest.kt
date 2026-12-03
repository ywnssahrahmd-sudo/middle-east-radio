package iq.shaghl.shaghl.dev

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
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
class DesignScreenshotTest {

    @Test
    fun home_light_arabic() {
        captureRoboImage("app/build/outputs/roborazzi/home_light_ar.png") {
            ShaghlTheme(ShaghlLanguage.Arabic, darkTheme = false) {
                Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    HomeScreen(stringsFor(ShaghlLanguage.Arabic))
                }
            }
        }
    }

    @Test
    fun home_dark_arabic() {
        captureRoboImage("app/build/outputs/roborazzi/home_dark_ar.png") {
            ShaghlTheme(ShaghlLanguage.Arabic, darkTheme = true) {
                Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    HomeScreen(stringsFor(ShaghlLanguage.Arabic))
                }
            }
        }
    }

    @Test
    fun home_light_kurdish() {
        captureRoboImage("app/build/outputs/roborazzi/home_light_ckb.png") {
            ShaghlTheme(ShaghlLanguage.Kurdish, darkTheme = false) {
                Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    HomeScreen(stringsFor(ShaghlLanguage.Kurdish))
                }
            }
        }
    }

    @Test
    fun shell_light_arabic() {
        captureRoboImage("app/build/outputs/roborazzi/shell_light_ar.png") {
            ShaghlTheme(ShaghlLanguage.Arabic, darkTheme = false) {
                Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    MainShellForTest()
                }
            }
        }
    }
}
