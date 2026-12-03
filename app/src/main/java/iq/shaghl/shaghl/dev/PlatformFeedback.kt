package iq.shaghl.shaghl.dev

import android.content.Context
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager

/** Platform (المنصة) sound + haptic feedback — THE single swap point for sounds.
 *
 *  Younis asked for "the same sounds as before v60" (sample 5 "الثمب" for ادعمه,
 *  sample 8 for posting a comment). The actual sample audio files are not in the
 *  project, so these use the old Kotlin file's system tones, which already map to
 *  that intent (thump-like beep for support, ack for comment, beep2 for publish).
 *  To swap in real samples later, replace the three play* bodies only. */
class PlatformFeedback(context: Context) {
    private val appContext = context.applicationContext
    private var toneGenerator: ToneGenerator? =
        runCatching { ToneGenerator(AudioManager.STREAM_NOTIFICATION, 80) }.getOrNull()

    /** ادعمه (support): short thump + light 35ms vibration. Only when support is ADDED. */
    fun playSupport() {
        toneGenerator?.startTone(ToneGenerator.TONE_PROP_BEEP, 90)
        vibrateLight()
    }

    /** Posting a comment. */
    fun playComment() {
        toneGenerator?.startTone(ToneGenerator.TONE_PROP_ACK, 110)
    }

    /** Post published successfully. */
    fun playPublished() {
        toneGenerator?.startTone(ToneGenerator.TONE_PROP_BEEP2, 180)
    }

    private fun vibrateLight() {
        val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vm = appContext.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            vm?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            appContext.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        } ?: return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vibrator.vibrate(VibrationEffect.createOneShot(35L, VibrationEffect.DEFAULT_AMPLITUDE))
        } else {
            @Suppress("DEPRECATION")
            vibrator.vibrate(35L)
        }
    }

    fun release() {
        toneGenerator?.release()
        toneGenerator = null
    }
}
