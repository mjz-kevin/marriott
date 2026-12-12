package com.marriott.mrt.v10.core.persistence.models.rooms_rates

import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.extensions.isLessThan
import com.marriott.mrt.v10.core.persistence.models.reservation.RatePointsPrice
import com.marriott.mrt.v10.core.persistence.models.reservation.RatePrice
import com.marriott.mrt.v10.core.persistence.models.room_product.RoomAttribute
import com.marriott.mrt.v10.core.persistence.models.room_product.RoomProductModel

/**
 * Data class that contains information about the lowest rates available for a room type.
 *
 * @param roomProducts The list of room products from which we need to parse rate info
 * @param offerCode Offer code associated with these room products
 *
 */
data class RoomTypeLowestRate(
        val roomProducts: List<RoomProductModel>,
        private val offerCode: String?
) {

    /**
     * The lowest base cash price for a cash-only rate.
     */
    var baseCashPriceRate: RatePrice? = null

    /**
     * The lowest full cash price for a cash-only rate.
     */
    var fullCashPriceRate: RatePrice? = null

    /**
     * The grand total for a cash-only rate.
     */
    var grandTotalCashRate: RatePrice? = null

    /**
     * The grand total exclude taxes & fees for a cash-only rate.
     */
    var grandTotalExclTaxCashRate: RatePrice? = null

    /**
     * The lowest base cash price for a cash-only rate.
     */
    var baseCashStandardPriceRate: RatePrice? = null

    /**
     * The lowest full cash price for a cash-only rate.
     */
    var fullCashStandardPriceRate: RatePrice? = null

    /**
     * The grand total for a cash-only standard rate.
     */
    var grandTotalCashStandardRate: RatePrice? = null

    /**
     * The grand total exclude taxes & fees for a cash-only standard rate.
     */
    var grandTotalExclTaxCashStandardRate: RatePrice? = null

    /**
     * The lowest points price for a points-only rate.
     */
    var lowestPoints: RatePointsPrice? = null

    /**
     * The lowest base cash price for a combined (points & cash) rate.
     */
    var lowestCombinedBaseCashPrice: RatePrice? = null

    /**
     * The lowest full cash price for a combined (points & cash) rate.
     */
    var lowestCombinedFullCashPrice: RatePrice? = null

    /**
     * The lowest points price for a combined (points & cash) rate.
     */
    var lowestCombinedPoints: RatePointsPrice? = null

    /**
     * Mandatory fees associated with this lowest rate, if available. This is for 1 night for 1 room.
     */
    var dailyMandatoryFeeRate: RatePrice? = null

    /**
     * Whether or not this room type has the searched offer available.
     */
    var hasOffer: Boolean = false

    /**
     * The lowest base cash price for a cash-only MBop OFFER rate.
     */
    var baseCashOfferPriceRate: RatePrice? = null

    /**
     * The lowest full cash price for a cash-only MBop OFFER rate.
     */
    var fullCashOfferPriceRate: RatePrice? = null

    /**
     * Whether or not this room type is considered a "Representative" room that should be displayed.
     * This is only used for ERS hotels to determine which rooms should be shown on initial load.
     * For ERS hotels, some NON-representative rooms aren't shown on initial load -
     * more details in [shownByDefaultForERSHotel].
     */
    var isRepresentativeRoom: Boolean = false

    /**
     * All room attributes available for this room type
     */
    var roomAttributes: MutableSet<RoomAttribute> = mutableSetOf()

    /**
     * The Room Type Id of the contained roomProducts. All of them should have the same room type.
     */
    var roomTypeId: String? = roomProducts.firstOrNull()?.roomTypeId

    /**
     * The Room description of the contained roomProducts. All of them should have the same room type.
     */
    var roomDescription: String? = roomProducts.firstOrNull()?.roomDescription

    /**
     * Distinguish between Marsha, ERS, and ACRS properties on DTT
     */
    val sourceOfRate: String? = roomProducts.firstOrNull()?.sourceOfRate

    init {
        // update prices
        roomProducts.forEach { roomProduct ->
            // look for available offer
            if (!hasOffer && roomProduct.hasRateCategoryCode(offerCode)) {
                hasOffer = true
            }

            if (roomProduct.isRepresentativeRoom) {
                // if any products are "Representative" then the whole room type is
                isRepresentativeRoom = true
            }

            // update roomTypeId
            if (roomTypeId == null) {
                roomTypeId = roomProduct.roomTypeId
            }

            // hold onto all room attributes
            roomAttributes.addAll(roomProduct.attributes)

            // update rates
            updateCashRate(roomProduct)
            updatePointsRate(roomProduct)
        }
    }

    /**
     * Returns [true] when ALL of the [selectedFilters] are available for this room type.
     * TODO: APP-37790 - use [FilterMatch] enum?
     */
    fun isFullFilterMatch(selectedFilters: List<String>): Boolean =
            roomAttributes.map { it.id }.containsAll(selectedFilters)

    /**
     * Returns [true] if this is an accessible room.
     */
    fun hasAccessibleRooms(): Boolean = roomAttributes.any { it.isAccessible }

    /**
     * Returns [true] if this room has Standard rates available.
     */
    fun hasStandardRates(): Boolean =
            baseCashStandardPriceRate != null || fullCashStandardPriceRate != null

    /**
     * For ERS properties when NO filters are applied, manually pre-filter out
     * any accessible rooms (APP-19809) AND any rooms with specific bathroom attribute
     * that are NOT representative (APP-19810, APP-24101) to reduce the first returned result set.
     */
    fun shownByDefaultForERSHotel(): Boolean =
            roomAttributes.none { it.isAccessible || (it.isBathroomRelated && !isRepresentativeRoom) }

    /**
     * Get the room products of MBop Offer only.
     */
    fun getOfferOnlyRoomProducts(): List<RoomProductModel> {
        return roomProducts.filter { it.hasRateCategoryCode(offerCode) }
    }

    /**
     * Get the room products of NON-MBop Offer.
     */
    fun getNonOfferRoomProducts(): List<RoomProductModel> {
        return roomProducts.filterNot { it.hasRateCategoryCode(offerCode) }
    }

    /**
     * Return Lowest Cash Only Price
     * @param includeTaxesAndFees when TRUE will return # for single room, single night with T&F averaged out
     *          if FALSE will still include mandatory fees
     * @return lowest cash price (taxes and fees included only if includeTaxesAndFees is set to true)
     *          lowest cash price will always include any mandatory fees
     */
    fun getLowestCashOnlyPrice(includeTaxesAndFees: Boolean): Double? =
            if (includeTaxesAndFees) {
                fullCashPriceRate?.originValue
            } else {
                baseCashPriceRate?.originValue.getOrDefault()
            }

    /**
     * Returns the cash grand total associated with this Room type
     *
     * @param highlightStandardRates whether to highlight Standard Rates on Room List
     * @param includeTaxesAndFees whether include taxes and fees
     */
    fun getCashGrandTotal(highlightStandardRates: Boolean, includeTaxesAndFees: Boolean): RatePrice? {
        return when {
            highlightStandardRates && includeTaxesAndFees -> grandTotalCashStandardRate
            highlightStandardRates && !includeTaxesAndFees -> grandTotalExclTaxCashStandardRate
            !highlightStandardRates && includeTaxesAndFees -> grandTotalCashRate
            else -> grandTotalExclTaxCashRate
        }
    }

    /**
     * Updates the lowest cash rate from a provided [RoomProductModel].
     *
     * @param roomProduct The [RoomProductModel] to evaluate for a lower cash price
     */
    private fun updateCashRate(roomProduct: RoomProductModel) {
        roomProduct.productRates.forEach { rateModel ->
            // ignore points rates
            if (rateModel.isPointsRate || rateModel.isCashAndPointsRate) return@forEach

            // update lowest available cash rate
            rateModel.cashRate?.grandTotalRate?.originValue?.let { grandTotal ->
                val currentLowestCashAmount =
                        fullCashPriceRate?.originValue.getOrDefault(Double.MAX_VALUE)
                if (grandTotal.isLessThan(currentLowestCashAmount) == true) {
                    fullCashPriceRate = rateModel.cashRate.grandTotalRate
                    baseCashPriceRate = rateModel.cashRate.avgNightlyRate
                    grandTotalCashRate = rateModel.grandTotalRate
                    grandTotalExclTaxCashRate = rateModel.grandTotalExclTaxRate
                }

                // if we find a mandatory fee, hold onto it
                if (dailyMandatoryFeeRate == null) {
                    dailyMandatoryFeeRate = rateModel.taxesFeesRate.dailyMandatoryFees
                }

                // grab lowest standard rate
                if (roomProduct.isStandardRatesRoom() && grandTotal.isLessThan(
                            fullCashStandardPriceRate?.originValue.getOrDefault(Double.MAX_VALUE)
                    ) == true
                ) {
                    fullCashStandardPriceRate = rateModel.grandTotalRate
                    baseCashStandardPriceRate = rateModel.avgNightlyRate
                    grandTotalCashStandardRate = rateModel.grandTotalRate
                    grandTotalExclTaxCashStandardRate = rateModel.grandTotalExclTaxRate
                }

                // grab lowest offer rate
                if (!offerCode.isNullOrEmpty() && rateModel.rateCategoryCode == offerCode && grandTotal.isLessThan(
                        fullCashOfferPriceRate?.originValue.getOrDefault(Double.MAX_VALUE)
                    ) == true
                ) {
                    fullCashOfferPriceRate = rateModel.grandTotalRate
                    baseCashOfferPriceRate = rateModel.avgNightlyRate
                }
            }
        }
    }

    /**
     * Updates the lowest points OR combined rate from a provided [RoomProductModel].
     *
     * @param roomProduct The [RoomProductModel] to evaluate for a lower points / combined rate
     */
    private fun updatePointsRate(roomProduct: RoomProductModel) {
        roomProduct.productRates.forEach { rateModel ->
            val pointsRate = rateModel.grandTotalPointsRate ?: return@forEach

            // update lowest available points and combined rates
            if (rateModel.isCashAndPointsRate) {
                val currentLowestCombinedRate =
                        lowestCombinedPoints?.points.getOrDefault(Integer.MAX_VALUE)
                if (pointsRate.points.isLessThan(currentLowestCombinedRate) == true) {
                    lowestCombinedPoints = pointsRate
                    lowestCombinedBaseCashPrice = rateModel.mixedRate?.subTotalRate
                    lowestCombinedFullCashPrice = rateModel.mixedRate?.grandTotalRate
                }
            } else if (rateModel.isPointsRate) {
                val currentLowestPoints = lowestPoints?.points.getOrDefault(Integer.MAX_VALUE)
                if (pointsRate.points.isLessThan(currentLowestPoints) == true) {
                    lowestPoints = pointsRate
                }
            }
        }
    }
}
