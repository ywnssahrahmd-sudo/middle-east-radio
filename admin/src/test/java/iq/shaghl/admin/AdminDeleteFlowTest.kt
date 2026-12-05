package iq.shaghl.admin

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import iq.shaghl.core.ui.ShaghlLanguage
import iq.shaghl.core.ui.ShaghlTheme
import org.json.JSONObject
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * v6: reproduce the user's report "the admin app exits when I tap delete account".
 * Taps حذف الحساب then the حذف confirm with an invalid session; the flow must surface the error
 * inside the dialog and NEVER crash the composition. A crash here fails the test outright.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34])
class AdminDeleteFlowTest {
    @get:Rule
    val rule = createComposeRule()

    @Test
    fun delete_tap_through_never_crashes() {
        val s = Session("bad-token", "bad-refresh", "admin1")
        val profile = JSONObject(
            "{\"id\":\"u1\",\"full_name\":\"عادل سعدون\",\"account_type\":\"individual\"," +
                "\"profession\":\"كاشير\",\"is_suspended\":false,\"is_verified\":false}",
        )
        var done = false
        rule.setContent {
            ShaghlTheme(ShaghlLanguage.Arabic, darkTheme = false) {
                DetailDialog(s, profile, userActs(s, profile, false), onClose = {}, onDone = { done = true })
            }
        }
        // first tap: the delete action button inside the details dialog
        rule.onNodeWithText("حذف الحساب").performClick()
        // confirm dialog appears with its own حذف button
        rule.onNodeWithText("متأكد؟ الحذف نهائي ولا يرجع").assertExists()
        rule.onNodeWithText("حذف").performClick()
        // exec started: the details dialog is still open showing its progress indicator, and the
        // confirm dialog is gone. Reaching assertions at all is the pass criterion - an uncaught
        // exception anywhere in the flow (the "app exits" he reported) fails the test outright.
        rule.runOnIdle { }
        rule.onNodeWithText("اغلاق").assertExists()
        assertTrue("confirm dialog must be gone after the confirm tap",
            rule.onAllNodes(androidx.compose.ui.test.hasText("متأكد؟ الحذف نهائي ولا يرجع")).fetchSemanticsNodes().isEmpty())
    }
}
