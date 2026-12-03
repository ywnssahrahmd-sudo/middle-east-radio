package iq.shaghl.shaghl.dev

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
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
                    HomeScreen(stringsFor(ShaghlLanguage.Arabic), 0)
                }
            }
        }
    }

    @Test
    fun home_dark_arabic() {
        captureRoboImage("app/build/outputs/roborazzi/home_dark_ar.png") {
            ShaghlTheme(ShaghlLanguage.Arabic, darkTheme = true) {
                Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    HomeScreen(stringsFor(ShaghlLanguage.Arabic), 0)
                }
            }
        }
    }

    @Test
    fun home_light_kurdish() {
        captureRoboImage("app/build/outputs/roborazzi/home_light_ckb.png") {
            ShaghlTheme(ShaghlLanguage.Kurdish, darkTheme = false) {
                Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    HomeScreen(stringsFor(ShaghlLanguage.Kurdish), 0)
                }
            }
        }
    }

    @Test
    fun jobs_error_arabic() {
        captureRoboImage("app/build/outputs/roborazzi/jobs_error_ar.png") {
            ShaghlTheme(ShaghlLanguage.Arabic, darkTheme = false) {
                Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    JobsTabScreen(
                        strings = stringsFor(ShaghlLanguage.Arabic),
                        language = ShaghlLanguage.Arabic,
                        visitKey = 1,
                        viewModel = ContentViewModel(),
                        token = { null },
                        refreshToken = { null },
                        onOpenDetails = {},
                        accountType = "company",
                        accountTypeError = null,
                        onRetryAccountType = {},
                        onPostJob = {},
                    )
                }
            }
        }
    }

    @Test
    fun postjob_arabic() {
        captureRoboImage("app/build/outputs/roborazzi/postjob_ar.png") {
            ShaghlTheme(ShaghlLanguage.Arabic, darkTheme = false) {
                Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    PostJobOverlayScreen(
                        strings = stringsFor(ShaghlLanguage.Arabic),
                        language = ShaghlLanguage.Arabic,
                        viewModel = ContentViewModel(),
                        userId = "u",
                        token = { null },
                        refreshToken = { null },
                        onBack = {},
                    )
                }
            }
        }
    }

    @Test
    fun jobs_accounttype_error_arabic() {
        captureRoboImage("app/build/outputs/roborazzi/jobs_acctype_error_ar.png") {
            ShaghlTheme(ShaghlLanguage.Arabic, darkTheme = false) {
                Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    JobsTabScreen(
                        strings = stringsFor(ShaghlLanguage.Arabic),
                        language = ShaghlLanguage.Arabic,
                        visitKey = 1,
                        viewModel = ContentViewModel(),
                        token = { null },
                        refreshToken = { null },
                        onOpenDetails = {},
                        accountType = null,
                        accountTypeError = "HTTP 400: test detail",
                        onRetryAccountType = {},
                        onPostJob = {},
                    )
                }
            }
        }
    }

    @Test
    fun jobs_fab_above_bottombar() {
        captureRoboImage("app/build/outputs/roborazzi/jobs_fab_bar_ar.png") {
            ShaghlTheme(ShaghlLanguage.Arabic, darkTheme = false) {
                val strings = stringsFor(ShaghlLanguage.Arabic)
                val tabs = listOf(
                    iq.shaghl.core.ui.ShaghlTab(strings.tabHome, iq.shaghl.core.ui.ShaghlIcons.House, iq.shaghl.core.ui.ShaghlIcons.HouseFill),
                    iq.shaghl.core.ui.ShaghlTab(strings.tabJobs, iq.shaghl.core.ui.ShaghlIcons.Jobs, iq.shaghl.core.ui.ShaghlIcons.JobsFill),
                    iq.shaghl.core.ui.ShaghlTab(strings.tabPlatform, iq.shaghl.core.ui.ShaghlIcons.Platform, iq.shaghl.core.ui.ShaghlIcons.PlatformFill),
                    iq.shaghl.core.ui.ShaghlTab(strings.tabMessages, iq.shaghl.core.ui.ShaghlIcons.Messages, iq.shaghl.core.ui.ShaghlIcons.MessagesFill),
                    iq.shaghl.core.ui.ShaghlTab(strings.tabProfile, iq.shaghl.core.ui.ShaghlIcons.Profile, iq.shaghl.core.ui.ShaghlIcons.ProfileFill),
                )
                androidx.compose.material3.Scaffold(
                    containerColor = MaterialTheme.colorScheme.background,
                    bottomBar = { iq.shaghl.core.ui.ShaghlBottomBar(tabs, 1, { _, _ -> }, null) },
                ) { padding ->
                    JobsTabScreen(
                        strings = strings,
                        language = ShaghlLanguage.Arabic,
                        visitKey = 1,
                        viewModel = ContentViewModel(),
                        token = { null },
                        refreshToken = { null },
                        onOpenDetails = {},
                        accountType = "company",
                        accountTypeError = null,
                        onRetryAccountType = {},
                        onPostJob = {},
                        modifier = Modifier.padding(padding),
                    )
                }
            }
        }
    }

    @Test
    fun posts_error_arabic() {
        captureRoboImage("app/build/outputs/roborazzi/posts_error_ar.png") {
            ShaghlTheme(ShaghlLanguage.Arabic, darkTheme = false) {
                Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    PostsTabScreen(
                        strings = stringsFor(ShaghlLanguage.Arabic),
                        visitKey = 1,
                        viewModel = ContentViewModel(),
                        userId = "demo",
                        token = { null },
                        refreshToken = { null },
                    )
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
