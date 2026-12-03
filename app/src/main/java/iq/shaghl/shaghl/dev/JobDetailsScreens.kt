package iq.shaghl.shaghl.dev

import androidx.activity.compose.BackHandler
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
    viewModel: ContentViewModel? = null,
    token: suspend () -> String? = { null },
    refreshToken: suspend () -> String? = { null },
    onEdit: () -> Unit = {},
    onDeleted: () -> Unit = {},
) {
    val isOwn = job.postedBy != null && job.postedBy == viewerId
    val scope = rememberCoroutineScope()
    val clipboard = androidx.compose.ui.platform.LocalClipboardManager.current
    var confirmDelete by remember { mutableStateOf(false) }
    var reporting by remember { mutableStateOf(false) }
    var reportReason by remember { mutableStateOf("") }
    var actionBusy by remember { mutableStateOf(false) }
    var toast by remember { mutableStateOf<String?>(null) }
    if (confirmDelete) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { confirmDelete = false },
            text = { Text(strings.deleteJobConfirm) },
            confirmButton = {
                androidx.compose.material3.TextButton(enabled = !actionBusy, onClick = {
                    actionBusy = true
                    scope.launch {
                        val r = viewModel?.deleteJob(token, refreshToken, job.id)
                        actionBusy = false
                        confirmDelete = false
                        if (r != null && r.isSuccess) onDeleted()
                        else toast = r?.exceptionOrNull()?.let { describeError(it as? Exception ?: Exception("delete")) }
                    }
                }) { Text(strings.deleteJob, color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                androidx.compose.material3.TextButton(onClick = { confirmDelete = false }) { Text(strings.jobCancel) }
            },
        )
    }
    if (reporting) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { reporting = false },
            text = {
                OutlinedTextField(
                    value = reportReason,
                    onValueChange = { reportReason = it },
                    placeholder = { Text(strings.reportReasonHint) },
                    minLines = 3,
                )
            },
            confirmButton = {
                androidx.compose.material3.TextButton(enabled = !actionBusy && reportReason.isNotBlank(), onClick = {
                    actionBusy = true
                    scope.launch {
                        val r = viewModel?.reportJob(token, refreshToken, viewerId, job.id, reportReason)
                        actionBusy = false
                        reporting = false
                        toast = if (r != null && r.isSuccess) strings.reportSent
                            else r?.exceptionOrNull()?.let { describeError(it as? Exception ?: Exception("report")) }
                        if (r != null && r.isSuccess) reportReason = ""
                    }
                }) { Text(strings.reportJob) }
            },
            dismissButton = {
                androidx.compose.material3.TextButton(onClick = { reporting = false }) { Text(strings.jobCancel) }
            },
        )
    }
    BackHandler(onBack = onBack)
    Column(
        modifier = modifier.fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
            .systemBarsPadding(),
    ) {
        OverlayHeader(strings.jobDetailsTitle, onBack)
        Column(
            modifier = Modifier.weight(1f).verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                CompanyAvatar(job.companyName, size = 64.dp)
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
            Spacer(Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                JobInfoBox(
                    strings.cityLabel,
                    listOfNotNull(job.governorateLabel(language), job.areaLabel(language))
                        .joinToString("، ").ifBlank { "-" },
                    Modifier.weight(1f),
                )
                JobInfoBox(strings.monthlySalaryLabel, job.salaryText ?: "-", Modifier.weight(1f))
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
        if (toast != null) {
            Text(
                toast!!,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).padding(bottom = 6.dp),
                textAlign = TextAlign.Center,
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).padding(bottom = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            androidx.compose.material3.TextButton(onClick = {
                clipboard.setText(androidx.compose.ui.text.AnnotatedString(JobLink.url(job.id)))
                toast = strings.linkCopied
            }) { Text(strings.copyLink) }
            val ctx = androidx.compose.ui.platform.LocalContext.current
            androidx.compose.material3.TextButton(onClick = {
                val text = listOfNotNull(
                    job.title,
                    job.companyName,
                    listOfNotNull(job.governorateLabel(language), job.areaLabel(language)).joinToString("، ").ifBlank { null },
                    job.salaryText,
                    JobLink.url(job.id),
                ).joinToString("\n")
                val send = android.content.Intent(android.content.Intent.ACTION_SEND)
                    .setType("text/plain").putExtra(android.content.Intent.EXTRA_TEXT, text)
                ctx.startActivity(android.content.Intent.createChooser(send, null))
            }) { Text(strings.shareJob) }
            if (isOwn) {
                androidx.compose.material3.TextButton(onClick = onEdit) { Text(strings.editJob) }
                androidx.compose.material3.TextButton(onClick = { confirmDelete = true }) {
                    Text(strings.deleteJob, color = MaterialTheme.colorScheme.error)
                }
            } else {
                androidx.compose.material3.TextButton(onClick = { reporting = true }) { Text(strings.reportJob) }
            }
        }
        if (isOwn) {
            Text(
                strings.ownJobNotice,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).padding(bottom = 12.dp),
                textAlign = TextAlign.Center,
            )
        } else {
            ShaghlPrimaryButton(
                text = if (applied) strings.appliedAlready else strings.applyForJob,
                enabled = !applied,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).padding(bottom = 12.dp),
                onClick = onApply,
            )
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
        OverlayHeader(strings.applyTitle, onBack)
        Column(modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp)) {
            iq.shaghl.core.ui.ShaghlCard {
                Row(modifier = Modifier.padding(it), verticalAlignment = Alignment.CenterVertically) {
                    CompanyAvatar(job.companyName, size = 52.dp)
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
                    if (job.salaryText != null) {
                        Text(job.salaryText, style = MaterialTheme.typography.titleSmall)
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
                    onValueChange = { note = it },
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

