package com.marriott.mrt.v10.core.repositories.trips

import android.content.SharedPreferences
import com.marriott.lockframework.v2.KeyManager
import com.marriott.lockframework.v2.model.MobileKeyVendor
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.bonvoy_api.network.mapToLoadingState
import com.marriott.mrt.core.extensions.getOrFalse
import com.marriott.mrt.core.logging.TLogger
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.v10.core.persistence.SharedPreferenceConstants
import com.marriott.mrt.v10.core.persistence.daos.trips.TripDetailsDao
import com.marriott.mrt.v10.core.persistence.daos.trips.TripsDao
import com.marriott.mrt.v10.core.persistence.models.BaseModel
import com.marriott.mrt.v10.core.persistence.models.addDefaultModelData
import com.marriott.mrt.v10.core.persistence.models.copyModelInfo
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FLAG_RECIPE_A
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.persistence.models.populateDefaultModelData
import com.marriott.mrt.v10.core.persistence.models.trips.MobileDiningData
import com.marriott.mrt.v10.core.persistence.models.trips.Trip
import com.marriott.mrt.v10.core.persistence.models.trips.TripDetailsModel
import com.marriott.mrt.v10.core.persistence.models.trips.TripStatus
import com.marriott.mrt.v10.core.persistence.models.trips.TripUpdate
import com.marriott.mrt.v10.core.persistence.models.trips.TripUpdateModel
import com.marriott.mrt.v10.core.persistence.models.trips.TripUpdateType
import com.marriott.mrt.v10.core.persistence.models.trips.TripsModel
import com.marriott.mrt.v10.core.persistence.models.trips.isKeyShareSupported
import com.marriott.mrt.v10.core.repositories.MRTCustomerModelState
import com.marriott.mrt.v10.core.repositories.MRTModelStateManager
import com.marriott.mrt.v10.core.repositories.cachePolicyFifteenMinutes
import com.marriott.mrt.v10.core.repositories.cachePolicyNoCache
import com.marriott.mrt.v10.core.repositories.cachePolicyNoExpire
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.repositories.observeList
import com.marriott.mrt.v10.core.repositories.trips.builders_legacy.LegacyAddOrderToProfileBuilder
import com.marriott.mrt.v10.core.repositories.trips.builders_legacy.LegacyCheckInBuilder
import com.marriott.mrt.v10.core.repositories.trips.builders_legacy.LegacyCheckoutBuilder
import com.marriott.mrt.v10.core.repositories.trips.builders_legacy.LegacyCreateDigitalKeyBuilder
import com.marriott.mrt.v10.core.repositories.trips.builders_legacy.LegacyCreateServiceRequestBuilder
import com.marriott.mrt.v10.core.repositories.trips.builders_legacy.LegacyMobileDiningTokenBuilder
import com.marriott.mrt.v10.core.repositories.trips.builders_legacy.LegacyTripDetailsBuilder
import com.marriott.mrt.v10.core.repositories.trips.builders_legacy.LegacyTripsBuilder
import com.marriott.mrt.v10.core.repositories.trips.builders_legacy.MPGSubmitCheckInParams
import com.marriott.mrt.v10.core.repositories.trips.builders_legacy.MPGSubmitCheckoutParams
import com.marriott.mrt.v10.core.repositories.updateRemote
import com.marriott.mrt.v10.core.repositories.upsell.RoomUpgradeRepository
import com.marriott.mrt.v10.core.util.DeviceUtils
import com.marriott.mrt.v10.features.trips.common.extensions.isCheckoutEligibleOrLater
import com.marriott.mrt.v10.features.trips.common.util.TripUtils
import com.marriott.mrt.v10.features.trips.sub_features.check_in.view_model.MFACheckInEvent
import com.marriott.mrt.v10.features.trips.sub_features.service_options.view_model.ServiceOptions
import com.marriott.mrt.v10.model.property.HousekeepingType
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import javax.inject.Inject
import javax.inject.Named
import javax.inject.Singleton

/**
 * Default policies for [TripsRepository].
 */
private val expirePolicy = cachePolicyNoExpire
private val refreshPolicy = cachePolicyFifteenMinutes

/**
 * This observer should only be used when retrieving a single trip details.
 */
fun <T : BaseModel> MRTCustomerModelState<T>.observeTrips(): Flow<LoadingState<T>> =
    observe(expirePolicy, refreshPolicy)

/**
 * This observer should only be used when retrieving a single trip details.
 *
 * @param forceRefresh - set policy to no cache when force refresh is true
 * otherwise use default expiration policy
 */
fun <T : BaseModel> MRTCustomerModelState<T>.observeTripDetails(
    forceRefresh: Boolean = false
): Flow<LoadingState<T>> {
    val hasExpired = if (forceRefresh) cachePolicyNoCache else expirePolicy
    return observe(hasExpired, refreshPolicy)
}

/**
 * This observer should only be used when retrieving a list of trip details.
 */
fun <T : List<U>, U : BaseModel> MRTCustomerModelState<T>.observeTripDetailsList(
    expectedSize: Int? = null,
    forceRefresh: Boolean = false
): Flow<LoadingState<T>> {
    val hasExpired = if (forceRefresh) cachePolicyNoCache else expirePolicy
    return observeList(hasExpired, refreshPolicy, expectedSize)
}

/**
 * Repository that provides accessors for trips and trip details data.
 *
 * @see TripsModel
 * @see TripDetailsModel
 */
@Singleton
class TripsRepository @Inject constructor(
    private val tripsDao: TripsDao,
    private val tripDetailsDao: TripDetailsDao,
    private val tripsBuilder: TripsBuilder,
    private val tripDetailsBuilder: TripDetailsBuilder,
    private val legacyTripDetailsBuilder: LegacyTripDetailsBuilder,
    private val checkoutBuilder: CheckoutBuilder,
    private val checkInBuilder: CheckInBuilder,
    private val createDigitalKeyBuilder: CreateDigitalKeyBuilder,
    private val createServiceRequestBuilder: CreateServiceRequestBuilder,
    private val legacyTripsBuilder: LegacyTripsBuilder,
    private val legacyCheckInBuilder: LegacyCheckInBuilder,
    private val legacyCheckoutBuilder: LegacyCheckoutBuilder,
    private val legacyCreateDigitalKeyBuilder: LegacyCreateDigitalKeyBuilder,
    private val legacyCreateServiceRequestBuilder: LegacyCreateServiceRequestBuilder,
    private val legacyAddOrderToProfileBuilder: LegacyAddOrderToProfileBuilder,
    private val addOrderToProfileBuilder: AddOrderToProfileBuilder,
    private val legacyMobileDiningTokenBuilder: LegacyMobileDiningTokenBuilder,
    private val mobileDiningTokenBuilder: MobileDiningTokenBuilder,
    private val mrtModelStateManager: MRTModelStateManager,
    private val authManager: AuthManager,
    private val featureFlagRepository: FeatureFlagRepository,
    private val roomUpgradeRepository: RoomUpgradeRepository,
    @Named(SharedPreferenceConstants.TripsStayPrefs.NAME)
    private val tripsStaySharedPrefs: SharedPreferences,
    private val keyManager: KeyManager,
    private val dttTripsRouter: DTTTripsRouter
) {

    companion object {
        private val TAG by lazy { TripsRepository::class.java.simpleName }
    }

    /**
     *
     *  @property wasMobileKeyRequested true if user requested mobile key, otherwise false
     *  @property wasChatMessageSent true if user sent chat message, otherwise false
     *  @property isInitialCheckIn true if this is initial check-in
     *  @property housekeepingOption a boolean that represents the users housekeeping selection
     *  `true == Accepted`, `false == Declined`, `null == Not Selected`
     *  @property currency the currency code selected by the user, if any
     *  @property confirmationNumber the confirmation number
     *  @property brandCode the brand code for the property
     *  @property lateCheckoutRequestTime the late checkout time requested by the user, if any
     */
    data class CheckInResult(
        val wasMobileKeyRequested: Boolean,
        val wasChatMessageSent: Boolean,
        val isInitialCheckIn: Boolean,
        val housekeepingOption: Boolean,
        val isUserFraudRisk: Boolean,
        val currency: String?,
        val confirmationNumber: String,
        val brandCode: String,
        val lateCheckoutRequestTime: String?,
        val housekeepingPlan: HousekeepingType?
    )

    private val _checkInResult: MutableStateFlow<CheckInResult?> = MutableStateFlow(null)

    /**
     * Returns the current check-in result if the confirmation number matches,
     * otherwise returns null.
     *
     * @param confirmationNumber The confirmation number to check against the current result.
     * @return The matching CheckInResult or null if not matched.
     */
    fun getCheckInResult(confirmationNumber: String): CheckInResult? {
        val result = _checkInResult.value
        return if (result?.confirmationNumber.equals(
                other = confirmationNumber,
                ignoreCase = true
            )
        ) {
            result
        } else {
            null
        }
    }

    fun updateCheckInResult(newCheckInResult: CheckInResult) {
        _checkInResult.value = newCheckInResult
    }

    private val checkInMFAEventsChannel = Channel<MFACheckInEvent>(1)

    /**
     * Flow for observing the MFA Check In channel to know if the user
     * completed or skipped the MFA flow.
     */
    val checkInMFAEvents: Flow<MFACheckInEvent>
        get() = checkInMFAEventsChannel.receiveAsFlow()

    /**
     * Send event to MFA Events channel.
     */
    fun sendCheckInMFAEvent(event: MFACheckInEvent) {
        checkInMFAEventsChannel.trySend(event)
    }

    /**
     * Method to retrieve the user's trips. Trips are grouped by status so this call will only return
     * the active or cancelled trips depending on [status].
     *
     * Past trips are stored in the [com.marriott.mrt.v10.core.persistence.models.user.UserAccountActivityModel]
     * which is accessed through [com.marriott.mrt.v10.core.repositories.user.UserRepository.accountActivity].
     *
     * @param status the status of the trips to return.
     */
    fun getTrips(
        status: TripStatus
    ): MRTCustomerModelState<TripsModel> = mrtModelStateManager.mrtCustomerModelState(
        model = { tripsDao.getTripsFlow(status = status) },
        modelBuilder = { _, customerId ->
            if (!featureFlagRepository.isFlagEnabled(
                    featureFlagEntry = FeatureFlagEntry.MRT_DTT_TRIPS_DOMAIN_ENABLED,
                    enabledValue = FLAG_RECIPE_A
                )
            ) {
                tripsBuilder.build(status, customerId)
            } else {
                legacyTripsBuilder.build(status = status, customerId)
            }
        },
        persist = { model -> tripsDao.insert(baseModel = model) },
        cacheKey = "${status.name} TripsModel"
    )

    /**
     * Method to retrieve the trip details for an individual trip.
     *
     * MRT_DTT_TRIPS_DOMAIN_ENABLED recipes determine DTT/BAU OrderByConfirmation routing.
     * Recipe A - BAU Only
     * Recipe B - If property is ACRS or included in the DTT.json, call DTT. Otherwise call BAU.
     * Recipe C - DTT Only
     * This logic is temporary to ensure smooth rollout of DTT Reservation Retrieval.
     *
     * @param confirmationNumber the confirmation number of the trip.
     * @param propertyCode the property code associated with the trip id
     */
    fun getTripDetails(
        confirmationNumber: String,
        propertyCode: String? = null
    ): MRTCustomerModelState<TripDetailsModel> = mrtModelStateManager.mrtCustomerModelState(
        model = { customerId ->
            tripDetailsDao.getTripDetails(
                customerId = customerId,
                confirmationNumber = confirmationNumber
            )
        },
        modelBuilder = { existingModel, customerId ->
            routeTripDetailsFetch(
                confirmationNumber = confirmationNumber,
                customerId = customerId,
                propertyCode = propertyCode,
                existingModel = existingModel
            )
        },
        persist = { tripDetailsDao.insert(baseModel = it) },
        cacheKey = "$confirmationNumber TripDetailsModel"
    )

    /**
     * Method to retrieve the trip details for a list of trips.
     *
     * @param confirmationNumbers the confirmation numbers of the trips.
     */
    fun getTripDetails(
        confirmationNumbers: List<String>
    ): MRTCustomerModelState<List<TripDetailsModel>> =
        mrtModelStateManager.mrtCustomerModelStateList(
            sort = { it },
            model = { customerId ->
                tripDetailsDao.getTripDetails(
                    customerId = customerId,
                    confirmationNumberList = confirmationNumbers
                )
            },
            modelBuilder = { existingModels, customerId ->
                if (!featureFlagRepository.isFlagEnabled(
                        FeatureFlagEntry.MRT_DTT_TRIPS_DOMAIN_ENABLED,
                        FLAG_RECIPE_A
                    )
                ) {
                    tripDetailsBuilder.buildList(
                        confirmationNumbers = confirmationNumbers,
                        customerId = customerId,
                        deviceId = DeviceUtils.Application.getGuestServiceDeviceId(),
                        existingModels = existingModels
                    )
                } else {
                    legacyTripDetailsBuilder.buildList(
                        confirmationNumbers = confirmationNumbers,
                        customerId = customerId,
                        deviceId = DeviceUtils.Application.getGuestServiceDeviceId(),
                        existingModels = existingModels
                    )
                }
            },
            persist = { tripDetailsList -> tripDetailsDao.insert(tripDetailsList) },
            cacheKey = "${confirmationNumbers.sorted().hashCode()} TripDetailsModel"
        )

    /**
     * Determines if there are any unread updates for the given confirmation number.
     * This does not make any API calls and reads from the Room DB.
     *
     * @param confirmationNumber - the trip id to check for unread updates
     */
    fun hasUnreadTripUpdate(confirmationNumber: String): Flow<Boolean> = tripDetailsDao
        .getTripDetails(
            customerId = authManager.customerIdOrEmpty,
            confirmationNumber = confirmationNumber
        ).map { tripDetails ->
            val unreadFlags = tripDetails?.updates?.values?.map { it.isRead }
            unreadFlags?.contains(false).getOrFalse()
        }

    /**
     * Determines if there are any unread updates for user's active trips.
     * This does not make any API calls and reads from the Room DB.
     */
    fun hasUnreadActiveTripUpdates(): Flow<Boolean> = tripsDao.getTripsFlow(TripStatus.ACTIVE)
        .map {
            it?.trips?.map { trip -> trip.confirmationNumber }
        }.flatMapLatest { confirmationNumbers ->
            tripDetailsDao
                .getTripDetails(
                    customerId = authManager.customerIdOrEmpty,
                    confirmationNumberList = confirmationNumbers.orEmpty()
                ).map { tripDetailsList ->
                    val updates = tripDetailsList.flatMap { detail ->
                        detail.updates.values.map { it.isRead }
                    }
                    updates.contains(false)
                }
        }

    /**
     * Sets all the trip updates for a given confirmation number to read.
     *
     * @param confirmationNumber - the trip id of the updates to be marked as read.
     */
    suspend fun setTripUpdatesRead(confirmationNumber: String) = tripDetailsDao
        .getTripDetails(confirmationNumber)?.let {
            val readUpdates = it.updates.mapValues { updateEntry ->
                val update = updateEntry.value
                update.copy(isRead = true)
            }
            tripDetailsDao.updateTripUpdates(confirmationNumber, updates = readUpdates)
        }

    /**
     * Sets the given update type for the given confirmation number to read.
     *
     * @param confirmationNumber - the trip id associated to the update to be marked as read
     * @param tripUpdateType - the specific update type to be marked as read.
     */
    suspend fun setReadForTripUpdateType(
        confirmationNumber: String,
        tripUpdateType: TripUpdateType
    ) = tripDetailsDao
        .getTripDetails(confirmationNumber)?.let { tripDetails ->
            tripDetails.updates[tripUpdateType]?.copy(isRead = true)?.let { readUpdate ->
                val updates = tripDetails.updates.toMutableMap().apply {
                    this[tripUpdateType] = readUpdate
                }
                tripDetailsDao.updateTripUpdates(confirmationNumber, updates = updates)
            }
        }

    /**
     * Clearing data from database when user signs out
     */
    suspend fun signOut() {
        tripsDao.clearTrips()
        tripDetailsDao.clearTripDetails()
    }

    /**
     * This function allows the user to accept terms and conditions when they are inStay
     * User must accept these terms to download Mobile Key.
     *
     * @param trip: user trip information
     * @param mobileKeyVendor: mobile key vendor (Saflok, Ving, or Onity)
     * @param userRewardsLevel: user's reward level
     */
    suspend fun submitAcceptMobileKeyTC(
        trip: Trip,
        mobileKeyVendor: MobileKeyVendor? = null,
        userRewardsLevel: String? = null
    ): LoadingState<Unit> =
        if (featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MRT_DTT_MOBILE_KEY_ENABLED)) {
            if (mobileKeyVendor == null || userRewardsLevel == null) {
                Either.Failure(
                    ApiError(
                        message = "Failed to accept MK T&C. Mobile key vendor or user rewards level is null"
                    )
                )
            } else {
                createDigitalKeyBuilder.createDigitalKey(
                    DTTCreateDigitalKeyParams(
                        deviceId = DeviceUtils.Application.getGuestServiceDeviceId(),
                        orderId = trip.itemId,
                        confirmationNumber = trip.confirmationNumber,
                        propertyCode = trip.propertyCode,
                        arrivalDate = trip.startDate,
                        departureTime = trip.endDate,
                        isTermsAndConditionsAccepted = true,
                        vendor = mobileKeyVendor,
                        vendorSdkVersion = keyManager.vendorSDKVersion(mobileKeyVendor),
                        userRewardsLevel = userRewardsLevel
                    )
                )
            }
        } else {
            legacyCreateDigitalKeyBuilder.postAcceptMobileKeyTC(
                tripId = trip.confirmationNumber,
                tripLineItemId = trip.itemId,
                deviceId = DeviceUtils.Application.getDeviceId(),
                inStayDigitalKey = true
            )
        }.mapToLoadingState()

    /**
     * This function allows the user to check-in to their trip.
     *
     * @param params the params to submit check-in.
     */
    suspend fun submitCheckIn(params: SubmitCheckInRepoParams): LoadingState<Unit> =
        dttTripsRouter.routeBuilder(
            dttCall = {
                checkInBuilder.submitCheckIn(
                    params = DTTSubmitCheckInParams(
                        deviceId = DeviceUtils.Application.getGuestServiceDeviceId(),
                        requestedBy = params.requestedBy,
                        confirmationNumber = params.trip.confirmationNumber,
                        propertyCode = params.trip.propertyCode,
                        arrivalDate = params.trip.startDate,
                        arrivalTime = params.arrivalTime,
                        departureTime = params.departureTime,
                        currencyOption = params.currency,
                        parkingOption = params.parkingOption,
                        houseKeepingRequested = params.houseKeepingRequested,
                        mobileKeyRequested = params.mobileKeyRequested
                    )
                )
            },
            bauCall = {
                legacyCheckInBuilder.submitCheckIn(
                    params = MPGSubmitCheckInParams(
                        tripId = params.trip.confirmationNumber,
                        tripLineItemId = params.trip.itemId,
                        arrivalTime = params.arrivalTime,
                        departureTime = params.departureTime,
                        parkingOption = params.parkingOption,
                        currency = params.currency.orEmpty(),
                        mobileKeyRequested = params.mobileKeyRequested,
                        houseKeepingRequested = params.houseKeepingRequested,
                    )

                )
            },
            propertyCode = params.trip.propertyCode
        ).mapToLoadingState()

    /**
     * The parameters needed to submit check-in.
     *
     * @property trip the trip to check-in.
     * @property requestedBy the requested by ID that should be passed in header.
     * @property arrivalTime the estimated time of arrival selected by guest.
     * @property departureTime the time of departure selected by guest.
     * @property parkingOption the parking option selected by guest or null if not eligible.
     * @property currency the currency option selected by guest, if eligible.
     * @property mobileKeyRequested whether guest has requested MK or false if not eligible.
     * @property houseKeepingRequested whether guest has opted for housekeeping services or null if not eligible.
     */
    data class SubmitCheckInRepoParams(
        val trip: Trip,
        val requestedBy: String?,
        val arrivalTime: String,
        val departureTime: String?,
        val parkingOption: String?,
        val currency: String?,
        val mobileKeyRequested: Boolean,
        val houseKeepingRequested: Boolean?,
    )

    /**
     * Submits checkout with either the new system DTT or the old system MPG based off of
     * the state of the MRT_DTT_TRIPS_DOMAIN_ENABLED feature flag.
     *
     * @param trip the trip to checkout.
     * @param requestedBy the requested by ID that should be passed in header.
     * @param departureTime the departure time selected by guest.
     * @param currencyOption the currency option selected by guest, if eligible.
     * @param emailAddress the email address for guest communication.
     */
    suspend fun submitCheckout(
        trip: Trip,
        requestedBy: String?,
        departureTime: String,
        currencyOption: String?,
        emailAddress: String
    ): LoadingState<Unit> = dttTripsRouter.routeBuilder(
        dttCall = {
            checkoutBuilder.submitCheckout(
                params = DTTSubmitCheckoutParams(
                    requestedBy = requestedBy,
                    confirmationNumber = trip.confirmationNumber,
                    propertyCode = trip.propertyCode,
                    arrivalDate = trip.startDate,
                    departureTime = departureTime,
                    currencyOption = currencyOption,
                    emailAddress = emailAddress
                )
            )
        },
        bauCall = {
            legacyCheckoutBuilder.submitCheckout(
                params = MPGSubmitCheckoutParams(
                    confirmationNumber = trip.confirmationNumber,
                    tripLineItemId = trip.itemId,
                    currencyOption = currencyOption.orEmpty(),
                    estimatedTimeOfDeparture = departureTime,
                    emailAddress = emailAddress
                )
            )
        },
        propertyCode = trip.propertyCode
    ).mapToLoadingState()

    /**
     * Creates a batch of service requests with either the new system DTT or the old system MPG
     * based off of the state of the MRT_DTT_TRIPS_DOMAIN_ENABLED feature flag
     *
     * @param trip: the trip this service request is for.
     * @param serviceOptionList: the list of service requests to submit.
     */
    suspend fun createOrderServiceRequest(
        trip: Trip,
        serviceOptionList: List<ServiceOptions>
    ): LoadingState<Unit> = dttTripsRouter.routeBuilder(
        dttCall = {
            createServiceRequestBuilder.createServiceRequest(
                params = DTTCreateServiceRequestParams(
                    orderId = trip.itemId,
                    confirmationNumber = trip.confirmationNumber,
                    propertyCode = trip.propertyCode,
                    arrivalDate = trip.startDate,
                    departureTime = trip.endDate,
                    serviceOptionsList = serviceOptionList
                )
            )
        },
        bauCall = {
            legacyCreateServiceRequestBuilder.submitServiceRequest(
                orderId = trip.confirmationNumber,
                lineItemId = trip.itemId,
                serviceOptionList = serviceOptionList
            )
        },
        propertyCode = trip.propertyCode
    ).mapToLoadingState()

    fun updateFindReservation(
        firstName: String,
        lastName: String,
        confirmationNumber: String,
        checkInDate: String,
    ) = updateRemote(
        updateRemote = {
            if (!featureFlagRepository.isFlagEnabled(
                    featureFlagEntry = FeatureFlagEntry.MRT_DTT_TRIPS_DOMAIN_ENABLED,
                    enabledValue = FLAG_RECIPE_A
                )
            ) {
                tripDetailsBuilder.buildFindReservation(
                    firstName = firstName,
                    lastName = lastName,
                    confirmationNumber = confirmationNumber,
                    checkInDate = checkInDate,
                    customerId = authManager.customerIdOrEmpty,
                    existingModel = null
                )
            } else {
                legacyTripDetailsBuilder.buildFindReservation(
                    firstName = firstName,
                    lastName = lastName,
                    confirmationNumber = confirmationNumber,
                    checkInDate = checkInDate,
                    customerId = authManager.customerIdOrEmpty,
                    existingModel = null
                )
            }
        },
        updateLocal = {
            it.second.addDefaultModelData()
            tripDetailsDao.insert(baseModel = it.second)
        }
    )

    suspend fun forceRefreshTripsData(status: TripStatus) {
        val result = if (!featureFlagRepository.isFlagEnabled(
                FeatureFlagEntry.MRT_DTT_TRIPS_DOMAIN_ENABLED,
                FLAG_RECIPE_A
            )
        ) {
            tripsBuilder.build(status, authManager.customerId)
        } else {
            legacyTripsBuilder.build(status, authManager.customerId)
        }

        if (result is Either.Success) {
            result.value.let { model ->
                populateDefaultModelData(model)
                tripsDao.insert(model)
            }
        }
    }

    suspend fun forceRefreshTripDetails(tripId: String) = authManager.customerId?.let { id ->
        val existingModel = tripDetailsDao.getTripDetails(
            customerId = id,
            confirmationNumber = tripId
        ).first()
        val result = routeTripDetailsFetch(
            confirmationNumber = tripId,
            customerId = id,
            propertyCode = null,
            existingModel = existingModel
        )

        if (result is Either.Success) {
            result.value.let { model ->
                populateDefaultModelData(model)
                tripDetailsDao.insert(model)
            }
        }
    }

    /**
     * Updating the list of ServiceRequestModel on TripDetailsModel with hasUserSeen value as true
     * which means all Service Requests under {@param tripId} have been seen by the user.
     */
    suspend fun updateHasUserSeenAllServiceRequests(
        tripId: String
    ) = tripDetailsDao.getTripDetails(
        customerId = authManager.customerIdOrEmpty,
        confirmationNumber = tripId
    ).firstOrNull()?.let {
        //Updating the isNewServiceRequestAvailable value to false. So that red dot icon will be
        //disappeared.
        val update = it.copy(
            isNewServiceRequestAvailable = false
        ).copyModelInfo(it)
        //Update the DB with new values
        tripDetailsDao.update(update)
    }

    /**
     * Updates the associate TripDetails with the corresponding Trip Updates message when a
     * mobile key becomes available. This should be called anytime a new key is downloaded.
     *
     * @param confirmationNumber - the confirmation number of the downloaded mobile key
     *  This should be non-migrated confirmation number for [tripDetailsDao] to work.
     */
    suspend fun setMobileKeyReadyForTripUpdates(confirmationNumber: String) =
        tripDetailsDao.getTripDetails(
            customerId = authManager.customerIdOrEmpty,
            confirmationNumber = confirmationNumber
        ).firstOrNull()?.let { tripDetails ->

            if (!tripDetails.isCheckoutEligibleOrLater()) {
                val mkUpdate =
                    if (tripDetails.isKeyShareSupported()) {
                        TripUpdate.SHARE_MOBILE_KEY
                    } else {
                        TripUpdate.ALL_SET
                    }
                val existingUpdates = tripDetails.updates.toMutableMap()
                if (existingUpdates[mkUpdate.type]?.tripUpdate != mkUpdate) {
                    existingUpdates[mkUpdate.type] = TripUpdateModel(mkUpdate)
                    tripDetailsDao.updateTripUpdates(
                        tripDetails.confirmationNumber,
                        existingUpdates
                    )
                }
            }
        }

    /**
     * Checking if there are any new Service Requests which was not seen by the user.
     */
    fun isNewServiceRequestsAvailable(
        tripId: String
    ) = tripDetailsDao.getTripDetails(
        customerId = authManager.customerIdOrEmpty,
        confirmationNumber = tripId
    ).filterNotNull().map { tripDetailsModel ->
        tripDetailsModel.isNewServiceRequestAvailable
    }

    /**
     * Updating the isRoomNumberHidden field of roomDetailsModel to maintain the state
     *
     */
    suspend fun updateRoomNumberHidden(
        tripId: String,
        isHidden: Boolean
    ) = tripDetailsDao.getTripDetails(
        customerId = authManager.customerIdOrEmpty,
        confirmationNumber = tripId
    ).firstOrNull()?.let {
        //Copying the tripDetailsModel and updating roomDetails model with isRoomNumberHidden value
        val update = it.copy(
            roomDetails = it.roomDetails.copy(
                isRoomNumberHidden = isHidden
            )
        ).copyModelInfo(it)
        //Update the DB with new values
        tripDetailsDao.update(update)
    }
        ?: kotlin.run {
            TLogger.d(
                TAG, "Error while updating Room Number Hidden state for trip: $tripId"
            )
        }

    /**
     * Deletes the [TripDetailsModel] and RoomUpgradeOptionsModel for the provided confirmation number.
     */
    suspend fun deleteTripDetails(confirmationNumber: String) {
        roomUpgradeRepository.deleteRoomUpgradeOptions(confirmationNumber)
        tripDetailsDao.deleteTripDetails(confirmationNumber)
    }

    /**
     * Get trip details from DB
     */
    suspend fun getTripDetailsFromDB(confirmationNumber: String) =
        tripDetailsDao.getTripDetails(confirmationNumber)

    /**
     * Add an existing order to the customer's profile usually occurs after
     * the user signs in or creates an account after leaving the Review Confirmation
     * screen
     *
     * @param firstAndLastName - first = first name, second = last name
     * @param reservationAndOrderRevisionNumbers - first = reservation, second = order
     */
    suspend fun addOrderToProfile(
        orderIds: OrderIds,
        rewardsNumber: String,
        firstAndLastName: Pair<String, String>,
        checkInDate: String,
        propertyCode: String,
        reservationAndOrderRevisionNumbers: Pair<Int, Int>,
        uxlMigrationStatus: String? = null,
        requestedBy: String
    ): LoadingState<String> = dttTripsRouter.routeBuilder(
        dttCall = {
            addOrderToProfileBuilder.build(
                DTTAddOrderToProfileParams(
                    orderIds = orderIds,
                    firstAndLastName = firstAndLastName,
                    customerId = authManager.customerId.orEmpty(),
                    propertyId = propertyCode.uppercase(),
                    reservationRevisionNumber = reservationAndOrderRevisionNumbers.first,
                    orderRevisionNumber = reservationAndOrderRevisionNumbers.second,
                    uxlMigrationStatus = uxlMigrationStatus,
                    requestedBy = requestedBy,
                    rewardsNumber = rewardsNumber
                )
            )
        },
        bauCall = {
            legacyAddOrderToProfileBuilder.build(
                orderId = orderIds.orderTransactionTripId, //BAU OrderId == Trip ID
                lineItemId = orderIds.lineItemId,
                rewardsNumber = rewardsNumber,
                firstName = firstAndLastName.first,
                lastName = firstAndLastName.second,
                checkInDate = checkInDate
            )
        },
        propertyCode = propertyCode
    ).mapToLoadingState()

    /**
     * Fetches the consumer token needed to load mobile dining IRIS web page.
     */
    suspend fun getMobileDiningData(
        tripDetails: TripDetailsModel?,
        currentLevelCode: String,
        customerId: String,
        lastName: String,
        brandCode: String,
        propertyCode: String,
        trip: Trip?
    ): LoadingState<MobileDiningData> {
        val mobileDiningTokenBuilderResponse = dttTripsRouter.routeBuilder(
            dttCall = {
                mobileDiningTokenBuilder.build(propertyCode)
            },
            bauCall = {
                legacyMobileDiningTokenBuilder.build()
            },
            propertyCode = propertyCode
        ).mapToLoadingState()

        if (mobileDiningTokenBuilderResponse.isSuccess) {
            val mobileDiningURL = TripUtils.createMobileDiningURL(
                tripDetails = tripDetails,
                currentLevelCode = currentLevelCode,
                customerId = customerId,
                lastName = lastName,
                brandCode = brandCode,
                trip = trip
            )

            return LoadingState.Success(
                MobileDiningData(
                    url = mobileDiningURL,
                    token = mobileDiningTokenBuilderResponse.value().orEmpty()
                )
            )
        } else {
            return LoadingState.Error()
        }

    }

    /**
     * Reads TripUpdatesModalShownForUser value for the current user from Shared Preference
     */
    fun getTripUpdatesModalShownForUser(): Boolean =
        tripsStaySharedPrefs.getBoolean(
            SharedPreferenceConstants.TripsStayPrefs.Keys.getTripUpdatesModalShownForUserKey(
                authManager.customerIdOrEmpty
            ),
            false
        )

    /**
     * Set TripUpdatesModalShownForUser value to true into the shared Preferences.
     */
    fun setTripUpdatesModalShownForUser() {
        tripsStaySharedPrefs.edit().putBoolean(
            SharedPreferenceConstants.TripsStayPrefs.Keys.getTripUpdatesModalShownForUserKey(
                authManager.customerIdOrEmpty
            ),
            true
        ).apply()
    }

    private suspend fun routeTripDetailsFetch(
        confirmationNumber: String,
        customerId: String,
        propertyCode: String?,
        existingModel: TripDetailsModel?
    ): Either<TripDetailsModel, ApiError> = dttTripsRouter.routeBuilder(
        dttCall = {
            tripDetailsBuilder.build(
                confirmationNumber = confirmationNumber,
                customerId = customerId,
                shouldRegisterMobileKey = true,
                propertyCode = propertyCode,
                deviceId = DeviceUtils.Application.getGuestServiceDeviceId(),
                existingModel = existingModel
            )
        },
        bauCall = {
            legacyTripDetailsBuilder.build(
                confirmationNumber = confirmationNumber,
                customerId = customerId,
                deviceId = DeviceUtils.Application.getGuestServiceDeviceId(),
                shouldRegisterMobileKey = true,
                existingModel = existingModel
            )
        },
        uxlMigrationStatus = existingModel?.uxlMigrationStatus,
        confirmationNumber = confirmationNumber
    )

    /**
     * Set BellIconCoachMarkShownForUser value to true into the shared Preferences.
     */
    fun setBellIconCoachMarkShownForUserKey() {
        tripsStaySharedPrefs.edit().putBoolean(
            SharedPreferenceConstants.TripsStayPrefs.Keys.getBellIconCoachMarkShownForUserKey(
                authManager.customerIdOrEmpty
            ),
            true
        ).apply()
    }

    /**
     * Reads BellIconCoachMarkShownForUser value for the current user from Shared Preference
     */
    fun getBellIconCoachMarkShownForUserKey(): Boolean =
        tripsStaySharedPrefs.getBoolean(
            SharedPreferenceConstants.TripsStayPrefs.Keys.getBellIconCoachMarkShownForUserKey(
                authManager.customerIdOrEmpty
            ),
            false
        )

    /**
     * Set ResHubCoachMarkShownForUserKey value to true into the shared Preferences.
     */
    fun setResHubCoachMarkShownForUserKey() {
        tripsStaySharedPrefs.edit().putBoolean(
            SharedPreferenceConstants.TripsStayPrefs.Keys.getResHubCoachMarkShownForUserKey(
                authManager.customerIdOrEmpty
            ),
            true
        ).apply()
    }

    /**
     * Reads ResHubCoachMarkShownForUserKey value for the current user from Shared Preference
     */
    fun getResHubCoachMarkShownForUserKey(): Boolean =
        tripsStaySharedPrefs.getBoolean(
            SharedPreferenceConstants.TripsStayPrefs.Keys.getResHubCoachMarkShownForUserKey(
                authManager.customerIdOrEmpty
            ),
            false
        )

}

data class OrderIds(
    val orderId: String,
    val orderTransactionTripId: String,
    val lineItemId: String
)
