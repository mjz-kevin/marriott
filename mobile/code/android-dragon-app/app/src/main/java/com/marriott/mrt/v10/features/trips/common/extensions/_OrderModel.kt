package com.marriott.mrt.v10.features.trips.common.extensions

import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.extensions.getOrFalse
import com.marriott.mrt.v10.core.persistence.models.BaseModel
import com.marriott.mrt.v10.core.persistence.models.trips.HousekeepingSelection
import com.marriott.mrt.v10.core.persistence.models.trips.OrderModel
import com.marriott.mrt.v10.core.persistence.models.trips.StayStatus
import com.marriott.mrt.v10.core.persistence.models.trips.Trip
import com.marriott.mrt.v10.core.persistence.models.trips.TripDetailsModel
import com.marriott.mrt.v10.core.persistence.models.trips.TripsCurrencyModel
import com.marriott.mrt.v10.core.persistence.models.trips.TripsHousekeepingDetails

fun OrderModel.primaryReservationDetails() = reservations.firstOrNull {
    it.basicInfo.tripId == this.basicInfo.primaryTripId
}

/**
 * Determines if the reservation is a multi-room res
 */
fun OrderModel.isMultiRoom(): Boolean = details.numberOfRooms.getOrDefault(1) > 1

/**
 * Determine if the order's is eligible for NRPs based on the primary reservation details.
 */
fun OrderModel.isEligibleForNRPs(): Boolean {
    val primaryRes = this.primaryReservationDetails() ?: return true
    val isSingleRoom = this.details.numberOfRooms == 1
    return primaryRes.isEligibleForNRPs() && isSingleRoom
}

/**
 * Support the transition from [TripDetailsModel] to the newer [OrderModel].
 * Allows for a phase migration where the ViewModel doesn't need to be updated to consume
 * the [OrderModel], but the data layer
 */
@Suppress("LongMethod")
fun OrderModel.toTripDetails(): TripDetailsModel? {
    val primaryRes = primaryReservationDetails() ?: return null

    val primaryMobileKey = primaryRes.mobileKeyInfo
    val migratedTripIdByTripId = this.reservations.associate {
        it.basicInfo.tripId to it.basicInfo.migratedTripId
    }

    //Trip Details Model requires non-nulls, reconstruct
    val primaryHousekeeping = TripsHousekeepingDetails(
        serviceLevelCode = primaryRes.stayInfo?.housekeeping?.serviceLevelCode.orEmpty(),
        serviceSource = primaryRes.stayInfo?.housekeeping?.serviceSource.orEmpty(),
        optionSelected = primaryRes.stayInfo?.housekeeping?.optionSelected
            ?: HousekeepingSelection.NONE,
        frequencyCode = primaryRes.stayInfo?.housekeeping?.frequencyCode.orEmpty(),
        isModifiable = primaryRes.stayInfo?.housekeeping?.isModifiable,
        propertyPlan = primaryRes.stayInfo?.housekeeping?.propertyPlan,
        isHousekeepingOffered = primaryRes.stayInfo?.housekeeping?.isHousekeepingOffered
    )
    val primaryCurrency = TripsCurrencyModel(
        isCurrencyChangeAllowed = primaryRes.stayInfo?.currency?.isCurrencyChangeAllowed.getOrFalse(),
        currencyCode = primaryRes.stayInfo?.currency?.currencyCode.orEmpty(),
        altCurrencyCode = primaryRes.stayInfo?.currency?.altCurrencyCode
    )

    return TripDetailsModel(
        confirmationNumber = basicInfo.primaryTripId,
        migratedTripIdByTripId = migratedTripIdByTripId,
        customerId = details.customerId.orEmpty(),
        status = primaryRes.tripStatus,
        stayStatus = primaryRes.stayInfo?.stayStatus ?: StayStatus.NONE,
        lengthOfStay = primaryRes.basicInfo.lengthOfStay,
        numberOfRooms = details.numberOfRooms.getOrDefault(1),
        orderRevisionNumber = 1, //TODO: CONFIRM IF NEEDED. NOT PRESENT IN NEW ORDER MODEL.
        reservationRevisionNumber = primaryRes.basicInfo.reservationRevisionNumber,
        sourceOfRate = primaryRes.basicInfo.sourceOfRate,
        productId = primaryRes.basicInfo.product.productId,
        roomDetails = primaryRes.getTripsRoomDetailsModel(),
        primaryGuestInfo = primaryRes.basicInfo.primaryGuestInfo,
        cancellationNumber = basicInfo.primaryCancellationNumber,
        creatorId = primaryRes.basicInfo.creatorId,
        creatorChannelId = primaryRes.basicInfo.creatorChannelId,
        isRedemption = primaryRes.basicInfo.isRedemption,
        isCancellable = primaryRes.basicInfo.isCancellable,
        isModifiable = primaryRes.basicInfo.isModifiable,
        isVistana = primaryRes.basicInfo.isVistana,
        isOTA = primaryRes.basicInfo.isOTA,
        agentId = primaryRes.basicInfo.agentId,
        isFliggyReservation = primaryRes.basicInfo.isFliggyReservation,
        isMobileDiningEnabled = primaryRes.stayInfo?.isMobileDiningEnabled.getOrFalse(),
        hasUserSetCheckOutTime = primaryRes.stayInfo?.hasUserSetCheckOutTime.getOrFalse(),
        isLateCheckoutConfirmed = primaryRes.stayInfo?.isLateCheckoutConfirmed.getOrFalse(),
        estimatedTimeOfArrival = primaryRes.stayInfo?.estimatedTimeOfArrival.orEmpty(),
        estimatedTimeOfDeparture = primaryRes.stayInfo?.estimatedTimeOfDeparture.orEmpty(),
        accertifyTransactionId = primaryRes.basicInfo.accertifyTransactionId,
        paymentMethods = primaryRes.basicInfo.paymentMethods,
        serviceRequests = primaryRes.stayInfo?.serviceRequests.orEmpty(),
        guestServices = primaryRes.stayInfo?.guestServices.orEmpty(),
        parkingOptions = primaryRes.stayInfo?.parkingOptions.orEmpty(),
        currency = primaryCurrency,
        isTripMPGLinked = primaryMobileKey?.isKeyLinkedToMPG.getOrFalse(),
        housekeeping = primaryHousekeeping,
        mobileKeySupported = primaryRes.stayInfo?.isMobileKeySupported.getOrFalse(),
        mobileKeyRegistrationStatus = primaryRes.stayInfo?.mobileKeyRegistrationStatus,
        isInStayMobileKeyEligible = primaryRes.stayInfo?.isInStayMobileKeyEligible.getOrFalse(),
        fees = details.fees,
        updates = primaryRes.basicInfo.updates,
        pointsGrandTotal = details.pointsGrandTotal,
        grandTotal = details.grandTotal,
        totalTaxes = details.totalTaxes,
        isNewServiceRequestAvailable = primaryRes.stayInfo?.isNewServiceRequestAvailable.getOrFalse(),
        nonRoomAccessInformation = primaryRes.mobileKeyInfo?.nonRoomAccessInformation.orEmpty(),
        isKeyShareEligible = primaryRes.mobileKeyInfo?.isKeyShareEligible.getOrFalse(),
        maxKeyShareLimit = primaryRes.mobileKeyInfo?.maxKeyShareLimit.getOrDefault(),
        sharedKeyTokenExpirationPeriod = primaryRes.mobileKeyInfo?.sharedKeyTokenExpirationPeriod.orEmpty(),
        sharedKeys = primaryRes.mobileKeyInfo?.sharedKeys.orEmpty(),
        isPropertyMigrated = primaryRes.stayInfo?.isPropertyMigrated,
        requestedBy = primaryRes.basicInfo.requestedBy,
        nonRoomProductsSelected = primaryRes.basicInfo.product.nonRoomProductsSelected,
        nonRoomProductsAvailable = primaryRes.basicInfo.product.nonRoomProductsAvailable,
        reservationType = primaryRes.basicInfo.product.reservationType,
        uxlMigrationStatus = details.uxlMigrationStatus,
        productDetails = primaryRes.basicInfo.product.productDetails,
        miniHotelCode = null //Not used with DTT
    )
}

/**
 * Collects all [BaseModel] children of this [OrderModel] into a flat list.
 * Used by cache expiry policies to ensure language, version, and staleness checks
 * apply to every constituent entity, not just [details].
 */
fun OrderModel.baseModels(): List<BaseModel> =
    buildList {
        add(details)
        add(basicInfo)
        reservations.forEach { add(it.basicInfo) }
    }

/**
 * Support the transition from [Trip] to the newer high level [OrderModel].
 * Allows for a phase migration where the ViewModel doesn't need to be updated to consume
 * the [OrderModel], but the data layer
 */
fun OrderModel.toTripModel(): Trip {
    val orderBasicInfo = this.basicInfo
    return Trip(
        orderId = orderBasicInfo.orderId,
        confirmationNumber = orderBasicInfo.primaryTripId,
        startDate = orderBasicInfo.startDate,
        endDate = orderBasicInfo.endDate,
        itemId = orderBasicInfo.itemId,
        propertyCode = orderBasicInfo.propertyCode,
        cancellationNumber = orderBasicInfo.primaryCancellationNumber
    )
}
