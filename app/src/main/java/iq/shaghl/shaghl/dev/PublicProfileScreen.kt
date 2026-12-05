package iq.shaghl.shaghl.dev

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    var p by remember { mutableStateOf<MyProfile?>(null) }
    var works by remember { mutableStateOf<List<WorkEntry>>(emptyList()) }
    LaunchedEffect(profile.id) {
        val t = runCatching { token() }.getOrNull() ?: return@LaunchedEffect
        withContext(Dispatchers.IO) {
            runCatching { ContentApi.myProfile(t, profile.id) }.onSuccess { p = it }
            runCatching { ContentApi.myWorkExperience(t, profile.id) }.onSuccess { works = it }
        }
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .systemBarsPadding(),
    ) {
        OverlayHeader(profile.fullName, onBack, size = HeaderSize.TAB, titleShift = 10.dp)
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
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(profile.fullName, fontSize = 21.sp, fontWeight = FontWeight.Bold, color = Color.White, maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis, modifier = Modifier.padding(horizontal = 24.dp))
                    if (p?.isVerified == true) {
                        Spacer(Modifier.width(6.dp))
                        VerifiedBadge()
                    }
                }
                if (!p?.bio.isNullOrBlank()) {
                    Spacer(Modifier.height(2.dp))
                    Text(p!!.bio!!, fontSize = 13.sp, color = Color.White.copy(alpha = 0.9f), maxLines = 3, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis, modifier = Modifier.padding(horizontal = 24.dp))
                }
                Text(p?.profession ?: profile.profession ?: "", fontSize = 15.sp, color = Color.White.copy(alpha = 0.92f), maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
                Spacer(Modifier.height(2.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.LocationOn, null, tint = Color.White.copy(alpha = 0.8f), modifier = Modifier.size(14.dp))
                    Text(p?.city ?: "", fontSize = 13.sp, color = Color.White.copy(alpha = 0.8f))
                }
            }
            // 4ay (Younis): طلب زمالة + مراسلة under the header, above the stats.
            if (viewerId.isNotBlank() && viewerId != profile.id) {
                Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp)) {
                    androidx.compose.material3.OutlinedButton(
                        onClick = {
                            // Backend send RPC is missing (probed 2026-12-05); flagged to the Supabase agent.
                            android.widget.Toast.makeText(context, "قريبا", android.widget.Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier.weight(1f),
                    ) { Text(Ps.connectRequest, fontSize = 14.sp) }
                    Spacer(Modifier.width(10.dp))
                    androidx.compose.material3.Button(
                        onClick = { onMessage(profile) },
                        modifier = Modifier.weight(1f),
                    ) { Text(Ps.messageAction, fontSize = 14.sp) }
                }
            }
            // 4ay (Younis): same three stats as the owner's page. Colleagues count needs a
            // backend RPC for other users' connections (reported); shown as — until then.
            androidx.compose.material3.Surface(
                shape = RoundedCornerShape(18.dp), color = MaterialTheme.colorScheme.surface, shadowElevation = 2.dp,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp),
            ) {
                Row(Modifier.fillMaxWidth().padding(vertical = 14.dp)) {
                    listOf(
                        works.size.toString() to Ps.worksBoard,
                        "0" to Ps.ratings,
                        "—" to Ps.colleaguesPlural,
                    ).forEachIndexed { i, (n, l) ->
                        Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(n, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = ProfileBrand)
                            Text(l, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        if (i < 2) Box(Modifier.width(1.dp).height(34.dp).background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)))
                    }
                }
            }
            Spacer(Modifier.height(14.dp))
            // Registration info, public read-only (values only; the lock lives on the owner's page).
            ProfileSectionTitle(Ps.about)
            ProfileCard {
                val typeLabel = when (p?.accountType) { "employer" -> Ps.typeEmployer; "individual" -> Ps.typeJobSeeker; else -> null }
                var rows = 0
                fun next(): Boolean { rows += 1; return true }
                if (typeLabel != null && next()) PublicInfoRow(Icons.Filled.Person, Color(0xFF14B8A6), Ps.accountType, typeLabel)
                if (p?.age != null && next()) PublicInfoRow(Icons.Filled.DateRange, Color(0xFFF59E0B), strings.regAge, p!!.age.toString())
                val govLabel = p?.governorateId?.let { id ->
                    ContentApi.governorateOptions().firstOrNull { it.first == id }?.second?.let { g ->
                        when (language) {
                            ShaghlLanguage.Kurdish -> g.second
                            ShaghlLanguage.English -> g.third
                            else -> g.first
                        }
                    }
                }
                if (govLabel != null && next()) PublicInfoRow(Icons.Filled.LocationOn, Color(0xFF22A06B), strings.regGovernorate, govLabel)
                if (!p?.district.isNullOrBlank()) PublicInfoRow(Icons.Filled.Place, Color(0xFF8B5CF6), strings.regDistrict, p!!.district!!, last = true)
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
