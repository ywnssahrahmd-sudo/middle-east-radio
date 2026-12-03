package iq.shaghl.shaghl.dev

import android.content.Intent
import kotlinx.coroutines.flow.MutableStateFlow

/** Shareable job links: the public web page, plus a custom-scheme fallback the page's
 *  "open in app" button uses (verified App Links need assetlinks.json on the domain root). */
object JobLink {
    const val WEB_BASE = "https://ywnssahrahmd-sudo.github.io/middle-east-radio/shaghl/job/?id="
    private val UUID = Regex("^[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}$")

    /** Job id waiting to be opened (survives until the signed-in shell is on screen). */
    val pendingJobId = MutableStateFlow<String?>(null)

    fun url(jobId: String) = WEB_BASE + jobId

    /** Job id from https://.../shaghl/job/?id=<uuid> or shaghl://job/<uuid>; null if not a job link. */
    fun parse(intent: Intent?): String? {
        val uri = intent?.data ?: return null
        val id = when (uri.scheme) {
            "shaghl" -> if (uri.host == "job") uri.lastPathSegment else null
            "https" -> if (uri.path?.contains("/shaghl/job") == true) uri.getQueryParameter("id") else null
            else -> null
        }
        return id?.takeIf { UUID.matches(it) }
    }
}
