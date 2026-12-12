package com.marriott.mrt.v10.features.loyalty.account_hub.earn_summary.utils

import com.marriott.mrt.v10.core.persistence.models.config.EarnSummaryEncLimitedBrand
import com.marriott.mrt.v10.core.persistence.models.user.AccountActivityDetails
import com.marriott.mrt.v10.core.util.DateUtils.calculateNumberOfNights
import java.util.Date

object EarnSummaryUtils {
    /**
     * Returns the number of elite night credits earned between the [startDate] and [endDate].
     *
     * The given [brandCode] can earn limited credits if the given [brandCode] is an item inside [limitedBrands].
     * Brands that earn limited credits do not gain any credit if their stay is one night or less.
     * Brands that earn limited credits earn the amount floored closest to negative infinity.
     *
     * @param startDate the start date
     * @param endDate the end date
     * @param brandCode the brand code
     * @param limitedBrands a list of brands that earn limited credits
     *
     * @return the number of elite night credits.
     */
    fun getNumberOfEliteNightCredits(
            startDate: Date,
            endDate: Date,
            brandCode: String,
            limitedBrands: List<EarnSummaryEncLimitedBrand>
    ): Int {
        val limitedBrand = limitedBrands.firstOrNull {
            it.brandCode == brandCode
        }

        return if (limitedBrand != null) {
            startDate.calculateNumberOfNights(endDate) / limitedBrand.divisor
        } else {
            startDate.calculateNumberOfNights(endDate)
        }
    }

    /**
     * This function returns the earnSummaryInfo to identify each trip uniquely
     * @param pastTrip account activity details of past trip
     *
     * @return the earn summary info in the string form propertyId:startDateMillis:PostDateMillis
     */

    fun getEarnSummaryInfo(pastTrip: AccountActivityDetails?) =
            pastTrip?.let {
                "${pastTrip.propertyId}:${pastTrip.startDate.time}:${pastTrip.postDate.time}"
            }.orEmpty()

}
