package com.marriott.mrt.v10.core.util

import com.marriott.mrt.core.config.AppConfig.SONDER_BASE_URL
import java.util.Locale

object SonderUtils {
    private const val CONTACT_SUPPORT_URL_PATH = "contact-info"
    private const val PROPERTY_CODE_QUERY_PARAM = "property-code"

    /**
     * @param confirmationNumber The trip confirmation number.
     * @param firstName The first name of the user.
     * @param lastName The last name of the user.
     * @param checkInDate yyyy-mm-dd formatted date that represents the start date of the reservation.
     */
    fun createPreArrivalUrl(
            confirmationNumber: String,
            firstName: String,
            lastName: String,
            checkInDate: String
    ): String? {
        val preArrivalUrl = SONDER_BASE_URL + "prearrival"
        val queryMap = mapOf<String, String>(
                "confirmation-number" to confirmationNumber,
                "first-name" to firstName,
                "last-name" to lastName,
                "check-in-date" to checkInDate,
                "locale" to Locale.getDefault().toLanguageTag()
        )

        return URLUtils.getVerificationUrl(preArrivalUrl, queryMap)
    }

    /**
     * Forms the URL for Sonder support which we will open in a web view*
     * @param propertyCode: MARSHA code of the property that we want to get support for
     *
     */
    fun createSonderSupportUrl(propertyCode: String): String? {
        val supportUrl = SONDER_BASE_URL + CONTACT_SUPPORT_URL_PATH
        val queryMap = mapOf(PROPERTY_CODE_QUERY_PARAM to propertyCode)
        return URLUtils.getVerificationUrl(supportUrl, queryMap)
    }
}
