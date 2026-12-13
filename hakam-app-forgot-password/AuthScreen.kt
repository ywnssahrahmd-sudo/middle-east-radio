package com.younis.hakam.feature.auth

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.res.painterResource
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.ButtonDefaults
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.launch
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.younis.hakam.core.designsystem.component.HakamLogoMark
import com.younis.hakam.core.designsystem.component.HakamPrimaryButton
import com.younis.hakam.core.designsystem.component.HakamSegmented
import com.younis.hakam.core.designsystem.theme.HakamColors
import com.younis.hakam.core.ui.text

@Composable
fun AuthRoute(onDone: () -> Unit, onBack: () -> Unit, canLeave: Boolean = true, viewModel: AuthViewModel = hiltViewModel()) {
    val s by viewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(s.done) { if (s.done) onDone() }
    AuthScreen(s, viewModel, onBack, canLeave)
}

@Composable
fun AuthScreen(state: AuthUiState, vm: AuthViewModel, onBack: () -> Unit, canLeave: Boolean = true) {
    // 0.8.3: one back map (AuthBack) for the toolbar arrow and the system/gesture back.
    val back = AuthBack.of(state.step)
    val doBack = { if (vm.back()) onBack() }
    // Root sign-in/sign-up while signed out: let the system finish the app (no handler). Everything else is handled here,
    // including COMPLETE_PROFILE, which swallows back until the name + age are saved.
    BackHandler(enabled = back != AuthBack.Leave || canLeave) { doBack() }
    // 0.8.5: step changes use the same 700 ms fade as قاموس لهجات العراق; typing never animates (keyed on step).
    androidx.compose.animation.AnimatedContent(
        targetState = state,
        contentKey = { it.step },
        transitionSpec = {
            val a = depth(initialState.step); val b = depth(targetState.step)
            if (a == b) com.younis.hakam.core.designsystem.motion.HakamMotion.fadeThrough()
            else com.younis.hakam.core.designsystem.motion.HakamMotion.page()
        },
        label = "auth-step",
    ) { s -> AuthStepContent(s, vm, canLeave, doBack) }
}

/** Depth of a step for the transition direction (sign-in/up are the roots). */
private fun depth(s: AuthStep) = when (s) {
    AuthStep.SIGN_IN, AuthStep.SIGN_UP -> 0
    AuthStep.CONFIRM_CODE, AuthStep.FORGOT -> 1
    AuthStep.RESET -> 2
    AuthStep.COMPLETE_PROFILE -> 3
}

@Composable
private fun AuthStepContent(s: AuthUiState, vm: AuthViewModel, canLeave: Boolean, doBack: () -> Unit) {
    val back = AuthBack.of(s.step)
    Column(
        Modifier.fillMaxSize().background(HakamColors.PitchGradient).statusBarsPadding().imePadding()
            .verticalScroll(rememberScrollState()).padding(horizontal = 24.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        val showBack = back is AuthBack.Go || (back == AuthBack.Leave && canLeave)
        if (showBack) IconButton(onClick = doBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.auth_back)) }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) { HakamLogoMark(size = 64.dp) }
        Text(stringResource(title(s.step)), style = MaterialTheme.typography.headlineSmall, color = HakamColors.White, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
        if (s.step == AuthStep.SIGN_IN || s.step == AuthStep.SIGN_UP) ModeSwitch(s.step) { vm.go(it) }

        when (s.step) {
            AuthStep.SIGN_UP -> {
                Field(s.name, vm::name, R.string.auth_name, KeyboardType.Text)
                Field(s.email, vm::email, R.string.auth_email, KeyboardType.Email)
                Field(s.password, vm::password, R.string.auth_password, KeyboardType.Password, secret = true)
                Hint(stringResource(R.string.auth_password_rule))
                AgeQuestion(s.adult, vm::adult)
            }
            AuthStep.COMPLETE_PROFILE -> {
                Hint(stringResource(R.string.auth_complete_explain))
                Field(s.name, vm::name, R.string.auth_name, KeyboardType.Text)
                AgeQuestion(s.adult, vm::adult)
            }
            AuthStep.SIGN_IN -> {
                Field(s.email, vm::email, R.string.auth_email, KeyboardType.Email)
                Field(s.password, vm::password, R.string.auth_password, KeyboardType.Password, secret = true)
            }
            AuthStep.CONFIRM_CODE -> {
                Hint(stringResource(R.string.auth_code_explain, s.email))
                Field(s.code, vm::code, R.string.auth_code, KeyboardType.NumberPassword)
            }
            AuthStep.FORGOT -> {
                Hint(stringResource(R.string.auth_forgot_explain))
                Field(s.email, vm::email, R.string.auth_email, KeyboardType.Email)
            }
            AuthStep.RESET -> {
                Hint(stringResource(R.string.auth_code_explain, s.email))
                Field(s.code, vm::code, R.string.auth_code, KeyboardType.NumberPassword)
                Field(s.password, vm::password, R.string.auth_new_password, KeyboardType.Password, secret = true)
            }
        }
        s.info?.let { Text(stringResource(it), color = HakamColors.Green, style = MaterialTheme.typography.bodyMedium) }
        s.error?.let { Text(it.text(), color = HakamColors.Error, style = MaterialTheme.typography.bodyMedium) }
        HakamPrimaryButton(stringResource(action(s.step)), vm::submit, Modifier.fillMaxWidth(), enabled = !s.busy)
        if (s.step == AuthStep.SIGN_IN || s.step == AuthStep.SIGN_UP) OtherWays(s, vm)
        when (s.step) {
            AuthStep.SIGN_IN -> TextButton(onClick = { vm.go(AuthStep.FORGOT) }, enabled = !s.busy) {
                Text(stringResource(R.string.auth_forgot), color = HakamColors.Gold)
            }
            AuthStep.CONFIRM_CODE, AuthStep.RESET -> {
                val wait = s.resendInSeconds
                TextButton(onClick = vm::resend, enabled = wait <= 0 && !s.busy) {
                    Text(
                        if (wait > 0) stringResource(R.string.auth_resend_in, wait.toString())
                        else stringResource(R.string.auth_resend),
                    )
                }
            }
            else -> {}
        }
    }
}

/** 0.8.0: «أو» + Sign in with Google, under the main button of the sign-in and sign-up screens. */
@Composable
private fun OtherWays(s: AuthUiState, vm: AuthViewModel) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        HorizontalDivider(Modifier.weight(1f), color = HakamColors.Outline)
        Text(stringResource(R.string.auth_or), color = HakamColors.TextSecondary, style = MaterialTheme.typography.bodyMedium)
        HorizontalDivider(Modifier.weight(1f), color = HakamColors.Outline)
    }
    // Official "Continue with Google" button (Google Identity branding): white #FFFFFF, 1dp #747775
    // border, #1F1F1F text, 20dp four-colour G, 12dp gap, pill. Logo is first in the Row so it
    // sits on the leading side in RTL. Login logic is unchanged.
    OutlinedButton(
        onClick = {
            if (!vm.googleStarted()) return@OutlinedButton
            val nonce = vm.newGoogleNonce()
            scope.launch {
                runCatching { GoogleSignIn.idToken(context, nonce) }
                    .onSuccess { vm.googleToken(it, nonce) }
                    .onFailure { vm.googleFailed(GoogleSignInErrors.map(it)) }
            }
        },
        enabled = !s.busy,
        modifier = Modifier.fillMaxWidth(),
        // M3 OutlinedButton (default pill shape, height, ripple and states) wearing Google's branding colours.
        border = BorderStroke(1.dp, Color(0xFF747775)),
        colors = ButtonDefaults.outlinedButtonColors(containerColor = Color.White, contentColor = Color(0xFF1F1F1F)),
    ) {
        Image(painterResource(R.drawable.ic_google_g), contentDescription = null, modifier = Modifier.size(20.dp))
        androidx.compose.foundation.layout.Spacer(Modifier.width(12.dp))
        Text(stringResource(R.string.auth_google), style = MaterialTheme.typography.labelLarge, color = Color(0xFF1F1F1F))
    }
}

/** 0.8.0 «هل عمرك 18 سنة أو أكثر؟» with two explicit answers (required at account creation; "yes" can't be undone). */
@Composable
private fun AgeQuestion(answer: Boolean?, onAnswer: (Boolean) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(stringResource(R.string.auth_age_question), style = MaterialTheme.typography.bodyLarge)
        // 0.8.3: stock M3 segmented buttons; nothing selected until answered.
        HakamSegmented(
            options = listOf(stringResource(R.string.auth_age_yes), stringResource(R.string.auth_age_no)),
            selected = when (answer) { true -> 0; false -> 1; null -> null },
            onSelect = { onAnswer(it == 0) },
        )
        Hint(stringResource(R.string.auth_age_hint))
    }
}

@Composable
private fun ModeSwitch(step: AuthStep, onSelect: (AuthStep) -> Unit) {
    // 0.8.3: sign-in / sign-up as stock M3 segmented buttons.
    HakamSegmented(
        options = listOf(stringResource(R.string.auth_tab_sign_in), stringResource(R.string.auth_tab_sign_up)),
        selected = if (step == AuthStep.SIGN_UP) 1 else 0,
        onSelect = { onSelect(if (it == 1) AuthStep.SIGN_UP else AuthStep.SIGN_IN) },
    )
}

@Composable
private fun Field(value: String, onChange: (String) -> Unit, label: Int, type: KeyboardType, secret: Boolean = false) {
    OutlinedTextField(
        value = value, onValueChange = onChange, label = { Text(stringResource(label)) }, singleLine = true,
        modifier = Modifier.fillMaxWidth(),
        visualTransformation = if (secret) PasswordVisualTransformation() else androidx.compose.ui.text.input.VisualTransformation.None,
        keyboardOptions = KeyboardOptions(keyboardType = type, imeAction = ImeAction.Next),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = HakamColors.Green, unfocusedBorderColor = HakamColors.Outline, cursorColor = HakamColors.Green,
            focusedLabelColor = HakamColors.Green, unfocusedLabelColor = HakamColors.TextSecondary,
            focusedTextColor = HakamColors.White, unfocusedTextColor = HakamColors.White,
            focusedPlaceholderColor = HakamColors.TextSecondary, unfocusedPlaceholderColor = HakamColors.TextSecondary,
        ),
    )
}

@Composable
private fun Hint(text: String) = Text(text, style = MaterialTheme.typography.bodyMedium, color = HakamColors.TextSecondary,
    modifier = Modifier.fillMaxWidth())

private fun title(s: AuthStep) = when (s) {
    AuthStep.SIGN_IN -> R.string.auth_title_sign_in; AuthStep.SIGN_UP -> R.string.auth_title_sign_up
    AuthStep.CONFIRM_CODE -> R.string.auth_title_confirm; AuthStep.FORGOT, AuthStep.RESET -> R.string.auth_title_reset
    AuthStep.COMPLETE_PROFILE -> R.string.auth_title_complete
}
private fun action(s: AuthStep) = when (s) {
    AuthStep.SIGN_IN -> R.string.auth_do_sign_in; AuthStep.SIGN_UP -> R.string.auth_do_sign_up
    AuthStep.CONFIRM_CODE -> R.string.auth_do_confirm; AuthStep.FORGOT -> R.string.auth_do_send_code
    AuthStep.RESET -> R.string.auth_do_reset
    AuthStep.COMPLETE_PROFILE -> R.string.auth_do_complete
}
