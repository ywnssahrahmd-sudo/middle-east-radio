package com.younis.hakam.admin.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.younis.hakam.admin.data.Api
import com.younis.hakam.admin.data.arr
import com.younis.hakam.admin.data.int
import com.younis.hakam.admin.data.obj
import com.younis.hakam.admin.data.str
import kotlinx.coroutines.launch
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonObjectBuilder
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

private val KINDS = listOf("announcement" to "إعلان", "reminder" to "تذكير", "winner" to "فائز")
private val AUDIENCES = listOf(
    "all" to "جميع المستخدمين",
    "weekly_winners" to "فائزو الأسبوع",
    "monthly_winners" to "فائز الشهر",
    "min_points" to "حسب النقاط",
    "user" to "مستخدم محدد",
)

@Composable
fun MessagesScreen(api: Api) {
    var title by remember { mutableStateOf("") }
    var body by remember { mutableStateOf("") }
    var kind by remember { mutableStateOf("announcement") }
    var audience by remember { mutableStateOf("all") }
    var period by remember { mutableStateOf("previous") }
    var minPoints by remember { mutableStateOf("100") }
    var basis by remember { mutableStateOf("earned") }
    var userId by remember { mutableStateOf("") }
    var preview by remember { mutableStateOf<JsonObject?>(null) }
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var info by remember { mutableStateOf<String?>(null) }
    var sent by remember { mutableStateOf<List<JsonObject>>(emptyList()) }
    val scope = rememberCoroutineScope()

    fun params(): JsonObjectBuilder.() -> Unit = {
        when (audience) {
            "weekly_winners", "monthly_winners" -> put("period", period)
            "min_points" -> {
                put("min", minPoints.toIntOrNull() ?: 0)
                put("basis", basis)
            }
            "user" -> put("user_id", userId.trim())
        }
    }

    fun loadList() {
        scope.launch {
            runCatching { sent = api.rpc("admin_web_list_announcements", buildJsonObject { put("p_limit", 50) }).arr() }
                .onFailure { error = humanError(it) }
        }
    }
    LaunchedEffect(Unit) { loadList() }

    fun doPreview() {
        busy = true; error = null; info = null
        scope.launch {
            try {
                preview = api.rpc("admin_web_preview_audience", buildJsonObject {
                    put("p_audience", audience)
                    put("p_params", buildJsonObject(params()))
                }).obj()
            } catch (e: Throwable) {
                error = humanError(e)
            } finally {
                busy = false
            }
        }
    }

    fun doSend() {
        busy = true; error = null; info = null
        scope.launch {
            try {
                val r = api.rpc("admin_web_create_announcement", buildJsonObject {
                    put("p_title", title.trim())
                    put("p_body", body.trim())
                    put("p_kind", kind)
                    put("p_audience", audience)
                    put("p_params", buildJsonObject(params()))
                }).obj()
                info = "تم إرسال الرسالة. سيستلمها ${num(r["recipients"].toString().toLongOrNull())} مستخدم."
                title = ""; body = ""; preview = null
                loadList()
            } catch (e: Throwable) {
                error = humanError(e)
            } finally {
                busy = false
            }
        }
    }

    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item { ScreenTitle("الرسائل", "تظهر داخل التطبيق في قائمة الإشعارات (الجرس)") }
        item {
            BoxCard {
                SectionTitle("رسالة جديدة")
                Field("العنوان", title, { title = it }, placeholder = "مثال: مباريات قوية هذا الأسبوع")
                Field("النص", body, { body = it }, singleLine = false)
                Text("النوع", color = Brand.Muted, fontSize = 12.sp)
                ChipsRow(KINDS, kind) { kind = it }
                Text("المستلمون", color = Brand.Muted, fontSize = 12.sp)
                ChipsRow(AUDIENCES, audience) { audience = it; preview = null }
                when (audience) {
                    "weekly_winners", "monthly_winners" -> {
                        ChipsRow(
                            listOf("previous" to "الماضي", "current" to "الحالي (حتى الآن)"),
                            period,
                        ) { period = it; preview = null }
                    }
                    "min_points" -> {
                        Field("الحد الأدنى للنقاط", minPoints, { minPoints = it })
                        ChipsRow(listOf("earned" to "النقاط المكتسبة", "redeemable" to "الرصيد القابل للاستبدال"), basis) {
                            basis = it; preview = null
                        }
                    }
                    "user" -> Field("معرّف المستخدم (من صفحة المستخدمين)", userId, { userId = it })
                }
                preview?.let { p ->
                    Text("سيستلمها ${num(p["count"].toString().toLongOrNull())} مستخدم.", color = Brand.Green, fontSize = 13.sp)
                    val sample = p["sample"].arr()
                    if (sample.isNotEmpty()) {
                        Text(sample.joinToString("، ") { it.str("display_name") }, color = Brand.Muted, fontSize = 11.sp)
                    }
                }
                if (error != null) ErrorLine(error!!)
                if (info != null) Text(info!!, color = Brand.Green, fontSize = 13.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PrimaryButton("معاينة عدد المستلمين", ::doPreview, busy = busy, color = Brand.Gold)
                    PrimaryButton("إرسال", ::doSend, busy = busy, enabled = title.trim().length >= 2 && body.trim().length >= 2)
                }
                Text(
                    "الإشعارات الفورية (Push) تحتاج Firebase Cloud Messaging لاحقاً؛ كل رسالة تُسجَّل الآن في طابور الإرسال.",
                    color = Brand.Muted, fontSize = 11.sp,
                )
            }
        }
        item { SectionTitle("الرسائل المرسلة") }
        if (sent.isEmpty()) item { EmptyLine("لا توجد رسائل بعد") }
        items(sent, key = { it.str("id") }) { a -> AnnouncementRow(api, a) { loadList() } }
    }
}

@Composable
private fun AnnouncementRow(api: Api, a: JsonObject, onChanged: () -> Unit) {
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    val revoked = a.str("revoked_at").isNotBlank()

    BoxCard {
        Row(Modifier.fillMaxWidth()) {
            Column(Modifier.weight(1f)) {
                Text(a.str("title"), color = Brand.Text, fontWeight = FontWeight.Bold)
                Text(a.str("body"), color = Brand.Muted, fontSize = 12.sp, maxLines = 3)
            }
            if (revoked) Chip("مسحوبة", Brand.Error) else Chip("مُرسلة", Brand.Green)
        }
        Text(
            "المستلمون: ${num(a.int("recipients_count").toLong())} · قرأها: ${num(a.int("reads_count").toLong())} · ${isoToDisplay(a.str("created_at"))}",
            color = Brand.Muted, fontSize = 11.sp,
        )
        if (error != null) ErrorLine(error!!)
        if (!revoked) {
            GhostButton("سحب الرسالة (تختفي من التطبيق)") {
                busy = true; error = null
                scope.launch {
                    try {
                        api.rpc("admin_web_revoke_announcement", buildJsonObject { put("p_id", a.str("id").toLong()) })
                        onChanged()
                    } catch (e: Throwable) {
                        error = humanError(e)
                    } finally {
                        busy = false
                    }
                }
            }
        }
    }
}
