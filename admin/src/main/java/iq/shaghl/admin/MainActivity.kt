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
        session != null && admin == true -> AdminHome(session!!) { session = null; admin = null; saveRefresh(null) }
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
        Text("شغل - الإدارة", fontSize = 28.sp, color = Brand)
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
                when (step) {
                    0 -> run { val s = AdminApi.signIn(email, password); scope.launch(Dispatchers.Main) { onSession(s) } }
                    1 -> run { AdminApi.recover(email); step = 2; msg = "تم ارسال الرمز الى بريدك." }
                    else -> run {
                        val s = AdminApi.verifyRecovery(email, code)
                        AdminApi.setPassword(s.access, password)
                        scope.launch(Dispatchers.Main) { onSession(s) }
                    }
                }
            },
        ) { Text(if (busy) "..." else when (step) { 0 -> "دخول"; 1 -> "ارسال الرمز"; else -> "تعيين كلمة المرور والدخول" }) }
        if (step == 0) TextButton(onClick = { step = 1; msg = null }) { Text("نسيت او اريد تعيين كلمة مرور") }
        else TextButton(onClick = { step = 0; msg = null }) { Text("رجوع") }
    }
}

private val Tabs = listOf("لوحة التحكم", "البلاغات", "الوظائف", "المنشورات", "المستخدمون", "التوثيق")

@Composable
internal fun AdminHome(s: Session, onLogout: () -> Unit) {
    var tab by remember { mutableStateOf(0) }
    Column(Modifier.fillMaxSize().statusBarsPadding()) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("شغل - الإدارة (قراءة فقط)", fontSize = 18.sp, color = Brand, modifier = Modifier.weight(1f))
            TextButton(onClick = onLogout) { Text("خروج") }
        }
        ScrollableTabRow(selectedTabIndex = tab, edgePadding = 8.dp) {
            Tabs.forEachIndexed { i, t -> Tab(selected = tab == i, onClick = { tab = i }, text = { Text(t) }) }
        }
        when (tab) {
            0 -> Dashboard(s)
            1 -> DataList(s, "reports", "/reports?order=created_at.desc&limit=100&select=*", searchColumn = null) { r ->
                Row3("${r.opt("target")} • ${r.opt("reason")}".take(90), "${r.opt("created_at")}".take(16).replace("T", " "), "${r.opt("status")}".takeIf { it != "null" })
            }
            2 -> DataList(s, "jobs", "/jobs?order=created_at.desc&limit=100&select=*,companies(name),profiles!posted_by(full_name)", searchColumn = "title") { r ->
                val company = r.optJSONObject("companies")?.optString("name").orEmpty()
                val poster = r.optJSONObject("profiles")?.optString("full_name").orEmpty()
                Row3(r.optString("title"), listOf(company, poster).filter { it.isNotBlank() }.joinToString(" • "), if (r.optBoolean("is_active", true)) "فعّالة" else "غير فعّالة")
            }
            3 -> DataList(s, "posts", "/posts?order=created_at.desc&limit=100&select=*,profiles!posts_author_id_fkey(full_name)", searchColumn = "body") { r ->
                Row3(r.optString("body").take(80), r.optJSONObject("profiles")?.optString("full_name").orEmpty(), if (r.optBoolean("is_hidden", false)) "مخفي" else null)
            }
            4 -> DataList(s, "profiles", "/profiles?order=created_at.desc&limit=100&select=*", searchColumn = "full_name") { r ->
                Row3(r.optString("full_name").ifBlank { "(بدون اسم)" }, listOf(r.optString("account_type"), r.optString("profession")).filter { it.isNotBlank() && it != "null" }.joinToString(" • "), if (r.optBoolean("is_admin", false)) "ادمن" else null)
            }
            else -> Verification(s)
        }
    }
}

private class RowInfo(val title: String, val sub: String, val badge: String?)
private fun Row3(t: String, s: String, b: String?) = RowInfo(t, s, b)

@Composable
internal fun Dashboard(s: Session) {
    val items = listOf(
        Triple("المستخدمون", "profiles", ""), Triple("الشركات", "companies", ""),
        Triple("الوظائف", "jobs", ""), Triple("الوظائف الفعّالة", "jobs", "is_active=eq.true"),
        Triple("المنشورات", "posts", ""), Triple("المنشورات المخفية", "posts", "is_hidden=eq.true"),
        Triple("البلاغات", "reports", ""), Triple("طلبات التقديم", "applications", ""),
    )
    val counts = remember { mutableStateOf<List<Int>?>(null) }
    LaunchedEffect(Unit) { counts.value = withContext(Dispatchers.IO) { items.map { AdminApi.count(it.second, it.third, s.access) } } }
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
private fun DataList(s: Session, key: String, path: String, searchColumn: String?, row: (JSONObject) -> RowInfo) {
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
            rows = withContext(Dispatchers.IO) { AdminApi.listSafe(p, s.access) }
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
            rows!!.isEmpty() -> Text("لا توجد نتائج. (اذا كنت تتوقع بيانات، قد تمنعها صلاحيات RLS لهذا الحساب)", Modifier.padding(16.dp), color = MaterialTheme.colorScheme.onSurfaceVariant)
            else -> LazyColumn(Modifier.fillMaxSize()) {
                items(rows!!) { r ->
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
    detail?.let { DetailDialog(it) { detail = null } }
}

@Composable
private fun DetailDialog(o: JSONObject, onClose: () -> Unit) {
    AlertDialog(
        onDismissRequest = onClose,
        confirmButton = { TextButton(onClick = onClose) { Text("اغلاق") } },
        title = { Text("التفاصيل (قراءة فقط)") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                o.keys().forEach { k -> Text("$k: ${o.opt(k)}".take(400), fontSize = 13.sp) }
            }
        },
    )
}

@Composable
private fun Verification(s: Session) {
    var users by remember { mutableStateOf<List<JSONObject>?>(null) }
    var companies by remember { mutableStateOf<List<JSONObject>?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(Unit) {
        try {
            users = withContext(Dispatchers.IO) { AdminApi.listSafe("/profiles?order=created_at.desc&limit=100&select=*", s.access) }
            companies = withContext(Dispatchers.IO) { AdminApi.listSafe("/companies?order=created_at.desc&limit=100&select=*", s.access) }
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
                if (has) "التوثيق للقراءة فقط الآن. التفعيل والالغاء يحتاجان صلاحيات ادمن بقاعدة البيانات."
                else "عمود التوثيق (verified) غير موجود بعد في قاعدة البيانات. هذه الشاشة للقراءة فقط الآن، والتفعيل والالغاء بعد اضافة العمود والصلاحيات.",
                fontSize = 13.sp, modifier = Modifier.padding(12.dp),
            )
        }
        when {
            error != null -> Text(error!!, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(16.dp))
            users == null || companies == null -> Box(Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
            else -> LazyColumn(Modifier.fillMaxSize()) {
                item { Text("الحسابات (${users!!.size})", fontSize = 15.sp, color = Brand, modifier = Modifier.padding(16.dp, 12.dp, 16.dp, 4.dp)) }
                items(users!!) { r -> VRow(r.optString("full_name").ifBlank { "(بدون اسم)" }, r.optString("account_type"), flag(r)) { detail = r } }
                item { Text("الشركات (${companies!!.size})", fontSize = 15.sp, color = Brand, modifier = Modifier.padding(16.dp, 12.dp, 16.dp, 4.dp)) }
                items(companies!!) { r -> VRow(r.optString("name"), "", flag(r)) { detail = r } }
            }
        }
    }
    detail?.let { DetailDialog(it) { detail = null } }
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
