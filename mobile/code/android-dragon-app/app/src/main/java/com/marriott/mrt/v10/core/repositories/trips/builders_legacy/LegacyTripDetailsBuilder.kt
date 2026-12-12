package com.marriott.mrt.v10.core.repositories.trips.builders_legacy

import com.marriott.lockframework.v2.model.MobileKeyVendor
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidGuestServicesAndServiceRequestsQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidTripDetailsQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.CurrencyFields
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.StayFields
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.TripItemFields
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.TripOrder
import com.marriott.mrt.bonvoy_api.gql.GQLResponse
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.extensions.getOrEmpty
import com.marriott.mrt.core.extensions.getOrFalse
import com.marriott.mrt.core.extensions.getOrTrue
import com.marriott.mrt.core.logging.TLogger
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.util.Convert
import com.marriott.mrt.v10.core.models.persistence.property.PropertyInfoDao
import com.marriott.mrt.v10.core.models.persistence.property.PropertyPoliciesDao
import com.marriott.mrt.v10.core.networking.graphql_services.services_legacy.TripsLegacyService
import com.marriott.mrt.v10.core.persistence.daos.config.ConfigDao
import com.marriott.mrt.v10.core.persistence.daos.suite_night.NUAStatusDao
import com.marriott.mrt.v10.core.persistence.daos.user.RewardsDao
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModel
import com.marriott.mrt.v10.core.persistence.models.mobile_key.DeviceRegistrationStatus
import com.marriott.mrt.v10.core.persistence.models.mobile_key.MobileKeyStatus
import com.marriott.mrt.v10.core.persistence.models.reservation.RatePrice
import com.marriott.mrt.v10.core.persistence.models.reservation.RoomAddOn
import com.marriott.mrt.v10.core.persistence.models.trips.GuestServiceModel
import com.marriott.mrt.v10.core.persistence.models.trips.ServiceRequestCategoryType
import com.marriott.mrt.v10.core.persistence.models.trips.ServiceRequestModel
import com.marriott.mrt.v10.core.persistence.models.trips.Status
import com.marriott.mrt.v10.core.persistence.models.trips.StayStatus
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
import com.marriott.mrt.v10.core.util.DateUtils
import com.marriott.mrt.v10.core.util.DeviceUtils
import com.marriott.mrt.v10.core.util.GuestInfoUtils
import com.marriott.mrt.v10.core.util.NetworkExtensions.toApiError
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.core.util.gql_fragment_extensions.trips.activeItems
import com.marriott.mrt.v10.core.util.gql_fragment_extensions.trips.childrenAges
import com.marriott.mrt.v10.core.util.gql_fragment_extensions.trips.deviceRegistrationStatus
import com.marriott.mrt.v10.core.util.gql_fragment_extensions.trips.getStayFields
import com.marriott.mrt.v10.core.util.gql_fragment_extensions.trips.isCancelledReservation
import com.marriott.mrt.v10.core.util.gql_fragment_extensions.trips.localeSubtotal
import com.marriott.mrt.v10.core.util.gql_fragment_extensions.trips.originSubtotal
import com.marriott.mrt.v10.core.util.gql_fragment_extensions.trips.pointsGrandTotal
import com.marriott.mrt.v10.core.util.gql_fragment_extensions.trips.toFeesRatePrices
import com.marriott.mrt.v10.core.util.gql_fragment_extensions.trips.toGuestService
import com.marriott.mrt.v10.core.util.gql_fragment_extensions.trips.toHousekeepingDetails
import com.marriott.mrt.v10.core.util.gql_fragment_extensions.trips.toParkingOptions
import com.marriott.mrt.v10.core.util.gql_fragment_extensions.trips.toPaymentMethod
import com.marriott.mrt.v10.core.util.gql_fragment_extensions.trips.toProductDetails
import com.marriott.mrt.v10.core.util.gql_fragment_extensions.trips.toRoomAddOns
import com.marriott.mrt.v10.core.util.gql_fragment_extensions.trips.toServiceRequest
import com.marriott.mrt.v10.core.util.gql_fragment_extensions.trips.toSharedKeysList
import com.marriott.mrt.v10.core.util.gql_fragment_extensions.trips.toTotalTaxRatePrice
import com.marriott.mrt.v10.core.util.gql_fragment_extensions.trips.toTrip
import com.marriott.mrt.v10.features.trips.common.extensions.isCheckoutEligibleOrLater
import com.marriott.mrt.v10.features.trips.common.extensions.isStandardCheckoutTimeSelected
import com.marriott.mrt.v10.features.trips.common.util.TripUtils
import com.marriott.mrt.v10.features.trips.common.util.TripUtils.isPropertyExcludedForOnity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.withContext
import javax.inject.Inject

/**
 * Builder responsible for fetching trip details from remote and building [TripDetailsModel].
 */
@Deprecated("Use the TripDetailsBuilder outside of the builders_legacy package")
class LegacyTripDetailsBuilder @Inject constructor(
        private val tripsAPIService: TripsLegacyService,
        private val mobileKeyRepo: MobileKeyRepository,
        private val propertyInfoDao: PropertyInfoDao,
        private val nuaStatusDao: NUAStatusDao,
        private val configDao: ConfigDao,
        private val rewardsDao: RewardsDao,
        private val propertyPoliciesDao: PropertyPoliciesDao,
        private val dateResolver: MRTDateResolver,
        private val contentResolver: MRTContentResolver
) {
    private val tag: String? by lazy { this.javaClass.name }

    companion object {
        private const val ROOM_INFORMATION_LOCK_VENDOR: String = "lockVendor"
        private const val ROOM_INFORMATION_DIRECTIONS: String = "direction"
        private const val ROOM_INFORMATION_KEY_ISSUED_TIMESTAMP: String = "keyIssuedTimestamp"
        private const val ROOM_INFORMATION_ROOM_NUMBER: String = "room"
        private const val SPLIT_RESERVATION_CODE = "S5"

        // The reservation creator ids used to identify a fliggy reservation.
        private val FLIGGY_CREATOR_ID_LIST = listOf("WWWFL", "WWWAP")
        const val HOME_ADDRESS_TYPE_CODE = "H"
    }

    /**
     * Fetches trip details and builds a new model object.
     *
     * @param confirmationNumbers the confirmation numbers of the trips to fetch.
     * @param customerId the customer id.
     * @param deviceId the device id for MPG.
     * @param shouldRegisterMobileKey whether mobile key device registration should be performed, if applicable.
     * @param existingModels the existing models for trips.
     */
    suspend fun buildList(
            confirmationNumbers: List<String>,
            customerId: String,
            deviceId: String,
            shouldRegisterMobileKey: Boolean = false,
            existingModels: List<TripDetailsModel>?
    ): Either<List<TripDetailsModel>, ApiError> = withContext(Dispatchers.IO) {
        TLogger.d(tag, "Fetching trip details for confirmation numbers: $confirmationNumbers...")
        val result = getTripDetails(deviceId = deviceId, confirmationNumbers = confirmationNumbers)
        val apiErrors = result.second

        if (apiErrors.isNotEmpty()) {
            val apiError = apiErrors.first()
            TLogger.d(tag, "Failed to retrieve trip details list: ${apiError.message}")
            Either.Failure(apiError)
        } else {
            val detailsResponse = result.first

            var modelList = mapResponseToTripDetailsList(
                    response = detailsResponse,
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

            if (modelList.isEmpty()) {
                val apiError = detailsResponse.firstOrNull { it.hasError }?.toApiError()
                TLogger.d(tag, "Failed to build trip details list: ${apiError?.message}")
                Either.Failure(apiError ?: ApiError("Failed to build trip details list"))
            } else {
                Either.Success(modelList)
            }
        }
    }

    private suspend fun getTripDetails(
            deviceId: String,
            confirmationNumbers: List<String>
    ): Pair<List<GQLResponse<AndroidTripDetailsQuery.Data>>, List<ApiError>> =
            withContext(Dispatchers.IO) {
                // The list of deferred trip book details responses
                val tripDetailsResponsesAsync = confirmationNumbers.map { confirmationNumber ->
                    async {
                        tripsAPIService.fetchTripDetails(
                                confirmationNumber = confirmationNumber,
                                deviceId = deviceId
                        )
                    }
                }

                val responses = tripDetailsResponsesAsync.awaitAll()
                val tripDetailsList = mutableListOf<GQLResponse<AndroidTripDetailsQuery.Data>>()
                val apiErrors = mutableListOf<ApiError>()

                // check for api errors
                responses.forEach { either ->
                    when (either) {
                        is Either.Success -> {
                            // At this point the response could contain an error(s)
                            // check response.value.error if further error handling is required.
                            tripDetailsList += either.value
                        }

                        is Either.Failure -> {
                            // the request failed
                            val errorMessage = either.reason.errors?.firstOrNull()?.message
                            apiErrors += ApiError(errorMessage)
                        }
                    }
                }

                return@withContext Pair(tripDetailsList, apiErrors)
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
     * Fetches trip details and builds a new model object.
     *
     * @param confirmationNumber the confirmation number of the trip.
     * @param customerId - the customer id.
     * @param deviceId - the device id for MPG.
     * @param shouldRegisterMobileKey whether mobile key device registration should be performed, if applicable.
     * @param existingModel the existing model for this trip.
     */
    suspend fun build(
            confirmationNumber: String,
            customerId: String,
            deviceId: String,
            shouldRegisterMobileKey: Boolean = false,
            existingModel: TripDetailsModel?
    ): Either<TripDetailsModel, ApiError> = withContext(Dispatchers.IO) {
        TLogger.d(tag, "Fetching trip details for confirmation number: $confirmationNumber...")
        when (
            val response = tripsAPIService.fetchTripDetails(
                    confirmationNumber = confirmationNumber,
                    deviceId = deviceId
            )
        ) {
            is Either.Success -> {
                val tripOrder = response.value.response?.order?.tripOrder
                val basicInfo = tripOrder?.items?.firstOrNull()?.tripItemFields?.basicInformation
                val guestServicesAndServiceRequests = getGuestServicesAndServiceItemsForActiveStay(
                        tripId = confirmationNumber,
                        basicInfo = basicInfo
                )

                var model = tripOrder?.let { order ->
                    buildTripDetails(
                            order = order,
                            guestServicesAndServiceRequests = guestServicesAndServiceRequests,
                            customerId = customerId,
                            existingModel = existingModel
                    )
                }

                val registrationStatus = provisionMobileKeyIfNeeded(
                        tripDetails = model,
                        shouldRegisterMobileKey = shouldRegisterMobileKey
                )
                if (shouldRegisterMobileKey) {
                    model = model?.copy(mobileKeyRegistrationStatus = registrationStatus)
                }

                // At this point the response could contain an error(s)
                // check response.value.error if further error handling is required.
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
     * Maps list of order api results to list of [TripDetailsModel].
     *
     * @param response the list of trip details api results.
     * @param customerId the guest's customer id.
     * @param existingModels the list of existing trip details models.
     */
    private suspend fun mapResponseToTripDetailsList(
            response: List<GQLResponse<AndroidTripDetailsQuery.Data>>,
            customerId: String,
            existingModels: List<TripDetailsModel>?
    ): List<TripDetailsModel> {
        val guestServicesAndServiceRequestsMap = fetchGuestServicesAndServiceRequests(response)
        return response.mapNotNull { tripDetailsResponse ->
            tripDetailsResponse.response?.order?.tripOrder?.let { order ->
                val tripId = order.id
                buildTripDetails(
                        order = order,
                        guestServicesAndServiceRequests = guestServicesAndServiceRequestsMap[tripId],
                        customerId = customerId,
                        existingModel = existingModels?.find { (confirmationNumber) ->
                            confirmationNumber == tripId
                        }
                )
            }
        }
    }

    private suspend fun getGuestServicesAndServiceItemsForActiveStay(
            tripId: String,
            basicInfo: TripItemFields.BasicInformation?
    ): List<AndroidGuestServicesAndServiceRequestsQuery.Item>? {
        val startDate = basicInfo?.tripsBasicInformationFields?.startDate?.toString()
        val endDate = basicInfo?.tripsBasicInformationFields?.endDate?.toString()

        // Check if we need to fetch guest services and service requests
        return if (!startDate.isNullOrEmpty() &&
                !endDate.isNullOrEmpty() &&
            DateUtils.isActiveTrip(
                    dateResolver.genericDateParse(startDate),
                    dateResolver.genericDateParse(endDate)
            )
        ) {
            when (
                val result = tripsAPIService.fetchGuestServicesAndServiceRequests(
                        confirmationNumber = tripId
                )
            ) {
                is Either.Success -> {
                    result.value.response?.order?.items?.filterNotNull().orEmpty()
                }

                is Either.Failure -> null
            }
        } else {
            null
        }
    }

    /**
     * Fetches the guest services and service requests for the provided trip ids.
     */
    private suspend fun fetchGuestServicesAndServiceRequests(
            tripDetailsData: List<GQLResponse<AndroidTripDetailsQuery.Data>>
    ): Map<String, List<AndroidGuestServicesAndServiceRequestsQuery.Item>> = withContext(
            Dispatchers.IO
    ) {
        tripDetailsData.map { data ->
            async {
                val tripOrder = data.response?.order?.tripOrder
                val tripId = tripOrder?.id.orEmpty()
                val basicInfo = tripOrder?.items?.firstOrNull()?.tripItemFields?.basicInformation
                getGuestServicesAndServiceItemsForActiveStay(
                        tripOrder?.id.orEmpty(),
                    basicInfo
                )?.let {
                    tripId to it
                }
            }
        }.awaitAll().filterNotNull().associate { it }
    }

    /**
     * Takes in TripOrder, service requests, and existing TripDetails and return a [TripDetailsModel].
     * Executes Mobile Key provisioning if necessary.
     *
     * @param order the order associated with the trip
     * @param guestServicesAndServiceRequests the guest services and services requests api result.
     * @param customerId the guest's customer id.
     * @param existingModel the existing model.
     */
    @Suppress("LongMethod")
    private suspend fun buildTripDetails(
            order: TripOrder,
            guestServicesAndServiceRequests: List<AndroidGuestServicesAndServiceRequestsQuery.Item>?,
            customerId: String,
            existingModel: TripDetailsModel?
    ): TripDetailsModel? {
        //TODO: The TripDetailsModel should consist of submodels to categorize the data and prevent issues with Detekt (LongMethod) / Code Quality
        /**
         * In the app, we allow booking of multiple rooms but all the rooms are of the same type.
         * We can take the primary item to pull the common information. (The first non cancelled item)
         * Mobile Key is not currently supported in multi-room reservations.
         */
        val primaryItem = order.items?.firstOrNull {
            it?.tripItemFields?.basicInformation?.tripsBasicInformationFields?.cancellationNumber.isNullOrEmpty()
        } ?: return null
        val primaryItemBasicInfo = primaryItem.tripItemFields.basicInformation
        val primaryItemStay = primaryItem.getStayFields()
        val isSplitReservation =
                primaryItem.tripItemFields.addOns?.any { it?.id == SPLIT_RESERVATION_CODE }
                        .getOrFalse()

        val totalPricingList: List<TripItemFields.TotalPricing>?
        val numberOfRooms: Int?
        val productInfo: TripItemFields.Product?
        //Consider only primaryItem if it is a split reservation
        //Occurring mostly after cancelling a room in MRB. The remaining reservations will be independent
        //and shown separately in Current Trips
        if (isSplitReservation) {
            numberOfRooms = primaryItem.tripItemFields.quantity.getOrDefault(1)
            totalPricingList = listOfNotNull(primaryItem.tripItemFields.totalPricing)
            productInfo = primaryItem.tripItemFields.product
        } else {
            val activeItems = order.activeItems()
            numberOfRooms =
                    activeItems?.sumOf { item -> item?.tripItemFields?.quantity.getOrDefault(1) }
            totalPricingList = activeItems?.mapNotNull { it?.tripItemFields?.totalPricing }
            productInfo =
                    activeItems?.firstOrNull { it?.tripItemFields?.product != null }?.tripItemFields?.product
        }
        val serviceRequests =
                guestServicesAndServiceRequests?.firstOrNull()?.serviceRequests?.toServiceRequests(
                        existingModel = existingModel?.serviceRequests
                ).orEmpty()

        val guestServices = guestServicesAndServiceRequests?.firstOrNull()?.guestServices

        val creatorId = primaryItemBasicInfo?.creatorId.getOrDefault(existingModel?.creatorId)

        val isMultiRoomRedemption =
                numberOfRooms.getOrDefault() > 1 && primaryItemBasicInfo?.isRedemption == true

        val paymentMethods =
                primaryItem.tripItemFields.paymentMethods?.mapNotNull { it?.toPaymentMethod() }
                        .orEmpty()

        var tripDetailsModel = TripDetailsModel(
                confirmationNumber = order.id,
                customerId = customerId,
                status = Status.from(
                        apiValue = primaryItemStay?.status?.codeDescriptionFields?.code
                                .getOrDefault(existingModel?.status?.value)
                ),
                stayStatus = StayStatus.from(
                        apiValue = primaryItemStay?.stayStatus?.codeDescriptionFields?.code
                                .getOrDefault(existingModel?.stayStatus?.value)
                ),
                lengthOfStay = primaryItemBasicInfo?.lengthOfStay.getOrDefault(
                        existingModel?.lengthOfStay.getOrDefault(1)
                ),
                numberOfRooms = if (isSplitReservation) {
                    1
                } else {
                    numberOfRooms.getOrDefault(
                        existingModel?.numberOfRooms
                )
                },
                productId = productInfo?.id.orEmpty(),
                roomDetails = buildRoomDetailsModel(
                        roomAddOns = primaryItem.tripItemFields.addOns.toRoomAddOns(),
                        productInfo = productInfo,
                        primaryItemStay = primaryItemStay,
                        existingRoomDetails = existingModel?.roomDetails
                ),
                productDetails = productInfo?.toProductDetails(existingModel?.productDetails)
                        .orEmpty(),
                primaryGuestInfo = mapResponseToPrimaryGuestInfo(
                        primaryGuestInfo = primaryItem.tripItemFields.guests?.firstOrNull(),
                        numberInParty = primaryItem.tripItemFields.totalPricing?.numberInParty,
                        childAges = totalPricingList?.childrenAges(),
                        existingModel = existingModel?.primaryGuestInfo
                ),
                cancellationNumber = primaryItemBasicInfo?.tripsBasicInformationFields?.cancellationNumber
                        .getOrDefault(existingModel?.cancellationNumber),
                creatorId = creatorId,
                creatorChannelId = primaryItemBasicInfo?.creatorChannelId.getOrDefault(
                        existingModel?.creatorChannelId
                ),
                isRedemption = primaryItemBasicInfo?.isRedemption.getOrDefault(
                        existingModel?.isRedemption
                ),
                isCancellable = primaryItemBasicInfo?.isCancellable.getOrDefault(
                        existingModel?.isCancellable
                ),
                isModifiable = primaryItemBasicInfo?.isModifiable.getOrDefault(
                        existingModel?.isModifiable
                ),
                isVistana = primaryItemBasicInfo?.svoOwner.getOrDefault(existingModel?.isVistana),
                isOTA = primaryItemBasicInfo?.isOTA.getOrDefault(existingModel?.isOTA),
                agentId = primaryItemBasicInfo?.agent?.id.getOrDefault(existingModel?.agentId),
                isFliggyReservation = creatorId in FLIGGY_CREATOR_ID_LIST,
                isMobileDiningEnabled = primaryItemStay?.mobileDiningEnabled
                        .getOrDefault(existingModel?.isMobileDiningEnabled),
                estimatedTimeOfArrival = primaryItemStay?.estimatedTimeOfArrival?.toString()
                        .getOrDefault(existingModel?.estimatedTimeOfArrival),
                estimatedTimeOfDeparture = primaryItemStay?.estimatedTimeOfDeparture?.toString()
                        .getOrDefault(existingModel?.estimatedTimeOfDeparture),
                hasUserSetCheckOutTime = primaryItemStay?.hasUserSetCheckOutTime
                        .getOrDefault(existingModel?.hasUserSetCheckOutTime),
                isLateCheckoutConfirmed = primaryItemStay?.isLateCheckoutConfirmed
                        .getOrDefault(existingModel?.isLateCheckoutConfirmed),
                accertifyTransactionId = primaryItem.accertifyTransactionId,
                paymentMethods = paymentMethods,
                serviceRequests = serviceRequests,
                guestServices = guestServices.toGuestServices(
                        existingModel = existingModel?.guestServices
                ),
                parkingOptions = primaryItemStay?.parkingOptions?.filterNotNull()
                        .toParkingOptions(existingModelList = existingModel?.parkingOptions),
                currency = TripsCurrencyModel(
                        // This is null as this field doesn't exist in the legacy definition of a property
                        isCurrencyChangeAllowed = null,
                        currencyCode = primaryItemStay?.currencyOption?.codeDescriptionFields?.code
                                .getOrDefault(existingModel?.currency?.currencyCode),
                        altCurrencyCode = primaryItemStay?.altPropertyCurrencyOption
                                ?.codeDescriptionFields?.code.getOrDefault(
                                    existingModel?.currency?.altCurrencyCode
                                )
                ),
                isTripMPGLinked = primaryItemStay?.deviceLinked.getOrDefault(
                        existingModel?.isTripMPGLinked
                ),
                housekeeping = primaryItemStay?.housekeeping.toHousekeepingDetails(
                        existingModel?.housekeeping
                ),
                mobileKeySupported = primaryItemStay?.digitalKeyEnabled.getOrDefault(
                        existingModel?.mobileKeySupported
                ),
                mobileKeyRegistrationStatus = primaryItemStay?.deviceRegistrationStatus(),
                isInStayMobileKeyEligible = primaryItemStay?.inStayMobileKeyEligible
                        .getOrDefault(existingModel?.isInStayMobileKeyEligible),
                fees = totalPricingList?.toFeesRatePrices(),
                pointsGrandTotal = order.pointsGrandTotal(
                        isMultiRoomRedemption,
                    isSplitReservation
                ),
                grandTotal = getGrandTotal(
                        originSubtotal = totalPricingList?.originSubtotal(),
                        localeSubtotal = totalPricingList?.localeSubtotal()
                ),
                totalTaxes = totalPricingList?.toTotalTaxRatePrice(),
                isNewServiceRequestAvailable = isNewServiceRequestAvailable(
                        existingModel = existingModel,
                        serviceRequestSize = serviceRequests.size
                ),
                nonRoomAccessInformation = primaryItemStay?.nonRoomAccessInformation.getOrEmpty(),
                isKeyShareEligible = primaryItemStay?.isKeyShareEligible.getOrFalse(),
                maxKeyShareLimit = primaryItemStay?.maxKeyShareLimit?.toIntOrNull().getOrDefault(),
                sharedKeyTokenExpirationPeriod = primaryItemStay?.sharedKeyTokenExpirationPeriod.orEmpty(),
                sharedKeys = primaryItem.getStayFields()?.sharedKeyInformation.toSharedKeysList(),
                // This is null as this field doesn't exist in the legacy definition of a property
                isPropertyMigrated = null,
                nonRoomProductsSelected = emptyList(),
                nonRoomProductsAvailable = emptyList(),
                requestedBy = primaryItem.requestedBy,
                miniHotelCode = primaryItem.tripItemFields.product?.onHotelRoom?.rateDetails?.firstOrNull()?.miniHotelCode,
                reservationType = null // only for DTT
        )

        val updates = buildTripUpdates(
                startDate = primaryItemBasicInfo?.tripsBasicInformationFields?.startDate?.toString().orEmpty(),
                endDate = primaryItemBasicInfo?.tripsBasicInformationFields?.endDate?.toString().orEmpty(),
                propertyCode = primaryItem.tripItemFields.property?.id.orEmpty(),
                tripDetails = tripDetailsModel,
                existingModel = existingModel
        )

        if (updates.isNotEmpty()) {
            tripDetailsModel = tripDetailsModel.copy(updates = updates)
        }

        return tripDetailsModel
    }

    private fun buildRoomDetailsModel(
            roomAddOns: List<RoomAddOn>,
            productInfo: TripItemFields.Product?,
            primaryItemStay: StayFields?,
            existingRoomDetails: TripsRoomDetailsModel?,

            ): TripsRoomDetailsModel {
        val roomDetails = productInfo?.onHotelRoom?.descriptions
        val lockVendor = primaryItemStay?.roomInformation?.firstOrNull { keyValue ->
            keyValue?.key?.codeDescriptionFields?.code == ROOM_INFORMATION_LOCK_VENDOR
        }?.value.getOrDefault(existingRoomDetails?.lockVendor?.vendorName)
        val mobileKeyStatus = primaryItemStay?.digitalKeyStatus
                ?.codeDescriptionFields?.code.getOrDefault(existingRoomDetails?.mobileKeyStatus?.value)
        val keyIssuedTimestamp = primaryItemStay?.roomInformation?.firstOrNull { keyValue ->
            keyValue?.key?.codeDescriptionFields?.code == ROOM_INFORMATION_KEY_ISSUED_TIMESTAMP
        }
        val roomNumber = primaryItemStay?.roomInformation?.firstOrNull { keyValue ->
            keyValue?.key?.codeDescriptionFields?.code == ROOM_INFORMATION_ROOM_NUMBER
        }
        val roomDirections = primaryItemStay?.roomInformation?.firstOrNull { keyValue ->
            keyValue?.key?.codeDescriptionFields?.code == ROOM_INFORMATION_DIRECTIONS
        }

        return TripsRoomDetailsModel(
                roomName = roomDetails?.name.getOrDefault(existingRoomDetails?.roomName),
                roomDescription = roomDetails?.description.getOrDefault(
                        existingRoomDetails?.roomDescription
                ),
                roomNumber = roomNumber?.value.getOrDefault(existingRoomDetails?.roomNumber),
                isRoomNumberHidden = existingRoomDetails?.isRoomNumberHidden.getOrTrue(),
                roomDirections = roomDirections?.value.getOrDefault(
                        existingRoomDetails?.roomDirections
                ),
                roomType = productInfo?.onHotelRoom?.basicInformation?.type
                        .getOrDefault(existingRoomDetails?.roomType),
                lockVendor = MobileKeyVendor.from(name = lockVendor),
                keyTimeIssued = keyIssuedTimestamp?.value.getOrDefault(
                        existingRoomDetails?.keyTimeIssued
                ),
                roomAddOns = roomAddOns,
                mobileKeyStatus = MobileKeyStatus.from(apiValue = mobileKeyStatus)
        )
    }

    private fun getGrandTotal(originSubtotal: CurrencyFields?, localeSubtotal: CurrencyFields?) =
            RatePrice(
                    originCurrency = originSubtotal?.currency.orEmpty(),
                    localCurrency = localeSubtotal?.currency.orEmpty(),
                    originValue = Convert.formatToDecimalPlaces(
                            originSubtotal?.value?.toDouble(),
                            originSubtotal?.valueDecimalPoint
                    ),
                    localValue = Convert.formatToDecimalPlaces(
                            localeSubtotal?.value?.toDouble(),
                            localeSubtotal?.valueDecimalPoint
                    )
            )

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
    } ?: false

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
                    checkInDate = checkInDate
            )
        ) {
            is Either.Success -> {
                val tripOrder = response.value.response?.orderByOrderId?.tripOrder
                if (tripOrder.isCancelledReservation(existingModel)) {
                    TLogger.d(tag, "This reservation is already Cancelled.")
                    Either.Failure(
                            ApiError(
                                    contentResolver.getString(
                                            R.string.FIND_RESERVATION_RECENTLY_CANCELED_TEXT
                                    )
                            )
                    )
                } else {
                    var trip: Trip? = null
                    var tripDetails: TripDetailsModel? = null
                    tripOrder?.let { order ->
                        trip = order.toTrip()
                        tripDetails = buildTripDetails(
                                customerId = customerId,
                                order = order,
                                guestServicesAndServiceRequests = null,
                                existingModel = existingModel
                        )
                    }

                    if (trip != null && tripDetails != null) {
                        Either.Success(Pair(trip!!, tripDetails!!))
                    } else {
                        val apiError = response.value.toApiError()
                        TLogger.d(
                                tag,
                                "Failed to build trip details from FindMyReservationQuery: ${apiError.message}"
                        )
                        Either.Failure(apiError)
                    }
                }
            }

            is Either.Failure -> {
                val apiError = response.reason.toApiError()
                TLogger.d(
                        tag,
                        "Failed to retrieve trip details from FindMyReservationQuery: ${apiError.message}"
                )
                Either.Failure(apiError)
            }
        }
    }

    private fun mapResponseToPrimaryGuestInfo(
            primaryGuestInfo: TripItemFields.Guest?,
            numberInParty: Int?,
            childAges: List<Int>?,
            existingModel: TripsPrimaryGuestInfo?
    ): TripsPrimaryGuestInfo {
        // Use the first address with code "H" to display in the app as the Guest Address
        val guestAddress: TripItemFields.Address? =
                primaryGuestInfo?.primaryGuest?.addresses?.firstOrNull { it?.type?.code == HOME_ADDRESS_TYPE_CODE }
                        ?: primaryGuestInfo?.primaryGuest?.addresses?.firstOrNull()
        val address1 = GuestInfoUtils.checkGuestInfoString(
                guestAddress?.line1.getOrDefault(existingModel?.addressLine1)
        )
        val city = GuestInfoUtils.checkGuestInfoString(
                guestAddress?.city.getOrDefault(existingModel?.city)
        )

        return TripsPrimaryGuestInfo(
                emailAddress = primaryGuestInfo?.primaryGuest?.emails
                        ?.firstOrNull()?.address.getOrDefault(existingModel?.emailAddress),
                firstName = primaryGuestInfo?.primaryGuest?.name?.givenName.getOrDefault(
                        existingModel?.firstName
                ),
                lastName = primaryGuestInfo?.primaryGuest?.name?.surname.getOrDefault(
                        existingModel?.lastName
                ),
                phoneNumber = primaryGuestInfo?.primaryGuest?.phones
                        ?.firstOrNull()?.number.getOrDefault(existingModel?.phoneNumber),
                numberInParty = numberInParty.getOrDefault(existingModel?.numberInParty),
                countryCode = guestAddress?.country?.codeDescriptionFields?.code.getOrDefault(),
                country = primaryGuestInfo?.primaryGuest?.addresses?.firstOrNull()
                        ?.country?.codeDescriptionFields?.description.getOrDefault(
                                existingModel?.country
                        ),
                addressLine1 = address1,
                addressLine2 = guestAddress?.line2.getOrDefault(existingModel?.addressLine2),
                city = city,
                stateProvince = guestAddress?.stateProvince.getOrDefault(
                        existingModel?.stateProvince
                ),
                postalCode = guestAddress?.postalCode.getOrDefault(existingModel?.postalCode),
                addressTypeCode = primaryGuestInfo?.primaryGuest?.addresses
                        ?.firstOrNull()?.type?.code.getOrDefault(existingModel?.addressTypeCode),
                childAges = childAges ?: existingModel?.childAges.orEmpty()
        )
    }

    private suspend fun buildTripUpdates(
            startDate: String,
            endDate: String,
            propertyCode: String,
            tripDetails: TripDetailsModel,
            existingModel: TripDetailsModel?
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
        getMobileKeyUpdates(propertyCode, tripDetails, config, isInStay)?.let {
            updates += it
        }
        //Late Check Out
        getLateCheckoutUpdates(propertyCode, tripDetails, config, isInStay)?.let {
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

    private fun getInfoTripUpdates(tripDetails: TripDetailsModel): TripUpdate? = when {
        (
                tripDetails.status == Status.CHECK_OUT_MODIFIABLE ||
                        tripDetails.stayStatus == StayStatus.PHYSICAL_CHECKED_OUT
                ) &&
                tripDetails.isOTA -> TripUpdate.THANKS_FOR_STAYING_OTA

        tripDetails.status == Status.CHECK_OUT_MODIFIABLE ||
                tripDetails.stayStatus == StayStatus.PHYSICAL_CHECKED_OUT -> TripUpdate.THANKS_FOR_STAYING

        else -> null
    }

    private suspend fun getMobileKeyUpdates(
            propertyCode: String,
            tripDetails: TripDetailsModel,
            config: ConfigModel?,
            isInStay: Boolean
    ): TripUpdate? {
        val status = tripDetails.status
        val stayStatus = tripDetails.stayStatus
        val onityExclusion = config?.onityExclusionListForMobileKey.orEmpty()
        val mobileKey = mobileKeyRepo.keyForConfirmationNumber(tripDetails.confirmationNumber)
        val mobileKeyStatus = tripDetails.roomDetails.mobileKeyStatus
        val isPreArrival = !isInStay && (status == Status.NONE || status == Status.BOOKED || status == Status.RESERVED)

        return when {
            !tripDetails.mobileKeySupported || !DeviceUtils.hasBluetooth() ||
                    propertyCode.isPropertyExcludedForOnity(onityExclusion) -> null

            (isPreArrival || status == Status.CHECK_IN_ELIGIBLE) &&
                    stayStatus != StayStatus.PHYSICAL_CHECKED_IN -> TripUpdate.LEARN_MORE

            isMobileKeyRequested(
               isInStay = isInStay,
                              status = status,
                              stayStatus = stayStatus,
                              mobileKeyStatus = mobileKeyStatus
           ) -> TripUpdate.REQUESTED_MOBILE_KEY

            shouldShowFrontDesk(
                    isInStay = isInStay,
                    status = status,
                    stayStatus = stayStatus,
                    mobileKeyStatus = mobileKeyStatus
            ) -> TripUpdate.FRONT_DESK

            mobileKeyStatus == MobileKeyStatus.KEY_READY &&
                    mobileKey != null &&
                    !tripDetails.isCheckoutEligibleOrLater() -> {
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
    ): Boolean = (
            (status == Status.CHECK_IN_MODIFIABLE || isInStay) &&
                    stayStatus == StayStatus.MOBILE_CHECKED_IN &&
                    mobileKeyStatus == MobileKeyStatus.KEY_REQUESTED
            )

    private fun shouldShowFrontDesk(
            status: Status,
            isInStay: Boolean,
            stayStatus: StayStatus,
            mobileKeyStatus: MobileKeyStatus?
    ): Boolean = (
            (status == Status.CHECK_IN_MODIFIABLE || isInStay) &&
                    stayStatus == StayStatus.PHYSICAL_CHECKED_IN &&
                    mobileKeyStatus == MobileKeyStatus.KEY_REQUESTED
            )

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
        (isInStayOrCheckedIn || tripDetails.status == Status.CHECK_OUT_ELIGIBLE) &&
                isStandardCheckout -> TripUpdate.NOT_REQUESTED_CHECK_OUT_ELIGIBLE
        // LCO was requested during mobile check-in and is granted.
        isInStayOrCheckedIn && tripDetails.isLateCheckoutConfirmed -> TripUpdate.GRANTED_CHECK_IN_MODIFIABLE
        // LCO was requested during mobile check-in but not granted yet.
        tripDetails.status == Status.CHECK_IN_MODIFIABLE &&
                tripDetails.hasUserSetCheckOutTime -> TripUpdate.REQUESTED_CHECK_IN_MODIFIABLE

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

}

/**
 * Maps a service requests from api to a list of [ServiceRequestModel].
 *
 * @param existingModel the service requests from the existing trip details model.
 */
private fun AndroidGuestServicesAndServiceRequestsQuery.ServiceRequests.toServiceRequests(
        existingModel: List<ServiceRequestModel>?
): List<ServiceRequestModel> = this.edges.mapNotNull { edge ->
    edge?.node?.serviceRequestLineItem?.let { request ->
        request.toServiceRequest(
                existingModel = existingModel
                        ?.firstOrNull { (id) ->
                            id == request.id
                        }
        )
    }
}

/**
 * Maps a guest services api value to a list of [GuestServiceModel].
 * Filters out the guest services not defined in the app.
 *
 * @param existingModel the guest services from the existing model.
 */
private fun AndroidGuestServicesAndServiceRequestsQuery.GuestServices?.toGuestServices(
        existingModel: List<GuestServiceModel>?
): List<GuestServiceModel> {
    val guestServiceList = this?.edges?.mapNotNull { edge -> edge?.node?.guestServiceLineItem }
            ?: return emptyList() // early return when null or empty
    //FSD-78912 - Show only those SR's defined in the app.
    //Sometimes we may get new SR's in lower Environment from MPG for testing.
    return guestServiceList.filter {
        ServiceRequestCategoryType.getServiceCategoryType(it.id.orEmpty()) != null
    }.map { guestService ->
        guestService.toGuestService(
                existingModel = existingModel?.find { (id) ->
                    id == guestService.id
                }
        )
    }
}
