package com.younis.hakam.admin

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.younis.hakam.admin.data.ApiException
import com.younis.hakam.admin.ui.AdminShell
import com.younis.hakam.admin.ui.FullScreenLoading
import com.younis.hakam.admin.ui.HakamAdminTheme
import com.younis.hakam.admin.ui.LoginScreen
import com.younis.hakam.admin.ui.humanError

private enum class Gate { Checking, Login, Shell }

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val app = application as AdminApp
        setContent {
            HakamAdminTheme { Root(app) }
        }
    }
}

@Composable
private fun Root(app: AdminApp) {
    var gate by remember { mutableStateOf(Gate.Checking) }
    var notice by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        if (!app.session.hasSession()) {
            gate = Gate.Login
            return@LaunchedEffect
        }
        try {
            app.api.rpc("admin_web_dashboard")
            gate = Gate.Shell
        } catch (e: ApiException) {
            if (e.code == "42501") {
                app.session.clear()
                notice = "هذا الحساب ليس حساب مشرف. لا يمكن الوصول إلى لوحة الإدارة."
                gate = Gate.Login
            } else if (e.status == 401) {
                app.session.clear()
                gate = Gate.Login
            } else {
                gate = Gate.Shell
            }
        } catch (e: Throwable) {
            gate = Gate.Shell
        }
    }

    when (gate) {
        Gate.Checking -> FullScreenLoading()
        Gate.Login -> LoginScreen(
            api = app.api,
            notice = notice,
            onSignedIn = {
                notice = null
                gate = Gate.Shell
            },
        )
        Gate.Shell -> AdminShell(
            api = app.api,
            email = app.session.email,
            onSignOut = {
                app.session.clear()
                gate = Gate.Login
            },
        )
    }
}
