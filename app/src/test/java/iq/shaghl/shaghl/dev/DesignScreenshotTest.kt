package iq.shaghl.shaghl.dev

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.github.takahirom.roborazzi.captureRoboImage
import iq.shaghl.core.ui.ShaghlLanguage
import iq.shaghl.core.ui.ShaghlTheme
import androidx.compose.ui.unit.dp
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.background
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.layout.fillMaxWidth
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w390dp-h844dp-xxhdpi")
class DesignScreenshotTest {

    @Test
    fun home_light_arabic() {
        captureRoboImage("app/build/outputs/roborazzi/home_light_ar.png") {
            ShaghlTheme(ShaghlLanguage.Arabic, darkTheme = false) {
                Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    HomeScreen(stringsFor(ShaghlLanguage.Arabic), 0)
                }
            }
        }
    }

    @Test
    fun home_dark_arabic() {
        captureRoboImage("app/build/outputs/roborazzi/home_dark_ar.png") {
            ShaghlTheme(ShaghlLanguage.Arabic, darkTheme = true) {
                Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    HomeScreen(stringsFor(ShaghlLanguage.Arabic), 0)
                }
            }
        }
    }

    @Test
    fun home_light_kurdish() {
        captureRoboImage("app/build/outputs/roborazzi/home_light_ckb.png") {
            ShaghlTheme(ShaghlLanguage.Kurdish, darkTheme = false) {
                Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    HomeScreen(stringsFor(ShaghlLanguage.Kurdish), 0)
                }
            }
        }
    }

    @Test
    fun home_loaded_arabic() {
        // 4ak: the loaded Home (past the shimmer) - featured carousel, category chips, latest jobs.
        fun j(id: String, title: String, company: String, salary: String, created: Long) =
            iq.shaghl.shaghl.dev.data.Job(
                id = id, title = title, description = "", salaryText = salary, jobType = "دوام كامل",
                companyName = company, governorateId = null, governorateNameAr = "بغداد",
                governorateNameCkb = null, governorateNameEn = null, qualifications = null,
                workHours = null, experienceYears = null, skills = emptyList(), createdAtMillis = created,
            )
        val demoJobs = listOf(
            j("1", "كاشير", "ماركت الرحمن", "300000", 3L),
            j("2", "سائق توصيل", "شركة النور للتوصيل", "450000", 2L),
            j("3", "مبرمج تطبيقات", "تقنية الرافدين", "900000", 1L),
        )
        captureRoboImage("app/build/outputs/roborazzi/home_loaded_ar.png") {
            ShaghlTheme(ShaghlLanguage.Arabic, darkTheme = false) {
                Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    HomeScreen(stringsFor(ShaghlLanguage.Arabic), 0, jobs = demoJobs, startLoaded = true)
                }
            }
        }
    }

    @Test
    fun menus_4ap() {
        captureRoboImage("app/build/outputs/roborazzi/menus_4ap.png") {
            ShaghlTheme(ShaghlLanguage.Arabic, darkTheme = false) {
                androidx.compose.foundation.layout.Column(
                    Modifier.fillMaxSize().background(androidx.compose.ui.graphics.Color(0xFF6B6F78)).padding(16.dp),
                    verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(14.dp),
                ) {
                    Surface(shape = androidx.compose.foundation.shape.RoundedCornerShape(28.dp), color = MaterialTheme.colorScheme.surface, modifier = Modifier.fillMaxWidth()) {
                        androidx.compose.foundation.layout.Row(Modifier.fillMaxWidth().padding(horizontal = 6.dp, vertical = 8.dp)) {
                            ReactionKeys.forEach { k ->
                                androidx.compose.foundation.layout.Box(Modifier.weight(1f).height(40.dp), contentAlignment = androidx.compose.ui.Alignment.Center) { ReactionIcon(k, Modifier.size(26.dp)) }
                            }
                        }
                    }
                    Surface(shape = androidx.compose.foundation.shape.RoundedCornerShape(24.dp), color = MaterialTheme.colorScheme.surface, modifier = Modifier.fillMaxWidth()) {
                        androidx.compose.foundation.layout.Column(Modifier.padding(12.dp)) {
                            androidx.compose.material3.Text("المهن")
                            ProfessionEmojis.chunked(6).forEach { row ->
                                androidx.compose.foundation.layout.Row(Modifier.fillMaxWidth()) {
                                    row.forEach { e -> androidx.compose.foundation.layout.Box(Modifier.weight(1f).padding(vertical = 6.dp), contentAlignment = androidx.compose.ui.Alignment.Center) { EmojiImage(e, Modifier.size(34.dp)) } }
                                }
                            }
                        }
                    }
                    ActionMenuCard(listOf(ActionMenuItem("تعديل") {}, ActionMenuItem("حذف", danger = true) {}, ActionMenuItem("نسخ النص") {}), {})
                }
            }
        }
    }

    @Test
    fun chat_blue_options() {
        // 4an: three numbered blue pairs for the chat bubbles (mine / theirs), white text.
        val opts = listOf(
            Triple("1", 0xFF1E3A8A, 0xFF2563EB),
            Triple("2", 0xFF0A4F63, 0xFF0E7C9B),
            Triple("3", 0xFF312E81, 0xFF4F46E5),
        )
        captureRoboImage("app/build/outputs/roborazzi/chat_blue_options.png") {
            ShaghlTheme(ShaghlLanguage.Arabic, darkTheme = false) {
                androidx.compose.foundation.layout.Row(
                    Modifier.fillMaxSize().padding(8.dp),
                    horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp),
                ) {
                    opts.forEach { (n, mine, theirs) ->
                        androidx.compose.foundation.layout.Column(
                            Modifier.weight(1f),
                            verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp),
                        ) {
                            androidx.compose.material3.Text("نموذج " + n, fontSize = 16.sp)
                            fun bubble(c: Long, t: String, end: Boolean) = @androidx.compose.runtime.Composable {
                                androidx.compose.foundation.layout.Box(
                                    Modifier.fillMaxWidth(),
                                    contentAlignment = if (end) androidx.compose.ui.Alignment.CenterEnd else androidx.compose.ui.Alignment.CenterStart,
                                ) {
                                    androidx.compose.foundation.layout.Box(
                                        Modifier.clip(androidx.compose.foundation.shape.RoundedCornerShape(18.dp))
                                            .background(androidx.compose.ui.graphics.Color(c)).padding(horizontal = 12.dp, vertical = 8.dp),
                                    ) { androidx.compose.material3.Text(t, color = androidx.compose.ui.graphics.Color.White, fontSize = 14.sp) }
                                }
                            }
                            bubble(mine, "مرحباً، شلونك؟", true)()
                            bubble(theirs, "تمام الحمدلله", false)()
                            bubble(mine, "الساعة العاشرة صباحاً", true)()
                            bubble(theirs, "تمام، شكراً لكم", false)()
                        }
                    }
                }
            }
        }
    }

    @Test
    fun jobs_error_arabic() {
        captureRoboImage("app/build/outputs/roborazzi/jobs_error_ar.png") {
            ShaghlTheme(ShaghlLanguage.Arabic, darkTheme = false) {
                Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    JobsTabScreen(
                        strings = stringsFor(ShaghlLanguage.Arabic),
                        language = ShaghlLanguage.Arabic,
                        visitKey = 1,
                        viewModel = ContentViewModel(),
                        token = { null },
                        refreshToken = { null },
                        onOpenDetails = {},
                        accountType = "company",
                        accountTypeError = null,
                        onRetryAccountType = {},
                        onPostJob = {},
                    )
                }
            }
        }
    }

    @Test
    fun postjob_arabic() {
        captureRoboImage("app/build/outputs/roborazzi/postjob_ar.png") {
            ShaghlTheme(ShaghlLanguage.Arabic, darkTheme = false) {
                Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    PostJobOverlayScreen(
                        strings = stringsFor(ShaghlLanguage.Arabic),
                        language = ShaghlLanguage.Arabic,
                        viewModel = ContentViewModel(),
                        userId = "u",
                        token = { null },
                        refreshToken = { null },
                        onBack = {},
                    )
                }
            }
        }
    }

    @Test
    fun jobs_accounttype_error_arabic() {
        captureRoboImage("app/build/outputs/roborazzi/jobs_acctype_error_ar.png") {
            ShaghlTheme(ShaghlLanguage.Arabic, darkTheme = false) {
                Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    JobsTabScreen(
                        strings = stringsFor(ShaghlLanguage.Arabic),
                        language = ShaghlLanguage.Arabic,
                        visitKey = 1,
                        viewModel = ContentViewModel(),
                        token = { null },
                        refreshToken = { null },
                        onOpenDetails = {},
                        accountType = null,
                        accountTypeError = "HTTP 400: test detail",
                        onRetryAccountType = {},
                        onPostJob = {},
                    )
                }
            }
        }
    }

    @Test
    fun jobs_fab_above_bottombar() {
        captureRoboImage("app/build/outputs/roborazzi/jobs_fab_bar_ar.png") {
            ShaghlTheme(ShaghlLanguage.Arabic, darkTheme = false) {
                val strings = stringsFor(ShaghlLanguage.Arabic)
                val tabs = listOf(
                    iq.shaghl.core.ui.ShaghlTab(strings.tabHome, iq.shaghl.core.ui.ShaghlIcons.House, iq.shaghl.core.ui.ShaghlIcons.HouseFill),
                    iq.shaghl.core.ui.ShaghlTab(strings.tabJobs, iq.shaghl.core.ui.ShaghlIcons.Jobs, iq.shaghl.core.ui.ShaghlIcons.JobsFill),
                    iq.shaghl.core.ui.ShaghlTab(strings.tabPlatform, iq.shaghl.core.ui.ShaghlIcons.Platform, iq.shaghl.core.ui.ShaghlIcons.PlatformFill, iconScale = 1.15f, iconPainter = androidx.compose.ui.res.painterResource(R.drawable.shaghl_mark_white)),
                    iq.shaghl.core.ui.ShaghlTab(strings.tabMessages, iq.shaghl.core.ui.ShaghlIcons.Messages, iq.shaghl.core.ui.ShaghlIcons.MessagesFill),
                    iq.shaghl.core.ui.ShaghlTab(strings.tabProfile, iq.shaghl.core.ui.ShaghlIcons.Profile, iq.shaghl.core.ui.ShaghlIcons.ProfileFill),
                )
                androidx.compose.material3.Scaffold(
                    containerColor = MaterialTheme.colorScheme.background,
                    bottomBar = { iq.shaghl.core.ui.ShaghlBottomBar(tabs, 1, { _, _ -> }, null) },
                ) { padding ->
                    JobsTabScreen(
                        strings = strings,
                        language = ShaghlLanguage.Arabic,
                        visitKey = 1,
                        viewModel = ContentViewModel(),
                        token = { null },
                        refreshToken = { null },
                        onOpenDetails = {},
                        accountType = "company",
                        accountTypeError = null,
                        onRetryAccountType = {},
                        onPostJob = {},
                        modifier = Modifier.padding(padding),
                    )
                }
            }
        }
    }

    @Test
    fun shell_light_arabic() {
        captureRoboImage("app/build/outputs/roborazzi/shell_light_ar.png") {
            ShaghlTheme(ShaghlLanguage.Arabic, darkTheme = false) {
                Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    MainShellForTest()
                }
            }
        }
    }

    private val sampleJob = iq.shaghl.shaghl.dev.data.Job(
        id = "j1", title = "كاشير", description = "مطلوب كاشير لماركت", salaryText = "300,000 دينار",
        jobType = "full_time", companyName = "ماركت الرحمن", governorateId = 1,
        governorateNameAr = "بغداد", governorateNameCkb = "بەغدا", governorateNameEn = "Baghdad",
        qualifications = null, workHours = null, experienceYears = null, skills = emptyList(),
        postedBy = "owner", posterName = "منصة شغل الرسمي", areaId = 223, areaNameAr = "الأعظمية", areaNameCkb = "الأعظمية", areaNameEn = "Adhamiyah",
    )

    @Test
    fun jobdetails_own_arabic() {
        captureRoboImage("app/build/outputs/roborazzi/jobdetails_own_ar.png") {
            ShaghlTheme(ShaghlLanguage.Arabic, darkTheme = false) {
                Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    JobDetailsOverlayScreen(
                        strings = stringsFor(ShaghlLanguage.Arabic), language = ShaghlLanguage.Arabic,
                        job = sampleJob, applied = false, viewerId = "owner", onApply = {}, onBack = {},
                    )
                }
            }
        }
    }

    @Test
    fun jobdetails_other_arabic() {
        captureRoboImage("app/build/outputs/roborazzi/jobdetails_other_ar.png") {
            ShaghlTheme(ShaghlLanguage.Arabic, darkTheme = false) {
                Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    JobDetailsOverlayScreen(
                        strings = stringsFor(ShaghlLanguage.Arabic), language = ShaghlLanguage.Arabic,
                        job = sampleJob, applied = false, viewerId = "someone", onApply = {}, onBack = {},
                    )
                }
            }
        }
    }

    @Test
    fun containers_tint_swatch() {
        captureRoboImage("app/build/outputs/roborazzi/containers_swatch.png") {
            ShaghlTheme(ShaghlLanguage.Arabic, darkTheme = false) {
                androidx.compose.foundation.layout.Column(Modifier.fillMaxSize().padding(16.dp)) {
                    listOf(
                        MaterialTheme.colorScheme.surfaceContainer,
                        MaterialTheme.colorScheme.surfaceContainerHigh,
                        MaterialTheme.colorScheme.surfaceContainerHighest,
                    ).forEach { c ->
                        Surface(color = c, modifier = Modifier.fillMaxSize().weight(1f).padding(4.dp)) {}
                    }
                }
            }
        }
    }

    @Test
    fun jobcard_menu_icon() {
        captureRoboImage("app/build/outputs/roborazzi/jobcard_menu_ar.png") {
            ShaghlTheme(ShaghlLanguage.Arabic, darkTheme = false) {
                Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    androidx.compose.foundation.layout.Box(Modifier.padding(16.dp)) {
                        val vm = ContentViewModel()
                        JobCard(
                            sampleJob, stringsFor(ShaghlLanguage.Arabic), ShaghlLanguage.Arabic, onClick = {},
                            menu = { JobActionsMenu(sampleJob, stringsFor(ShaghlLanguage.Arabic), "owner", vm, { null }, { null }, {}) },
                        )
                    }
                }
            }
        }
    }

    @Test
    fun platform_filters_4ae() {
        captureRoboImage("app/build/outputs/roborazzi/platform_filters_4ae.png") {
            ShaghlTheme(ShaghlLanguage.Arabic, darkTheme = false) {
                Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    androidx.compose.foundation.layout.Column {
                        GradientHeader { HeaderTitle("المنصة", Modifier.weight(1f)) }
                        androidx.compose.foundation.layout.Spacer(Modifier.padding(top = GlassHeaderInset))
                        val sel = androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(PlatformFeedFilter.MOST_SUPPORTED) }
                        PlatformFilterRow(sel.value) { sel.value = it }
                    }
                }
            }
        }
    }

    @Test
    fun post_card_actions() {
        captureRoboImage("app/build/outputs/roborazzi/postcard_actions.png") {
            ShaghlTheme(ShaghlLanguage.Arabic, darkTheme = false) {
                Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    androidx.compose.foundation.layout.Column(Modifier.padding(12.dp), verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(10.dp)) {
                        listOf(false to 12, true to 3).forEach { (liked, n) ->
                            PostCard(
                                post = iq.shaghl.shaghl.dev.data.Post(
                                    id = "p$n", body = "منشور تجريبي لعرض أزرار الدعم والتعليقات", mediaUrls = emptyList(),
                                    authorId = "a", authorName = "يونس", authorAvatarUrl = null, authorIsAdmin = false,
                                    likeCount = n, commentCount = 5, likedByMe = liked, createdAtMillis = 1_764_000_000_000L,
                                ),
                                viewerId = "v", isAdmin = false, onCardClick = {}, onSupport = {}, onOpenComments = {},
                                onReport = {}, onDelete = {}, onEdit = {}, onMediaClick = {},
                            )
                        }
                    }
                }
            }
        }
    }

    @Test
    fun post_details_header_4bf() {
        captureRoboImage("app/build/outputs/roborazzi/post_details_header_4bf.png") {
            ShaghlTheme(ShaghlLanguage.Arabic, darkTheme = false) {
                Surface {
                    androidx.compose.foundation.layout.Column {
                        PostDetailsHeader(onBack = {})
                        // a card-width reference bar at 16dp margins so the arrow inset is comparable
                        androidx.compose.foundation.layout.Box(
                            Modifier.fillMaxWidth().padding(horizontal = 16.dp).height(48.dp)
                                .clip(androidx.compose.foundation.shape.RoundedCornerShape(12.dp))
                                .background(androidx.compose.ui.graphics.Color(0xFFE9EEF3)),
                        )
                    }
                }
            }
        }
    }

    @Test
    fun splash_4at() {
        captureRoboImage("app/build/outputs/roborazzi/splash_4at.png") {
            ShaghlTheme(ShaghlLanguage.Arabic, darkTheme = false) {
                SplashScreen(stringsFor(ShaghlLanguage.Arabic), false)
            }
        }
    }

    /** 4bi: his pick, splash #1 (white clean) + the sentence under the name. */
    @Test
    fun splash_4bi() {
        captureRoboImage("app/build/outputs/roborazzi/splash_4bi.png") {
            ShaghlTheme(ShaghlLanguage.Arabic, darkTheme = false) {
                SplashScreen(stringsFor(ShaghlLanguage.Arabic), false)
            }
        }
    }

    /** 4bj: app renamed to منصة تواصل. */
    @Test
    fun splash_4bj() {
        captureRoboImage("app/build/outputs/roborazzi/splash_4bj.png") {
            ShaghlTheme(ShaghlLanguage.Arabic, darkTheme = false) {
                SplashScreen(stringsFor(ShaghlLanguage.Arabic), false)
            }
        }
    }

    @Test
    fun apply_4at() {
        captureRoboImage("app/build/outputs/roborazzi/apply_4at.png") {
            ShaghlTheme(ShaghlLanguage.Arabic, darkTheme = false) {
                Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    ApplyJobOverlayScreen(
                        strings = stringsFor(ShaghlLanguage.Arabic), language = ShaghlLanguage.Arabic,
                        job = sampleJob, viewModel = ContentViewModel(), userId = "someone",
                        token = { null }, refreshToken = { null }, onDone = {}, onBack = {},
                    )
                }
            }
        }
    }
}
