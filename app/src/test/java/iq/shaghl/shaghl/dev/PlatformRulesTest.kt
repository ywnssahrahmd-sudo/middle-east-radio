package iq.shaghl.shaghl.dev

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PlatformRulesTest {

    @Test
    fun banned_words_found_in_posts_and_comments() {
        assertEquals("احتيال", PlatformRules.findBannedWord("هذه فرصة احتيال واضحة"))
        assertEquals("scam", PlatformRules.findBannedWord("this is a SCAM offer"))
        assertEquals("spam", PlatformRules.findBannedWord("spamspam"))
        assertNull(PlatformRules.findBannedWord("منشور عادي عن العمل"))
        assertNull(PlatformRules.findBannedWord(""))
        assertNull(PlatformRules.findBannedWord("   "))
    }

    @Test
    fun relative_time_arabic() {
        val now = 1_800_000_000_000L
        assertEquals("الآن", PlatformRules.formatRelativeTimeArabic(now - 5_000, now))
        assertEquals("منذ 5 د", PlatformRules.formatRelativeTimeArabic(now - 5 * 60_000, now))
        assertEquals("منذ 3 س", PlatformRules.formatRelativeTimeArabic(now - 3 * 3_600_000, now))
        assertEquals("منذ 2 ي", PlatformRules.formatRelativeTimeArabic(now - 2 * 86_400_000, now))
        // Older than a week: yyyy/MM/dd in Iraq time.
        assertTrue(PlatformRules.formatRelativeTimeArabic(now - 10 * 86_400_000, now).matches(Regex("\\d{4}/\\d{2}/\\d{2}")))
    }

    @Test
    fun supabase_time_parsing() {
        assertTrue(PlatformRules.parseSupabaseTime("2026-12-03T20:15:30.123456+00:00") > 0)
        assertTrue(PlatformRules.parseSupabaseTime("2026-12-03T20:15:30Z") > 0)
        assertEquals(0L, PlatformRules.parseSupabaseTime(null))
        assertEquals(0L, PlatformRules.parseSupabaseTime("garbage"))
    }

    @Test
    fun iraq_day_start_is_midnight_baghdad() {
        val start = PlatformRules.currentIraqDayStart()
        val baghdad = java.time.ZonedDateTime.ofInstant(start, PlatformRules.IRAQ_ZONE)
        assertEquals(0, baghdad.hour)
        assertEquals(0, baghdad.minute)
        assertTrue(PlatformRules.currentIraqDayStartIso().startsWith("20"))
    }
}
