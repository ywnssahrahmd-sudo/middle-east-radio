package iq.shaghl.core.ui

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext

/**
 * Light tap haptic exactly as shipped in v62: 12 ms vibration at amplitude
 * 26/255 (about 10%) on every bottom-bar tab tap. Falls back to a default
 * click tick when amplitude control is unavailable.
 */
class ShaghlHaptics(context: Context) {
    private val vibrator: Vibrator? = try {
        if (Build.VERSION.SDK_INT >= 31) {
            (context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager)?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
    } catch (_: Exception) {
        null
    }

    fun lightTap() {
        val v = vibrator ?: return
        try {
            if (Build.VERSION.SDK_INT >= 26 && v.hasAmplitudeControl()) {
                v.vibrate(VibrationEffect.createOneShot(12L, 26))
            } else {
                @Suppress("DEPRECATION")
                v.vibrate(12L)
            }
        } catch (_: Exception) {
            // No vibrator or permission: haptics are best-effort.
        }
    }
}

@Composable
fun rememberShaghlHaptics(): ShaghlHaptics {
    val context = LocalContext.current.applicationContext
    return remember { ShaghlHaptics(context) }
}
