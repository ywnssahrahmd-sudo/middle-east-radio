package iq.shaghl.shaghl.dev

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter

/** Platform (المنصة) rules — ported from the old app's platform screen (pre-v60 logic):
 *  daily post limit with Iraq-midnight reset, media caps, banned-words list, Arabic
 *  relative time. Pure Kotlin, unit-tested. */
object PlatformRules {
    const val MAX_DAILY_POSTS = 3
    const val MAX_IMAGES_PER_POST = 9
    const val MAX_VIDEOS_PER_POST = 2
    const val MAX_POST_WORDS = 1000
    const val ADMIN_HANDLE = "shoghl.iq"
    val IRAQ_ZONE: ZoneId = ZoneId.of("Asia/Baghdad")

    private val bannedWords = listOf(
        "احتيال", "نصب", "قمار", "مخدرات", "سلاح", "كراهية", "شتيمة", "scam", "spam",
    )

    /** First banned word found in [input] (trimmed, lowercased, substring), else null. */
    fun findBannedWord(input: String): String? {
        val normalized = input.trim().lowercase()
        return bannedWords.firstOrNull { normalized.contains(it.lowercase()) }
    }

    fun currentIraqDate(): LocalDate = LocalDate.now(IRAQ_ZONE)

    /** Start of the current Iraq day, as an Instant (for created_at >= this). */
    fun currentIraqDayStart(): Instant =
        LocalDate.now(IRAQ_ZONE).atStartOfDay(IRAQ_ZONE).toInstant()

    /** ISO-8601 for PostgREST gte filters. */
    fun currentIraqDayStartIso(): String = currentIraqDayStart().toString()

    fun formatRelativeTimeArabic(timestampMillis: Long, nowMillis: Long = System.currentTimeMillis()): String {
        val diff = (nowMillis - timestampMillis).coerceAtLeast(0L)
        val minutes = diff / 60_000L
        val hours = minutes / 60L
        val days = hours / 24L
        return when {
            minutes < 1 -> "الآن"
            minutes < 60 -> "منذ $minutes د"
            hours < 24 -> "منذ $hours س"
            days < 7 -> "منذ $days ي"
            else -> {
                val zdt = ZonedDateTime.ofInstant(Instant.ofEpochMilli(timestampMillis), IRAQ_ZONE)
                zdt.format(DateTimeFormatter.ofPattern("yyyy/MM/dd"))
            }
        }
    }

    /** Parse a Supabase timestamptz ("2026-12-03T20:15:30.123456+00:00") to millis; 0 on failure. */
    fun parseSupabaseTime(value: String?): Long {
        if (value.isNullOrBlank()) return 0L
        return runCatching {
            java.time.OffsetDateTime.parse(value).toInstant().toEpochMilli()
        }.getOrElse {
            runCatching { Instant.parse(value).toEpochMilli() }.getOrDefault(0L)
        }
    }
}
