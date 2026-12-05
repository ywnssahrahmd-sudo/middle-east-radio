package iq.shaghl.shaghl.dev

import dev.chrisbanes.haze.hazeSource
import androidx.activity.compose.BackHandler
import androidx.compose.material.icons.filled.Check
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import iq.shaghl.core.ui.ShaghlLanguage
import iq.shaghl.core.ui.ShaghlPrimaryButton
import iq.shaghl.shaghl.dev.data.Job
import kotlinx.coroutines.launch

/** Governorate name in the active language (jobs embed governorates(name_ar,name_ckb,name_en)). */
internal fun Job.areaLabel(language: ShaghlLanguage): String? = when (language) {
    ShaghlLanguage.Arabic -> areaNameAr
    ShaghlLanguage.Kurdish -> areaNameCkb ?: areaNameAr
    ShaghlLanguage.English -> areaNameEn ?: areaNameAr
}

internal fun Job.governorateLabel(language: ShaghlLanguage): String? = when (language) {
    ShaghlLanguage.Arabic -> governorateNameAr
    ShaghlLanguage.Kurdish -> governorateNameCkb ?: governorateNameAr
    ShaghlLanguage.English -> governorateNameEn ?: governorateNameAr
}

/** تفاصيل الوظيفة — matches the user's approved design mock (info boxes, bulleted requirements). */
@Composable
fun JobDetailsOverlayScreen(
    strings: DemoStrings,
    language: ShaghlLanguage,
    job: Job,
    applied: Boolean,
    viewerId: String,
    onApply: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    onMessageEmployer: (() -> Unit)? = null,
    viewModel: ContentViewModel? = null,
    token: suspend () -> String? = { null },
    refreshToken: suspend () -> String? = { null },
    onEdit: () -> Unit = {},
    onDeleted: () -> Unit = {},
    onOpenProfile: (String, String?, String?) -> Unit = { _, _, _ -> },
) {
    val isOwn = job.postedBy != null && job.postedBy == viewerId
    BackHandler(onBack = onBack)
    Column(
        modifier = modifier.then(smoothEnterModifier()).fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
            .systemBarsPadding(),
    ) {
        OverlayHeader(strings.jobDetailsTitle, onBack, backOffset = 5.75.dp, trailing = if (viewModel != null) {
            {
                JobActionsMenu(job, strings, viewerId, viewModel, token, refreshToken, { onEdit() }, onDeleted = onDeleted)
            }
        } else null)
        Column(
            modifier = Modifier.weight(1f).hazeSource(GlassHaze.state).verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
        ) {
            Spacer(Modifier.height(GlassInsetInner))
            // 4ai: publisher name removed from the jobs section completely.
            // 4az (Younis): tapping the employer block opens their public profile.
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.then(
                    if (job.postedBy != null && job.postedBy != viewerId)
                        Modifier.clickable { onOpenProfile(job.postedBy!!, job.companyName, null) }
                    else Modifier
                ),
            ) {
                JobSquare(job, size = 64.dp)
                Spacer(Modifier.width(14.dp))
                Column {
                    Text(job.title, style = MaterialTheme.typography.headlineSmall)
                    if (job.companyName != null) {
                        Text(
                            job.companyName,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
            if (job.createdAtMillis > 0L) {
                Spacer(Modifier.height(8.dp))
                Text(
                    "نُشرت " + PlatformRules.formatBaghdadFull(job.createdAtMillis),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(Modifier.height(12.dp))
            Spacer(Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                JobInfoBox(
                    strings.cityLabel,
                    listOfNotNull(job.governorateLabel(language), job.areaLabel(language))
                        .joinToString("، ").ifBlank { "-" },
                    Modifier.weight(1f),
                )
                JobInfoBox(strings.monthlySalaryLabel, salaryShown(job.salaryText, strings) ?: "-", Modifier.weight(1f))
                JobInfoBox(strings.jobTypeFieldLabel, jobTypeLabel(strings, job.jobType), Modifier.weight(1f))
            }
            Spacer(Modifier.height(20.dp))
            Text(strings.jobDescriptionLabel, style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(8.dp))
            Text(
                job.description,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            val requirements = job.qualifications
                ?.split('\n')
                ?.map { it.trim().trimStart('-', '•', ' ') }
                ?.filter { it.isNotEmpty() }
                .orEmpty()
            if (requirements.isNotEmpty()) {
                Spacer(Modifier.height(20.dp))
                Text(strings.requirementsLabel, style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
                requirements.forEach { req ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp),
                    ) {
                        Box(
                            modifier = Modifier.size(8.dp).clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary),
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(req, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
            if (job.experienceYears != null) {
                Spacer(Modifier.height(12.dp))
                Text(
                    "${strings.experienceLabel}: ${job.experienceYears}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            if (job.skills.isNotEmpty()) {
                Spacer(Modifier.height(16.dp))
                Text(strings.skillsLabel, style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    job.skills.take(6).forEach { InfoChip(it) }
                }
            }
            Spacer(Modifier.height(24.dp))
        }
        if (!isOwn) {
            ShaghlPrimaryButton(
                text = if (applied) strings.appliedAlready else strings.applyForJob,
                enabled = !applied,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).padding(bottom = 12.dp),
                onClick = onApply,
            )
            if (onMessageEmployer != null) {
                androidx.compose.material3.OutlinedButton(
                    onClick = onMessageEmployer,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).padding(bottom = 12.dp),
                ) { Text("مراسلة صاحب العمل") }
            }
        }
    }
}

/** One of the three info boxes under the company block (label over bold value). */
@Composable
private fun JobInfoBox(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.background,
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(4.dp))
            Text(value, style = MaterialTheme.typography.titleSmall, textAlign = TextAlign.Center)
        }
    }
}

/** Success card (check circle, title, body, one button) used after applying and after posting. */
@Composable
internal fun SuccessDialog(title: String, body: String, okLabel: String, onOk: () -> Unit) {
    androidx.compose.material3.AlertDialog(
        onDismissRequest = onOk,
        icon = {
            Box(
                modifier = Modifier.size(56.dp).clip(CircleShape).background(androidx.compose.ui.graphics.Color(0xFFE8F4FB)),
                contentAlignment = Alignment.Center,
            ) {
                androidx.compose.material3.Icon(
                    androidx.compose.material.icons.Icons.Filled.Check, null,
                    tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(30.dp),
                )
            }
        },
        title = { Text(title, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth()) },
        text = { Text(body, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth()) },
        confirmButton = {
            ShaghlPrimaryButton(text = okLabel, modifier = Modifier.fillMaxWidth(), onClick = onOk)
        },
    )
}

/** التقديم — matches the mock: summary card, optional note, info line, send button. */
@Composable
fun ApplyJobOverlayScreen(
    strings: DemoStrings,
    language: ShaghlLanguage,
    job: Job,
    viewModel: ContentViewModel,
    userId: String,
    token: suspend () -> String?,
    refreshToken: suspend () -> String?,
    onDone: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBack)
    val scope = rememberCoroutineScope()
    var note by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var sent by remember { mutableStateOf(false) }

    Column(
        modifier = modifier.fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
            .systemBarsPadding(),
    ) {
        // 4at: title shifted right toward the back arrow like the other screens in 4as (note: اسحبه يمين 5%).
        OverlayHeader(strings.applyTitle, onBack, titleShift = 10.dp)
        Column(modifier = Modifier.weight(1f).hazeSource(GlassHaze.state).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp)) {
            Spacer(Modifier.height(GlassInsetInner))
            iq.shaghl.core.ui.ShaghlCard {
                Row(modifier = Modifier.padding(it), verticalAlignment = Alignment.CenterVertically) {
                    // 4at: profession image (category photo), not the company initial square.
                    JobSquare(job, size = 52.dp)
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(job.title, style = MaterialTheme.typography.titleMedium)
                        val sub = listOfNotNull(job.companyName, job.governorateLabel(language)).joinToString(" • ")
                        if (sub.isNotEmpty()) {
                            Text(
                                sub,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    Spacer(Modifier.weight(1f))
                    salaryShown(job.salaryText, strings)?.let {
                        Text(it, style = MaterialTheme.typography.titleSmall)
                    }
                }
            }
            Spacer(Modifier.height(18.dp))
            if (sent) {
                Spacer(Modifier.height(24.dp))
                Text(
                    strings.applicationSent,
                    style = MaterialTheme.typography.headlineSmall,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    strings.applicationSentBody,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center,
                )
            } else {
                Text(strings.coverMessageLabel, style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it.take(2000) },
                    placeholder = { Text(strings.coverMessageHint) },
                    minLines = 5,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                )
                if (error != null) {
                    Spacer(Modifier.height(8.dp))
                    Text(error!!, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.error)
                }
                Spacer(Modifier.height(14.dp))
                Text(
                    strings.applyInfoLine,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        if (sent) SuccessDialog(strings.applicationSent, strings.applicationSentBody, strings.okLabel, onDone)
        ShaghlPrimaryButton(
            text = when {
                busy -> "..."
                sent -> strings.doneLabel
                else -> strings.sendApplication
            },
            enabled = !busy,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).padding(bottom = 12.dp),
            onClick = {
                if (sent) { onDone(); return@ShaghlPrimaryButton }
                busy = true
                error = null
                scope.launch {
                    if (job.postedBy != null && job.postedBy == userId) {
                        busy = false
                        error = strings.ownJobNotice
                        return@launch
                    }
                    val r = viewModel.applyToJob(token, refreshToken, userId, job.id, note)
                    busy = false
                    if (r.isSuccess || r.exceptionOrNull()?.message == "already_applied") {
                        // already_applied: the application exists, so the success state is still honest.
                        sent = true
                    } else {
                        error = strings.authErrorNetwork
                    }
                }
            },
        )
    }
}

