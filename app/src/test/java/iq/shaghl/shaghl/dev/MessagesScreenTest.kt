package iq.shaghl.shaghl.dev

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import com.github.takahirom.roborazzi.captureRoboImage
import iq.shaghl.core.ui.ShaghlLanguage
import iq.shaghl.core.ui.ShaghlTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w360dp-h800dp-xhdpi")
class MessagesScreenTest {
    @get:Rule
    val rule = createAndroidComposeRule<ComponentActivity>()

    private fun fixtures(): Conversation {
        MessagesStore.reset()
        val now = System.currentTimeMillis()
        val a = Conversation("c1", "u-a", "شركة النور للتوظيف", null, verified = true, online = true, unread = 2, jobId = "j1", job = JobCardInfo("محاسب", "شركة النور", "الموصل"))
        a.messages.add(ChatMessage("1", 1, false, "مرحباً، استلمنا طلبك لوظيفة محاسب.", now - 3_600_000))
        a.messages.add(ChatMessage("2", 2, false, "هل تستطيع الحضور للمقابلة غداً؟", now - 3_590_000))
        a.messages.add(ChatMessage("3", 3, true, "أهلاً، نعم أستطيع.", now - 3_000_000, status = 2))
        a.messages.add(ChatMessage("4", 4, true, "في أي ساعة؟", now - 2_990_000, status = 2))
        a.messages.add(ChatMessage("5", 5, false, "الساعة العاشرة صباحاً", now - 120_000, replyToId = "4", reaction = "👍"))
        a.messages.add(ChatMessage("6", 6, true, "تمام، شكراً لكم", now - 60_000, status = 1))
        a.messages.add(ChatMessage("7", 7, true, "", now - 50_000, deleted = true))
        a.messages.add(ChatMessage("tmp-1", null, true, "لم تصل", now - 40_000, failed = true))
        a.typing = true
        val b = Conversation("c2", "u-b", "أحمد علي", null, false, online = true, unread = 0)
        b.messages.add(ChatMessage("b1", 8, true, "وصلتك الأوراق؟", now - 7_200_000, status = 2))
        val c = Conversation("c3", "u-c", "مطعم الريف", null, true, online = false, unread = 5)
        c.messages.add(ChatMessage("c1", 9, false, "نحتاج طباخ بدوام كامل، هل أنت متاح؟", now - 86_400_000 * 2))
        MessagesStore.conversations.addAll(listOf(a, b, c))
        MessagesStore.listLoaded = true
        return a
    }

    private fun host(content: @androidx.compose.runtime.Composable () -> Unit) {
        rule.setContent {
            ShaghlTheme(ShaghlLanguage.Arabic, darkTheme = false) {
                Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) { content() }
            }
        }
        rule.waitForIdle()
    }

    @Test
    fun list_render() {
        fixtures()
        host { ConversationsScreen(onOpen = {}) }
        rule.onNodeWithText("الرسائل").assertIsDisplayed()
        rule.onNodeWithText("بحث").assertIsDisplayed()
        rule.onRoot().captureRoboImage("app/build/outputs/roborazzi/messages_list_4t.png")
    }

    @Test
    fun chat_media_render() {
        val a = fixtures()
        a.messages.add(ChatMessage("m-audio", 901L, false, "", System.currentTimeMillis(), type = "audio", mediaPath = "conversations/x/a.m4a", durationMs = 37_000))
        a.messages.add(ChatMessage("m-audio2", 902L, true, "", System.currentTimeMillis(), type = "audio", mediaPath = "conversations/x/b.m4a", durationMs = 125_000))
        a.messages.add(ChatMessage("m-img", 903L, true, "", System.currentTimeMillis(), type = "image", mediaPath = "conversations/x/c.jpg", uploading = true))
        assert(a.messages.last().preview == "صورة")
        assert(a.messages[a.messages.size - 3].preview == "رسالة صوتية")
        host { ChatScreen(a, onBack = {}) }
        rule.onRoot().captureRoboImage("app/build/outputs/roborazzi/messages_media_4w.png")
    }

    @Test
    fun list_empty_state() {
        MessagesStore.reset()
        MessagesStore.listLoaded = true
        host { ConversationsScreen(onOpen = {}) }
        rule.onNodeWithText("لا توجد رسائل بعد").assertIsDisplayed()
    }

    @Test
    fun chat_render_and_send() {
        val a = fixtures()
        host { ChatScreen(a, onBack = {}) }
        rule.onNodeWithText("اكتب رسالة...").assertIsDisplayed()
        rule.onRoot().captureRoboImage("app/build/outputs/roborazzi/messages_chat_4t.png")
    }
}
