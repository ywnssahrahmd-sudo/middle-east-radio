package iq.shaghl.shaghl.dev

import dev.chrisbanes.haze.hazeSource
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.input.KeyboardType
import iq.shaghl.core.ui.NameLengthCounter
import iq.shaghl.core.ui.ShaghlLanguage
import iq.shaghl.core.ui.capNameInput
import iq.shaghl.core.ui.ShaghlPrimaryButton
import iq.shaghl.shaghl.dev.data.Area
import iq.shaghl.shaghl.dev.data.ContentApi
import kotlinx.coroutines.launch

/** نشر وظيفة — matches the user's approved mock (image-5bdeb406): title, company,
 *  governorate then قضاء (areas), the full 6-type work set (same as the filters),
 *  monthly salary, description, publish. */
@Composable
fun PostJobOverlayScreen(
    strings: DemoStrings,
    language: ShaghlLanguage,
    viewModel: ContentViewModel,
    userId: String,
    token: suspend () -> String?,
    refreshToken: suspend () -> String?,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    editJob: iq.shaghl.shaghl.dev.data.Job? = null,
    onSaved: () -> Unit = {},
) {
    BackHandler(onBack = onBack)
    val scope = rememberCoroutineScope()
    var title by remember { mutableStateOf(editJob?.title ?: "") }
    var company by remember { mutableStateOf("") }
    var govId by remember { mutableIntStateOf(editJob?.governorateId ?: 1) } // بغداد default, per the mock
    var govMenu by remember { mutableStateOf(false) }
    var areas by remember { mutableStateOf<List<Area>>(emptyList()) }
    var areasLoading by remember { mutableStateOf(true) }
    var areaId by remember { mutableStateOf<Int?>(null) }
    var pendingArea by remember { mutableStateOf(editJob?.areaId) }
    var areaMenu by remember { mutableStateOf(false) }
    var jobType by remember { mutableStateOf(editJob?.jobType ?: "full_time") }
    var salary by remember { mutableStateOf((editJob?.salaryText ?: "").filter { it.isDigit() }) }
    var description by remember { mutableStateOf(editJob?.description ?: "") }
    var requirements by remember { mutableStateOf(editJob?.qualifications ?: "") }
    var showDone by remember { mutableStateOf(false) }
    val focusManager = LocalFocusManager.current
    val keyboard = LocalSoftwareKeyboardController.current
    // Selector fields never show the keyboard: drop focus from the title/company/salary field first.
    fun dismissKeyboard() { focusManager.clearFocus(force = true); keyboard?.hide() }
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    val govs = remember { ContentApi.governorateOptions() }
    fun govLabel(names: Triple<String, String, String>): String = when (language) {
        ShaghlLanguage.Arabic -> names.first
        ShaghlLanguage.Kurdish -> names.second
        ShaghlLanguage.English -> names.third
    }
    fun areaLabel(a: Area): String = when (language) {
        ShaghlLanguage.Arabic -> a.nameAr
        ShaghlLanguage.Kurdish -> a.nameCkb ?: a.nameAr
        ShaghlLanguage.English -> a.nameEn ?: a.nameAr
    }

    // Load the governorate's districts; reset the picked district when the governorate changes.
    LaunchedEffect(govId) {
        areasLoading = true
        areas = emptyList()
        areaId = null
        viewModel.loadAreas(token, refreshToken, govId)
            .onSuccess { list ->
                areas = list
                // Edit mode: restore the saved district once, on the first load.
                if (pendingArea != null && list.any { it.id == pendingArea }) areaId = pendingArea
                pendingArea = null
            }
            .onFailure { error = describeError(it as? Exception ?: Exception("areas")) }
        areasLoading = false
    }

    Column(
        modifier = modifier.fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
            .systemBarsPadding(),
    ) {
        OverlayHeader(if (editJob != null) strings.editJobTitle else strings.postJobTitle, onBack)
        Column(
            modifier = Modifier.weight(1f).hazeSource(GlassHaze.state).verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
        ) {
            Spacer(Modifier.height(GlassInsetInner + 8.dp))
            PostJobFieldLabel(strings.postJobJobTitleLabel)
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                placeholder = { Text(strings.postJobJobTitleHint) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
            )
            Spacer(Modifier.height(16.dp))
            if (editJob == null) {
                PostJobFieldLabel(strings.postJobCompanyLabel)
                OutlinedTextField(
                    value = company,
                    onValueChange = { company = capNameInput(it) },
                    placeholder = { Text(strings.postJobCompanyHint) },
                    singleLine = true,
                    supportingText = { NameLengthCounter(company.length) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                )
                Spacer(Modifier.height(16.dp))
            }
            PostJobFieldLabel(strings.postJobCityLabel)
            Box {
                OutlinedTextField(
                    value = govLabel(govs.first { it.first == govId }.second),
                    onValueChange = {},
                    readOnly = true,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                )
                Box(Modifier.matchParentSize().clickable { dismissKeyboard(); govMenu = true })
                DropdownMenu(expanded = govMenu, onDismissRequest = { govMenu = false }) {
                    govs.forEach { (id, names) ->
                        DropdownMenuItem(
                            text = { Text(govLabel(names)) },
                            onClick = { govMenu = false; areaMenu = false; dismissKeyboard(); if (govId != id) { govId = id; areaId = null } },
                        )
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
            PostJobFieldLabel(strings.areaLabel)
            Box {
                OutlinedTextField(
                    value = areas.firstOrNull { it.id == areaId }?.let { areaLabel(it) } ?: "",
                    onValueChange = {},
                    readOnly = true,
                    singleLine = true,
                    enabled = !areasLoading && areas.isNotEmpty(),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                )
                Box(Modifier.matchParentSize().clickable(enabled = areas.isNotEmpty() && !areasLoading) { dismissKeyboard(); areaMenu = true })
                DropdownMenu(expanded = areaMenu, onDismissRequest = { areaMenu = false }) {
                    areas.forEach { a ->
                        DropdownMenuItem(
                            text = { Text(areaLabel(a)) },
                            onClick = { areaId = a.id; areaMenu = false; dismissKeyboard() },
                        )
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
            PostJobFieldLabel(strings.postJobTypeLabel)
            // The full 6-type set, identical to the jobs-tab filters.
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SelectableChip(strings.jobTypeFullTime, jobType == "full_time") { jobType = "full_time" }
                SelectableChip(strings.jobTypePartTime, jobType == "part_time") { jobType = "part_time" }
                SelectableChip(strings.jobTypeRemote, jobType == "remote") { jobType = "remote" }
            }
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SelectableChip(strings.jobTypeDaily, jobType == "daily") { jobType = "daily" }
                SelectableChip(strings.jobTypeTemporary, jobType == "temporary") { jobType = "temporary" }
                SelectableChip(strings.jobTypeInternship, jobType == "internship") { jobType = "internship" }
            }
            Spacer(Modifier.height(16.dp))
            PostJobFieldLabel(strings.postJobSalaryLabel)
            OutlinedTextField(
                value = salary,
                onValueChange = { v -> salary = v.filter { it.isDigit() }.take(12) },
                placeholder = { Text(strings.postJobSalaryHint) },
                suffix = { Text(strings.currencyIqd) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
            )
            Spacer(Modifier.height(16.dp))
            PostJobFieldLabel(strings.postJobDescriptionLabel)
            OutlinedTextField(
                value = description,
                onValueChange = { description = it.take(2000) },
                placeholder = { Text(strings.postJobDescriptionHint) },
                minLines = 5,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
            )
            Spacer(Modifier.height(16.dp))
            PostJobFieldLabel(strings.postJobRequirementsLabel)
            OutlinedTextField(
                value = requirements,
                onValueChange = { requirements = it.take(2000) },
                placeholder = { Text(strings.postJobRequirementsHint) },
                minLines = 3,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
            )
            if (error != null) {
                Spacer(Modifier.height(12.dp))
                Text(
                    error!!,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                )
            }
            Spacer(Modifier.height(20.dp))
        }
        if (showDone) SuccessDialog(strings.jobPostedTitle, strings.jobPostedBody, strings.okLabel) {
            showDone = false; onSaved(); onBack()
        }
        ShaghlPrimaryButton(
            text = if (busy) "..." else if (editJob != null) strings.saveChanges else strings.postJobSubmit,
            enabled = !busy,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
            onClick = run@ {
                if (title.isBlank() || description.isBlank()) {
                    error = strings.postJobRequiredError
                    return@run
                }
                busy = true
                error = null
                scope.launch {
                    val res = if (editJob != null) viewModel.updateJob(
                        token, refreshToken, editJob.id, title, description, jobType, govId, areaId, salary,
                        requirements, requirements.isNotBlank() || !editJob.qualifications.isNullOrBlank(),
                    ) else viewModel.postJob(
                        token, refreshToken, userId,
                        companyName = company,
                        title = title,
                        description = description,
                        jobType = jobType,
                        governorateId = govId,
                        areaId = areaId,
                        salaryText = salary,
                        qualifications = requirements,
                    )
                    busy = false
                    if (res.isSuccess && editJob == null) {
                        showDone = true
                    } else if (res.isSuccess) {
                        onSaved()
                        onBack()
                    } else {
                        error = describeError(res.exceptionOrNull() as? Exception ?: Exception("unknown"))
                    }
                }
            },
        )
    }
}

@Composable
private fun PostJobFieldLabel(text: String) {
    Text(text, style = MaterialTheme.typography.titleMedium)
    Spacer(Modifier.height(8.dp))
}

/** HAKAM-style selected state for options: subtle tinted fill + checkmark (not the solid
 *  primary, which stays reserved for main buttons). Used by all option chips. */
@Composable
internal fun SelectableChip(text: String, selected: Boolean, onClick: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
            else MaterialTheme.colorScheme.background,
        modifier = Modifier
            .then(
                if (selected) Modifier.border(
                    1.dp,
                    MaterialTheme.colorScheme.primary.copy(alpha = 0.45f),
                    RoundedCornerShape(16.dp),
                ) else Modifier
            )
            .clickable(onClick = onClick),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
        ) {
            Text(
                text,
                style = MaterialTheme.typography.labelMedium,
                color = if (selected) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (selected) {
                Spacer(Modifier.width(6.dp))
                Icon(
                    Icons.Filled.Check,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp),
                )
            }
        }
    }
}
