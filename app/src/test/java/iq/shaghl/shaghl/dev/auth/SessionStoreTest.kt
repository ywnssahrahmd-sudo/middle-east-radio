package iq.shaghl.shaghl.dev.auth

import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** Regression guard for the account-type gate persistence: the flag must survive process
 *  death (a new store instance over the same prefs) and be dropped on sign-out. */
@RunWith(RobolectricTestRunner::class)
class SessionStoreTest {

    private fun newStore(): SessionStore {
        val app = ApplicationProvider.getApplicationContext<android.app.Application>()
        app.getSharedPreferences("shaghl_auth", 0).edit().clear().commit()
        return SessionStore(app)
    }

    @Test
    fun pendingAccountTypeSurvivesNewStoreInstances() {
        val store = newStore()
        assertFalse(store.pendingAccountType)
        store.pendingAccountType = true
        // A second instance over the same prefs simulates a process restart.
        val afterRestart = SessionStore(ApplicationProvider.getApplicationContext())
        assertTrue(afterRestart.pendingAccountType)
        afterRestart.pendingAccountType = false
        assertFalse(newStore().pendingAccountType)
    }

    @Test
    fun clearDropsSessionAndPendingFlag() {
        val store = newStore()
        store.save(AuthSession("a", "r", 9999999999L, "uid", "e@x.com"))
        store.pendingAccountType = true
        store.clear()
        assertNull(store.load())
        assertFalse(store.pendingAccountType)
    }
}
