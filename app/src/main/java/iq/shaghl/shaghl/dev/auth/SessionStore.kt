package iq.shaghl.shaghl.dev.auth

import android.content.Context

/** SharedPreferences-backed session persistence (plain, no encryption: test build). */
class SessionStore(context: Context) {
    private val prefs = context.getSharedPreferences("shaghl_auth", Context.MODE_PRIVATE)

    fun load(): AuthSession? {
        val at = prefs.getString("access_token", null) ?: return null
        val rt = prefs.getString("refresh_token", null) ?: return null
        return AuthSession(
            accessToken = at,
            refreshToken = rt,
            expiresAtEpochSec = prefs.getLong("expires_at", 0L),
            userId = prefs.getString("user_id", "").orEmpty(),
            email = prefs.getString("email", "").orEmpty(),
        )
    }

    fun save(session: AuthSession) {
        prefs.edit()
            .putString("access_token", session.accessToken)
            .putString("refresh_token", session.refreshToken)
            .putLong("expires_at", session.expiresAtEpochSec)
            .putString("user_id", session.userId)
            .putString("email", session.email)
            .apply()
    }

    fun clear() = prefs.edit().clear().apply()

    /** A fresh account verified but never finished picking its account type. Persisted so the
     *  account-type gate survives process death (MIUI kills backgrounded apps aggressively). */
    var pendingAccountType: Boolean
        get() = prefs.getBoolean("pending_account_type", false)
        set(value) = prefs.edit().putBoolean("pending_account_type", value).apply()

    /** A fresh account that still owes the stage-2 details (age, governorate, district). */
    var pendingDetails: Boolean
        get() = prefs.getBoolean("pending_details", false)
        set(value) = prefs.edit().putBoolean("pending_details", value).apply()
}
