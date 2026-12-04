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
    const val MAX_IMAGES_PER_POST = 6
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

    private val AR_MONTHS = arrayOf("يناير", "فبراير", "مارس", "أبريل", "مايو", "يونيو", "يوليو", "أغسطس", "سبتمبر", "أكتوبر", "نوفمبر", "ديسمبر")

    private fun baghdad(ms: Long): ZonedDateTime = ZonedDateTime.ofInstant(Instant.ofEpochMilli(ms), IRAQ_ZONE)

    /** 12-hour clock with ص/م, Baghdad time regardless of the phone's timezone: "3:53 م". */
    fun formatBaghdadTime(ms: Long): String {
        val z = baghdad(ms)
        val h = if (z.hour % 12 == 0) 12 else z.hour % 12
        return "$h:${"%02d".format(z.minute)} ${if (z.hour < 12) "ص" else "م"}"
    }

    /** "4 ديسمبر 2026" */
    fun formatBaghdadDate(ms: Long): String {
        val z = baghdad(ms)
        return "${z.dayOfMonth} ${AR_MONTHS[z.monthValue - 1]} ${z.year}"
    }

    /** "4 ديسمبر 2026 • 3:53 م" (Baghdad, UTC+3). */
    fun formatBaghdadFull(ms: Long): String = "${formatBaghdadDate(ms)} • ${formatBaghdadTime(ms)}"

    /** Small elements: "4/12 • 3:53 م" (adds the year when it is not the current Baghdad year). */
    fun formatBaghdadCompact(ms: Long): String {
        val z = baghdad(ms)
        val year = if (z.year != baghdad(System.currentTimeMillis()).year) "/${z.year}" else ""
        return "${z.dayOfMonth}/${z.monthValue}$year • ${formatBaghdadTime(ms)}"
    }

    fun sameBaghdadDay(a: Long, b: Long): Boolean = baghdad(a).toLocalDate() == baghdad(b).toLocalDate()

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
