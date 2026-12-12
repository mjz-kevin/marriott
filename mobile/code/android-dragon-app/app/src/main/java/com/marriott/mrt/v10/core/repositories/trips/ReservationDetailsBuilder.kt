package com.marriott.mrt.v10.core.repositories.trips

import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.AndroidOrderItem
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CommerceOrderByConfirmationNumberInput
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.core.extensions.getOrFalse
import com.marriott.mrt.core.logging.TLogger
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.v10.core.models.persistence.property.PropertyInfoDao
import com.marriott.mrt.v10.core.models.persistence.property.PropertyPoliciesDao
import com.marriott.mrt.v10.core.networking.graphql_services.services.TripsService
import com.marriott.mrt.v10.core.persistence.daos.config.ConfigDao
import com.marriott.mrt.v10.core.persistence.daos.suite_night.NUAStatusDao
import com.marriott.mrt.v10.core.persistence.daos.user.RewardsDao
import com.marriott.mrt.v10.core.persistence.models.addDefaultModelData
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModel
import com.marriott.mrt.v10.core.persistence.models.mobile_key.MobileKeyStatus
import com.marriott.mrt.v10.core.persistence.models.trips.ReservationDetails
import com.marriott.mrt.v10.core.persistence.models.trips.ReservationMobileKeyInfo
import com.marriott.mrt.v10.core.persistence.models.trips.ReservationStayInfo
import com.marriott.mrt.v10.core.persistence.models.trips.Status
import com.marriott.mrt.v10.core.persistence.models.trips.StayStatus
import com.marriott.mrt.v10.core.persistence.models.trips.TripUpdate
import com.marriott.mrt.v10.core.persistence.models.trips.TripUpdateModel
import com.marriott.mrt.v10.core.persistence.models.trips.TripUpdateType
import com.marriott.mrt.v10.core.repositories.mobile_key.MobileKeyRepository
import com.marriott.mrt.v10.core.util.DTTUtils
import com.marriott.mrt.v10.core.util.DateUtils
import com.marriott.mrt.v10.core.util.DateUtils.isWithinDaysFromNow
import com.marriott.mrt.v10.core.util.DeviceUtils
import com.marriott.mrt.v10.core.util.NetworkExtensions.toApiError
import com.marriott.mrt.v10.core.util.NetworkExtensions.toOptional
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.core.util.gql_fragment_extensions.trips.toReservationDetails
import com.marriott.mrt.v10.features.trips.common.extensions.isCheckoutEligibleOrLater
import com.marriott.mrt.v10.features.trips.common.extensions.isEligibleForNRPs
import com.marriott.mrt.v10.features.trips.common.extensions.isKeyShareSupported
import com.marriott.mrt.v10.features.trips.common.extensions.isStandardCheckoutTimeSelected
import com.marriott.mrt.v10.features.trips.common.util.TripUtils
import com.marriott.mrt.v10.features.trips.common.util.TripUtils.isPropertyExcludedForOnity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import javax.inject.Inject

/**
 * Builder responsible for fetching entire order from remote and building [ReservationDetails].
 */
class ReservationDetailsBuilder @Inject constructor(
    private val tripsAPIService: TripsService,
    private val configDao: ConfigDao,
    private val rewardsDao: RewardsDao,
    private val nuaStatusDao: NUAStatusDao,
    private val propertyInfoDao: PropertyInfoDao,
    private val propertyPoliciesDao: PropertyPoliciesDao,
    private val mobileKeyRepository: MobileKeyRepository,
    private val tripMobileKeyInfoBuilder: ReservationMobileKeyInfoBuilder,
    private val tripReservationStayInfoBuilder: ReservationStayInfoBuilder,
    private val contentResolver: MRTContentResolver,
    private val dateResolver: MRTDateResolver
) {
    private val tag: String? by lazy { this.javaClass.name }

    companion object {
        private const val HOTEL_OPS_PREARRIVAL_THRESHOLD = 14 //DAYS
    }

    /**
     *
     * @param confirmationNumber the confirmation number of the reservation.
     * @param customerId - the customer id associated with the reservation
     * @param propertyCode - property code associated with the confirmation number.
     * @param existingModel the existing model for this reservation.
     */
    suspend fun build(
        confirmationNumber: String,
        customerId: String,
        propertyCode: String? = null,
        existingModel: ReservationDetails?
    ): Either<ReservationDetails, ApiError> = withContext(Dispatchers.IO) {
        TLogger.d(
            tag,
            "Fetching reservation details for confirmation number: $confirmationNumber..."
        )

        val propertyCodeToEncode = propertyCode ?: existingModel?.basicInfo?.propertyCode
        val propertyMigrationStatus = propertyCodeToEncode?.let {
            TripUtils.propertyCodeToMigrationStatus(
                propertyCode = it
            )
        }

        when (
            val response = fetchReservationDetails(
                confirmationNumber = confirmationNumber,
                uxlMigrationStatus = propertyMigrationStatus,
                includeAvailableNRPs = existingModel?.isEligibleForNRPs()
            )
        ) {
            is Either.Success -> {
                val model = response.value.response?.commerce?.order
                    ?.orderByConfirmationNumber?.onCommerceOrder?.let { order ->
                        val orderItem =
                            order.items?.firstOrNull()?.androidOrderItem ?: return@let null
                        fetchAndBuildReservationDetails(
                            orderId = order.id,
                            orderLineItem = orderItem,
                            customerId = customerId,
                            existingReservationDetails = existingModel
                        )
                    }

                if (model != null) {
                    Either.Success(model)
                } else {
                    val apiError = response.value.toApiError()
                    TLogger.d(tag, "Failed to build reservation details: ${apiError.message}")
                    Either.Failure(apiError)
                }
            }

            is Either.Failure -> {
                val apiError = response.reason.toApiError()
                TLogger.d(tag, "Failed to retrieve reservation details: ${apiError.message}")
                Either.Failure(apiError)
            }
        }
    }

    private suspend fun fetchAndBuildReservationDetails(
        orderId: String,
        orderLineItem: AndroidOrderItem,
        customerId: String,
        existingReservationDetails: ReservationDetails?
    ): ReservationDetails {
        val propertyCode = orderLineItem.property?.onHotel?.id.orEmpty()
        val startDateString = orderLineItem.basicInformation?.startDate?.toString().orEmpty()
        val endDateString = orderLineItem.basicInformation?.endDate?.toString().orEmpty()

        //Hotel Operation data is not available until 14 days within start date.
        val startDate = dateResolver.genericDateParse(startDateString)
        val isStayInfoEligible =
            startDate?.isWithinDaysFromNow(HOTEL_OPS_PREARRIVAL_THRESHOLD).getOrFalse() ||
                DateUtils.isActiveTrip(
                    startDate, dateResolver.genericDateParse(endDateString)
                )

        val hotelOpsInfo = if (isStayInfoEligible) {
            fetchHotelOpsInfo(
                confirmationNumber = orderLineItem.basicInformation?.confirmationNumber.orEmpty(),
                arrivalDate = startDateString,
                propertyCode = propertyCode,
                existingStayModel = existingReservationDetails?.stayInfo
            )
        } else {
            null
        }

        var reservationDetails = orderLineItem.toReservationDetails(
            index = null, //TODO: Solidify a more robust solution on ordinal handling.
            orderId = orderId,
            hotelOpsInfo = hotelOpsInfo,
            existingResDetails = existingReservationDetails
        )

        val updates = buildTripUpdates(
            startDate = startDateString,
            endDate = endDateString,
            propertyCode = propertyCode,
            customerId = customerId,
            resDetails = reservationDetails,
            existingModel = existingReservationDetails
        )

        if (updates.isNotEmpty()) {
            val basicInfo = reservationDetails.basicInfo.copy(updates = updates)
                .addDefaultModelData()
            reservationDetails = reservationDetails.copy(basicInfo = basicInfo)
        }

        return reservationDetails
    }

    private suspend fun fetchHotelOpsInfo(
        confirmationNumber: String,
        arrivalDate: String,
        propertyCode: String,
        existingStayModel: ReservationStayInfo?
    ): Pair<ReservationStayInfo?, ReservationMobileKeyInfo?> = coroutineScope {
        val deviceId = DeviceUtils.Application.getGuestServiceDeviceId()
        //TODO: Potentially look into optimizing these calls into a single API call if we want to further reduce latency of sequential calls.
        val mobileKeyDeferred = async {
            tripMobileKeyInfoBuilder.build(
                confirmationNumber = confirmationNumber,
                deviceId = deviceId,
                arrivalDate = arrivalDate,
                propertyCode = propertyCode
            )
        }

        val stayInfoDeferred = async {
            tripReservationStayInfoBuilder.build(
                confirmationNumber = confirmationNumber,
                deviceId = deviceId,
                arrivalDate = arrivalDate,
                propertyCode = propertyCode,
                existingModel = existingStayModel
            )
        }

        return@coroutineScope Pair(
            stayInfoDeferred.await().value(),
            mobileKeyDeferred.await().value()
        )
    }

    private suspend fun fetchReservationDetails(
        confirmationNumber: String,
        uxlMigrationStatus: String?,
        includeAvailableNRPs: Boolean?
    ) = tripsAPIService.fetchReservationDetails(
        input = CommerceOrderByConfirmationNumberInput(
            confirmationNumber = confirmationNumber,
            includeSiblingReservations = false.toOptional()
        ),
        uxlMigrationStatus = uxlMigrationStatus,
        includeAvailableNRPs = includeAvailableNRPs ?: (
            DTTUtils.isPropertyACRS(uxlMigrationStatus.orEmpty()) ||
                !TripUtils.isMarshaTripIdFormat(confirmationNumber)
            )
    )

    private suspend fun buildTripUpdates(
        startDate: String,
        endDate: String,
        propertyCode: String,
        customerId: String,
        resDetails: ReservationDetails,
        existingModel: ReservationDetails?
    ): Map<TripUpdateType, TripUpdateModel> {
        val updates = mutableListOf<TripUpdate>()

        val config = configDao.config()
        val isInStay = TripUtils.isInStay(
            startDate = startDate,
            endDate = endDate,
            dateResolver = dateResolver
        )
        val existingUpdates = existingModel?.basicInfo?.updates

        //Info
        getInfoTripUpdates(resDetails)?.let { updates += it }

        //Mobile Key
        getMobileKeyUpdates(
            propertyCode = propertyCode,
            resDetails = resDetails,
            config = config,
            isInStay = isInStay,
            hasGuestSkippedTheDesk = resDetails.stayInfo?.hasGuestSkippedTheDesk.getOrFalse()
        )?.let { updates += it }

        //Late Check Out
        getLateCheckoutUpdates(
            resDetails = resDetails,
            propertyCode = propertyCode,
            customerId = customerId,
            config = config,
            isInStay = isInStay
        )?.let { updates += it }

        //Nightly Upgrade Award
        getNUAUpdates(resDetails.basicInfo.tripId)?.let { updates += it }

        val tripUpdateModels = updates.map { newUpdate ->
            existingUpdates?.get(newUpdate.type)?.takeIf {
                it.tripUpdate == newUpdate
            } ?: TripUpdateModel(newUpdate)
        }

        return tripUpdateModels.associateBy { it.tripUpdate.type }
    }

    private fun getInfoTripUpdates(resDetails: ReservationDetails): TripUpdate? {
        val isCheckOutModifiable = resDetails.tripStatus == Status.CHECK_OUT_MODIFIABLE
        val isPhysicallyCheckedOut =
            resDetails.stayInfo?.stayStatus == StayStatus.PHYSICAL_CHECKED_OUT

        return if (isCheckOutModifiable || isPhysicallyCheckedOut) {
            if (resDetails.basicInfo.isOTA) {
                TripUpdate.THANKS_FOR_STAYING_OTA
            } else {
                TripUpdate.THANKS_FOR_STAYING
            }
        } else {
            null
        }
    }

    private suspend fun getMobileKeyUpdates(
        propertyCode: String,
        resDetails: ReservationDetails,
        config: ConfigModel?,
        isInStay: Boolean,
        hasGuestSkippedTheDesk: Boolean
    ): TripUpdate? {
        val status = resDetails.tripStatus
        val stayStatus = resDetails.stayInfo?.stayStatus
        val onityExclusion = config?.onityExclusionListForMobileKey.orEmpty()
        val mobileKey = mobileKeyRepository.keyForConfirmationNumber(resDetails.basicInfo.tripId)
        val mobileKeyStatus = resDetails.mobileKeyInfo?.mobileKeyStatus
        val isPreArrival =
            !isInStay && (status == Status.NONE || status == Status.BOOKED || status == Status.RESERVED)

        return when {
            resDetails.stayInfo?.isMobileKeySupported != true || !DeviceUtils.hasBluetooth() ||
                propertyCode.isPropertyExcludedForOnity(onityExclusion) -> null

            isMobileKeyRequested(
                isInStay = isInStay,
                status = status,
                stayStatus = stayStatus,
                mobileKeyStatus = mobileKeyStatus
            ) -> TripUpdate.REQUESTED_MOBILE_KEY

            (isPreArrival || status == Status.CHECK_IN_ELIGIBLE) && stayStatus != StayStatus.PHYSICAL_CHECKED_IN -> TripUpdate.LEARN_MORE

            shouldShowFrontDesk(
                hasGuestSkippedTheDesk = hasGuestSkippedTheDesk,
                mobileKeyStatus = mobileKeyStatus
            ) -> TripUpdate.FRONT_DESK

            mobileKeyStatus == MobileKeyStatus.KEY_READY && mobileKey != null && !resDetails.isCheckoutEligibleOrLater() -> {
                if (resDetails.isKeyShareSupported()) {
                    TripUpdate.SHARE_MOBILE_KEY
                } else {
                    TripUpdate.ALL_SET
                }
            }

            else -> null
        }
    }

    private fun isMobileKeyRequested(
        status: Status,
        isInStay: Boolean,
        stayStatus: StayStatus?,
        mobileKeyStatus: MobileKeyStatus?
    ): Boolean = (status == Status.CHECK_IN_MODIFIABLE || isInStay) &&
        stayStatus == StayStatus.MOBILE_CHECKED_IN &&
        mobileKeyStatus == MobileKeyStatus.KEY_REQUESTED

    /**
     *
     * @param hasGuestSkippedTheDesk: true if guest can skip the desk and proceed to the room directly
     * @param mobileKeyStatus: status of the mobile key
     */
    private fun shouldShowFrontDesk(
        hasGuestSkippedTheDesk: Boolean,
        mobileKeyStatus: MobileKeyStatus?
    ): Boolean = !hasGuestSkippedTheDesk && mobileKeyStatus == MobileKeyStatus.KEY_REQUESTED

    private suspend fun getLateCheckoutUpdates(
        propertyCode: String,
        customerId: String,
        resDetails: ReservationDetails,
        config: ConfigModel?,
        isInStay: Boolean
    ): TripUpdate? {
        val propertyInfo = propertyInfoDao.getPropertyInfo(propertyCode)
        val propertyPolicies = propertyPoliciesDao.propertyPolicies(propertyCode)
        val isLateCheckoutEligible = TripUtils.isLateCheckoutEligible(
            resDetails = resDetails,
            propertyInfo = propertyInfo,
            userRewards = rewardsDao.rewards(customerId),
            config = config
        )

        return if (isLateCheckoutEligible && propertyPolicies != null) {
            val isStandardCheckout = resDetails.isStandardCheckoutTimeSelected(
                propertyPolicies = propertyPolicies,
                dateResolver = dateResolver,
                contentResolver = contentResolver
            )
            val isInStayOrCheckedIn =
                isInStay || resDetails.tripStatus == Status.CHECK_IN_MODIFIABLE
            lateCheckoutUpdate(
                resDetails,
                isInStayOrCheckedIn,
                isStandardCheckout
            )
        } else {
            null
        }
    }

    private fun lateCheckoutUpdate(
        resDetails: ReservationDetails,
        isInStayOrCheckedIn: Boolean,
        isStandardCheckout: Boolean
    ) = when {
        (isInStayOrCheckedIn || resDetails.tripStatus == Status.CHECK_OUT_ELIGIBLE) && isStandardCheckout -> TripUpdate.NOT_REQUESTED_CHECK_OUT_ELIGIBLE
        // LCO was requested during mobile check-in and is granted.
        isInStayOrCheckedIn && resDetails.stayInfo?.isLateCheckoutConfirmed == true -> TripUpdate.GRANTED_CHECK_IN_MODIFIABLE
        // LCO was requested during mobile check-in but not granted yet.
        resDetails.tripStatus == Status.CHECK_IN_MODIFIABLE && resDetails.stayInfo?.hasUserSetCheckOutTime == true -> TripUpdate.REQUESTED_CHECK_IN_MODIFIABLE
        resDetails.tripStatus == Status.CHECK_OUT_ELIGIBLE -> when {
            // LCO was granted to guest
            resDetails.stayInfo?.isLateCheckoutConfirmed == true -> TripUpdate.GRANTED_CHECK_OUT_ELIGIBLE
            // LCO was requested but not granted
            resDetails.stayInfo?.hasUserSetCheckOutTime == true -> TripUpdate.REQUESTED_CHECK_OUT_ELIGIBLE
            else -> null
        }
        // LCO was not requested during mobile check-in
        else -> null
    }

    /**
     * Gets the NUA Status from the local DB
     *
     * @param tripId - the confirmation number for the nua status
     * @return the NUA status as a [TripUpdate]
     */
    private suspend fun getNUAUpdates(tripId: String): TripUpdate? {
        val nuaStatus = nuaStatusDao.getNuaTripStatus(tripId)
        return TripUpdate.forNUATripStatus(nuaStatus?.status)
    }

}
