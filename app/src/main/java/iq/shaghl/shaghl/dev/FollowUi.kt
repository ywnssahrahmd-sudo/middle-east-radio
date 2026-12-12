package iq.shaghl.shaghl.dev

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * 4bk shell: followers/following + Arab-country selection, UI ONLY against mock data.
 * The Supabase agent owns the real follows table/RPCs and the profiles.country column;
 * when they land, MockFollowStore is replaced by ContentApi calls. Strings are Arabic-only
 * in this shell; Kurdish/English translations come with the real wiring.
 */
object Fs {
    const val followers = "المتابَعون"
    const val following = "يتابع"
    const val follow = "متابعة"
    const val unfollow = "إلغاء المتابعة"
    const val country = "الدولة"
    const val governorate = "المحافظة"
    const val district = "القضاء"
    const val loading = "جاري التحميل…"
    const val geoLoadFailed = "تعذر تحميل القوائم، تحقق من الاتصال"
    const val geoAttribution = "بيانات المناطق الجغرافية: GeoNames، رخصة CC-BY 4.0 (geonames.org)"
    const val countriesSoon = "التسجيل بدولة غير العراق ينفعل بعد ربط الخادم"
}

/** The 22 Arab League countries, Iraq first (default). */
val ARAB_COUNTRIES: List<String> get() = ArabGeo.countries.map { it.name }

data class FollowUser(
    val id: String,
    val name: String,
    val profession: String?,
    var isFollowing: Boolean,
    val avatarUrl: String? = null,
    val verified: Boolean = false,
    val countryCode: String? = null,
)

/** Mock people for the shell. Deterministic so tests see the same data. */
object MockFollowStore {
    val followers = mutableListOf(
        FollowUser("m1", "حسين علي", "كهربائي", false),
        FollowUser("m2", "زهراء محمد", "مصممة", true),
        FollowUser("m3", "شركة النور للتوظيف", null, false),
        FollowUser("m4", "علي كاظم", "سائق", true),
    )
    val following = mutableListOf(
        FollowUser("m5", "مطعم الريف", null, true),
        FollowUser("m6", "سارة أحمد", "محاسبة", true),
        FollowUser("m7", "مصطفى جاسم", "مبرمج", true),
    )
    var followersCount = mutableIntStateOf(128)
    var followingCount = mutableIntStateOf(74)

    fun toggle(list: MutableList<FollowUser>, id: String) {
        val u = list.firstOrNull { it.id == id } ?: return
        u.isFollowing = !u.isFollowing
        val i = list.indexOf(u)
        list[i] = u.copy(isFollowing = u.isFollowing)
    }
}

/** Follow / unfollow toggle button (mock). */
@Composable
fun FollowButton(following: Boolean, onToggle: () -> Unit, modifier: Modifier = Modifier) {
    if (following) {
        OutlinedButton(onClick = onToggle, modifier = modifier) {
            Text(Fs.unfollow, fontSize = 14.sp)
        }
    } else {
        Button(onClick = onToggle, modifier = modifier) {
            Text(Fs.follow, fontSize = 14.sp)
        }
    }
}

/** Followers / following counts row, each side tappable. Matches the stats-card style. */
@Composable
fun FollowStatsRow(
    followersCount: Int,
    followingCount: Int,
    onOpenFollowers: () -> Unit,
    onOpenFollowing: () -> Unit,
) {
    androidx.compose.material3.Surface(
        shape = RoundedCornerShape(18.dp), color = MaterialTheme.colorScheme.surface, shadowElevation = 2.dp,
        modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp),
    ) {
        Row(Modifier.fillMaxWidth().padding(vertical = 12.dp)) {
            Column(Modifier.weight(1f).clickable(onClick = onOpenFollowers), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("$followersCount", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = ProfileBrand)
                Text(Fs.followers, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Box(Modifier.width(1.dp).height(30.dp).background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)))
            Column(Modifier.weight(1f).clickable(onClick = onOpenFollowing), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("$followingCount", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = ProfileBrand)
                Text(Fs.following, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

/** Full-screen overlay listing followers or following (mock), same style as the colleagues list. */
@Composable
fun FollowListScreen(title: String, users: List<FollowUser>, onToggle: (String) -> Unit, onBack: () -> Unit) {
    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        OverlayHeader(title, onBack, size = HeaderSize.TAB, titleShift = 0.dp, titleGap = 24.dp)
        Spacer(Modifier.height(GlassHeaderInset + 8.dp))
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
            if (users.isEmpty()) {
                Text("—", fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(16.dp))
            }
            users.forEach { u ->
                Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(40.dp).clip(CircleShape).background(MaterialTheme.colorScheme.surfaceVariant), contentAlignment = Alignment.Center) {
                        Text((u.name.firstOrNull() ?: '؟').toString(), fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text(u.name, fontSize = 15.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                        if (u.profession != null) Text(u.profession, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    var f by remember(u.id) { mutableStateOf(u.isFollowing) }
                    FollowButton(f, {
                        f = !f
                        onToggle(u.id)
                    })
                }
            }
        }
    }
}

/** One dropdown selector row, same look as the governorate selector. */
@Composable
fun GeoOptionsField(
    selected: String?,
    placeholder: String,
    options: List<String>,
    label: String? = null,
    onPick: (String) -> Unit,
) {
    var menu by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxWidth()) {
        if (label != null) {
            Text(
                label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(6.dp))
        }
        Box(Modifier.fillMaxWidth()) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(12.dp))
                    .clickable(enabled = options.isNotEmpty()) { menu = true }
                    .padding(horizontal = 16.dp, vertical = 16.dp),
            ) {
                Text(
                    selected ?: placeholder,
                    style = MaterialTheme.typography.bodyLarge,
                    color = if (selected == null) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
                )
            }
            DropdownMenu(expanded = menu, onDismissRequest = { menu = false }, modifier = Modifier.height(320.dp)) {
                options.forEach { c ->
                    DropdownMenuItem(text = { Text(c) }, onClick = { onPick(c); menu = false })
                }
            }
        }
    }
}

/** Country dropdown (Arab countries). */
@Composable
fun CountryPickerField(selected: String?, placeholder: String, onPick: (String) -> Unit) =
    GeoOptionsField(selected, placeholder, ARAB_COUNTRIES, label = Fs.country, onPick = onPick)

/** Governorate dropdown for one country. */
@Composable
fun GeoGovernorateField(country: String, selected: String?, onPick: (String) -> Unit) =
    GeoOptionsField(selected, Fs.governorate, ArabGeo.country(country).governorates.map { it.name }, label = Fs.governorate, onPick = onPick)

/** قضاء (district) dropdown for one governorate of one country. */
@Composable
fun GeoDistrictField(country: String, governorate: String?, selected: String?, onPick: (String) -> Unit) {
    val districts = ArabGeo.country(country).governorates.firstOrNull { it.name == governorate }?.districts.orEmpty()
    GeoOptionsField(selected, Fs.district, districts, label = Fs.district, onPick = onPick)
}
