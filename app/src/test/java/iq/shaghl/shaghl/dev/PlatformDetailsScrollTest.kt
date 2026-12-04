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
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeUp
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
    fun tallCard_capped_threeCommentsVisible_onlyCommentsScroll() {
        // Long text + 9 images — Younis's "زيد المنشور 6 صور +3" case: grid 3×2, "+3".
        show(post("p1", "هذا منشور طويل للتجربة. ".repeat(60).trim() + " نهاية المنشور.", 9), 5)

        // On open: card pinned…
        rule.onNodeWithText("كاتب المنشور").assertIsDisplayed()
        rule.onNodeWithText("ادعمه (12)").assertIsDisplayed()
        // …the 3×2 grid shows 6 tiles with "+3" on the 6th…
        rule.onNodeWithText("+3").assertIsDisplayed()
        // …and at least 3 comments visible WITHOUT any scrolling.
        rule.onNodeWithText("التعليقات (5)").assertIsDisplayed()
        rule.onNodeWithText("تعليق رقم 1").assertIsDisplayed()
        rule.onNodeWithText("تعليق رقم 2").assertIsDisplayed()
        rule.onNodeWithText("تعليق رقم 3").assertIsDisplayed()
        // The 5th comment is below the fold; the عرض المزيد pill is reachable.
        rule.onNodeWithText("تعليق رقم 5").assertIsNotDisplayed()
        rule.onNodeWithText("عرض المزيد").assertIsDisplayed()

        // Drag up: only the comments scroll — the card does not move.
        repeat(3) {
            rule.onRoot().performTouchInput { swipeUp(startY = bottom - 200f, endY = centerY, durationMillis = 200) }
            rule.waitForIdle()
        }
        rule.onNodeWithText("كاتب المنشور").assertIsDisplayed() // still pinned
        rule.onNodeWithText("ادعمه (12)").assertIsDisplayed()   // action row always visible
        rule.onNodeWithText("تعليق رقم 5").assertIsDisplayed()  // comments scrolled
    }

    @Test
    fun tallCard_expandShowsEverything_collapseRestores() {
        show(post("p1", "هذا منشور طويل للتجربة. ".repeat(60).trim() + " نهاية المنشور.", 9), 5)
        rule.onNodeWithText("عرض المزيد").performClick()
        rule.waitForIdle()
        // 4l: عرض أقل sits UNDER the full text inside the scrollable card — scroll to it.
        rule.onNodeWithText("عرض أقل").performScrollTo()
        rule.onNodeWithText("عرض أقل").assertIsDisplayed()
        rule.onNodeWithText("عرض أقل").performClick()
        rule.waitForIdle()
        rule.onNodeWithText("عرض المزيد").assertIsDisplayed()
        rule.onNodeWithText("تعليق رقم 3").assertIsDisplayed()
    }

    @Test
    fun mediaOnlyPost_noToggle_grid3x2() {
        // 4l (Younis): عرض المزيد/أقل is TEXT-ONLY — a 9-image post with no text gets
        // no toggle, but still shows the compact 3×2 grid with "+3".
        show(post("p3", null, 9), 5)
        rule.onNodeWithText("كاتب المنشور").assertIsDisplayed()
        rule.onNodeWithText("+3").assertIsDisplayed()
        rule.onNodeWithText("عرض المزيد").assertDoesNotExist()
        rule.onNodeWithText("تعليق رقم 3").assertIsDisplayed()
    }

    @Test
    fun shortPost_noPill_cardFullyShown() {
        show(post("p2", "منشور قصير", 1), 5)
        rule.onNodeWithText("كاتب المنشور").assertIsDisplayed()
        rule.onNodeWithText("عرض المزيد").assertDoesNotExist()
        rule.onNodeWithText("تعليق رقم 3").assertIsDisplayed()
    }
}
