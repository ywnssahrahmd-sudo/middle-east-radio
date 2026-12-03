package iq.shaghl.shaghl.dev

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import iq.shaghl.shaghl.dev.data.ContentApi
import iq.shaghl.shaghl.dev.data.HttpException
import iq.shaghl.shaghl.dev.data.Job
import iq.shaghl.shaghl.dev.data.Post
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** One screen's list state: null data + no error = still loading. */
data class ListState<T>(
    val data: List<T>? = null,
    val error: Boolean = false,
    val refreshing: Boolean = false,
)

class ContentViewModel : ViewModel() {
    private val _jobs = MutableStateFlow(ListState<Job>())
    val jobs: StateFlow<ListState<Job>> = _jobs

    private val _posts = MutableStateFlow(ListState<Post>())
    val posts: StateFlow<ListState<Post>> = _posts

    fun loadJobs(token: suspend () -> String?, refresh: suspend () -> String?, refreshOnly: Boolean = false) {
        viewModelScope.launch {
            _jobs.value = _jobs.value.copy(error = false, refreshing = refreshOnly)
            try {
                val rows = withContext(Dispatchers.IO) {
                    fetchWithRetry(token, refresh) { ContentApi.listJobs(it) }
                }
                _jobs.value = ListState(data = rows)
            } catch (e: Exception) {
                if (refreshOnly && _jobs.value.data != null) {
                    _jobs.value = _jobs.value.copy(refreshing = false) // keep old data on refresh failure
                } else {
                    _jobs.value = ListState(error = true)
                }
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

    /** Optimistic like toggle; rolls back on failure. */
    fun toggleLike(postId: String, userId: String, token: suspend () -> String?, refresh: suspend () -> String?) {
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
                withContext(Dispatchers.IO) {
                    val liked = updated.first { it.id == postId }.likedByMe
                    fetchWithRetry(token, refresh) { ContentApi.setLiked(it, userId, postId, liked); 0 }
                }
            } catch (e: Exception) {
                _posts.value = _posts.value.copy(data = current) // rollback
            }
        }
    }

    private suspend fun <T> fetchWithRetry(
        token: suspend () -> String?,
        refresh: suspend () -> String?,
        block: (String) -> T,
    ): T {
        val t = token() ?: throw HttpException(401)
        try {
            return block(t)
        } catch (e: HttpException) {
            if (e.code != 401) throw e
        }
        val t2 = refresh() ?: throw HttpException(401)
        return block(t2)
    }
}
