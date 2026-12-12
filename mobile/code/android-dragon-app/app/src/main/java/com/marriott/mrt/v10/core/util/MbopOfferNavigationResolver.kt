package com.marriott.mrt.v10.core.util

import com.marriott.mrt.v10.core.persistence.models.search.SearchModel

/**
 * Resolves the navigation destination after MBOP offer search criteria have been applied.
 * Mirrors the branching logic in [com.marriott.mrt.v10.features.booking.sub_features.offer_details.view_model.OfferDetailsViewModel.onSearchButtonClicked].
 */
object MbopOfferNavigationResolver {

    sealed class Destination {
        data object RoomList : Destination()
        data object FlexCalendar : Destination()
        data class OfferCalendar(val showOfferNudge: Boolean) : Destination()
        data object OfferDetails : Destination()
    }

    fun resolve(search: SearchModel): Destination = when {
        !search.hasDatesSelected() -> Destination.OfferDetails
        search.areDatesValidForOffer() == true -> Destination.RoomList
        search.flexibleDate -> Destination.FlexCalendar
        else -> Destination.OfferCalendar(showOfferNudge = true)
    }
}
