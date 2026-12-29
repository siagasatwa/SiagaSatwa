package id.siagasatwa.core.data.auth

/** Aturan isian form akun (sama untuk mode lokal dan Firebase). Pesan dalam bahasa Indonesia. */
object AuthValidation {
    private val emailRegex = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
    private val phoneRegex = Regex("^\\+?[0-9 -]{8,18}$")
    private val otpRegex = Regex("^[0-9]{6}$")

    fun normalizeEmail(email: String): String = email.trim().lowercase()

    /**
     * Normalisasi nomor HP Indonesia/internasional ke format E.164 (contoh `0812 3456 7890` -> `+6281234567890`).
     */
    fun normalizePhone(phone: String): String {
        val cleaned = phone.filter { it.isDigit() || it == '+' }
        return when {
            cleaned.startsWith("+") -> cleaned
            cleaned.startsWith("0") -> "+62${cleaned.drop(1)}"
            cleaned.startsWith("62") -> "+$cleaned"
            else -> "+62$cleaned"
        }
    }

    fun name(value: String): String? = when {
        value.isBlank() -> "Nama lengkap wajib diisi."
        value.trim().length < 3 -> "Nama minimal 3 huruf."
        value.length > 60 -> "Nama maksimal 60 karakter."
        else -> null
    }

    fun email(value: String): String? = when {
        value.isBlank() -> "Email wajib diisi."
        !emailRegex.matches(value.trim()) -> "Format email tidak valid."
        else -> null
    }

    fun password(value: String): String? = when {
        value.length < 8 -> "Kata sandi minimal 8 karakter."
        value.none { it.isLetter() } || value.none { it.isDigit() } -> "Gunakan huruf dan angka."
        else -> null
    }

    /** Nomor telepon boleh kosong; bila diisi harus 8–16 digit. */
    fun phone(value: String): String? = when {
        value.isBlank() -> null
        !phoneRegex.matches(value.trim()) -> "Nomor telepon 8–16 digit, contoh 0812 3456 7890."
        else -> null
    }

    /** Nomor telepon wajib diisi untuk login OTP. */
    fun phoneRequired(value: String): String? {
        if (value.isBlank()) return "Nomor HP wajib diisi."
        val digits = value.filter { it.isDigit() }
        return when {
            !phoneRegex.matches(value.trim()) || digits.length < 8 || digits.length > 15 ->
                "Format nomor HP tidak valid. Contoh: 0812 3456 7890."
            else -> null
        }
    }

    /** Kode OTP SMS 6 digit. */
    fun otp(value: String): String? = when {
        value.isBlank() -> "Kode OTP wajib diisi."
        !otpRegex.matches(value.trim()) -> "Masukkan 6 digit kode OTP."
        else -> null
    }
}
