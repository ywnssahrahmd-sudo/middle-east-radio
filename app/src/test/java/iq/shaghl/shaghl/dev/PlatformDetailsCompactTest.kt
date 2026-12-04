package iq.shaghl.shaghl.dev

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import iq.shaghl.core.ui.ShaghlLanguage
import iq.shaghl.core.ui.ShaghlTheme
import iq.shaghl.shaghl.dev.data.Post
import iq.shaghl.shaghl.dev.data.PostComment
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * 4l regression: with the keyboard OPEN the usable area shrinks to roughly half the
 * screen. Younis's device shot showed the pinned card crushed into an overlapping
 * strip. On a ~360x400dp usable area the card must degrade cleanly (fewer text
 * lines, media dropped) with no overlap, and the author row + action row stay.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w360dp-h400dp-xhdpi")
class PlatformDetailsCompactTest {

    @get:Rule
    val rule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun keyboardHeightArea_cardDegradesCleanly() {
        val p = Post(
            id = "p1",
            body = "هذا منشور طويل للتجربة. ".repeat(60).trim() + " نهاية المنشور.",
            mediaUrls = (1..9).map { "https://example.com/img$it.webp" },
            authorId = "a1",
            authorName = "كاتب المنشور",
            authorAvatarUrl = null,
            authorIsAdmin = false,
            likeCount = 12,
            commentCount = 5,
            likedByMe = false,
            createdAtMillis = System.currentTimeMillis(),
        )
        val vm = ContentViewModel()
        rule.setContent {
            ShaghlTheme(ShaghlLanguage.Arabic, darkTheme = false) {
                Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    PlatformDetails(
                        post = p,
                        viewModel = vm,
                        userId = "u1",
                        isAdmin = false,
                        token = { null },
                        refreshToken = { null },
                        feedback = PlatformFeedback(LocalContext.current),
                        snackbar = remember { SnackbarHostState() },
                        onBack = {},
                        isSaved = false,
                        onToggleSave = {},
                        onDelete = {},
                        onReport = {},
                        onEdit = {},
                        onOpenMedia = { _, _ -> },
                        onSupport = {},
                    )
                }
            }
        }
        rule.waitForIdle()
        vm._postComments.value = ListState(data = (1..5).map {
            PostComment(
                id = "c$it", postId = "p1", authorId = "u$it",
                authorName = "معلق $it", authorAvatarUrl = null, authorIsAdmin = false,
                body = "تعليق رقم $it", createdAtMillis = System.currentTimeMillis(),
            )
        })
        rule.waitForIdle()
        // The card keeps its identity: author + action row visible; comments header present.
        rule.onNodeWithText("كاتب المنشور").assertIsDisplayed()
        rule.onNodeWithText("ادعمه (12)").assertIsDisplayed()
        rule.onNodeWithText("التعليقات (5)").assertIsDisplayed()
    }
}
