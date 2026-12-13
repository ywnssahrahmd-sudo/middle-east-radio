package com.younis.hakam.admin.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.younis.hakam.admin.data.Api

enum class AdminTab(val label: String, val icon: String) {
    Dashboard("لوحة التحكم", "▦"),
    Users("المستخدمون", "👥"),
    Messages("الرسائل", "✉"),
    Stats("الإحصائيات", "📊"),
    Prizes("الجوائز والطلبات", "🏆"),
    Matches("المباريات", "⚽"),
}

@Composable
fun AdminShell(api: Api, email: String?, onSignOut: () -> Unit) {
    var tab by remember { mutableStateOf(AdminTab.Dashboard) }

    Column(
        Modifier
            .fillMaxSize()
            .background(Brand.Bg)
            .statusBarsPadding(),
    ) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            LogoMark(34)
            Column(Modifier.weight(1f).padding(start = 10.dp)) {
                Text("حَكم — لوحة الإدارة", color = Brand.Text, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text(email ?: "", color = Brand.Muted, fontSize = 11.sp)
            }
            Text(
                "خروج",
                color = Brand.Gold,
                fontSize = 13.sp,
                modifier = Modifier
                    .background(Brand.Gold.copy(alpha = 0.12f), RoundedCornerShape(999.dp))
                    .clickable { onSignOut() }
                    .padding(horizontal = 12.dp, vertical = 6.dp),
            )
        }

        Box(Modifier.weight(1f).fillMaxWidth()) {
            when (tab) {
                AdminTab.Dashboard -> DashboardScreen(api)
                AdminTab.Users -> UsersScreen(api)
                AdminTab.Messages -> MessagesScreen(api)
                AdminTab.Stats -> StatsScreen(api)
                AdminTab.Prizes -> PrizesScreen(api)
                AdminTab.Matches -> MatchesScreen(api)
            }
        }

        Row(
            Modifier
                .fillMaxWidth()
                .background(Brand.Surface)
                .navigationBarsPadding()
                .padding(vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
        ) {
            AdminTab.entries.forEach { t ->
                val active = t == tab
                Column(
                    Modifier
                        .weight(1f)
                        .clickable { tab = t }
                        .padding(vertical = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(t.icon, fontSize = 17.sp, color = if (active) Brand.Green else Brand.Muted)
                    Text(
                        t.label,
                        fontSize = 9.5.sp,
                        color = if (active) Brand.Green else Brand.Muted,
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                    )
                }
            }
        }
    }
}

@Composable
fun ScreenTitle(title: String, subtitle: String? = null, trailing: @Composable (() -> Unit)? = null) {
    Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(title, style = androidx.compose.material3.MaterialTheme.typography.titleLarge, color = Brand.Gold)
            if (subtitle != null) Text(subtitle, color = Brand.Muted, fontSize = 12.sp)
        }
        trailing?.invoke()
    }
}

fun statusColor(status: String): Color = when (status) {
    "paid", "approved", "finished", "active" -> Brand.Green
    "rejected", "cancelled", "banned", "abandoned" -> Brand.Error
    "pending_review", "needs_info", "awaiting_confirmation", "suspended" -> Brand.Gold
    else -> Brand.Muted
}
