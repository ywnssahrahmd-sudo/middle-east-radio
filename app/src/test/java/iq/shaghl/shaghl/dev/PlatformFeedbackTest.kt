package iq.shaghl.shaghl.dev

import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/** 4e: every feedback path must be crash-safe on any device (sound AND vibration). */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class PlatformFeedbackTest {

    @Test
    fun allFeedbackCallsNeverThrow() {
        val fb = PlatformFeedback(RuntimeEnvironment.getApplication())
        fb.playSupport()
        fb.playComment()
        fb.playPublished()
        // Double-release and use-after-release must also be safe.
        fb.release()
        fb.release()
        fb.playSupport()
        fb.release()
    }
}
