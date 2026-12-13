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
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

private val CLAIM_FILTERS = listOf(
    "" to "الكل",
    "pending_review" to "قيد المراجعة",
    "needs_info" to "تحتاج معلومات",
    "approved" to "موافَق عليها",
    "paid" to "مدفوعة",
    "rejected" to "مرفوضة",
)

@Composable
fun PrizesScreen(api: Api) {
    var section by remember { mutableStateOf("claims") }
    Column(Modifier.fillMaxSize()) {
        ScreenTitle("الجوائز والطلبات", "سجلات فقط — لا يوجد تحويل رصيد تلقائي")
        ChipsRow(
            listOf("claims" to "طلبات الجوائز", "catalog" to "فئات الجوائز", "budget" to "الميزانية"),
            section,
        ) { section = it }
        when (section) {
            "claims" -> ClaimsSection(api)
            "catalog" -> CatalogSection(api)
            else -> BudgetSection(api)
        }
    }
}

@Composable
private fun ClaimsSection(api: Api) {
    var filter by remember { mutableStateOf("") }
    var rows by remember { mutableStateOf<List<JsonObject>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var active by remember { mutableStateOf<JsonObject?>(null) }
    val scope = rememberCoroutineScope()

    fun load() {
        scope.launch {
            loading = true; error = null
            try {
                rows = api.rpc("admin_web_list_claims", buildJsonObject {
                    put("p_status", filter.ifBlank { null })
                    put("p_limit", 300)
                }).arr()
            } catch (e: Throwable) {
                error = humanError(e)
            } finally {
                loading = false
            }
        }
    }
    LaunchedEffect(filter) { load() }

    Column(Modifier.fillMaxSize()) {
        ChipsRow(CLAIM_FILTERS, filter) { filter = it }
        if (error != null) Box(Modifier.padding(16.dp)) { ErrorLine(error!!) }
        when {
            loading && rows.isEmpty() -> LoadingBox()
            rows.isEmpty() -> EmptyLine("لا توجد طلبات")
            else -> LazyColumn(
                Modifier.fillMaxSize(),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items(rows, key = { it.str("id") }) { c -> ClaimRow(c) { active = c } }
            }
        }
    }

    active?.let { c ->
        ClaimDialog(api, c, onClose = { active = null }, onDone = { active = null; load() })
    }
}

@Composable
private fun ClaimRow(c: JsonObject, onOpen: () -> Unit) {
    BoxCard(Modifier) {
        Row(Modifier.fillMaxWidth()) {
            Column(Modifier.weight(1f)) {
                Text(c.str("display_name").ifBlank { "مستخدم" }, color = Brand.Text, fontWeight = FontWeight.Bold)
                Text("${operatorArabic(c.str("operator"))} · ${iqd(c.long("amount_iqd"))} · ${num(c.long("points_cost"))} نقطة", color = Brand.Gold, fontSize = 12.sp)
                Text(c.str("phone_e164"), color = Brand.Muted, fontSize = 12.sp)
            }
            Chip(statusArabic(c.str("status")), statusColor(c.str("status")))
        }
        if (c.bool("operator_hint_mismatch")) Text("الرقم لا يطابق الشبكة", color = Brand.Error, fontSize = 11.sp)
        if (c.bool("device_shared")) Text("جهاز مشترك", color = Brand.Gold, fontSize = 11.sp)
        if (c.bool("user_is_banned")) Text("المستخدم محظور", color = Brand.Error, fontSize = 11.sp)
        if (c.str("paid_reference").isNotBlank()) Text("مرجع: ${c.str("paid_reference")}", color = Brand.Muted, fontSize = 11.sp)
        if (c.str("reject_reason").isNotBlank()) Text("سبب الرفض: ${c.str("reject_reason")}", color = Brand.Error, fontSize = 11.sp)
        Text("${isoToDisplay(c.str("created_at"))} · ${c.str("email")}", color = Brand.Muted, fontSize = 10.sp)
        PrimaryButton("إجراء", onOpen, color = Brand.Gold)
    }
}

@Composable
private fun ClaimDialog(api: Api, c: JsonObject, onClose: () -> Unit, onDone: () -> Unit) {
    var to by remember { mutableStateOf("approved") }
    var note by remember { mutableStateOf("") }
    var ref by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    Sheet(
        title = "الطلب #${c.str("id")}",
        onDismiss = onClose,
        confirmText = "تحديث",
        busy = busy,
        error = error,
        confirmEnabled = to != "paid" || ref.trim().isNotEmpty(),
        onConfirm = {
            busy = true; error = null
            scope.launch {
                try {
                    api.rpc("admin_update_claim", buildJsonObject {
                        put("p_claim_id", c.str("id").toLong())
                        put("p_to", to)
                        put("p_note", note.ifBlank { null })
                        put("p_paid_reference", ref.ifBlank { null })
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
        KeyValue("المستخدم", c.str("display_name"))
        KeyValue("الهاتف", c.str("phone_e164"))
        KeyValue("المبلغ", iqd(c.long("amount_iqd")))
        ChipsRow(
            listOf(
                "approved" to "موافقة",
                "paid" to "تم الدفع",
                "needs_info" to "طلب معلومات",
                "rejected" to "رفض",
                "pending_review" to "إعادة للمراجعة",
            ),
            to,
        ) { to = it }
        Field("رقم مرجع الشحن/التحويل", ref, { ref = it })
        Field("ملاحظة (اختياري)", note, { note = it })
        Text("الرفض يعيد النقاط للمستخدم تلقائياً.", color = Brand.Muted, fontSize = 11.sp)
    }
}

@Composable
private fun CatalogSection(api: Api) {
    var rows by remember { mutableStateOf<List<JsonObject>>(emptyList()) }
    var error by remember { mutableStateOf<String?>(null) }
    var loading by remember { mutableStateOf(true) }
    var edit by remember { mutableStateOf<JsonObject?>(null) }
    val scope = rememberCoroutineScope()

    fun load() {
        scope.launch {
            loading = true; error = null
            try {
                rows = api.table("prize_catalog?select=id,operator,amount_iqd,points_cost,is_active&order=amount_iqd").arr()
            } catch (e: Throwable) {
                error = humanError(e)
            } finally {
                loading = false
            }
        }
    }
    LaunchedEffect(Unit) { load() }

    Column(Modifier.fillMaxSize()) {
        if (error != null) Box(Modifier.padding(16.dp)) { ErrorLine(error!!) }
        when {
            loading && rows.isEmpty() -> LoadingBox()
            rows.isEmpty() -> EmptyLine("لا توجد فئات جوائز")
            else -> LazyColumn(
                Modifier.fillMaxSize(),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items(rows, key = { it.str("id") }) { p ->
                    BoxCard {
                        Row(Modifier.fillMaxWidth()) {
                            Column(Modifier.weight(1f)) {
                                Text("${operatorArabic(p.str("operator"))} · ${iqd(p.long("amount_iqd"))}", color = Brand.Text, fontWeight = FontWeight.Bold)
                                Text("مقابل ${num(p.long("points_cost"))} نقطة", color = Brand.Muted, fontSize = 12.sp)
                            }
                            Chip(if (p.bool("is_active")) "فعّال" else "موقوف", if (p.bool("is_active")) Brand.Green else Brand.Muted)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            PrimaryButton("تعديل الفئة", { edit = p }, color = Brand.Gold)
                            GhostButton(if (p.bool("is_active")) "إيقاف" else "تفعيل") {
                                scope.launch {
                                    try {
                                        api.rpc("admin_web_set_catalog_active", buildJsonObject {
                                            put("p_catalog_id", p.str("id").toLong())
                                            put("p_active", !p.bool("is_active"))
                                        })
                                        load()
                                    } catch (e: Throwable) {
                                        error = humanError(e)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    edit?.let { p ->
        var amount by remember { mutableStateOf(p.str("amount_iqd")) }
        var cost by remember { mutableStateOf(p.str("points_cost")) }
        var busy by remember { mutableStateOf(false) }
        var err by remember { mutableStateOf<String?>(null) }
        Sheet(
            title = "تعديل فئة الجائزة",
            onDismiss = { edit = null },
            confirmText = "حفظ",
            busy = busy,
            error = err,
            onConfirm = {
                busy = true; err = null
                scope.launch {
                    try {
                        api.rpc("admin_web_update_prize_tier", buildJsonObject {
                            put("p_old_amount", p.long("amount_iqd") ?: 0L)
                            put("p_old_cost", p.long("points_cost") ?: 0L)
                            put("p_amount", amount.toIntOrNull() ?: 0)
                            put("p_cost", cost.toIntOrNull() ?: 0)
                        })
                        edit = null
                        load()
                    } catch (e: Throwable) {
                        err = humanError(e)
                    } finally {
                        busy = false
                    }
                }
            },
        ) {
            Field("المبلغ (د.ع)", amount, { amount = it }, keyboard = KeyboardType.Number)
            Field("النقاط المطلوبة", cost, { cost = it }, keyboard = KeyboardType.Number)
            Text("يُطبَّق على كل الشبكات في هذه الفئة. الطلبات السابقة تحتفظ بمبالغها الأصلية.", color = Brand.Muted, fontSize = 11.sp)
        }
    }
}

@Composable
private fun BudgetSection(api: Api) {
    var month by remember { mutableStateOf(baghdadMonthStart()) }
    var cap by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var info by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            BoxCard {
                SectionTitle("الميزانية الشهرية للجوائز")
                Field("الشهر (YYYY-MM-01)", month, { month = it })
                Field("السقف بالدينار", cap, { cap = it }, keyboard = KeyboardType.Number)
                if (error != null) ErrorLine(error!!)
                if (info != null) Text(info!!, color = Brand.Green, fontSize = 13.sp)
                PrimaryButton("حفظ الميزانية", {
                    busy = true; error = null; info = null
                    scope.launch {
                        try {
                            api.rpc("admin_set_budget", buildJsonObject {
                                put("p_month", month.trim())
                                put("p_cap_iqd", cap.toLongOrNull() ?: 0L)
                            })
                            info = "تم حفظ الميزانية"
                        } catch (e: Throwable) {
                            error = humanError(e)
                        } finally {
                            busy = false
                        }
                    }
                }, busy = busy)
                Text(
                    "عند بلوغ سقف الشهر تتوقف الطلبات الجديدة تلقائياً (يُفرض في قاعدة البيانات).",
                    color = Brand.Muted, fontSize = 11.sp,
                )
            }
        }
    }
}
