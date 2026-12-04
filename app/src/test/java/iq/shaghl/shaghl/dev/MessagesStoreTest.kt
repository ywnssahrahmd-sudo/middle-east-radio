package iq.shaghl.shaghl.dev

import iq.shaghl.shaghl.dev.data.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import org.json.JSONObject
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

private class FakeBackend(val me: String) : MessagesBackend {
    val convs = mutableListOf(DbConversation("c1", "me", "bob", "job1", 1000L))
    val msgs = mutableListOf(
        DbMessage(1, "c1", "bob", "hi", null, null, "sent", 1000L, false),
        DbMessage(2, "c1", "bob", "there", null, null, "sent", 1100L, false),
        DbMessage(3, "c1", "me", "yo", null, null, "delivered", 1200L, false),
    )
    val marked = mutableListOf<String>()
    val reactions = mutableListOf<Pair<Long, String?>>()
    val deleted = mutableListOf<Long>()
    var nextId = 10L
    var failSend = false
    var startError: String? = null
    override suspend fun conversations() = convs.toList()
    override suspend fun peers(ids: List<String>) = listOf(PeerInfo("bob", "Bob", null, "employer"))
    override suspend fun recentMessages(limit: Int) = msgs.sortedByDescending { it.createdAt }
    override suspend fun unreadCounts(me: String) = mapOf("c1" to msgs.count { it.senderId != me && it.status != "seen" })
    override suspend fun thread(conversationId: String) = msgs.filter { it.conversationId == conversationId }.sortedBy { it.createdAt }
    override suspend fun send(conversationId: String, senderId: String, body: String, replyToId: Long?): DbMessage {
        if (failSend) throw HttpException(500)
        val m = DbMessage(nextId++, conversationId, senderId, body, replyToId, null, "sent", 2000L + nextId, false)
        msgs.add(m); return m
    }
    override suspend fun markIncoming(conversationId: String, me: String, status: String) { marked.add(status) }
    override suspend fun react(messageId: Long, reaction: String?) { reactions.add(messageId to reaction) }
    override suspend fun delete(messageId: Long) { deleted.add(messageId) }
    override suspend fun startConversation(other: String, jobId: String?): String {
        startError?.let { throw MessagesException(it) }
        return "c1"
    }
    override suspend fun job(jobId: String) = JobBrief("محاسب", "شركة", "الموصل")
}

private class FakeGateway : RealtimeGateway {
    val joined = mutableListOf<String>(); val typing = mutableListOf<Pair<String, Boolean>>()
    override fun joinConversation(id: String) { joined.add(id) }
    override fun sendTyping(conversationId: String, typing: Boolean) { this.typing.add(conversationId to typing) }
    override fun close() {}
}

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class MessagesStoreTest {
    private lateinit var be: FakeBackend
    private lateinit var gw: FakeGateway

    @Before fun setUp() {
        be = FakeBackend("me"); gw = FakeGateway()
        MessagesStore.configure("me", be, CoroutineScope(Dispatchers.Unconfined), { gw }, poll = false)
    }
    @After fun tearDown() { MessagesStore.reset() }

    @Test fun list_loads_peer_unread_last_message_and_job_card() {
        val c = MessagesStore.find("c1")!!
        assertEquals("Bob", c.name); assertTrue(c.verified)
        assertEquals(2, c.unread); assertEquals(2, MessagesStore.totalUnread)
        assertEquals("yo", c.last!!.text)
        assertEquals("محاسب", c.job!!.title)
        assertTrue(gw.joined.contains("c1"))
        assertTrue(MessagesStore.listLoaded)
    }

    @Test fun opening_thread_marks_seen_and_clears_unread() = runBlocking {
        val c = MessagesStore.find("c1")!!
        MessagesStore.openThread(c)
        assertEquals(3, c.messages.size); assertEquals(0, c.unread)
        assertTrue(c.messages.filter { !it.mine }.all { it.status == 2 })
        assertTrue(be.marked.contains("seen"))
    }

    @Test fun send_replaces_temp_with_server_row_and_carries_reply() = runBlocking {
        val c = MessagesStore.find("c1")!!
        MessagesStore.openThread(c)
        val target = c.messages.first { !it.mine }
        MessagesStore.send(c, "  مرحبا  ", target)
        assertEquals(1, c.messages.count { it.text == "مرحبا" })
        assertNotNull(c.messages.last().dbId)
        assertEquals(target.dbId, be.msgs.last().replyToId)
        assertEquals("مرحبا", be.msgs.last().body)
    }

    @Test fun failed_send_is_marked_and_retry_works() = runBlocking {
        val c = MessagesStore.find("c1")!!
        be.failSend = true
        MessagesStore.send(c, "x", null)
        val m = c.messages.last()
        assertTrue(m.failed); assertNull(m.dbId)
        be.failSend = false
        MessagesStore.retry(c, m)
        assertFalse(c.messages.any { it.failed }); assertNotNull(c.messages.last().dbId)
    }

    @Test fun realtime_insert_from_other_raises_unread_and_marks_delivered_when_chat_closed() {
        val c = MessagesStore.find("c1")!!
        val before = c.unread
        MessagesStore.onMessageChange("INSERT", DbMessage(50, "c1", "bob", "new", null, null, "sent", 5000L, false))
        assertEquals(before + 1, c.unread); assertEquals("new", c.last!!.text)
        assertTrue(be.marked.contains("delivered"))
    }

    @Test fun realtime_insert_while_chat_open_is_marked_seen_and_not_duplicated() = runBlocking {
        val c = MessagesStore.find("c1")!!
        MessagesStore.openThread(c)
        val dm = DbMessage(51, "c1", "bob", "live", null, null, "sent", 6000L, false)
        MessagesStore.onMessageChange("INSERT", dm); MessagesStore.onMessageChange("INSERT", dm)
        assertEquals(1, c.messages.count { it.text == "live" })
        assertEquals(0, c.unread); assertEquals(2, c.messages.last().status)
    }

    @Test fun realtime_update_changes_status_reaction_and_soft_delete() = runBlocking {
        val c = MessagesStore.find("c1")!!
        MessagesStore.openThread(c)
        MessagesStore.onMessageChange("UPDATE", DbMessage(3, "c1", "me", "yo", null, "👍", "seen", 1200L, false))
        val m = c.messages.first { it.id == "3" }
        assertEquals(2, m.status); assertEquals("👍", m.reaction)
        MessagesStore.onMessageChange("UPDATE", DbMessage(3, "c1", "me", "", null, "👍", "seen", 1200L, true))
        assertTrue(m.deleted); assertEquals("", m.text)
    }

    @Test fun react_and_delete_call_backend_optimistically() = runBlocking {
        val c = MessagesStore.find("c1")!!
        MessagesStore.openThread(c)
        val m = c.messages.first { it.id == "1" }
        MessagesStore.react(m, "❤️"); assertEquals("❤️", m.reaction)
        MessagesStore.react(m, "❤️"); assertNull(m.reaction)
        assertEquals(listOf(1L to "❤️", 1L to null), be.reactions)
        val mine = c.messages.first { it.id == "3" }
        MessagesStore.delete(mine); assertTrue(mine.deleted); assertEquals(listOf(3L), be.deleted)
    }

    @Test fun typing_and_presence_events_update_state_and_typing_ping_is_debounced() {
        val c = MessagesStore.find("c1")!!
        MessagesStore.onTyping("c1", "bob", true); assertTrue(c.typing)
        MessagesStore.onTyping("c1", "someone-else", false); assertTrue(c.typing)
        MessagesStore.onTyping("c1", "bob", false); assertFalse(c.typing)
        MessagesStore.onPresence("c1", setOf("bob", "me")); assertTrue(c.online)
        MessagesStore.onPresence("c1", setOf("me")); assertFalse(c.online)
        MessagesStore.typingPing(c); MessagesStore.typingPing(c)
        assertEquals(1, gw.typing.count { it.second })
        MessagesStore.stopTyping(c)
        assertEquals(false, gw.typing.last().second)
    }

    @Test fun start_conversation_maps_errors() = runBlocking {
        assertEquals("c1", MessagesStore.startConversation("bob", "job1").getOrNull())
        be.startError = "not_job_participants"
        val e = MessagesStore.startConversation("bob", "job1").exceptionOrNull() as MessagesException
        assertEquals("not_job_participants", e.code)
        assertEquals("يمكنك المراسلة بعد التقديم على الوظيفة", MessagesStore.startError(e.code))
    }

    @Test fun protocol_frames_parse() {
        val change = RealtimeProtocol.parse("""{"topic":"realtime:public-messaging","event":"postgres_changes","payload":{"ids":[1],"data":{"schema":"public","table":"messages","type":"INSERT","record":{"id":7,"conversation_id":"c1","sender_id":"bob","body":"hey","reply_to_id":null,"reaction":null,"status":"sent","created_at":"2026-12-04T07:02:44.123456+00:00","deleted":false}}},"ref":null}""")!!
        val (table, type, rec) = RealtimeProtocol.parseChange(change)!!
        assertEquals("messages", table); assertEquals("INSERT", type)
        val m = parseDbMessage(rec)
        assertEquals(7L, m.id); assertEquals("hey", m.body); assertNull(m.replyToId); assertTrue(m.createdAt > 0)
        val ps = RealtimeProtocol.parse("""{"topic":"realtime:conv:c1","event":"presence_state","payload":{"bob":{"metas":[{"user_id":"bob"}]}},"ref":null}""")!!
        assertEquals(setOf("bob"), RealtimeProtocol.presenceStateKeys(ps))
        val join = JSONObject(RealtimeProtocol.frame(RealtimeProtocol.convTopic("c1"), "phx_join", RealtimeProtocol.convJoinPayload("tok", "me"), "1", "1"))
        assertEquals("realtime:conv:c1", join.getString("topic"))
        assertTrue(join.getJSONObject("payload").getJSONObject("config").getBoolean("private"))
        assertEquals("tok", join.getJSONObject("payload").getString("access_token"))
        assertEquals("not_job_participants", rpcErrorCode("{\"message\":\"not_job_participants\"}"))
    }
}
