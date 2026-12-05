package iq.shaghl.shaghl.dev.auth

import androidx.activity.ComponentActivity
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.width
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedButton
import androidx.compose.ui.graphics.Color
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import iq.shaghl.core.ui.ShaghlMotion
import iq.shaghl.core.ui.ShaghlPrimaryButton
import iq.shaghl.core.ui.ShaghlTextField
import iq.shaghl.core.ui.ShaghlTonalButton
import iq.shaghl.shaghl.dev.DemoStrings
import iq.shaghl.shaghl.dev.R
import java.io.IOException
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private sealed interface AuthRoute {
    data object Login : AuthRoute
    data object Signup : AuthRoute
    data object Forgot : AuthRoute
    data class Otp(val email: String, val recovery: Boolean, val fromSignup: Boolean) : AuthRoute
    data class NewPassword(val email: String) : AuthRoute
}

/** Survives activity recreation AND process death: switching to the mail app for the code
 *  (MIUI kills backgrounded apps) must not drop the user back to the login page. */
private val AuthRouteSaver = androidx.compose.runtime.saveable.Saver<AuthRoute, String>(
    save = { route ->
        when (route) {
            is AuthRoute.Login -> "login"
            is AuthRoute.Signup -> "signup"
            is AuthRoute.Forgot -> "forgot"
            is AuthRoute.Otp -> "otp|${route.email}|${route.recovery}|${route.fromSignup}"
            is AuthRoute.NewPassword -> "newpass|${route.email}"
        }
    },
    restore = { str ->
        val p = str.split("|")
        when (p[0]) {
            "signup" -> AuthRoute.Signup
            "forgot" -> AuthRoute.Forgot
            "otp" -> AuthRoute.Otp(p.getOrElse(1) { "" }, p.getOrElse(2) { "false" }.toBoolean(), p.getOrElse(3) { "false" }.toBoolean())
            "newpass" -> AuthRoute.NewPassword(p.getOrElse(1) { "" })
            else -> AuthRoute.Login
        }
    },
)

/** Maps a failure to a user-facing string; OtpRequired is handled by navigation, never here. */
internal fun authErrorText(t: Throwable, s: DemoStrings): String = when (t) {
    is AuthException -> when (t.code) {
        "invalid_grant", "invalid_credentials", "validation_failed", "bad_code_verifier" -> s.authErrorCreds
        "email_already_registered", "user_already_exists", "email_exists" -> s.authErrorEmailRegistered
        else -> s.authErrorGeneric
    }
    is IOException -> s.authErrorNetwork
    else -> s.authErrorGeneric
}

private fun String.toWesternDigits(): String = map { c ->
    when (c) {
        in '٠'..'٩' -> '0' + (c - '٠')
        in '۰'..'۹' -> '0' + (c - '۰')
        else -> c
    }
}.joinToString("")

@Composable
fun AuthFlow(vm: AuthViewModel, strings: DemoStrings) {
    var route by androidx.compose.runtime.saveable.rememberSaveable(stateSaver = AuthRouteSaver) {
        mutableStateOf<AuthRoute>(AuthRoute.Login)
    }
    var notice by remember { mutableStateOf<String?>(null) }
    AnimatedContent(
        targetState = route,
        transitionSpec = { ShaghlMotion.page() },
        label = "auth-nav",
    ) { r ->
        when (r) {
            is AuthRoute.Login -> LoginScreen(
                vm, strings, notice,
                onSignup = { route = AuthRoute.Signup; notice = null },
                onForgot = { route = AuthRoute.Forgot; notice = null },
                onOtp = { email, recovery -> route = AuthRoute.Otp(email, recovery, fromSignup = false); notice = null },
                onNoticeShown = { notice = null },
            )
            is AuthRoute.Signup -> SignupScreen(
                vm, strings,
                onLogin = { route = AuthRoute.Login },
                onOtp = { email -> route = AuthRoute.Otp(email, recovery = false, fromSignup = true) },
            )
            is AuthRoute.Forgot -> ForgotScreen(
                vm, strings,
                onBack = { route = AuthRoute.Login },
                onOtp = { email -> route = AuthRoute.Otp(email, recovery = true, fromSignup = false) },
            )
            is AuthRoute.Otp -> OtpScreen(
                vm, strings, r.email, r.recovery,
                onBack = {
                    route = when {
                        r.recovery -> AuthRoute.Forgot
                        r.fromSignup -> AuthRoute.Signup
                        else -> AuthRoute.Login
                    }
                },
                onRecoveryVerified = { route = AuthRoute.NewPassword(r.email) },
            )
            is AuthRoute.NewPassword -> NewPasswordScreen(
                vm, strings,
                onBack = { route = AuthRoute.Otp(r.email, recovery = true, fromSignup = false) },
                onDone = {
                    notice = strings.authPasswordUpdated
                    route = AuthRoute.Login
                },
            )
        }
    }
}

@Composable
private fun AuthScaffold(
    strings: DemoStrings,
    title: String,
    busy: Boolean,
    onBack: (() -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(Modifier.height(56.dp))
        if (onBack != null) {
            // Same enlarged back affordance as the pushed screens: 48dp touch target, 28dp arrow.
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterStart) {
                Box(
                    modifier = Modifier.size(48.dp).clip(androidx.compose.foundation.shape.RoundedCornerShape(21.dp)).clickable(onClick = onBack),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(28.dp),
                    )
                }
            }
        }
        Spacer(Modifier.height(26.dp))
        Text(title, style = MaterialTheme.typography.headlineSmall, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
        androidx.compose.foundation.layout.Box(
            modifier = Modifier.fillMaxWidth().padding(top = 10.dp).height(4.dp),
        ) {
            if (busy) LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
        }
        Spacer(Modifier.height(16.dp))
        content()
    }
}

@Composable
private fun NetworkDetailLine(
    error: String?,
    networkDetail: String?,
    strings: DemoStrings,
) {
    if (error == strings.authErrorNetwork && networkDetail != null) {
        var show by remember { mutableStateOf(false) }
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = strings.errorDetails,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier
                    .clickable { show = !show }
                    .padding(4.dp),
            )
            if (show) {
                Text(
                    text = networkDetail,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp),
                )
            }
        }
    }
}

@Composable
private fun ErrorText(text: String?) {
    // Fixed-height slot: the form must never jump/shake when an error appears or clears.
    androidx.compose.foundation.layout.Box(
        modifier = Modifier.fillMaxWidth().padding(top = 10.dp).height(20.dp),
        contentAlignment = Alignment.Center,
    ) {
        if (text != null) {
            Text(
                text = text,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 1,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun ConsentRow(strings: DemoStrings) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(top = 22.dp),
        horizontalArrangement = Arrangement.Center,
    ) {
        Text(strings.authConsentPrefix + " ", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(strings.authTerms, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.secondary,
            modifier = Modifier.clickable { /* links arrive with the content phase */ })
        Text(" " + strings.authAnd + " ", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(strings.authPrivacy, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.secondary,
            modifier = Modifier.clickable { })
    }
}

/** HAKAM 0.8.0 parity: official Google branding (white, 1dp #747775, #1F1F1F, 20dp G) on an
 *  M3 OutlinedButton, driving the native "Sign in with Google" account picker. */
@Composable
private fun GoogleButton(vm: AuthViewModel, strings: DemoStrings, onError: (String) -> Unit) {
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val activity = context as? ComponentActivity
    val credentialManager = remember { CredentialManager.create(context) }
    OutlinedButton(
        shape = iq.shaghl.core.ui.ShaghlButtonShape,
        onClick = {
            if (activity == null) { onError(strings.authErrorGoogle); return@OutlinedButton }
            val nonce = GoogleNonce.generate()
            scope.launch {
                try {
                    val option = GetSignInWithGoogleOption.Builder(AuthApi.GOOGLE_SERVER_CLIENT_ID)
                        .setNonce(GoogleNonce.sha256Hex(nonce))
                        .build()
                    val request = GetCredentialRequest.Builder().addCredentialOption(option).build()
                    val result = credentialManager.getCredential(activity, request)
                    val cred = result.credential
                    if (cred is CustomCredential && cred.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                        val google = GoogleIdTokenCredential.createFrom(cred.data)
                        val r = vm.signInWithGoogle(google.idToken, nonce)
                        r.exceptionOrNull()?.let { onError(authErrorText(it, strings)) }
                    } else {
                        onError(strings.authErrorGoogle)
                    }
                } catch (e: GetCredentialCancellationException) {
                    // User dismissed the account picker: stay silent (HAKAM behavior).
                } catch (e: GetCredentialException) {
                    onError(strings.authErrorGoogle)
                } catch (e: Exception) {
                    onError(authErrorText(e, strings))
                }
            }
        },
        modifier = Modifier.fillMaxWidth(),
        border = BorderStroke(1.dp, Color(0xFF747775)),
        colors = ButtonDefaults.outlinedButtonColors(containerColor = Color.White, contentColor = Color(0xFF1F1F1F)),
    ) {
        Image(painterResource(R.drawable.ic_google_g), contentDescription = null, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(12.dp))
        Text(strings.authGoogle, style = MaterialTheme.typography.labelLarge, color = Color(0xFF1F1F1F))
    }
}

/** «أو» between two hairlines, HAKAM OtherWays style. */
@Composable
private fun OrDivider(strings: DemoStrings) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        HorizontalDivider(Modifier.weight(1f), color = MaterialTheme.colorScheme.outline)
        Text(strings.authOr, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
        HorizontalDivider(Modifier.weight(1f), color = MaterialTheme.colorScheme.outline)
    }
}

@Composable
private fun LoginScreen(
    vm: AuthViewModel, strings: DemoStrings, notice: String?,
    onSignup: () -> Unit, onForgot: () -> Unit, onOtp: (String, Boolean) -> Unit,
    onNoticeShown: () -> Unit,
) {
    val busy by vm.busy.collectAsState()
    val networkDetail by vm.networkDetail.collectAsState()
    val scope = rememberCoroutineScope()
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    var googleError by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(notice) { if (notice != null) { error = null } }
    AuthScaffold(strings, strings.authLoginTitle, busy) {
        androidx.compose.foundation.layout.Box(
            modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp).height(20.dp),
            contentAlignment = Alignment.Center,
        ) {
            if (notice != null) {
                Text(notice, color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.bodyMedium,
                    maxLines = 1, textAlign = TextAlign.Center)
            }
        }
        ShaghlTextField(email, { email = it; error = null }, strings.authEmail, keyboardType = KeyboardType.Email)
        Spacer(Modifier.height(12.dp))
        ShaghlTextField(password, { password = it; error = null }, strings.authPassword, isPassword = true)
        ErrorText(error)
        NetworkDetailLine(error, networkDetail, strings)
        Spacer(Modifier.height(18.dp))
        ShaghlPrimaryButton(
            text = strings.authLogin,
            enabled = !busy,
            modifier = Modifier.fillMaxWidth(),
            onClick = {
                val e = email.trim()
                when {
                    !android.util.Patterns.EMAIL_ADDRESS.matcher(e).matches() -> error = strings.authErrorEmail
                    password.length < 6 -> error = strings.authErrorPassword
                    else -> scope.launch {
                        val r = vm.signIn(e, password)
                        r.exceptionOrNull()?.let { t ->
                            if (t is OtpRequired) onOtp(t.email, t.recovery) else error = authErrorText(t, strings)
                        }
                    }
                }
            },
        )
        Spacer(Modifier.height(10.dp))
        Text(strings.authForgotPassword, color = MaterialTheme.colorScheme.error,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.clickable(onClick = onForgot).padding(6.dp))
        Spacer(Modifier.height(10.dp))
        OrDivider(strings)
        Spacer(Modifier.height(10.dp))
        GoogleButton(vm, strings) { googleError = it }
        ErrorText(googleError)
        Spacer(Modifier.height(18.dp))
        Row(horizontalArrangement = Arrangement.Center, modifier = Modifier.fillMaxWidth()) {
            Text(strings.authNoAccount + " ", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(strings.authSignup, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.clickable(onClick = onSignup))
        }
        ConsentRow(strings)
    }
}

@Composable
private fun SignupScreen(vm: AuthViewModel, strings: DemoStrings, onLogin: () -> Unit, onOtp: (String) -> Unit) {
    val busy by vm.busy.collectAsState()
    val networkDetail by vm.networkDetail.collectAsState()
    val scope = rememberCoroutineScope()
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    var googleError by remember { mutableStateOf<String?>(null) }
    AuthScaffold(strings, strings.authSignupTitle, busy) {
        ShaghlTextField(name, { name = it.take(16) }, strings.authFullName)
        Text(
            strings.authNameMax,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
            textAlign = TextAlign.Start,
        )
        Spacer(Modifier.height(12.dp))
        ShaghlTextField(email, { email = it; error = null }, strings.authEmail, keyboardType = KeyboardType.Email)
        Spacer(Modifier.height(12.dp))
        ShaghlTextField(password, { password = it; error = null }, strings.authPassword, isPassword = true)
        ErrorText(error)
        NetworkDetailLine(error, networkDetail, strings)
        Spacer(Modifier.height(18.dp))
        ShaghlPrimaryButton(
            text = strings.authSignup,
            enabled = !busy,
            modifier = Modifier.fillMaxWidth(),
            onClick = {
                val e = email.trim()
                when {
                    name.isBlank() -> error = strings.authErrorName
                    !android.util.Patterns.EMAIL_ADDRESS.matcher(e).matches() -> error = strings.authErrorEmail
                    password.length < 6 -> error = strings.authErrorPassword
                    else -> scope.launch {
                        val r = vm.signUp(name.trim(), e, password)
                        r.exceptionOrNull()?.let { t ->
                            if (t is OtpRequired) onOtp(t.email) else error = authErrorText(t, strings)
                        }
                    }
                }
            },
        )
        Spacer(Modifier.height(10.dp))
        OrDivider(strings)
        Spacer(Modifier.height(10.dp))
        GoogleButton(vm, strings) { googleError = it }
        ErrorText(googleError)
        Spacer(Modifier.height(18.dp))
        Row(horizontalArrangement = Arrangement.Center, modifier = Modifier.fillMaxWidth()) {
            Text(strings.authHaveAccount + " ", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(strings.authLogin, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.clickable(onClick = onLogin))
        }
        ConsentRow(strings)
    }
}

@Composable
private fun ForgotScreen(vm: AuthViewModel, strings: DemoStrings, onBack: () -> Unit, onOtp: (String) -> Unit) {
    val busy by vm.busy.collectAsState()
    val networkDetail by vm.networkDetail.collectAsState()
    val scope = rememberCoroutineScope()
    var email by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    AuthScaffold(strings, strings.authForgotTitle, busy, onBack = onBack) {
        ShaghlTextField(email, { email = it; error = null }, strings.authEmail, keyboardType = KeyboardType.Email)
        ErrorText(error)
        NetworkDetailLine(error, networkDetail, strings)
        Spacer(Modifier.height(18.dp))
        ShaghlPrimaryButton(
            text = strings.authSendCode,
            enabled = !busy,
            modifier = Modifier.fillMaxWidth(),
            onClick = {
                val e = email.trim()
                if (!android.util.Patterns.EMAIL_ADDRESS.matcher(e).matches()) { error = strings.authErrorEmail; return@ShaghlPrimaryButton }
                scope.launch {
                    val r = vm.requestRecovery(e)
                    r.exceptionOrNull()?.let { t ->
                        if (t is OtpRequired) onOtp(t.email) else error = authErrorText(t, strings)
                    }
                }
            },
        )
        Spacer(Modifier.height(14.dp))
        Text(strings.authLogin, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.clickable(onClick = onBack))
    }
}

@Composable
private fun OtpScreen(
    vm: AuthViewModel, strings: DemoStrings, email: String, recovery: Boolean,
    onBack: () -> Unit,
    onRecoveryVerified: () -> Unit,
) {
    val busy by vm.busy.collectAsState()
    val networkDetail by vm.networkDetail.collectAsState()
    val scope = rememberCoroutineScope()
    var code by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    var resendIn by remember { mutableIntStateOf(60) }
    LaunchedEffect(Unit) {
        while (resendIn > 0) { delay(1000); resendIn-- }
    }
    AuthScaffold(strings, strings.authOtpTitle, busy, onBack = onBack) {
        Text(strings.authOtpSentTo, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
        Text(email, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.fillMaxWidth().padding(top = 4.dp), textAlign = TextAlign.Center)
        Spacer(Modifier.height(18.dp))
        ShaghlTextField(
            value = code,
            onValueChange = { input -> code = input.toWesternDigits().filter { it.isDigit() }.take(6) },
            label = strings.authOtpTitle,
            keyboardType = KeyboardType.NumberPassword,
        )
        ErrorText(error)
        NetworkDetailLine(error, networkDetail, strings)
        Spacer(Modifier.height(18.dp))
        ShaghlPrimaryButton(
            text = strings.authVerify,
            enabled = !busy && code.length == 6,
            modifier = Modifier.fillMaxWidth(),
            onClick = {
                scope.launch {
                    val r = vm.verifyOtp(email, code, recovery)
                    r.exceptionOrNull()?.let { error = authErrorText(it, strings) }
                    if (r.isSuccess && recovery) onRecoveryVerified()
                }
            },
        )
        Spacer(Modifier.height(14.dp))
        Text(
            text = if (resendIn > 0) "${strings.authResendIn} $resendIn" else strings.authResend,
            style = MaterialTheme.typography.bodyMedium,
            color = if (resendIn > 0) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.primary,
            modifier = Modifier.clickable(enabled = resendIn == 0 && !busy) {
                scope.launch {
                    resendIn = 60
                    val r = vm.resendOtp(email, recovery)
                    r.exceptionOrNull()?.let { error = authErrorText(it, strings) }
                }
            }.padding(6.dp),
        )
    }
}

@Composable
private fun NewPasswordScreen(vm: AuthViewModel, strings: DemoStrings, onBack: () -> Unit, onDone: () -> Unit) {
    val busy by vm.busy.collectAsState()
    val networkDetail by vm.networkDetail.collectAsState()
    val scope = rememberCoroutineScope()
    var password by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    AuthScaffold(strings, strings.authNewPassword, busy, onBack = onBack) {
        ShaghlTextField(password, { password = it }, strings.authNewPassword, isPassword = true)
        ErrorText(error)
        NetworkDetailLine(error, networkDetail, strings)
        Spacer(Modifier.height(18.dp))
        ShaghlPrimaryButton(
            text = strings.authUpdatePassword,
            enabled = !busy,
            modifier = Modifier.fillMaxWidth(),
            onClick = {
                if (password.length < 6) { error = strings.authErrorPassword; return@ShaghlPrimaryButton }
                scope.launch {
                    val r = vm.updatePassword(password)
                    if (r.isSuccess) onDone() else error = authErrorText(r.exceptionOrNull()!!, strings)
                }
            },
        )
    }
}
