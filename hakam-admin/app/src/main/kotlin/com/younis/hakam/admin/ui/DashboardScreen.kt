package com.younis.hakam.admin.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.younis.hakam.admin.data.Api
import com.younis.hakam.admin.data.long
import com.younis.hakam.admin.data.obj
import com.younis.hakam.admin.data.str
import kotlinx.coroutines.launch
import kotlinx.serialization.json.JsonObject
import androidx.compose.ui.unit.sp

@Composable
fun DashboardScreen(api: Api) {
    var data by remember { mutableStateOf<JsonObject?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    var loading by remember { mutableStateOf(true) }
    val scope = rememberCoroutineScope()

    fun load() {
        scope.launch {
            loading = true
            error = null
            try {
                data = api.rpc("admin_web_dashboard").obj()
            } catch (e: Throwable) {
                error = humanError(e)
            } finally {
                loading = false
            }
        }
    }
    LaunchedEffect(Unit) { load() }

    Column(Modifier.fillMaxSize()) {
        ScreenTitle("لوحة التحكم", "ملخص مباشر من قاعدة البيانات") {
            Chip("تحديث", Brand.Green) { load() }
        }
        when {
            loading && data == null -> LoadingBox()
            error != null && data == null -> Column(Modifier.padding(16.dp)) { ErrorLine(error!!) }
            else -> {
                val d = data ?: JsonObject(emptyMap())
                LazyColumn(
                    Modifier.fillMaxSize(),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    item { ErrorLineOrNull(error) }
                    item {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            StatTile("إجمالي المستخدمين", num(d.long("users_total")), Brand.Text, Modifier.weight(1f))
                            StatTile("جدد اليوم", num(d.long("users_today")), Brand.Green, Modifier.weight(1f))
                        }
                    }
                    item {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            StatTile("جدد هذا الأسبوع", num(d.long("users_week")), Brand.Green, Modifier.weight(1f))
                            StatTile("محظور/موقوف", num(d.long("users_banned")), Brand.Error, Modifier.weight(1f))
                        }
                    }
                    item {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            StatTile("إجمالي التوقعات", num(d.long("predictions_total")), Brand.Text, Modifier.weight(1f))
                            StatTile("توقعات اليوم", num(d.long("predictions_today")), Brand.Gold, Modifier.weight(1f))
                        }
                    }
                    item {
                        BoxCard {
                            SectionTitle("الجوائز")
                            KeyValue("طلبات معلّقة", num(d.long("claims_pending")), Brand.Gold)
                            KeyValue("موافَق عليها بانتظار الدفع", num(d.long("claims_approved_unpaid")), Brand.Gold)
                            KeyValue("جوائز مدفوعة", num(d.long("claims_paid")), Brand.Green)
                            KeyValue("إجمالي المدفوع", iqd(d.long("claims_paid_iqd")), Brand.Green)
                        }
                    }
                    item {
                        BoxCard {
                            SectionTitle("النقاط")
                            KeyValue("النقاط الممنوحة", num(d.long("points_awarded")))
                            KeyValue("تعديلات إدارية", num(d.long("points_admin_adjust")))
                            KeyValue("نقاط مستبدلة", num(d.long("points_redeemed")))
                        }
                    }
                    item {
                        BoxCard {
                            SectionTitle("المباريات")
                            KeyValue("مباريات الأيام السبعة القادمة", num(d.long("fixtures_next_7d")))
                            KeyValue("بانتظار تأكيد النتيجة", num(d.long("fixtures_awaiting_result")), Brand.Gold)
                        }
                    }
                    item {
                        BoxCard {
                            SectionTitle("ميزانية الشهر")
                            val cap = d.long("budget_cap_iqd") ?: 0L
                            val used = d.long("budget_committed_iqd") ?: 0L
                            KeyValue("الشهر", d.str("budget_month"))
                            KeyValue("السقف", iqd(cap))
                            KeyValue("المحجوز", iqd(used), Brand.Gold)
                            KeyValue("المتبقي", iqd((cap - used).coerceAtLeast(0)), Brand.Green)
                        }
                    }
                    item {
                        Text(
                            "آخر تحديث: " + isoToDisplay(d.str("generated_at")) + " (بتوقيت بغداد)",
                            color = Brand.Muted,
                            fontSize = 11.sp,
                            modifier = Modifier.padding(top = 4.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ErrorLineOrNull(msg: String?) {
    if (msg != null) ErrorLine(msg)
}
