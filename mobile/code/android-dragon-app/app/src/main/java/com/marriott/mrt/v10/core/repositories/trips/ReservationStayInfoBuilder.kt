package com.marriott.mrt.v10.core.repositories.trips

import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.AndroidHotelOpsStay
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.ReservationStayStatus
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.HotelOpsActiveStayReservationInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.HotelOpsSourceChannel
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.HotelOpsStayInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.HotelOpsStayReservationStatus
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.HotelOpsStayStatusType
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.core.extensions.getOrFalse
import com.marriott.mrt.core.extensions.getOrTrue
import com.marriott.mrt.core.logging.TLogger
import com.marriott.mrt.v10.core.networking.graphql_services.services.TripsService
import com.marriott.mrt.v10.core.persistence.models.addDefaultModelData
import com.marriott.mrt.v10.core.persistence.models.trips.GuestStayStatus
import com.marriott.mrt.v10.core.persistence.models.trips.ReservationRoomDetailsModel
import com.marriott.mrt.v10.core.persistence.models.trips.ReservationStatus
import com.marriott.mrt.v10.core.persistence.models.trips.ReservationStayInfo
import com.marriott.mrt.v10.core.persistence.models.trips.StayStatus
import com.marriott.mrt.v10.core.persistence.models.trips.TripsCurrencyModel
import com.marriott.mrt.v10.core.repositories.mobile_key.toMobileKeyVendor
import com.marriott.mrt.v10.core.util.NetworkExtensions.toApiError
import com.marriott.mrt.v10.core.util.NetworkExtensions.toOptional
import com.marriott.mrt.v10.core.util.gql_fragment_extensions.trips.deviceRegistrationStatus
import com.marriott.mrt.v10.core.util.gql_fragment_extensions.trips.getInStayMobileKeyEligible
import com.marriott.mrt.v10.core.util.gql_fragment_extensions.trips.toGuestServices
import com.marriott.mrt.v10.core.util.gql_fragment_extensions.trips.toHousekeepingDetails
import com.marriott.mrt.v10.core.util.gql_fragment_extensions.trips.toParkingOptions
import com.marriott.mrt.v10.core.util.gql_fragment_extensions.trips.toServiceRequests
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

/**
 * Builder responsible for fetching reservation stay info from remote and building [ReservationStayInfo].
 */
class ReservationStayInfoBuilder @Inject constructor(
    private val tripsAPIService: TripsService
) {
    private val tag: String? by lazy { this.javaClass.name }

    companion object {
        private const val ALTERNATIVE_CURRENCY_INDEX = 1
    }

    suspend fun build(
        confirmationNumber: String,
        deviceId: String,
        arrivalDate: String,
        propertyCode: String,
        existingModel: ReservationStayInfo?
    ): Either<ReservationStayInfo, ApiError> = withContext(Dispatchers.IO) {
        TLogger.d(tag, "Fetching stay info for confirmation number: $confirmationNumber...")
        when (
            val response = fetchReservationStayInfo(
                tripId = confirmationNumber,
                deviceId = deviceId,
                propertyCode = propertyCode,
                arrivalDate = arrivalDate
            )
        ) {
            is Either.Success -> {
                val model = response.value.response?.hotelOperations?.guestServices
                    ?.guestStays?.firstOrNull()?.androidHotelOpsStay?.let { hotelOps ->
                        buildStayInfo(
                            tripId = confirmationNumber,
                            hotelOps = hotelOps,
                            existingModel = existingModel
                        )
                    }

                if (model != null) {
                    Either.Success(model)
                } else {
                    val apiError = response.value.toApiError()
                    TLogger.d(tag, "Failed to build stay info: ${apiError.message}")
                    Either.Failure(apiError)
                }
            }

            is Either.Failure -> {
                val apiError = response.reason.toApiError()
                TLogger.d(tag, "Failed to retrieve stay info: ${apiError.message}")
                Either.Failure(apiError)
            }
        }
    }

    private fun buildStayInfo(
        tripId: String,
        hotelOps: AndroidHotelOpsStay,
        existingModel: ReservationStayInfo?
    ): ReservationStayInfo {
        val roomDetails = hotelOps.toRoomDetailsModel(
            existingModel?.roomDetails
        )
        val reservationStayStatus = hotelOps.stayStatus?.reservationStayStatus
        val serviceRequests = hotelOps.serviceRequests?.androidServiceRequests.toServiceRequests()
        val guestServices = hotelOps.stayPropertyFeatures?.firstOrNull()?.guestServices
            ?.androidGuestServices.toGuestServices()
        val parkingOptions =
            hotelOps.stayPropertyFeatures?.firstOrNull()?.parkingOptions?.toParkingOptions()
                .orEmpty()

        val isLateCheckOutRequestedOrConfirmed =
            hotelOps.checkIn?.isLateCheckOutRequested.getOrFalse() ||
                hotelOps.checkIn?.isLateCheckOutConfirmed.getOrFalse()

        /**
         * This field represents the requested lateCheckOutTime when a time has been requested,
         * or the property standard checkout time.
         */
        val estimatedTimeOfDeparture = if (isLateCheckOutRequestedOrConfirmed) {
            hotelOps.checkIn?.lateCheckOutTime?.toString()
        } else {
            hotelOps.checkOut?.departureTime?.toString()
        }

        return ReservationStayInfo(
            tripId = tripId,
            stayStatus = reservationStayStatus.getStayStatus(),
            guestStayStatus = GuestStayStatus.from(reservationStayStatus?.status?.rawValue),
            reservationStatus = ReservationStatus.from(
                reservationStayStatus?.reservationStatus?.rawValue
            ),
            isMobileDiningEnabled = hotelOps.eligibilityInfo?.isMobileDiningEnabled.getOrFalse(),
            isMobileKeySupported = hotelOps.eligibilityInfo?.canRequestDigitalKey.getOrFalse(),
            isInStayMobileKeyEligible = hotelOps.getInStayMobileKeyEligible(),
            isNewServiceRequestAvailable = isNewServiceRequestAvailable(
                serviceRequestSize = hotelOps.serviceRequests?.androidServiceRequests?.edges?.size,
                existingModel = existingModel
            ),
            isPropertyMigrated = hotelOps.stayPropertyFeatures?.firstOrNull()
                ?.pmsInfo?.isPropertyMigrated,
            isLateCheckoutConfirmed = hotelOps.checkIn?.isLateCheckOutConfirmed.getOrFalse(),
            hasUserSetCheckOutTime = hotelOps.checkIn?.isLateCheckOutRequested.getOrFalse(),
            hasGuestSkippedTheDesk = hotelOps.stayStatus?.reservationStayStatus?.hasGuestSkippedTheDesk.getOrFalse(),
            estimatedTimeOfArrival = hotelOps.checkIn?.estimatedArrivalTime?.toString()
                .orEmpty(),
            estimatedTimeOfDeparture = estimatedTimeOfDeparture.orEmpty(),
            mobileKeyRegistrationStatus = hotelOps.eligibilityInfo?.deviceRegistrationStatus(),
            roomDetails = roomDetails,
            serviceRequests = serviceRequests,
            guestServices = guestServices,
            parkingOptions = parkingOptions,
            currency = TripsCurrencyModel(
                isCurrencyChangeAllowed = hotelOps.eligibilityInfo?.isCurrencyChangeAllowed.getOrFalse(),
                currencyCode = hotelOps.currencyOption?.code.orEmpty(),
                altCurrencyCode = hotelOps.stayPropertyFeatures?.firstOrNull()?.currencyOptions
                    ?.getOrNull(ALTERNATIVE_CURRENCY_INDEX)?.code
            ),
            housekeeping = hotelOps.toHousekeepingDetails()
        ).addDefaultModelData()
    }

    private fun AndroidHotelOpsStay?.toRoomDetailsModel(
        existingRoomDetails: ReservationRoomDetailsModel?
    ): ReservationRoomDetailsModel {
        val roomDirections = this?.digitalRooms?.firstOrNull()
            ?.directionsToElevatorsFromFrontEntrance

        return ReservationRoomDetailsModel(
            roomNumber = this?.digitalRooms?.firstOrNull()
                ?.roomNumber.orEmpty(),
            roomDirections = roomDirections.orEmpty(),
            lockVendor = this?.digitalKeyInfo?.vendor?.toMobileKeyVendor(),
            isRoomNumberHidden = existingRoomDetails?.isRoomNumberHidden.getOrTrue(),
        )
    }

    /**
     * Checks whether any new service requests are available.
     *
     * @param serviceRequestSize current size of service requests
     * @param existingModel existing stay info
     *
     * @returns true if existing trip detail's isNewServiceRequestAvailable is true (means there
     * are already some SRs which are not seen by the user) or if the cached size of the service requests
     * does not match with current service request size.
     */
    private fun isNewServiceRequestAvailable(
        serviceRequestSize: Int?,
        existingModel: ReservationStayInfo?
    ): Boolean = existingModel?.let {
        it.isNewServiceRequestAvailable || (it.serviceRequests.size != serviceRequestSize)
    }.getOrFalse()

    private fun ReservationStayStatus?.getStayStatus() = when {
        this == null || reservationStatus == null || status == null -> StayStatus.NONE
        reservationStatus == HotelOpsStayReservationStatus.PRE_ARRIVAL &&
            status == HotelOpsStayStatusType.CHECK_IN_MODIFIABLE -> StayStatus.MOBILE_CHECKED_IN

        reservationStatus == HotelOpsStayReservationStatus.CHECKED_IN_HOUSE &&
            status != HotelOpsStayStatusType.CHECK_OUT_ELIGIBLE -> StayStatus.PHYSICAL_CHECKED_IN

        reservationStatus == HotelOpsStayReservationStatus.CHECKED_IN_HOUSE &&
            status == HotelOpsStayStatusType.CHECK_OUT_ELIGIBLE -> StayStatus.MOBILE_CHECKED_OUT

        reservationStatus == HotelOpsStayReservationStatus.CHECKED_OUT &&
            status == HotelOpsStayStatusType.NONE -> StayStatus.PHYSICAL_CHECKED_OUT

        else -> StayStatus.NONE
    }

    private suspend fun fetchReservationStayInfo(
        tripId: String,
        arrivalDate: String,
        propertyCode: String,
        deviceId: String
    ) = tripsAPIService.fetchReservationStayInfo(
        input = HotelOpsStayInput(
            guestDeviceId = deviceId.toOptional(),
            reservations = listOf(
                HotelOpsActiveStayReservationInput(
                    arrivalDate = arrivalDate,
                    confirmationNumber = tripId,
                    propertyCode = propertyCode
                )
            ),
            source = HotelOpsSourceChannel.MOBILE
        )
    )

}
