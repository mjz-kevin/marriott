package com.marriott.mrt.v10.core.util.gql_fragment_extensions.trips

import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.AndroidCommerceOrderItemProductTypeHotelRoom
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.AndroidOrderItem
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CommerceGuestAddressType
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.extensions.getOrEmpty
import com.marriott.mrt.core.extensions.getOrFalse
import com.marriott.mrt.core.logging.TLogger
import com.marriott.mrt.v10.core.networking.graphql_services.extensions.booking.cart.toNonRoomProduct
import com.marriott.mrt.v10.core.persistence.models.addDefaultModelData
import com.marriott.mrt.v10.core.persistence.models.reservation.NonRoomProduct
import com.marriott.mrt.v10.core.persistence.models.trips.ProductRateSource
import com.marriott.mrt.v10.core.persistence.models.trips.ReservationBasicInfo
import com.marriott.mrt.v10.core.persistence.models.trips.ReservationDetails
import com.marriott.mrt.v10.core.persistence.models.trips.ReservationMobileKeyInfo
import com.marriott.mrt.v10.core.persistence.models.trips.ReservationProduct
import com.marriott.mrt.v10.core.persistence.models.trips.ReservationStayInfo
import com.marriott.mrt.v10.core.persistence.models.trips.ReservationType
import com.marriott.mrt.v10.core.persistence.models.trips.TripsPrimaryGuestInfo
import com.marriott.mrt.v10.core.util.GuestInfoUtils.checkGuestInfoString
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.core.util.gql_fragment_extensions.toAddressTypeCode
import java.util.Date

/** Creator IDs associated with Fliggy (Alibaba travel) reservations. */
private val FLIGGY_CREATOR_ID_LIST = listOf("WWWFL", "WWWAP")

/**
 * Extracts selected (booked) non-room product add-ons from this order item.
 *
 * Filters to non-sleeping-room segments and converts their NRP add-on data
 * into [NonRoomProduct] models.
 *
 * @return a list of selected [NonRoomProduct] for this item
 */
fun AndroidOrderItem.selectedNonRoomProducts(): List<NonRoomProduct> =
    this.productType?.androidCommerceOrderItemProductTypeHotelRoom?.segments?.filter { segments ->
        segments?.isSleepingRoom == false
    }?.mapNotNull { segment ->
        segment?.product?.androidHotelRoomNrpAddOns?.toNonRoomProduct()
    }.orEmpty()

/**
 * Extracts available (not yet booked) non-room product add-ons from this order item.
 *
 * Looks at the sleeping room segment's available add-ons and converts their NRP data
 * into [NonRoomProduct] models.
 *
 * @return a list of available [NonRoomProduct] for this item
 */
fun AndroidOrderItem.availableNonRoomProducts(): List<NonRoomProduct> =
    this.productType?.androidCommerceOrderItemProductTypeHotelRoom?.segments?.firstOrNull { it?.isSleepingRoom == true }
        ?.availableAddOns?.onHotelRoomAvailableAddOns?.nonRoomProductAddOns?.mapNotNull {
            it.androidHotelRoomNrpAddOns.toNonRoomProduct()
        }.orEmpty()

/**
 * Resolves the order-level start and end dates by finding the earliest start date
 * and latest end date across all items in the order.
 */
fun List<AndroidOrderItem>.getOrderItemsDateRange(
    dateResolver: MRTDateResolver
): Pair<String, String> {
    data class ItemDateRange(
        val start: Date,
        val end: Date,
        val startStr: String,
        val endStr: String
    )

    val dateRanges = mapNotNull { item ->
        if (!item.basicInformation?.cancellationNumber.isNullOrEmpty()) return@mapNotNull null
        val startStr = item.basicInformation?.startDate?.toString().orEmpty()
        val endStr = item.basicInformation?.endDate?.toString().orEmpty()
        val start = dateResolver.genericDateParse(startStr) ?: return@mapNotNull null
        val end = dateResolver.genericDateParse(endStr) ?: return@mapNotNull null
        ItemDateRange(start, end, startStr, endStr)
    }

    if (dateRanges.isEmpty()) return "" to ""

    return dateRanges.minBy { it.start.time }.startStr to dateRanges.maxBy { it.end.time }.endStr
}

/**
 * Maps this [AndroidOrderItem] to a [ReservationDetails] model.
 *
 * Extracts the sleeping room segment, product info, guest info, payment methods,
 * and room add-ons from the order item. Hotel ops data (stay info and mobile key info)
 * are provided externally. Trip updates default to an empty map because they cannot be
 * fully derived from the order item alone.
 *
 * @param index the zero-based position of this item in the order, used to compute the 1-based room ordinal
 * @param orderId the parent order's ID
 * @param hotelOpsInfo a pair of optional stay info and mobile key info from hotel operations
 * @param existingResDetails the previously cached reservation details used for fallback values (e.g. ordinal)
 * @return a fully populated [ReservationDetails]
 */
fun AndroidOrderItem.toReservationDetails(
    index: Int?,
    orderId: String,
    hotelOpsInfo: Pair<ReservationStayInfo?, ReservationMobileKeyInfo?>?,
    existingResDetails: ReservationDetails?
): ReservationDetails {
    val basicInfo = basicInformation
    val sleepingRoomSegment = productType?.androidCommerceOrderItemProductTypeHotelRoom
        ?.segments?.firstOrNull { it?.isSleepingRoom == true }
    val ordinal = resolveOrdinal(index, existingResDetails)

    val reservationBasicInfo = ReservationBasicInfo(
        tripId = basicInfo?.confirmationNumber.orEmpty(),
        parentOrderId = orderId,
        migratedTripId = basicInfo?.migratedConfirmationNumber.orEmpty(),
        propertyCode = property?.onHotel?.id.orEmpty(),
        cancellationNumber = basicInfo?.cancellationNumber.orEmpty(),
        startDate = basicInfo?.startDate?.toString().orEmpty(),
        endDate = basicInfo?.endDate?.toString().orEmpty(),
        lengthOfStay = basicInfo?.lengthOfStay.getOrDefault(),
        isRedemption = basicInfo?.isRedemption.getOrFalse(),
        isCancellable = basicInfo?.isCancellable.getOrFalse(),
        isModifiable = basicInfo?.isModifiable.getOrFalse(),
        isVistana = basicInfo?.isSvoOwner.getOrFalse(),
        isOTA = basicInfo?.isOta.getOrFalse(),
        isFliggyReservation = basicInfo?.creatorId in FLIGGY_CREATOR_ID_LIST,
        agentId = basicInfo?.agent?.id.orEmpty(),
        creatorId = basicInfo?.creatorId.orEmpty(),
        creatorChannelId = basicInfo?.creatorChannelId.orEmpty(),
        accertifyTransactionId = paymentTrackingId,
        primaryGuestInfo = mapResponseToPrimaryGuestInfo(
            primaryGuestInfo = guestList?.onCommerceOrderGuestList?.primaryGuest,
            sleepingRoomSegment = sleepingRoomSegment
        ),
        roomAddOns = sleepingRoomSegment?.toRoomAddOns(ordinal).orEmpty(),
        product = toReservationProduct(sleepingRoomSegment),
        paymentMethods = paymentMethods?.filterNotNull()?.toPaymentMethods().orEmpty(),
        updates = emptyMap(),
        requestedBy = requestedBy,
        sourceOfRate = ProductRateSource.from(basicInfo?.sourceOfRate?.rawValue),
        reservationRevisionNumber = reservationRevisionNumber
    ).addDefaultModelData()

    return ReservationDetails(
        basicInfo = reservationBasicInfo,
        stayInfo = hotelOpsInfo?.first,
        mobileKeyInfo = hotelOpsInfo?.second
    )
}

/**
 * Builds a [ReservationProduct] from the sleeping room segment of this order item.
 *
 * Extracts room identifiers, descriptions, product details, non-room product add-ons,
 * and reservation type from the segment and order-level product type.
 *
 * @param sleepingRoomSegment the sleeping room segment to extract product data from
 * @return a fully populated [ReservationProduct]
 */
private fun AndroidOrderItem.toReservationProduct(
    sleepingRoomSegment: AndroidCommerceOrderItemProductTypeHotelRoom.Segment?
): ReservationProduct {
    val productHotelRoom = sleepingRoomSegment?.product?.onCommerceOrderProductHotelRoom
    return ReservationProduct(
        productId = productHotelRoom?.id.orEmpty(),
        roomType = productHotelRoom?.basicInformation?.type.orEmpty(),
        roomName = productHotelRoom?.hotelRoomDescriptions?.name.orEmpty(),
        roomDescription = productHotelRoom?.hotelRoomDescriptions?.description.orEmpty(),
        productDetails = sleepingRoomSegment?.product?.toProductDetails().orEmpty(),
        nonRoomProductsSelected = selectedNonRoomProducts(),
        nonRoomProductsAvailable = availableNonRoomProducts(),
        reservationType = ReservationType.getReservationType(
            productType?.androidCommerceOrderItemProductTypeHotelRoom?.reservationType
        )
    )
}

/**
 * Resolves the 1-based room ordinal from the item index or cached reservation details.
 *
 * Increments [index] by one if provided; otherwise falls back to the ordinal stored
 * in the first room add-on of [existingResDetails]. Returns `null` if neither source
 * yields a valid value.
 *
 * @param index the zero-based item position in the order, or `null` if unavailable
 * @param existingResDetails previously cached reservation details used as a fallback
 * @return the 1-based ordinal, or `null` if it cannot be determined
 */
private fun resolveOrdinal(index: Int?, existingResDetails: ReservationDetails?): Int? = try {
    index?.plus(1)
        ?: existingResDetails?.basicInfo?.roomAddOns?.firstOrNull()?.ordinal?.toInt()
} catch (e: NumberFormatException) {
    TLogger.e("Res Details Builder", "Failed to parse ordinal. ${e.message}")
    null
}

/**
 * Builds a [TripsPrimaryGuestInfo] from the primary guest and sleeping room segment data.
 *
 * Uses the first home-type address (or the first available address) for the guest's display address.
 * Guest count and child ages are derived from the sleeping room segment.
 *
 * @param primaryGuestInfo the primary guest returned in the order item's guest list
 * @param sleepingRoomSegment the sleeping room segment used to extract party size and child ages
 * @return a fully populated [TripsPrimaryGuestInfo]
 */
private fun mapResponseToPrimaryGuestInfo(
    primaryGuestInfo: AndroidOrderItem.PrimaryGuest?,
    sleepingRoomSegment: AndroidCommerceOrderItemProductTypeHotelRoom.Segment?
): TripsPrimaryGuestInfo {
    // Use the first address with code "H" to display in the app as the Guest Address
    val guestAddress =
        primaryGuestInfo?.addresses?.firstOrNull { it.type == CommerceGuestAddressType.HOME }
            ?: primaryGuestInfo?.addresses?.firstOrNull()
    val address1 = checkGuestInfoString(guestAddress?.line1.orEmpty())
    val city = checkGuestInfoString(guestAddress?.city.orEmpty())
    val numberInParty =
        sleepingRoomSegment?.product?.onCommerceOrderProductHotelRoom?.guestCount?.numberInParty
    val childAges =
        sleepingRoomSegment?.product?.onCommerceOrderProductHotelRoom?.guestCount?.childAges.getOrEmpty()

    return TripsPrimaryGuestInfo(
        emailAddress = primaryGuestInfo?.emails
            ?.firstOrNull()?.address.orEmpty(),
        firstName = primaryGuestInfo?.name?.givenName.orEmpty(),
        lastName = primaryGuestInfo?.name?.surname.orEmpty(),
        phoneNumber = primaryGuestInfo?.phones
            ?.firstOrNull()?.number?.number.orEmpty(),
        numberInParty = numberInParty.getOrDefault(1),
        countryCode = guestAddress?.countryCode.orEmpty(),
        addressLine1 = address1,
        addressLine2 = guestAddress?.line2.orEmpty(),
        city = city,
        stateProvince = guestAddress?.stateProvinceCode.orEmpty(),
        postalCode = guestAddress?.postalCode.orEmpty(),
        addressTypeCode = guestAddress?.type?.toAddressTypeCode().orEmpty(),
        childAges = childAges
    )
}
