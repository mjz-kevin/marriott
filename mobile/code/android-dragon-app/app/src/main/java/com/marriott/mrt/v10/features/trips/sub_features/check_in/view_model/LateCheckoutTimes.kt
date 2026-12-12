package com.marriott.mrt.v10.features.trips.sub_features.check_in.view_model

import androidx.annotation.StringRes
import com.marriott.mrt.R
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.v10.core.util.date.MRTDateResolver

/**
 * The available options for late checkout during check-in.
 */
enum class LateCheckoutTimes(
        @StringRes val stringRes: Int,
        @StringRes val stringRes24F: Int,
        val apiConstValue: String
) {

    LATE_CHECKOUT_TIME_11_AM(R.string.LATE_CHECKOUT_TIME_11_AM, R.string.LATE_CHECKOUT_TIME_11_AM_24F, "11:00:00"),
    LATE_CHECKOUT_TIME_12_PM(R.string.LATE_CHECKOUT_TIME_12_PM, R.string.LATE_CHECKOUT_TIME_12_PM_24F, "12:00:00"),
    LATE_CHECKOUT_TIME_1_PM(R.string.LATE_CHECKOUT_TIME_1_PM, R.string.LATE_CHECKOUT_TIME_1_PM_24F, "13:00:00"),
    LATE_CHECKOUT_TIME_2_PM(R.string.LATE_CHECKOUT_TIME_2_PM, R.string.LATE_CHECKOUT_TIME_2_PM_24F, "14:00:00"),
    LATE_CHECKOUT_TIME_3_PM(R.string.LATE_CHECKOUT_TIME_3_PM, R.string.LATE_CHECKOUT_TIME_3_PM_24F, "15:00:00"),
    LATE_CHECKOUT_TIME_4_PM(R.string.LATE_CHECKOUT_TIME_4_PM, R.string.LATE_CHECKOUT_TIME_4_PM_24F, "16:00:00");

    /**
     * Returns the string converted value for the time in each local.
     * (e.g 12:00 AM, 午後 4:00)
     */
    fun getLabel(
            contentResolver: MRTContentResolver,
            dateResolver: MRTDateResolver
    ) = if (dateResolver.isDeviceSettings24Hours()) {
        contentResolver.getString(stringRes24F)
    } else {
        contentResolver.getString(stringRes)
    }

    /**
     * Gets the API value, which is returned in 24h mode.
     */
    fun getApiValue(): String = apiConstValue

    companion object {
        /**
         * Returns the late checkout time whose [LateCheckoutTimes.label] matches the provided [label].
         */
        fun fromLabel(
                label: String?,
                contentResolver: MRTContentResolver,
                dateResolver: MRTDateResolver
        ): LateCheckoutTimes = values().find { lateCheckoutTime ->
            lateCheckoutTime.getLabel(contentResolver, dateResolver) == label
        } ?: LATE_CHECKOUT_TIME_11_AM

        /**
         * Returns the late checkout time whose [LateCheckoutTimes.getApiValue] matches the provided [apiConstValue].
         *
         * @param apiValue the late checkout time returned by the api, e.g. 11:00:00
         */
        fun fromApiValue(apiValue: String?): LateCheckoutTimes = values().find { lateCheckoutTime ->
            lateCheckoutTime.getApiValue() == apiValue
        } ?: LATE_CHECKOUT_TIME_11_AM
    }
}
