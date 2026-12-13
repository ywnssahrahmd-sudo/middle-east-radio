package com.younis.hakam.admin.data

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey

/**
 * Holds the Supabase session for the signed-in admin.
 * Stored with EncryptedSharedPreferences (AES256-GCM values, AES256-SIV keys).
 * If the keystore is unavailable the session is simply not persisted; it never falls back to plain storage.
 */
class SessionStore(context: Context) {

    private val prefs: SharedPreferences? = runCatching {
        val key = MasterKey.Builder(context)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build()
        EncryptedSharedPreferences.create(
            context,
            "hakam_admin_session",
            key,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM,
        )
    }.getOrNull()

    private var memAccess: String? = null
    private var memRefresh: String? = null
    private var memEmail: String? = null
    private var memRole: String? = null
    private var memExpires: Long = 0L

    val access: String? get() = prefs?.getString("access", null) ?: memAccess
    val refresh: String? get() = prefs?.getString("refresh", null) ?: memRefresh
    val email: String? get() = prefs?.getString("email", null) ?: memEmail
    val role: String? get() = prefs?.getString("role", null) ?: memRole
    val expiresAt: Long get() = prefs?.getLong("expires_at", 0L) ?: memExpires

    fun save(access: String, refresh: String, email: String?, role: String?, expiresAt: Long) {
        memAccess = access; memRefresh = refresh; memEmail = email; memRole = role; memExpires = expiresAt
        prefs?.edit()?.putString("access", access)?.putString("refresh", refresh)
            ?.putString("email", email)?.putString("role", role)?.putLong("expires_at", expiresAt)?.apply()
    }

    fun clear() {
        memAccess = null; memRefresh = null; memEmail = null; memRole = null; memExpires = 0L
        prefs?.edit()?.clear()?.apply()
    }

    fun hasSession(): Boolean = !access.isNullOrBlank()
}
