package com.marriott.mrt.v10.features.booking.common

import android.telephony.PhoneNumberUtils

/**
 * Get formatted number returns the phone string formatted by country code. Will return
 * null if either value is null.
 *
 * @param phoneNumber
 * @param countryCode
 * @return a String
 */
fun getFormattedNumber(phoneNumber: String?, countryCode: String?): String? = try {
    PhoneNumberUtils.formatNumber(
            phoneNumber,
            countryCode
    )
} catch (ex: NullPointerException) {
    null
}
