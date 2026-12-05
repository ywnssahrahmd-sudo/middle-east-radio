package iq.shaghl.shaghl.dev

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.onRoot
import com.github.takahirom.roborazzi.captureRoboImage
import iq.shaghl.core.ui.ShaghlLanguage
import iq.shaghl.core.ui.ShaghlTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** 4bk shell: followers/following lists, follow toggle and the country >
 *  governorate > قضاء picker chain, all against the mock data. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w360dp-h800dp-xhdpi")
class FollowShellTest {
    @get:Rule
    val rule = createAndroidComposeRule<ComponentActivity>()

    private fun host(content: @androidx.compose.runtime.Composable () -> Unit) {
        rule.setContent {
            ShaghlTheme(ShaghlLanguage.Arabic, darkTheme = false) {
                Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) { content() }
            }
        }
        rule.waitForIdle()
    }

    @Test
    fun renderFollowersList() {
        host {
            FollowListScreen(Fs.followers, MockFollowStore.followers, { id -> MockFollowStore.toggle(MockFollowStore.followers, id) }, {})
        }
        rule.onRoot().captureRoboImage("app/app/build/outputs/roborazzi/followers_list_4bk.png")
    }

    @Test
    fun renderGeoPickerChain() {
        host {
            var country by remember { mutableStateOf(ARAB_COUNTRIES.first()) }
            var gov by remember { mutableStateOf<String?>(null) }
            var dist by remember { mutableStateOf<String?>(null) }
            Column(Modifier.verticalScroll(rememberScrollState())) {
                CountryPickerField(country, Fs.country) { country = it; gov = null; dist = null }
                GeoGovernorateField(country, gov) { gov = it; dist = null }
                if (gov != null) GeoDistrictField(country, gov, dist) { dist = it }
            }
        }
        rule.onNodeWithText(Fs.governorate).performClick()
        rule.waitForIdle()
        // the open dropdown adds a second root; capture the dropdown itself.
        rule.onAllNodes(androidx.compose.ui.test.isRoot())[1].captureRoboImage("app/app/build/outputs/roborazzi/geo_picker_4bk.png")
    }

    @Test
    fun followersListRendersAndToggles() {
        host {
            FollowListScreen(Fs.followers, MockFollowStore.followers, { id -> MockFollowStore.toggle(MockFollowStore.followers, id) }, {})
        }
        rule.onNodeWithText(Fs.followers).assertIsDisplayed()
        rule.onNodeWithText("حسين علي").assertIsDisplayed()
        // m1 starts not followed -> زهراء محمد (m2) starts followed, toggle shows متابعة.
        rule.onNodeWithText("زهراء محمد").assertIsDisplayed()
        assertEquals(true, MockFollowStore.followers.first { it.id == "m1" }.isFollowing == false)
        rule.onAllNodes(androidx.compose.ui.test.hasText(Fs.follow)).fetchSemanticsNodes()
        // tap the first متابعة button (m1) and confirm the toggle happened
        rule.onAllNodes(androidx.compose.ui.test.hasText(Fs.follow))[0].performClick()
        rule.waitForIdle()
        assertEquals(true, MockFollowStore.followers.first { it.id == "m1" }.isFollowing)
        MockFollowStore.toggle(MockFollowStore.followers, "m1") // restore
    }

    @Test
    fun followingListRenders() {
        host {
            FollowListScreen(Fs.following, MockFollowStore.following, {}, {})
        }
        rule.onNodeWithText("مطعم الريف").assertIsDisplayed()
        rule.onNodeWithText("مصطفى جاسم").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun countryGovernorateDistrictChain() {
        host {
            var country by remember { mutableStateOf(ARAB_COUNTRIES.first()) }
            var gov by remember { mutableStateOf<String?>(null) }
            var dist by remember { mutableStateOf<String?>(null) }
            Column(Modifier.verticalScroll(rememberScrollState())) {
                CountryPickerField(country, Fs.country) { country = it; gov = null; dist = null }
                GeoGovernorateField(country, gov) { gov = it; dist = null }
                if (gov != null) GeoDistrictField(country, gov, dist) { dist = it }
            }
        }
        // Iraq default: open the governorate menu and pick نينوى.
        rule.onNodeWithText(Fs.governorate).performClick()
        rule.waitForIdle()
        rule.onNodeWithText("نينوى").performClick()
        rule.waitForIdle()
        // district picker appears for نينوى; pick الموصل.
        rule.onNodeWithText(Fs.district).performClick()
        rule.waitForIdle()
        rule.onNodeWithText("الموصل").performClick()
        rule.waitForIdle()
        rule.onNodeWithText("الموصل").assertIsDisplayed()
        // switch to the UAE: governorate list comes from the geo dataset.
        rule.onNodeWithText("العراق").performClick()
        rule.waitForIdle()
        rule.onNodeWithText("الإمارات").performClick()
        rule.waitForIdle()
        rule.onNodeWithText(Fs.governorate).performClick()
        rule.waitForIdle()
        rule.onNodeWithText("دبي").assertIsDisplayed()
    }

    @Test
    fun statsRowOpensBothLists() {
        var opened = ""
        host {
            FollowStatsRow(128, 74, { opened = "followers" }, { opened = "following" })
        }
        rule.onNodeWithText(Fs.followers).performClick()
        assertEquals("followers", opened)
        rule.onNodeWithText(Fs.following).performClick()
        assertEquals("following", opened)
    }
}
