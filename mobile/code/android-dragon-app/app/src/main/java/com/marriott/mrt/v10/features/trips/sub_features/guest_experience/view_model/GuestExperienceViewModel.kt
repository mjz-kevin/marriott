package com.marriott.mrt.v10.features.trips.sub_features.guest_experience.view_model

import android.content.SharedPreferences
import androidx.lifecycle.asFlow
import androidx.lifecycle.viewModelScope
import com.marriott.components.generic_adapter.GenericItem
import com.marriott.lockframework.v2.model.MobileKeyVendor
import com.marriott.mrt.R
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.logging.TLogger
import com.marriott.mrt.core.push.NotificationTypes
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.core.vm.MarriottBaseViewModel
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.GuestExperienceScreen
import com.marriott.mrt.v10.core.crash_reporting.addTransactionTimerProperty
import com.marriott.mrt.v10.core.persistence.SharedPreferenceConstants
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModel
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModelKeys
import com.marriott.mrt.v10.core.persistence.models.config.getGenericMobileNativeAppPhoneNumbers
import com.marriott.mrt.v10.core.persistence.models.config.getWhatToExpectUrl
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.persistence.models.nightly_upgrade.NUATripStatus
import com.marriott.mrt.v10.core.persistence.models.nightly_upgrade.NUATripStatusModel
import com.marriott.mrt.v10.core.persistence.models.trips.Status
import com.marriott.mrt.v10.core.persistence.models.trips.Trip
import com.marriott.mrt.v10.core.persistence.models.trips.TripDetailsModel
import com.marriott.mrt.v10.core.persistence.models.trips.TripStatus
import com.marriott.mrt.v10.core.persistence.models.trips.getTripById
import com.marriott.mrt.v10.core.persistence.models.user.UserRewardsModel
import com.marriott.mrt.v10.core.repositories.MRTCustomerModelState
import com.marriott.mrt.v10.core.repositories.cobrand.CoBrandRepository
import com.marriott.mrt.v10.core.repositories.config.ConfigRepository
import com.marriott.mrt.v10.core.repositories.dem.DEMContentRepository
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.repositories.mobile_key.MobileKeyRepository
import com.marriott.mrt.v10.core.repositories.mobile_key.builders_legacy.MobileKeyRegistrationType
import com.marriott.mrt.v10.core.repositories.nightly_upgrade.NUARepository
import com.marriott.mrt.v10.core.repositories.nightly_upgrade.observeNUAStatus
import com.marriott.mrt.v10.core.repositories.properties.PropertyRepository
import com.marriott.mrt.v10.core.repositories.properties.observeProperty
import com.marriott.mrt.v10.core.repositories.traveler_content.TravelerContentRepository
import com.marriott.mrt.v10.core.repositories.trips.TripsRepository
import com.marriott.mrt.v10.core.repositories.trips.observeTripDetails
import com.marriott.mrt.v10.core.repositories.trips.observeTrips
import com.marriott.mrt.v10.core.repositories.upsell.RoomUpgradeRepository
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.repositories.user.observeUser
import com.marriott.mrt.v10.core.repositories.wishlist.WishlistRepository
import com.marriott.mrt.v10.core.util.DateUtils.isWithin
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.core.util.diffUtil
import com.marriott.mrt.v10.core.util.filterSuccessfulValues
import com.marriott.mrt.v10.core.util.filterTerminalValues
import com.marriott.mrt.v10.features.loyalty.actionable_sharing.view_model.ActionableShareAnalytics
import com.marriott.mrt.v10.features.trips.common.CoachMessage
import com.marriott.mrt.v10.features.trips.common.Coachable
import com.marriott.mrt.v10.features.trips.common.MobileKeyDeviceRegistrator
import com.marriott.mrt.v10.features.trips.common.MobileKeyRegistratorImpl
import com.marriott.mrt.v10.features.trips.common.RegistrationResult
import com.marriott.mrt.v10.features.trips.common.VerifyDeviceRegistrationParams
import com.marriott.mrt.v10.features.trips.common.actiondialog.ActionDialogResult
import com.marriott.mrt.v10.features.trips.common.extensions.isGroupReservation
import com.marriott.mrt.v10.features.trips.common.extensions.isSMBReservation
import com.marriott.mrt.v10.features.trips.common.extensions.throttleLatest
import com.marriott.mrt.v10.features.trips.common.util.TripUtils
import com.marriott.mrt.v10.features.trips.common.util.TripUtils.findReservationUrl
import com.marriott.mrt.v10.features.trips.common.util.TripsContentProvider
import com.marriott.mrt.v10.features.trips.sub_features.guest_experience.analytics.GuestExperienceAnalytics
import com.marriott.mrt.v10.features.trips.sub_features.guest_experience.analytics.GuestExperienceWishlistAnalytics
import com.marriott.mrt.v10.features.trips.sub_features.guest_experience.view_model.GuestExperienceEvents.GuestExperienceNavEvents
import com.marriott.mrt.v10.features.trips.sub_features.guest_experience.view_model.nested_view_model.GuestExperienceCategory
import com.marriott.mrt.v10.features.trips.sub_features.guest_experience.view_model.nested_view_model.GuestExperienceSharedData
import com.marriott.mrt.v10.features.trips.sub_features.guest_experience.view_model.nested_view_model.dining_and_activities.DiningAndActivitiesNestedViewModel
import com.marriott.mrt.v10.features.trips.sub_features.guest_experience.view_model.nested_view_model.dining_and_activities.GuestExperienceDiningAndActivitiesActions
import com.marriott.mrt.v10.features.trips.sub_features.guest_experience.view_model.nested_view_model.stay_info.GuestExperienceStayInfoActions
import com.marriott.mrt.v10.features.trips.sub_features.guest_experience.view_model.nested_view_model.stay_info.GuestExperienceStayInfoNestedViewModel
import com.marriott.mrt.v10.features.trips.sub_features.guest_experience.view_model.nested_view_model.travel_info.GuestExperienceTravelInfoActions
import com.marriott.mrt.v10.features.trips.sub_features.guest_experience.view_model.nested_view_model.travel_info.GuestExperienceTravelInfoNestedViewModel
import com.marriott.mrt.v10.features.trips.sub_features.mobile_key.common.MobileKeyCardAnalytics
import com.marriott.mrt.v10.features.trips.sub_features.sonder_prearrival.TripsSonderAnalytics
import com.marriott.mrt.v10.model.property.PropertyInfoModel
import com.marriott.mrt.v10.ui.common.brands.BrandInfo
import com.marriott.mrt.v10.ui.common.views.MHeroPropertyActions
import com.marriott.mrt.v10.ui.common.views.MHeroPropertyItem
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.distinctUntilChangedBy
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.TimeZone
import javax.inject.Inject
import javax.inject.Named

/**
 * View model for guest experience page
 */
@HiltViewModel
class GuestExperienceViewModel @Inject constructor(
        override val userRepository: UserRepository,
        override val tripsRepository: TripsRepository,
        override val configRepository: ConfigRepository,
        override val demRepository: DEMContentRepository,
        override val propertyRepository: PropertyRepository,
        override val wishlistRepository: WishlistRepository,
        override val featureFlagRepository: FeatureFlagRepository,
        override val roomUpgradeRepository: RoomUpgradeRepository,
        override val travelerContentRepository: TravelerContentRepository,
        override val brandInfo: BrandInfo,
        override val dateResolver: MRTDateResolver,
        override val contentResolver: MRTContentResolver,
        override val tripsContentProvider: TripsContentProvider,
        override val guestExperienceAnalytics: GuestExperienceAnalytics,
        override val sonderAnalytics: TripsSonderAnalytics,
        override val wishlistAnalytics: GuestExperienceWishlistAnalytics,
        override val authManager: AuthManager,
        @Named(SharedPreferenceConstants.LoyaltyPrefs.NAME)
        override val sharedPrefs: SharedPreferences,
        private val nuaRepository: NUARepository,
        private val actionableShareAnalytics: ActionableShareAnalytics,
        override val coBrandRepository: CoBrandRepository,
        mobileKeyAnalytics: MobileKeyCardAnalytics,
        mobileKeyRepository: MobileKeyRepository,
) : MarriottBaseViewModel<GuestExperienceState, GuestExperienceEvents>(guestExperienceAnalytics),
    MobileKeyDeviceRegistrator by MobileKeyRegistratorImpl(
            mobileKeyRepository,
            mobileKeyAnalytics,
            featureFlagRepository,
            guestExperienceAnalytics.pageName(),
            TAG,
    ),
    MHeroPropertyActions,
    GuestExperienceDependencyProvider,
    GuestExperienceStayInfoActions,
    GuestExperienceTravelInfoActions,
    GuestExperienceDiningAndActivitiesActions {

    companion object {
        private val TAG = GuestExperienceViewModel::class.java.simpleName
        private const val THROTTLE_THRESHOLD = 200L
    }

    override var tripId: String = ""
    override val nestedScope: CoroutineScope = viewModelScope

    val analyticsPageName by lazy { guestExperienceAnalytics.pageName() }

    private val _sharedDataMutableFlow = MutableStateFlow(GuestExperienceSharedData())
    override val sharedDataFlow = _sharedDataMutableFlow.asStateFlow()

    private var isCoachMarksEnabled =
            FeatureFlagEntry.MRT_GUEST_EXPERIENCE_COACH_MARKS.defaultValueAsBoolean

    private var tripDetailsModelState: MRTCustomerModelState<TripDetailsModel>? = null
    private var configModel: ConfigModel? = null
    private var lastForceRefresh: Calendar? = null
    private var forceRefreshThreshold: Long = 0
    private var didShowPreArrivalAJO: Boolean = false
    private var hasCoachMarkItems = false

    private val _coachShownEvents = MutableSharedFlow<CoachMessage>()
    override val coachShownEvents = _coachShownEvents.asSharedFlow()

    private val coachMessagesShown by lazy { HashSet<Int>() }

    private val trip: Trip?
        get() = sharedDataFlow.value.trip
    private val tripDetailsModel: TripDetailsModel?
        get() = sharedDataFlow.value.tripDetailsModel
    private val propertyInfoModel: PropertyInfoModel?
        get() = sharedDataFlow.value.propertyInfoModel
    private val userRewardsModel: UserRewardsModel?
        get() = sharedDataFlow.value.userRewardsModel
    private val nuaStatus: NUATripStatus
        get() = sharedDataFlow.value.nuaTripStatusModel?.status ?: NUATripStatus.NO_NUA

    private val displayMap: MutableMap<GuestExperienceCategory, List<GenericItem>> = mutableMapOf()
    private lateinit var stayInfoNestedVM: GuestExperienceStayInfoNestedViewModel
    private lateinit var travelInfoNestedVM: GuestExperienceTravelInfoNestedViewModel
    private lateinit var diningAndActivitiesNestedVM: DiningAndActivitiesNestedViewModel

    override fun buildInitialState() = GuestExperienceState(
            heroItem = MHeroPropertyItem(actionCallback = this)
    )

    override fun onHeroPropertyButtonClicked() {
        //Do nothing
    }

    override fun onHeroViewClicked() {
        sendEvent(
                GuestExperienceNavEvents.NavigateToHotelDetails(
                        trip?.propertyCode.orEmpty()
                )
        )
    }

    override fun onModifyReservationClicked() {
        if (trip == null || tripDetailsModel == null || configModel == null) return

        //Do not allow Modification if NUA is approved or pending and within cutoff time.
        val nuaAlertText = tripsContentProvider.getUnableToModifyReservationTextForNUA(
                nuaStatus,
                propertyInfoModel?.timeZone,
                trip?.startDate.orEmpty()
        )
        val event = when {
            !nuaAlertText.isNullOrEmpty() -> GuestExperienceEvents.DisplayToast(nuaAlertText, true)
            tripDetailsModel?.isRedemption == true -> GuestExperienceNavEvents.NavigateToWeb(
                    configModel?.findReservationUrl(contentResolver).orEmpty()
            )
            tripDetailsModel?.isVistana == true -> GuestExperienceNavEvents.NavigateToDialer(
                    configModel?.getGenericMobileNativeAppPhoneNumbers(
                            key = ConfigModelKeys.KEY_VISTANA_DIRECT_NUMBER,
                            contentResolver = contentResolver
                    ).orEmpty()
            )
            else -> {
                val hasNonRoomProducts = !tripDetailsModel?.nonRoomProductsSelected.isNullOrEmpty()
                val isGroupReservation = tripDetailsModel?.isGroupReservation() == true
                GuestExperienceEvents.DisplayModifyBookingConfirmationDialog(
                        tripsContentProvider.modifyReservationDialogBody(
                                isGroupReservation = isGroupReservation,
                                hasNonRoomProducts = hasNonRoomProducts
                        )
                )
            }
        }
        sendEvent(event)
    }

    /**
     * Request mobile key quick action so we need to show the correct prompts based off their device permissions and settings
     */
    override fun onRequestMobileKeyClicked() = sendEvent(
            GuestExperienceEvents.ShowMobileKeyAccessPrompts(
                    brandCode = propertyInfoModel?.brandCode.orEmpty(),
                    analyticsPageName = analyticsPageName
            )
    )

    override fun handleWhatToExpectLinkClick() {
        sharedDataFlow.value.planYourStayUrl?.let {
            processUrl(it)
        }
    }

    override fun processUrl(url: String, title: String?) {
        sendEvent(GuestExperienceNavEvents.NavigateToWeb(url))
    }

    /**
     * Retrieves necessary data and builds the Guest Experience screen
     * @param confirmationNumber: confirmation number for the current trip we are focusing on
     * @param navAction: action identifier used when we want to show another screen over the stay details
     * @param surveyId: form id for an in stay survey and will be null when we are outside of that flow
     */
    fun initTrip(confirmationNumber: String, navAction: String? = null, surveyId: String?) {
        if (tripId == confirmationNumber) return
        CrashReporter.startTransaction(GuestExperienceScreen.TRANSACTION)
        this.tripId = confirmationNumber

        initNestedViewModels()
        observeTripDetails(navAction)
        observeTripUpdates()
        observeTripNUAStatus()

        viewModelScope.launch {
            loadFeatureFlags()
            loadTripAndPropertyInfo(confirmationNumber)

            if (!handleNavAction(navAction, surveyId)) {
                // Invoke pre-arrival AJO trigger if there's no nav action to handle.
                // Otherwise, the AJO trigger will occur after nav action.
                showPreArrivalAJO()
            }

            showTripUpdatesCoachMark()
        }
    }

    fun onBackPressed() {
        guestExperienceAnalytics.trackGuestExperienceAction(
                GuestExperienceAnalytics.GuestExperienceActions.HERO_BACK
        )
        sendEvent(GuestExperienceNavEvents.NavigateBack)
    }

    fun onClickTripUpdates() {
        guestExperienceAnalytics.trackTripUpdatesClick(currentState.hasTripUpdate)
        sendEvent(GuestExperienceNavEvents.NavigateToTripUpdates(tripId))
    }

    fun onRefresh() {
        val now = Calendar.getInstance(TimeZone.getTimeZone("UTC"))
        val shouldRefresh = lastForceRefresh == null ||
                lastForceRefresh?.isWithin(now, forceRefreshThreshold) == false
        if (tripDetailsModelState != null && shouldRefresh) {
            lastForceRefresh = now
            forceUpdate()
        } else {
            sendEvent(GuestExperienceEvents.OnUpdate)
        }
    }

    fun setToolbarVisibility(isVisible: Boolean) =
            updateState { copy(isToolbarVisible = isVisible) }

    suspend fun loadRoomUpgradeOptions() = travelInfoNestedVM.loadUpgradeOptions()

    fun itemsVisible(firstVisible: Int, lastVisible: Int) {
        if (!isCoachMarksEnabled || !hasCoachMarkItems) return

        try {
            val coachMessages = currentState.itemList.slice(firstVisible..lastVisible)
                    .mapNotNull { genericItem ->
                        (genericItem as? Coachable)?.let { coachItem ->
                            coachItem.message.takeIf {
                                !coachMessagesShown.contains(it.hashCode())
                            }
                        }
                    }

            showCoachMessages(coachMessages)
        } catch (e: Exception) {
            CrashReporter.logWarning(
                    title = "GE CoachMarks",
                    message = "Failed to show coach mark.",
                    throwable = e
            )
        }
    }

    /**
     * Attempts to register device and bind the reservation if needed then make call to request MK.
     * This is private for now until we determine we will need it publicly later. result will be
     * used later when we determine how errors will be shown
     *
     * When the device is already registered, this function will only make call to bind the reservation.
     */
    fun attemptMobileKeyRegistration() = viewModelScope.launch {
        val trip = trip ?: return@launch
        val tripDetails = tripDetailsModel ?: return@launch
        val vendor = tripDetails.roomDetails.lockVendor ?: return@launch

        when (
            val result = verifyDeviceRegistration(
                    VerifyDeviceRegistrationParams(
                            confirmationNumber = trip.confirmationNumber,
                            propertyCode = trip.propertyCode,
                            startDate = trip.startDate,
                            endDate = trip.endDate,
                            lockVendor = vendor,
                            sharedKeyToken = null,
                            roomNumber = tripDetails.roomDetails.roomNumber,
                            deviceRegistrationStatus = tripDetails.mobileKeyRegistrationStatus,
                            registrationType = MobileKeyRegistrationType.IN_STAY
                    )
            )
        ) {
            RegistrationResult.Complete -> postMobileKeyRequest(mobileKeyVendor = vendor)
            is RegistrationResult.Error -> {
                // TODO: figure out how we are handling errors
//                mobileKeyMessageItem?.setMobileKeyMessageType(TripsMobileKeyMessageType.REGISTRATION_RETRY)
                if (result.isMaxAttempt) {
                    displayMobileKeyError()
                }
            }
        }
    }

    /**
     * Callback when user grants permissions needed to request Mobile Key.
     */
    fun onMobileKeyPermissionsGranted() {
        // Guest must accept MK terms & conditions before submitting MK request
        sendEvent(GuestExperienceNavEvents.NavigateToMobileKeyTermsAndConditions)
    }

    fun onPopupMenuItemClickAnalytics(linkDescription: String) = actionableShareAnalytics
            .trackActionPopupMenu(
                    analyticsPageName,
                    linkDescription = linkDescription
            )

    fun onConfirmModifyTrip() {
        val tripDetails = tripDetailsModel ?: return
        val event = if (tripDetails.isGroupReservation()) {
            GuestExperienceNavEvents.NavigateToDialer(propertyInfoModel?.phones?.first().orEmpty())
        } else {
            GuestExperienceNavEvents.NavigateToModifyBooking(tripId)
        }
        sendEvent(event)
    }

    /**
     * Handles action call back from Action Dialog - WTE, Trip Updates Modal
     */
    fun handleDialogResultAction(
            actionDialogResult: ActionDialogResult
    ) = when (actionDialogResult.titleRes) {
        R.string.PLAN_YOUR_STAY_TITLE -> {
            if (actionDialogResult.positivePressed == true) {
                handleWhatToExpectLinkClick()
            } else {
                // Pre-arrival AJO trigger should occur after What to Expect modal.
                showPreArrivalAJO()
            }
        }

        else -> {} // DO nothing
    }

    private fun initNestedViewModels() {
        CrashReporter.startTrace(GuestExperienceScreen.TRACE_PARENT)
        stayInfoNestedVM = GuestExperienceStayInfoNestedViewModel(
                dependencyProvider = this@GuestExperienceViewModel,
                actions = this@GuestExperienceViewModel
        )
        diningAndActivitiesNestedVM = DiningAndActivitiesNestedViewModel(
                dependencyProvider = this@GuestExperienceViewModel,
                actions = this@GuestExperienceViewModel
        )
        travelInfoNestedVM = GuestExperienceTravelInfoNestedViewModel(
                dependencyProvider = this@GuestExperienceViewModel,
                actions = this@GuestExperienceViewModel
        )
        observeNestedViewStates()
    }

    private fun observeNestedViewStates() = viewModelScope.launch {
        var shouldThrottle = true
        /**
         * Throttle is applied to the travelInfoNestedVM as we want
         * to prioritize any updates to the UI above the fold, stayInfoNestVm.
         * Throttle is also applied at the combine level to prevent overloading the recyclerview
         * with updates.
         */
        combine(
                stayInfoNestedVM.viewState.asFlow().distinctUntilChanged(),
                diningAndActivitiesNestedVM.viewState.asFlow().distinctUntilChanged(),
                travelInfoNestedVM.viewState.asFlow().throttleLatest(THROTTLE_THRESHOLD),
        ) { stayInfo, diningActivityInfo, travelInfo ->
            if (stayInfo.isLoadComplete) {
                shouldThrottle = false
            }
            listOf(stayInfo, diningActivityInfo, travelInfo)
        }.throttleLatest(THROTTLE_THRESHOLD) { shouldThrottle }.collect { nestedStates ->
            nestedStates.forEach { state ->
                val items = state.getItems()
                displayMap[state.category] = items
            }
            updateTileState()
            if (nestedStates.all { it.isLoadComplete }) {
                CrashReporter.stopTrace(GuestExperienceScreen.TRACE_PARENT)
            }
        }
    }

    private fun updateTileState() {
        val itemList = displayMap.getGenericItems()
        hasCoachMarkItems = itemList.any { (it as? Coachable)?.message != null }
        updateState { copy(itemList = currentState.itemList diffUtil itemList) }
    }

    private suspend fun loadTripAndPropertyInfo(confirmationNumber: String) = coroutineScope {
        CrashReporter.startTransactionTimerProperty(
                GuestExperienceScreen.TRANSACTION,
                GuestExperienceScreen.PROPERTY_TIMER_SHARED_DATA_MAIN
        )

        val tripsDeferred = async {
            tripsRepository.getTrips(status = TripStatus.ACTIVE).observeTrips()
                    .filterTerminalValues().first().value(
                            filterExpired = false
                    )?.getTripById(confirmationNumber)
        }
        val rewardsDeferred = async {
            userRepository.rewards.observeUser()
                    .addTransactionTimerProperty(
                            GuestExperienceScreen.TRANSACTION,
                            GuestExperienceScreen.PROPERTY_TIMER_GET_USER_REWARDS
                    )
                    .filterTerminalValues().first().value()
        }
        val configDeferred = async { loadConfigurations() }

        tripsDeferred.await()?.let { trip ->
            addTripDataToAnalytics()
            propertyRepository.getPropertyInformation(propertyCode = trip.propertyCode)
                    .observeProperty().filterTerminalValues().first().value(
                            filterExpired = false
                    )?.let { propertyInfo ->
                        configDeferred.await()
                        _sharedDataMutableFlow.updateData(
                                trip = trip,
                                propertyInfoModel = propertyInfo,
                                userRewardsModel = rewardsDeferred.await(),
                                planYourStayUrl = getPlanYourStayUrl(propertyInfo)
                        )
                        currentState.heroItem.setPropertyInfo(propertyInfo)
                        updateState {
                            copy(propertyName = propertyInfo.propertyName)
                        }
                        addPropertyDataToAnalytics()
                    }
        }

        CrashReporter.endTransactionTimerProperty(
                GuestExperienceScreen.TRANSACTION,
                GuestExperienceScreen.PROPERTY_TIMER_SHARED_DATA_MAIN
        )

        if (trip == null || userRewardsModel == null || propertyInfoModel == null) {
            displayErrorMessage()
            CrashReporter.failTransaction(GuestExperienceScreen.TRANSACTION)
        } else {
            CrashReporter.endTransaction(GuestExperienceScreen.TRANSACTION)
        }
    }

    private suspend fun loadConfigurations() = coroutineScope {
        val configDeferred = async { configRepository.config().first() }
        configModel = configDeferred.await()
        forceRefreshThreshold = configModel?.stayDetailsForceRefreshThreshold.getOrDefault()
    }

    private suspend fun loadFeatureFlags() {
        isCoachMarksEnabled = featureFlagRepository.isFlagEnabled(
                FeatureFlagEntry.MRT_GUEST_EXPERIENCE_COACH_MARKS
        )
    }

    /**
     * Retrieves the [TripDetailsModel] for the reservation we are trying to view.
     *
     * @param navAction the nav action if one is performed during page load, e.g. What to Expect modal
     */
    private fun observeTripDetails(navAction: String?) = viewModelScope.launch {
        tripDetailsModelState = tripsRepository.getTripDetails(tripId)
        tripDetailsModelState?.observeTripDetails()?.addTransactionTimerProperty(
                GuestExperienceScreen.TRANSACTION,
                GuestExperienceScreen.PROPERTY_TIMER_TRIP_DETAILS_REFRESH
        )?.filterTerminalValues()?.collect { ls ->
            if (ls.isError) {
                displayErrorMessage()
                lastForceRefresh = null
            }

            ls.value(filterExpired = false)?.let { tripDetails ->
                _sharedDataMutableFlow.updateData(tripDetailsModel = tripDetails)
                updateState { copy(status = tripDetailsModel?.status ?: Status.NONE) }
                addTripDataToAnalytics()
                //Show Pre Arrival AJO if there are no extra dialogs to show
                if (navAction.isNullOrEmpty()) {
                    showPreArrivalAJO()
                }
            }
            sendEvent(GuestExperienceEvents.OnUpdate)
        }
    }

    /**
     * Observes Trip Updates for this reservation for unread messages
     */
    private fun observeTripUpdates() = viewModelScope.launch {
        tripsRepository.hasUnreadTripUpdate(
                confirmationNumber = tripId
        ).distinctUntilChanged().collect {
            updateState { copy(hasTripUpdate = it) }
        }
    }

    /**
     * get NUA status for the trip.
     */
    private fun observeTripNUAStatus() = viewModelScope.launch {
        nuaRepository.getTripNUAStatus(tripId)
                .observeNUAStatus()
                .addTransactionTimerProperty(
                        GuestExperienceScreen.TRANSACTION,
                        GuestExperienceScreen.PROPERTY_TIMER_NUA_STATUS
                )
                .filterSuccessfulValues()
                .distinctUntilChangedBy { it.status }
                .collect { nuaTripStatus ->
                    _sharedDataMutableFlow.updateData(nuaTripStatusModel = nuaTripStatus)
                }
    }

    private fun getPlanYourStayUrl(propertyInfo: PropertyInfoModel) =
            configModel?.getWhatToExpectUrl(
                    propertyCode = propertyInfo.propertyCode,
                    brandId = propertyInfo.brandCode.getOrDefault().uppercase(),
                    contentResolver = contentResolver
            )

    /**
     * Send error message.
     *
     * @param messageResId display error message
     */
    private fun displayErrorMessage(messageResId: Int = R.string.API_ERROR_API_IS_DOWN_MESSAGE) {
        sendEvent(
                GuestExperienceEvents.DisplayToast(
                        contentResolver.getString(messageResId),
                        true
                )
        )
    }

    /**
     * This function does a submit check-in with mobileKeyRequested - true
     */
    private fun postMobileKeyRequest(mobileKeyVendor: MobileKeyVendor) = viewModelScope.launch {
        CrashReporter.startTransactionTimerProperty(
                GuestExperienceScreen.TRANSACTION,
                GuestExperienceScreen.PROPERTY_TIMER_MOBILE_KEY_TC
        )
        trip?.let { trip ->
            tripDetailsModel?.let {
                val result = tripsRepository.submitAcceptMobileKeyTC(
                        trip = trip,
                        mobileKeyVendor = mobileKeyVendor,
                        userRewardsLevel = userRewardsModel?.currentLevelType
                )
                result.getApiError()?.let {
                    displayMobileKeyError()
                }
                CrashReporter.endTransactionTimerProperty(
                        GuestExperienceScreen.TRANSACTION,
                        GuestExperienceScreen.PROPERTY_TIMER_MOBILE_KEY_TC,
                        result.getApiError()?.message
                )
                forceUpdate()
            }
        }
    }

    /**
     * Call this function to display the mobile key error toast message.
     */
    private fun displayMobileKeyError() = propertyInfoModel?.phones?.firstOrNull()
            ?.let { hotelNumber ->
                sendEvent(GuestExperienceEvents.DisplayMobileKeyDownloadError(hotelNumber))
            }

    /**
     * Performs navigation action during page load, e.g. What to Expect modal.
     *
     * @param navAction the navigation action to handle.
     * @param surveyId: Form ID which is used to determine which form to show
     * @return true when a navigation action was handled, otherwise false.
     */
    private fun handleNavAction(navAction: String?, surveyId: String?): Boolean {
        var navActionHandled = false
        when (navAction?.uppercase()) {
            NotificationTypes.ExternalDeepLinkNotification.type -> {
                navActionHandled = true
                sendEvent(
                        GuestExperienceEvents.ShowActionDialog(
                                title = R.string.PLAN_YOUR_STAY_TITLE,
                                subtitle = R.string.PLAN_YOUR_STAY_DESCRIPTION,
                                button = R.string.LEARN_MORE,
                                brandCode = propertyInfoModel?.brandCode.orEmpty()
                        )
                )
            }

            NotificationTypes.ProactiveSurveyNotification.type -> {
                if (!surveyId.isNullOrEmpty()) {
                    navActionHandled = true
                    handleInStaySurveyNavAction(surveyId = surveyId)
                } else {
                    TLogger.e(TAG, "Error: In Stay Survey could not be opened due to no survey id")
                }
            }

        }
        return navActionHandled
    }

    /**
     * Handles the creation of the custom params to submit along with the survey feedback
     * and kicks off showing the in stay survey
     *
     * @param surveyId: Form ID which is used to determine which survey form to show
     */
    private fun handleInStaySurveyNavAction(surveyId: String) = sendEvent(
            GuestExperienceEvents.ShowInStaySurvey(
                    surveyId = surveyId
            )
    )

    /**
     * Invokes an AJO trigger for pre-arrival guests.
     * This may result in Adobe SDK displaying content over top Stay page.
     *
     * In the case What to Expect prompt is displayed, this should be invoked after.
     */
    private fun showPreArrivalAJO() {
        if (!didShowPreArrivalAJO && TripUtils.shouldTriggerPreArrivalAJO(
                    trip, tripDetailsModel, dateResolver
            )
        ) {
            val propertyInfo = propertyInfoModel ?: return
            didShowPreArrivalAJO = true
            guestExperienceAnalytics.trackAJOPageOpen(
                    propertyInfo.propertyName,
                    propertyInfo.propertyCode,
                    propertyInfo.brandCode.orEmpty(),
            )
        }
    }

    /**
     * Display the coach messages and notify the sub viewmodels.
     * @param messages The messages to display in a coachmark. The messages will be chained in the
     * order provided.
     */
    private fun showCoachMessages(messages: List<CoachMessage>) = viewModelScope.launch {
        if (!isCoachMarksEnabled || messages.isEmpty()) return@launch

        sendEvent(GuestExperienceEvents.DisplayCoachMarks(messages))
        messages.forEach {
            //Notify SubVM that their message has been shown.
            _coachShownEvents.emit(it)
            //Retain a record of what is shown so we don't show it again during the same state.
            coachMessagesShown.add(it.hashCode())
        }
    }

    private fun showTripUpdatesCoachMark() {
        if (!isCoachMarksEnabled || tripsRepository.getBellIconCoachMarkShownForUserKey()) return

        tripsRepository.setBellIconCoachMarkShownForUserKey()
        val displayCoachesEvent = GuestExperienceEvents.DisplayCoachMarks(
                listOf(
                        CoachMessage(
                                anchorId = R.id.guest_experience_trip_updates_button,
                                title = R.string.GUEST_EXPERIENCE_BELL_ICON_COACH_MARK_TITLE,
                                body = R.string.GUEST_EXPERIENCE_BELL_ICON_COACH_MARK_BODY,
                                button = R.string.GENERAL_OK_BUTTON
                        )
                )
        )
        sendEvent(displayCoachesEvent)
    }

    private fun addTripDataToAnalytics() {
        if (trip != null && tripDetailsModel != null) {
            guestExperienceAnalytics.addTripData(
                    endDate = trip?.endDate.orEmpty(),
                    daysToCheckin = TripUtils.getDaysToCheckIn(dateResolver, trip).toString(),
                    isSMB = tripDetailsModel?.isSMBReservation().toString(),
                    tripStatus = tripDetailsModel?.status?.value.orEmpty()
            )
        }
    }

    private fun addPropertyDataToAnalytics() = propertyInfoModel?.let {
        guestExperienceAnalytics.addPropertyData(
                propertyCode = it.propertyCode,
                brandCode = it.brandCode.orEmpty(),
                propertyCity = it.addressCity.orEmpty(),
                propertyCountry = it.countryCode.orEmpty()
        )
    }

    private fun forceUpdate() {
        tripDetailsModelState?.forceUpdate()
    }
}

private fun MutableStateFlow<GuestExperienceSharedData>.updateData(
        trip: Trip? = null,
        tripDetailsModel: TripDetailsModel? = null,
        propertyInfoModel: PropertyInfoModel? = null,
        userRewardsModel: UserRewardsModel? = null,
        nuaTripStatusModel: NUATripStatusModel? = null,
        planYourStayUrl: String? = null
) {
    val currentData = this.value
    this.value = currentData.copy(
            trip = trip ?: currentData.trip,
            tripDetailsModel = tripDetailsModel ?: currentData.tripDetailsModel,
            propertyInfoModel = propertyInfoModel ?: currentData.propertyInfoModel,
            userRewardsModel = userRewardsModel ?: currentData.userRewardsModel,
            nuaTripStatusModel = nuaTripStatusModel ?: currentData.nuaTripStatusModel,
            planYourStayUrl = planYourStayUrl ?: currentData.planYourStayUrl
    )
}

private fun MutableMap<GuestExperienceCategory, List<GenericItem>>.getGenericItems() =
        GuestExperienceCategory.entries.flatMap {
            this[it].orEmpty()
        }
