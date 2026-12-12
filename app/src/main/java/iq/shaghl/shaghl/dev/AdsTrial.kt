package iq.shaghl.shaghl.dev

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import iq.shaghl.core.ui.ShaghlCard
import kotlinx.coroutines.delay

/**
 * 4am TRIAL (Younis): paid-ads model. Sample/local data only: no Supabase tables, no payment,
 * requests live in memory and are NOT sent anywhere. Arabic only for the trial.
 */
data class TrialAd(val title: String, val body: String, val color: Long)
data class AdRequest(val kind: String, val title: String, val details: String, val contact: String)

object AdsTrial {
    const val AD_SECONDS = 10
    // Dec 12 2026 (user): home is the paid real-estate surface, so the sample
    // ads are property ads in the brand blue palette, not jobs ads.
    val ads = listOf(
        TrialAd("شقة للبيع في حي الأندلس", "١٢٠ م² · طابق ثاني · قريبة من الخدمات", 0xFF0F6FA8),
        TrialAd("بيت للإيجار في حي الزهور", "١٨٠ م² · ثلاث غرف · حديقة صغيرة", 0xFF08405F),
        TrialAd("أرض للبيع على شارع رئيسي", "٢٥٠ م² · سند طابو · مناسبة للسكن أو الاستثمار", 0xFF0F6FA8),
    )
    val requests = mutableStateListOf<AdRequest>()
    const val KIND_JOB = "طلب اعلان وظيفة"
    const val KIND_SEEKER = "طلب نشر بحث عن العمل"
}

/** First Home card: rounded rectangle, one ad every 10 s, fade + slide to the right, loops. */
@Composable
internal fun HomeAdSlot(ads: List<TrialAd> = AdsTrial.ads, seconds: Int = AdsTrial.AD_SECONDS) {
    var idx by remember { mutableIntStateOf(0) }
    LaunchedEffect(ads.size) {
        if (ads.size > 1) while (true) {
            delay(seconds * 1000L)
            idx = (idx + 1) % ads.size
        }
    }
    Box(
        Modifier.padding(horizontal = 16.dp).fillMaxWidth().height(120.dp).clip(RoundedCornerShape(20.dp)),
    ) {
        AnimatedContent(
            targetState = idx,
            transitionSpec = {
                // 4ap (his pick #1): soft crossfade; the leaving ad zooms 1.0 -> 1.05 while it fades.
                fadeIn(tween(700)) togetherWith
                    (fadeOut(tween(700)) + androidx.compose.animation.scaleOut(tween(700), targetScale = 1.05f))
            },
            label = "ad-slot",
        ) { i ->
            val ad = ads[i]
            Box(
                Modifier.fillMaxSize().background(
                    Brush.horizontalGradient(listOf(Color(ad.color), Color(ad.color).copy(alpha = 0.72f))),
                ).padding(horizontal = 18.dp, vertical = 14.dp),
                contentAlignment = Alignment.CenterStart,
            ) {
                Column(Modifier.fillMaxWidth()) {
                    Text(ad.title, color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(6.dp))
                    Text(ad.body, color = Color.White.copy(alpha = 0.92f), fontSize = 13.sp)
                }
            }
        }
        Text(
            "إعلان · تجريبي",
            color = Color.White, fontSize = 10.sp,
            modifier = Modifier.align(Alignment.TopEnd).padding(8.dp)
                .clip(RoundedCornerShape(50)).background(Color.Black.copy(alpha = 0.28f))
                .padding(horizontal = 8.dp, vertical = 2.dp),
        )
    }
}

/** Settings > الاعلانات: two request forms (local only) + the list of the user's trial requests. */
@Composable
fun AdsOverlayScreen(onBack: () -> Unit) {
    var form by remember { mutableStateOf<String?>(null) }
    var sentNote by remember { mutableStateOf(false) }
    Column(
        Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surface).systemBarsPadding(),
    ) {
        OverlayHeader("الاعلانات", onBack)
        Spacer(Modifier.height(GlassHeaderInset + 8.dp))
        Column(Modifier.padding(horizontal = 16.dp).verticalScroll(rememberScrollState())) {
            Text(
                "نسخة تجريبية: الطلبات تُحفظ على جهازك فقط ولا تُرسل، ولا يوجد دفع.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(14.dp))
            Button(onClick = { form = AdsTrial.KIND_JOB; sentNote = false }, modifier = Modifier.fillMaxWidth()) {
                Text(AdsTrial.KIND_JOB)
            }
            Spacer(Modifier.height(10.dp))
            OutlinedButton(onClick = { form = AdsTrial.KIND_SEEKER; sentNote = false }, modifier = Modifier.fillMaxWidth()) {
                Text(AdsTrial.KIND_SEEKER)
            }
            if (sentNote) {
                Spacer(Modifier.height(10.dp))
                Text("تم حفظ الطلب (تجريبي، لم يُرسل).", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.bodyMedium)
            }
            Spacer(Modifier.height(18.dp))
            if (AdsTrial.requests.isNotEmpty()) {
                Text("طلباتي", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.height(8.dp))
                AdsTrial.requests.forEach { r ->
                    ShaghlCard(Modifier.padding(vertical = 4.dp)) { pad ->
                        Column(Modifier.padding(pad)) {
                            Text(r.kind, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                            Text(r.title, style = MaterialTheme.typography.titleMedium)
                            if (r.details.isNotBlank()) Text(r.details, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("قيد المراجعة (تجريبي)", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
    }
    form?.let { kind ->
        var title by remember(kind) { mutableStateOf("") }
        var details by remember(kind) { mutableStateOf("") }
        var contact by remember(kind) { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { form = null },
            title = { Text(kind) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(title, { title = it }, label = { Text(if (kind == AdsTrial.KIND_JOB) "عنوان الوظيفة" else "المهنة / العنوان") }, singleLine = true)
                    OutlinedTextField(details, { details = it }, label = { Text("التفاصيل") })
                    OutlinedTextField(contact, { contact = it }, label = { Text("رقم أو وسيلة التواصل") }, singleLine = true)
                }
            },
            confirmButton = {
                TextButton(enabled = title.isNotBlank(), onClick = {
                    AdsTrial.requests.add(0, AdRequest(kind, title.trim(), details.trim(), contact.trim()))
                    form = null; sentNote = true
                }) { Text("حفظ الطلب") }
            },
            dismissButton = { TextButton(onClick = { form = null }) { Text("إلغاء") } },
        )
    }
}
