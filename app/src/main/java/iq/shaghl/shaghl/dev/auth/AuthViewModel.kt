package iq.shaghl.shaghl.dev.auth

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import java.io.IOException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.withContext

/** Thrown by [AuthViewModel] ops when a signup/login must continue on the OTP screen. */
class OtpRequired(val email: String, val recovery: Boolean) : Exception()

class AuthViewModel(app: Application) : AndroidViewModel(app) {
    private val store = SessionStore(app)

    private val _session = MutableStateFlow<AuthSession?>(null)
    val session: StateFlow<AuthSession?> = _session

    private val _busy = MutableStateFlow(false)
    val busy: StateFlow<Boolean> = _busy

    private val _restored = MutableStateFlow(false)
    val restored: StateFlow<Boolean> = _restored

    /** True when a brand-new account must pick its type before entering the app. */
    private val _needsAccountType = MutableStateFlow(false)
    val needsAccountType: StateFlow<Boolean> = _needsAccountType
    private val _needsDetails = MutableStateFlow(false)
    /** Stage-2 registration gate (age, governorate, district) before the account-type stage. */
    val needsDetails: StateFlow<Boolean> = _needsDetails

    /** Exception class + message of the last IOException, for on-screen diagnosis. */
    private val _networkDetail = MutableStateFlow<String?>(null)
    val networkDetail: StateFlow<String?> = _networkDetail

    private fun noteNetwork(e: IOException) {
        _networkDetail.value = e.javaClass.simpleName + ": " + (e.message ?: "?")
    }

    /** Idempotent escape hatch so the splash gate can never wait forever. */
    fun markRestored() { _restored.value = true }

    /** Restores/refreshes the stored session once at app start. NEVER blocks the UI:
     *  the splash gate must open on any outcome within a few seconds. */
    suspend fun restore() = withContext(Dispatchers.IO) {
        try {
            val s = store.load() ?: return@withContext
            val now = System.currentTimeMillis() / 1000
            if (s.expiresAtEpochSec > now + 60) {
                _session.value = s
                // A fresh-looking token can still belong to an account deleted server-side
                // (the JWT verifies by signature only). Ask the server; 4xx = gone.
                try {
                    AuthApi.getUser(s.accessToken)
                } catch (e: AuthException) {
                    clearDeadSession()
                    return@withContext
                } catch (_: IOException) { /* offline: trust the cached session */ }
            } else {
                try {
                    val r = kotlinx.coroutines.withTimeout(3_500) { AuthApi.refresh(s.refreshToken) }
                    store.save(r); _session.value = r
                } catch (e: AuthException) {
                    // Refresh REJECTED (deleted account / revoked refresh token): sign out cleanly.
                    // A 5xx is transient: keep the cached session in that case.
                    if (e.code.startsWith("http_5")) _session.value = s else clearDeadSession()
                } catch (_: Exception) {
                    // Offline/timeout/bad network: enter with the cached session anyway.
                    _session.value = s
                }
            }
            _needsAccountType.value = store.pendingAccountType
            // 4ax (Younis): the account-type picker must also appear for signed-in accounts
            // whose profile never got account_type (legacy accounts or a failed first write),
            // so registration can never skip it silently.
            _needsDetails.value = store.pendingDetails
            if (!_needsAccountType.value || !_needsDetails.value) applyRegistrationGate()
        } finally {
            _restored.value = true
        }
    }

    /** The server rejected the account (deleted/revoked): drop the session locally. */
    private fun clearDeadSession() {
        store.clear()
        _session.value = null
        _needsAccountType.value = false
    }

    private suspend fun <T> run(block: () -> T): T = withContext(Dispatchers.IO) {
        _busy.value = true
        try { block() } finally { _busy.value = false }
    }

    suspend fun signIn(email: String, password: String): Result<Unit> = try {
        val s = run { AuthApi.signIn(email, password) }
        store.save(s); _session.value = s; Result.success(Unit)
    } catch (e: AuthException) {
        if (e.code == "email_not_confirmed") Result.failure(OtpRequired(email, recovery = false))
        else Result.failure(e)
    } catch (e: IOException) { noteNetwork(e); Result.failure(e) }

    /** Success with no session means: confirmation code sent -> OTP screen. */
    suspend fun signUp(name: String, email: String, password: String): Result<Unit> = try {
        val s = run { AuthApi.signUp(name, email, password) }
        if (s != null) { store.save(s); _session.value = s; Result.success(Unit) }
        else Result.failure(OtpRequired(email, recovery = false))
    } catch (e: AuthException) { Result.failure(e) }
      catch (e: IOException) { noteNetwork(e); Result.failure(e) }

    suspend fun verifyOtp(email: String, token: String, recovery: Boolean): Result<Unit> = try {
        val s = run { if (recovery) AuthApi.verifyRecoveryOtp(email, token) else AuthApi.verifySignupOtp(email, token) }
        if (recovery) {
            // Keep the recovery session only for the password update call.
            Result.success(Unit).also { pendingRecoveryToken = s.accessToken }
        } else {
            // Set the gate BEFORE the session so the main shell never flashes first, and persist
            // it: process death between OTP and the pick must not strand the account type-less.
            store.pendingDetails = true // 4ax: stage 2 (age, governorate, district) first
            _needsDetails.value = true
            store.pendingAccountType = true // then stage 3: account type before entering
            _needsAccountType.value = true
            store.save(s); _session.value = s
            Result.success(Unit)
        }
    } catch (e: AuthException) { Result.failure(e) }
      catch (e: IOException) { noteNetwork(e); Result.failure(e) }

    @Volatile private var pendingRecoveryToken: String? = null

    suspend fun resendOtp(email: String, recovery: Boolean): Result<Unit> = try {
        run { if (recovery) AuthApi.requestPasswordRecovery(email) else AuthApi.resendSignupOtp(email) }
        Result.success(Unit)
    } catch (e: AuthException) { Result.failure(e) }
      catch (e: IOException) { noteNetwork(e); Result.failure(e) }

    suspend fun requestRecovery(email: String): Result<Unit> = try {
        run { AuthApi.requestPasswordRecovery(email) }
        Result.failure(OtpRequired(email, recovery = true))
    } catch (e: AuthException) { Result.failure(e) }
      catch (e: IOException) { noteNetwork(e); Result.failure(e) }

    suspend fun updatePassword(newPassword: String): Result<Unit> = try {
        val t = pendingRecoveryToken ?: return Result.failure(AuthException("no_recovery", "no recovery session"))
        run { AuthApi.updatePassword(t, newPassword) }
        pendingRecoveryToken = null
        Result.success(Unit)
    } catch (e: AuthException) { Result.failure(e) }
      catch (e: IOException) { noteNetwork(e); Result.failure(e) }

    suspend fun signInWithGoogle(idToken: String, rawNonce: String): Result<Unit> = try {
        val s = run { AuthApi.signInWithGoogleIdToken(idToken, rawNonce) }
        val age = System.currentTimeMillis() / 1000 - s.userCreatedAtEpochSec
        val isNew = s.userCreatedAtEpochSec > 0 && age in 0..900 // brand-new Google account
        if (isNew) { store.pendingDetails = true; store.pendingAccountType = true }
        _needsDetails.value = store.pendingDetails
        _needsAccountType.value = store.pendingAccountType
        store.save(s); _session.value = s
        if (!isNew) applyRegistrationGate() // existing Google account: re-check server flags
        Result.success(Unit)
    } catch (e: AuthException) { Result.failure(e) }
      catch (e: IOException) { noteNetwork(e); Result.failure(e) }

    /** 4ax: server-driven registration gate. Any signed-in profile missing age/governorate
     *  gets stage 2; missing account_type gets stage 3. Covers legacy accounts and accounts
     *  whose first write failed. Best-effort: offline never blocks entry. */
    private suspend fun applyRegistrationGate() {
        val cur = _session.value ?: return
        try {
            val t = if (cur.expiresAtEpochSec > System.currentTimeMillis() / 1000 + 60) cur.accessToken
                else AuthApi.refresh(cur.refreshToken).also { store.save(it); _session.value = it }.accessToken
            val flags = iq.shaghl.shaghl.dev.data.ContentApi.myRegistrationFlags(t, cur.userId) ?: return
            if (flags.isNull("age") || flags.isNull("governorate_id")) {
                store.pendingDetails = true
                _needsDetails.value = true
            }
            if (flags.optString("account_type").isBlank()) {
                store.pendingAccountType = true
                _needsAccountType.value = true
            }
        } catch (_: Exception) { /* offline: never block entry on this check */ }
    }

    /** Stage-2 save: age + governorate + district (profiles.district added for 4ay).
     *  Success closes the details gate; the account-type stage (gate 3) follows. */
    suspend fun saveRegistrationDetails(ageYears: Int, governorateId: Int, countryCode: String, areaId: Int): Result<Unit> = try {
        val s = _session.value ?: return Result.failure(AuthException("no_session", "no session"))
        val token = validAccessToken() ?: return Result.failure(AuthException("no_token", "no token"))
        run { AuthApi.updateRegistrationDetails(token, s.userId, ageYears, governorateId, countryCode, areaId) }
        store.pendingDetails = false
        _needsDetails.value = false
        // 4ay (Younis): stage 3 (account type) ALWAYS follows stage 2, even when the
        // profile already has account_type from an earlier registration (his Google
        // account did, so the gate skipped stage 3 on 4ax).
        store.pendingAccountType = true
        _needsAccountType.value = true
        Result.success(Unit)
    } catch (e: AuthException) { Result.failure(e) }
      catch (e: IOException) { noteNetwork(e); Result.failure(e) }

    /** Saves the chosen account type ('individual' | 'employer') and opens the gate. */
    suspend fun setAccountType(accountType: String): Result<Unit> = try {
        val s = _session.value ?: return Result.failure(AuthException("no_session", "no session"))
        val token = validAccessToken() ?: return Result.failure(AuthException("no_token", "no token"))
        run { AuthApi.updateAccountType(token, s.userId, accountType) }
        // Migration 0007 terms gate: brand-new Google accounts have no terms_accepted metadata,
        // so accept here (best-effort; the publish/apply calls retry this too).
        store.pendingAccountType = false
        _needsAccountType.value = false
        Result.success(Unit)
    } catch (e: AuthException) { Result.failure(e) }
      catch (e: IOException) { noteNetwork(e); Result.failure(e) }
      catch (e: Exception) { Result.failure(e) }

    fun signOut() {
        val s = _session.value
        _session.value = null
        store.clear()
        if (s != null) {
            Thread { AuthApi.signOut(s.accessToken) }.start()
        }
    }

    /** A usable access token for content calls: refreshes when near expiry, else current. */
    suspend fun validAccessToken(): String? = withContext(Dispatchers.IO) {
        val s = _session.value ?: return@withContext null
        val now = System.currentTimeMillis() / 1000
        if (s.expiresAtEpochSec > now + 60) return@withContext s.accessToken
        try {
            val r = AuthApi.refresh(s.refreshToken)
            store.save(r); _session.value = r
            r.accessToken
        } catch (e: AuthException) {
            // Refresh rejected: the account is gone. Sign out so the user re-authenticates.
            clearDeadSession()
            null
        } catch (_: Exception) {
            s.accessToken // offline: try the stale token anyway; the server decides
        }
    }

    /** Forced refresh after a 401 from PostgREST. */
    suspend fun forceRefreshToken(): String? = withContext(Dispatchers.IO) {
        val s = _session.value ?: return@withContext null
        try {
            val r = AuthApi.refresh(s.refreshToken)
            store.save(r); _session.value = r
            r.accessToken
        } catch (e: AuthException) {
            clearDeadSession()
            null
        } catch (_: Exception) { null }
    }

    suspend fun fetchFullName(): String = withContext(Dispatchers.IO) {
        val s = _session.value ?: return@withContext ""
        try { AuthApi.fetchFullName(s.accessToken, s.userId) } catch (_: Exception) { "" }
    }
}
