package iq.shaghl.shaghl.dev

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Construction
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Place
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import iq.shaghl.core.ui.ShaghlLanguage
import iq.shaghl.shaghl.dev.data.ContentApi
import iq.shaghl.shaghl.dev.data.MyProfile
import iq.shaghl.shaghl.dev.data.ProfileResult
import iq.shaghl.shaghl.dev.data.WorkEntry
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * 4ay (Younis): public view of another user's profile, opened from search results.
 * Shows the registration info (account type, age, governorate, district), the verified
 * badge beside the name, and the works list. Colleagues need a backend RPC that lists
 * another user's connections (list_connections is viewer-scoped) — reported, not shown.
 */
@Composable
fun PublicProfileScreen(
    strings: DemoStrings,
    language: ShaghlLanguage,
    profile: ProfileResult,
    token: suspend () -> String?,
    onBack: () -> Unit,
    viewerId: String = "",
    onMessage: (ProfileResult) -> Unit = {},
    onOpenProfile: (String, String, String?) -> Unit = { _, _, _ -> },
    onOpenJob: (iq.shaghl.shaghl.dev.data.Job) -> Unit = {},
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    var p by remember { mutableStateOf<MyProfile?>(null) }
    var works by remember { mutableStateOf<List<WorkEntry>>(emptyList()) }
    // 4az: live connection state + public colleagues (backend RPCs).
    var connStatus by remember { mutableStateOf("none") }
    var connDirection by remember { mutableStateOf<String?>(null) }
    var connId by remember { mutableStateOf<String?>(null) }
    var colleaguesCount by remember { mutableStateOf<Long?>(null) }
    var colleagues by remember { mutableStateOf<List<iq.shaghl.shaghl.dev.data.Colleague>>(emptyList()) }
    var showColleagues by remember { mutableStateOf(false) }
    // 4bk: followers/following on the live follows RPCs.
    var showFollowers by remember { mutableStateOf(false) }
    var showFollowing by remember { mutableStateOf(false) }
    var isFollowing by remember { mutableStateOf(false) }
    var followCounts by remember { mutableStateOf<Pair<Int, Int>?>(null) }
    var followersList by remember { mutableStateOf<List<FollowUser>?>(null) }
    var followingList by remember { mutableStateOf<List<FollowUser>?>(null) }
    val followScope = androidx.compose.runtime.rememberCoroutineScope()

    LaunchedEffect(profile.id) {
        val t = runCatching { token() }.getOrNull() ?: return@LaunchedEffect
        runCatching {
            withContext(Dispatchers.IO) {
                isFollowing = ContentApi.followStatus(t, profile.id).first
                followCounts = ContentApi.followCounts(t, profile.id)
            }
        }
    }

    fun loadFollowList(followers: Boolean) {
        followScope.launch {
            val t = runCatching { token() }.getOrNull() ?: return@launch
            runCatching {
                val rows = withContext(Dispatchers.IO) { ContentApi.listFollows(t, profile.id, followers) }.second
                val mapped = rows.map {
                    FollowUser(it.getString("user_id"), it.optString("full_name"), if (it.isNull("profession")) null else it.optString("profession"),
                        it.optBoolean("i_follow"), if (it.isNull("avatar_url")) null else it.optString("avatar_url"), it.optBoolean("is_verified"), if (it.isNull("country_code")) null else it.optString("country_code"))
                }
                if (followers) followersList = mapped else followingList = mapped
            }
        }
    }

    fun toggleFollow(target: String, currently: Boolean, onDone: () -> Unit = {}) {
        followScope.launch {
            val t = runCatching { token() }.getOrNull() ?: return@launch
            runCatching {
                withContext(Dispatchers.IO) {
                    if (currently) ContentApi.unfollowUser(t, target) else ContentApi.followUser(t, target)
                }
                onDone()
            }
        }
    }
    // 4az: ratings (backend RPCs). Rating is allowed only between accepted colleagues.
    var ratingAvg by remember { mutableStateOf(0.0) }
    var ratingCount by remember { mutableStateOf(0) }
    var ratingItems by remember { mutableStateOf<List<iq.shaghl.shaghl.dev.data.RatingItem>>(emptyList()) }
    var showRatings by remember { mutableStateOf(false) }
    var showJobs by remember { mutableStateOf(false) }
    var showSkills by remember { mutableStateOf(false) }
    var userJobs by remember { mutableStateOf<List<iq.shaghl.shaghl.dev.data.Job>?>(null) }
    LaunchedEffect(profile.id, p?.accountType) {
        if (!isEmployerType(p?.accountType)) return@LaunchedEffect
        val t = runCatching { token() }.getOrNull() ?: return@LaunchedEffect
        withContext(Dispatchers.IO) { runCatching { ContentApi.userActiveJobs(t, profile.id) }.onSuccess { userJobs = it } }
    }
    var myStars by remember { mutableStateOf(0) }
    var myComment by remember { mutableStateOf("") }
    var hasMyRating by remember { mutableStateOf(false) }
    var showRateDialog by remember { mutableStateOf(false) }
    var rateBusy by remember { mutableStateOf(false) }
    var rateError by remember { mutableStateOf<String?>(null) }
    val scope = androidx.compose.runtime.rememberCoroutineScope()
    LaunchedEffect(profile.id) {
        val t = runCatching { token() }.getOrNull() ?: return@LaunchedEffect
        withContext(Dispatchers.IO) {
            runCatching { ContentApi.myProfile(t, profile.id) }.onSuccess { p = it }
            runCatching { ContentApi.myWorkExperience(t, profile.id) }.onSuccess { works = it }
            runCatching { ContentApi.userColleaguesCount(t, profile.id) }.onSuccess { colleaguesCount = it }
            runCatching { ContentApi.ratingSummary(t, profile.id) }.onSuccess { ratingAvg = it.first; ratingCount = it.second }
            if (viewerId.isNotBlank() && viewerId != profile.id) {
                runCatching { ContentApi.myRating(t, profile.id) }.onSuccess {
                    if (it != null) { hasMyRating = true; myStars = it.first; myComment = it.second.orEmpty() }
                }
            }
            if (viewerId.isNotBlank() && viewerId != profile.id) {
                runCatching { ContentApi.connectionStatus(t, profile.id) }.onSuccess {
                    connStatus = it.first; connDirection = it.second; connId = it.third
                }
            }
        }
    }
    val subFade = rememberFadeOutBack()
    LaunchedEffect(showRatings) {
        if (!showRatings) return@LaunchedEffect
        val t = runCatching { token() }.getOrNull() ?: return@LaunchedEffect
        withContext(Dispatchers.IO) {
            runCatching { ContentApi.userRatings(t, profile.id) }.onSuccess { ratingItems = it }
        }
    }
    LaunchedEffect(showColleagues) {
        if (!showColleagues) return@LaunchedEffect
        val t = runCatching { token() }.getOrNull() ?: return@LaunchedEffect
        withContext(Dispatchers.IO) {
            runCatching { ContentApi.userColleagues(t, profile.id) }.onSuccess { colleagues = it }
        }
    }
    if (showColleagues) {
        // 4az: the viewed user's colleagues (public).
        androidx.activity.compose.BackHandler { subFade.begin { showColleagues = false } }
        Column(Modifier.fillMaxSize().then(smoothEnterModifier()).then(slideFadeOutModifier(subFade.closing)).background(MaterialTheme.colorScheme.background).systemBarsPadding()) {
            OverlayHeader(Ps.colleaguesPlural, { subFade.begin { showColleagues = false } }, size = HeaderSize.TAB, titleShift = 0.dp, titleGap = 24.dp)
            Spacer(Modifier.height(GlassHeaderInset + 8.dp))
            Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
                if (colleagues.isEmpty()) {
                    Text("—", fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(16.dp))
                }
                colleagues.forEach { c ->
                    Row(Modifier.fillMaxWidth().clickable { onOpenProfile(c.odUserId, c.fullName, c.avatarUrl) }.padding(horizontal = 16.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(40.dp).clip(CircleShape).background(MaterialTheme.colorScheme.surfaceVariant), contentAlignment = Alignment.Center) {
                            if (c.avatarUrl != null) AsyncImage(c.avatarUrl, null, Modifier.fillMaxSize(), contentScale = androidx.compose.ui.layout.ContentScale.Crop)
                            else Text((c.fullName.firstOrNull() ?: '؟').toString(), fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        }
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(c.fullName, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                            if (c.profession != null) Text(c.profession!!, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
        return
    }
    if (showFollowers) {
        androidx.activity.compose.BackHandler { subFade.begin { showFollowers = false } }
        if (followersList == null) loadFollowList(true)
        Box(Modifier.fillMaxSize().then(smoothEnterModifier()).then(slideFadeOutModifier(subFade.closing))) {
            FollowListScreen(Fs.followers, followersList.orEmpty(), { id ->
                val u = followersList?.firstOrNull { it.id == id } ?: return@FollowListScreen
                toggleFollow(id, u.isFollowing) {
                    followersList = followersList?.map { if (it.id == id) it.copy().also { c -> c.isFollowing = !u.isFollowing } else it }
                }
            }, { subFade.begin { showFollowers = false } })
        }
        return
    }
    if (showFollowing) {
        androidx.activity.compose.BackHandler { subFade.begin { showFollowing = false } }
        if (followingList == null) loadFollowList(false)
        Box(Modifier.fillMaxSize().then(smoothEnterModifier()).then(slideFadeOutModifier(subFade.closing))) {
            FollowListScreen(Fs.following, followingList.orEmpty(), { id ->
                val u = followingList?.firstOrNull { it.id == id } ?: return@FollowListScreen
                toggleFollow(id, u.isFollowing) {
                    followingList = followingList?.map { if (it.id == id) it.copy().also { c -> c.isFollowing = !u.isFollowing } else it }
                }
            }, { subFade.begin { showFollowing = false } })
        }
        return
    }
    if (showSkills) {
        androidx.activity.compose.BackHandler { subFade.begin { showSkills = false } }
        Box(Modifier.fillMaxSize().then(smoothEnterModifier()).then(slideFadeOutModifier(subFade.closing))) {
            SkillsScreen(p?.skills.orEmpty(), editable = false, onBack = { subFade.begin { showSkills = false } })
        }
        return
    }
    if (showJobs) {
        androidx.activity.compose.BackHandler { subFade.begin { showJobs = false } }
        Box(Modifier.fillMaxSize().then(smoothEnterModifier()).then(slideFadeOutModifier(subFade.closing))) {
            UserJobsScreen(userJobs.orEmpty(), userJobs == null, strings, language, onBack = { subFade.begin { showJobs = false } }, onOpenJob = onOpenJob)
        }
        return
    }
    if (showRatings && RATINGS_UI_ENABLED) {
        androidx.activity.compose.BackHandler { subFade.begin { showRatings = false } }
        Box(Modifier.fillMaxSize().then(smoothEnterModifier()).then(slideFadeOutModifier(subFade.closing))) {
            RatingsScreen(ratingItems, ratingAvg, ratingCount, false, onBack = { subFade.begin { showRatings = false } }, onOpenProfile = onOpenProfile)
        }
        return
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .systemBarsPadding(),
    ) {
        OverlayHeader(profile.fullName, onBack, size = HeaderSize.TAB, titleShift = 0.dp, titleGap = 24.dp)
        Spacer(Modifier.height(GlassHeaderInset + 8.dp))
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
            Column(
                Modifier.fillMaxWidth().background(Brush.verticalGradient(listOf(Color(0xFF2FA4D9), ProfileBrand))).padding(top = 18.dp, bottom = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box(Modifier.size(92.dp).clip(CircleShape).background(Color.White), contentAlignment = Alignment.Center) {
                    Box(Modifier.size(84.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.25f)), contentAlignment = Alignment.Center) {
                        val av = p?.avatarUrl ?: profile.avatarUrl
                        if (av != null) AsyncImage(model = av, contentDescription = null, modifier = Modifier.fillMaxSize(), contentScale = androidx.compose.ui.layout.ContentScale.Crop)
                        else Text((profile.fullName.firstOrNull() ?: '؟').toString(), fontSize = 34.sp, color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
                Spacer(Modifier.height(10.dp))
                CenteredNameRow(
                    name = profile.fullName,
                    modifier = Modifier.padding(horizontal = 16.dp),
                pinned = if (p?.isAdmin == true) ({ AdminPill() }) else null,
                ) {
                    if (p?.isVerified == true) { VerifiedBadge() }
                    if (p?.accountType == "individual" || (p?.accountType == "employer" && p?.isAdmin != true)) { Spacer(Modifier.width(6.dp)); TypeBadge(p?.accountType) }
                }
                // 4az (Younis): under the name: profession, then bio, then governorate.
                Text(p?.profession ?: profile.profession ?: "", fontSize = 15.sp, color = Color.White.copy(alpha = 0.92f), maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
                if (!p?.bio.isNullOrBlank()) {
                    Text(p!!.bio!!, fontSize = 13.sp, color = Color.White.copy(alpha = 0.9f), maxLines = 3, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis, textAlign = androidx.compose.ui.text.style.TextAlign.Center, modifier = Modifier.padding(horizontal = 24.dp))
                }
                Spacer(Modifier.height(2.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.LocationOn, null, tint = Color.White.copy(alpha = 0.8f), modifier = Modifier.size(14.dp))
                    Text(locationLine(governorateLabel(p?.governorateId, language), null, null), fontSize = 13.sp, color = Color.White.copy(alpha = 0.8f), maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
                }
            }
            // 4ay (Younis): طلب زمالة + مراسلة under the header, above the stats.
            if (viewerId.isNotBlank() && viewerId != profile.id) {
                Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp)) {
                    val connectLabel = when {
                        connStatus == "accepted" -> Ps.colleaguesPlural
                        connStatus == "pending" && connDirection == "outgoing" -> Ps.requestSent
                        connStatus == "pending" -> Ps.acceptRequest
                        else -> Ps.connectRequest
                    }
                    androidx.compose.material3.OutlinedButton(
                        onClick = {
                            scope.launch {
                                val t = runCatching { token() }.getOrNull() ?: return@launch
                                withContext(Dispatchers.IO) {
                                    when {
                                        connStatus == "none" -> runCatching {
                                            connId = ContentApi.sendConnection(t, profile.id)
                                            connStatus = "pending"; connDirection = "outgoing"
                                        }
                                        connStatus == "pending" && connDirection == "outgoing" && connId != null -> runCatching {
                                            ContentApi.removeConnection(t, connId!!)
                                            connStatus = "none"; connDirection = null; connId = null
                                        }
                                        connStatus == "pending" && connDirection == "incoming" && connId != null -> runCatching {
                                            ContentApi.respondConnection(t, connId!!, true)
                                            connStatus = "accepted"
                                        }
                                    }
                                }
                            }
                        },
                        enabled = connStatus != "accepted",
                        modifier = Modifier.weight(1f),
                    ) { Text(connectLabel, fontSize = 14.sp) }
                    Spacer(Modifier.width(10.dp))
                    androidx.compose.material3.Button(
                        onClick = { onMessage(profile) },
                        modifier = Modifier.weight(1f),
                    ) { Text(Ps.messageAction, fontSize = 14.sp) }
                }
            }
            // 4bk shell: follow toggle (mock) under connect/message.
            if (viewerId.isNotBlank() && viewerId != profile.id) {
                FollowButton(isFollowing, {
                    val was = isFollowing
                    toggleFollow(profile.id, was) {
                        isFollowing = !was
                        followCounts = followCounts?.let { (f, g) -> (f + if (was) -1 else 1) to g }
                    }
                }, Modifier.fillMaxWidth().padding(horizontal = 14.dp))
                Spacer(Modifier.height(10.dp))
            }
            if (RATINGS_UI_ENABLED && viewerId.isNotBlank() && viewerId != profile.id) {
                androidx.compose.material3.OutlinedButton(
                    onClick = { rateError = null; showRateDialog = true },
                    enabled = connStatus == "accepted",
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp),
                ) { Text(if (connStatus != "accepted") Rs.onlyColleagues else if (hasMyRating) Rs.editRating else Rs.rate, fontSize = 14.sp) }
                Spacer(Modifier.height(10.dp))
            }
            if (showRateDialog) {
                RateDialog(
                    initialStars = myStars, initialComment = myComment, hasExisting = hasMyRating,
                    busy = rateBusy, error = rateError,
                    onSubmit = { st, cm ->
                        scope.launch {
                            val t = runCatching { token() }.getOrNull() ?: return@launch
                            rateBusy = true; rateError = null
                            val res = withContext(Dispatchers.IO) {
                                runCatching {
                                    ContentApi.rateUser(t, profile.id, st, cm)
                                    ContentApi.ratingSummary(t, profile.id)
                                }
                            }
                            rateBusy = false
                            res.onSuccess { myStars = st; myComment = cm; hasMyRating = true; ratingAvg = it.first; ratingCount = it.second; showRateDialog = false }
                                .onFailure { rateError = Rs.errorFor(it) }
                        }
                    },
                    onDelete = {
                        scope.launch {
                            val t = runCatching { token() }.getOrNull() ?: return@launch
                            rateBusy = true; rateError = null
                            val res = withContext(Dispatchers.IO) {
                                runCatching { ContentApi.deleteMyRating(t, profile.id); ContentApi.ratingSummary(t, profile.id) }
                            }
                            rateBusy = false
                            res.onSuccess { myStars = 0; myComment = ""; hasMyRating = false; ratingAvg = it.first; ratingCount = it.second; showRateDialog = false }
                                .onFailure { rateError = Rs.errorFor(it) }
                        }
                    },
                    onDismiss = { showRateDialog = false },
                )
            }
            // 4ay (Younis): same three stats as the owner's page. Colleagues count needs a
            // backend RPC for other users' connections (reported); shown as — until then.
            androidx.compose.material3.Surface(
                shape = RoundedCornerShape(18.dp), color = MaterialTheme.colorScheme.surface, shadowElevation = 2.dp,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp),
            ) {
                Row(Modifier.fillMaxWidth().padding(vertical = 14.dp)) {
                    listOf(
                        Triple(works.size.toString(), Ps.worksBoard, {}),
                        if (isEmployerType(p?.accountType)) Triple(userJobs?.size?.toString() ?: "—", Ps.jobsStat, { showJobs = true }) else Triple(p?.skills?.size?.toString() ?: "—", Ps.skillsStat, { showSkills = true }),
                        Triple(colleaguesCount?.toString() ?: "—", Ps.colleaguesPlural, { showColleagues = true }),
                    ).forEachIndexed { i, (n, l, tap) ->
                        Column(Modifier.weight(1f).clickable(onClick = tap), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(n, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = ProfileBrand)
                            Text(l, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        if (i < 2) Box(Modifier.width(1.dp).height(34.dp).background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)))
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
            // 4bk shell: followers/following counts (mock), tappable to the lists.
            FollowStatsRow(
                followersCount = followCounts?.first ?: 0,
                followingCount = followCounts?.second ?: 0,
                onOpenFollowers = { showFollowers = true },
                onOpenFollowing = { showFollowing = true },
            )
            Spacer(Modifier.height(14.dp))
            // Registration info, public read-only (values only; the lock lives on the owner's page).
            ProfileSectionTitle(Ps.about)
            ProfileCard {
                val typeLabel = when (p?.accountType) { "employer" -> Ps.typeEmployer; "individual" -> Ps.typeJobSeeker; else -> null }
                var rows = 0
                fun next(): Boolean { rows += 1; return true }
                // 4az (Younis): order = profession, bio, account type, governorate, age.
                val prof = p?.profession ?: profile.profession
                if (!prof.isNullOrBlank() && next()) PublicInfoRow(Icons.Filled.Construction, Color(0xFF8B5CF6), Ps.profession, prof)
                if (!p?.bio.isNullOrBlank() && next()) PublicInfoRow(Icons.Filled.Edit, ProfileBrand, Ps.bio, p!!.bio!!)
                if (typeLabel != null && next()) PublicInfoRow(Icons.Filled.Person, Color(0xFF14B8A6), Ps.accountType, typeLabel)
                val govLabel = governorateLabel(p?.governorateId, language)
                if (govLabel != null && next()) PublicInfoRow(Icons.Filled.LocationOn, Color(0xFF22A06B), strings.regGovernorate, govLabel)
                if (p?.age != null && next()) PublicInfoRow(Icons.Filled.DateRange, Color(0xFFF59E0B), strings.regAge, p!!.age.toString(), last = true)
                if (rows == 0) PublicInfoRow(Icons.Filled.Person, Color(0xFF14B8A6), Ps.accountType, "—", last = true)
            }
            ProfileSectionTitle(Ps.myWork)
            ProfileCard {
                if (works.isEmpty()) {
                    Text("—", fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(14.dp))
                }
                works.forEach { w ->
                    Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(44.dp).clip(RoundedCornerShape(12.dp)).background(ProfileBrand.copy(alpha = 0.12f)), contentAlignment = Alignment.Center) {
                            Icon(Icons.Filled.Construction, null, tint = ProfileBrand, modifier = Modifier.size(24.dp))
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(w.title, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                            val place = listOfNotNull(w.company, w.city).filter { it.isNotBlank() }.joinToString(" • ")
                            if (place.isNotBlank()) Text(place, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("${w.fromYear} - ${if (w.isCurrent) Ps.workNow else (w.toYear?.toString() ?: "")}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun PublicInfoRow(
    icon: ImageVector,
    tint: Color,
    title: String,
    value: String,
    last: Boolean = false,
) {
    Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(36.dp).clip(CircleShape).background(tint.copy(alpha = 0.12f)), contentAlignment = Alignment.Center) {
            Icon(icon, null, tint = tint, modifier = Modifier.size(20.dp))
        }
        Spacer(Modifier.width(12.dp))
        Text(title, fontSize = 15.sp, color = MaterialTheme.colorScheme.onSurface)
        Spacer(Modifier.weight(1f))
        Text(value, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
    if (!last) Box(Modifier.padding(start = 62.dp, end = 14.dp).height(1.dp).fillMaxWidth().background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.07f)))
}
