package com.marriott.mrt.v10.core.persistence.models.upsell

import com.marriott.mrt.core.extensions.zeroOrNegativeToNull
import com.marriott.mrt.v10.core.persistence.models.reservation.RatePrice
import com.marriott.mrt.v10.core.persistence.models.reservation.RateSegment
import com.marriott.mrt.v10.core.persistence.models.room_product.CashRate
import com.marriott.mrt.v10.core.persistence.models.room_product.RateProduct
import com.marriott.mrt.v10.core.persistence.models.room_product.RateTypeEnum
import com.marriott.mrt.v10.core.persistence.models.room_product.RoomProductModel
import com.marriott.mrt.v10.core.persistence.models.room_product.TaxesFeesRate
import com.marriott.mrt.v10.features.booking.common.RateTypeCode.CODE_STANDARD

/**
 * Model for room upgrade data
 *
 * UXL mappings:
 * @param rate averageNightlyRatePerUnit - The average nightly cost for the upgraded room.
 *                                 Used to calculate the difference in price, then
 *                                 displayed as the "Room Upgrade price" on the card UI. (ex. +$100)
 * @param originalRate - the cost of the original reservation (in the rateMode requested)
 *                          currently this is "average-nightly-rate-per-unit"
 * @param grandTotalRate grandTotal - the TOTAL cost of the entire reservation (including T&T)
 * @param totalTaxesFeesRate totalTaxesPerQuantity - the cost of ALL taxes & fees
 * @param subTotalRate subTotalPerQuantity - the TOTAL base cost of the reservation EXCLUDING ALL T&F
 * @param actualRoomsAvailable - only available for ERS properties
 * @param numberAvailable - only available for ERS properties, defaulted to 0 when null
 */
data class RoomUpgradeModel(
        val imageURL: String, // TODO: APP-22358 - imageURL should be nullable
        val description: String,
        val rate: RatePrice,
        val originalRate: RatePrice,
        val roomType: String,
        val roomTypeName: String,
        val productId: String,
        val propertyCode: String,
        val propertyName: String,
        val rateName: String,
        val grandTotalRate: RatePrice,
        val totalTaxesFeesRate: RatePrice,
        val subTotalRate: RatePrice,
        val isMembersOnly: Boolean,
        val freeCancellationUntil: String?,
        val isERS: Boolean,
        val actualRoomsAvailable: Int?,
        val numberAvailable: Int,
        val rateDifference: Double? = (rate.originValue - originalRate.originValue).zeroOrNegativeToNull()
)

/**
 * Converts this [RoomUpgradeModel] to a [RoomProductModel] using [segments] from Product Details.
 * Note that [RoomProductModel] constructed in this way are NOT tested / verified to be safe for use
 * outside of the scope of directly navigating to ReviewRes.
 */
fun RoomUpgradeModel.getRoomProductModel(
        segments: List<RateSegment>,
        startDate: String,
        endDate: String
): RoomProductModel =
        RoomProductModel(
                roomTypeId = roomType,
                name = roomTypeName,
                description = description,
                productRates = listOf(getRateProduct(segments)),
                attributes = emptyList(), // TODO: not supported by UXL yet, add them back after DPO ticket MVP+
                isERSReservation = isERS,
                isRepresentativeRoom = false, // TODO: APP-23386 - need to add support for representativeRoom to UXL query
                actualRoomsAvailable = actualRoomsAvailable,
                numberAvailable = numberAvailable,
                startDate = startDate,
                endDate = endDate,
                // TODO: APP-43646 - The following are used only on Room List DTT
                primaryAttributeMetadata = null,
                sourceOfRate = null,
                inventoryTypeNames = emptyMap()
        )

/**
 * Builds a [RateProduct] instance based on this instance of [RoomUpgradeModel]
 * AND [segments] which are returned from Product Details response.
 */
fun RoomUpgradeModel.getRateProduct(segments: List<RateSegment>): RateProduct =
        RateProduct(
                id = this.productId,
                rateName = this.rateName,
                rateDescription = "", // TODO: not supported by UXL yet, add them back after DPO ticket MVP+
                rateType = RateTypeEnum.CASH_ONLY,
                cashRate = CashRate(
                        avgNightlyRate = rate,
                        grandTotalRate = grandTotalRate
                ),
                pointsRate = null, // Points NOT supported for Room Upgrade at this time
                mixedRate = null, // Points NOT supported for Room Upgrade at this time
                taxesFeesRate = TaxesFeesRate(
                        totalTaxesFees = totalTaxesFeesRate,
                        dailyMandatoryFees = null // TODO: APP-22523 - does this matter for Room Upgrade? confirm MVP+
                ),
                rateSegments = segments,
                isMembersOnly = isMembersOnly,
                freeCancellationUntil = freeCancellationUntil,
                ratePlanCode = null, //TODO Fill in with APP-43646
                ratePlanType = null, //TODO Fill in with APP-43646
                rateCategoryCode = CODE_STANDARD, // Only standard is supported currently
                qualifiedRateRestriction = null
        )

/**
 * Converts a [RoomUpgradeModel] into a map of key-value pairs that are tracked in Embrace.
 */
fun RoomUpgradeModel.getEmbracePropertiesMap(
        confirmationNumber: String
): HashMap<String, Any> =
        hashMapOf<String, Any>().apply {
            this["confirmationNumber"] = confirmationNumber
            this["productId"] = productId
            this["isERS"] = if (isERS) "isERS" else "nonERS"
        }
