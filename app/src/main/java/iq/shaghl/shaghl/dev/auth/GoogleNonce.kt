package iq.shaghl.shaghl.dev.auth

import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Base64

/** One raw nonce per Google attempt: Google gets sha256(nonce), Supabase gets the raw value. */
object GoogleNonce {
    fun generate(): String =
        ByteArray(24).also(SecureRandom()::nextBytes).let { Base64.getUrlEncoder().withoutPadding().encodeToString(it) }

    fun sha256Hex(raw: String): String =
        MessageDigest.getInstance("SHA-256").digest(raw.toByteArray()).joinToString("") { "%02x".format(it) }
}
