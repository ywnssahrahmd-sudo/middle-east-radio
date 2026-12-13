package com.younis.hakam.admin.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.younis.hakam.admin.data.Api
import com.younis.hakam.admin.data.arr
import com.younis.hakam.admin.data.int
import com.younis.hakam.admin.data.long
import com.younis.hakam.admin.data.obj
import com.younis.hakam.admin.data.str
import kotlinx.coroutines.launch
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlinx.serialization.json.JsonObject

@Composable
fun StatsScreen(api: Api) {
    var days by remember { mutableStateOf(30) }
    var data by remember { mutableStateOf<JsonObject?>(null) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    fun load(d: Int) {
        days = d
        scope.launch {
            loading = true; error = null
            try {
                data = api.rpc("admin_web_stats", buildJsonObject { put("p_days", d) }).obj()
            } catch (e: Throwable) {
                error = humanError(e)
            } finally {
                loading = false
            }
        }
    }
    LaunchedEffect(Unit) { load(30) }

    Column(Modifier.fillMaxSize()) {
        ScreenTitle("الإحصائيات", "نمو المستخدمين والنشاط والجوائز")
        ChipsRow(listOf("7" to "7 أيام", "30" to "30 يوم", "90" to "90 يوم"), days.toString()) { load(it.toInt()) }
        if (error != null) Box(Modifier.padding(16.dp)) { ErrorLine(error!!) }
        if (loading && data == null) { LoadingBox(); return@Column }
        val d = data ?: return@Column
        val daily = d["daily"].arr()
        LazyColumn(
            Modifier.fillMaxSize(),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatTile("مستخدمون نشطون (7 أيام)", num(d.long("active_predictors_7d")), Brand.Green, Modifier.weight(1f))
                    StatTile("نسبة التوقعات الصحيحة", percent((d["accuracy"] as? JsonPrimitive)?.content?.toDoubleOrNull()), Brand.Gold, Modifier.weight(1f))
                }
            }
            item {
                BoxCard {
                    SectionTitle("النشاط اليومي")
                    if (daily.isEmpty()) EmptyLine("لا توجد بيانات")
                    val maxPred = (daily.maxOfOrNull { it.long("predictions") ?: 0L } ?: 0L).coerceAtLeast(1L)
                    daily.takeLast(30).forEach { row ->
                        val preds = row.long("predictions") ?: 0L
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Text(row.str("day").takeLast(5), color = Brand.Muted, fontSize = 10.sp, modifier = Modifier.width(44.dp))
                            Box(
                                Modifier
                                    .weight(1f)
                                    .height(10.dp)
                                    .background(Brand.Surface2, RoundedCornerShape(6.dp)),
                            ) {
                                Box(
                                    Modifier
                                        .fillMaxWidth((preds.toFloat() / maxPred.toFloat()).coerceIn(0.02f, 1f))
                                        .height(10.dp)
                                        .background(Brand.Green, RoundedCornerShape(6.dp)),
                                )
                            }
                            Text(" ${num(preds)}", color = Brand.Text, fontSize = 10.sp, modifier = Modifier.width(56.dp))
                            Text("+${num(row.long("new_users"))}", color = Brand.Gold, fontSize = 10.sp, modifier = Modifier.width(46.dp))
                        }
                    }
                    Text("الشريط الأخضر = توقعات · الذهبي = مستخدمون جدد", color = Brand.Muted, fontSize = 10.sp)
                }
            }
            item {
                BoxCard {
                    SectionTitle("طلبات الجوائز حسب الحالة")
                    val byStatus = d["claims_by_status"].obj()
                    if (byStatus.isEmpty()) EmptyLine("لا توجد طلبات")
                    byStatus.forEach { (k, v) -> KeyValue(statusArabic(k), v.toString().trim('"'), statusColor(k)) }
                }
            }
            item {
                BoxCard {
                    SectionTitle("المدفوع حسب الشبكة")
                    val byOp = d["paid_by_operator"].obj()
                    if (byOp.isEmpty()) EmptyLine("لا يوجد مدفوع")
                    byOp.forEach { (k, v) -> KeyValue(operatorArabic(k), iqd(v.toString().trim('"').toLongOrNull()), Brand.Green) }
                }
            }
            item {
                BoxCard {
                    SectionTitle("المدفوع حسب الشهر")
                    val byMonth = d["paid_by_month"].arr()
                    if (byMonth.isEmpty()) EmptyLine("لا يوجد مدفوع")
                    byMonth.forEach { m ->
                        KeyValue(m.str("month"), "${num(m.long("count"))} طلب · ${iqd(m.long("iqd"))}", Brand.Green)
                    }
                }
            }
            item {
                Text(
                    "إيرادات الإعلانات لا تُخزَّن في قاعدة بيانات حَكم؛ تُعرض من حساب AdMob مباشرة.",
                    color = Brand.Muted, fontSize = 11.sp,
                )
            }
        }
    }
}

fun statusArabic(s: String): String = when (s) {
    "pending_review" -> "قيد المراجعة"
    "needs_info" -> "تحتاج معلومات"
    "approved" -> "موافَق عليها"
    "paid" -> "مدفوعة"
    "rejected" -> "مرفوضة"
    else -> s
}

fun operatorArabic(o: String): String = when (o) {
    "zain" -> "زين"
    "asiacell" -> "آسياسيل"
    "superqi" -> "سوبر كي"
    else -> o
}
