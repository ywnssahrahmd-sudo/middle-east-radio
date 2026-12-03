package iq.shaghl.shaghl.dev

import iq.shaghl.core.ui.ShaghlLanguage

/**
 * Phase-1 demo strings, switched in memory (no restart) to prove the instant
 * language-switch rule. Full per-language resource files for every screen
 * arrive with the localization phase.
 */
data class DemoStrings(
    val appName: String,
    val tagline: String,
    val tabHome: String,
    val tabJobs: String,
    val tabPlatform: String,
    val tabMessages: String,
    val tabProfile: String,
    val tabProfileTitle: String,
    val welcome: String,
    val homeSubtitle: String,
    val homeCardSearchTitle: String,
    val homeCardSearchSubtitle: String,
    val homeCardPostTitle: String,
    val homeCardPostSubtitle: String,
    val homeCardCompaniesTitle: String,
    val homeCardCompaniesSubtitle: String,
    val languageLabel: String,
    val darkModeLabel: String,
    val aboutVersion: String,
    val placeholderTab: String,
)

fun stringsFor(language: ShaghlLanguage): DemoStrings = when (language) {
    ShaghlLanguage.Arabic -> DemoStrings(
        appName = "منصة شغل",
        tagline = "كل مهارة تستحق فرصة",
        tabHome = "الرئيسية",
        tabJobs = "الوظائف",
        tabPlatform = "المنصة",
        tabMessages = "الرسائل",
        tabProfile = "ملفي",
        tabProfileTitle = "الملف الشخصي",
        welcome = "أهلاً بك في منصة شغل",
        homeSubtitle = "اعثر على عمل أو موظفين بسهولة",
        homeCardSearchTitle = "ابحث عن عمل",
        homeCardSearchSubtitle = "تصفّح الوظائف المتاحة وقدّم بنقرة",
        homeCardPostTitle = "انشر وظيفة",
        homeCardPostSubtitle = "أعلن عن فرصة عمل واستقبل الطلبات",
        homeCardCompaniesTitle = "الشركات",
        homeCardCompaniesSubtitle = "تصفّح الشركات وأصحاب العمل",
        languageLabel = "اللغة",
        darkModeLabel = "الوضع الداكن",
        aboutVersion = "نسخة Kotlin تجريبية — المرحلة 1 (نظام التصميم)",
        placeholderTab = "هذا القسم يُبنى في المراحل القادمة",
    )

    ShaghlLanguage.Kurdish -> DemoStrings(
        appName = "پلاتفۆرمی شغل",
        tagline = "هەر شارەزایەیەک شایەنی دەرفەتە",
        tabHome = "سەرەکی",
        tabJobs = "کارەکان",
        tabPlatform = "پلاتفۆرم",
        tabMessages = "پەیامەکان",
        tabProfile = "پرۆفایل",
        tabProfileTitle = "پرۆفایل",
        welcome = "بەخێربێیت بۆ پلاتفۆرمی شغل",
        homeSubtitle = "بە ئاسانی کار یان فەرمانبەر بدۆزەرەوە",
        homeCardSearchTitle = "بگەڕێ بۆ کار",
        homeCardSearchSubtitle = "کارە بەردەستەکان ببینە و بە یەک کرتە داوا بکە",
        homeCardPostTitle = "کار بڵاوبکەرەوە",
        homeCardPostSubtitle = "دەرفەتی کار ڕابگەیەنە و داواکاریەکان وەرگرە",
        homeCardCompaniesTitle = "کۆمپانیاکان",
        homeCardCompaniesSubtitle = "کۆمپانیا و خاوەنکارەکان ببینە",
        languageLabel = "زمان",
        darkModeLabel = "دۆخی تاریک",
        aboutVersion = "وەشانی Kotlinی تاقیکاری — قۆناغی 1 (سیستەمی دیزاین)",
        placeholderTab = "ئەم بەشە لە قۆناغەکانی داهاتوو دروست دەکرێت",
    )

    ShaghlLanguage.English -> DemoStrings(
        appName = "Shaghl",
        tagline = "Every skill deserves a chance",
        tabHome = "Home",
        tabJobs = "Jobs",
        tabPlatform = "Platform",
        tabMessages = "Messages",
        tabProfile = "Profile",
        tabProfileTitle = "Profile",
        welcome = "Welcome to Shaghl",
        homeSubtitle = "Find work or workers with ease",
        homeCardSearchTitle = "Find a job",
        homeCardSearchSubtitle = "Browse open jobs and apply with one tap",
        homeCardPostTitle = "Post a job",
        homeCardPostSubtitle = "Announce an opening and receive applications",
        homeCardCompaniesTitle = "Companies",
        homeCardCompaniesSubtitle = "Browse companies and employers",
        languageLabel = "Language",
        darkModeLabel = "Dark mode",
        aboutVersion = "Kotlin test build — Phase 1 (design system)",
        placeholderTab = "This section is built in a later phase",
    )
}
