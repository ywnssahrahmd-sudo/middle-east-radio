package iq.shaghl.shaghl.dev

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.net.Uri
import android.os.Build
import android.os.Handler
import android.os.Looper
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import java.io.File

/** 4w: helpers for image and voice-note messages (bucket chat-media, 5 MB cap). */
object ChatMediaUtil {
    const val MAX_BYTES = 5L * 1024 * 1024
    // 4ai: voice notes capped at one minute.
    const val MAX_VOICE_MS = 60_000

    /** Decode the picked image, scale the long side to <= 1600 px and write a JPEG under 5 MB. */
    fun compressImage(ctx: Context, uri: Uri, out: File): Boolean = try {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        ctx.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
        var sample = 1
        while (maxOf(bounds.outWidth, bounds.outHeight) / sample > 3200) sample *= 2
        val opts = BitmapFactory.Options().apply { inSampleSize = sample }
        var bmp = ctx.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, opts) } ?: return false
        val longSide = maxOf(bmp.width, bmp.height)
        if (longSide > 1600) {
            val f = 1600f / longSide
            bmp = Bitmap.createScaledBitmap(bmp, (bmp.width * f).toInt(), (bmp.height * f).toInt(), true)
        }
        var q = 85
        while (true) {
            out.outputStream().use { bmp.compress(Bitmap.CompressFormat.JPEG, q, it) }
            if (out.length() <= MAX_BYTES - 200_000 || q <= 40) break
            q -= 10
        }
        out.length() <= MAX_BYTES
    } catch (_: Throwable) { false }
}

/** Hold-to-record voice note: AAC in an .m4a container, hard cap 10 minutes. */
class VoiceRecorder(private val ctx: Context) {
    private var rec: MediaRecorder? = null
    private var file: File? = null
    private var startedAt = 0L

    fun start(): Boolean = try {
        val f = File(ctx.cacheDir, "voice_${System.currentTimeMillis()}.m4a")
        val r = if (Build.VERSION.SDK_INT >= 31) MediaRecorder(ctx) else @Suppress("DEPRECATION") MediaRecorder()
        r.setAudioSource(MediaRecorder.AudioSource.MIC)
        r.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
        r.setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
        r.setAudioEncodingBitRate(64_000)
        r.setAudioSamplingRate(44_100)
        r.setMaxDuration(ChatMediaUtil.MAX_VOICE_MS)
        r.setOutputFile(f.absolutePath)
        r.prepare(); r.start()
        rec = r; file = f; startedAt = System.currentTimeMillis(); true
    } catch (_: Throwable) { release(); false }

    /** Stops and returns the file and its duration, or null when it was too short or failed. */
    fun stop(): Pair<File, Long>? {
        val r = rec ?: return null
        val f = file
        val dur = System.currentTimeMillis() - startedAt
        val ok = try { r.stop(); true } catch (_: Throwable) { false }
        release()
        if (!ok || f == null || dur < 700) { f?.delete(); return null }
        return f to minOf(dur, ChatMediaUtil.MAX_VOICE_MS.toLong())
    }

    fun cancel() { try { rec?.stop() } catch (_: Throwable) {}; val f = file; release(); f?.delete() }

    private fun release() { try { rec?.release() } catch (_: Throwable) {}; rec = null }
    val elapsedMs: Long get() = if (rec == null) 0 else System.currentTimeMillis() - startedAt
}

/** One voice note plays at a time; state is observable from bubbles. */
object ChatAudioPlayer {
    var activeKey by mutableStateOf<String?>(null); private set
    var playing by mutableStateOf(false); private set
    var positionMs by mutableIntStateOf(0); private set
    private var mp: MediaPlayer? = null
    private val handler = Handler(Looper.getMainLooper())
    private val tick = object : Runnable {
        override fun run() {
            val p = mp ?: return
            try { positionMs = p.currentPosition } catch (_: Throwable) {}
            if (playing) handler.postDelayed(this, 150)
        }
    }

    fun toggle(key: String, source: String) {
        if (activeKey == key && mp != null) {
            val p = mp!!
            try { if (p.isPlaying) { p.pause(); playing = false } else { p.start(); playing = true; handler.post(tick) } } catch (_: Throwable) { stop() }
            return
        }
        stop()
        try {
            val p = MediaPlayer()
            p.setAudioAttributes(android.media.AudioAttributes.Builder().setUsage(android.media.AudioAttributes.USAGE_MEDIA).setContentType(android.media.AudioAttributes.CONTENT_TYPE_SPEECH).build())
            p.setDataSource(source)
            p.setOnPreparedListener { it.start(); playing = true; handler.post(tick) }
            p.setOnCompletionListener { stop() }
            p.setOnErrorListener { _, _, _ -> stop(); true }
            mp = p; activeKey = key; positionMs = 0
            p.prepareAsync()
        } catch (_: Throwable) { stop() }
    }

    fun stop() {
        handler.removeCallbacks(tick)
        try { mp?.release() } catch (_: Throwable) {}
        mp = null; activeKey = null; playing = false; positionMs = 0
    }
}
