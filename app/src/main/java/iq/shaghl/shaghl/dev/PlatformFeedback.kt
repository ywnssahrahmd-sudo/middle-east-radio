package iq.shaghl.shaghl.dev

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.SoundPool
import android.media.ToneGenerator
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager

/** Platform (المنصة) sound + haptic feedback — THE single swap point for sounds.
 *
 *  Younis asked for "the same sounds as before v60". The REAL old Flutter audio files
 *  arrived with 4h and now live in res/raw: support_thump (ادعمه), comment_swoosh
 *  (comment) and post_published (publish). To change sounds, replace those files only.
 *
 *  4h behavior (matches the old app): the support sound + light 12ms haptic fire only
 *  AFTER the server confirms the like, and never on un-like. Comment and publish sounds
 *  play after the server accepts, with no vibration.
 *
 *  4e fixes (why users heard/felt nothing before):
 *   - Sound: ToneGenerator on STREAM_NOTIFICATION at volume 80 was muted or faint on
 *     many devices. Now real bundled sounds played through SoundPool on STREAM_MUSIC
 *     (media volume) at full volume — the stream users actually hear. ToneGenerator
 *     (STREAM_MUSIC, max volume) remains only as a fallback if SoundPool fails.
 *   - Every call is guarded: nothing in here can throw into a click handler.
 *   - Vibration checks hasVibrator() and is fully guarded (some devices throw even
 *     with the VIBRATE permission granted). */
class PlatformFeedback(context: Context) {
    private val appContext = context.applicationContext

    private var soundPool: SoundPool? = null
    private var idSupport = 0
    private var idComment = 0
    private var idPublish = 0
    private var loaded = false

    private var toneGenerator: ToneGenerator? = null

    @Synchronized
    private fun pool(): SoundPool? {
        soundPool?.let { return it }
        val sp = runCatching {
            SoundPool.Builder()
                .setMaxStreams(3)
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build(),
                )
                .build()
        }.getOrNull() ?: return null
        runCatching {
            idSupport = sp.load(appContext, R.raw.snd_support, 1)
            idComment = sp.load(appContext, R.raw.snd_comment, 1)
            idPublish = sp.load(appContext, R.raw.snd_publish, 1)
            sp.setOnLoadCompleteListener { _, _, _ -> loaded = true }
        }
        soundPool = sp
        return sp
    }

    @Synchronized
    private fun generator(): ToneGenerator? {
        toneGenerator?.let { return it }
        toneGenerator = runCatching { ToneGenerator(AudioManager.STREAM_MUSIC, 100) }.getOrNull()
        return toneGenerator
    }

    private fun playSound(rawId: Int, fallbackTone: Int, fallbackDurationMs: Int) {
        val played = runCatching {
            val sp = pool() ?: return@runCatching false
            val id = when (rawId) {
                R.raw.snd_support -> idSupport
                R.raw.snd_comment -> idComment
                else -> idPublish
            }
            // SoundPool.play returns 0 on failure. If the load has not finished yet the
            // first tap can race it; the ToneGenerator fallback covers that tap.
            id != 0 && sp.play(id, 1.0f, 1.0f, 1, 0, 1.0f) != 0
        }.getOrDefault(false)
        if (!played) {
            runCatching {
                val gen = generator() ?: return
                if (!gen.startTone(fallbackTone, fallbackDurationMs)) {
                    runCatching { gen.release() }
                    toneGenerator = null
                }
            }.onFailure { toneGenerator = null }
        }
    }

    /** ادعمه (support): thump + light 12ms vibration. Only after a like SUCCEEDS. */
    fun playSupport() {
        playSound(R.raw.snd_support, ToneGenerator.TONE_PROP_BEEP, 90)
        vibrateLight()
    }

    /** Posting a comment: sound only. */
    fun playComment() {
        playSound(R.raw.snd_comment, ToneGenerator.TONE_PROP_ACK, 110)
    }

    /** Post published successfully: sound only. */
    fun playPublished() {
        playSound(R.raw.snd_publish, ToneGenerator.TONE_PROP_BEEP2, 180)
    }

    private fun vibrateLight() {
        runCatching {
            val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vm = appContext.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                vm?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                appContext.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            } ?: return
            if (!vibrator.hasVibrator()) return
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator.vibrate(VibrationEffect.createOneShot(12L, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                @Suppress("DEPRECATION")
                vibrator.vibrate(12L)
            }
        }
    }

    fun release() {
        runCatching { soundPool?.release() }
        soundPool = null
        runCatching { toneGenerator?.release() }
        toneGenerator = null
    }
}
