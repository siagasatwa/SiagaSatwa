package id.siagasatwa.feature.account

import android.app.Activity
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import id.siagasatwa.core.data.auth.AuthRepository
import id.siagasatwa.core.data.auth.AuthResult
import id.siagasatwa.core.data.auth.AuthValidation
import id.siagasatwa.core.data.auth.DefaultAuthRepository
import id.siagasatwa.core.data.auth.PhoneOtpStartResult
import id.siagasatwa.core.model.UserAccount
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AuthFormState(
    val name: String = "",
    val email: String = "",
    val password: String = "",
    val phone: String = "",
    val otpCode: String = "",
    val phoneMode: Boolean = false,
    val verificationId: String? = null,
    val normalizedPhone: String? = null,
    val resendSeconds: Int = 0,
    val nameError: String? = null,
    val emailError: String? = null,
    val passwordError: String? = null,
    val phoneError: String? = null,
    val otpError: String? = null,
    val message: String? = null,
    val busy: Boolean = false,
    val signedIn: UserAccount? = null,
) {
    val otpSent: Boolean get() = verificationId != null
}

/** Login & Register (layar 01A, 01B). Validasi di sini dan di repository (dua lapis). */
@HiltViewModel
class AuthViewModel @Inject constructor(private val auth: AuthRepository) : ViewModel() {
    private val _state = MutableStateFlow(AuthFormState())
    val state: StateFlow<AuthFormState> = _state.asStateFlow()
    private var resendJob: Job? = null

    val googleAvailable: Boolean get() = auth.isFirebase

    fun onName(v: String) = _state.update { it.copy(name = v, nameError = null, message = null) }
    fun onEmail(v: String) = _state.update { it.copy(email = v, emailError = null, message = null) }
    fun onPassword(v: String) = _state.update { it.copy(password = v, passwordError = null, message = null) }
    fun onPhone(v: String) = _state.update {
        it.copy(phone = v.filter { c -> c.isDigit() || c == ' ' || c == '+' || c == '-' }.take(18), phoneError = null, message = null)
    }
    fun onOtpCode(v: String) = _state.update {
        it.copy(otpCode = v.filter { c -> c.isDigit() }.take(6), otpError = null, message = null)
    }
    fun openPhoneMode() = _state.update {
        it.copy(phoneMode = true, emailError = null, passwordError = null, phoneError = null, otpError = null, message = null)
    }
    fun closePhoneMode() {
        resendJob?.cancel()
        _state.update {
            it.copy(
                phoneMode = false,
                verificationId = null,
                normalizedPhone = null,
                otpCode = "",
                resendSeconds = 0,
                phoneError = null,
                otpError = null,
                message = null,
            )
        }
    }
    fun changePhoneNumber() {
        resendJob?.cancel()
        _state.update {
            it.copy(verificationId = null, normalizedPhone = null, otpCode = "", resendSeconds = 0, otpError = null, message = null)
        }
    }
    fun dismissMessage() = _state.update { it.copy(message = null) }
    fun showMessage(text: String) = _state.update { it.copy(message = text, busy = false) }

    fun login() {
        val s = _state.value
        val emailError = AuthValidation.email(s.email)
        val passwordError = if (s.password.isEmpty()) "Kata sandi wajib diisi." else null
        if (emailError != null || passwordError != null) {
            _state.update { it.copy(emailError = emailError, passwordError = passwordError) }
            return
        }
        submit { auth.login(s.email, s.password) }
    }

    fun register() {
        val s = _state.value
        val nameError = AuthValidation.name(s.name)
        val emailError = AuthValidation.email(s.email)
        val passwordError = AuthValidation.password(s.password)
        if (nameError != null || emailError != null || passwordError != null) {
            _state.update { it.copy(nameError = nameError, emailError = emailError, passwordError = passwordError) }
            return
        }
        submit { auth.register(s.name, s.email, s.password) }
    }

    fun onGoogleUnavailable() = showMessage(DefaultAuthRepository.GOOGLE_NEEDS_FIREBASE)

    fun startGoogle() = _state.update { it.copy(busy = true, message = null) }

    fun sendPhoneOtp(activity: Activity?, resend: Boolean = false, requireName: Boolean = false) {
        val s = _state.value
        val nameError = if (requireName) AuthValidation.name(s.name) else null
        val phoneError = AuthValidation.phoneRequired(s.phone)
        if (nameError != null || phoneError != null) {
            _state.update { it.copy(nameError = nameError, phoneError = phoneError) }
            return
        }
        _state.update { it.copy(busy = true, message = null, phoneError = null, otpError = null) }
        viewModelScope.launch {
            when (val r = auth.startPhoneOtp(s.phone, activity, resend)) {
                is PhoneOtpStartResult.CodeSent -> {
                    _state.update {
                        it.copy(
                            busy = false,
                            verificationId = r.verificationId,
                            normalizedPhone = r.normalizedPhone,
                            otpCode = "",
                        )
                    }
                    startResendCountdown()
                }
                is PhoneOtpStartResult.SignedIn -> {
                    resendJob?.cancel()
                    _state.update { it.copy(busy = false, signedIn = r.user, otpCode = "") }
                }
                is PhoneOtpStartResult.Error -> _state.update { it.copy(busy = false, message = r.message) }
            }
        }
    }

    fun verifyPhoneOtp() {
        val s = _state.value
        val vid = s.verificationId ?: return
        val otpError = AuthValidation.otp(s.otpCode)
        if (otpError != null) {
            _state.update { it.copy(otpError = otpError) }
            return
        }
        submit { auth.verifyPhoneOtp(vid, s.otpCode, s.normalizedPhone ?: s.phone, s.name.takeIf { it.isNotBlank() }) }
    }

    private fun startResendCountdown() {
        resendJob?.cancel()
        resendJob = viewModelScope.launch {
            for (sec in 60 downTo 0) {
                _state.update { it.copy(resendSeconds = sec) }
                if (sec > 0) delay(1_000L)
            }
        }
    }

    fun onGoogleToken(result: GoogleTokenResult) {
        when (result) {
            is GoogleTokenResult.Token -> submit { auth.loginWithGoogle(result.idToken) }
            GoogleTokenResult.Cancelled -> _state.update { it.copy(busy = false) }
            is GoogleTokenResult.Failed -> showMessage(result.message)
        }
    }

    private fun submit(block: suspend () -> AuthResult) {
        _state.update { it.copy(busy = true, message = null) }
        viewModelScope.launch {
            when (val r = block()) {
                is AuthResult.Success -> _state.update { it.copy(busy = false, signedIn = r.user, password = "") }
                is AuthResult.Error -> _state.update { it.copy(busy = false, message = r.message) }
            }
        }
    }
}
