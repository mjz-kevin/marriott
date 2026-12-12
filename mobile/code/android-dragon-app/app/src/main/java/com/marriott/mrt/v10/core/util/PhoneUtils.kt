package com.marriott.mrt.v10.core.util

import android.telephony.PhoneNumberUtils
import androidx.fragment.app.Fragment
import com.marriott.mrt.R
import com.marriott.mrt.core.extensions.isNumeric
import com.marriott.mrt.core.util.IntegerConstants
import com.marriott.mrt.v10.ui.common.snackbar.MRTSnackbar
import java.util.Locale

object PhoneUtils {

    private const val CN_LENGTH_OF_PHONE_NUMBER = 11
    private const val CN_LENGTH_OF_PHONE_NUMBER_WITH_PREFIX = 13
    private const val CN_LENGTH_OF_PHONE_NUMBER_WITH_ZERO_PREFIX = 14
    private const val CN_PHONE_MASKING_PATTERN_FIRST = "(•••)"
    private const val CN_PHONE_MASKING_PATTERN_SECOND = "-••••-"
    const val REGION_CODE_OF_CHINA = "+86"
    private const val REGION_CODE_OF_CHINA_PURE_NUM = "86"
    private const val REGION_CODE_OF_CHINA_PURE_NUM_WITH_ZERO = "086"

    /**
     * Launch the dialer intent only if the device supports it. Prevents crashing
     * on tablets that do not support the DIAL intent.
     *
     * @param phoneNumber - the phone number to be prefilled in the dialer
     */
    fun Fragment.safeNavigateToDialer(phoneNumber: String) {
        DeviceUtils.Intents.openDialer(context, phoneNumber) {
            MRTSnackbar.makeAlertAutoDismiss(
                view = requireView(),
                message = getString(R.string.PHONE_APP_NOT_FOUND)
            ).show()
        }?.let {
            startActivity(it)
        }
    }

    fun formatPhoneNumber(phoneNumber: String?): String? {
        // Attempt to format the phone number
        return phoneNumber?.let {
            // Attempt to get the country code for formatting in v21+ (defaults to US)
            var countryCode = Locale.getDefault().country
            if (countryCode.isEmpty()) {
                countryCode = Locale.US.country
            }

            // Format the phone number
            checkPhoneFormat(it, countryCode)
        }
    }

    private fun checkPhoneFormat(input: String, countryCode: String): String {
        if (input.isBlank()) {
            return ""
        }

        return when (input.substring(0, 1)) {
            "+" -> PhoneNumberUtils.formatNumber(input, countryCode)
                    ?: ""

            "(" -> PhoneNumberUtils.formatNumber(
                    String.format(
                            "+%s",
                            input.replace("[()\\s-]+".toRegex(), "")
                    ),
                    countryCode
            ) ?: ""

            else -> ""
        }
    }

    /***
     * @return mask chinese phone
     * eg: input 8612344447890 output (•••)123-••••-7890
     */
    fun cnMaskPhoneNumberWithPrefix(phone: String): String {
        if (phone.length != CN_LENGTH_OF_PHONE_NUMBER_WITH_PREFIX) {
            return phone
        }
        val firstThreeDigits = phone.substring(
                IntegerConstants.INDEX_TWO,
                IntegerConstants.INDEX_FIVE
        )
        val lastFourDigits = phone.substring(
                phone.length - IntegerConstants.INDEX_FOUR,
                phone.length - IntegerConstants.INDEX_ZERO
        )
        return StringBuilder().apply {
            append(CN_PHONE_MASKING_PATTERN_FIRST)
            append(firstThreeDigits)
            append(CN_PHONE_MASKING_PATTERN_SECOND)
            append(lastFourDigits)
        }.toString()
    }

    /**
     * Extension function to reformat phone number with extension
     * Phone number can contain extension sometimes so we need to update phone number with comma & extension number for a direct dial
     * eg - "+91 20 66411111; ext= 64" -> "+91 20 66411111,64"
     * or "+91 020 9545572295; ext= NA" -> "+91 020 9545572295"
     */
    fun String?.reformatPhoneNumberWithExtension() = this?.replace("; ext= NA", "")
            ?.replace("; ext= ", ",")

    /**
     * If the length of number is 11 or more than 11, return true
     */
    fun String.isChinesePhoneNumber() = isNumeric() && length >= CN_LENGTH_OF_PHONE_NUMBER

    /**
     * Format the phone number to Chinese phone number
     *  ex. "180123......" -> "86180123......"
     *  ex. "0180123......" -> "86180123......"
     */
    fun String.formatChinesePhoneNumber(): String {
        val startIndex = length - CN_LENGTH_OF_PHONE_NUMBER
        return if (startIndex < 0) this else "86${substring(startIndex, length)}"
    }

    /**
     * Format the phone number to Chinese phone number when it contains -, +86, 086
     *  ex. "+86180123......" -> "180123......"
     *  ex. "086180123......" -> "180123......"
     *  ex. "0861-80123......" -> "180123......"
     */
    fun String.formatCNPhoneNumberWithCountryCodeAndHyphen(): String {
        return this
            .filter { it.isDigit() }
            .let { digits ->
                when {
                    digits.length == CN_LENGTH_OF_PHONE_NUMBER_WITH_PREFIX && digits.startsWith(
                        REGION_CODE_OF_CHINA_PURE_NUM
                    ) -> digits.substringAfter(REGION_CODE_OF_CHINA_PURE_NUM)

                    digits.length == CN_LENGTH_OF_PHONE_NUMBER_WITH_ZERO_PREFIX && digits.startsWith
                    (REGION_CODE_OF_CHINA_PURE_NUM_WITH_ZERO) -> digits.substringAfter(
                        REGION_CODE_OF_CHINA_PURE_NUM_WITH_ZERO
                    )

                    else -> digits
                }
            }
    }
}
