package iq.shaghl.admin

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import iq.shaghl.core.ui.ShaghlLanguage
import iq.shaghl.core.ui.ShaghlTheme
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** v7 audit: every admin action tapped through its dialog must never crash (an uncaught
 *  exception anywhere fails the test), and every row mapper must survive rows with missing or
 *  JSONObject.NULL fields (the NullPointerException he hit after removing verification).
 *  Each test uses a fresh dialog because an accepted confirm keeps the dialog busy until the
 *  (deliberately failing) network call returns. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34])
class AdminActionsAuditTest {
    @get:Rule
    val rule = createComposeRule()

    private val s = Session("bad-token", "bad-refresh", "admin1")

    private fun dialogOf(row: JSONObject, acts: List<Act>) {
        rule.setContent {
            ShaghlTheme(ShaghlLanguage.Arabic, darkTheme = false) {
                DetailDialog(s, row, acts, onClose = {}, onDone = {})
            }
        }
    }

    private fun alive() = rule.onNodeWithText("التفاصيل").assertExists()

    @Test
    fun remove_verification_never_crashes() {
        val u = JSONObject("{\"id\":\"u1\",\"full_name\":\"عادل سعدون\",\"is_verified\":true,\"is_suspended\":false}")
        dialogOf(u, userActs(s, u, false))
        rule.onNodeWithText("الغاء التوثيق").performClick()
        rule.runOnIdle { }
        alive()
    }

    @Test
    fun verify_never_crashes() {
        val u = JSONObject("{\"id\":\"u1\",\"full_name\":\"عادل سعدون\",\"is_verified\":false,\"is_suspended\":false}")
        dialogOf(u, userActs(s, u, false))
        rule.onNodeWithText("توثيق").performClick()
        rule.runOnIdle { }
        alive()
    }

    @Test
    fun ban_confirm_and_cancel_never_crash() {
        val u = JSONObject("{\"id\":\"u1\",\"full_name\":\"عادل سعدون\",\"is_verified\":false,\"is_suspended\":false}")
        dialogOf(u, userActs(s, u, false))
        rule.onNodeWithText("حظر").performClick()
        rule.onNodeWithText("الغاء").performClick() // cancel path
        rule.onNodeWithText("حظر").performClick()
        rule.onNodeWithText("تأكيد").performClick() // accept path
        rule.runOnIdle { }
        alive()
    }

    @Test
    fun unban_never_crashes() {
        val u = JSONObject("{\"id\":\"u1\",\"full_name\":\"عادل سعدون\",\"is_verified\":false,\"is_suspended\":true}")
        dialogOf(u, userActs(s, u, false))
        rule.onNodeWithText("الغاء الحظر").performClick()
        rule.runOnIdle { }
        alive()
    }

    @Test
    fun job_hide_and_delete_never_crash() {
        val j = JSONObject("{\"id\":\"j1\",\"title\":\"نجار\",\"is_active\":true}")
        dialogOf(j, jobActs(j))
        rule.onNodeWithText("حذف").performClick()
        rule.onNodeWithText("الغاء").performClick() // cancel
        rule.onNodeWithText("حذف").performClick()
        rule.onNodeWithText("تأكيد").performClick() // accept
        rule.runOnIdle { }
        alive()
    }

    @Test
    fun post_hide_never_crashes() {
        val p = JSONObject("{\"id\":\"p1\",\"body\":\"منشور\",\"is_hidden\":false}")
        dialogOf(p, postActs(p))
        rule.onNodeWithText("اخفاء").performClick()
        rule.runOnIdle { }
        alive()
    }

    @Test
    fun report_status_never_crashes() {
        val r = JSONObject("{\"id\":\"r1\",\"status\":\"open\"}")
        dialogOf(r, reportActs(r))
        rule.onNodeWithText("قيد المراجعة").performClick()
        rule.runOnIdle { }
        alive()
    }

    @Test
    fun rows_with_null_fields_never_crash() {
        val nullish = JSONObject("{}")
        nullish.put("full_name", JSONObject.NULL)
        nullish.put("account_type", JSONObject.NULL)
        nullish.put("profession", JSONObject.NULL)
        val p = profileRow(nullish)
        assertEquals("(بدون اسم)", p.title)
        assertEquals("", p.sub)

        val j = JSONObject("{}")
        j.put("title", JSONObject.NULL)
        assertEquals("", jobRow(j).title)

        val po = JSONObject("{}")
        po.put("body", JSONObject.NULL)
        assertEquals("", postRow(po).title)

        val re = JSONObject("{}")
        re.put("status", JSONObject.NULL)
        assertEquals(null, reportRow(re).badge)

        // the full detail dialog also renders and acts with a null-field row
        dialogOf(nullish, userActs(s, nullish, false))
        rule.onNodeWithText("حذف الحساب").performClick()
        rule.onNodeWithText("حذف").performClick()
        rule.runOnIdle { }
        alive()
    }
}
