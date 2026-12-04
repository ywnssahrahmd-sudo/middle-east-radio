package iq.shaghl.shaghl.dev

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.border
import androidx.compose.ui.draw.rotate
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

// ---------------------------------------------------------------------------
// 4t: Messages tab, Messenger-style. LOCAL ONLY for now: conversations live in this
// device's SharedPreferences. There is no messages backend yet (no Supabase table, no
// realtime, no push), so nothing here talks to a server.
// ---------------------------------------------------------------------------

private object MT {
    const val title = "الرسائل"
    const val search = "بحث"
    const val empty = "لا توجد رسائل بعد"
    const val online = "متصل الآن"
    const val offline = "غير متصل"
    const val typing = "يكتب..."
    const val hint = "اكتب رسالة..."
    const val today = "اليوم"
    const val reply = "رد"
    const val copy = "نسخ"
    const val delete = "حذف"
    const val deleted = "تم حذف الرسالة"
    const val you = "أنت"
    const val activeNow = "نشط الآن"
}

class JobCardInfo(val title: String, val company: String, val city: String)

class ChatMessage(
    val id: String,
    val dbId: Long?,
    val mine: Boolean,
    text: String,
    val time: Long,
    status: Int = 0, // 0 sent, 1 delivered, 2 seen
    val replyToId: String? = null,
    reaction: String? = null,
    deleted: Boolean = false,
    failed: Boolean = false,
) {
    var text by mutableStateOf(text)
    var status by mutableIntStateOf(status)
    var reaction by mutableStateOf(reaction)
    var deleted by mutableStateOf(deleted)
    var failed by mutableStateOf(failed)
}

class Conversation(
    val id: String,
    val peerId: String,
    name: String,
    avatarUrl: String?,
    verified: Boolean,
    online: Boolean,
    unread: Int,
    val jobId: String? = null,
    job: JobCardInfo? = null,
    var lastMessageAt: Long = 0L,
) {
    var name by mutableStateOf(name)
    var avatarUrl by mutableStateOf(avatarUrl)
    var verified by mutableStateOf(verified)
    var online by mutableStateOf(online)
    var unread by mutableIntStateOf(unread)
    var job by mutableStateOf(job)
    val messages = mutableStateListOf<ChatMessage>()
    var typing by mutableStateOf(false)
    var typingExpiry: kotlinx.coroutines.Job? = null
    val last: ChatMessage? get() = messages.lastOrNull()
    val sortKey: Long get() = last?.time ?: lastMessageAt
}

private fun statusInt(s: String) = when (s) { "seen" -> 2; "delivered" -> 1; else -> 0 }

/**
 * 4u: real Supabase-backed store. Configure once per signed-in session from MainShell.
 * REST for data, Realtime (postgres changes + private conv:<id> channels) for live updates,
 * with a slow polling fallback because the websocket is not yet verified on a real device.
 */
object MessagesStore : iq.shaghl.shaghl.dev.data.RealtimeListener {
    val conversations = mutableStateListOf<Conversation>()
    var error by mutableStateOf<String?>(null)
    var listLoaded by mutableStateOf(false)
    var activeConvId: String? = null
    val totalUnread: Int get() = conversations.sumOf { it.unread }

    private var backend: iq.shaghl.shaghl.dev.data.MessagesBackend? = null
    private var me: String = ""
    private var scope: kotlinx.coroutines.CoroutineScope? = null
    private var gateway: iq.shaghl.shaghl.dev.data.RealtimeGateway? = null
    private var pollJob: kotlinx.coroutines.Job? = null
    private var lastTypingSent = 0L
    private var tmpCounter = 0L
    var pollIntervalMs = 12_000L

    fun configure(
        myId: String,
        backend: iq.shaghl.shaghl.dev.data.MessagesBackend,
        scope: kotlinx.coroutines.CoroutineScope,
        realtime: ((iq.shaghl.shaghl.dev.data.RealtimeListener) -> iq.shaghl.shaghl.dev.data.RealtimeGateway)? = null,
        poll: Boolean = true,
    ) {
        reset()
        this.me = myId
        this.backend = backend
        this.scope = scope
        gateway = realtime?.invoke(this)
        (gateway as? iq.shaghl.shaghl.dev.data.RealtimeClient)?.start()
        scope.launch { loadList() }
        if (poll) pollJob = scope.launch {
            var tick = 0
            while (true) {
                delay(pollIntervalMs)
                tick++
                val active = activeConvId?.let { id -> conversations.firstOrNull { it.id == id } }
                if (active != null) refreshThread(active)
                if (active == null || tick % 2 == 0) loadList()
            }
        }
    }

    fun reset() {
        pollJob?.cancel(); pollJob = null
        gateway?.close(); gateway = null
        backend = null; scope = null
        conversations.clear(); error = null; listLoaded = false; activeConvId = null
    }

    fun find(id: String) = conversations.firstOrNull { it.id == id }

    private fun describe(e: Throwable): String = when {
        e is iq.shaghl.shaghl.dev.data.MessagesException -> startError(e.code)
        e is iq.shaghl.shaghl.dev.data.HttpException -> "تعذر الاتصال بالخادم (${e.code})"
        else -> "تعذر الاتصال بالخادم"
    }

    fun startError(code: String) = when (code) {
        "blocked" -> "لا يمكن مراسلة هذا المستخدم"
        "not_job_participants" -> "يمكنك المراسلة بعد التقديم على الوظيفة"
        "job_not_found" -> "الوظيفة غير موجودة"
        "user_not_found", "invalid_user" -> "المستخدم غير موجود"
        "not_authenticated" -> "سجّل الدخول من جديد"
        else -> "تعذر بدء المحادثة"
    }

    suspend fun loadList() {
        val b = backend ?: return
        try {
            val convs = b.conversations()
            val peers = b.peers(convs.map { it.other(me) }.distinct()).associateBy { it.id }
            val recent = b.recentMessages(200)
            val unread = b.unreadCounts(me)
            if (backend !== b) return
            val lastByConv = LinkedHashMap<String, iq.shaghl.shaghl.dev.data.DbMessage>()
            recent.forEach { if (!lastByConv.containsKey(it.conversationId)) lastByConv[it.conversationId] = it }
            convs.forEach { dc ->
                val peer = peers[dc.other(me)]
                val existing = find(dc.id)
                val c = existing ?: Conversation(
                    dc.id, dc.other(me), peer?.name?.ifBlank { null } ?: "مستخدم", peer?.avatarUrl,
                    peer?.accountType == "employer", false, 0, dc.jobId, null, dc.lastMessageAt,
                ).also { conversations.add(it) }
                if (peer != null) {
                    c.name = peer.name.ifBlank { c.name }; c.avatarUrl = peer.avatarUrl; c.verified = peer.accountType == "employer"
                }
                c.lastMessageAt = dc.lastMessageAt
                c.unread = if (activeConvId == c.id) 0 else (unread[dc.id] ?: 0)
                lastByConv[dc.id]?.let { mergeInto(c, listOf(it)) }
                gateway?.joinConversation(dc.id)
                if (c.job == null && c.jobId != null) scope?.launch {
                    try { b.job(c.jobId)?.let { j -> c.job = JobCardInfo(j.title, j.company, j.city) } } catch (_: Exception) { }
                }
                // Anything that reached me but is still "sent" is now delivered.
                if (recent.any { it.conversationId == dc.id && it.senderId != me && it.status == "sent" } && activeConvId != dc.id) {
                    scope?.launch { try { b.markIncoming(dc.id, me, "delivered") } catch (_: Exception) { } }
                }
            }
            conversations.sortByDescending { it.sortKey }
            listLoaded = true
            error = null
        } catch (e: Exception) {
            if (!listLoaded) error = describe(e)
        }
    }

    private fun mergeInto(c: Conversation, list: List<iq.shaghl.shaghl.dev.data.DbMessage>) {
        list.forEach { dm ->
            val key = dm.id.toString()
            val ex = c.messages.firstOrNull { it.id == key }
            if (ex != null) {
                ex.status = maxOf(ex.status, statusInt(dm.status))
                ex.reaction = dm.reaction
                if (dm.deleted) { ex.deleted = true; ex.text = "" }
            } else {
                val m = ChatMessage(
                    key, dm.id, dm.senderId == me, dm.body, dm.createdAt, statusInt(dm.status),
                    dm.replyToId?.toString(), dm.reaction, dm.deleted,
                )
                val idx = c.messages.indexOfFirst { it.time > m.time }
                if (idx < 0) c.messages.add(m) else c.messages.add(idx, m)
            }
        }
    }

    suspend fun openThread(c: Conversation) {
        activeConvId = c.id
        c.unread = 0
        refreshThread(c)
    }

    fun closeThread(c: Conversation) {
        if (activeConvId == c.id) activeConvId = null
        stopTyping(c)
    }

    suspend fun refreshThread(c: Conversation) {
        val b = backend ?: return
        try {
            val msgs = b.thread(c.id)
            mergeInto(c, msgs)
            markSeen(c)
            error = null
        } catch (e: Exception) {
            if (c.messages.isEmpty()) error = describe(e)
        }
    }

    private fun markSeen(c: Conversation) {
        val b = backend ?: return
        val unseen = c.messages.filter { !it.mine && it.status < 2 }
        c.unread = 0
        if (unseen.isEmpty()) return
        unseen.forEach { it.status = 2 }
        scope?.launch { try { b.markIncoming(c.id, me, "seen") } catch (_: Exception) { } }
    }

    fun send(c: Conversation, text: String, replyTo: ChatMessage?) {
        val body = text.trim()
        if (body.isEmpty()) return
        val tmp = ChatMessage("tmp-${++tmpCounter}", null, true, body, System.currentTimeMillis(), replyToId = replyTo?.id)
        c.messages.add(tmp)
        stopTyping(c)
        dispatchSend(c, tmp, replyTo?.dbId)
    }

    private fun dispatchSend(c: Conversation, tmp: ChatMessage, replyDbId: Long?) {
        val b = backend ?: return
        scope?.launch {
            try {
                val dm = b.send(c.id, me, tmp.text, replyDbId)
                val key = dm.id.toString()
                val i = c.messages.indexOf(tmp)
                if (c.messages.any { it.id == key }) {
                    if (i >= 0) c.messages.removeAt(i)
                } else if (i >= 0) {
                    c.messages[i] = ChatMessage(key, dm.id, true, dm.body, dm.createdAt, statusInt(dm.status), dm.replyToId?.toString(), dm.reaction, dm.deleted)
                }
                c.lastMessageAt = dm.createdAt
                conversations.sortByDescending { it.sortKey }
                error = null
            } catch (e: Exception) {
                tmp.failed = true
                error = describe(e)
            }
        }
    }

    fun retry(c: Conversation, m: ChatMessage) {
        if (!m.failed) return
        m.failed = false
        val replyDb = m.replyToId?.let { id -> c.messages.firstOrNull { it.id == id }?.dbId }
        dispatchSend(c, m, replyDb)
    }

    fun react(m: ChatMessage, emoji: String) {
        val id = m.dbId ?: return
        val b = backend ?: return
        val old = m.reaction
        val new = if (old == emoji) null else emoji
        m.reaction = new
        scope?.launch { try { b.react(id, new) } catch (e: Exception) { m.reaction = old; error = describe(e) } }
    }

    fun delete(m: ChatMessage) {
        val id = m.dbId ?: return
        val b = backend ?: return
        val old = m.text
        m.deleted = true; m.text = ""
        scope?.launch { try { b.delete(id) } catch (e: Exception) { m.deleted = false; m.text = old; error = describe(e) } }
    }

    fun typingPing(c: Conversation) {
        val now = System.currentTimeMillis()
        if (now - lastTypingSent < 2_500) return
        lastTypingSent = now
        gateway?.sendTyping(c.id, true)
    }

    fun stopTyping(c: Conversation) {
        if (lastTypingSent != 0L) { lastTypingSent = 0L; gateway?.sendTyping(c.id, false) }
    }

    /** Start (or reuse) the conversation with another user, optionally about a job. */
    suspend fun startConversation(otherId: String, jobId: String?): Result<String> {
        val b = backend ?: return Result.failure(Exception("not configured"))
        return try {
            val id = b.startConversation(otherId, jobId)
            loadList()
            Result.success(id)
        } catch (e: Exception) {
            Result.failure(iq.shaghl.shaghl.dev.data.MessagesException((e as? iq.shaghl.shaghl.dev.data.MessagesException)?.code ?: "unknown"))
        }
    }

    // --- realtime callbacks (main thread) ---
    override fun onMessageChange(type: String, message: iq.shaghl.shaghl.dev.data.DbMessage) {
        val c = find(message.conversationId)
        if (c == null) { scope?.launch { loadList() }; return }
        val key = message.id.toString()
        val ex = c.messages.firstOrNull { it.id == key }
        if (type == "INSERT") {
            if (ex != null) return
            mergeInto(c, listOf(message))
            c.lastMessageAt = message.createdAt
            if (message.senderId != me) {
                c.typing = false
                if (activeConvId == c.id) markSeen(c) else {
                    c.unread += 1
                    val b = backend
                    scope?.launch { try { b?.markIncoming(c.id, me, "delivered") } catch (_: Exception) { } }
                }
            }
            conversations.sortByDescending { it.sortKey }
        } else if (type == "UPDATE") {
            if (ex != null) mergeInto(c, listOf(message))
        }
    }

    override fun onConversationChange() { scope?.launch { loadList() } }

    override fun onTyping(conversationId: String, userId: String, typing: Boolean) {
        val c = find(conversationId) ?: return
        if (userId != c.peerId) return
        c.typingExpiry?.cancel()
        c.typing = typing
        if (typing) c.typingExpiry = scope?.launch { delay(4_000); c.typing = false }
    }

    override fun onPresence(conversationId: String, onlineUserIds: Set<String>) {
        val c = find(conversationId) ?: return
        c.online = onlineUserIds.contains(c.peerId)
    }
}

private val Brand = Color(0xFF0880BF)
private val OnlineGreen = Color(0xFF31A24C)

private fun timeText(ms: Long): String = SimpleDateFormat("h:mm", Locale.ENGLISH).format(Date(ms))

private fun sameDay(a: Long, b: Long): Boolean {
    val x = Calendar.getInstance().apply { timeInMillis = a }
    val y = Calendar.getInstance().apply { timeInMillis = b }
    return x.get(Calendar.YEAR) == y.get(Calendar.YEAR) && x.get(Calendar.DAY_OF_YEAR) == y.get(Calendar.DAY_OF_YEAR)
}

private fun dayLabel(ms: Long): String =
    if (sameDay(ms, System.currentTimeMillis())) MT.today else SimpleDateFormat("d/M/yyyy", Locale.ENGLISH).format(Date(ms))

@Composable
private fun MsgAvatar(name: String, size: Int, online: Boolean = false, dotSize: Int = 12, avatarUrl: String? = null) {
    Box(modifier = Modifier.size(size.dp)) {
        Box(
            modifier = Modifier.size(size.dp).clip(CircleShape).background(Brand.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center,
        ) {
            Text(name.firstOrNull()?.toString() ?: "؟", color = Brand, fontWeight = FontWeight.Bold, fontSize = (size * 0.4f).sp)
            if (!avatarUrl.isNullOrBlank()) {
                coil.compose.AsyncImage(model = avatarUrl, contentDescription = null, modifier = Modifier.fillMaxSize(), contentScale = androidx.compose.ui.layout.ContentScale.Crop)
            }
        }
        if (online) {
            Box(
                modifier = Modifier.size(dotSize.dp).align(Alignment.BottomEnd)
                    .clip(CircleShape).background(MaterialTheme.colorScheme.background).padding(2.dp)
                    .clip(CircleShape).background(OnlineGreen),
            )
        }
    }
}

@Composable
private fun VerifiedMark() {
    Icon(ContentIcons.SealCheck, contentDescription = null, tint = Brand, modifier = Modifier.size(15.dp))
}

// ---------------------------------------------------------------------------
// Tab root: list <-> chat
// ---------------------------------------------------------------------------

@Composable
fun MessagesTabScreen(
    modifier: Modifier = Modifier,
    openRequest: String? = null,
    onOpenHandled: () -> Unit = {},
) {
    var openId by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(openRequest) {
        if (openRequest != null) { openId = openRequest; onOpenHandled() }
    }
    val open = openId?.let { MessagesStore.find(it) }
    if (open != null) {
        androidx.activity.compose.BackHandler { openId = null }
        ChatScreen(open, modifier = modifier, onBack = { openId = null })
    } else {
        ConversationsScreen(modifier = modifier, onOpen = { openId = it.id })
    }
}

@Composable
internal fun ConversationsScreen(modifier: Modifier = Modifier, onOpen: (Conversation) -> Unit) {
    var query by remember { mutableStateOf("") }
    val all = MessagesStore.conversations
    val shown = all.filter { query.isBlank() || it.name.contains(query.trim(), ignoreCase = true) }
    Column(modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Text(
            MT.title,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 8.dp),
        )
        SearchField(query, { query = it })
        Spacer(Modifier.height(8.dp))
        if (all.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                if (!MessagesStore.listLoaded && MessagesStore.error == null) {
                    androidx.compose.material3.CircularProgressIndicator(modifier = Modifier.size(28.dp), strokeWidth = 3.dp)
                } else if (!MessagesStore.listLoaded) {
                    Text(MessagesStore.error ?: "", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
                } else Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(ContentIcons.ChatCircle, null, modifier = Modifier.size(48.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f))
                    Spacer(Modifier.height(12.dp))
                    Text(MT.empty, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        } else {
            LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 16.dp)) {
                val active = all.filter { it.online }
                if (active.isNotEmpty() && query.isBlank()) {
                    item(key = "active") {
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                            modifier = Modifier.padding(bottom = 8.dp),
                        ) {
                            items(active, key = { it.id }) { c ->
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.width(64.dp).clickable { onOpen(c) },
                                ) {
                                    MsgAvatar(c.name, 56, online = true, dotSize = 16, avatarUrl = c.avatarUrl)
                                    Spacer(Modifier.height(4.dp))
                                    Text(c.name, style = MaterialTheme.typography.labelSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }
                        }
                    }
                }
                items(shown, key = { it.id }) { c -> ConversationRow(c) { onOpen(c) } }
            }
        }
    }
}

@Composable
private fun SearchField(value: String, onChange: (String) -> Unit) {
    Row(
        modifier = Modifier.padding(horizontal = 16.dp).fillMaxWidth().height(40.dp)
            .clip(RoundedCornerShape(20.dp)).background(MaterialTheme.colorScheme.surfaceContainerHigh)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(Icons.Filled.Search, null, modifier = Modifier.size(20.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.width(8.dp))
        Box(Modifier.weight(1f)) {
            if (value.isEmpty()) Text(MT.search, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
            BasicTextField(
                value = value,
                onValueChange = onChange,
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSurface),
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun ConversationRow(c: Conversation, onClick: () -> Unit) {
    val last = c.last
    val unread = c.unread > 0
    Row(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick).padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        MsgAvatar(c.name, 56, online = c.online, dotSize = 16, avatarUrl = c.avatarUrl)
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    c.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = if (unread) FontWeight.Bold else FontWeight.SemiBold,
                    maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f, fill = false),
                )
                if (c.verified) { Spacer(Modifier.width(4.dp)); VerifiedMark() }
            }
            val preview = when {
                last == null -> ""
                last.deleted -> MT.deleted
                last.mine -> MT.you + ": " + last.text
                else -> last.text
            }
            Text(
                preview,
                style = MaterialTheme.typography.bodyMedium,
                color = if (unread) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = if (unread) FontWeight.Bold else FontWeight.Normal,
                maxLines = 1, overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(Modifier.width(8.dp))
        Column(horizontalAlignment = Alignment.End) {
            if (last != null) Text(timeText(last.time), style = MaterialTheme.typography.labelSmall, color = if (unread) Brand else MaterialTheme.colorScheme.onSurfaceVariant)
            if (unread) {
                Spacer(Modifier.height(6.dp))
                Box(
                    modifier = Modifier.size(20.dp).clip(CircleShape).background(Brand),
                    contentAlignment = Alignment.Center,
                ) { Text("${c.unread}", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold) }
            }
        }
    }
}

// ---------------------------------------------------------------------------
// Chat
// ---------------------------------------------------------------------------

private val Emojis = listOf("👍", "❤️", "😂", "😮", "😢", "🙏")

@Composable
internal fun ChatScreen(conv: Conversation, modifier: Modifier = Modifier, onBack: () -> Unit) {
    var draft by remember { mutableStateOf("") }
    var replyTo by remember { mutableStateOf<ChatMessage?>(null) }
    var selected by remember { mutableStateOf<ChatMessage?>(null) }
    val listState = rememberLazyListState()
    val clipboard = LocalClipboardManager.current

    LaunchedEffect(conv.id) { MessagesStore.openThread(conv) }
    androidx.compose.runtime.DisposableEffect(conv.id) { onDispose { MessagesStore.closeThread(conv) } }
    val count = conv.messages.size
    LaunchedEffect(count, conv.typing) {
        val extra = if (conv.typing) 1 else 0
        val total = 1 + (if (conv.job != null) 1 else 0) + count + extra
        if (total > 0) listState.animateScrollToItem(total - 1)
    }
    LaunchedEffect(draft) {
        if (draft.isNotBlank()) MessagesStore.typingPing(conv) else MessagesStore.stopTyping(conv)
    }

    val density = LocalDensity.current
    val imeBottom = WindowInsets.ime.getBottom(density)
    val appInset = LocalAppBottomInset.current
    val keyboardLift = with(density) { (imeBottom - appInset.roundToPx()).coerceAtLeast(0).toDp() }

    Column(modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        ChatTopBar(conv, onBack)
        HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))
        MessagesStore.error?.let { Text(it, color = MaterialTheme.colorScheme.error, fontSize = 12.sp, modifier = Modifier.fillMaxWidth().padding(8.dp)) }
        LazyColumn(
            state = listState,
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
        ) {
            item(key = "day") { DaySeparator(conv.messages.firstOrNull()?.time ?: System.currentTimeMillis()) }
            conv.job?.let { j -> item(key = "job") { JobCardInChat(j) } }
            items(conv.messages.size, key = { conv.messages[it].id }) { i ->
                val m = conv.messages[i]
                val prev = conv.messages.getOrNull(i - 1)
                val next = conv.messages.getOrNull(i + 1)
                val joinedTop = prev != null && prev.mine == m.mine && sameDay(prev.time, m.time)
                val joinedBottom = next != null && next.mine == m.mine && sameDay(next.time, m.time)
                if (prev != null && !sameDay(prev.time, m.time)) DaySeparator(m.time)
                Bubble(
                    m, conv, joinedTop, joinedBottom, showTime = !joinedBottom,
                    onLongPress = { selected = m },
                    onRetry = { MessagesStore.retry(conv, m) },
                )
            }
            if (conv.typing) item(key = "typing") { TypingBubble() }
        }
        Column(modifier = Modifier.padding(bottom = keyboardLift)) {
            HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))
            replyTo?.let { r -> ReplyBar(conv, r) { replyTo = null } }
            InputBar(
                draft = draft,
                onChange = { draft = it },
                onSend = {
                    if (draft.isNotBlank()) {
                        MessagesStore.send(conv, draft, replyTo)
                        draft = ""; replyTo = null
                    }
                },
            )
        }
    }

    selected?.let { m ->
        MessageMenu(
            onDismiss = { selected = null },
            onReact = { e -> MessagesStore.react(m, e); selected = null },
            onReply = { if (!m.deleted) replyTo = m; selected = null },
            onCopy = { clipboard.setText(AnnotatedString(m.text)); selected = null },
            onDelete = { MessagesStore.delete(m); selected = null },
            canDelete = m.mine && !m.deleted && m.dbId != null,
        )
    }
}

@Composable
private fun ChatTopBar(conv: Conversation, onBack: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        androidx.compose.material3.IconButton(onClick = onBack) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, tint = Brand)
        }
        MsgAvatar(conv.name, 40, online = conv.online, dotSize = 13, avatarUrl = conv.avatarUrl)
        Spacer(Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(conv.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f, fill = false))
                if (conv.verified) { Spacer(Modifier.width(4.dp)); VerifiedMark() }
            }
            Text(
                if (conv.typing) MT.typing else if (conv.online) MT.online else MT.offline,
                style = MaterialTheme.typography.labelSmall,
                color = if (conv.online) OnlineGreen else MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        // Real calls need a telephony/VoIP backend we do not have: icon is shown, no action.
        androidx.compose.material3.IconButton(onClick = {}) {
            Icon(Icons.Filled.Call, contentDescription = null, tint = Brand)
        }
    }
}

@Composable
private fun DaySeparator(ms: Long) {
    Box(Modifier.fillMaxWidth().padding(vertical = 10.dp), contentAlignment = Alignment.Center) {
        Text(dayLabel(ms), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun JobCardInChat(j: JobCardInfo) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f)),
        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
    ) {
        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(40.dp).clip(RoundedCornerShape(12.dp)).background(Brand.copy(alpha = 0.12f)), contentAlignment = Alignment.Center) {
                Icon(ContentIcons.SealCheck, null, tint = Brand, modifier = Modifier.size(22.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column {
                Text(j.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Text("${j.company} · ${j.city}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun Bubble(
    m: ChatMessage,
    conv: Conversation,
    joinedTop: Boolean,
    joinedBottom: Boolean,
    showTime: Boolean,
    onLongPress: () -> Unit,
    onRetry: () -> Unit = {},
) {
    val big = 20.dp
    val small = 5.dp
    // Mine sits on the END side, theirs on the START side. Joined corners are on that side.
    val shape = if (m.mine) {
        RoundedCornerShape(topStart = big, topEnd = if (joinedTop) small else big, bottomEnd = if (joinedBottom) small else big, bottomStart = big)
    } else {
        RoundedCornerShape(topStart = if (joinedTop) small else big, topEnd = big, bottomEnd = big, bottomStart = if (joinedBottom) small else big)
    }
    val bg = if (m.deleted) Color.Transparent else if (m.mine) Brand else MaterialTheme.colorScheme.surfaceContainerHigh
    val fg = if (m.mine) Color.White else MaterialTheme.colorScheme.onSurface
    val quoted = m.replyToId?.let { id -> conv.messages.firstOrNull { it.id == id } }
    Column(
        modifier = Modifier.fillMaxWidth().padding(top = if (joinedTop) 2.dp else 8.dp),
        horizontalAlignment = if (m.mine) Alignment.End else Alignment.Start,
    ) {
        Box {
            Column(
                modifier = Modifier
                    .widthIn(max = 280.dp)
                    .clip(shape)
                    .background(bg)
                    .then(if (m.deleted) Modifier.border(BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.15f)), shape) else Modifier)
                    .pointerInput(m.id) { detectTapGestures(onLongPress = { onLongPress() }) }
                    .padding(horizontal = 12.dp, vertical = 8.dp),
            ) {
                if (m.deleted) {
                    Text(MT.deleted, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium, fontStyle = androidx.compose.ui.text.font.FontStyle.Italic)
                } else {
                    if (quoted != null) {
                        Row(
                            modifier = Modifier.padding(bottom = 6.dp).clip(RoundedCornerShape(10.dp))
                                .background(fg.copy(alpha = 0.14f)).padding(horizontal = 8.dp, vertical = 5.dp),
                        ) {
                            Box(Modifier.width(3.dp).height(30.dp).clip(RoundedCornerShape(2.dp)).background(if (m.mine) Color.White else Brand))
                            Spacer(Modifier.width(8.dp))
                            Column {
                                Text(if (quoted.mine) MT.you else conv.name, color = fg, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                Text(if (quoted.deleted) MT.deleted else quoted.text, color = fg.copy(alpha = 0.85f), fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                    Text(m.text, color = fg, style = MaterialTheme.typography.bodyLarge)
                }
            }
            m.reaction?.let { e ->
                Box(
                    modifier = Modifier.align(if (m.mine) Alignment.BottomStart else Alignment.BottomEnd).offset(y = 10.dp)
                        .clip(CircleShape).background(MaterialTheme.colorScheme.surface)
                        .border(BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.15f)), CircleShape).padding(horizontal = 5.dp, vertical = 1.dp),
                ) { Text(e, fontSize = 13.sp) }
            }
        }
        if (m.failed) {
            Text("فشل الإرسال، اضغط للمحاولة", color = MaterialTheme.colorScheme.error, fontSize = 11.sp,
                modifier = Modifier.padding(top = 3.dp, start = 4.dp, end = 4.dp).clickable(onClick = onRetry))
        } else if (showTime) {
            Row(
                modifier = Modifier.padding(top = if (m.reaction != null) 14.dp else 3.dp, start = 4.dp, end = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(timeText(m.time), style = MaterialTheme.typography.labelSmall, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                if (m.mine && !m.deleted) { Spacer(Modifier.width(4.dp)); Ticks(m.status) }
            }
        }
    }
}

/** Sent = one grey tick, delivered = two grey ticks, seen = two blue ticks. */
@Composable
private fun Ticks(status: Int) {
    val color = if (status >= 2) Brand else MaterialTheme.colorScheme.onSurfaceVariant
    Box(Modifier.width(if (status >= 1) 16.dp else 11.dp).height(11.dp)) {
        Icon(Icons.Filled.Check, null, tint = color, modifier = Modifier.size(11.dp))
        if (status >= 1) Icon(Icons.Filled.Check, null, tint = color, modifier = Modifier.size(11.dp).offset(x = 5.dp))
    }
}

@Composable
private fun TypingBubble() {
    val t = rememberInfiniteTransition(label = "typing")
    Row(
        modifier = Modifier.padding(top = 8.dp).clip(RoundedCornerShape(20.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerHigh).padding(horizontal = 14.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        repeat(3) { i ->
            val a by t.animateFloat(
                0.3f, 1f,
                infiniteRepeatable(tween(500, delayMillis = i * 150), RepeatMode.Reverse), label = "dot$i",
            )
            Box(Modifier.size(7.dp).alpha(a).clip(CircleShape).background(MaterialTheme.colorScheme.onSurfaceVariant))
        }
    }
}

@Composable
private fun ReplyBar(conv: Conversation, r: ChatMessage, onClose: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.width(3.dp).height(34.dp).clip(RoundedCornerShape(2.dp)).background(Brand))
        Spacer(Modifier.width(8.dp))
        Column(Modifier.weight(1f)) {
            Text(if (r.mine) MT.you else conv.name, color = Brand, fontWeight = FontWeight.Bold, fontSize = 12.sp)
            Text(r.text, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        androidx.compose.material3.IconButton(onClick = onClose, modifier = Modifier.size(32.dp)) {
            Icon(Icons.Filled.Close, null, modifier = Modifier.size(18.dp))
        }
    }
}

@Composable
private fun InputBar(draft: String, onChange: (String) -> Unit, onSend: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.background).padding(horizontal = 8.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // Attach and image need file upload/storage for chats, not built yet: icons only.
        Icon(Icons.Filled.Add, null, tint = Brand, modifier = Modifier.size(28.dp).clickable { })
        Spacer(Modifier.width(6.dp))
        Icon(ContentIcons.Image, null, tint = Brand, modifier = Modifier.size(24.dp).clickable { })
        Spacer(Modifier.width(8.dp))
        Box(
            modifier = Modifier.weight(1f).heightIn(min = 40.dp).clip(RoundedCornerShape(22.dp))
                .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                .padding(horizontal = 14.dp, vertical = 10.dp),
            contentAlignment = Alignment.CenterStart,
        ) {
            if (draft.isEmpty()) Text(MT.hint, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
            BasicTextField(
                value = draft,
                onValueChange = onChange,
                maxLines = 4,
                textStyle = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSurface),
                modifier = Modifier.fillMaxWidth(),
            )
        }
        Spacer(Modifier.width(8.dp))
        if (draft.isNotBlank()) {
            Box(
                modifier = Modifier.size(40.dp).clip(CircleShape).background(Brand).clickable(onClick = onSend),
                contentAlignment = Alignment.Center,
            ) {
                Icon(ContentIcons.PaperPlane, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp).rotate(-45f))
            }
        } else {
            // Voice notes need audio upload: mic shown, no action yet.
            MicIcon(Brand, Modifier.size(40.dp).clickable { })
        }
    }
}

@Composable
private fun MicIcon(color: Color, modifier: Modifier) {
    Canvas(modifier) {
        val w = size.width
        val cx = w / 2
        val stroke = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
        drawRoundRect(color, Offset(cx - 4.dp.toPx(), w / 2 - 10.dp.toPx()), Size(8.dp.toPx(), 14.dp.toPx()), androidx.compose.ui.geometry.CornerRadius(4.dp.toPx()))
        drawArc(color, 0f, 180f, false, Offset(cx - 8.dp.toPx(), w / 2 - 8.dp.toPx()), Size(16.dp.toPx(), 16.dp.toPx()), style = stroke)
        drawLine(color, Offset(cx, w / 2 + 8.dp.toPx()), Offset(cx, w / 2 + 11.dp.toPx()), strokeWidth = 2.dp.toPx(), cap = StrokeCap.Round)
    }
}

@Composable
private fun MessageMenu(
    onDismiss: () -> Unit,
    onReact: (String) -> Unit,
    onReply: () -> Unit,
    onCopy: () -> Unit,
    onDelete: () -> Unit,
    canDelete: Boolean,
) {
    Dialog(onDismissRequest = onDismiss) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Surface(shape = RoundedCornerShape(28.dp), color = MaterialTheme.colorScheme.surface, shadowElevation = 6.dp) {
                Row(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Emojis.forEach { e ->
                        Box(Modifier.size(42.dp).clip(CircleShape).clickable { onReact(e) }, contentAlignment = Alignment.Center) {
                            Text(e, fontSize = 24.sp)
                        }
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
            Surface(shape = RoundedCornerShape(18.dp), color = MaterialTheme.colorScheme.surface, shadowElevation = 6.dp, modifier = Modifier.width(220.dp)) {
                Column {
                    MenuItem(MT.reply, onReply)
                    HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))
                    MenuItem(MT.copy, onCopy)
                    if (canDelete) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))
                        MenuItem(MT.delete, onDelete, MaterialTheme.colorScheme.error)
                    }
                }
            }
        }
    }
}

@Composable
private fun MenuItem(text: String, onClick: () -> Unit, color: Color = Color.Unspecified) {
    Text(
        text,
        color = color,
        style = MaterialTheme.typography.bodyLarge,
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick).padding(horizontal = 18.dp, vertical = 14.dp),
    )
}
