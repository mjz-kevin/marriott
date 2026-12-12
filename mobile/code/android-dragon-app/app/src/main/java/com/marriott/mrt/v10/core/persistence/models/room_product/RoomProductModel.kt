package com.marriott.mrt.v10.core.persistence.models.room_product

import android.os.Parcelable
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.AndroidHotelRoom
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.AndroidHotelRoomAttribute
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.AndroidHotelRoomBasicInformation
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.AndroidHotelRoomRate
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.AndroidProductSearchByPropertyConnection
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CommerceProductRateSource
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.extensions.getOrFalse
import com.marriott.mrt.core.network.services.trips.response.basic_information.ProductsBasicInformation
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.v10.core.networking.graphql_services.extensions.booking.getCategoryCodeFromAttribute
import com.marriott.mrt.v10.core.persistence.models.reservation.RatePointsPrice
import com.marriott.mrt.v10.core.persistence.models.reservation.RatePrice
import com.marriott.mrt.v10.core.persistence.models.reservation.RateSegment
import com.marriott.mrt.v10.core.persistence.models.reservation.getAverageNightlyRate
import com.marriott.mrt.v10.core.persistence.models.reservation.getRatePointsPrice
import com.marriott.mrt.v10.core.persistence.models.reservation.toDailyRatePrice
import com.marriott.mrt.v10.core.persistence.models.reservation.toRatePrice
import com.marriott.mrt.v10.core.persistence.models.reservation.toTotalRatePrice
import com.marriott.mrt.v10.core.persistence.models.room_product.RateProduct.Companion.HOTEL_ROOM_RATE_MODES_CASH
import com.marriott.mrt.v10.core.persistence.models.room_product.RateProduct.Companion.HOTEL_ROOM_RATE_MODES_CASH_AND_POINTS
import com.marriott.mrt.v10.core.persistence.models.room_product.RateProduct.Companion.HOTEL_ROOM_RATE_MODES_POINTS
import com.marriott.mrt.v10.core.persistence.models.room_product.RateProduct.Companion.HOTEL_ROOM_RATE_MODES_POINTS_PLUS_CASH_UPGRADE
import com.marriott.mrt.v10.core.util.LengthUtils
import com.marriott.mrt.v10.features.booking.common.RateTypeCode
import com.marriott.mrt.v10.features.booking.common.RateTypeCode.mapDTTRatesToRLM
import kotlinx.parcelize.Parcelize

const val POINTS_WITH_UPGRADE_RATE_CODE = "32.RPT" // redeem points for upgrade and room
const val POINTS_REDEMPTION_RATE_CODE = "29.RPT" // no upgrade just redeem room with points
const val POINTS_AND_CASH_UPGRADE_RATE_CODE =
        "33.RPT" // redeem room with points but pay upgrade with cash
const val POINTS_AND_CASH_RATE_CODE = "31.RPT" // room booked with a combination of points and cash

const val SOURCE_OF_RATE_ACRS = "ACRS"

/**
 * Room block under a specific category with all the various rates it has to offer.
 *
 * From products.basic-information:
 * @param roomTypeId - the ID for this room type (ex. "genr", "jste", "RM1B0009", etc.)
 * @param name - the room name (ex. "Junior Suite", "Standard Double")
 * @param description - the room description (ex. "Guest Room, 1 King")
 * @param inventoryTypeNames - the map of inventoryTypeNames by type
 * @param actualRoomsAvailable - this data only exists for ERS properties
 * @param isERSReservation - TRUE if this is an ERS reservation
 * @param isRepresentativeRoom - only relevant for ERS properties
 *                  indicates which rooms to prioritize for initial display on new RLM
 *
 * From products.rates + products.rate-details + products.total-pricing:
 * @param productRates - holds pricing data related to this product
 *
 * From products.attributes:
 * @param attributes - contains any Keyword Filters that the room name matches (in English)
 *          AND any detailed Room Attribute data for ERS/ACRS properties
 *
 * From products.availability-attributes:
 * @param numberAvailable - this data only exists for ERS properties BUT is defaulted back to 0 when missing
 * @param sourceOfRate - to distinguish between Marsha, ERS, and ACRS properties on DTT
 * @param startDate = used in hash generation to ensure uniqueness
 * @param endDate = used in hash generation to ensure uniqueness
 */
data class RoomProductModel(
        val roomTypeId: String,
        private val name: String?,
        val description: String?,
        private val inventoryTypeNames: Map<String, String>,
        val actualRoomsAvailable: Int?,
        val isERSReservation: Boolean,
        val isRepresentativeRoom: Boolean,
        val productRates: List<RateProduct>,
        val attributes: List<RoomAttribute>,
        val numberAvailable: Int,
        val primaryAttributeMetadata: PrimaryAttributeMetadata?,
        val sourceOfRate: String?,
        val startDate: String,
        val endDate: String,
) {
    companion object {
        private const val MESSAGE_MAX_ROOMS_LEFT_LIMIT = 3
    }

    /**
     * Determines if this room is available to book with Points.
     */
    val isPointsRoom: Boolean get() = productRates.any { it.isPointsRoom }

    /**
     * Utility to return back a combo of description and name for room info display.
     */
    val roomDescription: String get() = if (description.isNullOrBlank()) name.orEmpty() else "$name, $description"

    /**
     * Interim solution since rateCategoryCode removed
     */
    val rateCategoryCode: String? get() = productRates.first().rateCategoryCode

    /**
     * Interim solution since rateCategoryCode removed
     */
    fun hasRateCategoryCode(rateCode: String?) = !rateCode.isNullOrEmpty() &&
        productRates.any { it.rateCategoryCode == rateCode }

    /**
     * Determines if this room is available under Standard rates.
     */
    fun isStandardRatesRoom() = productRates.any { it.isStandardRatesRoom() }

    /**
     * Determines if this room is available under Prepay rates.
     */
    fun isPrepayRoom() = productRates.any { it.isPrepayRoom() }

    /**
     * Used to display limited room availability message on RLM and Reservation Confirmation Analytics
     */
    fun getLimitedRoomCount() = actualRoomsAvailable?.takeIf { it <= MESSAGE_MAX_ROOMS_LEFT_LIMIT }
}

/**
 * Holds room size information in both square feet and square meter
 */
data class RoomSizeModel(
    val squareFeet: Int?,
    val squareMeter: Int?
) {

    /**
     * Returns the room size in square meters, unless US locale -- then returns in square feet.
     */
    fun getRoomSize(contentResolver: MRTContentResolver): String? {
        val sqft = squareFeet?.let { ft ->
            contentResolver.getString(R.string.SHOPPABLE_ATTRIBUTES_SQUARE_FOOTAGE, ft)
        }
        val sqm = squareMeter?.let { m ->
            contentResolver.getString(R.string.SHOPPABLE_ATTRIBUTES_SQUARE_METERS, m)
        }
        return if (LengthUtils.showRoomSizeInImperial()) { // fallback logic JUST IN CASE one is missing
            sqft ?: sqm
        } else {
            sqm ?: sqft
        }
    }
}

/**
 * Holds information for all of the primary attributes of this room product
 */
data class PrimaryAttributeMetadata(
    val roomOccupancy: Int?,
    val roomSize: RoomSizeModel?,
    val roomBedType: String?,
)

/**
 * Converts from [HotelRoomBasicInformation] to a [RoomProductModel].
 */
fun AndroidHotelRoomBasicInformation.toRoomProductModel(
        productRates: List<RateProduct>,
        roomAttributes: List<RoomAttribute>,
        primaryAttributeMetadata: PrimaryAttributeMetadata?
) = RoomProductModel(
        roomTypeId = type.orEmpty(),
        name = name,
        description = description,
        inventoryTypeNames = inventoryTypeNames.createInventoryTypeNames(),
        productRates = productRates,
        attributes = roomAttributes,
        isERSReservation = sourceOfRate == CommerceProductRateSource.DSP,
        isRepresentativeRoom = isRepresentativeRoom.getOrFalse(),
        actualRoomsAvailable = actualRoomsAvailable,
        //Setting default to 1 as this is only available for ERS
        numberAvailable = actualRoomsAvailable.getOrDefault(1),
        primaryAttributeMetadata = primaryAttributeMetadata,
        sourceOfRate = sourceOfRate?.toString(),
        startDate = startDate.toString(),
        endDate = endDate.toString()
)

private fun List<AndroidHotelRoomBasicInformation.InventoryTypeName?>.createInventoryTypeNames(): Map<String, String> =
    flatMap { inventoryTypeName ->
        inventoryTypeName?.channelDescriptions?.mapNotNull { channelDescription ->
            channelDescription.type?.let { type ->
                channelDescription.text?.firstOrNull()?.let { text ->
                    type to text
                }
            }
        } ?: emptyList()
    }.toMap()

/**
 * Contain information about a specific rate offered for booking.
 *
 * @param rateDescription From eAPI (RoomRateBuilder): products.rates[0].rateDescription
 *                              ex. "prepay in full, non-refundable if cancelled more than
 *                                   1 day after booking, no changes, see Rate details"
 * @param rateType From eAPI (RoomRateBuilder): rateAmounts[0].rateMode.code
 *                      ex. "average-nightly-rate-per-unit"
 *                 Pulls from the FIRST item in the rateAmounts list, even though there are multiple.
 *                 Currently used to determine if a rate is cash+points.
 * @param freeCancellationUntil datestring representing the last day the user can cancel
 *                              the reservation for this rate ex. "2024-02-26T00:00:00Z"
 */
data class RateProduct(
        val id: String,
        val rateName: String,
        val rateDescription: String,
        val rateType: RateTypeEnum,
        val rateCategoryCode: String?,
        val cashRate: CashRate?,
        val pointsRate: PointsRate?,
        val mixedRate: MixedRate?,
        val taxesFeesRate: TaxesFeesRate,
        @Deprecated("Remove when eAPI is retired APP-41395")
        val rateSegments: List<RateSegment>,
        val isMembersOnly: Boolean,
        val freeCancellationUntil: String?,
        val ratePlanCode: String?,
        val ratePlanType: String?,
        val qualifiedRateRestriction: QualifiedRateRestriction?,
) {
    companion object {
        const val HOTEL_ROOM_RATE_MODES_CASH = "HotelRoomRateModesCash"
        const val HOTEL_ROOM_RATE_MODES_POINTS = "HotelRoomRateModesPoints"
        const val HOTEL_ROOM_RATE_MODES_CASH_AND_POINTS = "HotelRoomRateModesCashAndPoints"
        const val HOTEL_ROOM_RATE_MODES_POINTS_PLUS_CASH_UPGRADE =
                "HotelRoomRateModesPointsPlusCashUpgrade"
    }

    /**
     * Determines if this room is available to book with Points.
     */
    val isPointsRoom: Boolean = RateTypeCode.ALL_REDEMPTION_RATES.contains(
        rateCategoryCode
    )

    /**
     * The Rate Plan Type Code used to determine Cash / Points / Mixed used to support DTT and BAU
     */
    val ratePlanTypeCode: String? = ratePlanType ?: rateSegments.firstOrNull()?.planTypeCode

    /**
     * @return if this rate is using Cash And Points.
     */
    val isCashAndPointsRate: Boolean
        get() = (rateType == RateTypeEnum.MIXED_CASH_AND_POINTS || rateType == RateTypeEnum.POINTS_WITH_CASH_UPGRADE) &&
            ratePlanTypeCode.let {
                    it == POINTS_AND_CASH_RATE_CODE || it == POINTS_AND_CASH_UPGRADE_RATE_CODE
                }

    /**
     * @return if this rate is a Redemption with points upgrade rate.
     */
    val isPointsUpgradeRate: Boolean
        get() = ratePlanTypeCode == POINTS_WITH_UPGRADE_RATE_CODE

    /**
     * @return if this rate is using Points.
     */
    val isPointsRate: Boolean get() = rateType == RateTypeEnum.POINTS_ONLY

    /**
     * Returns grandTotalRate from cashRate or mixedRate.
     */
    val grandTotalRate: RatePrice? get() = cashRate?.grandTotalRate ?: mixedRate?.grandTotalRate

    /**
     * Returns grand total exclude taxes & fees rate from cashRate.
     */
    val grandTotalExclTaxRate: RatePrice? get() = cashRate?.grandTotalExclTaxRate

    /**
     * Returns grandTotalPointsRate from pointsRate or mixedRate.
     */
    val grandTotalPointsRate: RatePointsPrice?
        get() = pointsRate?.grandTotalPointsRate ?: mixedRate?.grandTotalPointsRate

    /**
     * Returns nightlyPointsRate from pointsRate or mixedRate.
     */
    val nightlyPointsRate: RatePointsPrice?
        get() = pointsRate?.nightlyPointsRate ?: mixedRate?.nightlyPointsRate

    /**
     * Returns avgNightlyRate from cashRate or mixedRate.
     */
    val avgNightlyRate: RatePrice?
        get() = cashRate?.avgNightlyRate ?: mixedRate?.avgNightlyRate

    /**
     * Returns total count of fifth free night from pointsRate or mixedRate.
     */
    @Deprecated("Remove when eAPI is retired APP-41395 Use CartModel instead")
    val numberFreeNights: Int? get() = rateSegments.count { it.isFreeNight == true }

    /**
     * Determines if this rate has a valid Mandatory Fees.
     */
    val hasMandatoryFee: Boolean
        get() = taxesFeesRate.dailyMandatoryFees != null && (taxesFeesRate.dailyMandatoryFees.localValue > 0.0 || taxesFeesRate.dailyMandatoryFees.originValue > 0.0)

    /**
     * Determines whether Rate Products are identical based on
     * average nightly rate, rate name, and rate description
     * regardless if the rate products ids are unique.
     */
    override fun hashCode(): Int {
        return avgNightlyRate?.originValue.getOrDefault()
                .hashCode() + rateName.hashCode() + rateDescription.hashCode()
    }

    /**
     * Determines if this room is available under Standard rates.
     */
    fun isStandardRatesRoom() = RateTypeCode.CODE_STANDARD == rateCategoryCode

    /**
     * Determines if this room is available under Prepay rates.
     */
    fun isPrepayRoom() = rateCategoryCode == RateTypeCode.CODE_PREPAY
}

/**
 * This enum class is responsible to differentiate the Rate Types for [RateProduct]
 */
enum class RateTypeEnum {
    CASH_ONLY,
    POINTS_ONLY,
    MIXED_CASH_AND_POINTS,
    POINTS_WITH_CASH_UPGRADE
}

/**
 * Data class use to store cash rate info for [RateProduct]
 */
data class CashRate(
    val avgNightlyRate: RatePrice?,
    val grandTotalRate: RatePrice?,
    val grandTotalExclTaxRate: RatePrice? = null
)

/**
 * Data class use to store points rate info for [RateProduct]
 */
data class PointsRate(
        val nightlyPointsRate: RatePointsPrice?,
        val grandTotalPointsRate: RatePointsPrice?,
)

/**
 * Data class use to store cash and points rate info for [RateProduct]
 */
data class MixedRate(
        val avgNightlyRate: RatePrice?,
        val subTotalRate: RatePrice?,
        val nightlyPointsRate: RatePointsPrice?,
        val grandTotalRate: RatePrice?,
        val grandTotalPointsRate: RatePointsPrice?
)

/**
 * Data class use to store taxes and fee rate info for [RateProduct]
 * @param totalTaxesFees total taxes for all nights and all rooms
 * @param dailyMandatoryFees mandatory fees for 1 night for 1 room
 */
data class TaxesFeesRate(
        val totalTaxesFees: RatePrice?,
        val dailyMandatoryFees: RatePrice?,
)

/**
 * Build the [RateProduct] object based on the provided Product ID.
 * This builds a Rate Object by combining data from basic information, rates, rate details and total pricing.
 */
@Suppress("LongMethod")
fun List<AndroidProductSearchByPropertyConnection.Edge?>.buildRateByProductId(
    productId: String,
    numberOfRooms: Int
): RateProduct? {
    val hotelRoom = firstOrNull { it?.node?.id == productId }?.node?.androidHotelRoom
    val basicInfo = hotelRoom?.basicInformation?.androidHotelRoomBasicInformation
    //TODO APP-38535 determine what to do if null from DTT
    val rateName = hotelRoom?.rates?.androidHotelRoomRate?.name.getOrDefault()
    //TODO APP-38535 determine what to do if null from DTT
    val rateDescription = hotelRoom?.rates?.androidHotelRoomRate?.description.getOrDefault()
    val avgNightlyRate = hotelRoom?.rates?.androidHotelRoomRate?.rateModes?.getAverageNightlyRate()
    val nightlyPointsRate = hotelRoom?.rates?.androidHotelRoomRate?.rateModes?.getRatePointsPrice()
    val rateType = hotelRoom?.rates?.androidHotelRoomRate?.rateModes?.getRateType()
    if (basicInfo == null || rateType == null || (avgNightlyRate == null && nightlyPointsRate == null)) {
        return null
    }
    var cashRate: CashRate? = null
    var pointsRate: PointsRate? = null
    var mixedRate: MixedRate? = null
    when (rateType) {
        RateTypeEnum.CASH_ONLY -> {
            cashRate = CashRate(
                avgNightlyRate = avgNightlyRate,
                grandTotalRate = hotelRoom.totalPricing?.hotelRoomTotalPricing?.rateModes?.grandTotal
                    ?.androidRateAmountCash?.amount?.androidDttMonetaryAmount?.toRatePrice(),
                grandTotalExclTaxRate = hotelRoom
                    .totalPricing?.hotelRoomTotalPricing?.rateModes?.subtotalPlusMandatoryFeesPerQuantity
                    ?.androidRateAmountCash?.amount?.androidDttMonetaryAmount?.toTotalRatePrice(numberOfRooms)
            )
        }

        RateTypeEnum.POINTS_ONLY -> {
            pointsRate = PointsRate(
                    nightlyPointsRate = nightlyPointsRate,
                    grandTotalPointsRate = hotelRoom.totalPricing?.hotelRoomTotalPricing?.rateModes?.pointsPerQuantity?.androidRateAmountPoints?.getRatePointsPrice()
            )
        }

        RateTypeEnum.MIXED_CASH_AND_POINTS, RateTypeEnum.POINTS_WITH_CASH_UPGRADE -> {
            mixedRate = createMixedRate(
                    avgNightlyRate = avgNightlyRate,
                    hotelRoom = hotelRoom,
                    nightlyPointsRate = nightlyPointsRate,
            )
        }
    }

    return RateProduct(
            id = productId,
            rateName = rateName,
            rateDescription = rateDescription,
            rateType = rateType,
            cashRate = cashRate,
            pointsRate = pointsRate,
            mixedRate = mixedRate,
            taxesFeesRate = TaxesFeesRate(
                    totalTaxesFees = hotelRoom.totalPricing?.hotelRoomTotalPricing?.rateModes?.totalTaxesPerQuantity?.androidRateAmountCash?.amount?.androidDttMonetaryAmount?.toRatePrice(),
                    dailyMandatoryFees = hotelRoom.totalPricing?.hotelRoomTotalPricing?.rateModes?.totalMandatoryFeesPerQuantity?.androidRateAmountCash?.amount?.androidDttMonetaryAmount?.toDailyRatePrice(
                            numberOfNights = basicInfo.lengthOfStay.getOrDefault(1)
                    )
            ),
            rateSegments = emptyList(),
            isMembersOnly = basicInfo.isMembersOnly.getOrFalse(),
            freeCancellationUntil = basicInfo.freeCancellationUntil?.toString(),
            rateCategoryCode = mapDTTRatesToRLM(
                hotelRoom.availabilityAttributes?.androidHotelRoomAvailabilityAttributes?.getCategoryCodeFromAttribute()
                    .orEmpty()
            ),
            ratePlanType = basicInfo.ratePlan?.firstOrNull()?.ratePlanType,
            ratePlanCode = basicInfo.ratePlan?.firstOrNull()?.ratePlanCode,
            qualifiedRateRestriction = basicInfo.ratePlan?.firstOrNull()?.qualifiedRateRestriction?.toQualifiedRateRestriction(),
    )
}

private fun createMixedRate(
        avgNightlyRate: RatePrice?,
        hotelRoom: AndroidHotelRoom,
        nightlyPointsRate: RatePointsPrice?,
) = MixedRate(
        avgNightlyRate = avgNightlyRate,
        subTotalRate = hotelRoom.totalPricing?.hotelRoomTotalPricing?.rateModes?.subtotalPlusFeesPerQuantity?.androidRateAmountCash?.amount?.androidDttMonetaryAmount?.toRatePrice(),
        nightlyPointsRate = nightlyPointsRate,
        grandTotalPointsRate = hotelRoom.totalPricing?.hotelRoomTotalPricing?.rateModes?.pointsPerQuantity?.androidRateAmountPoints?.getRatePointsPrice(),
        grandTotalRate = hotelRoom.totalPricing?.hotelRoomTotalPricing?.rateModes?.grandTotal?.androidRateAmountCash?.amount?.androidDttMonetaryAmount?.toRatePrice()
)

/**
 * Data Class to hold onto attribute of a room.
 */
@Parcelize
data class RoomAttribute(
        val id: String,
        val name: String?,
        val category: String?,
        val categoryId: String?
) : Parcelable {

    companion object {
        const val ROOM_ADDON_CATEGORY_CODE_ACCESSIBILITY = "5CAT005"
        const val ROOM_ADDON_CATEGORY_CODE_BATHROOM = "12CAT12"
    }

    val isAccessible: Boolean
        get() = categoryId == ROOM_ADDON_CATEGORY_CODE_ACCESSIBILITY

    val isBathroomRelated: Boolean
        get() = categoryId == ROOM_ADDON_CATEGORY_CODE_BATHROOM
}

/**
 * Transform [AndroidHotelRoomAttribute.Attribute] from API to usable [RoomAttribute]
 */
fun AndroidHotelRoomAttribute.Attribute.toRoomAttribute() = RoomAttribute(
        id = id.orEmpty(), //TODO Verify this
        name = description,
        category = category?.androidLookup?.description,
        categoryId = category?.androidLookup?.code
)

/**
 * Converts from [ProductsBasicInformation] to a [RoomProductModel].
 */
fun ProductsBasicInformation.toRoomProductModel(
        productRates: List<RateProduct>,
        roomAttributes: List<RoomAttribute>,
        numberAvailable: Int,
        startDate: String,
        endDate: String,
) = RoomProductModel(
        roomTypeId = type.id,
        name = name,
        description = description,
        inventoryTypeNames = emptyMap(), // This will always be empty for eAPI
        productRates = productRates,
        attributes = roomAttributes,
        isERSReservation = isERSReservation,
        isRepresentativeRoom = isRepresentativeRoom,
        actualRoomsAvailable = actualRoomsAvailable,
        numberAvailable = numberAvailable,
        // The following are used in DTT only, so will be null for eAPI
        primaryAttributeMetadata = null,
        sourceOfRate = null,
        startDate = startDate,
        endDate = endDate
)

/**
 * Returns true if this list has any ERS room.
 * For ERS hotels some of the products will come back with [RoomProductModel.isERSReservation]
 * false, but as long as any of them
 */
fun List<RoomProductModel>.isERS(): Boolean = this.any { it.isERSReservation }

/**
 * Returns true if this list has any ACRS rates room
 */
fun List<RoomProductModel>.isACRS(): Boolean = this.any { it.sourceOfRate?.uppercase() == SOURCE_OF_RATE_ACRS }

/**
 * Sorts a list of [RoomProductModel] in ascending order, by points
 * and then by cash price.
 */
fun List<RoomProductModel>.sortedByAscPrice() = sortedWith(
    compareBy<RoomProductModel> { product ->
        product.productRates.minOfOrNull { rate ->
            rate.pointsRate?.grandTotalPointsRate?.points ?: Int.MAX_VALUE
        }
    }.thenBy { product ->
        product.productRates.minOfOrNull { rate ->
            rate.cashRate?.avgNightlyRate?.originValue ?: Double.MAX_VALUE
        }
    }
)

/**
 * Returns rate type from RateTypeEnum for RateProduct.
 */
fun AndroidHotelRoomRate.RateModes.getRateType(): RateTypeEnum = when (__typename) {
    HOTEL_ROOM_RATE_MODES_CASH -> RateTypeEnum.CASH_ONLY
    HOTEL_ROOM_RATE_MODES_POINTS -> RateTypeEnum.POINTS_ONLY
    HOTEL_ROOM_RATE_MODES_CASH_AND_POINTS -> RateTypeEnum.MIXED_CASH_AND_POINTS
    HOTEL_ROOM_RATE_MODES_POINTS_PLUS_CASH_UPGRADE -> RateTypeEnum.POINTS_WITH_CASH_UPGRADE
    else -> RateTypeEnum.CASH_ONLY
}
