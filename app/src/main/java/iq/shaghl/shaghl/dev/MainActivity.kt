package iq.shaghl.shaghl.dev

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import iq.shaghl.core.ui.ShaghlBottomBar
import iq.shaghl.core.ui.ShaghlIcons
import iq.shaghl.core.ui.ShaghlLanguage
import iq.shaghl.core.ui.ShaghlTab
import iq.shaghl.core.ui.ShaghlTheme
import iq.shaghl.core.ui.ShaghlMotion
import iq.shaghl.core.ui.ShimmerPostsCover
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import iq.shaghl.shaghl.dev.auth.AuthFlow
import iq.shaghl.shaghl.dev.auth.AuthViewModel
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            var language by remember { mutableStateOf(ShaghlLanguage.Arabic) }
            var darkMode by remember { mutableStateOf(false) }
            var showSplash by remember { mutableStateOf(true) }

            LaunchedEffect(Unit) {
                delay(2000)
                showSplash = false
            }

            ShaghlTheme(language = language, darkTheme = darkMode) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background,
                ) {
                    val authVm: AuthViewModel = viewModel()
                    val session by authVm.session.collectAsStateWithLifecycle()
                    val restored by authVm.restored.collectAsStateWithLifecycle()
                    LaunchedEffect(Unit) {
                        // Absolute cap: the splash must open even if restore hangs on the network.
                        kotlinx.coroutines.withTimeoutOrNull(4_000) { authVm.restore() }
                        authVm.markRestored()
                    }
                    if (showSplash || !restored) {
                        SplashScreen(stringsFor(language), darkMode)
                    } else if (session == null) {
                        AuthFlow(authVm, stringsFor(language))
                    } else {
                        MainShell(
                            language = language,
                            onLanguageChange = { language = it },
                            darkMode = darkMode,
                            onDarkModeChange = { darkMode = it },
                            accountEmail = session!!.email,
                            fetchAccountName = { authVm.fetchFullName() },
                            onSignOut = { authVm.signOut() },
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun MainShellForTest() {
    var language by remember { mutableStateOf(ShaghlLanguage.Arabic) }
    var darkMode by remember { mutableStateOf(false) }
    MainShell(
        language = language,
        onLanguageChange = { language = it },
        darkMode = darkMode,
        onDarkModeChange = { darkMode = it },
        accountEmail = "demo@shaghl.iq",
        fetchAccountName = { "Demo User" },
        onSignOut = {},
    )
}

@Composable
private fun MainShell(
    language: ShaghlLanguage,
    onLanguageChange: (ShaghlLanguage) -> Unit,
    darkMode: Boolean,
    onDarkModeChange: (Boolean) -> Unit,
    accountEmail: String,
    fetchAccountName: suspend () -> String,
    onSignOut: () -> Unit,
) {
    val strings = stringsFor(language)
    var selectedTab by remember { mutableIntStateOf(0) }
    val haze = remember { HazeState() }
    // Bump on every tab switch so list tabs replay their one-shot shimmer cover.
    var visitCounter by remember { mutableIntStateOf(0) }

    val tabs = listOf(
        ShaghlTab(strings.tabHome, ShaghlIcons.House, ShaghlIcons.HouseFill),
        ShaghlTab(strings.tabJobs, ShaghlIcons.Jobs, ShaghlIcons.JobsFill),
        ShaghlTab(strings.tabPlatform, ShaghlIcons.Platform, ShaghlIcons.PlatformFill),
        ShaghlTab(strings.tabMessages, ShaghlIcons.Messages, ShaghlIcons.MessagesFill, badgeCount = 3),
        ShaghlTab(strings.tabProfile, ShaghlIcons.Profile, ShaghlIcons.ProfileFill, badgeDot = true, iconScale = 1.05f),
    )

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            ShaghlBottomBar(
                tabs = tabs,
                selectedIndex = selectedTab,
                onTabSelected = { index, isReselect ->
                    selectedTab = index
                    visitCounter++ // switch or reselect: replay the cover, per v62 tab behavior
                },
                haze = haze,
            )
        },
    ) { padding ->
        AnimatedContent(
            targetState = selectedTab,
            transitionSpec = { ShaghlMotion.page() },
            label = "tab-switch",
            modifier = Modifier.hazeSource(haze),
        ) { tab ->
            when (tab) {
                0 -> HomeScreen(strings, visitCounter, modifier = Modifier.padding(padding))
                1 -> ListTabScreen(strings.tabJobs, strings, visitCounter, modifier = Modifier.padding(padding))
                2 -> ListTabScreen(strings.tabPlatform, strings, visitCounter, modifier = Modifier.padding(padding), skeleton = { ShimmerPostsCover(runKey = it) })
                3 -> ListTabScreen(strings.tabMessages, strings, visitCounter, modifier = Modifier.padding(padding))
                4 -> ProfileTabScreen(
                    strings = strings,
                    language = language,
                    onLanguageChange = onLanguageChange,
                    darkMode = darkMode,
                    onDarkModeChange = onDarkModeChange,
                    visitKey = visitCounter,
                    accountEmail = accountEmail,
                    fetchAccountName = fetchAccountName,
                    onSignOut = onSignOut,
                    modifier = Modifier.padding(padding),
                )
            }
        }
    }
}
