package iq.shaghl.shaghl.dev

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import iq.shaghl.core.ui.ShaghlLanguage
import iq.shaghl.core.ui.ShaghlPrimaryButton
import iq.shaghl.shaghl.dev.data.ContentApi
import kotlinx.coroutines.launch

/** نشر وظيفة — matches the user's approved mock (image-5bdeb406): title, company name,
 *  city dropdown (default بغداد), 3 work-type chips, monthly salary, description, publish. */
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
) {
    BackHandler(onBack = onBack)
    val scope = rememberCoroutineScope()
    var title by remember { mutableStateOf("") }
    var company by remember { mutableStateOf("") }
    var govId by remember { mutableIntStateOf(1) } // بغداد default, per the mock
    var govMenu by remember { mutableStateOf(false) }
    var jobType by remember { mutableStateOf("full_time") }
    var salary by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    val govs = remember { ContentApi.governorateOptions() }
    fun govLabel(names: Triple<String, String, String>): String = when (language) {
        ShaghlLanguage.Arabic -> names.first
        ShaghlLanguage.Kurdish -> names.second
        ShaghlLanguage.English -> names.third
    }

    Column(
        modifier = modifier.fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
            .systemBarsPadding(),
    ) {
        OverlayHeader(strings.postJobTitle, onBack)
        Column(
            modifier = Modifier.weight(1f).verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
        ) {
            Spacer(Modifier.height(8.dp))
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
            PostJobFieldLabel(strings.postJobCompanyLabel)
            OutlinedTextField(
                value = company,
                onValueChange = { company = it },
                placeholder = { Text(strings.postJobCompanyHint) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
            )
            Spacer(Modifier.height(16.dp))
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
                Box(Modifier.matchParentSize().clickable { govMenu = true })
                DropdownMenu(expanded = govMenu, onDismissRequest = { govMenu = false }) {
                    govs.forEach { (id, names) ->
                        DropdownMenuItem(
                            text = { Text(govLabel(names)) },
                            onClick = { govId = id; govMenu = false },
                        )
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
            PostJobFieldLabel(strings.postJobTypeLabel)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PostJobTypeChip(strings.jobTypeFullTime, jobType == "full_time") { jobType = "full_time" }
                PostJobTypeChip(strings.jobTypePartTime, jobType == "part_time") { jobType = "part_time" }
                PostJobTypeChip(strings.jobTypeRemote, jobType == "remote") { jobType = "remote" }
            }
            Spacer(Modifier.height(16.dp))
            PostJobFieldLabel(strings.postJobSalaryLabel)
            OutlinedTextField(
                value = salary,
                onValueChange = { salary = it },
                placeholder = { Text(strings.postJobSalaryHint) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
            )
            Spacer(Modifier.height(16.dp))
            PostJobFieldLabel(strings.postJobDescriptionLabel)
            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                placeholder = { Text(strings.postJobDescriptionHint) },
                minLines = 5,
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
        ShaghlPrimaryButton(
            text = if (busy) "..." else strings.postJobSubmit,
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
                val res = viewModel.postJob(
                    token, refreshToken, userId,
                    companyName = company,
                    title = title,
                    description = description,
                    jobType = jobType,
                    governorateId = govId,
                    salaryText = salary,
                )
                busy = false
                if (res.isSuccess) {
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

@Composable
private fun PostJobTypeChip(text: String, selected: Boolean, onClick: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.background,
        modifier = Modifier.clickable(onClick = onClick),
    ) {
        Text(
            text,
            style = MaterialTheme.typography.labelMedium,
            color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
        )
    }
}
