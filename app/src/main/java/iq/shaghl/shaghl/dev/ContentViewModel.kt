package iq.shaghl.shaghl.dev

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import iq.shaghl.shaghl.dev.data.ContentApi
import iq.shaghl.shaghl.dev.data.HttpException
import iq.shaghl.shaghl.dev.data.Job
import iq.shaghl.shaghl.dev.data.Post
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** One screen's list state: null data + no error = still loading.
 *  [errorDetail] carries the raw cause (dev build only) so a screenshot diagnoses the failure. */
data class ListState<T>(
    val data: List<T>? = null,
    val error: Boolean = false,
    val refreshing: Boolean = false,
    val errorDetail: String? = null,
)

/** 4av: max comment length; must match the DB CHECK constraint comments_body_len.
 *  Confirmed by the Supabase agent: trimmed body 1-250 chars. */
internal const val COMMENT_MAX_LEN = 250

internal fun describeError(e: Exception): String = when (e) {
    is HttpException -> {
        // PostgREST error bodies name the exact problem (bad column, filter, RLS...).
        val msg = try {
            org.json.JSONObject(e.body).optString("message")
        } catch (_: Exception) { "" }
        val detail = msg.ifBlank { e.body }.take(160)
        // 4av (Younis): never show the raw constraint error — friendly Arabic instead.
        if (detail.contains("comments_body_len")) {
            "التعليق طويل، الحد الأقصى $COMMENT_MAX_LEN حرف. قصّره وحاول مرة ثانية."
        } else if (detail.isBlank()) "HTTP ${e.code}" else "HTTP ${e.code}: $detail"
    }
    else -> e.javaClass.simpleName + ": " + (e.message ?: "?")
}

data class SearchState(
    val busy: Boolean = false,
    val searched: Boolean = false,
    val profiles: List<iq.shaghl.shaghl.dev.data.ProfileResult> = emptyList(),
    val jobs: List<Job> = emptyList(),
)

class ContentViewModel : ViewModel() {
    private val _jobs = MutableStateFlow(ListState<Job>())
    val jobs: StateFlow<ListState<Job>> = _jobs

    /** Jobs the viewer already applied to; drives the apply button state. */
    private val _appliedJobIds = MutableStateFlow<Set<String>>(emptySet())
    val appliedJobIds: StateFlow<Set<String>> = _appliedJobIds

    /** The viewer's account type; gates the post-a-job entry (employer/company only). */
    private val _accountType = MutableStateFlow<String?>(null)
    val accountType: StateFlow<String?> = _accountType

    /** Exact reason the account-type fetch failed (dev build diagnosis), shown on the jobs tab. */
    private val _accountTypeError = MutableStateFlow<String?>(null)
    val accountTypeError: StateFlow<String?> = _accountTypeError

    fun loadAccountType(token: suspend () -> String?, refresh: suspend () -> String?, userId: String) {
        viewModelScope.launch {
            _accountTypeError.value = null
            var lastError: Exception? = null
            // Two attempts: a cold-start blip on Iraqi 4G must not hide the post-a-job entry.
            for (attempt in 1..2) {
                try {
                    _accountType.value = withContext(Dispatchers.IO) {
                        fetchWithRetry(token, refresh) { ContentApi.myAccountType(it, userId) }
                    }
                    return@launch
                } catch (e: Exception) {
                    lastError = e
                    if (attempt == 1) kotlinx.coroutines.delay(2_000)
                }
            }
            // Both attempts failed: the entry stays hidden and the jobs tab shows why.
            _accountTypeError.value = describeError(lastError ?: Exception("unknown"))
        }
    }

    /** Post a job: refresh the terms gate, find-or-create the employer's own company row
     *  (blank name = no company link), insert, then reload the jobs list. */
    suspend fun postJob(
        token: suspend () -> String?,
        refresh: suspend () -> String?,
        userId: String,
        companyName: String,
        title: String,
        description: String,
        jobType: String,
        governorateId: Int,
        areaId: Int?,
        salaryText: String?,
        qualifications: String? = null,
    ): Result<Unit> = try {
        withContext(Dispatchers.IO) {
            fetchWithRetry(token, refresh) { bearer ->
                // Migration 0007 blocks job inserts until terms_accepted_at is set; accepting
                // here covers accounts created before signup metadata carried the flag.
                val companyId = if (companyName.isBlank()) null
                    else ContentApi.findOrCreateCompany(bearer, userId, companyName)
                ContentApi.postJob(bearer, userId, companyId, title, description, jobType, governorateId, areaId, salaryText, qualifications)
            }
        }
        loadJobs(token, refresh, refreshOnly = true)
        Result.success(Unit)
    } catch (e: Exception) { Result.failure(e) }

    suspend fun updateJob(
        token: suspend () -> String?, refresh: suspend () -> String?, jobId: String,
        title: String, description: String, jobType: String, governorateId: Int,
        areaId: Int?, salaryText: String?, qualifications: String? = null,
        writeQualifications: Boolean = false,
    ): Result<Unit> = try {
        withContext(Dispatchers.IO) {
            fetchWithRetry(token, refresh) {
                ContentApi.updateJob(it, jobId, title, description, jobType, governorateId, areaId, salaryText, qualifications, writeQualifications)
            }
        }
        loadJobs(token, refresh, refreshOnly = true)
        Result.success(Unit)
    } catch (e: Exception) { Result.failure(e) }

    suspend fun fetchJob(
        token: suspend () -> String?, refresh: suspend () -> String?, jobId: String,
    ): Result<iq.shaghl.shaghl.dev.data.Job?> = try {
        Result.success(withContext(Dispatchers.IO) { fetchWithRetry(token, refresh) { ContentApi.getJob(it, jobId) } })
    } catch (e: Exception) { Result.failure(e) }

    suspend fun deleteJob(
        token: suspend () -> String?, refresh: suspend () -> String?, jobId: String,
    ): Result<Unit> = try {
        withContext(Dispatchers.IO) { fetchWithRetry(token, refresh) { ContentApi.deleteJob(it, jobId) } }
        loadJobs(token, refresh, refreshOnly = true)
        Result.success(Unit)
    } catch (e: Exception) { Result.failure(e) }

    suspend fun reportJob(
        token: suspend () -> String?, refresh: suspend () -> String?,
        userId: String, jobId: String, reason: String,
    ): Result<Unit> = try {
        withContext(Dispatchers.IO) {
            fetchWithRetry(token, refresh) { ContentApi.reportJob(it, userId, jobId, reason) }
        }
        Result.success(Unit)
    } catch (e: Exception) { Result.failure(e) }

    /** Districts (أقضية) of one governorate, for the post-a-job form. */
    suspend fun loadAreas(
        token: suspend () -> String?,
        refresh: suspend () -> String?,
        governorateId: Int,
    ): Result<List<iq.shaghl.shaghl.dev.data.Area>> = try {
        Result.success(
            withContext(Dispatchers.IO) {
                fetchWithRetry(token, refresh) { ContentApi.listAreas(it, governorateId) }
            }
        )
    } catch (e: Exception) { Result.failure(e) }

    fun loadAppliedJobIds(token: suspend () -> String?, refresh: suspend () -> String?, userId: String) {
        viewModelScope.launch {
            try {
                val ids = withContext(Dispatchers.IO) {
                    fetchWithRetry(token, refresh) { ContentApi.myAppliedJobIds(it, userId) }
                }
                _appliedJobIds.value = ids
            } catch (e: Exception) { /* keep the old set; the button just stays enabled */ }
        }
    }

    /** Apply to a job. Returns failure("already_applied") on the unique-violation path. */
    suspend fun applyToJob(
        token: suspend () -> String?,
        refresh: suspend () -> String?,
        userId: String,
        jobId: String,
        coverMessage: String?,
    ): Result<Unit> = try {
        withContext(Dispatchers.IO) {
            fetchWithRetry(token, refresh) { ContentApi.applyToJob(it, jobId, userId, coverMessage) }
        }
        _appliedJobIds.value = _appliedJobIds.value + jobId
        Result.success(Unit)
    } catch (e: HttpException) {
        if (e.code == 409) {
            _appliedJobIds.value = _appliedJobIds.value + jobId
            Result.failure(Exception("already_applied"))
        } else Result.failure(e)
    } catch (e: Exception) { Result.failure(e) }

    internal val _posts = MutableStateFlow(ListState<Post>())
    val posts: StateFlow<ListState<Post>> = _posts

    // 4f: locally saved (bookmarked) platform post ids, per user.
    private val _savedPostIds = MutableStateFlow<Set<String>>(emptySet())
    val savedPostIds: StateFlow<Set<String>> = _savedPostIds
    fun loadSavedPosts(context: android.content.Context, userId: String) {
        _savedPostIds.value = SavedPostsStore.load(context, userId)
    }
    fun toggleSavedPost(context: android.content.Context, userId: String, postId: String) {
        _savedPostIds.value = SavedPostsStore.toggle(context, userId, postId)
    }

    fun loadJobs(token: suspend () -> String?, refresh: suspend () -> String?, refreshOnly: Boolean = false) {
        viewModelScope.launch {
            _jobs.value = _jobs.value.copy(error = false, refreshing = refreshOnly)
            var lastError: Exception? = null
            // Up to two full attempts on first load: a cold-start blip on Iraqi 4G must not stick.
            for (attempt in 1..2) {
                try {
                    val rows = withContext(Dispatchers.IO) {
                        fetchWithRetry(token, refresh) { ContentApi.listJobs(it) }
                    }
                    _jobs.value = ListState(data = rows)
                    return@launch
                } catch (e: Exception) {
                    lastError = e
                    if (attempt == 1 && _jobs.value.data == null) kotlinx.coroutines.delay(2_000) else break
                }
            }
            val e = lastError ?: return@launch
            if (refreshOnly && _jobs.value.data != null) {
                _jobs.value = _jobs.value.copy(refreshing = false) // keep old data on refresh failure
            } else {
                _jobs.value = ListState(error = true, errorDetail = describeError(e))
            }
        }
    }

    fun loadPosts(token: suspend () -> String?, refresh: suspend () -> String?, userId: String, refreshOnly: Boolean = false) {
        viewModelScope.launch {
            _posts.value = _posts.value.copy(error = false, refreshing = refreshOnly)
            try {
                val rows = withContext(Dispatchers.IO) {
                    fetchWithRetry(token, refresh) { ContentApi.listPosts(it, userId) }
                }
                _posts.value = ListState(data = rows)
            } catch (e: Exception) {
                if (refreshOnly && _posts.value.data != null) {
                    _posts.value = _posts.value.copy(refreshing = false)
                } else {
                    _posts.value = ListState(error = true)
                }
            }
        }
    }

    private val _notifications = MutableStateFlow(ListState<iq.shaghl.shaghl.dev.data.AppNotification>())
    val notifications: StateFlow<ListState<iq.shaghl.shaghl.dev.data.AppNotification>> = _notifications

    /** Unread notifications, for the bell badge. */
    val unreadNotifications: StateFlow<Int> = _notifications
        .map { state -> state.data?.count { !it.isRead } ?: 0 }
        .stateIn(viewModelScope, SharingStarted.Eagerly, 0)

    private var notificationWatch: kotlinx.coroutines.Job? = null

    /**
     * Foreground notification watcher (user, Dec 12 2026): a realtime signal
     * for INSERTs on public.notifications plus a 15s poll. The poll guarantees
     * delivery when the socket drops on Iraqi mobile data; the socket only
     * makes it instant when it is up.
     */
    fun startNotificationWatch(
        token: suspend () -> String?,
        refresh: suspend () -> String?,
        userId: String?,
    ) {
        if (userId == null || notificationWatch?.isActive == true) return
        notificationWatch = viewModelScope.launch {
            val realtime = iq.shaghl.shaghl.dev.data.NotificationsRealtime(userId, token, this) {
                launch { silentNotifications(token, refresh) }
            }
            realtime.start()
            try {
                silentNotifications(token, refresh)
                while (isActive) {
                    kotlinx.coroutines.delay(15_000)
                    silentNotifications(token, refresh)
                }
            } finally {
                realtime.stop()
            }
        }
    }

    /** Refresh without touching the loading/error UI: a poll must never flash an error. */
    private suspend fun silentNotifications(token: suspend () -> String?, refresh: suspend () -> String?) {
        try {
            val rows = withContext(Dispatchers.IO) {
                fetchWithRetry(token, refresh) { ContentApi.listNotifications(it) }
            }
            _notifications.value = ListState(data = rows)
        } catch (_: Exception) { /* keep the last good list */ }
    }

    private val _applications = MutableStateFlow(ListState<iq.shaghl.shaghl.dev.data.ApplicationItem>())
    val applications: StateFlow<ListState<iq.shaghl.shaghl.dev.data.ApplicationItem>> = _applications

    private val _search = MutableStateFlow(SearchState())
    val search: StateFlow<SearchState> = _search

    fun loadNotifications(token: suspend () -> String?, refresh: suspend () -> String?, refreshOnly: Boolean = false) {
        viewModelScope.launch {
            _notifications.value = _notifications.value.copy(error = false, refreshing = refreshOnly)
            try {
                val rows = withContext(Dispatchers.IO) {
                    fetchWithRetry(token, refresh) { ContentApi.listNotifications(it) }
                }
                _notifications.value = ListState(data = rows)
            } catch (e: Exception) {
                if (refreshOnly && _notifications.value.data != null) {
                    _notifications.value = _notifications.value.copy(refreshing = false)
                } else {
                    _notifications.value = ListState(error = true)
                }
            }
        }
    }

    fun markAllNotificationsRead(token: suspend () -> String?, refresh: suspend () -> String?) {
        val current = _notifications.value.data
        if (current != null) {
            _notifications.value = _notifications.value.copy(data = current.map { it.copy(isRead = true) })
        }
        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    fetchWithRetry(token, refresh) { ContentApi.markAllNotificationsRead(it); 0 }
                }
            } catch (e: Exception) {
                if (current != null) _notifications.value = _notifications.value.copy(data = current)
            }
        }
    }

    fun loadApplications(token: suspend () -> String?, refresh: suspend () -> String?, refreshOnly: Boolean = false) {
        viewModelScope.launch {
            _applications.value = _applications.value.copy(error = false, refreshing = refreshOnly)
            try {
                val rows = withContext(Dispatchers.IO) {
                    fetchWithRetry(token, refresh) { ContentApi.listApplications(it) }
                }
                _applications.value = ListState(data = rows)
            } catch (e: Exception) {
                if (refreshOnly && _applications.value.data != null) {
                    _applications.value = _applications.value.copy(refreshing = false)
                } else {
                    _applications.value = ListState(error = true)
                }
            }
        }
    }

    fun runSearch(q: String, token: suspend () -> String?, refresh: suspend () -> String?) {
        val t = q.trim()
        if (t.isEmpty()) return
        _search.value = SearchState(busy = true, searched = true)
        viewModelScope.launch {
            try {
                val (profiles, jobs) = withContext(Dispatchers.IO) {
                    val p = fetchWithRetry(token, refresh) { ContentApi.searchProfiles(it, t) }
                    val j = fetchWithRetry(token, refresh) { ContentApi.searchJobs(it, t) }
                    p to j
                }
                _search.value = SearchState(busy = false, searched = true, profiles = profiles, jobs = jobs)
            } catch (e: Exception) {
                _search.value = SearchState(busy = false, searched = true)
            }
        }
    }

    // ---- Platform (المنصة) phase 4a: comments, create, delete, report, daily limit ----

    /** Comments of the post currently open in details. */
    // internal (not private) so UI tests can seed comments directly.
    internal val _postComments = MutableStateFlow(ListState<iq.shaghl.shaghl.dev.data.PostComment>())
    val postComments: StateFlow<ListState<iq.shaghl.shaghl.dev.data.PostComment>> = _postComments

    /** Viewer is a platform admin (delete anything, admin badge). Column read is lenient
     *  in the API; a backend without is_admin yields false. */
    private val _isPlatformAdmin = MutableStateFlow(false)
    val isPlatformAdmin: StateFlow<Boolean> = _isPlatformAdmin

    /** Posts the viewer published today (Iraq day); drives the remaining pill. */
    private val _postsUsedToday = MutableStateFlow<Int?>(null)
    val postsUsedToday: StateFlow<Int?> = _postsUsedToday

    fun loadComments(token: suspend () -> String?, refresh: suspend () -> String?, postId: String, refreshOnly: Boolean = false) {
        viewModelScope.launch {
            _postComments.value = _postComments.value.copy(error = false, refreshing = refreshOnly)
            try {
                val rows = withContext(Dispatchers.IO) {
                    fetchWithRetry(token, refresh) { ContentApi.listComments(it, postId) }
                }
                _postComments.value = ListState(data = rows)
            } catch (e: Exception) {
                if (refreshOnly && _postComments.value.data != null) {
                    _postComments.value = _postComments.value.copy(refreshing = false)
                } else {
                    _postComments.value = ListState(error = true, errorDetail = describeError(e))
                }
            }
        }
    }

    fun loadPlatformMeta(token: suspend () -> String?, refresh: suspend () -> String?, userId: String) {
        viewModelScope.launch {
            try {
                val used = withContext(Dispatchers.IO) {
                    fetchWithRetry(token, refresh) { ContentApi.myPostsSinceIraqDayStart(it, userId) }
                }
                _postsUsedToday.value = used
            } catch (_: Exception) { /* pill stays hidden */ }
            try {
                val admin = withContext(Dispatchers.IO) {
                    fetchWithRetry(token, refresh) { ContentApi.myIsAdmin(it, userId) }
                }
                _isPlatformAdmin.value = admin
            } catch (_: Exception) { /* stays false */ }
        }
    }

    suspend fun addPostComment(
        token: suspend () -> String?, refresh: suspend () -> String?,
        userId: String, postId: String, body: String,
    ): Result<Unit> = try {
        withContext(Dispatchers.IO) { fetchWithRetry(token, refresh) { ContentApi.addComment(it, postId, userId, body) } }
        loadComments(token, refresh, postId, refreshOnly = true)
        bumpCommentCount(postId, +1)
        Result.success(Unit)
    } catch (e: Exception) { Result.failure(e) }

    suspend fun deletePostComment(
        token: suspend () -> String?, refresh: suspend () -> String?,
        postId: String, commentId: String,
    ): Result<Unit> = try {
        withContext(Dispatchers.IO) { fetchWithRetry(token, refresh) { ContentApi.deleteComment(it, commentId) } }
        loadComments(token, refresh, postId, refreshOnly = true)
        bumpCommentCount(postId, -1)
        Result.success(Unit)
    } catch (e: Exception) { Result.failure(e) }

    private fun bumpCommentCount(postId: String, delta: Int) {
        val current = _posts.value.data ?: return
        _posts.value = _posts.value.copy(data = current.map {
            if (it.id == postId) it.copy(commentCount = (it.commentCount + delta).coerceAtLeast(0)) else it
        })
    }

    suspend fun publishPost(
        token: suspend () -> String?, refresh: suspend () -> String?,
        userId: String, body: String?, media: List<Pair<ByteArray, String>>,
        onProgress: (uploaded: Int, total: Int) -> Unit = { _, _ -> },
    ): Result<Unit> = try {
        withContext(Dispatchers.IO) {
            fetchWithRetry(token, refresh) { bearer ->
                val urls = media.mapIndexed { i, (bytes, mime) ->
                    val ext = when {
                        mime.contains("png") -> "png"
                        mime.contains("webp") -> "webp"
                        mime.contains("mp4") -> "mp4"
                        mime.contains("quicktime") -> "mov"
                        // 4e: the server classifies by extension (.mp4/.mov/.webm = video), so
                        // webm must keep its own extension, not the generic mp4 fallback.
                        mime.contains("webm") -> "webm"
                        mime.startsWith("video") -> "mp4"
                        else -> "jpg"
                    }
                    ContentApi.uploadPostMedia(bearer, bytes, mime, "$userId/${System.currentTimeMillis()}_$i.$ext")
                        .also { onProgress(i + 1, media.size) }
                }
                ContentApi.createPost(bearer, userId, body, urls)
            }
        }
        _postsUsedToday.value = (_postsUsedToday.value ?: 0) + 1
        loadPosts(token, refresh, userId, refreshOnly = true)
        Result.success(Unit)
    } catch (e: Exception) { Result.failure(e) }

    /** 4f: edit a post's body, then refresh the feed. */
    suspend fun editPost(
        token: suspend () -> String?, refresh: suspend () -> String?,
        postId: String, body: String,
    ): Result<Unit> = try {
        withContext(Dispatchers.IO) {
            fetchWithRetry(token, refresh) { bearer -> ContentApi.updatePost(bearer, postId, body) }
        }
        _posts.value = _posts.value.copy(
            data = _posts.value.data?.map { if (it.id == postId) it.copy(body = body.trim()) else it })
        Result.success(Unit)
    } catch (e: Exception) { Result.failure(e) }

    suspend fun removePost(
        token: suspend () -> String?, refresh: suspend () -> String?,
        userId: String, postId: String,
    ): Result<Unit> = try {
        withContext(Dispatchers.IO) { fetchWithRetry(token, refresh) { ContentApi.deletePost(it, postId) } }
        loadPosts(token, refresh, userId, refreshOnly = true)
        // 4h: re-count today's posts from the server so deleting a post frees its slot.
        try {
            _postsUsedToday.value = withContext(Dispatchers.IO) {
                fetchWithRetry(token, refresh) { ContentApi.myPostsSinceIraqDayStart(it, userId) }
            }
        } catch (_: Exception) { /* next loadPlatformMeta re-syncs */ }
        Result.success(Unit)
    } catch (e: Exception) { Result.failure(e) }

    suspend fun reportPlatformPost(
        token: suspend () -> String?, refresh: suspend () -> String?,
        userId: String, postId: String, reason: String,
    ): Result<Unit> = try {
        withContext(Dispatchers.IO) { fetchWithRetry(token, refresh) { ContentApi.reportPost(it, userId, postId, reason) } }
        Result.success(Unit)
    } catch (e: Exception) { Result.failure(e) }

    /** Optimistic like toggle; rolls back on failure. */
    fun toggleLike(
        postId: String,
        userId: String,
        token: suspend () -> String?,
        refresh: suspend () -> String?,
        onApplied: (Boolean) -> Unit = {},
    ) {
        val current = _posts.value.data ?: return
        val updated = current.map {
            if (it.id == postId) it.copy(
                likedByMe = !it.likedByMe,
                likeCount = it.likeCount + if (it.likedByMe) -1 else 1,
            ) else it
        }
        _posts.value = _posts.value.copy(data = updated)
        viewModelScope.launch {
            try {
                val liked = updated.first { it.id == postId }.likedByMe
                withContext(Dispatchers.IO) {
                    fetchWithRetry(token, refresh) { ContentApi.setLiked(it, userId, postId, liked); 0 }
                }
                // 4h: sound+haptic fire only after the server confirms (Younis, old behavior).
                onApplied(liked)
            } catch (e: Exception) {
                _posts.value = _posts.value.copy(data = current) // rollback
            }
        }
    }

    /** True when a write was refused with terms_not_accepted, or the profile has no consent yet. */
    val termsRequired = MutableStateFlow(false)
    val termsChecked = MutableStateFlow(false)

    fun checkTerms(token: suspend () -> String?, refresh: suspend () -> String?, userId: String) {
        viewModelScope.launch {
            try {
                val ok = withContext(Dispatchers.IO) { fetchWithRetry(token, refresh) { ContentApi.termsAccepted(it, userId) } }
                if (!ok) termsRequired.value = true
            } catch (_: Exception) { }
            termsChecked.value = true
        }
    }

    /** Explicit user consent (button on the consent screen), then the accept_terms RPC. */
    suspend fun acceptTermsNow(token: suspend () -> String?, refresh: suspend () -> String?): Result<Unit> = try {
        withContext(Dispatchers.IO) { fetchWithRetry(token, refresh) { ContentApi.acceptTerms(it) } }
        termsRequired.value = false
        Result.success(Unit)
    } catch (e: Exception) { Result.failure(e) }

    private suspend fun <T> fetchWithRetry(
        token: suspend () -> String?,
        refresh: suspend () -> String?,
        block: (String) -> T,
    ): T {
        val t = token() ?: throw HttpException(401)
        try {
            return block(t)
        } catch (e: HttpException) {
            if (e.message?.contains("terms_not_accepted") == true) { termsRequired.value = true; throw e }
            if (e.code != 401) throw e
        }
        val t2 = refresh() ?: throw HttpException(401)
        return block(t2)
    }
}
