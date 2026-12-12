package com.marriott.mrt.v10.core.util

/**
 * Utility class for Email.
 */
object EmailUtils {

    /**
     * Below function provides masked email address.
     */
    fun getMaskedEmail(email: String?): String {
        if (email == null) return ""
        val maskedAddressLength = 3
        val pattern = """^([^@]{2})([^@]+)""".toRegex()
        return email.lowercase().replace(pattern) {
            val unmaskedAddress = it.groupValues[1]
            unmaskedAddress + ".".repeat(maskedAddressLength)
        }
    }

}
