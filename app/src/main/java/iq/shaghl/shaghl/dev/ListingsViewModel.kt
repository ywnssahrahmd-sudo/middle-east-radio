package iq.shaghl.shaghl.dev

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import iq.shaghl.shaghl.dev.data.ContentApi
import iq.shaghl.shaghl.dev.data.GovName
import iq.shaghl.shaghl.dev.data.HttpException
import iq.shaghl.shaghl.dev.data.Listing
import iq.shaghl.shaghl.dev.data.ListingsApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Post-listing submit state: one in-flight request, one error, one success. */
data class PostListingState(
    val busy: Boolean = false,
    val error: String? = null,
    val done: Boolean = false,
)

/** العقارات data: the public listings feed, the paid feed home reads, governorate names. */
class ListingsViewModel : ViewModel() {
    private val _listings = MutableStateFlow(ListState<Listing>())
    val listings: StateFlow<ListState<Listing>> = _listings

    private val _paid = MutableStateFlow(ListState<Listing>())
    val paid: StateFlow<ListState<Listing>> = _paid

    private val _governorates = MutableStateFlow<Map<Int, GovName>>(emptyMap())
    val governorates: StateFlow<Map<Int, GovName>> = _governorates

    /** Districts (أقضية) of the selected governorate, for the post screen. */
    private val _areas = MutableStateFlow<List<Triple<Int, String, String>>>(emptyList())
    val areas: StateFlow<List<Triple<Int, String, String>>> = _areas

    /** The viewer's own governorate; the العقارات filter starts on it. */
    private val _myGovernorate = MutableStateFlow<Int?>(null)
    val myGovernorate: StateFlow<Int?> = _myGovernorate

    /** Blocked accounts: their listings are filtered out of the feed and home. */
    private val _blocked = MutableStateFlow<Set<String>>(emptySet())

    /** Report flow for one listing: null = dialog closed. */
    private val _reporting = MutableStateFlow<String?>(null)
    val reporting: StateFlow<String?> = _reporting
    private val _reportNote = MutableStateFlow<String?>(null)
    val reportNote: StateFlow<String?> = _reportNote

    private val _post = MutableStateFlow(PostListingState())
    val post: StateFlow<PostListingState> = _post

    /** Run a call with the session token; on 401 refresh once and retry. */
    private suspend fun <T> withToken(
        token: suspend () -> String?,
        refresh: suspend () -> String?,
        block: (String) -> T,
    ): T {
        val first = token() ?: throw IllegalStateException("no-session")
        return try {
            block(first)
        } catch (e: HttpException) {
            if (e.code != 401) throw e
            val second = refresh() ?: throw e
            block(second)
        }
    }

    private fun visible(rows: List<Listing>): List<Listing> =
        if (_blocked.value.isEmpty()) rows else rows.filter { it.ownerId !in _blocked.value }

    fun loadBlocks(token: suspend () -> String?, refresh: suspend () -> String?, userId: String?) {
        if (userId == null) return
        viewModelScope.launch {
            try {
                val ids = withContext(Dispatchers.IO) {
                    withToken(token, refresh) { ListingsApi.blockedIds(it, userId) }
                }
                _blocked.value = ids
                if (ids.isNotEmpty()) {
                    _listings.value = _listings.value.copy(
                        data = _listings.value.data?.filter { it.ownerId !in ids },
                    )
                    _paid.value = _paid.value.copy(data = _paid.value.data?.filter { it.ownerId !in ids })
                }
            } catch (_: Exception) { /* keep the feed */ }
        }
    }

    fun openReport(listingId: String) { _reportNote.value = null; _reporting.value = listingId }
    fun closeReport() { _reporting.value = null }

    fun submitReport(
        token: suspend () -> String?,
        refresh: suspend () -> String?,
        userId: String?,
        reason: String,
    ) {
        val listingId = _reporting.value ?: return
        if (userId == null) { _reportNote.value = "تعذّر الإرسال"; return }
        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    withToken(token, refresh) { ListingsApi.reportListing(it, userId, listingId, reason) }
                }
                _reporting.value = null
                _reportNote.value = "تم إرسال البلاغ"
            } catch (e: Exception) {
                _reportNote.value = describeError(e)
            }
        }
    }

    /** Resolve photo paths to short-lived signed URLs (the bucket is private). */
    private fun sign(rows: List<Listing>, bearer: String): List<Listing> {
        val paths = rows.flatMap { it.photoPaths }.distinct()
        if (paths.isEmpty()) return rows
        val map = try { ListingsApi.signPhotos(bearer, paths) } catch (_: Exception) { emptyMap() }
        return rows.map { row ->
            if (row.photoPaths.isEmpty()) row
            else row.copy(photoUrls = row.photoPaths.mapNotNull { map[it] })
        }
    }

    fun load(token: suspend () -> String?, refresh: suspend () -> String?, refreshOnly: Boolean = false) {
        viewModelScope.launch {
            _listings.value = _listings.value.copy(error = false, refreshing = refreshOnly)
            var last: Exception? = null
            for (attempt in 1..2) {
                try {
                    val rows = withContext(Dispatchers.IO) {
                        withToken(token, refresh) { bearer -> sign(ListingsApi.list(bearer), bearer) }
                    }
                    _listings.value = ListState(data = visible(rows))
                    return@launch
                } catch (e: Exception) {
                    last = e
                    if (attempt == 1 && _listings.value.data == null) kotlinx.coroutines.delay(2_000) else break
                }
            }
            val e = last ?: return@launch
            if (refreshOnly && _listings.value.data != null) {
                _listings.value = _listings.value.copy(refreshing = false)
            } else {
                _listings.value = ListState(error = true, errorDetail = describeError(e))
            }
        }
    }

    /** Home's paid feed: is_paid rows only. */
    fun loadPaid(token: suspend () -> String?, refresh: suspend () -> String?) {
        viewModelScope.launch {
            _paid.value = _paid.value.copy(error = false)
            try {
                val rows = withContext(Dispatchers.IO) {
                    withToken(token, refresh) { bearer ->
                        sign(ListingsApi.list(bearer, paidOnly = true, limit = 10), bearer)
                    }
                }
                _paid.value = ListState(data = visible(rows))
            } catch (e: Exception) {
                _paid.value = ListState(error = true, errorDetail = describeError(e))
            }
        }
    }

    fun loadGovernorates(token: suspend () -> String?, refresh: suspend () -> String?) {
        if (_governorates.value.isNotEmpty()) return
        viewModelScope.launch {
            try {
                val map = withContext(Dispatchers.IO) {
                    withToken(token, refresh) { ListingsApi.governorates(it) }
                }
                if (map.isNotEmpty()) _governorates.value = map
            } catch (_: Exception) { /* cosmetic */ }
        }
    }

    fun loadAreas(token: suspend () -> String?, refresh: suspend () -> String?, governorateId: Int?) {
        if (governorateId == null) { _areas.value = emptyList(); return }
        viewModelScope.launch {
            _areas.value = emptyList()
            try {
                val list = withContext(Dispatchers.IO) {
                    withToken(token, refresh) { ContentApi.liveAreas(it, governorateId) }
                }
                _areas.value = list
            } catch (_: Exception) { _areas.value = emptyList() }
        }
    }

    fun loadMyGovernorate(token: suspend () -> String?, refresh: suspend () -> String?, userId: String?) {
        if (userId == null || _myGovernorate.value != null) return
        viewModelScope.launch {
            try {
                val id = withContext(Dispatchers.IO) {
                    withToken(token, refresh) { ListingsApi.myGovernorate(it, userId) }
                }
                if (id != null) _myGovernorate.value = id
            } catch (_: Exception) { /* filter simply starts on "all" */ }
        }
    }

    fun resetPost() { _post.value = PostListingState() }

    fun clearPostError() { _post.value = _post.value.copy(error = null) }

    /**
     * Upload the photos first, then insert the row. If the insert fails the
     * staged objects are deleted again (rollback), so no orphan photos are left
     * in the bucket. Photos are only reachable through a signed URL once the
     * listing row exists and is active.
     */
    fun submit(
        token: suspend () -> String?,
        refresh: suspend () -> String?,
        userId: String?,
        purpose: String,
        propertyType: String,
        title: String,
        description: String?,
        priceText: String,
        areaText: String,
        roomsText: String,
        bathsText: String,
        districtText: String?,
        governorateId: Int?,
        areaId: Int?,
        photos: List<Pair<ByteArray, String>>,
    ) {
        if (_post.value.busy) return
        val price = priceText.trim().toLongOrNull()
        if (title.trim().length < 3) {
            _post.value = PostListingState(error = "العنوان قصير جداً (٣ أحرف على الأقل).")
            return
        }
        if (price == null || price < 0) {
            _post.value = PostListingState(error = "اكتب سعراً صحيحاً.")
            return
        }
        if (governorateId == null) {
            _post.value = PostListingState(error = "اختر المحافظة.")
            return
        }
        _post.value = PostListingState(busy = true)
        viewModelScope.launch {
            // Moderation: refuse text that hits the banned-words list before uploading anything.
            val hit = try {
                withContext(Dispatchers.IO) {
                    withToken(token, refresh) { bearer ->
                        val words = ListingsApi.bannedWords(bearer)
                        val text = (title + " " + (description ?: "")).lowercase()
                        words.firstOrNull { w -> w.length > 1 && text.contains(w.lowercase()) }
                    }
                }
            } catch (_: Exception) { null }
            if (hit != null) {
                _post.value = PostListingState(error = "النص يحتوي كلمة غير مسموحة. عدّل الإعلان وحاول مرة أخرى.")
                return@launch
            }
            try {
                val owner = userId ?: throw IllegalStateException("no-session")
                // The listing id is generated here so photos land under
                // <owner>/<listing>/ and the storage policy can tie a photo to its row.
                val listingId = java.util.UUID.randomUUID().toString()
                var uploaded = emptyList<String>()
                try {
                uploaded = withContext(Dispatchers.IO) {
                    withToken(token, refresh) { bearer ->
                        photos.map { (bytes, ext) -> ListingsApi.uploadPhoto(bearer, owner, listingId, bytes, ext) }
                    }
                }
                withContext(Dispatchers.IO) {
                    withToken(token, refresh) { bearer ->
                        ListingsApi.create(
                            bearer = bearer,
                            listingId = listingId,
                            ownerId = owner,
                            purpose = purpose,
                            propertyType = propertyType,
                            title = title,
                            description = description,
                            price = price,
                            areaSqm = areaText.trim().toIntOrNull(),
                            rooms = roomsText.trim().toIntOrNull(),
                            baths = bathsText.trim().toIntOrNull(),
                            governorateId = governorateId,
                            areaId = areaId,
                            districtText = districtText,
                            photoPaths = uploaded,
                        )
                    }
                }
                _post.value = PostListingState(done = true)
                } catch (e: Exception) {
                    // Rollback: the insert failed, so remove the staged photos instead
                    // of leaving orphans in the bucket.
                    if (uploaded.isNotEmpty()) {
                        try {
                            withContext(Dispatchers.IO) {
                                withToken(token, refresh) { bearer -> ListingsApi.deletePhotos(bearer, uploaded) }
                            }
                        } catch (_: Exception) { /* the purge helper lists what survives */ }
                    }
                    _post.value = PostListingState(error = describeError(e))
                }
            } catch (e: Exception) {
                _post.value = PostListingState(error = describeError(e))
            }
        }
    }
}
