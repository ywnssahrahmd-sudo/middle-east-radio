package iq.shaghl.shaghl.dev

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Locks the whole-word keyword matching (3e): "تطبيقات" must not hit "طبي",
 *  ال-prefixed words still match, and specific categories win over general ones. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34])
class JobCategoryRoutingTest {

    private fun assertRoutes(title: String, drawable: Int) {
        assertEquals(title, drawable, categoryForTitle(title)?.photo)
    }

    @Test
    fun tatbiqat_no_longer_hits_tibi() {
        assertRoutes("مبرمج تطبيقات", R.drawable.cat_10)
        assertRoutes("مطور تطبيقات موبايل", R.drawable.cat_10)
        assertRoutes("مطلوب مبرمج تطبيقات", R.drawable.cat_10)
        // "تطبيقات" alone has no medical meaning: no category (company-letter fallback)
        assertNull(categoryForTitle("تطبيقات ويب"))
        assertNull(categoryForTitle("مختص تطبيقات"))
    }

    @Test
    fun definite_article_still_matches() {
        assertRoutes("حارس الأمن", R.drawable.cat_08)
        assertRoutes("مطلوب الطبيب", R.drawable.cat_06)
        assertRoutes("حداد المنيوم", R.drawable.cat_19)
        assertRoutes("علاج طبيعي", R.drawable.cat_n12)
    }

    @Test
    fun inflections_still_match() {
        assertRoutes("صيدلي", R.drawable.cat_02)
        assertRoutes("ممرضة", R.drawable.cat_05)
        assertRoutes("صيانة حاسوب", R.drawable.cat_n23)
        assertRoutes("غسيل سيارات", R.drawable.cat_n42)
    }

    @Test
    fun specific_before_general() {
        assertRoutes("كهربائي سيارات", R.drawable.cat_n42)
        assertRoutes("كهربائي", R.drawable.cat_15)
        assertRoutes("عامل بناء", R.drawable.cat_n37)
        assertRoutes("عامل", R.drawable.cat_28)
        assertRoutes("عاملة منزل", R.drawable.cat_n56)
        assertRoutes("عاملة تنظيف", R.drawable.cat_24)
        assertRoutes("مندوب مبيعات", R.drawable.cat_n46)
        assertRoutes("مندوب توصيل", R.drawable.cat_13)
        assertRoutes("بائع محل", R.drawable.cat_n47)
        assertRoutes("كاشير", R.drawable.cat_27)
        assertRoutes("سائق شاحنة", R.drawable.cat_n43)
        assertRoutes("سائق خاص", R.drawable.cat_13)
        assertRoutes("موظف استقبال", R.drawable.cat_n16)
        assertRoutes("فني صيانة", R.drawable.cat_28)
        assertRoutes("مونتير فيديو", R.drawable.cat_n25)
        assertRoutes("مصمم", R.drawable.cat_11)
        assertRoutes("نادل كافيه", R.drawable.cat_n50)
        assertRoutes("طباخ مطعم", R.drawable.cat_23)
        assertRoutes("مهندس مدني", R.drawable.cat_n29)
        assertRoutes("مبرمج", R.drawable.cat_10)
    }

    @Test
    fun english_titles() {
        assertRoutes("lab technician", R.drawable.cat_03)
        assertRoutes("sales representative", R.drawable.cat_n46)
        assertRoutes("video editing", R.drawable.cat_n25)
        assertRoutes("software developer", R.drawable.cat_10)
    }
}
