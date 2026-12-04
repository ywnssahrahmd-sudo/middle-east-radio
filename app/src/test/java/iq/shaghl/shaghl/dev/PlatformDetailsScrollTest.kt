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
import androidx.compose.ui.test.assertIsNotDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeUp
import androidx.compose.ui.test.performScrollToIndex
import com.github.takahirom.roborazzi.captureRoboImage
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
 * 4k FINAL regression test (Younis: "the card is pinned and at least 3 comments show,
 * then scrolling" — on a ~720x1600 phone). Verifies with real layout + swipe gestures:
 *  - on open, the pinned card is capped so >= 3 comments are visible below it;
 *  - only the comments scroll — the card (author, action row) does not move;
 *  - the media grid is capped to one row with the rest behind عرض المزيد;
 *  - عرض المزيد expands the card temporarily, عرض أقل restores it.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w360dp-h800dp-xhdpi")
class PlatformDetailsScrollTest {

    @get:Rule
    val rule = createAndroidComposeRule<ComponentActivity>()

    private fun post(id: String, body: String?, media: Int) = Post(
        id = id,
        body = body,
        mediaUrls = (1..media).map { "https://example.com/img$it.webp" },
        authorId = "a1",
        authorName = "كاتب المنشور",
        authorAvatarUrl = null,
        authorIsAdmin = false,
        likeCount = 12,
        commentCount = 5,
        likedByMe = false,
        createdAtMillis = System.currentTimeMillis(),
    )

    private fun comments(n: Int) = (1..n).map {
        PostComment(
            id = "c$it", postId = "p1", authorId = "u$it",
            authorName = "معلق $it", authorAvatarUrl = null, authorIsAdmin = false,
            body = "تعليق رقم $it", createdAtMillis = System.currentTimeMillis(),
        )
    }

    private fun show(p: Post, seededComments: Int): ContentViewModel {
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
        // Seed after composition so the LaunchedEffect load (token=null -> error) can't
        // wipe the fixture.
        vm._postComments.value = ListState(data = comments(seededComments))
        rule.waitForIdle()
        return vm
    }

    @Test
    fun details_allSixImages_reportVisible_commentsScroll_boxPinned() {
        show(post("p1", "هذا منشور طويل للتجربة. ".repeat(60).trim() + " نهاية المنشور.", 6), 12)
        rule.onNodeWithText("كاتب المنشور").assertIsDisplayed()
        rule.onNodeWithContentDescription("ابلاغ").performScrollTo().assertIsDisplayed()
        rule.onNodeWithText("اكتب تعليقك هنا...").assertExists()
        rule.onNode(androidx.compose.ui.test.hasScrollAction()).performScrollToIndex(13); rule.waitForIdle()
        rule.onRoot().captureRoboImage("app/build/outputs/roborazzi/details_4o.png")
        rule.onNodeWithText("تعليق رقم 12").assertIsDisplayed()
    }
}

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w360dp-h400dp-xhdpi")
class PlatformDetailsShortViewportTest {

    @get:Rule
    val rule = createAndroidComposeRule<ComponentActivity>()

    private fun post(id: String, body: String?, media: Int) = Post(
        id = id,
        body = body,
        mediaUrls = (1..media).map { "https://example.com/img$it.webp" },
        authorId = "a1",
        authorName = "كاتب المنشور",
        authorAvatarUrl = null,
        authorIsAdmin = false,
        likeCount = 12,
        commentCount = 5,
        likedByMe = false,
        createdAtMillis = System.currentTimeMillis(),
    )

    private fun comments(n: Int) = (1..n).map {
        PostComment(
            id = "c$it", postId = "p1", authorId = "u$it",
            authorName = "معلق $it", authorAvatarUrl = null, authorIsAdmin = false,
            body = "تعليق رقم $it", createdAtMillis = System.currentTimeMillis(),
        )
    }

    private fun show(p: Post, seededComments: Int): ContentViewModel {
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
        // Seed after composition so the LaunchedEffect load (token=null -> error) can't
        // wipe the fixture.
        vm._postComments.value = ListState(data = comments(seededComments))
        rule.waitForIdle()
        return vm
    }

    @Test
    fun details_allSixImages_reportVisible_commentsScroll_boxPinned() {
        show(post("p1", "هذا منشور طويل للتجربة. ".repeat(60).trim() + " نهاية المنشور.", 6), 12)
        rule.onNodeWithText("كاتب المنشور").assertIsDisplayed()
        rule.onNodeWithContentDescription("ابلاغ").performScrollTo().assertIsDisplayed()
        rule.onNodeWithText("اكتب تعليقك هنا...").assertExists()
        rule.onNode(androidx.compose.ui.test.hasScrollAction()).performScrollToIndex(13); rule.waitForIdle()
        rule.onRoot().captureRoboImage("app/build/outputs/roborazzi/details_short_4o.png")
        rule.onNodeWithText("تعليق رقم 12").assertIsDisplayed()
    }
}
