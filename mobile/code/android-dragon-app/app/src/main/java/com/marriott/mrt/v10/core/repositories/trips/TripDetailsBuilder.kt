package com.marriott.mrt.v10.core.repositories.trips

import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidDttTripDetailsQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.AndroidHotelOpsStay
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.AndroidOrderInfo
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CommerceGuestAddressType
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CommerceOrderByConfirmationNumberInput
import com.marriott.mrt.bonvoy_api.gql.GQLError
import com.marriott.mrt.bonvoy_api.gql.GQLResponse
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.extensions.getOrEmpty
import com.marriott.mrt.core.extensions.getOrFalse
import com.marriott.mrt.core.extensions.getOrTrue
import com.marriott.mrt.core.extensions.orNull
import com.marriott.mrt.core.logging.TLogger
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.v10.core.models.persistence.property.PropertyInfoDao
import com.marriott.mrt.v10.core.models.persistence.property.PropertyPoliciesDao
import com.marriott.mrt.v10.core.networking.graphql_services.services.TripsService
import com.marriott.mrt.v10.core.persistence.daos.config.ConfigDao
import com.marriott.mrt.v10.core.persistence.daos.suite_night.NUAStatusDao
import com.marriott.mrt.v10.core.persistence.daos.trips.TripsDao
import com.marriott.mrt.v10.core.persistence.daos.user.RewardsDao
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModel
import com.marriott.mrt.v10.core.persistence.models.mobile_key.DeviceRegistrationStatus
import com.marriott.mrt.v10.core.persistence.models.mobile_key.MobileKeyStatus
import com.marriott.mrt.v10.core.persistence.models.reservation.RoomAddOn
import com.marriott.mrt.v10.core.persistence.models.trips.ProductRateSource
import com.marriott.mrt.v10.core.persistence.models.trips.ReservationType
import com.marriott.mrt.v10.core.persistence.models.trips.Status
import com.marriott.mrt.v10.core.persistence.models.trips.StayStatus
import com.marriott.mrt.v10.core.persistence.models.trips.StayStatus.Companion.getStayStatus
import com.marriott.mrt.v10.core.persistence.models.trips.Trip
import com.marriott.mrt.v10.core.persistence.models.trips.TripDetailsModel
import com.marriott.mrt.v10.core.persistence.models.trips.TripUpdate
import com.marriott.mrt.v10.core.persistence.models.trips.TripUpdateModel
import com.marriott.mrt.v10.core.persistence.models.trips.TripUpdateType
import com.marriott.mrt.v10.core.persistence.models.trips.TripsCurrencyModel
import com.marriott.mrt.v10.core.persistence.models.trips.TripsPrimaryGuestInfo
import com.marriott.mrt.v10.core.persistence.models.trips.TripsRoomDetailsModel
import com.marriott.mrt.v10.core.persistence.models.trips.isKeyShareSupported
import com.marriott.mrt.v10.core.repositories.mobile_key.MobileKeyRepository
import com.marriott.mrt.v10.core.repositories.mobile_key.builders_legacy.MobileKeyRegistrationType
import com.marriott.mrt.v10.core.repositories.mobile_key.toMobileKeyStatus
import com.marriott.mrt.v10.core.repositories.mobile_key.toMobileKeyVendor
import com.marriott.mrt.v10.core.util.DTTUtils
import com.marriott.mrt.v10.core.util.DTTUtils.UXL_MIGRATION_STATUS_HEADER_KEY
import com.marriott.mrt.v10.core.util.DeviceUtils
import com.marriott.mrt.v10.core.util.GuestInfoUtils.checkGuestInfoString
import com.marriott.mrt.v10.core.util.NetworkExtensions.toApiError
import com.marriott.mrt.v10.core.util.NetworkExtensions.toOptional
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.core.util.gql_fragment_extensions.toAddressTypeCode
import com.marriott.mrt.v10.core.util.gql_fragment_extensions.toRatePrice
import com.marriott.mrt.v10.core.util.gql_fragment_extensions.trips.activeSleepingRooms
import com.marriott.mrt.v10.core.util.gql_fragment_extensions.trips.availableNonRoomProducts
import com.marriott.mrt.v10.core.util.gql_fragment_extensions.trips.deviceRegistrationStatus
import com.marriott.mrt.v10.core.util.gql_fragment_extensions.trips.getInStayMobileKeyEligible
import com.marriott.mrt.v10.core.util.gql_fragment_extensions.trips.getMigratedTripIdsByTripId
import com.marriott.mrt.v10.core.util.gql_fragment_extensions.trips.getTotalPricingList
import com.marriott.mrt.v10.core.util.gql_fragment_extensions.trips.numberOfRooms
import com.marriott.mrt.v10.core.util.gql_fragment_extensions.trips.pointsGrandTotal
import com.marriott.mrt.v10.core.util.gql_fragment_extensions.trips.selectedNonRoomProducts
import com.marriott.mrt.v10.core.util.gql_fragment_extensions.trips.toFeesRatePrices
import com.marriott.mrt.v10.core.util.gql_fragment_extensions.trips.toGuestServices
import com.marriott.mrt.v10.core.util.gql_fragment_extensions.trips.toHousekeepingDetails
import com.marriott.mrt.v10.core.util.gql_fragment_extensions.trips.toParkingOptions
import com.marriott.mrt.v10.core.util.gql_fragment_extensions.trips.toPaymentMethods
import com.marriott.mrt.v10.core.util.gql_fragment_extensions.trips.toProductDetails
import com.marriott.mrt.v10.core.util.gql_fragment_extensions.trips.toRoomAddOns
import com.marriott.mrt.v10.core.util.gql_fragment_extensions.trips.toServiceRequests
import com.marriott.mrt.v10.core.util.gql_fragment_extensions.trips.toSharedKeysList
import com.marriott.mrt.v10.core.util.gql_fragment_extensions.trips.toTrip
import com.marriott.mrt.v10.features.trips.common.extensions.isCheckoutEligibleOrLater
import com.marriott.mrt.v10.features.trips.common.extensions.isEligibleForNRPs
import com.marriott.mrt.v10.features.trips.common.extensions.isStandardCheckoutTimeSelected
import com.marriott.mrt.v10.features.trips.common.extensions.orderTransactionTripId
import com.marriott.mrt.v10.features.trips.common.util.TripUtils
import com.marriott.mrt.v10.features.trips.common.util.TripUtils.isPropertyExcludedForOnity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import javax.inject.Inject

/**
 * Builder responsible for fetching trip details from remote and building [TripDetailsModel].
 */
class TripDetailsBuilder @Inject constructor(
    private val tripsAPIService: TripsService,
    private val mobileKeyRepo: MobileKeyRepository,
    private val propertyInfoDao: PropertyInfoDao,
    private val tripDao: TripsDao,
    private val nuaStatusDao: NUAStatusDao,
    private val configDao: ConfigDao,
    private val rewardsDao: RewardsDao,
    private val propertyPoliciesDao: PropertyPoliciesDao,
    private val dateResolver: MRTDateResolver,
    private val contentResolver: MRTContentResolver
) {
    private val tag: String? by lazy { this.javaClass.name }

    private val keyIssuedAtFormat by lazy {
        dateResolver.getDateFormatterWithTimeZone(
            R.string.DATE_TIME_WITH_TIME_ZONE,
            timeZone = "UTC"
        )
    }

    companion object {
        private val FLIGGY_CREATOR_ID_LIST = listOf("WWWFL", "WWWAP")
        private const val ALTERNATIVE_CURRENCY_INDEX = 1
    }

    /**
     * Fetches trip details and builds a new model object.
     *
     * @param confirmationNumber the confirmation number of the trip.
     * @param customerId - the customer id.
     * @param shouldRegisterMobileKey whether mobile key device registration should be performed, if applicable.
     * @param deviceId the guest's device id.
     * @param existingModel the existing model for this trip.
     */
    suspend fun build(
        confirmationNumber: String,
        customerId: String,
        shouldRegisterMobileKey: Boolean = false,
        propertyCode: String? = null,
        deviceId: String,
        existingModel: TripDetailsModel?
    ): Either<TripDetailsModel, ApiError> = withContext(Dispatchers.IO) {
        TLogger.d(tag, "Fetching trip details for confirmation number: $confirmationNumber...")
        val propertyMigrationStatus = TripUtils.getPropertyCodeMigrationStatus(
            tripId = confirmationNumber,
            propertyCode = propertyCode,
            tripsDao = tripDao
        )
        when (
            val response = fetchTripDetails(
                confirmationNumber = confirmationNumber,
                uxlMigrationStatus = propertyMigrationStatus,
                deviceId = deviceId,
                includeAvailableNRPs = existingModel?.isEligibleForNRPs()
            )
        ) {
            is Either.Success -> {
                val responseMigrationStatus =
                    response.value.headers[UXL_MIGRATION_STATUS_HEADER_KEY]
                var model = response.value.response?.commerce?.order
                    ?.orderByConfirmationNumber?.androidOrderInfo?.let { order ->
                        buildTripDetails(
                            tripId = confirmationNumber,
                            orderInfo = order,
                            customerId = customerId,
                            migrationStatus = responseMigrationStatus,
                            existingModel = existingModel
                        )
                    }
                //TODO check this during MK DTT story
                val registrationStatus = provisionMobileKeyIfNeeded(
                    tripDetails = model,
                    shouldRegisterMobileKey = shouldRegisterMobileKey
                )
                if (shouldRegisterMobileKey) {
                    model = model?.copy(mobileKeyRegistrationStatus = registrationStatus)
                }

                if (model != null) {
                    Either.Success(model)
                } else {
                    val apiError = response.value.toApiError()
                    TLogger.d(tag, "Failed to build trip details: ${apiError.message}")
                    Either.Failure(apiError)
                }
            }

            is Either.Failure -> {
                val apiError = response.reason.toApiError()
                TLogger.d(tag, "Failed to retrieve trip details: ${apiError.message}")
                Either.Failure(apiError)
            }
        }
    }

    /**
     * Fetches trip details and builds a new model object.
     *
     * @param confirmationNumbers the confirmation numbers of the trips to fetch.
     * @param customerId the customer id.
     * @param shouldRegisterMobileKey whether mobile key device registration should be performed, if applicable.
     * @param deviceId the guest's device id.
     * @param existingModels the existing models for trips.
     */
    suspend fun buildList(
        confirmationNumbers: List<String>,
        customerId: String,
        shouldRegisterMobileKey: Boolean = false,
        deviceId: String,
        existingModels: List<TripDetailsModel>?
    ): Either<List<TripDetailsModel>, ApiError> = withContext(Dispatchers.IO) {
        TLogger.d(tag, "Fetching trip details for confirmation numbers: $confirmationNumbers...")
        val tripIdsWithMigrationStatus = confirmationNumbers.associateWith { tripId ->
            val existingModel = existingModels?.firstOrNull { it.confirmationNumber == tripId }
            val propertyMigrationStatus = TripUtils.getPropertyCodeMigrationStatus(
                    tripId = tripId,
                    tripsDao = tripDao
            )
            Pair(propertyMigrationStatus, existingModel)
        }

        val result = getTripDetails(tripIdsWithMigrationStatus, deviceId)
        val apiErrors = result.values.mapNotNull {
            when (it) {
                is Either.Failure -> it.reason.toApiError()
                else -> null
            }
        }

        if (apiErrors.isNotEmpty()) {
            val apiError = apiErrors.first()
            TLogger.d(tag, "Failed to retrieve trip details list: ${apiError.message}")
            Either.Failure(apiError)
        } else {
            var modelList = mapResponseToTripDetailsList(
                responseMap = result,
                customerId = customerId,
                existingModels = existingModels
            )
            modelList = modelList.map { model ->
                val registrationStatus = provisionMobileKeyIfNeeded(model, shouldRegisterMobileKey)
                if (shouldRegisterMobileKey) {
                    // if registration was performed we need to update this model with the new mobileKeyRegistrationStatus
                    model.copy(mobileKeyRegistrationStatus = registrationStatus)
                } else {
                    model
                }
            }
            Either.Success(modelList)
        }
    }

    suspend fun buildFindReservation(
        firstName: String,
        lastName: String,
        confirmationNumber: String,
        checkInDate: String,
        customerId: String,
        existingModel: TripDetailsModel?
    ): Either<Pair<Trip, TripDetailsModel>, ApiError> = withContext(Dispatchers.IO) {
        when (
            val response = tripsAPIService.findReservation(
                firstName = firstName,
                lastName = lastName,
                confirmationNumber = confirmationNumber,
                checkInDate = checkInDate,
                //Only include available NRPs if user is logged and ACRS. No UXL Migration Status, determine MARSHA/ACRS by trip id format.
                includeAvailableNRPs = customerId.isNotEmpty() && !TripUtils.isMarshaTripIdFormat(
                    confirmationNumber
                )
            )
        ) {
            is Either.Success -> {
                val orderInfo =
                    response.value.response?.commerce?.order?.orderByFactor?.androidOrderInfo
                val isReservationCancelled = checkReservationCancelled(
                    listOfReservations = orderInfo?.items,
                    confirmationNumber = confirmationNumber
                )
                if (isReservationCancelled) {
                    Either.Failure(
                        ApiError(
                            contentResolver.getString(
                                R.string.FIND_RESERVATION_RECENTLY_CANCELED_TEXT
                            )
                        )
                    )
                } else {
                    val responseMigrationStatus =
                        response.value.headers[UXL_MIGRATION_STATUS_HEADER_KEY]
                    var trip: Trip? = null
                    var tripDetails: TripDetailsModel? = null
                    orderInfo?.let { order ->
                        trip = order.toTrip(confirmationNumber)
                        tripDetails = buildTripDetails(
                            tripId = trip?.confirmationNumber.orEmpty(),
                            customerId = customerId,
                            orderInfo = order,
                            migrationStatus = responseMigrationStatus,
                            existingModel = existingModel
                        )
                    }
                    if (trip != null && tripDetails != null) {
                        Either.Success(Pair(trip, tripDetails))
                    } else {
                        val apiError = response.value.toApiError()
                        Either.Failure(apiError)
                    }
                }
            }
            is Either.Failure -> {
                val apiError = response.reason.toApiError()
                Either.Failure(apiError)
            }
        }
    }

    /**
     * Maps list of order api results to list of [TripDetailsModel].
     *
     * @param responseMap the list of trip details api results.
     * @param customerId the guest's customer id.
     * @param existingModels the list of existing trip details models.
     */
    private suspend fun mapResponseToTripDetailsList(
        responseMap: Map<String, Either<GQLResponse<AndroidDttTripDetailsQuery.Data>, GQLError>>,
        customerId: String,
        existingModels: List<TripDetailsModel>?
    ): List<TripDetailsModel> = responseMap.mapNotNull { entry ->
        val tripId = entry.key
        when (val either = entry.value) {
            is Either.Success -> {
                val response = either.value
                response.response?.commerce?.order?.orderByConfirmationNumber?.androidOrderInfo?.let {
                    buildTripDetails(
                        tripId = tripId,
                        orderInfo = it,
                        customerId = customerId,
                        migrationStatus = response.headers[UXL_MIGRATION_STATUS_HEADER_KEY],
                        existingModel = existingModels?.firstOrNull { tripDetails ->
                            tripDetails.confirmationNumber == tripId
                        }
                    )
                }
            }

            else -> null
        }
    }

    private suspend fun getTripDetails(
        tripIdToMigrationStatusAndExistingModel: Map<String, Pair<String?, TripDetailsModel?>>,
        deviceId: String
    ): Map<String, Either<GQLResponse<AndroidDttTripDetailsQuery.Data>, GQLError>> =
        coroutineScope {
            val deferredTripDetailsResponses =
                tripIdToMigrationStatusAndExistingModel.mapValues { entry ->
                    val uxlMigrationStatus = entry.value.first
                    val existingModel = entry.value.second
                    async {
                        fetchTripDetails(
                            confirmationNumber = entry.key,
                            uxlMigrationStatus = uxlMigrationStatus,
                            deviceId = deviceId,
                            includeAvailableNRPs = existingModel?.isEligibleForNRPs()
                        )
                    }
                }

            return@coroutineScope deferredTripDetailsResponses.mapValues { it.value.await() }
        }

    /**
     * For efficiency purposes, we're triggering the Mobile Key Registration/Download operations at this point
     * since this is a centralized point where we have all of the information we need regarding the MK status
     * and this is the point where the information is guaranteed to be the latest without relying on the cache
     *
     * @param tripDetails the trip.
     * @param shouldRegisterMobileKey whether device registration should be performed.
     * @return the updated registration status if registration was performed, otherwise the existing [tripDetails] mobileKeyRegistrationStatus value.
     */
    private suspend fun provisionMobileKeyIfNeeded(
        tripDetails: TripDetailsModel?,
        shouldRegisterMobileKey: Boolean
    ): DeviceRegistrationStatus? {
        var registrationStatus = tripDetails?.mobileKeyRegistrationStatus
        if (tripDetails?.mobileKeySupported == true && tripDetails.mobileKeyRegistrationStatus != null) {
            registrationStatus = mobileKeyRepo.provisionMobileKeyIfNeeded(
                tripDetails = tripDetails,
                registrationType = MobileKeyRegistrationType.CHECK_IN,
                skipRegistration = !shouldRegisterMobileKey
            )
        }
        return registrationStatus
    }

    /**
     * Takes in TripOrder, service requests, and existing TripDetails and return a [TripDetailsModel].
     * Executes Mobile Key provisioning if necessary.
     *
     * We allow booking of multiple rooms but all the rooms are of the same type.
     * We can take the primary item to pull the common information.
     * Mobile Key is not currently supported in multi-room reservations.
     *
     * @param orderInfo the order info for the booking
     * @param customerId the guest's customer id.
     * @param existingModel the existing model.
     */
    @Suppress("LongMethod")
    private suspend fun buildTripDetails(
        tripId: String,
        orderInfo: AndroidOrderInfo,
        customerId: String,
        migrationStatus: String?,
        existingModel: TripDetailsModel?
    ): TripDetailsModel? {
        //TODO: The TripDetailsModel should consist of submodels to categorize the data and prevent issues with Detekt (LongMethod) / Code Quality
        val primaryItem =
            orderInfo.items?.firstOrNull { it?.basicInformation?.confirmationNumber == tripId }
                ?: return null

        val primaryItemBasicInfo = primaryItem.basicInformation
        val primaryHotelOps =
            primaryItem.productType?.onCommerceOrderItemProductTypeHotelRoom?.hotelOperations
        val primaryKeyDetails = primaryHotelOps?.digitalKey?.onHotelOpsDigitalKeyDetail
        val primaryHotelOpsStay = primaryHotelOps?.stay?.androidHotelOpsStay
        val serviceRequests =
            primaryHotelOpsStay?.serviceRequests?.androidServiceRequests?.toServiceRequests()
                .orEmpty()
        val guestServices = primaryHotelOpsStay?.stayPropertyFeatures?.firstOrNull()?.guestServices
            ?.androidGuestServices?.toGuestServices().orEmpty()
        val totalPricingList = orderInfo.getTotalPricingList()
        val sleepingRoomSegments = orderInfo.activeSleepingRooms()
        val primaryRoomSegment = sleepingRoomSegments.firstOrNull()
        val nonRoomProductsSelected = primaryItem.selectedNonRoomProducts()
        val nonRoomProductsAvailable = primaryItem.availableNonRoomProducts()

        val creatorId = primaryItemBasicInfo?.creatorId.orEmpty()
        val hasGuestSkippedTheDesk =
            primaryHotelOpsStay?.stayStatus?.reservationStayStatus?.hasGuestSkippedTheDesk.getOrFalse()
        val stayStatus = primaryHotelOpsStay?.stayStatus

        val isLateCheckOutRequestedOrConfirmed =
            primaryHotelOpsStay?.checkIn?.isLateCheckOutRequested.getOrFalse() ||
                primaryHotelOpsStay?.checkIn?.isLateCheckOutConfirmed.getOrFalse()
        val reservationType =
            primaryItem.productType?.onCommerceOrderItemProductTypeHotelRoom?.reservationType

        /**
         * This field represents the requested lateCheckOutTime when a time has been requested,
         * or the property standard checkout time.
         */
        val estimatedTimeOfDeparture = if (isLateCheckOutRequestedOrConfirmed) {
            primaryHotelOpsStay?.checkIn?.lateCheckOutTime?.toString()
        } else {
            primaryHotelOpsStay?.checkOut?.departureTime?.toString()
        }

        var tripDetailsModel = TripDetailsModel(
            confirmationNumber = primaryItemBasicInfo?.confirmationNumber.orEmpty(),
            migratedTripIdByTripId = orderInfo.getMigratedTripIdsByTripId(),
            customerId = customerId,
            status = Status.getTripStatus(
                stayStatus = stayStatus?.reservationStayStatus,
                basicInfo = primaryItemBasicInfo
            ),
            stayStatus = stayStatus?.reservationStayStatus.getStayStatus(),
            lengthOfStay = primaryItemBasicInfo?.lengthOfStay.getOrDefault(1),
            numberOfRooms = orderInfo.numberOfRooms(),
            orderRevisionNumber = orderInfo.orderRevisionNumber,
            reservationRevisionNumber = primaryItem.reservationRevisionNumber,
            sourceOfRate = ProductRateSource.from(
                primaryItemBasicInfo?.sourceOfRate?.rawValue
            ),
            productId = primaryRoomSegment?.product?.onCommerceOrderProductHotelRoom?.id.orEmpty(),
            roomDetails = buildRoomDetailsModel(
                roomAddOns = sleepingRoomSegments.toRoomAddOns(),
                productInfo = primaryRoomSegment?.product,
                primaryKey = primaryKeyDetails?.key,
                primaryHotelOpsStay = primaryHotelOpsStay,
                existingRoomDetails = existingModel?.roomDetails
            ),
            productDetails = primaryRoomSegment?.product?.toProductDetails().orEmpty(),
            primaryGuestInfo = mapResponseToPrimaryGuestInfo(
                primaryGuestInfo = primaryItem.guestList?.onCommerceOrderGuestList?.primaryGuest,
                numberInParty = primaryRoomSegment?.product?.onCommerceOrderProductHotelRoom?.guestCount?.numberInParty,
                childAges = primaryRoomSegment?.product?.onCommerceOrderProductHotelRoom?.guestCount?.childAges.getOrEmpty()
            ),
            cancellationNumber = primaryItemBasicInfo?.cancellationNumber,
            creatorId = creatorId,
            creatorChannelId = primaryItemBasicInfo?.creatorChannelId.orEmpty(),
            isRedemption = primaryItemBasicInfo?.isRedemption.getOrFalse(),
            isCancellable = primaryItemBasicInfo?.isCancellable.getOrFalse(),
            isModifiable = primaryItemBasicInfo?.isModifiable.getOrFalse(),
            isVistana = primaryItemBasicInfo?.isSvoOwner.getOrFalse(),
            isOTA = primaryItemBasicInfo?.isOta.getOrFalse(),
            agentId = primaryItemBasicInfo?.agent?.id.orEmpty(),
            isFliggyReservation = creatorId in FLIGGY_CREATOR_ID_LIST,
            isMobileDiningEnabled = primaryHotelOpsStay?.eligibilityInfo?.isMobileDiningEnabled.getOrFalse(),
            estimatedTimeOfArrival = primaryHotelOpsStay?.checkIn?.estimatedArrivalTime?.toString()
                .orEmpty(),
            estimatedTimeOfDeparture = estimatedTimeOfDeparture.orEmpty(),
            hasUserSetCheckOutTime = primaryHotelOpsStay?.checkIn?.isLateCheckOutRequested.getOrFalse(),
            isLateCheckoutConfirmed = primaryHotelOpsStay?.checkIn?.isLateCheckOutConfirmed.getOrFalse(),
            accertifyTransactionId = primaryItem.paymentTrackingId,
            paymentMethods = primaryItem.paymentMethods?.filterNotNull()?.toPaymentMethods()
                .orEmpty(),
            serviceRequests = serviceRequests,
            guestServices = guestServices,
            parkingOptions = primaryHotelOpsStay?.stayPropertyFeatures?.firstOrNull()
                ?.parkingOptions?.toParkingOptions().orEmpty(),
            currency = TripsCurrencyModel(
                isCurrencyChangeAllowed = primaryHotelOpsStay?.eligibilityInfo?.isCurrencyChangeAllowed.getOrFalse(),
                currencyCode = primaryHotelOpsStay?.currencyOption?.code.orEmpty(),
                altCurrencyCode = primaryHotelOpsStay?.stayPropertyFeatures?.firstOrNull()?.currencyOptions?.getOrNull(
                    ALTERNATIVE_CURRENCY_INDEX
                )?.code
            ),
            isTripMPGLinked = primaryKeyDetails?.key?.isKeyLinkedToDevice.getOrFalse(),
            housekeeping = primaryHotelOpsStay.toHousekeepingDetails(),
            mobileKeySupported = primaryHotelOpsStay?.eligibilityInfo?.canRequestDigitalKey.getOrFalse(),
            mobileKeyRegistrationStatus = primaryHotelOpsStay?.eligibilityInfo?.deviceRegistrationStatus(),
            isInStayMobileKeyEligible = primaryHotelOpsStay?.getInStayMobileKeyEligible()
                .getOrFalse(),
            fees = totalPricingList.toFeesRatePrices(),
            pointsGrandTotal = orderInfo.redemptionDetail?.pointsGrandTotal(),
            grandTotal = orderInfo.totalPricing?.grandTotal?.androidDttMonetaryAmount?.toRatePrice(),
            totalTaxes = orderInfo.totalPricing?.taxes?.androidDttMonetaryAmount?.toRatePrice(),
            isNewServiceRequestAvailable = isNewServiceRequestAvailable(
                existingModel = existingModel,
                serviceRequestSize = serviceRequests.size
            ),
            nonRoomAccessInformation = primaryKeyDetails?.key?.additionalAccessInformation?.mapNotNull {
                it?.name.orEmpty()
            }.getOrEmpty(),
            isKeyShareEligible = primaryKeyDetails?.key?.isEligibleForKeyShare.getOrFalse(),
            maxKeyShareLimit = primaryKeyDetails?.key?.maxSharedDigitalRoomKeys.getOrDefault(),
            sharedKeyTokenExpirationPeriod = primaryKeyDetails?.key?.keyShareTokenValidityPeriod.orEmpty(),
            sharedKeys = primaryKeyDetails?.sharedKeys.toSharedKeysList(),
            isPropertyMigrated = primaryHotelOpsStay?.stayPropertyFeatures?.firstOrNull()
                ?.pmsInfo?.isPropertyMigrated,
            requestedBy = primaryItem.requestedBy,
            nonRoomProductsSelected = nonRoomProductsSelected.getOrEmpty(),
            nonRoomProductsAvailable = nonRoomProductsAvailable.getOrEmpty(),
            miniHotelCode = null, // not used in DTT will removed once 100%
            uxlMigrationStatus = migrationStatus,
            reservationType = ReservationType.getReservationType(reservationType)
        )

        val updates = buildTripUpdates(
            startDate = primaryItemBasicInfo?.startDate?.toString().orEmpty(),
            endDate = primaryItemBasicInfo?.endDate?.toString().orEmpty(),
            propertyCode = primaryItem.property?.onHotel?.id.orEmpty(),
            tripDetails = tripDetailsModel,
            existingModel = existingModel,
            hasGuestSkippedTheDesk = hasGuestSkippedTheDesk
        )
        if (updates.isNotEmpty()) {
            tripDetailsModel = tripDetailsModel.copy(updates = updates)
        }

        return tripDetailsModel
    }

    private fun buildRoomDetailsModel(
        roomAddOns: List<RoomAddOn>,
        productInfo: AndroidOrderInfo.Product?,
        primaryKey: AndroidOrderInfo.Key?,
        primaryHotelOpsStay: AndroidHotelOpsStay?,
        existingRoomDetails: TripsRoomDetailsModel?
    ): TripsRoomDetailsModel {
        val roomDetails = productInfo?.onCommerceOrderProductHotelRoom?.hotelRoomDescriptions
        val roomDirections = primaryHotelOpsStay?.digitalRooms?.firstOrNull()
            ?.directionsToElevatorsFromFrontEntrance

        // Parse digital key issued date time
        val issuedAt = primaryKey?.issuedAt?.toString()?.orNull()
        val issuedTimeMS = issuedAt?.let {
            try {
                // 2025-05-12T18:17:12Z
                keyIssuedAtFormat.parse(it)
            } catch (e: Exception) {
                TLogger.e(tag, "Exception parsing digital key issuedAt: $issuedAt", e)
                null
            }
        }?.time

        return TripsRoomDetailsModel(
            roomName = roomDetails?.name.orEmpty(),
            roomDescription = roomDetails?.description.orEmpty(),
            roomNumber = primaryHotelOpsStay?.digitalRooms?.firstOrNull()
                ?.roomNumber.orEmpty(),
            isRoomNumberHidden = existingRoomDetails?.isRoomNumberHidden.getOrTrue(),
            roomDirections = roomDirections.orEmpty(),
            roomType = productInfo?.onCommerceOrderProductHotelRoom?.basicInformation?.type
                .orEmpty(),
            lockVendor = primaryHotelOpsStay?.digitalKeyInfo?.vendor?.toMobileKeyVendor(),
            keyTimeIssued = issuedTimeMS?.toString(),
            roomAddOns = roomAddOns,
            mobileKeyStatus = primaryKey?.status?.toMobileKeyStatus()
        )
    }

    /**
     * Checks whether any new service requests are available.
     *
     * @param serviceRequestSize current size of service requests
     * @param existingModel existing trip details
     *
     * @returns true if existing trip detail's isNewServiceRequestAvailable is true (means there
     * are already some SRs which are not seen by the user) or if the cached size of the service requests
     * does not match with current service request size.
     */
    private fun isNewServiceRequestAvailable(
        serviceRequestSize: Int?,
        existingModel: TripDetailsModel?
    ): Boolean = existingModel?.let {
        it.isNewServiceRequestAvailable || (it.serviceRequests.size != serviceRequestSize)
    }.getOrFalse()

    /**
     * Determines if the reservation we are looking for is cancelled
     * Important for multi-room bookings to determine if the specific room was a cancelled
     *
     * @param listOfReservations: list of reservations on the given order
     * @param confirmationNumber: confirmation number attached to the reservation we want to find
     * @return true if the reservation has a cancellation number which means it was cancelled
     */
    private fun checkReservationCancelled(
        listOfReservations: List<AndroidOrderInfo.Item?>?,
        confirmationNumber: String
    ): Boolean {
        val reservation = listOfReservations?.firstOrNull {
            it?.basicInformation?.confirmationNumber == confirmationNumber
        }
        return !reservation?.basicInformation?.cancellationNumber.isNullOrEmpty()
    }

    private fun mapResponseToPrimaryGuestInfo(
        primaryGuestInfo: AndroidOrderInfo.PrimaryGuest?,
        numberInParty: Int?,
        childAges: List<Int>?
    ): TripsPrimaryGuestInfo {
        // Use the first address with code "H" to display in the app as the Guest Address
        val guestAddress: AndroidOrderInfo.Address? =
            primaryGuestInfo?.addresses?.firstOrNull { it.type == CommerceGuestAddressType.HOME }
                ?: primaryGuestInfo?.addresses?.firstOrNull()
        val address1 = checkGuestInfoString(guestAddress?.line1.orEmpty())
        val city = checkGuestInfoString(guestAddress?.city.orEmpty())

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
            childAges = childAges.orEmpty()
        )
    }

    private suspend fun buildTripUpdates(
        startDate: String,
        endDate: String,
        propertyCode: String,
        tripDetails: TripDetailsModel,
        existingModel: TripDetailsModel?,
        hasGuestSkippedTheDesk: Boolean
    ): Map<TripUpdateType, TripUpdateModel> {
        val updates = mutableListOf<TripUpdate>()
        val config = configDao.config()
        val isInStay = TripUtils.isInStay(
            startDate = startDate,
            endDate = endDate,
            dateResolver = dateResolver
        )
        val existingUpdates = existingModel?.updates

        //Info
        getInfoTripUpdates(tripDetails)?.let {
            updates += it
        }
        //Mobile Key
        getMobileKeyUpdates(
            propertyCode = propertyCode,
            tripDetails = tripDetails,
            config = config,
            isInStay = TripUtils.isInStayExcludingStartDate(startDate, endDate, dateResolver),
            hasGuestSkippedTheDesk = hasGuestSkippedTheDesk
        )?.let {
            updates += it
        }
        //Late Check Out
        getLateCheckoutUpdates(
            propertyCode = propertyCode,
            tripDetails = tripDetails,
            config = config,
            isInStay = isInStay
        )?.let {
            updates += it
        }
        //Nightly Upgrade Award
        getNUAUpdates(tripDetails.confirmationNumber)?.let {
            updates += it
        }

        val tripUpdateModels = updates.map { newUpdate ->
            existingUpdates?.get(newUpdate.type)?.takeIf {
                it.tripUpdate == newUpdate
            } ?: TripUpdateModel(newUpdate)
        }

        return tripUpdateModels.associateBy { it.tripUpdate.type }
    }

    private fun getInfoTripUpdates(tripDetails: TripDetailsModel): TripUpdate? {
        val isCheckOutModifiable = tripDetails.status == Status.CHECK_OUT_MODIFIABLE
        val isPhysicallyCheckedOut = tripDetails.stayStatus == StayStatus.PHYSICAL_CHECKED_OUT

        return if (isCheckOutModifiable || isPhysicallyCheckedOut) {
            if (tripDetails.isOTA) {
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
        tripDetails: TripDetailsModel,
        config: ConfigModel?,
        isInStay: Boolean,
        hasGuestSkippedTheDesk: Boolean
    ): TripUpdate? {
        val status = tripDetails.status
        val stayStatus = tripDetails.stayStatus
        val onityExclusion = config?.onityExclusionListForMobileKey.orEmpty()
        val mobileKey = mobileKeyRepo.keyForConfirmationNumber(
            tripDetails.orderTransactionTripId()
        )
        val mobileKeyStatus = tripDetails.roomDetails.mobileKeyStatus
        val isPreArrival =
            !isInStay && (status == Status.NONE || status == Status.BOOKED || status == Status.RESERVED)

        return when {
            !tripDetails.mobileKeySupported || !DeviceUtils.hasBluetooth() ||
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

            mobileKeyStatus == MobileKeyStatus.KEY_READY && mobileKey != null && !tripDetails.isCheckoutEligibleOrLater() -> {
                if (tripDetails.isKeyShareSupported()) {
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
        stayStatus: StayStatus,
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
        tripDetails: TripDetailsModel,
        config: ConfigModel?,
        isInStay: Boolean
    ): TripUpdate? {
        val propertyInfo = propertyInfoDao.getPropertyInfo(propertyCode)
        val propertyPolicies = propertyPoliciesDao.propertyPolicies(propertyCode)
        val isLateCheckoutEligible = TripUtils.isLateCheckoutEligible(
            propertyInfo = propertyInfo,
            userRewards = rewardsDao.rewards(tripDetails.customerId),
            config = config,
            tripDetails = tripDetails
        )

        return if (isLateCheckoutEligible && propertyPolicies != null) {
            val isStandardCheckout = tripDetails.isStandardCheckoutTimeSelected(
                propertyPolicies = propertyPolicies,
                dateResolver = dateResolver,
                contentResolver = contentResolver
            )
            val isInStayOrCheckedIn = isInStay || tripDetails.status == Status.CHECK_IN_MODIFIABLE
            lateCheckoutUpdate(
                tripDetails,
                isInStayOrCheckedIn,
                isStandardCheckout
            )
        } else {
            null
        }
    }

    private fun lateCheckoutUpdate(
        tripDetails: TripDetailsModel,
        isInStayOrCheckedIn: Boolean,
        isStandardCheckout: Boolean
    ) = when {
        (isInStayOrCheckedIn || tripDetails.status == Status.CHECK_OUT_ELIGIBLE) && isStandardCheckout -> TripUpdate.NOT_REQUESTED_CHECK_OUT_ELIGIBLE
        // LCO was requested during mobile check-in and is granted.
        isInStayOrCheckedIn && tripDetails.isLateCheckoutConfirmed -> TripUpdate.GRANTED_CHECK_IN_MODIFIABLE
        // LCO was requested during mobile check-in but not granted yet.
        tripDetails.status == Status.CHECK_IN_MODIFIABLE && tripDetails.hasUserSetCheckOutTime -> TripUpdate.REQUESTED_CHECK_IN_MODIFIABLE
        tripDetails.status == Status.CHECK_OUT_ELIGIBLE -> when {
            // LCO was granted to guest
            tripDetails.isLateCheckoutConfirmed -> TripUpdate.GRANTED_CHECK_OUT_ELIGIBLE
            // LCO was requested but not granted
            tripDetails.hasUserSetCheckOutTime -> TripUpdate.REQUESTED_CHECK_OUT_ELIGIBLE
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

    private suspend fun fetchTripDetails(
        confirmationNumber: String,
        uxlMigrationStatus: String?,
        deviceId: String,
        includeAvailableNRPs: Boolean?
    ) = tripsAPIService.fetchTripDetails(
        input = CommerceOrderByConfirmationNumberInput(
            confirmationNumber = confirmationNumber,
            includeSiblingReservations = true.toOptional()
        ),
        uxlMigrationStatus = uxlMigrationStatus,
        deviceId = deviceId,
        //Only include available NRPs when property is ACRS
        includeAvailableNRPs = includeAvailableNRPs ?: (
            DTTUtils.isPropertyACRS(uxlMigrationStatus.orEmpty()) ||
                !TripUtils.isMarshaTripIdFormat(confirmationNumber)
            )
    )

}
