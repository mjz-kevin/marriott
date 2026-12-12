package com.marriott.mrt.v10.core.persistence.models.booking

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.marriott.mrt.core.extensions.allEqual
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.v10.core.persistence.models.BaseModel
import com.marriott.mrt.v10.core.persistence.models.search.SearchModel
import com.marriott.mrt.v10.core.util.DTTUtils

/**
 * Model used to gather booking data as the user navigates along the booking path. This can be
 * pre-populated as part of a deep link into the booking path as well.
 *
 * @param search [SearchModel] contains data related to search (location, dates, rate codes)
 * @param staging [SearchModel] contains staged data relating to the user's search
 * @param roomRate [RoomRateModel] contains data related to room (room type, rates etc)
 * @param reservation [ReservationModel] contains data related to reservation (payment, cart, trip insurance)
 */
@Entity
data class BookingModel(
        @PrimaryKey val bookingPrimaryKey: String = "BookingPrimaryKey",
        val search: SearchModel = SearchModel(),
        val staging: SearchModel = search,
        val roomRate: RoomRateModel = RoomRateModel(),
        val reservation: ReservationModel = ReservationModel()
) : BaseModel(currentModelVersion = 4) {

    val propertyCode: String? get() = search.area.property?.propertyCode

    // Boolean to determine if a hotel is ACRS or not
    val isACRS: Boolean get() = roomRate.uxlMigrationStatusHeader?.let {
        DTTUtils.isPropertyACRS(it)
    }.getOrDefault()

    /**
     * @returns true if all room preference selections are the same
     */
    fun isPreferenceAllRooms(): Boolean {
        if (reservation.housekeeping?.selections.orEmpty().distinct().size > 1) {
            // if user has different housekeeping selections for their multi-room booking
            return false
        }
        val ordSelectionSizeList = mutableListOf<Int>()
        val numberOfRooms = search.numberOfRooms
        for (i in 1..numberOfRooms) {
            ordSelectionSizeList.add(reservation.roomAddOns.filter { it.ordinal == "$i" }.size)
        }
        return reservation.roomAddOns.distinctBy { it.ordinal }.size == numberOfRooms &&
                reservation.roomAddOns.distinctBy { it.id }.size == reservation.roomAddOns.filter { it.ordinal == "1" }.size &&
                ordSelectionSizeList.allEqual()
    }

    /**
     * @return true if the user is searching with points rates AND has selected a points room to book
     */
    fun isBookingWithPoints(): Boolean = search.isSearchingWithPoints() && roomRate.selectedRate?.isPointsRoom == true

    /**
     * @return true if the user is searching with points rates AND has selected a cash & points room to book
     */
    fun isBookingWithCashAndPoints(): Boolean = search.isSearchingWithPoints() && roomRate.selectedRate?.productRates?.firstOrNull()?.isCashAndPointsRate == true

    /**
     * @return true if the user is searching with points rates AND has selected a Redemption(Points) with Points Upgrade room to book
     */
    fun isBookingRedemptionWithPointsUpgrade(): Boolean = search.isSearchingWithPoints() && roomRate.selectedRate?.productRates?.firstOrNull()?.isPointsUpgradeRate == true

    /**
     * @return true if the user is searching for more than one room for their booking
     */
    fun isMultiRoom(): Boolean = search.isMultiRoom()
}
