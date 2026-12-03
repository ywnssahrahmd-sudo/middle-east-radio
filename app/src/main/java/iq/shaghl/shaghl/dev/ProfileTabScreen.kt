package iq.shaghl.shaghl.dev

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.TextButton
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import iq.shaghl.core.ui.SHIMMER_CONTENT_FADE_IN_MS
import iq.shaghl.core.ui.SHIMMER_SWEEP_MS
import iq.shaghl.core.ui.ShaghlCard
import iq.shaghl.core.ui.ShaghlIcons
import iq.shaghl.core.ui.ShaghlLanguage
import iq.shaghl.core.ui.ShimmerProfileCover
import kotlinx.coroutines.delay
import iq.shaghl.core.ui.rememberShaghlHaptics

/**
 * Profile tab demo: settings-style list proving the instant language switch
 * (font + direction, no restart), dark mode, and the version footer.
 */
@Composable
fun ProfileTabScreen(
    strings: DemoStrings,
    language: ShaghlLanguage,
    onLanguageChange: (ShaghlLanguage) -> Unit,
    darkMode: Boolean,
    onDarkModeChange: (Boolean) -> Unit,
    visitKey: Int,
    accountEmail: String = "",
    fetchAccountName: suspend () -> String = { "" },
    onSignOut: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val haptics = rememberShaghlHaptics()
    var accountName by remember(visitKey) { mutableStateOf("") }
    var confirmSignOut by remember { mutableStateOf(false) }
    LaunchedEffect(visitKey) { accountName = fetchAccountName() }

    if (confirmSignOut) {
        AlertDialog(
            onDismissRequest = { confirmSignOut = false },
            title = { Text(strings.signOutConfirmTitle, style = MaterialTheme.typography.titleMedium) },
            confirmButton = {
                TextButton(onClick = {
                    confirmSignOut = false
                    haptics.lightTap()
                    onSignOut()
                }) {
                    Text(strings.signOutConfirmYes, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmSignOut = false }) { Text(strings.cancelLabel, style = MaterialTheme.typography.bodyMedium) }
            },
        )
    }
    var loading by remember(visitKey) { mutableStateOf(true) }
    LaunchedEffect(visitKey) {
        delay(SHIMMER_SWEEP_MS.toLong())
        loading = false
    }
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        Text(
            text = strings.tabProfileTitle,
            style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
            textAlign = TextAlign.Center,
        )
        Crossfade(
            targetState = loading,
            animationSpec = tween(durationMillis = SHIMMER_CONTENT_FADE_IN_MS),
            label = "tab-cover",
        ) { isLoading ->
            if (isLoading) {
                ShimmerProfileCover(runKey = visitKey)
            } else {
        Column(
            modifier = Modifier.verticalScroll(rememberScrollState()),
        ) {
        Spacer(Modifier.height(8.dp))

        // Account card (phase 2): real name from profiles + email + sign out.
        SettingsGroupLabel(strings.accountSection)
        ShaghlCard(modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp)) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                androidx.compose.material3.Icon(
                    ShaghlIcons.ProfileFill, contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(40.dp),
                )
                Spacer(Modifier.size(12.dp))
                Column {
                    Text(
                        text = accountName.ifBlank { "—" },
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Text(
                        text = accountEmail,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
        Text(
            text = strings.authSignOut,
            color = MaterialTheme.colorScheme.error,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 6.dp)
                .clickable {
                    haptics.lightTap()
                    confirmSignOut = true
                }
                .padding(horizontal = 16.dp, vertical = 12.dp),
            textAlign = TextAlign.Center,
        )

        Spacer(Modifier.height(8.dp))

        SettingsGroupLabel(strings.languageLabel)
        ShaghlLanguage.entries.forEach { lang ->
            SettingsRow(
                title = lang.nativeName,
                selected = lang == language,
                onClick = {
                    haptics.lightTap()
                    onLanguageChange(lang)
                },
            )
        }

        HorizontalDivider(
            modifier = Modifier.padding(vertical = 10.dp),
            thickness = 0.5.dp,
            color = MaterialTheme.colorScheme.outlineVariant,
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = strings.darkModeLabel,
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.weight(1f),
            )
            Switch(
                checked = darkMode,
                onCheckedChange = {
                    haptics.lightTap()
                    onDarkModeChange(it)
                },
                colors = SwitchDefaults.colors(checkedTrackColor = MaterialTheme.colorScheme.primary),
            )
        }

        HorizontalDivider(
            modifier = Modifier.padding(vertical = 10.dp),
            thickness = 0.5.dp,
            color = MaterialTheme.colorScheme.outlineVariant,
        )

        Text(
            text = strings.aboutVersion,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            textAlign = TextAlign.Center,
        )
        }
            }
        }
    }
}

@Composable
private fun SettingsGroupLabel(label: String) {
    Text(
        text = label,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
    )
}

@Composable
private fun SettingsRow(title: String, selected: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .background(
                if (selected) MaterialTheme.colorScheme.secondaryContainer
                else MaterialTheme.colorScheme.surface,
            )
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.bodyLarge,
            color = if (selected) MaterialTheme.colorScheme.primary
            else MaterialTheme.colorScheme.onSurface,
        )
    }
}
