package iq.shaghl.shaghl.dev.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import iq.shaghl.core.ui.ShaghlLanguage
import iq.shaghl.core.ui.ShaghlPrimaryButton
import iq.shaghl.core.ui.ShaghlTextField
import iq.shaghl.shaghl.dev.DemoStrings
import iq.shaghl.shaghl.dev.Fs
import iq.shaghl.shaghl.dev.GeoOptionsField
import iq.shaghl.shaghl.dev.data.ContentApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

/**
 * Stage-2 registration (4ax): country, governorate, قضاء (district) and age, right
 * after email OTP verify or first Google sign-in, before the account-type stage.
 * 4bk: the geo pickers read the live backend tables (countries / governorates /
 * areas); the write sets profiles.age, country_code (locked afterwards),
 * governorate_id and area_id. The main gate opens when the write succeeds.
 */
/** Hard ceiling on one geo fetch so the form can never hang on it. */
private const val GEO_TIMEOUT_MS = 12_000L

@Composable
fun RegistrationDetailsScreen(
    vm: AuthViewModel,
    strings: DemoStrings,
    language: ShaghlLanguage,
) {
    val busy by vm.busy.collectAsState()
    val scope = rememberCoroutineScope()
    var age by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    // Live geo, loaded per selection level. English shows name_en; Arabic and
    // Kurdish show name_ar (some names are English fallbacks on the server).
    fun label(t: Triple<*, String, String>): String = if (language == ShaghlLanguage.English) t.third else t.second

    var countries by remember { mutableStateOf<List<Triple<String, String, String>>?>(null) }
    var countryCode by remember { mutableStateOf<String?>(null) }
    var governorates by remember { mutableStateOf<List<Triple<Int, String, String>>?>(null) }
    var governorateId by remember { mutableStateOf<Int?>(null) }
    var areas by remember { mutableStateOf<List<Triple<Int, String, String>>?>(null) }
    var areaId by remember { mutableStateOf<Int?>(null) }

    suspend fun bearer(): String = vm.validAccessToken() ?: AuthApi.ANON_KEY

    // 4bm: a geo fetch that fails or hangs must never leave the form stuck on
    // "جاري التحميل". Every call is bounded, a failure flips geoError, and the
    // retry row re-runs the same level instead of blocking the whole screen.
    var geoAttempt by remember { mutableStateOf(0) }
    var geoError by remember { mutableStateOf(false) }

    LaunchedEffect(geoAttempt) {
        geoError = false
        countries = null
        val loaded = withTimeoutOrNull(GEO_TIMEOUT_MS) {
            runCatching { ContentApi.liveCountries(bearer()) }.getOrNull()
        }
        if (loaded == null) geoError = true else countries = loaded
    }
    LaunchedEffect(countryCode, geoAttempt) {
        governorates = null; governorateId = null; areas = null; areaId = null
        val c = countryCode ?: return@LaunchedEffect
        val loaded = withTimeoutOrNull(GEO_TIMEOUT_MS) {
            runCatching { ContentApi.liveGovernorates(bearer(), c) }.getOrNull()
        }
        if (loaded == null) geoError = true else governorates = loaded
    }
    LaunchedEffect(governorateId, geoAttempt) {
        areas = null; areaId = null
        val g = governorateId ?: return@LaunchedEffect
        val loaded = withTimeoutOrNull(GEO_TIMEOUT_MS) {
            runCatching { ContentApi.liveAreas(bearer(), g) }.getOrNull()
        }
        if (loaded == null) geoError = true else areas = loaded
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
        GeoOptionsField(
            countries?.firstOrNull { it.first == countryCode }?.let(::label),
            if (countries == null) Fs.loading else Fs.country,
            countries?.map(::label).orEmpty(),
            label = Fs.country,
        ) { picked ->
            countryCode = countries?.firstOrNull { label(it) == picked }?.first
            error = null
        }
        if (countryCode != null) {
            Spacer(Modifier.height(12.dp))
            GeoOptionsField(
                governorates?.firstOrNull { it.first == governorateId }?.let(::label),
                if (governorates == null) Fs.loading else Fs.governorate,
                governorates?.map(::label).orEmpty(),
                label = Fs.governorate,
            ) { picked ->
                governorateId = governorates?.firstOrNull { label(it) == picked }?.first
                error = null
            }
        }
        if (governorateId != null) {
            Spacer(Modifier.height(12.dp))
            GeoOptionsField(
                areas?.firstOrNull { it.first == areaId }?.let(::label),
                if (areas == null) Fs.loading else Fs.district,
                areas?.map(::label).orEmpty(),
                label = Fs.district,
            ) { picked ->
                areaId = areas?.firstOrNull { label(it) == picked }?.first
                error = null
            }
        }
        Spacer(Modifier.height(12.dp))
        ShaghlTextField(age, { age = it.filter(Char::isDigit).take(3) }, strings.regAge, keyboardType = KeyboardType.Number)
        if (geoError) {
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    Fs.geoLoadFailed,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    strings.retryLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .clip(androidx.compose.foundation.shape.RoundedCornerShape(8.dp))
                        .clickable { geoAttempt++ }
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                )
            }
        }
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
                val c = countryCode
                val g = governorateId
                val d = areaId
                when {
                    a == null || a <= 0 || c == null || g == null || d == null -> error = strings.regErrorRequired
                    else -> scope.launch {
                        vm.saveRegistrationDetails(a, g, c, d).exceptionOrNull()?.let { error = authErrorText(it, strings) }
                    }
                }
            },
        )
        Spacer(Modifier.height(24.dp))
    }
}
