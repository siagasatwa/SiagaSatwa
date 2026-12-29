package id.siagasatwa.feature.account

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBackIos
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import id.siagasatwa.core.model.UserAccount
import id.siagasatwa.core.ui.component.Animal
import id.siagasatwa.core.ui.component.AnimalIllustration
import id.siagasatwa.core.ui.component.GoogleButton
import id.siagasatwa.core.ui.component.HeaderTint
import id.siagasatwa.core.ui.component.InfoBox
import id.siagasatwa.core.ui.component.LabeledField
import id.siagasatwa.core.ui.component.OrDivider
import id.siagasatwa.core.ui.component.PhoneButton
import id.siagasatwa.core.ui.component.SolidPillButton
import id.siagasatwa.core.ui.theme.ForestGreen
import id.siagasatwa.core.ui.theme.Ink
import id.siagasatwa.core.ui.theme.InkMuted
import id.siagasatwa.core.ui.theme.PinkDeep
import id.siagasatwa.core.ui.theme.SiagaTheme
import kotlinx.coroutines.launch

/** 01A — Login ke akunmu. */
@Composable
fun LoginScreen(
    onBack: () -> Unit,
    onRegister: () -> Unit,
    onSignedIn: (UserAccount) -> Unit,
    viewModel: AuthViewModel = hiltViewModel(),
) {
    val s by viewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(s.signedIn) { s.signedIn?.let(onSignedIn) }
    val focus = LocalFocusManager.current
    val google = rememberGoogleLauncher(viewModel)
    AuthLayout(
        animal = Animal.HORNBILL,
        kicker = "SELAMAT DATANG KEMBALI",
        title = "Login ke akunmu",
        subtitle = "Pantau laporanmu dan bantu lindungi\nwarga serta satwa di sekitarmu.",
        onBack = onBack,
    ) {
        if (s.phoneMode) {
            PhoneOtpForm(
                state = s,
                showName = false,
                actionLabel = "Verifikasi & Masuk",
                viewModel = viewModel,
                onSwitchToEmail = viewModel::closePhoneMode,
            )
            SwitchLink("Belum punya akun?", "Register", onRegister)
        } else {
            LabeledField(
                "Email", s.email, viewModel::onEmail, "nama@email.com",
                keyboardType = KeyboardType.Email, error = s.emailError, testTag = "login_email",
            )
            LabeledField(
                "Kata sandi", s.password, viewModel::onPassword, "Masukkan kata sandi",
                password = true, imeAction = ImeAction.Done, onIme = { focus.clearFocus(); viewModel.login() },
                error = s.passwordError, testTag = "login_password",
            )
            Message(s.message)
            SolidPillButton("Login", onClick = { focus.clearFocus(); viewModel.login() }, loading = s.busy, modifier = Modifier.padding(top = 10.dp))
            OrDivider()
            PhoneButton("Login dengan Nomor HP", onClick = viewModel::openPhoneMode, enabled = !s.busy)
            GoogleButton("Login dengan Google", onClick = google, enabled = !s.busy)
            SwitchLink("Belum punya akun?", "Register", onRegister)
        }
    }
}

/** 01B — Buat akun baru. */
@Composable
fun RegisterScreen(
    onBack: () -> Unit,
    onLogin: () -> Unit,
    onSignedIn: (UserAccount) -> Unit,
    viewModel: AuthViewModel = hiltViewModel(),
) {
    val s by viewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(s.signedIn) { s.signedIn?.let(onSignedIn) }
    val focus = LocalFocusManager.current
    val google = rememberGoogleLauncher(viewModel)
    AuthLayout(
        animal = Animal.TIGER,
        kicker = "GABUNG JAGA SATWA",
        title = "Buat akun baru",
        subtitle = "Satu akun untuk melapor dan memantau\npenanganan satwa di sekitarmu.",
        onBack = onBack,
    ) {
        if (s.phoneMode) {
            PhoneOtpForm(
                state = s,
                showName = true,
                actionLabel = "Verifikasi & Daftar",
                viewModel = viewModel,
                onSwitchToEmail = viewModel::closePhoneMode,
            )
            SwitchLink("Sudah punya akun?", "Login", onLogin)
        } else {
            LabeledField("Nama lengkap", s.name, viewModel::onName, "Masukkan nama lengkap", error = s.nameError, testTag = "register_name")
            LabeledField(
                "Email", s.email, viewModel::onEmail, "nama@email.com",
                keyboardType = KeyboardType.Email, error = s.emailError, testTag = "register_email",
            )
            LabeledField(
                "Kata sandi", s.password, viewModel::onPassword, "Buat kata sandi",
                password = true, imeAction = ImeAction.Done, onIme = { focus.clearFocus(); viewModel.register() },
                error = s.passwordError, helper = "Minimal 8 karakter, gunakan huruf dan angka.", testTag = "register_password",
            )
            Message(s.message)
            SolidPillButton("Register", onClick = { focus.clearFocus(); viewModel.register() }, loading = s.busy, modifier = Modifier.padding(top = 4.dp))
            OrDivider()
            PhoneButton("Register dengan Nomor HP", onClick = viewModel::openPhoneMode, enabled = !s.busy)
            GoogleButton("Register dengan Google", onClick = google, enabled = !s.busy)
            SwitchLink("Sudah punya akun?", "Login", onLogin)
        }
    }
}

@Composable
private fun PhoneOtpForm(
    state: AuthFormState,
    showName: Boolean,
    actionLabel: String,
    viewModel: AuthViewModel,
    onSwitchToEmail: () -> Unit,
) {
    val focus = LocalFocusManager.current
    val activity = LocalContext.current.findActivity()
    if (!state.otpSent) {
        if (showName) {
            LabeledField("Nama lengkap", state.name, viewModel::onName, "Masukkan nama lengkap", error = state.nameError, testTag = "phone_name")
        }
        LabeledField(
            "Nomor HP", state.phone, viewModel::onPhone, "0812 3456 7890",
            keyboardType = KeyboardType.Phone,
            imeAction = ImeAction.Done,
            onIme = { focus.clearFocus(); viewModel.sendPhoneOtp(activity, requireName = showName) },
            error = state.phoneError,
            helper = "Kami akan mengirim kode OTP 6 digit lewat SMS.",
            testTag = "login_phone",
        )
        Message(state.message)
        SolidPillButton(
            "Kirim Kode OTP",
            onClick = { focus.clearFocus(); viewModel.sendPhoneOtp(activity, requireName = showName) },
            loading = state.busy,
            modifier = Modifier.padding(top = 6.dp),
        )
    } else {
        InfoBox("Kode OTP telah dikirim lewat SMS ke ${state.normalizedPhone ?: state.phone}.")
        LabeledField(
            "Kode OTP", state.otpCode, viewModel::onOtpCode, "Masukkan 6 digit kode",
            keyboardType = KeyboardType.Number,
            imeAction = ImeAction.Done,
            onIme = { focus.clearFocus(); viewModel.verifyPhoneOtp() },
            error = state.otpError,
            testTag = "login_otp",
        )
        Message(state.message)
        SolidPillButton(
            actionLabel,
            onClick = { focus.clearFocus(); viewModel.verifyPhoneOtp() },
            loading = state.busy,
            modifier = Modifier.padding(top = 6.dp),
        )
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                "Ganti nomor HP",
                style = MaterialTheme.typography.labelMedium,
                color = InkMuted,
                modifier = Modifier.clickable(enabled = !state.busy, role = Role.Button, onClick = viewModel::changePhoneNumber).padding(vertical = 8.dp),
            )
            val canResend = state.resendSeconds == 0 && !state.busy
            Text(
                if (state.resendSeconds > 0) "Kirim ulang (${state.resendSeconds} dtk)" else "Kirim ulang OTP",
                style = MaterialTheme.typography.labelMedium,
                color = if (canResend) PinkDeep else InkMuted,
                modifier = Modifier.clickable(enabled = canResend, role = Role.Button) {
                    viewModel.sendPhoneOtp(activity, resend = true, requireName = showName)
                }.padding(vertical = 8.dp),
            )
        }
    }
    OrDivider()
    SwitchLink("Ingin memakai email?", "Kembali ke email", onSwitchToEmail)
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

@Composable
private fun rememberGoogleLauncher(viewModel: AuthViewModel): () -> Unit {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    return {
        if (!viewModel.googleAvailable) {
            viewModel.onGoogleUnavailable()
        } else {
            viewModel.startGoogle()
            scope.launch { viewModel.onGoogleToken(GoogleSignIn.requestIdToken(context)) }
        }
    }
}

@Composable
private fun AuthLayout(
    animal: Animal,
    kicker: String,
    title: String,
    subtitle: String,
    onBack: () -> Unit,
    form: @Composable () -> Unit,
) {
    Column(
        Modifier.fillMaxSize().background(androidx.compose.ui.graphics.Color.White).verticalScroll(rememberScrollState())
            .imePadding().navigationBarsPadding(),
    ) {
        Box(Modifier.fillMaxWidth().background(HeaderTint).statusBarsPadding()) {
            IconButton(onClick = onBack, modifier = Modifier.padding(start = 12.dp, top = 16.dp).size(48.dp)) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBackIos, contentDescription = "Kembali", tint = Ink, modifier = Modifier.size(20.dp))
            }
            AnimalIllustration(animal, Modifier.align(Alignment.TopEnd).padding(top = 66.dp, end = 21.dp).size(114.dp, 95.dp))
            Column(Modifier.padding(start = 22.dp, end = 22.dp, top = 76.dp, bottom = 20.dp)) {
                Text("SiagaSatwa", style = MaterialTheme.typography.displaySmall, fontSize = 32.sp, lineHeight = 36.sp, color = ForestGreen)
                Spacer(Modifier.height(24.dp))
                Text(kicker, style = MaterialTheme.typography.labelSmall, color = PinkDeep)
                Text(title, style = MaterialTheme.typography.headlineMedium, fontSize = 28.sp, lineHeight = 36.sp, color = Ink)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, fontSize = 13.sp, lineHeight = 20.sp, color = InkMuted, modifier = Modifier.padding(top = 8.dp))
            }
        }
        Column(
            Modifier.fillMaxWidth().padding(horizontal = 22.dp, vertical = 8.dp).padding(top = 0.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Spacer(Modifier.height(0.dp))
            form()
        }
    }
}

@Composable
internal fun Message(text: String?) {
    if (text == null) return
    Text(
        text,
        style = MaterialTheme.typography.bodySmall,
        color = SiagaTheme.status.daruratText,
        modifier = Modifier.fillMaxWidth().background(SiagaTheme.status.daruratTint, RoundedCornerShape(14.dp))
            .padding(12.dp).semantics { liveRegion = LiveRegionMode.Polite },
    )
}

@Composable
private fun SwitchLink(prefix: String, action: String, onClick: () -> Unit) {
    Text(
        buildAnnotatedString {
            append("$prefix  ")
            withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append(action) }
        },
        style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp, fontWeight = FontWeight.Medium),
        color = PinkDeep,
        textAlign = TextAlign.Center,
        modifier = Modifier.fillMaxWidth().clickable(role = Role.Button, onClick = onClick).padding(vertical = 12.dp),
    )
}
