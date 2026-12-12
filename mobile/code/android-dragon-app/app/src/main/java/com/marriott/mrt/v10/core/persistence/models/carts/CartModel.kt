package com.marriott.mrt.v10.core.persistence.models.carts

import com.marriott.mrt.core.extensions.zeroOrNegativeToNull
import com.marriott.mrt.v10.core.persistence.models.booking.PaymentInfoModel
import com.marriott.mrt.v10.core.persistence.models.reservation.NonRoomProduct
import com.marriott.mrt.v10.core.persistence.models.reservation.RatePointsPrice
import com.marriott.mrt.v10.core.persistence.models.reservation.RatePrice
import com.marriott.mrt.v10.core.persistence.models.reservation.RoomAddOn

/**
 * Model used for GetCartByID request.
 *
 * @property id - id of cart
 * @property lineItemGroupId - id of the cart group of items (dtt: cartLineItemGroupId = itemGroups[0].id)
 *      (dtt - will only have 1 group)
 * @property lineItemIds - id of each individual cart line item (ex: each separate room in the cart)
 *      (dtt - cartLineItemId = itemGroups[0].items[i].id)
 * @property fees - fees associated with the cart
 * @property totalTaxesAndFees - Taxes and Fees rate
 * @property totalPointsCostWithCertsRate - cost of entire reservation if all eligible certs were applied
 * @property grandTotalPointsRate - total of everything combined, in points
 * @property grandTotalRate - total of everything combined
 * @property subTotalRate - total of room prices in cash without any taxes and fees. Null if points only rate is selected
 * @property defaultCharge - default charge to display as a fee to the user
 * @property defaultServiceCharge - service charge to display as a fee to the user
 * @property additionalContent - list of additional fee info that is not required, such as on site parking and valet.
 * @property eligibleFNAs - list of eligible Free Night Awards (FNAs) the user may apply to the reservation
 * @property nightlyRates - list of rates one for each night to be shown in the summary of charges. This is for DTT Only otherwise an empty list
 * @property roomAddons - list of room addons to indicate guaranteed preferences which is applied to the reservation
 * @property nonRoomProducts - list of non room products such as crib, roll-away bed, pet
 * @property paymentInfo - Payment information associated with the product in the cart. This is for DTT Only otherwise will be null
 */
data class CartModel(
        val id: String,
        val lineItemGroupId: String,
        val lineItemIds: List<String>,
        val fees: List<RatePrice>,
        val totalTaxesAndFees: RatePrice?,
        val totalPointsCostWithCertsRate: RatePointsPrice?,
        val grandTotalPointsRate: RatePointsPrice?,
        val grandTotalRate: RatePrice?,
        val subTotalRate: RatePrice?,
        @Deprecated("Remove when eAPI is retired APP-41395")
        val defaultCharge: RatePrice?,
        @Deprecated("Remove when eAPI is retired APP-41395")
        val defaultServiceCharge: RatePrice?,
        //TODO APP-43336 either update this or deprecate it if DTT wont return
        val additionalContent: List<String>,
        val eligibleFNAs: List<FreeNightAwardModel>,
        val nightlyRates: List<NightlyRateModel>,
        val roomAddons: Map<String, List<RoomAddOn>>,
        val nonRoomProducts: Map<String, List<NonRoomProduct>>,
        val paymentInfo: PaymentInfoModel?,
        val numOfItems: Int? = null // Used for DTT only; always null for BAU
)

/**
 * Represents a rate for a Single Night
 *      If Cash rate [cashRate] will be non null and [pointsRate] and [mixedRates] will be null
 *      If Points rate [pointsRate] will be non null and [cashRate] and [mixedRates] will be null
 *      If Mixed Cash and Points rate [mixedRates] will be non null and [pointsRate] and [cashRate] will be null
 */
data class NightlyRateModel(
        val date: String,
        val cashRate: RatePrice?,
        val pointsRate: NightlyPointsRateModel?,
        val mixedRate: NightlyMixedRateModel?
)

/**
 * Represents Point Rate for a Single Night
 *
 * @property points the number of points for the night
 * @property pointsSaved the number of points saved usually a PointSaver rate
 * @property freeNightPoints the number of points saved because of a Free Night (not FNA)
 * @property isFreeNightAward true if FNA is used for this night
 * @property isFreeNight true if this night is a free night currently the 5th night for redemption rate
 * @property isPointSaver true if this is a PointSaver rate
 * @property fnaTopOff is the difference between the nightly rate and the FNA which the user is still required to use points
 */
data class NightlyPointsRateModel(
        private val points: Int?,
        val pointsSaved: Int?,
        private val freeNightPoints: Int?,
        val isFreeNightAward: Boolean?,
        val isFreeNight: Boolean?,
        val isPointSaver: Boolean?,
        val fnaTopOff: Int?,
) {
        /**
         * If `points` is not null use `points` otherwise use `freeNightPoints` if not null.
         * `freeNightPoints` will be not null when its a Free Night (NOT FNA)
         */
        val originalPoints = points?.zeroOrNegativeToNull() ?: freeNightPoints?.zeroOrNegativeToNull()
}

/**
 * Represents Mixed Rate for a Single Night
 *
 * @property cashRate the cash portion of the nightly rate
 * @property points the number of points for the night
 * @property pointsSaved how many points saved usually for PointSaver rate
 */
data class NightlyMixedRateModel(
        val cashRate: RatePrice?,
        val points: Int?,
        val pointsSaved: Int?
)

/**
 * Count the number of free 5th nights
 */
fun List<NightlyRateModel>.numberOfFreeNights() = this.count { nightlyRate ->
    nightlyRate.pointsRate?.isFreeNight == true
}
