package iq.shaghl.shaghl.dev.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import iq.shaghl.core.ui.ShaghlPrimaryButton
import iq.shaghl.core.ui.ShaghlTextField
import iq.shaghl.shaghl.dev.DemoStrings
import iq.shaghl.core.ui.ShaghlLanguage
import iq.shaghl.shaghl.dev.data.ContentApi
import kotlinx.coroutines.launch

/**
 * Stage-2 registration (4ax): age, governorate and district, right after email OTP verify
 * or first Google sign-in, before the account-type stage. Writes profiles.age and
 * profiles.governorate_id; district is collected but not persisted yet (no profiles
 * column - flagged to the backend). The main gate opens when the write succeeds.
 */
@Composable
fun RegistrationDetailsScreen(
    vm: AuthViewModel,
    strings: DemoStrings,
    language: ShaghlLanguage,
) {
    val busy by vm.busy.collectAsState()
    val scope = rememberCoroutineScope()
    var age by remember { mutableStateOf("") }
    var governorateId by remember { mutableStateOf<Int?>(null) }
    var district by remember { mutableStateOf("") }
    var govMenu by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    val governorates = remember { ContentApi.governorateOptions() }
    fun govLabel(g: Pair<Int, Triple<String, String, String>>): String = when (language) {
        ShaghlLanguage.Kurdish -> g.second.second
        ShaghlLanguage.English -> g.second.third
        else -> g.second.first
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
            .systemBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp),
    ) {
        Spacer(Modifier.height(48.dp))
        Text(strings.regDetailsTitle, style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.height(28.dp))
        ShaghlTextField(age, { age = it.filter(Char::isDigit).take(3) }, strings.regAge, keyboardType = KeyboardType.Number)
        Spacer(Modifier.height(12.dp))
        Box(Modifier.fillMaxWidth()) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp))
                    .clickable { govMenu = true }
                    .padding(horizontal = 16.dp, vertical = 16.dp),
            ) {
                Text(
                    governorateId?.let { id -> governorates.firstOrNull { it.first == id }?.let(::govLabel) }
                        ?: strings.regGovernorate,
                    style = MaterialTheme.typography.bodyLarge,
                    color = if (governorateId == null) MaterialTheme.colorScheme.onSurfaceVariant
                        else MaterialTheme.colorScheme.onSurface,
                )
            }
            DropdownMenu(expanded = govMenu, onDismissRequest = { govMenu = false }) {
                governorates.forEach { g ->
                    DropdownMenuItem(
                        text = { Text(govLabel(g)) },
                        onClick = { governorateId = g.first; govMenu = false; error = null },
                    )
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        ShaghlTextField(district, { district = it; error = null }, strings.regDistrict)
        if (error != null) {
            Spacer(Modifier.height(8.dp))
            Text(error!!, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
        }
        Spacer(Modifier.height(24.dp))
        ShaghlPrimaryButton(
            text = strings.regContinue,
            enabled = !busy,
            modifier = Modifier.align(Alignment.CenterHorizontally).fillMaxWidth(),
            onClick = {
                val a = age.toIntOrNull()
                val g = governorateId
                when {
                    a == null || a <= 0 || g == null || district.isBlank() -> error = strings.regErrorRequired
                    else -> scope.launch {
                        vm.saveRegistrationDetails(a, g).exceptionOrNull()?.let { error = authErrorText(it, strings) }
                    }
                }
            },
        )
        Spacer(Modifier.height(24.dp))
    }
}
