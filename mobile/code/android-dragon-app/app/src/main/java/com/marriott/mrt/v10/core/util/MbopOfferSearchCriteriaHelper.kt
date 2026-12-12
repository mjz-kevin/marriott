package com.marriott.mrt.v10.core.util

import com.marriott.mrt.R
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.v10.core.persistence.models.offer.OfferModel
import com.marriott.mrt.v10.core.repositories.booking.BookingRepository
import com.marriott.mrt.v10.features.booking.common.RateTypeCode.CODE_STANDARD

/**
 * When user is taken to RLM from offers on Hotel Detail page,
 *  Then search criteria will be pre-populated as below:
 *  - Special Rates = <Offer Cluster Code> & lowest regular rate(Reset any other codes user selected before)
 *  - Use Point = Default value (OFF)
 *  - Currency: Last User Selection >> Local Currency
 *  - Dates = User selected dates
 *  - Rooms & Guest = Default values (1 room, 1 guest) unless user selected other values
 *  - Include taxes and fees = Default ‘ON’ (same as standard search)
 *  - Anywhere search is turned off so calendar treats this as a selected property
 */
object MbopOfferSearchCriteriaHelper {

    /**
     * Applies the RLM search criteria for an offer selected on the Hotel Detail page.
     *
     * Stores [offer] on the search area so the calendar treats the offer's property as the
     * selected property (Anywhere search is off), replaces any previously selected rate codes
     * with only the lowest regular rate ([CODE_STANDARD]), and forces include taxes and fees on.
     *
     * @param bookingRepository repository used to update the staged booking/search state.
     * @param offer the offer whose cluster code drives the pre-selected special rate.
     * @param contentResolver resolver used to look up the localized lowest regular rate label.
     * @param shouldSave whether the staging update should also be saved to persisted storage.
     */
    suspend fun applyForHotelDetailsOffer(
        bookingRepository: BookingRepository,
        offer: OfferModel,
        contentResolver: MRTContentResolver,
        shouldSave: Boolean
    ) {
        val lowestRegularRate = contentResolver.getString(R.string.SEARCH_RATE_LOWEST_REGULAR) to CODE_STANDARD
        bookingRepository.updateStaging(shouldSave = shouldSave) {
            copy(
                area = area.copy(offer = offer),
                rateNameCodes = listOf(lowestRegularRate),
                includeTaxesAndFees = true
            )
        }
    }
}
