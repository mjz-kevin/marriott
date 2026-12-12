package com.marriott.mrt.v10.core.persistence.models.booking

import com.marriott.mrt.core.extensions.orNull
import com.marriott.mrt.v10.core.persistence.models.room_product.RoomProductModel
import com.marriott.mrt.v10.core.persistence.models.rooms_rates.RoomTypeLowestRate

/**
 * Model used to gather room and rate data as the user navigates along the booking path.
 *
 * @param productId Set ONLY in a modify flow, used to represent the productId of the existing reservation.
 *                  Used in the Modify Payment shortcut flow (skips ReviewRes), to reference the
 *                  product ID of the reservation whose payment card is being edited, for the Carts API.
 *                  TO READ the currently selected product ID for Booking flow use getRateProductId().
 * @param selectedRoom used to display the different rate choices for the selected room type
 * @param selectedRate the rate chosen (maps directly to 1 product)
 * @param highlightStandardRates When TRUE will feature the Standard cash rate only on Room List
 *                  AND will show the Standard rates section higher on Rate List
 * @param uxlMigrationStatusHeader this is the migration status for the property for DTT & ACRS TODO Remove with APP-38529
 */
data class RoomRateModel(
        private val productId: String? = null,
        val selectedRoom: RoomTypeLowestRate? = null, // when user chooses a card on RoomList
        val selectedRate: RoomProductModel? = null, // user chooses a rate type on RateList
        val highlightStandardRates: Boolean = false,
        val uxlMigrationStatusHeader: String? = null,
        val correlationId: String? = null
) {

    /**
     * Use this to read the value of [productId].
     * @return the product ID of the room + rate combo the user has chosen
     *         OR fallsback to the from the first [RateProduct] within the [RoomProductModel].
     *         Falls back to the product ID set in Modify Booking flow.
     */
    fun getRateProductId(): String? = selectedRate?.productRates?.firstOrNull()?.id?.orNull()
            ?: productId

    /**
     * @return original total cost of reservation before any FNAs are applied
     */
    fun getGrandTotalPoints(): Int? =
            selectedRate?.productRates?.firstOrNull()?.grandTotalPointsRate?.points

    /**
     * Reset the room rate model to default values
     */
    fun resetRoomRateModel() = copy(
            productId = null,
            selectedRoom = null,
            selectedRate = null,
            highlightStandardRates = false,
            uxlMigrationStatusHeader = null,
            correlationId = null
    )
}
