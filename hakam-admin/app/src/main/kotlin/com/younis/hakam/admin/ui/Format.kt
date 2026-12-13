package com.younis.hakam.admin.ui

import com.younis.hakam.admin.data.ApiException
import java.time.Instant
import java.time.OffsetDateTime
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Locale

/** Baghdad is UTC+3 all year (Iraq dropped daylight saving in 2015). */
val BAGHDAD: ZoneOffset = ZoneOffset.ofHours(3)

private val SHORT = DateTimeFormatter.ofPattern("dd/MM HH:mm", Locale.US)
private val LONG = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm", Locale.US)

fun isoToDisplay(iso: String?): String {
    if (iso.isNullOrBlank()) return "—"
    return runCatching { OffsetDateTime.parse(iso).atZoneSameInstant(BAGHDAD).format(SHORT) }.getOrElse { iso }
}

fun isoToDisplayFull(iso: String?): String {
    if (iso.isNullOrBlank()) return "—"
    return runCatching { OffsetDateTime.parse(iso).atZoneSameInstant(BAGHDAD).format(LONG) }.getOrElse { iso }
}

/** "2026-12-20 19:30" (Baghdad wall clock) -> ISO instant, or null when the text is not a valid date. */
fun baghdadTextToIso(text: String): String? {
    val t = text.trim().replace('T', ' ')
    return runCatching {
        val date = t.substring(0, 10)
        val time = if (t.length >= 16) t.substring(11, 16) else "00:00"
        OffsetDateTime.parse("${date}T${time}:00+03:00").toInstant().toString()
    }.getOrNull()
}

fun isoToBaghdadText(iso: String?): String {
    if (iso.isNullOrBlank()) return ""
    return runCatching {
        OffsetDateTime.parse(iso).atZoneSameInstant(BAGHDAD)
            .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm", Locale.US))
    }.getOrElse { "" }
}

fun baghdadToday(): String =
    Instant.now().atOffset(BAGHDAD).format(DateTimeFormatter.ofPattern("yyyy-MM-dd", Locale.US))

fun baghdadMonthStart(): String =
    Instant.now().atOffset(BAGHDAD).format(DateTimeFormatter.ofPattern("yyyy-MM-01", Locale.US))

fun num(value: Long?): String = value?.let { String.format(Locale.US, "%,d", it) } ?: "0"

fun iqd(value: Long?): String = num(value) + " د.ع"

fun percent(fraction: Double?): String =
    if (fraction == null || fraction.isNaN()) "—" else String.format(Locale.US, "%.1f%%", fraction * 100)

/** Arabic messages for the errors the server functions actually raise. */
fun humanError(e: Throwable): String {
    if (e is ApiException) {
        val code = e.code ?: ""
        val msg = e.serverMessage ?: ""
        if (code == "42501" || msg == "forbidden") return "غير مصرّح: هذا الحساب ليس مشرفاً"
        if (msg == "not_authenticated") return "انتهت الجلسة، سجّل الدخول من جديد"
        val known = mapOf(
            "reason_required" to "اكتب سبباً واضحاً (5 أحرف على الأقل للمباريات، 3 للمستخدمين)",
            "user_not_found" to "المستخدم غير موجود",
            "cannot_moderate_self" to "لا يمكنك إيقاف حسابك أنت",
            "until_must_be_future" to "تاريخ انتهاء الإيقاف يجب أن يكون في المستقبل",
            "bad_status" to "حالة غير معروفة",
            "bad_delta" to "قيمة النقاط غير صحيحة (من 1 إلى 10000، موجبة أو سالبة)",
            "balance_would_go_negative" to "الخصم أكبر من رصيد المستخدم",
            "fixture_not_found" to "المباراة غير موجودة",
            "not_manual_fixture" to "هذه المباراة تأتي من مزوّد البيانات تلقائياً ولا يمكن تعديلها يدوياً",
            "match_already_started" to "المباراة بدأت ولا يمكن تعديلها",
            "result_before_kickoff" to "لا يمكن إدخال النتيجة قبل بداية المباراة",
            "same_team" to "لا يمكن أن يكون الفريقان نفس الفريق",
            "league_not_manual" to "اختر دورياً يدوياً (مُضافاً من اللوحة)",
            "teams_locked_has_predictions" to "لا يمكن تغيير الفريقين بعد وجود توقعات",
            "has_predictions_cancel_instead" to "المباراة عليها توقعات: لا يمكن حذفها، استخدم الإلغاء بدلاً من ذلك",
            "has_history_cancel_instead" to "للمباراة سجل نتائج/نقاط: استخدم الإلغاء بدلاً من الحذف",
            "kickoff_must_be_future" to "موعد المباراة يجب أن يكون في المستقبل (بعد 10 دقائق على الأقل)",
            "fixture_exists" to "هذه المباراة موجودة مسبقاً",
            "already_scored" to "النتيجة معتمدة مسبقاً، استخدم تصحيح النتيجة",
            "second_entry_too_soon" to "التأكيد الثاني من نفس المشرف يحتاج انتظار 10 دقائق بعد الإدخال الأول",
            "result_not_confirmed" to "النتيجة غير معتمدة بعد",
            "bad_amount" to "مبلغ غير صحيح",
            "bad_points_cost" to "عدد نقاط غير صحيح",
            "tier_not_found" to "الفئة غير موجودة",
            "tier_exists" to "توجد فئة بنفس المبلغ والنقاط",
            "bad_transition" to "لا يمكن نقل الطلب لهذه الحالة",
            "paid_reference_required" to "اكتب رقم مرجع الدفع/الشحن",
            "claim_not_found" to "الطلب غير موجود",
            "audience_empty" to "لا يوجد مستخدمون ضمن هذه الفئة",
            "min_points_required" to "حدّد الحد الأدنى للنقاط",
            "bad_audience" to "فئة غير معروفة",
            "unknown_setting" to "إعداد غير معروف",
            "announcement_not_found" to "الرسالة غير موجودة",
            "invalid_credentials" to "البريد أو كلمة المرور غير صحيحة",
            "email_not_confirmed" to "البريد غير مؤكد",
            "user_already_exists" to "هذا البريد مسجّل مسبقاً",
        )
        known[msg]?.let { return it }
        if (msg.isNotBlank()) return "حدث خطأ: $msg"
        return "حدث خطأ (HTTP ${e.status})"
    }
    val m = e.message ?: ""
    if (m.contains("Unable to resolve host") || m.contains("Failed to connect") || m.contains("timeout", true))
        return "تعذّر الاتصال بالخادم. تحقق من الإنترنت."
    return m.ifBlank { "خطأ غير متوقع" }
}
