package iq.shaghl.admin

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import iq.shaghl.core.ui.ShaghlLanguage
import iq.shaghl.core.ui.ShaghlTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject

private val Brand = Color(0xFF0880BF)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = getSharedPreferences("admin", MODE_PRIVATE)
        setContent {
            ShaghlTheme(ShaghlLanguage.Arabic, darkTheme = false) {
                Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    AdminRoot(
                        savedRefresh = prefs.getString("rt", null),
                        saveRefresh = { prefs.edit().putString("rt", it).apply() },
                    )
                }
            }
        }
    }
}

@Composable
private fun AdminRoot(savedRefresh: String?, saveRefresh: (String?) -> Unit) {
    var session by remember { mutableStateOf<Session?>(null) }
    var admin by remember { mutableStateOf<Boolean?>(null) } // null = checking
    var booting by remember { mutableStateOf(savedRefresh != null) }
    var notice by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    suspend fun enter(s: Session) {
        val ok = withContext(Dispatchers.IO) { AdminApi.isAdmin(s.userId, s.access) }
        if (ok) { session = s; admin = true; saveRefresh(s.refresh) } else {
            session = null; admin = null; saveRefresh(null)
            notice = "هذا الحساب ليس ادمن. الدخول مرفوض."
        }
    }
    LaunchedEffect(Unit) {
        if (savedRefresh != null) {
            try { enter(withContext(Dispatchers.IO) { AdminApi.refresh(savedRefresh) }) } catch (e: Exception) { saveRefresh(null) }
            booting = false
        }
    }
    when {
        booting -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
        session != null && admin == true -> AdminHome(session!!, onSession = { session = it; saveRefresh(it.refresh) }) { session = null; admin = null; saveRefresh(null) }
        else -> LoginScreen(notice) { s -> scope.launch { enter(s) } }
    }
}

@Composable
internal fun LoginScreen(notice: String?, onSession: (Session) -> Unit) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var code by remember { mutableStateOf("") }
    var step by remember { mutableStateOf(0) } // 0 login, 1 email for reset, 2 code + new password
    var busy by remember { mutableStateOf(false) }
    var msg by remember { mutableStateOf(notice) }
    val scope = rememberCoroutineScope()
    fun run(block: () -> Unit) {
        busy = true; msg = null
        scope.launch {
            try { withContext(Dispatchers.IO) { block() } } catch (e: Exception) { msg = (e.message ?: "خطأ").take(160) }
            busy = false
        }
    }
    Column(Modifier.fillMaxSize().statusBarsPadding().padding(24.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.Center) {
        Text("تواصل - الإدارة", fontSize = 28.sp, color = Brand)
        Spacer(Modifier.height(4.dp))
        Text("دخول الادمن فقط", color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(24.dp))
        OutlinedTextField(email, { email = it.trim() }, label = { Text("البريد الإلكتروني") }, singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email), modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(10.dp))
        if (step == 2) {
            OutlinedTextField(code, { code = it.trim() }, label = { Text("الرمز من البريد") }, singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(10.dp))
        }
        if (step != 1) {
            OutlinedTextField(password, { password = it }, label = { Text(if (step == 2) "كلمة المرور الجديدة" else "كلمة المرور") }, singleLine = true,
                visualTransformation = PasswordVisualTransformation(), modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(16.dp))
        }
        msg?.let { Text(it, color = MaterialTheme.colorScheme.error); Spacer(Modifier.height(10.dp)) }
        Button(
            enabled = !busy && email.isNotBlank(),
            modifier = Modifier.fillMaxWidth(),
            onClick = {
                // v6: these are BLOCKING network calls; on the main thread they throw
                // NetworkOnMainThreadException and the app exits. Move them to IO and surface
                // failures in the form instead of crashing.
                busy = true; msg = null
                scope.launch(Dispatchers.IO) {
                    try {
                        when (step) {
                            0 -> { val s = AdminApi.signIn(email, password); withContext(Dispatchers.Main) { onSession(s) } }
                            1 -> { AdminApi.recover(email); withContext(Dispatchers.Main) { step = 2; msg = "تم ارسال الرمز الى بريدك." } }
                            else -> {
                                val s = AdminApi.verifyRecovery(email, code)
                                AdminApi.setPassword(s.access, password)
                                withContext(Dispatchers.Main) { onSession(s) }
                            }
                        }
                    } catch (e: Exception) {
                        withContext(Dispatchers.Main) { msg = (e.message ?: "فشل").take(200) }
                    } finally {
                        withContext(Dispatchers.Main) { busy = false }
                    }
                }
            },
        ) { Text(if (busy) "..." else when (step) { 0 -> "دخول"; 1 -> "ارسال الرمز"; else -> "تعيين كلمة المرور والدخول" }) }
        if (step == 0) TextButton(onClick = { step = 1; msg = null }) { Text("نسيت او اريد تعيين كلمة مرور") }
        else TextButton(onClick = { step = 0; msg = null }) { Text("رجوع") }
    }
}

private val Tabs = listOf("لوحة التحكم", "البلاغات", "الوظائف", "المنشورات", "المستخدمون", "التوثيق")

/** v5 (Younis): an expired/invalidated access token must NEVER drop the admin to the login
 *  screen. Any ApiError that looks like a 401 refreshes the session once and retries. Only a
 *  failed REFRESH (invalid_grant) is a real logout, and the login screen shows why. */
internal suspend fun <T> withAuth(s: Session, onSession: (Session) -> Unit, block: (String) -> T): T {
    try {
        return block(s.access)
    } catch (e: ApiError) {
        val m = e.message.orEmpty()
        if (!e.code.contains("401") && !m.contains("401") && !m.contains("JWT", ignoreCase = true)) throw e
        val ns = withContext(Dispatchers.IO) { AdminApi.refresh(s.refresh) }
        onSession(ns)
        return block(ns.access)
    }
}

@Composable
internal fun AdminHome(s0: Session, onSession: (Session) -> Unit = {}, onLogout: () -> Unit) {
    // v5: keep the live session in state so a 401-refresh replaces it for every later call.
    var s by remember { mutableStateOf(s0) }
    var tab by remember { mutableStateOf(0) }
    Column(Modifier.fillMaxSize().statusBarsPadding()) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("تواصل - الإدارة", fontSize = 18.sp, color = Brand, modifier = Modifier.weight(1f))
            TextButton(onClick = onLogout) { Text("خروج") }
        }
        ScrollableTabRow(selectedTabIndex = tab, edgePadding = 4.dp) {
            Tabs.forEachIndexed { i, t -> Tab(selected = tab == i, onClick = { tab = i }, text = { Text(t, fontSize = 14.sp, maxLines = 1, softWrap = false) }) }
        }
        val onSession2: (Session) -> Unit = { s = it; onSession(it) }
        when (tab) {
            0 -> Dashboard(s, onSession2)
            1 -> DataList(s, "reports", "/reports?order=created_at.desc&limit=100&select=*", searchColumn = null, onSession = onSession2, acts = { r -> reportActs(r) }) { r -> reportRow(r) }
            2 -> DataList(s, "jobs", "/jobs?order=created_at.desc&limit=100&select=*,companies(name),profiles!posted_by(full_name)", searchColumn = "title", onSession = onSession2, acts = { r -> jobActs(r) }) { r -> jobRow(r) }
            3 -> DataList(s, "posts", "/posts?order=created_at.desc&limit=100&select=*,profiles!posts_author_id_fkey(full_name)", searchColumn = "body", onSession = onSession2, acts = { r -> postActs(r) }) { r -> postRow(r) }
            4 -> DataList(s, "profiles", "/profiles?order=created_at.desc&limit=100&select=*", searchColumn = "full_name", onSession = onSession2, acts = { r -> userActs(s, r, false) }) { r -> profileRow(r) }
            else -> Verification(s, onSession2)
        }
    }
}

internal class RowInfo(val title: String, val sub: String, val badge: String?)
private fun Row3(t: String, s: String, b: String?) = RowInfo(t, s, b)

/** v7: row mapping extracted so tests can feed rows with missing/JSONObject.NULL fields.
 *  opt() on a NULL value returns JSONObject.NULL, whose toString is "null" - normalize to "". */
private fun js(v: Any?): String = if (v == null || v === JSONObject.NULL) "" else v.toString()
internal fun reportRow(r: JSONObject) =
    Row3("${js(r.opt("target"))} • ${js(r.opt("reason"))}".take(90), js(r.opt("created_at")).take(16).replace("T", " "), js(r.opt("status")).ifBlank { null })
internal fun jobRow(r: JSONObject): RowInfo {
    val company = r.optJSONObject("companies")?.optString("name").orEmpty()
    val poster = r.optJSONObject("profiles")?.optString("full_name").orEmpty()
    return Row3(js(r.opt("title")), listOf(company, poster).filter { it.isNotBlank() && it != "null" }.joinToString(" • "), if (r.optBoolean("is_active", true)) "فعّالة" else "غير فعّالة")
}
internal fun postRow(r: JSONObject) =
    Row3(js(r.opt("body")).take(80), r.optJSONObject("profiles")?.optString("full_name").orEmpty(), if (r.optBoolean("is_hidden", false)) "مخفي" else null)
internal fun profileRow(r: JSONObject) =
    Row3(js(r.opt("full_name")).ifBlank { "(بدون اسم)" }, listOf(js(r.opt("account_type")), js(r.opt("profession"))).filter { it.isNotBlank() }.joinToString(" • "), listOfNotNull(if (r.optBoolean("is_suspended", false)) "محظور" else null, if (r.optBoolean("is_verified", false)) "موثّق" else null).joinToString(" ").ifBlank { null })

@Composable
internal fun Dashboard(s: Session, onSession: (Session) -> Unit = {}) {
    val items = listOf(
        Triple("المستخدمون", "profiles", ""), Triple("الشركات", "companies", ""),
        Triple("الوظائف", "jobs", ""), Triple("الوظائف الفعّالة", "jobs", "is_active=eq.true"),
        Triple("المنشورات", "posts", ""), Triple("المنشورات المخفية", "posts", "is_hidden=eq.true"),
        Triple("البلاغات", "reports", ""), Triple("طلبات التقديم", "applications", ""),
    )
    val counts = remember { mutableStateOf<List<Int>?>(null) }
    // v6: an uncaught exception inside a LaunchedEffect crashes the whole app; never let a
    // counts refresh kill the session (suspected root of "the app exits" reports).
    LaunchedEffect(Unit) {
        try {
            counts.value = withContext(Dispatchers.IO) { items.map { withAuth(s, onSession) { tok -> AdminApi.count(it.second, it.third, tok) } } }
        } catch (e: Exception) { /* keep the dashboard; counts stay null */ }
    }
    Column(Modifier.fillMaxSize().padding(16.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        items.forEachIndexed { i, it ->
            val c = counts.value?.get(i)
            Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f), modifier = Modifier.fillMaxWidth()) {
                Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(it.first, modifier = Modifier.weight(1f), fontSize = 16.sp)
                    Text(when { c == null -> "..."; c < 0 -> "غير متاح"; else -> c.toString() }, fontSize = 22.sp, color = Brand)
                }
            }
        }
        Text("\"غير متاح\" = الجدول غير مقروء بصلاحيات هذا الحساب (RLS) او غير موجود.", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun DataList(s: Session, key: String, path: String, searchColumn: String?, onSession: (Session) -> Unit = {}, acts: (JSONObject) -> List<Act> = { emptyList() }, row: (JSONObject) -> RowInfo) {
    var query by remember(key) { mutableStateOf("") }
    var rows by remember(key) { mutableStateOf<List<JSONObject>?>(null) }
    var error by remember(key) { mutableStateOf<String?>(null) }
    var reload by remember(key) { mutableStateOf(0) }
    var detail by remember { mutableStateOf<JSONObject?>(null) }
    LaunchedEffect(key, reload, query) {
        rows = null; error = null
        if (query.isNotBlank()) kotlinx.coroutines.delay(400)
        try {
            val p = if (searchColumn != null && query.isNotBlank()) {
                val enc = java.net.URLEncoder.encode(query.trim(), "UTF-8").replace("+", "%20")
                "$path&$searchColumn=ilike.*$enc*"
            } else path
            rows = withContext(Dispatchers.IO) { withAuth(s, onSession) { AdminApi.listSafe(p, it) } }
        } catch (e: Exception) { error = (e.message ?: "تعذر التحميل").take(200) }
    }
    Column(Modifier.fillMaxSize()) {
        if (searchColumn != null) OutlinedTextField(query, { query = it }, singleLine = true, placeholder = { Text("بحث") },
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp))
        when {
            error != null -> Column(Modifier.padding(16.dp)) {
                Text(error!!, color = MaterialTheme.colorScheme.error)
                TextButton(onClick = { reload++ }) { Text("اعادة المحاولة") }
            }
            rows == null -> Box(Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
            else -> {
                // v7 crash fix (his log: NullPointerException at items(rows!!) right after an
                // action): LazyColumn runs this content LATER, during its own layout. If the
                // post-action reload has already reset rows to null, rows!! explodes. Capture the
                // list in a local val - the lazy pass then reads the immutable snapshot.
                val list = rows.orEmpty()
                if (list.isEmpty()) Text("لا توجد نتائج. (اذا كنت تتوقع بيانات، قد تمنعها صلاحيات RLS لهذا الحساب)", Modifier.padding(16.dp), color = MaterialTheme.colorScheme.onSurfaceVariant)
                else LazyColumn(Modifier.fillMaxSize()) {
                items(list) { r ->
                    val info = row(r)
                    Column(Modifier.fillMaxWidth().clickable { detail = r }.padding(horizontal = 16.dp, vertical = 10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(info.title, fontSize = 16.sp, modifier = Modifier.weight(1f), maxLines = 2)
                            info.badge?.let { Text(it, fontSize = 12.sp, color = Brand, modifier = Modifier.background(Brand.copy(alpha = 0.1f), RoundedCornerShape(50)).padding(horizontal = 8.dp, vertical = 2.dp)) }
                        }
                        if (info.sub.isNotBlank()) Text(info.sub, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))
                }
                }
            }
        }
    }
    detail?.let { DetailDialog(s, it, acts(it), onSession = onSession, onClose = { detail = null }) { detail = null; reload++ } }
}

internal class Act(val label: String, val confirm: String?, val confirmLabel: String = "تأكيد", val run: (String) -> Unit)

internal fun patchAct(label: String, table: String, r: JSONObject, body: JSONObject, confirm: String? = null, s: Session? = null) =
    Act(label, confirm) { tok -> AdminApi.patch(table, r.optString("id"), body, tok) }
internal fun deleteAct(label: String, table: String, r: JSONObject) =
    Act(label, "حذف نهائي لا يمكن التراجع عنه. متأكد؟") { tok -> AdminApi.delete(table, r.optString("id"), tok) }

private fun now(): String = java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", java.util.Locale.US).apply { timeZone = java.util.TimeZone.getTimeZone("UTC") }.format(java.util.Date())
private fun verifyActs(table: String, r: JSONObject, s: Session): List<Act> =
    if (r.optBoolean("is_verified", false)) listOf(patchAct("الغاء التوثيق", table, r, JSONObject().put("is_verified", false).put("verified_by", JSONObject.NULL).put("verified_at", JSONObject.NULL)))
    else listOf(patchAct("توثيق", table, r, JSONObject().put("is_verified", true).put("verified_by", s.userId).put("verified_at", now())))
private fun suspendActs(table: String, r: JSONObject): List<Act> =
    if (r.optBoolean("is_suspended", false)) listOf(patchAct("الغاء الحظر", table, r, JSONObject().put("is_suspended", false)))
    else listOf(Act("حظر", "حظر هذا الحساب؟ يمكن الغاء الحظر لاحقا.") { tok -> AdminApi.patch(table, r.optString("id"), JSONObject().put("is_suspended", true), tok) })
/** v4: permanent account deletion via the admin_delete_user RPC (backend-approved dialog text). */
internal fun deleteUserAct(r: JSONObject) =
    Act("حذف الحساب", "متأكد؟ الحذف نهائي ولا يرجع", confirmLabel = "حذف") { tok -> AdminApi.deleteUser(r.optString("id"), tok) }
internal fun userActs(s: Session, r: JSONObject, verifyOnly: Boolean): List<Act> =
    verifyActs("profiles", r, s) + if (verifyOnly) emptyList() else suspendActs("profiles", r) + deleteUserAct(r)
private fun companyActs(r: JSONObject, s: Session): List<Act> = verifyActs("companies", r, s) + suspendActs("companies", r)
internal fun reportActs(r: JSONObject): List<Act> = listOf("in_review" to "قيد المراجعة", "resolved" to "تمت المعالجة", "dismissed" to "رفض البلاغ")
    .filter { it.first != r.optString("status") }.map { (st, l) -> patchAct(l, "reports", r, JSONObject().put("status", st)) }
internal fun jobActs(r: JSONObject): List<Act> =
    (if (r.optBoolean("is_active", true)) listOf(patchAct("اخفاء (تعطيل)", "jobs", r, JSONObject().put("is_active", false))) else listOf(patchAct("اظهار (تفعيل)", "jobs", r, JSONObject().put("is_active", true)))) + deleteAct("حذف", "jobs", r)
internal fun postActs(r: JSONObject): List<Act> =
    (if (r.optBoolean("is_hidden", false)) listOf(patchAct("اظهار", "posts", r, JSONObject().put("is_hidden", false))) else listOf(patchAct("اخفاء", "posts", r, JSONObject().put("is_hidden", true)))) + deleteAct("حذف", "posts", r)

/** Action buttons of the detail dialog, extracted so tests can render them (dialogs don't render). */
@Composable
internal fun DetailActions(acts: List<Act>, busy: Boolean, msg: String?, onPick: (Act) -> Unit) {
    acts.forEach { a ->
        Button(onClick = { onPick(a) }, enabled = !busy, modifier = Modifier.fillMaxWidth()) { Text(a.label) }
    }
    if (busy) LinearProgressIndicator(Modifier.fillMaxWidth())
    msg?.let { Text(it, color = MaterialTheme.colorScheme.error, fontSize = 13.sp) }
}

@Composable
internal fun DetailDialog(s: Session, o: JSONObject, acts: List<Act>, onSession: (Session) -> Unit = {}, onClose: () -> Unit, onDone: () -> Unit) {
    var pending by remember { mutableStateOf<Act?>(null) }
    var busy by remember { mutableStateOf(false) }
    var msg by remember { mutableStateOf<String?>(null) }
    val scope = androidx.compose.runtime.rememberCoroutineScope()
    fun exec(a: Act) {
        busy = true; msg = null
        scope.launch {
            try { withContext(Dispatchers.IO) { withAuth(s, onSession) { a.run(it) } }; onDone() }
            catch (e: Exception) { msg = (e.message ?: "فشل").take(200); busy = false }
        }
    }
    AlertDialog(
        onDismissRequest = { if (!busy) onClose() },
        confirmButton = { TextButton(onClick = onClose, enabled = !busy) { Text("اغلاق") } },
        title = { Text("التفاصيل") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                DetailActions(acts, busy, msg) { a -> if (a.confirm != null) pending = a else exec(a) }
                o.keys().forEach { k -> Text("$k: ${o.opt(k)}".take(400), fontSize = 13.sp) }
            }
        },
    )
    pending?.let { a ->
        AlertDialog(
            onDismissRequest = { pending = null },
            title = { Text(a.label) }, text = { Text(a.confirm.orEmpty()) },
            confirmButton = { TextButton(onClick = { pending = null; exec(a) }) { Text(a.confirmLabel, color = MaterialTheme.colorScheme.error) } },
            dismissButton = { TextButton(onClick = { pending = null }) { Text("الغاء") } },
        )
    }
}

@Composable
private fun Verification(s: Session, onSession: (Session) -> Unit = {}) {
    var users by remember { mutableStateOf<List<JSONObject>?>(null) }
    var companies by remember { mutableStateOf<List<JSONObject>?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    var reload by remember { mutableStateOf(0) }
    LaunchedEffect(reload) {
        try {
            users = withContext(Dispatchers.IO) { withAuth(s, onSession) { AdminApi.listSafe("/profiles?order=created_at.desc&limit=100&select=*", it) } }
            companies = withContext(Dispatchers.IO) { withAuth(s, onSession) { AdminApi.listSafe("/companies?order=created_at.desc&limit=100&select=*", it) } }
        } catch (e: Exception) { error = (e.message ?: "تعذر التحميل").take(200) }
    }
    fun flag(o: JSONObject): Boolean? = when {
        o.has("is_verified") -> o.optBoolean("is_verified")
        o.has("verified") -> o.optBoolean("verified")
        else -> null
    }
    var detail by remember { mutableStateOf<JSONObject?>(null) }
    Column(Modifier.fillMaxSize()) {
        val sample = users?.firstOrNull()
        val has = sample != null && flag(sample) != null
        Surface(color = Brand.copy(alpha = 0.08f), modifier = Modifier.fillMaxWidth()) {
            Text(
                if (has) "اضغط على حساب او شركة للتوثيق او الغاء التوثيق."
                else "عمود التوثيق (is_verified) غير ظاهر في البيانات. هذه الشاشة للقراءة فقط الآن.",
                fontSize = 13.sp, modifier = Modifier.padding(12.dp),
            )
        }
        when {
            error != null -> Text(error!!, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(16.dp))
            users == null || companies == null -> Box(Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
            else -> {
                // v7: same lazy-list race as DataList - capture immutable snapshots.
                val u = users.orEmpty()
                val c = companies.orEmpty()
                LazyColumn(Modifier.fillMaxSize()) {
                item { Text("الحسابات (${u.size})", fontSize = 15.sp, color = Brand, modifier = Modifier.padding(16.dp, 12.dp, 16.dp, 4.dp)) }
                items(u) { r -> VRow(r.optString("full_name").ifBlank { "(بدون اسم)" }, r.optString("account_type"), flag(r)) { detail = r } }
                item { Text("الشركات (${c.size})", fontSize = 15.sp, color = Brand, modifier = Modifier.padding(16.dp, 12.dp, 16.dp, 4.dp)) }
                items(c) { r -> VRow(r.optString("name"), "", flag(r)) { detail = r } }
                }
            }
        }
    }
    detail?.let { r -> DetailDialog(s, r, if (r.has("full_name")) userActs(s, r, true) else companyActs(r, s), onSession = onSession, onClose = { detail = null }) { detail = null; reload++ } }
}

@Composable
private fun VRow(title: String, sub: String, verified: Boolean?, onClick: () -> Unit) {
    Column(Modifier.fillMaxWidth().clickable(onClick = onClick).padding(horizontal = 16.dp, vertical = 10.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(title, fontSize = 16.sp, modifier = Modifier.weight(1f), maxLines = 1)
            Text(when (verified) { true -> "موثّق"; false -> "غير موثّق"; null -> "لا يوجد عمود" }, fontSize = 12.sp, color = if (verified == true) Brand else MaterialTheme.colorScheme.onSurfaceVariant)
        }
        if (sub.isNotBlank() && sub != "null") Text(sub, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
    HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))
}
