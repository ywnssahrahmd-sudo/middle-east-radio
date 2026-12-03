package iq.shaghl.core.ui

import androidx.compose.animation.ContentTransform
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn

/**
 * Page transitions matching the HAKAM app (user's pick): a plain 700 ms
 * cross-fade for page push/pop and tab switches, direction-agnostic (RTL and
 * LTR look the same), no slide or scale. Same-key content updates use a quick
 * Material fade-through. The system animator scale applies, so "remove
 * animations" makes these instant.
 */
object ShaghlMotion {
    const val PAGE_MS = 700
    const val FADE_OUT_MS = 90
    const val FADE_IN_MS = 210

    fun pageEnter(): EnterTransition = fadeIn(animationSpec = tween(PAGE_MS))

    fun pageExit(): ExitTransition = fadeOut(animationSpec = tween(PAGE_MS))

    /** Page push/pop and tab switches: overlay cross-fade, no size animation. */
    fun page(): ContentTransform = ContentTransform(
        targetContentEnter = pageEnter(),
        initialContentExit = pageExit(),
        sizeTransform = null,
    )

    /** Same-key content updates only (e.g. typing steps). Not for page or tab changes. */
    fun fadeThrough(): ContentTransform = ContentTransform(
        fadeIn(tween(FADE_IN_MS, delayMillis = FADE_OUT_MS, easing = LinearOutSlowInEasing)) +
            scaleIn(tween(FADE_IN_MS, delayMillis = FADE_OUT_MS, easing = LinearOutSlowInEasing), initialScale = 0.92f),
        fadeOut(tween(FADE_OUT_MS, easing = FastOutSlowInEasing)),
        sizeTransform = SizeTransform(clip = false),
    )
}
