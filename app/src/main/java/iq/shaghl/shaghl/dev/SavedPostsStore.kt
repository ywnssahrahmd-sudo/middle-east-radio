package iq.shaghl.shaghl.dev

import android.content.Context

/** 4f: per-user saved (bookmarked) platform posts. LOCAL storage only — the backend rule
 *  forbids new tables/DDL, so bookmarks live in SharedPreferences on the device.
 *  (A Supabase "saved_posts" table can replace this later without touching callers.) */
object SavedPostsStore {
    private const val PREFS = "shaghl_platform"

    private fun key(userId: String) = "saved_posts_$userId"

    fun load(context: Context, userId: String): Set<String> =
        runCatching {
            context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .getStringSet(key(userId), emptySet())?.toSet() ?: emptySet()
        }.getOrDefault(emptySet())

    fun toggle(context: Context, userId: String, postId: String): Set<String> {
        val current = load(context, userId)
        val next = if (postId in current) current - postId else current + postId
        runCatching {
            context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .edit().putStringSet(key(userId), next).apply()
        }
        return next
    }
}
