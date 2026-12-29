package id.siagasatwa.core.data

import id.siagasatwa.core.data.auth.AuthValidation
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class AuthValidationTest {
    @Test
    fun normalizePhoneConvertsIndonesianFormats() {
        assertEquals("+6281234567890", AuthValidation.normalizePhone("0812 3456 7890"))
        assertEquals("+6281234567890", AuthValidation.normalizePhone("0812-3456-7890"))
        assertEquals("+6281234567890", AuthValidation.normalizePhone("6281234567890"))
        assertEquals("+6281234567890", AuthValidation.normalizePhone("+62 812 3456 7890"))
        assertEquals("+6281234567890", AuthValidation.normalizePhone("81234567890"))
    }

    @Test
    fun phoneRequiredRejectsInvalidValues() {
        assertNotNull(AuthValidation.phoneRequired(""))
        assertNotNull(AuthValidation.phoneRequired("12345"))
        assertNotNull(AuthValidation.phoneRequired("0812abcd5678"))
        assertNull(AuthValidation.phoneRequired("0812 3456 7890"))
        assertNull(AuthValidation.phoneRequired("+62 812-3456-7890"))
    }

    @Test
    fun otpRequiresSixDigits() {
        assertNotNull(AuthValidation.otp(""))
        assertNotNull(AuthValidation.otp("12345"))
        assertNotNull(AuthValidation.otp("1234567"))
        assertNotNull(AuthValidation.otp("12ab56"))
        assertNull(AuthValidation.otp("123456"))
    }
}
