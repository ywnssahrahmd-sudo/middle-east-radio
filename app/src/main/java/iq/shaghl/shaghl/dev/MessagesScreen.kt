package iq.shaghl.shaghl.dev

import dev.chrisbanes.haze.hazeSource
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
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
import iq.shaghl.core.ui.ShimmerListCover
import androidx.compose.ui.draw.scale
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import kotlinx.coroutines.launch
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
import androidx.compose.foundation.layout.absoluteOffset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalConfiguration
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
    const val soon = "قريبا"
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
    val type: String = "text", // text | image | audio
    mediaPath: String? = null,
    durationMs: Long = 0L,
    val localFile: java.io.File? = null,
    uploading: Boolean = false,
) {
    var mediaPath by mutableStateOf(mediaPath)
    var durationMs by mutableStateOf(durationMs)
    var uploading by mutableStateOf(uploading)
    val preview: String get() = when (type) { "image" -> "صورة"; "audio" -> "رسالة صوتية"; else -> text }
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

    /** 4aj: long-press delete hides the thread locally. Server-side delete needs a
     *  backend endpoint (DELETE /conversations/:id) — it does not exist yet, so the
     *  thread comes back on the next full reload. */
    fun hideLocal(c: Conversation) {
        conversations.remove(c)
    }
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
        e is iq.shaghl.shaghl.dev.data.HttpException && e.code == 413 -> "الملف أكبر من 5 ميغابايت"
        e is iq.shaghl.shaghl.dev.data.HttpException && e.body.contains("blocked") -> "لا يمكن مراسلة هذا المستخدم"
        e is iq.shaghl.shaghl.dev.data.HttpException && e.body.contains("media_not_uploaded") -> "فشل رفع الملف، حاول مرة ثانية"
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
                // 4at: re-check on every list load; a deleted/hidden job clears the card (the chat stays).
                if (c.jobId != null) scope?.launch {
                    try { c.job = b.job(c.jobId)?.let { j -> JobCardInfo(j.title, j.company, j.city) } } catch (_: Exception) { }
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
                if (dm.deleted) { ex.deleted = true; ex.text = ""; ex.mediaPath = null }
            } else {
                val m = ChatMessage(
                    key, dm.id, dm.senderId == me, dm.body, dm.createdAt, statusInt(dm.status),
                    dm.replyToId?.toString(), dm.reaction, dm.deleted,
                    type = dm.type, mediaPath = dm.mediaPath, durationMs = dm.mediaDurationMs,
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

    /** 4w: image or voice note. Upload first, then insert the message row; failed -> tap to retry. */
    fun sendMedia(c: Conversation, type: String, file: java.io.File, durationMs: Long, replyTo: ChatMessage?) {
        val tmp = ChatMessage("tmp-${++tmpCounter}", null, true, "", System.currentTimeMillis(), replyToId = replyTo?.id,
            type = type, durationMs = durationMs, localFile = file, uploading = true)
        c.messages.add(tmp)
        stopTyping(c)
        dispatchSend(c, tmp, replyTo?.dbId)
    }

    private fun dispatchSend(c: Conversation, tmp: ChatMessage, replyDbId: Long?) {
        val b = backend ?: return
        scope?.launch {
            try {
                val dm = if (tmp.type == "text") b.send(c.id, me, tmp.text, replyDbId) else {
                    tmp.uploading = true
                    val path = tmp.mediaPath ?: run {
                        val f = tmp.localFile ?: throw MessagesError("media_missing")
                        val audio = tmp.type == "audio"
                        b.uploadMedia(c.id, f, if (audio) "audio/mp4" else "image/jpeg", if (audio) "m4a" else "jpg")
                    }
                    tmp.mediaPath = path
                    b.sendMedia(c.id, me, tmp.type, path, if (tmp.type == "audio") tmp.durationMs else null, replyDbId)
                }
                val key = dm.id.toString()
                val i = c.messages.indexOf(tmp)
                if (c.messages.any { it.id == key }) {
                    if (i >= 0) c.messages.removeAt(i)
                } else if (i >= 0) {
                    c.messages[i] = ChatMessage(key, dm.id, true, dm.body, dm.createdAt, statusInt(dm.status), dm.replyToId?.toString(), dm.reaction, dm.deleted, type = dm.type, mediaPath = dm.mediaPath, durationMs = dm.mediaDurationMs, localFile = tmp.localFile)
                }
                c.lastMessageAt = dm.createdAt
                conversations.sortByDescending { it.sortKey }
                error = null
            } catch (e: Exception) {
                tmp.failed = true
                tmp.uploading = false
                error = describe(e)
            }
        }
    }

    private class MessagesError(code: String) : Exception(code)

    private val urlCache = HashMap<String, Pair<String, Long>>()

    /** Signed URL for a chat-media path, cached until about 5 minutes before it expires (1 h). */
    suspend fun mediaUrl(path: String): String? {
        val now = System.currentTimeMillis()
        urlCache[path]?.let { if (it.second > now) return it.first }
        val b = backend ?: return null
        val u = try { b.signedUrl(path) } catch (_: Exception) { null } ?: return null
        urlCache[path] = u to (now + 55 * 60_000L)
        return u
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
        val media = m.mediaPath
        m.deleted = true; m.text = ""
        scope?.launch { try { if (media != null) { try { b.removeMedia(media) } catch (_: Exception) { } }; b.delete(id) } catch (e: Exception) { m.deleted = false; m.text = old; error = describe(e) } }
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
// 4aj: my bubble = very dark luxurious black, theirs = dark luxurious grey; text white in both.
private val MyBubbleBg = Color(0xFF0A4F63) // 4ap option 2 (his pick): deep teal
// 4am: one-line switch if white is unreadable on the light grey bubble: set to Color.Black.
private val TheirBubbleFg = Color.White
private val TheirBubbleBg = Color(0xFF0E7C9B) // 4ap option 2 (his pick): teal blue, white 4.8:1

/** 4ai: darken a color toward black by fraction f (0..1). */
private fun Color.darkenedBy(f: Float) = Color(red * (1f - f), green * (1f - f), blue * (1f - f), alpha)
private val OnlineGreen = Color(0xFF31A24C)

private fun timeText(ms: Long): String = PlatformRules.formatBaghdadTime(ms)

private fun sameDay(a: Long, b: Long): Boolean = PlatformRules.sameBaghdadDay(a, b)

private fun dayLabel(ms: Long): String =
    if (sameDay(ms, System.currentTimeMillis())) MT.today + "، " + PlatformRules.formatBaghdadDate(ms) else PlatformRules.formatBaghdadDate(ms)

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

// ---------------------------------------------------------------------------
// Tab root: list <-> chat
// ---------------------------------------------------------------------------

@Composable
fun MessagesTabScreen(
    modifier: Modifier = Modifier,
    openRequest: String? = null,
    onOpenHandled: () -> Unit = {},
    onOpenProfile: (String, String, String?) -> Unit = { _, _, _ -> },
) {
    var openId by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(openRequest) {
        if (openRequest != null) { openId = openRequest; onOpenHandled() }
    }
    val open = openId?.let { MessagesStore.find(it) }
    if (open != null) {
        // 4ak: closing the chat fades out (Back button in the bar and the gesture alike).
        val chatFade = rememberFadeOutBack()
        val chatFadeAlpha = fadeOutBackAlpha(chatFade.closing)
        androidx.activity.compose.BackHandler { chatFade.begin(280L) { openId = null } }
        ChatScreen(
            open,
            modifier = modifier.then(slideFadeOutModifier(chatFade.closing)),
            onBack = { chatFade.begin(280L) { openId = null } },
            onOpenProfile = onOpenProfile,
        )
    } else {
        ConversationsScreen(modifier = modifier, onOpen = { openId = it.id }, onOpenProfile = onOpenProfile)
    }
}

@Composable
internal fun ConversationsScreen(modifier: Modifier = Modifier, onOpen: (Conversation) -> Unit, onOpenProfile: (String, String, String?) -> Unit = { _, _, _ -> }) {
    var query by remember { mutableStateOf("") }
    // 4aj: long-press a conversation -> delete / report menu.
    var menuFor by remember { mutableStateOf<Conversation?>(null) }
    var reportInfo by remember { mutableStateOf(false) }
    val all = MessagesStore.conversations
    val shown = all.filter { query.isBlank() || it.name.contains(query.trim(), ignoreCase = true) }
    Column(modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        GradientHeader { HeaderTitle(MT.title, Modifier.weight(1f)) }
        Spacer(Modifier.height(GlassHeaderInset + 8.dp))
        SearchField(query, { query = it })
        Spacer(Modifier.height(8.dp))
        if (all.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                if (!MessagesStore.listLoaded && MessagesStore.error == null) {
                    // 4ai: shimmer inside the messages page, 0.3s sweep.
                    ShimmerListCover(runKey = 1, containerColor = MaterialTheme.colorScheme.background, sweepMs = 1000) // 4au: 1s sweep (user: زيد شيمر الرسائل)
                } else if (!MessagesStore.listLoaded) {
                    Text(MessagesStore.error ?: "", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
                } else Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(ContentIcons.ChatCircle, null, modifier = Modifier.size(48.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f))
                    Spacer(Modifier.height(12.dp))
                    Text(MT.empty, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        } else if (shown.isEmpty()) {
            // 4aj: centered text when a search matches nothing.
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("لا توجد نتائج", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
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
                items(shown, key = { it.id }) { c -> ConversationRow(c, onClick = { onOpen(c) }, onLongPress = { menuFor = c }, onOpenProfile = onOpenProfile) }
            }
        }
    }

    menuFor?.let { c ->
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { menuFor = null },
            title = { Text(c.name) },
            text = {
                Column {
                    Text(
                        "حذف المحادثة",
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.fillMaxWidth().clickable { MessagesStore.hideLocal(c); menuFor = null }.padding(vertical = 12.dp),
                    )
                    Text(
                        "إبلاغ عن المحادثة",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.fillMaxWidth().clickable { menuFor = null; reportInfo = true }.padding(vertical = 12.dp),
                    )
                }
            },
            confirmButton = {
                androidx.compose.material3.TextButton(onClick = { menuFor = null }) { Text("إلغاء") }
            },
        )
    }
    if (reportInfo) androidx.compose.material3.AlertDialog(
        onDismissRequest = { reportInfo = false },
        text = { Text("الإبلاغ عن المحادثات يحتاج دعماً من السيرفر، وسيتوفر قريباً.") },
        confirmButton = {
            androidx.compose.material3.TextButton(onClick = { reportInfo = false }) { Text("حسناً") }
        },
    )
}

@Composable
private fun SearchField(value: String, onChange: (String) -> Unit) {
    Row(
        modifier = Modifier.padding(horizontal = 16.dp).fillMaxWidth().height(48.dp) /* 4as: +20% (40 -> 48dp) */
            .clip(RoundedCornerShape(20.dp)).background(Brand) // 4an: brand blue #0880BF (his "ازرق الهوية")
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(Icons.Filled.Search, null, modifier = Modifier.size(24.dp), tint = Color.White)
        Spacer(Modifier.width(8.dp))
        Box(Modifier.weight(1f)) {
            if (value.isEmpty()) Text(MT.search, color = Color.White.copy(alpha = 0.85f), style = MaterialTheme.typography.bodyMedium.copy(fontSize = 16.8.sp))
            // 4ar: drop the keyboard's composing-text underline by never showing a composition range.
            var tfv by remember { mutableStateOf(androidx.compose.ui.text.input.TextFieldValue(value)) }
            if (tfv.text != value) tfv = androidx.compose.ui.text.input.TextFieldValue(value, androidx.compose.ui.text.TextRange(value.length))
            BasicTextField(
                value = tfv,
                onValueChange = { tfv = it.copy(composition = null); onChange(it.text) },
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyMedium.copy(color = Color.White, fontSize = 16.8.sp),
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
private fun ConversationRow(c: Conversation, onClick: () -> Unit, onLongPress: () -> Unit, onOpenProfile: (String, String, String?) -> Unit = { _, _, _ -> }) {
    val last = c.last
    val unread = c.unread > 0
    Row(
        modifier = Modifier.fillMaxWidth().combinedClickable(onClick = onClick, onLongClick = onLongPress).padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.clickable { onOpenProfile(c.peerId, c.name, c.avatarUrl) }) { MsgAvatar(c.name, 56, online = c.online, dotSize = 16, avatarUrl = c.avatarUrl) }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    c.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = if (unread) FontWeight.Bold else FontWeight.SemiBold,
                    maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f, fill = false),
                )
            }
            val preview = when {
                last == null -> ""
                last.deleted -> MT.deleted
                last.mine -> MT.you + ": " + last.preview
                else -> last.preview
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
            if (last != null) Text(PlatformRules.formatBaghdadCompact(last.time), style = MaterialTheme.typography.labelSmall, color = if (unread) Brand else MaterialTheme.colorScheme.onSurfaceVariant)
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


@Composable
internal fun ChatScreen(conv: Conversation, modifier: Modifier = Modifier, onBack: () -> Unit, onOpenProfile: (String, String, String?) -> Unit = { _, _, _ -> }) {
    var draft by remember { mutableStateOf("") }
    var replyTo by remember { mutableStateOf<ChatMessage?>(null) }
    var selected by remember { mutableStateOf<ChatMessage?>(null) }
    val listState = rememberLazyListState()
    val clipboard = LocalClipboardManager.current
    val ctx = androidx.compose.ui.platform.LocalContext.current
    val uiScope = androidx.compose.runtime.rememberCoroutineScope()
    val recorder = remember { VoiceRecorder(ctx) }
    val feedback = remember { PlatformFeedback(ctx) }
    var recording by remember { mutableStateOf(false) }
    var recordMs by remember { mutableStateOf(0L) }
    var cancelHint by remember { mutableStateOf(false) }
    var showRationale by remember { mutableStateOf(false) }
    val permLauncher = androidx.activity.compose.rememberLauncherForActivityResult(androidx.activity.result.contract.ActivityResultContracts.RequestPermission()) { }
    val imagePicker = androidx.activity.compose.rememberLauncherForActivityResult(androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) uiScope.launch {
            val out = java.io.File(ctx.cacheDir, "img_${System.currentTimeMillis()}.jpg")
            val ok = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) { ChatMediaUtil.compressImage(ctx, uri, out) }
            if (ok) { MessagesStore.sendMedia(conv, "image", out, 0L, replyTo); replyTo = null } else MessagesStore.error = "تعذر تجهيز الصورة"
        }
    }
    fun finishRecording(cancel: Boolean) {
        if (!recording) return
        recording = false; cancelHint = false
        if (cancel) { recorder.cancel(); return }
        val r = recorder.stop() ?: return
        MessagesStore.sendMedia(conv, "audio", r.first, r.second, replyTo); replyTo = null
    }
    LaunchedEffect(recording) {
        while (recording) {
            recordMs = recorder.elapsedMs
            if (recordMs >= ChatMediaUtil.MAX_VOICE_MS) { finishRecording(false); break }
            kotlinx.coroutines.delay(200)
        }
    }
    androidx.compose.runtime.DisposableEffect(Unit) { onDispose { recorder.cancel(); ChatAudioPlayer.stop() } }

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

    Column(modifier = modifier.then(smoothEnterModifier()).fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        ChatTopBar(conv, onBack, onOpenProfile = onOpenProfile)
        MessagesStore.error?.let { Text(it, color = MaterialTheme.colorScheme.error, fontSize = 12.sp, modifier = Modifier.fillMaxWidth().padding(start = 8.dp, end = 8.dp, bottom = 8.dp, top = GlassInsetChat + 8.dp)) }
        LazyColumn(
            state = listState,
            modifier = Modifier.weight(1f).fillMaxWidth().hazeSource(GlassHaze.state),
            contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = if (MessagesStore.error == null) GlassInsetChat + 8.dp else 8.dp, bottom = 8.dp),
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
                    // 4ai: only a just-sent message (younger than 3s) plays the 0.5s appear.
                    modifier = if (System.currentTimeMillis() - m.time < 3_000) sendAppearModifier() else Modifier,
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
                        feedback.playSend()
                        draft = ""; replyTo = null
                    }
                },
                onPickImage = { imagePicker.launch(androidx.activity.result.PickVisualMediaRequest(androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                recording = recording, recordMs = recordMs, cancelHint = cancelHint,
                onMicStart = {
                    if (androidx.core.content.ContextCompat.checkSelfPermission(ctx, android.Manifest.permission.RECORD_AUDIO) != android.content.pm.PackageManager.PERMISSION_GRANTED) {
                        showRationale = true; false
                    } else if (recorder.start()) { ChatAudioPlayer.stop(); recordMs = 0; recording = true; true } else { MessagesStore.error = "تعذر بدء التسجيل"; false }
                },
                onMicFinish = { cancel -> finishRecording(cancel) },
                onCancelHint = { cancelHint = it },
            )
        }
    }

    if (showRationale) androidx.compose.material3.AlertDialog(
        onDismissRequest = { showRationale = false },
        title = { Text("إذن الميكروفون") },
        text = { Text("نحتاج إذن الميكروفون حتى تسجّل رسالة صوتية وترسلها بالمحادثة. ما نسجّل شي إلا لما تضغط وتمسك زر الميكروفون.") },
        confirmButton = { androidx.compose.material3.TextButton(onClick = { showRationale = false; permLauncher.launch(android.Manifest.permission.RECORD_AUDIO) }) { Text("السماح") } },
        dismissButton = { androidx.compose.material3.TextButton(onClick = { showRationale = false }) { Text("لاحقاً") } },
    )

    selected?.let { m ->
        MessageMenu(
            onDismiss = { selected = null },
            onReact = { e -> MessagesStore.react(m, e); selected = null },
            onReply = { if (!m.deleted) replyTo = m; selected = null },
            onCopy = { if (m.type == "text") clipboard.setText(AnnotatedString(m.text)); selected = null },
            onDelete = { MessagesStore.delete(m); selected = null },
            canDelete = m.mine && !m.deleted && m.dbId != null,
        )
    }
}

@Composable
private fun ChatTopBar(conv: Conversation, onBack: () -> Unit, onOpenProfile: (String, String, String?) -> Unit = { _, _, _ -> }) {
    GradientHeader(size = HeaderSize.CHAT) {
        // 4al (his note "السهم يزحف شوي"): the arrow slides a little to the right, 0.3cm (~19dp).
        // 4ar: same arrow (circle + 28dp chevron) and same position as the job details header.
        Box(Modifier.absoluteOffset(x = 5.75.dp)) {
            HeaderCircleButton(onBack) {
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(28.dp))
            }
        }
        Spacer(Modifier.width(14.dp))
        // 4ak (his literal words): avatar + name shift right by 20% of the screen width;
        // the arrow stays at the edge, which leaves it clearly farther from them.
        val shiftRight = (LocalConfiguration.current.screenWidthDp * 0.1f).dp
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
        Box(Modifier.clickable { onOpenProfile(conv.peerId, conv.name, conv.avatarUrl) }) {
            MsgAvatar(conv.name, 40, online = conv.online, dotSize = 13, avatarUrl = conv.avatarUrl)
        }
        Spacer(Modifier.width(10.dp))
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(if (conv.name.length > 10) conv.name.take(10) + "…" else conv.name, style = MaterialTheme.typography.titleMedium.copy(fontSize = 20.sp), fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f, fill = false))
            }
            Text(
                if (conv.typing) MT.typing else if (conv.online) MT.online else MT.offline,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        }
        // 4at: calls are postponed — pressing the call button shows "قريبا".
        val callCtx = androidx.compose.ui.platform.LocalContext.current
        androidx.compose.material3.IconButton(onClick = { android.widget.Toast.makeText(callCtx, MT.soon, android.widget.Toast.LENGTH_SHORT).show() }) {
            Icon(Icons.Filled.Call, contentDescription = null, tint = MaterialTheme.colorScheme.onSurface)
        }
    }
}

@Composable
private fun DaySeparator(ms: Long) {
    Box(Modifier.fillMaxWidth().padding(vertical = 10.dp), contentAlignment = Alignment.Center) {
        Text(dayLabel(ms), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.clip(RoundedCornerShape(50)).background(MaterialTheme.colorScheme.surfaceContainerHigh).padding(horizontal = 12.dp, vertical = 4.dp))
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
            // 4at: the job's profession image (category photo), like the jobs list; letter only as fallback.
            val cat = remember(j.title) { categoryForTitle(j.title) }
            if (cat != null) {
                androidx.compose.foundation.Image(
                    painter = androidx.compose.ui.res.painterResource(cat.photo),
                    contentDescription = null,
                    contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                    modifier = Modifier.size(40.dp).clip(RoundedCornerShape(12.dp)),
                )
            } else {
                Box(Modifier.size(40.dp).clip(RoundedCornerShape(12.dp)).background(Brand.copy(alpha = 0.12f)), contentAlignment = Alignment.Center) {
                    Text(j.company.firstOrNull()?.toString() ?: "و", color = Brand, fontWeight = FontWeight.Bold)
                }
            }
            Spacer(Modifier.width(12.dp))
            Column {
                Text(j.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Text("${j.company} · ${j.city}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

/** 4ai: slow the send motion — a freshly sent message fades and slides in over 0.5s. */
@Composable
private fun sendAppearModifier(): Modifier {
    val a = remember { androidx.compose.animation.core.Animatable(0f) }
    LaunchedEffect(Unit) { a.animateTo(1f, tween(500)) }
    return Modifier.graphicsLayer {
        alpha = a.value
        translationY = (1f - a.value) * 24f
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
    modifier: Modifier = Modifier,
) {
    val big = 20.dp
    val small = 5.dp
    // Mine sits on the END side, theirs on the START side. Joined corners are on that side.
    val shape = if (m.mine) {
        RoundedCornerShape(topStart = big, topEnd = if (joinedTop) small else big, bottomEnd = if (joinedBottom) small else big, bottomStart = big)
    } else {
        RoundedCornerShape(topStart = if (joinedTop) small else big, topEnd = big, bottomEnd = big, bottomStart = if (joinedBottom) small else big)
    }
    val bg = if (m.deleted) Color.Transparent else if (m.mine) MyBubbleBg else TheirBubbleBg
    val fg = if (m.mine) Color.White else TheirBubbleFg
    val quoted = m.replyToId?.let { id -> conv.messages.firstOrNull { it.id == id } }
    Column(
        modifier = modifier.fillMaxWidth().padding(top = if (joinedTop) 2.dp else 8.dp),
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
                                Text(if (quoted.deleted) MT.deleted else quoted.preview, color = fg.copy(alpha = 0.85f), fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                    when (m.type) {
                        "image" -> ImageBody(m)
                        "audio" -> AudioBody(m, fg)
                        else -> Text(m.text, color = fg, style = MaterialTheme.typography.bodyLarge)
                    }
                }
            }
            // 4at: the reaction badge sits ON the bubble's bottom-outer corner, overlapping the edge, smaller.
            m.reaction?.let { e ->
                Box(
                    modifier = Modifier.align(androidx.compose.ui.BiasAbsoluteAlignment(if (m.mine) -1f else 1f, 1f))
                        .absoluteOffset(x = if (m.mine) (-2).dp else 2.dp, y = 10.dp)
                        .size(20.dp)
                        .clip(CircleShape).background(Color.White)
                        .border(BorderStroke(1.dp, Color(0xFFD5DBE0)), CircleShape),
                    contentAlignment = Alignment.Center,
                ) { ReactionIcon(e, Modifier.size(14.dp)) }
            }
        }
        if (m.failed) {
            Text("فشل الإرسال، اضغط للمحاولة", color = MaterialTheme.colorScheme.error, fontSize = 11.sp,
                modifier = Modifier.padding(top = 3.dp, start = 4.dp, end = 4.dp).clickable(onClick = onRetry))
        } else if (showTime) {
            Row(
                modifier = Modifier.padding(top = 3.dp, start = 4.dp, end = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(timeText(m.time), style = MaterialTheme.typography.labelSmall, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                if (m.mine && !m.deleted) { Spacer(Modifier.width(4.dp)); Ticks(m.status) }
            }
        }
    }
}

@Composable
private fun ImageBody(m: ChatMessage) {
    val model by androidx.compose.runtime.produceState<Any?>(m.localFile, m.localFile, m.mediaPath) {
        value = m.localFile ?: m.mediaPath?.let { MessagesStore.mediaUrl(it) }
    }
    var full by remember { mutableStateOf(false) }
    Box(
        modifier = Modifier.size(width = 220.dp, height = 220.dp).clip(RoundedCornerShape(14.dp))
            .background(Color.Black.copy(alpha = 0.08f)).clickable(enabled = model != null && !m.uploading) { full = true },
        contentAlignment = Alignment.Center,
    ) {
        if (model != null) coil.compose.AsyncImage(model = model, contentDescription = "صورة", modifier = Modifier.fillMaxSize(), contentScale = androidx.compose.ui.layout.ContentScale.Crop)
        else androidx.compose.material3.CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.dp)
        if (m.uploading) Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.35f)), contentAlignment = Alignment.Center) {
            androidx.compose.material3.CircularProgressIndicator(modifier = Modifier.size(32.dp), strokeWidth = 3.dp, color = Color.White)
        }
    }
    if (full && model != null) Dialog(
        onDismissRequest = { full = false },
        properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Box(Modifier.fillMaxSize().background(Color.Black).clickable { full = false }, contentAlignment = Alignment.Center) {
            coil.compose.AsyncImage(model = model, contentDescription = "صورة", modifier = Modifier.fillMaxSize(), contentScale = androidx.compose.ui.layout.ContentScale.Fit)
            androidx.compose.material3.IconButton(onClick = { full = false }, modifier = Modifier.align(Alignment.TopStart).padding(16.dp)) {
                Icon(Icons.Filled.Close, null, tint = Color.White)
            }
        }
    }
}

private fun durText(ms: Long): String { val s = (ms / 1000).toInt(); return "%d:%02d".format(s / 60, s % 60) }

@Composable
private fun AudioBody(m: ChatMessage, fg: Color) {
    val scope = androidx.compose.runtime.rememberCoroutineScope()
    val active = ChatAudioPlayer.activeKey == m.id
    val playing = active && ChatAudioPlayer.playing
    val progress = if (active && m.durationMs > 0) (ChatAudioPlayer.positionMs.toFloat() / m.durationMs).coerceIn(0f, 1f) else 0f
    Row(modifier = Modifier.width(210.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier.size(38.dp).clip(CircleShape).background(fg.copy(alpha = 0.2f))
                .clickable(enabled = !m.uploading) {
                    scope.launch {
                        val src = m.localFile?.absolutePath ?: m.mediaPath?.let { MessagesStore.mediaUrl(it) }
                        if (src != null) ChatAudioPlayer.toggle(m.id, src)
                    }
                },
            contentAlignment = Alignment.Center,
        ) {
            if (m.uploading) androidx.compose.material3.CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp, color = fg)
            else if (playing) Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) { repeat(2) { Box(Modifier.size(width = 4.dp, height = 14.dp).background(fg)) } }
            else Icon(Icons.Filled.PlayArrow, null, tint = fg, modifier = Modifier.size(26.dp))
        }
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            androidx.compose.material3.LinearProgressIndicator(
                progress = { progress }, modifier = Modifier.fillMaxWidth().height(4.dp).clip(RoundedCornerShape(2.dp)),
                color = fg, trackColor = fg.copy(alpha = 0.25f),
            )
            Spacer(Modifier.height(4.dp))
            Text(durText(if (active && playing) ChatAudioPlayer.positionMs.toLong() else m.durationMs), color = fg.copy(alpha = 0.85f), fontSize = 11.sp)
        }
    }
}

/** Hold to record, release to send, swipe sideways to cancel. onStart returns false when it could not start. */
@Composable
private fun MicHold(onStart: () -> Boolean, onFinish: (Boolean) -> Unit, onCancelHint: (Boolean) -> Unit, modifier: Modifier = Modifier, active: Boolean = false) {
    Box(
        modifier = modifier.size(40.dp)
            // 4ai: while recording the mic is a bigger solid red disc — clearly pressed.
            .scale(if (active) 1.15f else 1f)
            .clip(CircleShape)
            .background(if (active) Color(0xFFE53935) else Color.Transparent)
            .pointerInput(Unit) {
            while (true) { awaitPointerEventScope {
                awaitFirstDown()
                if (!onStart()) { waitForUpOrCancellation(); return@awaitPointerEventScope }
                var dx = 0f
                var cancelled = false
                while (true) {
                    val ev = awaitPointerEvent()
                    val ch = ev.changes.first()
                    dx += ch.positionChange().x
                    val now = kotlin.math.abs(dx) > 90.dp.toPx()
                    if (now != cancelled) { cancelled = now; onCancelHint(now) }
                    if (!ch.pressed) break
                    ch.consume()
                }
                onFinish(cancelled)
            } }
        },
        contentAlignment = Alignment.Center,
    ) { MicIcon(if (active) Color.White else Brand, Modifier.fillMaxSize(if (active) 0.8f else 1f)) }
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
            Text(r.preview, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        androidx.compose.material3.IconButton(onClick = onClose, modifier = Modifier.size(32.dp)) {
            Icon(Icons.Filled.Close, null, modifier = Modifier.size(18.dp))
        }
    }
}

@Composable
private fun InputBar(
    draft: String, onChange: (String) -> Unit, onSend: () -> Unit,
    onPickImage: () -> Unit = {},
    recording: Boolean = false, recordMs: Long = 0L, cancelHint: Boolean = false,
    onMicStart: () -> Boolean = { false }, onMicFinish: (Boolean) -> Unit = {}, onCancelHint: (Boolean) -> Unit = {},
) {
    var showProf by remember { mutableStateOf(false) }
    if (showProf) ProfessionSheet(onPick = { onChange(draft + it) }, onDismiss = { showProf = false })
    Row(
        modifier = Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.background).padding(horizontal = 8.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (!recording) {
            // 4at: the "+" behind the smiley is removed; the smiley alone opens the professions sheet.
            Box(Modifier.size(30.dp).clickable { showProf = true }, contentAlignment = Alignment.Center) {
                Icon(ContentIcons.Smiley, null, tint = Brand, modifier = Modifier.size(26.dp))
            }
            Spacer(Modifier.width(6.dp))
            Icon(ContentIcons.Image, null, tint = Brand, modifier = Modifier.size(24.dp).clickable(onClick = onPickImage))
            Spacer(Modifier.width(8.dp))
        }
        if (recording) Row(
            modifier = Modifier.weight(1f).heightIn(min = 40.dp).clip(RoundedCornerShape(22.dp))
                .background(if (cancelHint) MaterialTheme.colorScheme.errorContainer else Brand)
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            Box(Modifier.size(10.dp).clip(CircleShape).background(Color(0xFFE53935)))
            Spacer(Modifier.width(8.dp))
            Text(durText(recordMs), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = Color.White)
            Spacer(Modifier.width(12.dp))
            // 4at: live waveform — five bars dancing in white on the brand blue while recording;
            // when canceling (slide-to-cancel armed) they shrink and fade to the error tint.
            val waveT = androidx.compose.animation.core.rememberInfiniteTransition(label = "rec-wave")
            val phase by waveT.animateFloat(
                0f, (2 * kotlin.math.PI).toFloat(),
                androidx.compose.animation.core.infiniteRepeatable(androidx.compose.animation.core.tween(900, easing = androidx.compose.animation.core.LinearEasing)),
                label = "phase",
            )
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                for (i in 0 until 5) {
                    val h = if (cancelHint) 4f else 6f + 10f * (0.5f + 0.5f * kotlin.math.sin(phase + i * 1.1f))
                    Box(
                        Modifier.width(3.dp).height(h.dp).clip(CircleShape)
                            .background(if (cancelHint) MaterialTheme.colorScheme.error.copy(alpha = 0.45f) else Color.White.copy(alpha = if (i % 2 == 0) 0.95f else 0.7f)),
                    )
                }
            }
            Spacer(Modifier.width(12.dp))
            Text(if (cancelHint) "أفلت للإلغاء" else "اسحب للإلغاء", style = MaterialTheme.typography.labelMedium,
                color = if (cancelHint) MaterialTheme.colorScheme.error else Color.White.copy(alpha = 0.85f))
        } else Box(
            modifier = Modifier.weight(1f).heightIn(min = 40.dp).clip(RoundedCornerShape(22.dp))
                // 4aj: the write bar takes the voice button's identity blue.
                .background(Brand)
                .padding(horizontal = 14.dp, vertical = 10.dp),
            contentAlignment = Alignment.CenterStart,
        ) {
            if (draft.isEmpty()) Text(MT.hint, color = Color.White.copy(alpha = 0.85f), style = MaterialTheme.typography.bodyMedium)
            BasicTextField(
                value = draft,
                onValueChange = onChange,
                maxLines = 4,
                textStyle = MaterialTheme.typography.bodyMedium.copy(color = Color.White),
                modifier = Modifier.fillMaxWidth(),
            )
        }
        Spacer(Modifier.width(8.dp))
        if (draft.isNotBlank()) {
            Box(
                modifier = Modifier.size(40.dp).clip(CircleShape).background(Brand).clickable(onClick = onSend),
                contentAlignment = Alignment.Center,
            ) {
                // 4ai: small up arrow send icon (the rotated plane read as an HTML glyph).
                Icon(Icons.Filled.KeyboardArrowUp, contentDescription = null, tint = Color.White, modifier = Modifier.size(22.dp))
            }
        } else {
            MicHold(onMicStart, onMicFinish, onCancelHint, active = recording)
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
    Dialog(onDismissRequest = onDismiss, properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false)) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp)) {
            Surface(shape = RoundedCornerShape(28.dp), color = MaterialTheme.colorScheme.surface, shadowElevation = 6.dp, modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp, vertical = 8.dp)) {
                    ReactionKeys.forEach { e ->
                        Box(Modifier.weight(1f).height(40.dp).clip(CircleShape).clickable { onReact(e) }, contentAlignment = Alignment.Center) {
                            ReactionIcon(e, Modifier.size(26.dp))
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
