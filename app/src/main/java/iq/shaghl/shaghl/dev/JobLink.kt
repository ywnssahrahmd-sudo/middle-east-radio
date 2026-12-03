package iq.shaghl.shaghl.dev

import android.content.Intent
import kotlinx.coroutines.flow.MutableStateFlow

/** Shareable job links: the public web page, plus a custom-scheme fallback the page's
 *  "open in app" button uses (verified App Links need assetlinks.json on the domain root). */
object JobLink {
    /** Short form: .../shaghl/j/?<22-char base64url of the uuid bytes>. Old .../shaghl/job/?id=<uuid> still parses. */
    const val WEB_BASE = "https://ywnssahrahmd-sudo.github.io/middle-east-radio/shaghl/j/?"
    private val UUID = Regex("^[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}$")

    /** Job id waiting to be opened (survives until the signed-in shell is on screen). */
    val pendingJobId = MutableStateFlow<String?>(null)

    fun url(jobId: String) = WEB_BASE + encode(jobId)

    fun encode(uuid: String): String {
        val hex = uuid.replace("-", "")
        val bytes = ByteArray(16) { hex.substring(it * 2, it * 2 + 2).toInt(16).toByte() }
        return android.util.Base64.encodeToString(bytes, android.util.Base64.URL_SAFE or android.util.Base64.NO_PADDING or android.util.Base64.NO_WRAP)
    }

    fun decode(short: String): String? = try {
        val b = android.util.Base64.decode(short, android.util.Base64.URL_SAFE or android.util.Base64.NO_PADDING or android.util.Base64.NO_WRAP)
        if (b.size != 16) null else {
            val h = b.joinToString("") { "%02x".format(it) }
            "${h.substring(0, 8)}-${h.substring(8, 12)}-${h.substring(12, 16)}-${h.substring(16, 20)}-${h.substring(20)}"
        }
    } catch (e: IllegalArgumentException) { null }

    /** Job id from the short link, the old ?id=<uuid> link, or shaghl://job/<uuid>; null if not a job link. */
    fun parse(intent: Intent?): String? {
        val uri = intent?.data ?: return null
        val id = when (uri.scheme) {
            "shaghl" -> if (uri.host == "job") uri.lastPathSegment else null
            "https" -> {
                val path = uri.path.orEmpty()
                when {
                    path.contains("/shaghl/job") -> uri.getQueryParameter("id")
                    path.contains("/shaghl/j") -> {
                        val q = uri.encodedQuery.orEmpty()
                        if (q.startsWith("id=")) q.removePrefix("id=") else decode(q)
                    }
                    else -> null
                }
            }
            else -> null
        }
        return id?.takeIf { UUID.matches(it) }
    }
}
