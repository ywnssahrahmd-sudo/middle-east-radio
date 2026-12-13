package com.younis.hakam.admin.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.younis.hakam.admin.data.Api
import com.younis.hakam.admin.data.arr
import com.younis.hakam.admin.data.bool
import com.younis.hakam.admin.data.int
import com.younis.hakam.admin.data.long
import com.younis.hakam.admin.data.obj
import com.younis.hakam.admin.data.str
import kotlinx.coroutines.launch
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlinx.serialization.json.JsonObject

@Composable
fun UsersScreen(api: Api) {
    var query by remember { mutableStateOf("") }
    var rows by remember { mutableStateOf<List<JsonObject>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var selected by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    fun load() {
        scope.launch {
            loading = true
            error = null
            try {
                val body = buildJsonObject {
                    put("p_search", query.ifBlank { null })
                    put("p_limit", 100)
                    put("p_offset", 0)
                }
                rows = api.rpc("admin_web_list_users", body).arr()
            } catch (e: Throwable) {
                error = humanError(e)
            } finally {
                loading = false
            }
        }
    }
    LaunchedEffect(Unit) { load() }

    if (selected != null) {
        UserDetail(api, selected!!, onBack = { selected = null })
        return
    }

    Column(Modifier.fillMaxSize()) {
        ScreenTitle("المستخدمون", "بحث بالاسم أو البريد أو المعرّف") {
            Chip("تحديث", Brand.Green) { load() }
        }
        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.weight(1f)) {
                Field("بحث", query, { query = it })
            }
            PrimaryButton("بحث", { load() }, Modifier.padding(start = 8.dp))
        }
        if (error != null) Box(Modifier.padding(16.dp)) { ErrorLine(error!!) }
        when {
            loading && rows.isEmpty() -> LoadingBox()
            rows.isEmpty() -> EmptyLine("لا يوجد مستخدمون مطابقون")
            else -> LazyColumn(
                Modifier.fillMaxSize(),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items(rows, key = { it.str("user_id") }) { u -> UserRow(u) { selected = u.str("user_id") } }
            }
        }
    }
}

@Composable
private fun UserRow(u: JsonObject, onClick: () -> Unit) {
    BoxCard(Modifier.clickable { onClick() }) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(u.str("display_name").ifBlank { "بدون اسم" }, color = Brand.Text, fontWeight = FontWeight.Bold)
                Text(u.str("email"), color = Brand.Muted, fontSize = 12.sp)
            }
            Chip(
                when (u.str("status")) {
                    "banned" -> "محظور"
                    "suspended" -> "موقوف مؤقتاً"
                    else -> "نشط"
                },
                statusColor(u.str("status")),
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            Text("الرصيد: ${num(u.long("redeemable_points"))}", color = Brand.Green, fontSize = 12.sp)
            Text("مكتسبة: ${num(u.long("earned_points"))}", color = Brand.Muted, fontSize = 12.sp)
            Text("توقعات: ${num(u.long("predictions_count"))}", color = Brand.Muted, fontSize = 12.sp)
            Text("طلبات: ${num(u.long("claims_count"))}", color = Brand.Muted, fontSize = 12.sp)
        }
        Text("التسجيل: ${isoToDisplay(u.str("created_at"))}${if (!u.bool("email_confirmed")) " · غير مؤكد" else ""}", color = Brand.Muted, fontSize = 11.sp)
    }
}

@Composable
private fun UserDetail(api: Api, userId: String, onBack: () -> Unit) {
    var detail by remember { mutableStateOf<JsonObject?>(null) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var dialog by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    fun load() {
        scope.launch {
            loading = true
            error = null
            try {
                detail = api.rpc("admin_web_user_detail", buildJsonObject { put("p_user_id", userId) }).obj()
            } catch (e: Throwable) {
                error = humanError(e)
            } finally {
                loading = false
            }
        }
    }
    LaunchedEffect(userId) { load() }

    Column(Modifier.fillMaxSize()) {
        ScreenTitle("المستخدم", userId) {
            Chip("رجوع", Brand.Gold) { onBack() }
        }
        when {
            loading && detail == null -> LoadingBox()
            detail == null -> Box(Modifier.padding(16.dp)) { ErrorLine(error ?: "تعذّر التحميل") }
            else -> {
                val d = detail!!
                val profile = d["profile"].obj()
                val mod = d["moderation"].obj()
                val points = d["points"].obj()
                Column(
                    Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    if (error != null) ErrorLine(error!!)
                    BoxCard {
                        Text(profile.str("display_name").ifBlank { "بدون اسم" }, color = Brand.Gold, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                        KeyValue("البريد", profile.str("email"))
                        KeyValue("المعرّف", profile.str("id"))
                        KeyValue("آخر دخول", isoToDisplayFull(profile.str("last_sign_in_at")))
                        KeyValue("التسجيل", isoToDisplayFull(profile.str("created_at")))
                        KeyValue("البريد مؤكد", if (profile.bool("email_confirmed")) "نعم" else "لا")
                        KeyValue("مشرف", if (profile.bool("is_admin")) "نعم" else "لا")
                        KeyValue("الحالة", mod.str("status").ifBlank { if (profile.bool("is_banned")) "banned" else "active" }, statusColor(mod.str("status")))
                        if (mod.str("reason").isNotBlank()) KeyValue("السبب", mod.str("reason"))
                        if (mod.str("suspended_until").isNotBlank()) KeyValue("حتى", isoToDisplayFull(mod.str("suspended_until")))
                    }
                    BoxCard {
                        SectionTitle("النقاط")
                        KeyValue("النقاط المكتسبة", num(points.long("earned")))
                        KeyValue("الرصيد القابل للاستبدال", num(points.long("redeemable")), Brand.Green)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            PrimaryButton("تعديل النقاط", { dialog = "points" }, color = Brand.Gold)
                        }
                    }
                    BoxCard {
                        SectionTitle("إجراءات الحساب")
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            PrimaryButton("إيقاف مؤقت", { dialog = "suspend" }, color = Brand.Gold)
                            PrimaryButton("حظر دائم", { dialog = "ban" }, color = Brand.Error)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            GhostButton("تفعيل (رفع الإيقاف)") { dialog = "activate" }
                        }
                        Text(
                            "الحساب الموقوف/المحظور لا يستطيع التوقع ولا طلب الجوائز (يُفرض في قاعدة البيانات).",
                            color = Brand.Muted,
                            fontSize = 11.sp,
                        )
                    }
                    val preds = d["predictions"].arr()
                    BoxCard {
                        SectionTitle("التوقعات (${preds.size})")
                        if (preds.isEmpty()) EmptyLine("لا توجد توقعات")
                        preds.take(20).forEach { p ->
                            Column {
                                Text("${p.str("home_name")} ${p.int("home_goals")} - ${p.int("away_goals")} ${p.str("away_name")}", color = Brand.Text, fontSize = 13.sp)
                                Text(
                                    "التوقع: ${p.str("home_goals")}-${p.str("away_goals")} · ${isoToDisplay(p.str("kickoff_at"))} · نقاط: ${p.str("points")}",
                                    color = Brand.Muted, fontSize = 11.sp,
                                )
                            }
                        }
                    }
                    val claims = d["claims"].arr()
                    BoxCard {
                        SectionTitle("الطلبات (${claims.size})")
                        if (claims.isEmpty()) EmptyLine("لا توجد طلبات جوائز")
                        claims.forEach { c ->
                            Column {
                                Text("${c.str("operator")} · ${iqd(c.long("amount_iqd"))} · ${c.str("phone_e164")}", color = Brand.Text, fontSize = 13.sp)
                                Text("${c.str("status")} · ${isoToDisplay(c.str("created_at"))}", color = statusColor(c.str("status")), fontSize = 11.sp)
                            }
                        }
                    }
                    val devices = d["devices"].arr()
                    BoxCard {
                        SectionTitle("الأجهزة (${devices.size})")
                        if (devices.isEmpty()) EmptyLine("لا توجد أجهزة")
                        devices.forEach { dv ->
                            Text(
                                "${dv.str("device_hash_prefix")} · آخر ظهور ${isoToDisplay(dv.str("last_seen"))} · مشترك مع ${dv.int("shared_with")}",
                                color = if (dv.int("shared_with") > 0) Brand.Gold else Brand.Muted,
                                fontSize = 11.sp,
                            )
                        }
                    }
                    val ledger = d["ledger"].arr()
                    BoxCard {
                        SectionTitle("سجل النقاط (${ledger.size})")
                        if (ledger.isEmpty()) EmptyLine("لا توجد حركات")
                        ledger.take(30).forEach { l ->
                            Row(Modifier.fillMaxWidth()) {
                                Text(l.str("kind"), color = Brand.Muted, fontSize = 11.sp, modifier = Modifier.weight(1f))
                                Text(
                                    (if (l.long("delta") ?: 0L > 0) "+" else "") + num(l.long("delta")),
                                    color = if ((l.long("delta") ?: 0L) > 0) Brand.Green else Brand.Error,
                                    fontSize = 12.sp,
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    when (dialog) {
        "points" -> PointsDialog(
            api = api,
            userId = userId,
            onClose = { dialog = null },
            onDone = { dialog = null; load() },
        )
        "suspend", "ban", "activate" -> StatusDialog(
            api = api,
            userId = userId,
            mode = dialog!!,
            onClose = { dialog = null },
            onDone = { dialog = null; load() },
        )
    }
}

@Composable
private fun PointsDialog(api: Api, userId: String, onClose: () -> Unit, onDone: () -> Unit) {
    var delta by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    Sheet(
        title = "تعديل النقاط يدوياً",
        onDismiss = onClose,
        confirmText = "حفظ",
        busy = busy,
        error = error,
        confirmEnabled = delta.toIntOrNull() != null && delta.toIntOrNull() != 0 && note.trim().length >= 3,
        onConfirm = {
            val d = delta.toIntOrNull() ?: return@Sheet
            busy = true
            error = null
            scope.launch {
                try {
                    api.rpc("admin_web_adjust_points", buildJsonObject {
                        put("p_user_id", userId)
                        put("p_delta", d)
                        put("p_note", note.trim())
                    })
                    onDone()
                } catch (e: Throwable) {
                    error = humanError(e)
                } finally {
                    busy = false
                }
            }
        },
    ) {
        Field("القيمة (مثال: 10 أو -10)", delta, { delta = it }, keyboard = KeyboardType.Number)
        Field("السبب (يظهر في السجل)", note, { note = it })
        Text("كل تعديل يُسجَّل في سجل التدقيق باسم المشرف.", color = Brand.Muted, fontSize = 11.sp)
    }
}

@Composable
private fun StatusDialog(api: Api, userId: String, mode: String, onClose: () -> Unit, onDone: () -> Unit) {
    var reason by remember { mutableStateOf("") }
    var until by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    val status = when (mode) {
        "suspend" -> "suspended"
        "ban" -> "banned"
        else -> "active"
    }

    Sheet(
        title = when (mode) {
            "suspend" -> "إيقاف مؤقت"
            "ban" -> "حظر دائم"
            else -> "تفعيل الحساب"
        },
        onDismiss = onClose,
        confirmText = "تأكيد",
        busy = busy,
        error = error,
        confirmEnabled = mode == "activate" || reason.trim().length >= 3,
        onConfirm = {
            busy = true
            error = null
            scope.launch {
                try {
                    val body = buildJsonObject {
                        put("p_user_id", userId)
                        put("p_status", status)
                        if (mode != "activate") put("p_reason", reason.trim())
                        if (mode == "suspend") {
                            val iso = baghdadTextToIso(until)
                            if (iso != null) put("p_until", iso)
                        }
                    }
                    api.rpc("admin_web_set_user_status", body)
                    onDone()
                } catch (e: Throwable) {
                    error = humanError(e)
                } finally {
                    busy = false
                }
            }
        },
    ) {
        if (mode != "activate") Field("السبب", reason, { reason = it })
        if (mode == "suspend") Field("حتى (بتوقيت بغداد) مثال 2026-12-20 18:00", until, { until = it })
    }
}
