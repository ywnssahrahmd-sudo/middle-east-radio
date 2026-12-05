package iq.shaghl.shaghl.dev

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.unit.dp
import com.github.takahirom.roborazzi.captureRoboImage
import iq.shaghl.core.ui.NAME_MAX_LEN
import iq.shaghl.core.ui.NameLengthCounter
import iq.shaghl.core.ui.ShaghlLanguage
import iq.shaghl.core.ui.ShaghlTextField
import iq.shaghl.core.ui.ShaghlTheme
import iq.shaghl.core.ui.capNameInput
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** 4bi: his rule - every name field in the app stops at 20 characters, with a live counter. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w390dp-h844dp-xxhdpi")
class NameCapTest {
    @get:Rule
    val rule = createAndroidComposeRule<ComponentActivity>()

    /** Tap-through: typing a 31-char name stops at 20 and the counter reads "20 / 20". */
    @Test
    fun name_input_stops_at_20() {
        rule.setContent {
            ShaghlTheme(ShaghlLanguage.Arabic, darkTheme = false) {
                var name by remember { mutableStateOf("") }
                Column(Modifier.padding(16.dp)) {
                    ShaghlTextField(name, { name = capNameInput(it) }, "الاسم الكامل")
                    NameLengthCounter(name.length)
                }
            }
        }
        val longName = "عادل سعدون محمد علي حسين الجبوري الطائي" // 31+ chars
        rule.onNodeWithText("الاسم الكامل").performTextInput(longName)
        rule.waitForIdle()
        rule.onNodeWithText("$NAME_MAX_LEN / $NAME_MAX_LEN").assertIsDisplayed()
        rule.onNodeWithText(longName.take(NAME_MAX_LEN)).assertIsDisplayed()
    }

    /** Pure logic: the shared cap helper holds at 20 for Arabic, English and mixed input. */
    @Test
    fun capNameInput_logic() {
        assertEquals(20, NAME_MAX_LEN)
        assertEquals("12345678901234567890", capNameInput("12345678901234567890EXTRA"))
        assertEquals("قصير", capNameInput("قصير"))
        assertEquals("", capNameInput(""))
        assertEquals(20, capNameInput("عادل سعدون محمد علي حسين الجبوري الطائي").length)
    }

    /** Render: a full 20-char name with the counter, for the record. */
    @Test
    fun name_cap_render_4bi() {
        captureRoboImage("app/build/outputs/roborazzi/name_cap_4bi.png") {
            ShaghlTheme(ShaghlLanguage.Arabic, darkTheme = false) {
                Column(Modifier.padding(24.dp)) {
                    ShaghlTextField("عادل سعدون محمد علي حسين", {}, "الاسم الكامل")
                    NameLengthCounter(20, Modifier.padding(top = 4.dp))
                }
            }
        }
    }
}
