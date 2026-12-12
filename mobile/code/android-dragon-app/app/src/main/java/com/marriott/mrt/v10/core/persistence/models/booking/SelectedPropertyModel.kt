package com.marriott.mrt.v10.core.persistence.models.booking

import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.v10.core.persistence.models.lowest_available_rate.LARItem
import com.marriott.mrt.v10.core.persistence.models.reservation.RatePrice

/**
 * Used as a temporary property name for deep links. Is replaced once property info loads.
 */
const val TEMP_PROP_NAME = "Marriott"

/**
 * Crucial information about the property the user has selected during the booking flow.
 * @param displayRate numeric cash amount from LAR, used to shortcut on other screens
 * @param displayCurrency 3-digit cash currency code that corresponds to [displayRate] ex. "USD"
 */
data class SelectedPropertyModel(
        val propertyCode: String,
        val propertyName: String,
        val brandCode: String? = null,
        val displayRate: Int? = null,
        val displayCurrency: String? = null,
        val ribbonType: String? = null,
        val goToFlexCalendar: Boolean = false, // property has search permutation, go to flex dates
        val goToDialer: Boolean = false, // property has search permutation, call to book
        val larModel: PropertyLARModel? = null
) {

    /**
     * A "slimmed" down version of [LARItem]. Holds lowest available rate (LAR) data
     * for the specific selected property within the booking flow.
     * Used to determine rate availability logic and the various search results permutations.
     */
    data class PropertyLARModel(
            val points: Int?,
            val openDate: String?,
            val bookable: Boolean,
            val isRatesUnavailable: Boolean?,
            val isSpecialRate: Boolean?,
            val maxNumberInRooms: Int?,
            val maxOccupancyMessage: String?,
            val isMaxHotel: Boolean = false,
            val hasNoRates: Boolean,
            val allAvailableFullPriceRates: List<RatePrice>?,
            val didLarFail: Boolean
    ) {

        /**
         * Returns true if this rate is unavailable.
         * Special rate, sold out, and no future opening date.
         */
        fun isRateUnavailable(): Boolean = (isSoldOut() && isSpecialRate()) || openDate.isNullOrBlank()

        /**
         * No rate status code is available.
         */
        fun isSoldOut(): Boolean = this.isRatesUnavailable.getOrDefault(true) && this.bookable

        /**
         * Returns true if this property has its max occupancy exceeded and should display that messaging.
         * https://confluence.marriott.com/pages/viewpage.action?pageId=350005372
         */
        fun isMaxOccupancyExceeded() = !maxOccupancyMessage.isNullOrEmpty()

        /**
         * Returns true if the user selected a special rate for search.
         */
        fun isSpecialRate(): Boolean = this.isSpecialRate.getOrDefault(false)
    }
}
