package com.younis.hakam.admin.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.younis.hakam.admin.data.Api
import com.younis.hakam.admin.data.ApiException
import kotlinx.coroutines.launch

@Composable
fun LoginScreen(api: Api, notice: String?, onSignedIn: () -> Unit) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    fun submit() {
        if (email.isBlank() || password.isBlank()) {
            error = "اكتب البريد وكلمة المرور"
            return
        }
        busy = true
        error = null
        scope.launch {
            try {
                api.signIn(email, password)
                // Admin gate: every admin function refuses a non-admin, so this proves the role.
                try {
                    api.rpc("admin_web_dashboard")
                    onSignedIn()
                } catch (e: ApiException) {
                    api.signOut()
                    error = if (e.code == "42501") "هذا الحساب ليس حساب مشرف. لا يمكن الوصول إلى لوحة الإدارة."
                    else humanError(e)
                }
            } catch (e: Throwable) {
                error = humanError(e)
            } finally {
                busy = false
            }
        }
    }

    Box(
        Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Brand.Bg, Brand.Surface)))
            .padding(horizontal = 22.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            Modifier.verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            LogoMark()
            Text("حَكم", style = androidx.compose.material3.MaterialTheme.typography.headlineSmall, color = Brand.Gold)
            Text("لوحة الإدارة", color = Brand.Muted, fontSize = 14.sp)
            Spacer(Modifier.height(6.dp))

            BoxCard {
                Text("الدخول مخصص لحساب المشرف فقط.", color = Brand.Muted, fontSize = 13.sp)
                Field("البريد الإلكتروني", email, { email = it }, keyboard = KeyboardType.Email)
                Field("كلمة المرور", password, { password = it }, keyboard = KeyboardType.Password, password = true)
                if (notice != null) ErrorLine(notice)
                if (error != null) ErrorLine(error!!)
                PrimaryButton("تسجيل الدخول", ::submit, Modifier.fillMaxWidth(), busy = busy)
            }
            Text(
                "لا يوجد أي مفتاح سري داخل التطبيق: الدخول بجلسة مشرف، والصلاحيات تُفحص على الخادم.",
                color = Brand.Muted,
                fontSize = 11.sp,
                modifier = Modifier.padding(horizontal = 8.dp),
            )
        }
    }
}

@Composable
fun LogoMark(size: Int = 76) {
    Box(
        Modifier
            .size(size.dp)
            .background(
                Brush.linearGradient(listOf(Brand.Gold, Brand.GoldDeep)),
                RoundedCornerShape(size.dp / 3),
            )
            .border(1.dp, Brand.Gold.copy(alpha = 0.6f), RoundedCornerShape(size.dp / 3)),
        contentAlignment = Alignment.Center,
    ) {
        Text("ح", color = Brand.Bg, fontSize = (size * 0.5f).sp, fontWeight = FontWeight.Black)
    }
}
