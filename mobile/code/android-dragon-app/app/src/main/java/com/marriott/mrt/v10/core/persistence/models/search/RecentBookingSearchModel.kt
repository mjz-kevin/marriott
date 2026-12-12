package com.marriott.mrt.v10.core.persistence.models.search

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.marriott.mrt.v10.core.persistence.models.BaseModel
import com.marriott.mrt.v10.core.persistence.models.filter.CurrencyType
import com.marriott.mrt.v10.core.persistence.models.offer.OfferModel
import com.marriott.mrt.v10.core.repositories.booking.BookingModelBuilder
import com.marriott.mrt.v10.core.repositories.booking.BookingRepository.Companion.syncPetsToggleAndFilter
import java.util.UUID

/**
 * Model used to save the Recent Booking Searches.
 *
 * https://confluence.marriott.com/pages/viewpage.action?spaceKey=DBU4&title=Recent+Searches+Enhancement
 */
@Entity
data class RecentBookingSearchModel(
        @PrimaryKey val id: String,
        var location: LocationModel,
        var startDate: Long? = null,
        var endDate: Long? = null,
        var flexibleDate: Boolean = false,
        var travelerDetails: TravelerDetailsModel = TravelerDetailsModel(),
        var rateNameCodes: List<(Pair<String, String>)> = mutableListOf(),
        var currency: CurrencyType? = null,
        val customerId: String? = null
) : BaseModel(currentModelVersion = 1) {

    /**
     * Helper val function to read number of rooms from [RecentBookingSearchModel.travelerDetails]
     * @return numberOfRooms in [RecentBookingSearchModel.travelerDetails]
     */
    val numberOfRooms get() = travelerDetails.numberOfRooms

    /**
     * Helper val function to read number of guests from [RecentBookingSearchModel.travelerDetails]
     * @return numberOfGuests in [RecentBookingSearchModel.travelerDetails]
     */
    val numberOfGuests get() = travelerDetails.numberOfGuests

    /**
     * Helper val function to read childAges list from [RecentBookingSearchModel.travelerDetails]
     * @return childAges in [RecentBookingSearchModel.travelerDetails]
     */
    val childAges get() = travelerDetails.childAges

    /**
     * Helper val function to read searching with pets boolean from [RecentBookingSearchModel.travelerDetails]
     * @return withPets in [RecentBookingSearchModel.travelerDetails]
     */
    val withPets get() = travelerDetails.isSearchingWithPets

    /**
     * Converts this [RecentBookingSearchModel] into a [SearchModel].
     *
     * @param existing A fresh SearchModel initialized by the [BookingModelBuilder].
     *                 Keeps the default BookingModel logic in the same spot.
     * @param existingOffer - offer from previous search model if available
     */
    fun toBookingSearchModel(
            existing: SearchModel,
            existingOffer: OfferModel?
    ): SearchModel {
        // Offers are NOT saved as part of Recent Booking Search entries.
        // Current MBOP flow removes ALL rate codes by default when user searches for an offer.
        // This handling restores the user's default rate codes
        // so that the user cannot land on Search Results with NO rate codes saved,
        // which would happen if they were previously searching for ONLY an offer.
        val rateNameCodes = if (this.rateNameCodes.isEmpty() && existingOffer == null) {
            existing.rateNameCodes
        } else {
            rateNameCodes
        }

        val restoredSearch = existing.copy(
                recentSearchId = id,
                startDate = startDate,
                endDate = endDate,
                flexibleDate = flexibleDate,
                travelerDetails = travelerDetails,
                rateNameCodes = rateNameCodes,
                currencyCode = currency,
                area = existing.area.copy(
                        offer = existingOffer,
                        location = location
                )
        )

        // need to set pet flag after so it's not overwritten by filters - reuse the sync logic in booking repo
        return restoredSearch.copy(
                travelerDetails = restoredSearch.travelerDetails.copy(isSearchingWithPets = withPets)
        ).syncPetsToggleAndFilter(existing)
    }
}

/**
 * Extension function to convert from [SearchModel] to [RecentBookingSearchModel].
 * Requires that location is NOT null, and only returns for NON-current location or NON-map
 * or NON-category searches.
 */
fun SearchModel.toRecentBookingSearchModel(customerId: String?, shouldSaveRateNames: Boolean = true) = area.location?.let {
    if (!it.isCurrentLocation && it.shouldSaveToRecentSearches) {
        RecentBookingSearchModel(
                id = recentSearchId ?: UUID.randomUUID().toString(),
                location = it,
                startDate = startDate,
                endDate = endDate,
                flexibleDate = flexibleDate,
                travelerDetails = travelerDetails,
                rateNameCodes = if (shouldSaveRateNames) rateNameCodes else mutableListOf(),
                currency = currencyCode,
                customerId = customerId
        )
    } else {
        null
    }
}
