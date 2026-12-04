package iq.shaghl.shaghl.dev

import android.content.ContentValues
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.provider.MediaStore

/** 4f: save a remote media URL (image or video) into the user's gallery via MediaStore.
 *  API 29+ needs no permission (app-scoped collection insert); on 26-28 it needs
 *  WRITE_EXTERNAL_STORAGE, and we fail gracefully (false) when it is not granted.
 *  Always call from a background dispatcher; every failure returns false, never throws. */
object MediaSaver {

    private val videoExts = setOf("mp4", "mov", "webm")

    fun save(context: Context, url: String): Boolean = runCatching {
        if (Build.VERSION.SDK_INT < 29 &&
            context.checkSelfPermission(android.Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED
        ) {
            return false
        }
        val ext = url.substringAfterLast('.', "").substringBefore('?').lowercase()
        val isVideo = ext in videoExts
        val mime = when (ext) {
            "png" -> "image/png"
            "webp" -> "image/webp"
            "mp4" -> "video/mp4"
            "mov" -> "video/quicktime"
            "webm" -> "video/webm"
            else -> if (isVideo) "video/*" else "image/jpeg"
        }
        val bytes = (java.net.URL(url).openConnection() as java.net.HttpURLConnection).apply {
            connectTimeout = 15_000
            readTimeout = 30_000
            instanceFollowRedirects = true
        }.inputStream.use { it.readBytes() }
        if (bytes.isEmpty()) return false

        val name = url.substringAfterLast('/').substringBefore('?')
            .ifBlank { "shaghl_${System.currentTimeMillis()}.$ext" }
        val values = ContentValues().apply {
            put(MediaStore.MediaColumns.DISPLAY_NAME, name)
            put(MediaStore.MediaColumns.MIME_TYPE, mime)
            if (Build.VERSION.SDK_INT >= 29) {
                put(MediaStore.MediaColumns.RELATIVE_PATH, if (isVideo) "Movies/Shaghl" else "Pictures/Shaghl")
            }
        }
        val collection = if (Build.VERSION.SDK_INT >= 29) {
            if (isVideo) MediaStore.Video.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
            else MediaStore.Images.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
        } else {
            if (isVideo) MediaStore.Video.Media.EXTERNAL_CONTENT_URI
            else MediaStore.Images.Media.EXTERNAL_CONTENT_URI
        }
        val resolver = context.contentResolver
        val uri = resolver.insert(collection, values) ?: return false
        resolver.openOutputStream(uri)?.use { it.write(bytes) } ?: return false
        true
    }.getOrDefault(false)
}
