package com.marriott.mrt.v10.features.trips.sub_features.check_in_legacy.adapter

import com.marriott.components.generic_adapter.GenericItem
import com.marriott.mrt.R

/**
 * An adapter item that displays a property image and basic reservation details.
 *
 * @property reservationNumber the reservation number (ie. Trip ID).
 * @property propertyName the name of the property.
 * @property propertyImage the image URL for the property.
 * @property guestName the name of the guest.
 * @property stayDateAndNights the stay date and number of nights, e.g. "October 25-27, 2 Nights".
 * @property numberOfRoomsAndGuests the number of rooms booked and total guests, e.g. "1 Room, 1 Guest".
 * @property roomDescription the description of room, e.g. "Guest room, 1 King".
 */
// TODO: See if we need to support different languages for content descriptions.
@Deprecated("Remove when MRTCheckInRefreshFeature feature flag is removed.")
data class CheckInHeaderItem(
        val reservationNumber: String,
        val propertyName: String,
        val propertyImage: String?,
        val guestName: String,
        val stayDateAndNights: String,
        val numberOfRoomsAndGuests: String,
        val roomDescription: String
) : GenericItem() {

    val subtitleResId = R.string.STAY_CHECK_IN_SUBTITLE

    override fun getLayoutId(): Int = R.layout.nomad_item_check_in_header_old_10
}
