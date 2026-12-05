package iq.shaghl.shaghl.dev

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import iq.shaghl.core.ui.ShaghlLanguage
import iq.shaghl.shaghl.dev.data.HttpException
import iq.shaghl.shaghl.dev.data.RatingItem

/** 4az: ratings UI shared by the owner's page and the public profile. */
/** 4ba: ratings UI is hidden (reversible). Flip to true to bring back rate button + stat. */
internal const val RATINGS_UI_ENABLED = false

internal const val MAX_SKILLS = 30

/** 4ba: skills list. Editable on the owner's page, read-only on public profiles. */
@Composable
internal fun SkillsScreen(
    skills: List<String>,
    editable: Boolean,
    onBack: () -> Unit,
    onAdd: (String) -> Unit = {},
    onRemove: (String) -> Unit = {},
) {
    var draft by remember { mutableStateOf("") }
    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).systemBarsPadding()) {
        OverlayHeader(Ps.skillsStat, onBack, size = HeaderSize.TAB, titleShift = 0.dp, titleGap = 24.dp)
        Spacer(Modifier.height(GlassHeaderInset + 8.dp))
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp)) {
            if (editable) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = draft, onValueChange = { if (it.length <= 40) draft = it },
                        placeholder = { Text("أضف مهارة") }, singleLine = true, modifier = Modifier.weight(1f),
                    )
                    Spacer(Modifier.width(8.dp))
                    TextButton(
                        enabled = draft.isNotBlank() && skills.size < MAX_SKILLS,
                        onClick = { onAdd(draft.trim()); draft = "" },
                    ) { Text("إضافة") }
                }
                Spacer(Modifier.height(12.dp))
            }
            if (skills.isEmpty()) {
                Box(Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                    Text("—", fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            skills.forEach { s ->
                Row(
                    Modifier.fillMaxWidth().padding(vertical = 4.dp).clip(androidx.compose.foundation.shape.RoundedCornerShape(12.dp))
                        .background(ProfileBrand.copy(alpha = 0.10f)).padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(s, fontSize = 15.sp, modifier = Modifier.weight(1f))
                    if (editable) Text("✕", fontSize = 16.sp, color = MaterialTheme.colorScheme.error, modifier = Modifier.clickable { onRemove(s) }.padding(4.dp))
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

internal fun isEmployerType(t: String?) = t == "employer" || t == "company"

/** 4ba: a company's active jobs list (tap a card to open the job). */
@Composable
internal fun UserJobsScreen(
    jobs: List<iq.shaghl.shaghl.dev.data.Job>,
    loading: Boolean,
    strings: DemoStrings,
    language: ShaghlLanguage,
    onBack: () -> Unit,
    onOpenJob: (iq.shaghl.shaghl.dev.data.Job) -> Unit,
) {
    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).systemBarsPadding()) {
        OverlayHeader(Ps.jobsStat, onBack, size = HeaderSize.TAB, titleShift = 0.dp, titleGap = 24.dp)
        Spacer(Modifier.height(GlassHeaderInset + 8.dp))
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            if (jobs.isEmpty()) {
                Box(Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                    Text(if (loading) "…" else "—", fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            jobs.forEach { j -> JobCard(j, strings, language, onClick = { onOpenJob(j) }) }
            Spacer(Modifier.height(24.dp))
        }
    }
}

internal object Rs {
    const val rate = "قيّم"
    const val editRating = "تعديل تقييمي"
    const val onlyColleagues = "التقييم للزملاء فقط"
    const val dialogTitle = "تقييم الزميل"
    const val commentHint = "اكتب تعليق (اختياري)"
    const val submit = "ارسال"
    const val cancel = "الغاء"
    const val delete = "حذف تقييمي"
    const val pickStars = "اختار عدد النجوم"
    const val average = "المعدل"
    const val genericError = "صار خطأ، حاول مرة ثانية"
    const val noComment = "بدون تعليق"

    fun count(n: Int) = "$n تقييم"

    /** Friendly Arabic text for a backend rate_user error. */
    fun errorFor(t: Throwable): String {
        val body = (t as? HttpException)?.body.orEmpty()
        return when {
            "not_colleagues" in body -> "تگدر تقيّم بس الزملاء. ارسل طلب زمالة اول"
            "blocked" in body -> "ماتگدر تقيّم هذا الشخص"
            "account_suspended" in body -> "حسابك موقوف، ماتگدر تقيّم"
            "user_not_found" in body || "invalid_user" in body -> "المستخدم مو موجود"
            "invalid_stars" in body -> "اختار من 1 الى 5 نجوم"
            "comment_too_long" in body -> "التعليق طويل، قصّره شوية"
            else -> genericError
        }
    }
}

@Composable
internal fun StarsRow(stars: Int, size: Int = 18, onPick: ((Int) -> Unit)? = null) {
    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
        for (i in 1..5) {
            Icon(
                Icons.Filled.Star,
                contentDescription = null,
                tint = if (i <= stars) Color(0xFFF5B301) else Color(0xFFD1D5DB),
                modifier = Modifier.size(size.dp).then(if (onPick != null) Modifier.clickable { onPick(i) } else Modifier),
            )
        }
    }
}

/** Ratings list screen: average + count on top, one row per rating. */
@Composable
internal fun RatingsScreen(
    items: List<RatingItem>,
    avg: Double,
    count: Int,
    loading: Boolean,
    onBack: () -> Unit,
    onOpenProfile: (String, String, String?) -> Unit = { _, _, _ -> },
) {
    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).systemBarsPadding()) {
        OverlayHeader(Ps.ratings, onBack, size = HeaderSize.TAB, titleShift = 0.dp, titleGap = 24.dp)
        Spacer(Modifier.height(GlassHeaderInset + 8.dp))
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
            if (count > 0) {
                Column(Modifier.fillMaxWidth().padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(String.format(java.util.Locale.US, "%.1f", avg), fontSize = 34.sp, fontWeight = FontWeight.Bold, color = ProfileBrand)
                    StarsRow(Math.round(avg).toInt(), size = 22)
                    Text(Rs.count(count), fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            if (items.isEmpty()) {
                Box(Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                    Text(if (loading) "…" else Ps.ratingsEmpty, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            items.forEach { r ->
                Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp)) {
                    Box(
                        Modifier.size(42.dp).clip(CircleShape).background(ProfileBrand.copy(alpha = 0.12f))
                            .clickable { onOpenProfile(r.raterId, r.raterName, r.raterAvatarUrl) },
                        contentAlignment = Alignment.Center,
                    ) {
                        if (r.raterAvatarUrl != null) AsyncImage(model = r.raterAvatarUrl, contentDescription = null, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                        else Text((r.raterName.firstOrNull() ?: '؟').toString(), fontSize = 17.sp, color = ProfileBrand, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(r.raterName.ifBlank { "—" }, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        StarsRow(r.stars, size = 16)
                        if (!r.comment.isNullOrBlank()) {
                            Spacer(Modifier.height(4.dp))
                            Text(r.comment, fontSize = 14.sp)
                        }
                    }
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

/** Rate / edit dialog. Content is separate so it can be rendered in tests. */
@Composable
internal fun RateDialog(
    initialStars: Int,
    initialComment: String,
    hasExisting: Boolean,
    busy: Boolean,
    error: String?,
    onSubmit: (Int, String) -> Unit,
    onDelete: () -> Unit,
    onDismiss: () -> Unit,
) {
    var stars by remember { mutableStateOf(initialStars) }
    var comment by remember { mutableStateOf(initialComment) }
    AlertDialog(
        onDismissRequest = { if (!busy) onDismiss() },
        title = { Text(Rs.dialogTitle) },
        text = {
            Column {
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) { StarsRow(stars, size = 36, onPick = { if (!busy) stars = it }) }
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = comment, onValueChange = { if (it.length <= 300) comment = it },
                    placeholder = { Text(Rs.commentHint) }, modifier = Modifier.fillMaxWidth(), minLines = 2, maxLines = 4,
                )
                if (error != null) {
                    Spacer(Modifier.height(8.dp))
                    Text(error, color = MaterialTheme.colorScheme.error, fontSize = 13.sp)
                }
                if (hasExisting) {
                    TextButton(onClick = { if (!busy) onDelete() }) { Text(Rs.delete, color = MaterialTheme.colorScheme.error) }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { if (!busy && stars in 1..5) onSubmit(stars, comment) }, enabled = stars in 1..5 && !busy) { Text(Rs.submit) }
        },
        dismissButton = { TextButton(onClick = { if (!busy) onDismiss() }) { Text(Rs.cancel) } },
    )
}
