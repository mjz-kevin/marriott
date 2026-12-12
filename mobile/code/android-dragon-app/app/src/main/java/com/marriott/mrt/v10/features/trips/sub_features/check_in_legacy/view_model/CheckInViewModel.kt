package com.marriott.mrt.v10.features.trips.sub_features.check_in_legacy.view_model

import android.telephony.PhoneNumberUtils
import androidx.annotation.VisibleForTesting
import androidx.lifecycle.viewModelScope
import com.marriott.components.generic_adapter.GenericItem
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.bonvoy_api.network.proceedOnSuccess
import com.marriott.mrt.core.extensions.contains
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.extensions.getOrFalse
import com.marriott.mrt.core.extensions.getOrTrue
import com.marriott.mrt.core.logging.TLogger
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.util.IntegerConstants
import com.marriott.mrt.core.vm.MarriottBaseViewModel
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.CHECK_IN_MFA_SKIPPED
import com.marriott.mrt.v10.core.models.persistence.property.PreLoadPropertyInfoDao
import com.marriott.mrt.v10.core.models.persistence.property.dbRunOrNull
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModel
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.persistence.models.mobile_key.MobileKeyStatus
import com.marriott.mrt.v10.core.persistence.models.payment.PaymentMethodsModel
import com.marriott.mrt.v10.core.persistence.models.trips.Status
import com.marriott.mrt.v10.core.persistence.models.trips.Trip
import com.marriott.mrt.v10.core.persistence.models.trips.TripDetailsModel
import com.marriott.mrt.v10.core.persistence.models.trips.TripStatus
import com.marriott.mrt.v10.core.persistence.models.trips.TripsModel
import com.marriott.mrt.v10.core.persistence.models.trips.TripsParkingModel
import com.marriott.mrt.v10.core.persistence.models.trips.getTripById
import com.marriott.mrt.v10.core.persistence.models.user.UserInfoModel
import com.marriott.mrt.v10.core.persistence.models.user.UserRewardsModel
import com.marriott.mrt.v10.core.persistence.models.user.primaryOrFirst
import com.marriott.mrt.v10.core.repositories.MRTCustomerModelState
import com.marriott.mrt.v10.core.repositories.cobrand.CoBrandRepository
import com.marriott.mrt.v10.core.repositories.config.ConfigRepository
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.repositories.mobile_key.MobileKeyRepository
import com.marriott.mrt.v10.core.repositories.mobile_key.builders_legacy.MobileKeyRegistrationType
import com.marriott.mrt.v10.core.repositories.paymentmethods.PaymentMethodsRepository
import com.marriott.mrt.v10.core.repositories.paymentmethods.observePaymentMethods
import com.marriott.mrt.v10.core.repositories.properties.PropertyRepository
import com.marriott.mrt.v10.core.repositories.properties.observeProperty
import com.marriott.mrt.v10.core.repositories.trips.DTTTripsRouter
import com.marriott.mrt.v10.core.repositories.trips.TripsRepository
import com.marriott.mrt.v10.core.repositories.trips.observeTripDetails
import com.marriott.mrt.v10.core.repositories.trips.observeTrips
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.repositories.user.observeUser
import com.marriott.mrt.v10.core.util.DateUtils.hasElapsedNDaysToToday
import com.marriott.mrt.v10.core.util.DeviceUtils
import com.marriott.mrt.v10.core.util.RewardLevelTypes
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.core.util.date.formatDate
import com.marriott.mrt.v10.core.util.filterTerminalValues
import com.marriott.mrt.v10.features.common.fraud_mitigation.DefaultFraudMitigationManager
import com.marriott.mrt.v10.features.common.fraud_mitigation.FraudMitigationManager
import com.marriott.mrt.v10.features.trips.common.MobileKeyDeviceRegistrator
import com.marriott.mrt.v10.features.trips.common.MobileKeyRegistratorImpl
import com.marriott.mrt.v10.features.trips.common.RegistrationResult
import com.marriott.mrt.v10.features.trips.common.VerifyDeviceRegistrationParams
import com.marriott.mrt.v10.features.trips.common.adapter_model.BillingInformationItem
import com.marriott.mrt.v10.features.trips.common.adapter_model.PropertyDirectionsCallback
import com.marriott.mrt.v10.features.trips.common.adapter_model.PropertyDirectionsItem
import com.marriott.mrt.v10.features.trips.common.adapter_model.ReservationNumberItem
import com.marriott.mrt.v10.features.trips.common.adapter_model.TripsSelectionItem
import com.marriott.mrt.v10.features.trips.common.adapter_model.TripsSelectionItemActionCallback
import com.marriott.mrt.v10.features.trips.common.util.TripUtils.isPriorityLateCheckoutEligible
import com.marriott.mrt.v10.features.trips.common.util.TripUtils.isPropertyExcludedForOnity
import com.marriott.mrt.v10.features.trips.common.util.TripsContentProvider
import com.marriott.mrt.v10.features.trips.sub_features.check_in.CheckInUtils
import com.marriott.mrt.v10.features.trips.sub_features.check_in.CheckInUtils.Currency.shouldAllowCurrencySelection
import com.marriott.mrt.v10.features.trips.sub_features.check_in.CheckInUtils.LateCheckout.standardCheckOutTime
import com.marriott.mrt.v10.features.trips.sub_features.check_in.analytics.CheckInAnalytics
import com.marriott.mrt.v10.features.trips.sub_features.check_in.analytics.TrackStateCheckInConfirmationParams
import com.marriott.mrt.v10.features.trips.sub_features.check_in.view_model.LateCheckoutTimes
import com.marriott.mrt.v10.features.trips.sub_features.check_in.view_model.LateCheckoutTimes.LATE_CHECKOUT_TIME_11_AM
import com.marriott.mrt.v10.features.trips.sub_features.check_in.view_model.LateCheckoutTimes.LATE_CHECKOUT_TIME_12_PM
import com.marriott.mrt.v10.features.trips.sub_features.check_in.view_model.LateCheckoutTimes.LATE_CHECKOUT_TIME_1_PM
import com.marriott.mrt.v10.features.trips.sub_features.check_in.view_model.LateCheckoutTimes.LATE_CHECKOUT_TIME_2_PM
import com.marriott.mrt.v10.features.trips.sub_features.check_in.view_model.LateCheckoutTimes.LATE_CHECKOUT_TIME_3_PM
import com.marriott.mrt.v10.features.trips.sub_features.check_in.view_model.LateCheckoutTimes.LATE_CHECKOUT_TIME_4_PM
import com.marriott.mrt.v10.features.trips.sub_features.check_in.view_model.MFACheckInEvent
import com.marriott.mrt.v10.features.trips.sub_features.check_in.view_model.MFASecureYourAccountAnalytics
import com.marriott.mrt.v10.features.trips.sub_features.check_in_legacy.adapter.CheckInAboutYourStayItem
import com.marriott.mrt.v10.features.trips.sub_features.check_in_legacy.adapter.CheckInButtonActionCallback
import com.marriott.mrt.v10.features.trips.sub_features.check_in_legacy.adapter.CheckInConfirmationEliteBenefitsItem
import com.marriott.mrt.v10.features.trips.sub_features.check_in_legacy.adapter.CheckInConfirmationSkeletonItem
import com.marriott.mrt.v10.features.trips.sub_features.check_in_legacy.adapter.CheckInCustomizationsItem
import com.marriott.mrt.v10.features.trips.sub_features.check_in_legacy.adapter.CheckInDialogMessage
import com.marriott.mrt.v10.features.trips.sub_features.check_in_legacy.adapter.CheckInDisclaimerItem
import com.marriott.mrt.v10.features.trips.sub_features.check_in_legacy.adapter.CheckInEliteBenefitsItem
import com.marriott.mrt.v10.features.trips.sub_features.check_in_legacy.adapter.CheckInErrorSnackBar
import com.marriott.mrt.v10.features.trips.sub_features.check_in_legacy.adapter.CheckInGenericButton
import com.marriott.mrt.v10.features.trips.sub_features.check_in_legacy.adapter.CheckInHeaderItem
import com.marriott.mrt.v10.features.trips.sub_features.check_in_legacy.adapter.CheckInHeaderSkeletonItem
import com.marriott.mrt.v10.features.trips.sub_features.check_in_legacy.adapter.CheckInMobileKeyItem
import com.marriott.mrt.v10.features.trips.sub_features.check_in_legacy.adapter.CheckInRadioOptionItem
import com.marriott.mrt.v10.features.trips.sub_features.check_in_legacy.adapter.CheckInRadioOptionItemActionCallback
import com.marriott.mrt.v10.features.trips.sub_features.check_in_legacy.adapter.CheckInSelectionDescriptionItem
import com.marriott.mrt.v10.features.trips.sub_features.check_in_legacy.adapter.CheckInSkeletonItem
import com.marriott.mrt.v10.features.trips.sub_features.check_in_legacy.adapter.MobileKeyItemActionCallBack
import com.marriott.mrt.v10.features.trips.sub_features.check_in_legacy.adapter.MobileKeyViewType
import com.marriott.mrt.v10.features.trips.sub_features.mobile_key.common.MobileKeyAnalyticsEvent
import com.marriott.mrt.v10.features.trips.sub_features.mobile_key.common.MobileKeyCardAnalytics
import com.marriott.mrt.v10.model.property.HousekeepingType
import com.marriott.mrt.v10.model.property.PropertyHousekeepingModel
import com.marriott.mrt.v10.model.property.PropertyInfoModel
import com.marriott.mrt.v10.model.property.PropertyPoliciesModel
import com.marriott.mrt.v10.ui.common.brands.BrandInfo
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.text.ParseException
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import javax.inject.Inject

/**
 * Check In ViewModel
 */
@HiltViewModel
@Deprecated("Remove when MRTCheckInRefreshFeature feature flag is removed.")
class CheckInViewModel @Inject constructor(
        private val applicationScope: CoroutineScope,
        private val configRepo: ConfigRepository,
        private val userRepo: UserRepository,
        private val tripsRepo: TripsRepository,
        private val propertyRepo: PropertyRepository,
        private val mobileKeyRepo: MobileKeyRepository,
        private val paymentMethodsRepo: PaymentMethodsRepository,
        private val featureFlagRepo: FeatureFlagRepository,
        private val coBrandRepo: CoBrandRepository,
        private val contentResolver: MRTContentResolver,
        private val tripsContentProvider: TripsContentProvider,
        private val dateResolver: MRTDateResolver,
        private val brandInfo: BrandInfo,
        private val dttTripsRouter: DTTTripsRouter,
        private val preLoadPropertyInfoDao: PreLoadPropertyInfoDao,
        private val checkInAnalytics: CheckInAnalytics,
        private val mobileKeyAnalytics: MobileKeyCardAnalytics,
        private val mfaSecureYourAccountAnalytics: MFASecureYourAccountAnalytics
) : MarriottBaseViewModel<CheckInState, CheckInEvents>(checkInAnalytics),
        MobileKeyDeviceRegistrator by MobileKeyRegistratorImpl(
                mobileKeyRepo = mobileKeyRepo,
                mobileKeyAnalytics = mobileKeyAnalytics,
                featureFlagRepository = featureFlagRepo,
                pageName = checkInAnalytics.pageName(),
                tag = TAG
        ),
        PropertyDirectionsCallback,
        TripsSelectionItemActionCallback,
        CheckInRadioOptionItemActionCallback,
        MobileKeyItemActionCallBack,
        CheckInButtonActionCallback {
    private var configModel: ConfigModel? = null
    private var paymentMethodsModel: PaymentMethodsModel? = null
    private var tripDetailsModelState: MRTCustomerModelState<TripDetailsModel>? = null
    private var userInfoModel: UserInfoModel? = null
    private var userRewardsModel: UserRewardsModel? = null
    private var tripsModel: TripsModel? = null
    private var tripDetailsModel: TripDetailsModel? = null
    private var propertyInfoModel: PropertyInfoModel? = null
    private var propertyPoliciesModel: PropertyPoliciesModel? = null

    @Deprecated("Remove propertyHousekeepingModel once DTT feature flag is removed.")
    private var propertyHousekeepingModel: PropertyHousekeepingModel? = null
    private var propertyTimeZone = TimeZone.getDefault()
    private var trip: Trip? = null
    private var showArrivalTimeError = false
    private var showParkingError = false
    private var isSubmittingCheckInRequest: Boolean = false
    private val timeModePM = contentResolver.getString(R.string.STAY_CHECK_IN_ARRIVAL_TIME_PM_LABEL)
    private val timeModeAM = contentResolver.getString(R.string.STAY_CHECK_IN_ARRIVAL_TIME_AM_LABEL)
    private var sourcePageName = ""
    private var isFromPush: Boolean = false

    private val fraudMitigationManager: FraudMitigationManager =
            DefaultFraudMitigationManager(featureFlagRepository = featureFlagRepo)

    private var isUserFraudRiskForAnalytics = false

    private var isInStayHousekeepingAvailable = false

    private val apiTimeFormat by lazy {
        dateResolver.getDateFormatter(R.string.API_PROPERTY_POLICIES_CHECK_IN_TIME)
    }

    private val timeModeOfArrivalTime by lazy {
        dateResolver.getDateFormatter(R.string.AM_PM)
    }

    @VisibleForTesting(otherwise = VisibleForTesting.PRIVATE)
    var staySelections: CheckInStaySelections = CheckInStaySelections()

    private val rewardsLevel: String
        get() = userRewardsModel?.currentLevelDescription.orEmpty()

    private val hasParking: Boolean
        get() = !tripDetailsModel?.parkingOptions.isNullOrEmpty().getOrTrue()

    private val hasPriorityLateCheckOut: Boolean
        get() = isPriorityLateCheckoutEligible(
                userRewards = userRewardsModel,
                propertyInfo = propertyInfoModel,
                config = configModel,
                tripDetails = tripDetailsModel
        )

    /**
     * This variable handles what to do when no parking option is selected.
     * By default noParkingOption is null;
     *
     * On CheckInEligible -> if (location = noParkingOption) user made a selection, but has not checkedIn.
     * On CheckInModifiable -> if (location = noParkingOption) then parking selection code will return ""
     * otherwise code will return an int as provided by API.
     */
    private val isNoParkingSelected: Boolean
        get() {
            return when (tripDetailsModel?.status) {
                Status.CHECK_IN_ELIGIBLE -> staySelections.parkingOption?.location.equals(
                        contentResolver.getString(R.string.STAY_CHECK_IN_NO_PARKING)
                )

                Status.CHECK_IN_MODIFIABLE -> staySelections.parkingOption?.code?.isEmpty() == true
                else -> staySelections.parkingOption?.code == "" // Must handle other Statuses
            }
        }

    /**
     * Parking options are assigned by a parkingModel,
     * The API doesn't provide a parkingModel for noParking, so we have to create one.
     * This default parkingModel is assigned when user has selected noParking.
     * It is also selected by default, on page load if API indicates noParking
     *
     * @Selected: is set to true to trigger selection of RadioGroup
     * @Location: is provided for UI visibility
     */
    private val defaultTripParkingModel by lazy {
        TripsParkingModel(
                code = "",
                description = "",
                price = "",
                selected = true,
                location = contentResolver.getString(R.string.STAY_CHECK_IN_NO_PARKING)
        )
    }

    /**
     * Radio option item for selecting local currency.
     */
    private val localCurrencyRadioItem: CheckInRadioOptionItem by lazy {
        CheckInRadioOptionItem(
                id = STAY_OPTIONS_CURRENCY,
                title = contentResolver.getString(R.string.CHECK_IN_LOCAL_CURRENCY),
                subtitle = contentResolver.getString(
                        R.string.STAY_CHECK_IN_CURRENCY_LOCAL_SUBTITLE,
                        propertyInfoModel?.currency.orEmpty()
                ),
                bottomDivider = true,
                actionCallback = this
        )
    }

    /**
     * Radio option item for selecting alternative currency.
     */
    private val altCurrencyRadioItem: CheckInRadioOptionItem = CheckInRadioOptionItem(
            id = STAY_OPTIONS_CURRENCY,
            title = contentResolver.getString(R.string.STAY_CHECK_OUT_CURRENCY_HOME_BASELINE_BODY),
            subtitle = contentResolver.getString(R.string.STAY_CHECK_IN_CURRENCY_HOME_SMALL_BODY),
            actionCallback = this
    )

    /**
     * The confirmation number of the trip.
     *
     * This is needed to retrieve the associated [TripDetailsModel]. This is a required property
     * that should only be set during [init] and is provided from the originating page.
     */
    private var tripId: String = ""

    val analyticsPageName = checkInAnalytics.pageName()

    private var isTripsDTTEnabled = false
    private var isWelcomeGiftMessageV2Enabled = FeatureFlagEntry.MRT_WELCOME_GIFT_MESSAGES_V2.defaultValueAsBoolean

    /**
     * Starts the initial loading of this page.
     *
     * @param confirmationNumber the confirmation number of the trip.
     */
    fun init(confirmationNumber: String, sourcePageName: String, isFromPush: Boolean) {
        this.tripId = confirmationNumber
        this.sourcePageName = sourcePageName
        this.isFromPush = isFromPush
        observeCheckInMFAEvents()
        viewModelScope.launch {
            isTripsDTTEnabled = dttTripsRouter.isReservationDttEnabled(confirmationNumber)
            isWelcomeGiftMessageV2Enabled = featureFlagRepo.isFlagEnabled(
                    FeatureFlagEntry.MRT_WELCOME_GIFT_MESSAGES_V2
            )
            loadCheckInData(confirmationNumber)
            loadConfig()
        }
    }

    override fun buildInitialState() = CheckInState(
            page = CheckInPage.CHECK_IN,
            headerIconContentDescription = R.string.BACK_ADA,
            headerIcon = R.drawable.ic_arrow_back_10,
            checkInHeaderText = R.string.STAY_CHECK_IN_TITLE,
            staySelectionItems = emptyList(),
            backgroundColor = R.color.content_background,
            checkInItemList = listOf(
                    CheckInHeaderSkeletonItem(),
                    CheckInSkeletonItem(displayOverline = true, bottomDivider = true),
                    CheckInSkeletonItem(bottomDivider = true),
                    CheckInSkeletonItem(bottomDivider = true),
                    CheckInSkeletonItem()
            ),
            checkInConfirmationList = listOf(
                    CheckInConfirmationSkeletonItem()
            )
    )

    /**
     * Callback from action dialog button click.
     *
     * @param titleRes the action dialog title res.
     * @param isPositivePress true if positive button was clicked, otherwise false.
     */
    fun handleAction(titleRes: Int?, isPositivePress: Boolean?) {
        val positivePress = isPositivePress ?: return
        when (titleRes) {
            R.string.MOBILE_KEY_MFA_PROMPT_TITLE -> {
                if (positivePress) {
                    mfaSecureYourAccountAnalytics.trackMFASecureYourAccountActivated()
                    CrashReporter.startTransaction(CrashReporterConstants.TRANSACTION_CHECK_IN_MFA)
                    sendEvent(CheckInEvents.NavigateToMFAOptIn)
                } else {
                    mfaSecureYourAccountAnalytics.trackMFA2StepAuthDeclineSelected()
                    displayDialogMessage(
                            CheckInDialogMessage(
                                    title = contentResolver.getString(
                                            R.string.MOBILE_KEY_MFA_SKIP_VERIFICATION_TITLE
                                    ),
                                    body = contentResolver.getString(
                                            R.string.MOBILE_KEY_MFA_SKIP_VERIFICATION_BODY
                                    ),
                                    positiveButton = contentResolver.getString(
                                            R.string.CONTINUE_BUTTON_TITLE
                                    ),
                                    negativeButton = contentResolver.getString(
                                            R.string.GENERAL_GO_BACK_TITLE
                                    ),
                                    positiveButtonCallback = { proceedWithoutKey() },
                                    negativeButtonCallback = { showMFAOptInPrompt() },
                                    isCancelable = false
                            )
                    )
                }
            }
        }
    }

    /**
     * Displays MFA Opt-in prompt needed to request MK.
     */
    private fun showMFAOptInPrompt() {
        mfaSecureYourAccountAnalytics.trackMFASecureYourAccountModalPageLoad()
        sendEvent(
                CheckInEvents.ShowActionDialog(
                        icon = R.drawable.ic_shield_10,
                        title = R.string.MOBILE_KEY_MFA_PROMPT_TITLE,
                        subtitle = R.string.MOBILE_KEY_MFA_PROMPT_REASON,
                        positiveButton = R.string.TURN_ON_BUTTON_LABEL,
                        negativeButton = R.string.SKIP_BUTTON_LABEL,
                        brandCode = "" // Secure your account should not have a brand code.
                )
        )
    }

    /**
     * Retrieves [ConfigModel] then updates UI if other check-in data has been loaded.
     */
    private fun loadConfig() = viewModelScope.launch {
        configRepo.config().collect { config ->
            configModel = config
            setStaySelections()
            setCheckInItemList()
        }
    }

    /**
     * Retrieves [UserInfoModel], [UserRewardsModel] and [paymentMethodsModel] then updates UI if other check-in data has been loaded.
     */
    private fun loadCheckInData(confirmationNumber: String) = viewModelScope.launch {
        proceedOnSuccess(
                userRepo.rewards.observeUser().filterTerminalValues().first(),
                userRepo.userInfo.observeUser().filterTerminalValues().first(),
                paymentMethodsRepo.customerPaymentMethods.observePaymentMethods().filterTerminalValues().first(),
                tripsRepo.getTrips(
                        status = TripStatus.ACTIVE
                ).observeTrips().filterTerminalValues().first(),
                onSuccessCallback = { userRewards, userInfo, paymentMethods, trips ->
                    userRewardsModel = userRewards
                    userInfoModel = userInfo
                    paymentMethodsModel = paymentMethods
                    tripsModel = trips
                    trip = trips.getTripById(confirmationNumber)

                    // use configModel unless its not loaded yet, if it is null, pull down and use the first result from config repo
                    val config = configModel ?: configRepo.config().first()
                    initCheckInFraudScenarios(trips, userRewards, paymentMethods, config)

                    trip?.let {
                        // Load the property policies for this trip.
                        loadPropertyPolicies(propertyCode = it.propertyCode)
                        // Load the Trip Details
                        loadTripDetails(confirmationNumber = confirmationNumber)
                        // Load the property info for this trip.
                        loadPropertyInfo(propertyCode = it.propertyCode)
                        //  Load the property housing for this trip.
                        loadPropertyHousing(propertyCode = it.propertyCode)
                    } ?: run {
                        sendEvent(
                                CheckInEvents.DisplayErrorMessage(
                                        contentResolver.getString(
                                                R.string.API_ERROR_API_IS_DOWN_MESSAGE
                                        )
                                )
                        )
                    }

                    setCheckInItemList()
                },
                onFailureCallback = {
                    sendEvent(
                            CheckInEvents.DisplayErrorMessage(
                                    contentResolver.getString(
                                            R.string.API_ERROR_API_IS_DOWN_MESSAGE
                                    )
                            )
                    )
                }
        )
    }

    private suspend fun initCheckInFraudScenarios(
            tripsModel: TripsModel,
            userRewards: UserRewardsModel,
            paymentMethodsModel: PaymentMethodsModel,
            config: ConfigModel,
    ) {
        fraudMitigationManager.registerFraudScenarios(
                CheckInFraudScenarioNewAccount(
                        featureFlagEntry = FeatureFlagEntry.MOBILE_KEY_FRAUD_SCENARIO_NEW_ACCOUNT,
                        dateResolver = dateResolver,
                        userRewards = userRewards,
                        config = config,
                ),
                CheckInFraudScenario1(
                        featureFlagEntry = FeatureFlagEntry.MOBILE_KEY_FRAUD_SCENARIO_1,
                        dateResolver = dateResolver,
                        userRewards = userRewards,
                        config = config,
                        paymentMethodsModel = paymentMethodsModel,
                ),
                CheckInFraudScenario2(
                        featureFlagEntry = FeatureFlagEntry.MOBILE_KEY_FRAUD_SCENARIO_2,
                        dateResolver = dateResolver,
                        userRewards = userRewards,
                        config = config,
                        tripsModel = tripsModel,
                ),
        )

        isUserFraudRiskForAnalytics = fraudMitigationManager.isFraudRisk(ignoreFeatureFlags = true)
    }

    /**
     * Retrieves the [TripDetailsModel] for the reservation we are trying to check in to.
     *
     * @param confirmationNumber the trip's confirmation number.
     */
    private fun loadTripDetails(
            confirmationNumber: String
    ) = viewModelScope.launch {
        tripDetailsModelState = tripsRepo.getTripDetails(confirmationNumber)
        tripDetailsModelState?.observeTripDetails()?.filterTerminalValues()?.collect { ls: LoadingState<TripDetailsModel> ->
            when (ls) {
                is LoadingState.Success -> {
                    tripDetailsModel = ls.value
                    trackInitiateCheckIn(ls.value)
                    setStaySelections()
                    setCheckInItemList()
                }

                else -> {
                    sendEvent(
                            CheckInEvents.DisplayErrorMessage(
                                    contentResolver.getString(
                                            R.string.API_ERROR_API_IS_DOWN_MESSAGE
                                    )
                            )
                    )
                }
            }
        }
    }

    /**
     * Tracks check-in initiated event.
     *
     * This must be called after [tripDetailsModel] and [isUserFraudRiskForAnalytics] are initialized.
     */
    private fun trackInitiateCheckIn(tripDetails: TripDetailsModel) {
        // Fraud Check for Check In initiated (no FF required)
        checkInAnalytics.trackInitiateCheckIn(
                sourcePageName = sourcePageName,
                isUserFraudRisk = isUserFraudRiskForAnalytics,
                isInitialCheckIn = tripDetails.status == Status.CHECK_IN_ELIGIBLE,
                reservationNumber = tripDetails.confirmationNumber,
                isFromPush = isFromPush,
                isOTAReservation = tripDetails.isOTA,
                agentId = tripDetails.agentId,
                creatorId = tripDetails.creatorId,
        )
    }

    // TODO: We already have an ongoing CheckInViewModel refactor branch where we clean all of these detekt issues up
    // TODO: See APP-25087 or origin/feature/dev/no_ticket/Check-In-Refactor branch
    @Suppress("LongMethod")
    private fun setStaySelections() {
        val tripDetails = tripDetailsModel
        val propertyInfo = propertyInfoModel
        val config = configModel

        if (tripDetails == null || propertyInfo == null || config == null) {
            return
        }

        // The guest's housekeeping selection (accepted or declined), defaults to false
        val housekeepingOption = CheckInUtils.Housekeeping.getHousekeepingStaySelection(
                propertyPlan = CheckInUtils.Housekeeping.getPropertyPlan(
                        propertyHousekeeping = propertyHousekeepingModel,
                        tripDetails = tripDetails,
                        isTripsDTTEnabled = isTripsDTTEnabled
                ),
                tripsHousekeepingDetails = tripDetails.housekeeping
        ).getOrFalse()

        // If check-in modifiable, we need to set the recyclerview to previously selected values
        if (tripDetails.status == Status.CHECK_IN_MODIFIABLE) {
            val arrivalTime = dateResolver.genericTimeParse(
                    tripDetails.estimatedTimeOfArrival
            )?.let {
                dateResolver.getStandardTimeFromDate(it)
            }
            val departureTime = LateCheckoutTimes.fromApiValue(tripDetails.estimatedTimeOfDeparture)

            staySelections = CheckInStaySelections(
                    arrivalTime = arrivalTime.orEmpty(),
                    timeMode = when (
                        getAmOrPmFromEstimatedTimeOfArrival(
                                tripDetails.estimatedTimeOfArrival
                        ) == timeModeAM
                    ) {
                        true -> timeModeAM
                        false -> timeModePM
                    },
                    lateCheckoutTime = departureTime,
                    parkingOption = if (tripDetails.parkingOptions.isEmpty()) {
                        null
                    } else {
                        tripDetails.parkingOptions.find { it.selected }
                                ?: defaultTripParkingModel
                    },
                    currencySelection = if (!shouldAllowCurrencySelection(
                                    isTripsDTTEnabled,
                                    tripDetails,
                                    propertyInfo
                            )
                    ) {
                        CurrencySelection.NONE
                    } else if (tripDetails.currency.currencyCode == tripDetails.currency.altCurrencyCode) {
                        CurrencySelection.ALTERNATIVE
                    } else {
                        CurrencySelection.LOCAL
                    },
                    isMobileKeyAdded = tripDetails.roomDetails.mobileKeyStatus == MobileKeyStatus.KEY_REQUESTED,
                    housekeepingOption = housekeepingOption
            )
        } else {
            // Set the late checkout selection
            staySelections.lateCheckoutTime = propertyPoliciesModel.standardCheckOutTime

            // Set the currency selection
            val currencyOption = tripDetails.currency.currencyCode.lowercase(Locale.getDefault())

            if (isTripsDTTEnabled) {
                staySelections.currencySelection = when {
                    !tripDetails.currency.isCurrencyChangeAllowed.getOrFalse() -> CurrencySelection.NONE
                    currencyOption.isEmpty() -> CurrencySelection.LOCAL
                    else -> CurrencySelection.ALTERNATIVE
                }
            } else {
                staySelections.currencySelection = when {
                    CURRENCY_CODE_NONE.equals(currencyOption, true) -> CurrencySelection.NONE
                    CURRENCY_CODE_LOCAL.equals(currencyOption, true) -> CurrencySelection.LOCAL
                    else -> CurrencySelection.ALTERNATIVE
                }
            }
            // MK defaulted false
            staySelections.isMobileKeyAdded = false
            staySelections.housekeepingOption = housekeepingOption
        }
    }

    /**
     *This function is used to get AM PM from 24hour service response
     * @param _24HourTime: Comes from Server response
     * @return AM or PM
     */
    private fun getAmOrPmFromEstimatedTimeOfArrival(
            _24HourTime: String
    ): String = apiTimeFormat.parse(_24HourTime).run {
        timeModeOfArrivalTime.formatDate(this)
    }

    /**
     * Retrieves the [PropertyInfoModel] for the property of this reservation.
     *
     * @param propertyCode the property code of the hotel.
     */
    private fun loadPropertyInfo(
            propertyCode: String
    ) = viewModelScope.launch {
        propertyRepo.getPropertyInformation(propertyCode = propertyCode)
                .observeProperty()
                .filterTerminalValues()
                .collect {
                    if (it is LoadingState.Success) {
                        propertyInfoModel = it.value
                        //This is required for determining the Arrival time
                        getPropertyTimeZoneFromDB()?.run {
                            propertyTimeZone = this
                        }
                        setStaySelections()
                        // Update UI if other check-in data has loaded, otherwise wait.
                        setCheckInItemList()
                    } else {
                        sendEvent(
                                CheckInEvents.DisplayErrorMessage(
                                        contentResolver.getString(
                                                R.string.API_ERROR_API_IS_DOWN_MESSAGE
                                        )
                                )
                        )
                    }
                }
    }

    /**
     * Retrieves the [PropertyPoliciesModel] for the property of this reservation.
     *
     * @param propertyCode the property code of the hotel.
     */
    private fun loadPropertyPolicies(
            propertyCode: String
    ) = viewModelScope.launch {
        propertyRepo.getPolicyInformation(propertyCode = propertyCode)
                .observeProperty().filterTerminalValues()
                .collect {
                    if (it is LoadingState.Success) {
                        propertyPoliciesModel = it.value
                        // Update UI if other check-in data has loaded, otherwise wait.
                        setCheckInItemList()
                    } else {
                        sendEvent(
                                CheckInEvents.DisplayErrorMessage(
                                        contentResolver.getString(
                                                R.string.API_ERROR_API_IS_DOWN_MESSAGE
                                        )
                                )
                        )
                    }
                }
    }

    /**
     * Retrieves the [PropertyHousekeepingModel] for the reservation we are trying to check in to.
     *
     * @param propertyCode the property code of the hotel.
     */
    @Deprecated(
            "Remove loadPropertyHousing once DTT feature flag is removed. " +
                    "propertyHousekeepingModel is not needed in future state " +
                    "where we will get HK data from tripDetailsModel.housekeeping"
    )
    private fun loadPropertyHousing(
            propertyCode: String
    ) = viewModelScope.launch {
        propertyRepo.getHousekeeping(propertyCode = propertyCode)
                .observeProperty().filterTerminalValues()
                .collect {
                    if (it is LoadingState.Success) {
                        propertyHousekeepingModel = it.value
                        setStaySelections()
                        setCheckInItemList()
                    } else {
                        sendEvent(
                                CheckInEvents.DisplayErrorMessage(
                                        contentResolver.getString(
                                                R.string.API_ERROR_API_IS_DOWN_MESSAGE
                                        )
                                )
                        )
                    }
                }
    }

    /**
     * This function is used to create the Stay Selections page
     * Stay Selections are: Parking, Housekeeping, lateCheckout, and Currency.
     *
     * @param selectionHeader sets the header title for each page
     * @param selectionList sets the genericItem list for users to make a selection
     */
    private fun showStaySelections(selectionHeader: Int, selectionList: List<GenericItem>) {
        updateState(
                currentState.copy(
                        page = CheckInPage.STAY_SELECTION,
                        checkInHeaderText = selectionHeader,
                        staySelectionItems = selectionList,
                        headerIconContentDescription = R.string.BACK_ADA,
                        headerIcon = R.drawable.ic_arrow_back_10,
                )
        )
    }

    /**
     * Sets viewState for Check-in page.
     */
    private fun showCheckIn() {
        updateState(
                currentState.copy(
                        checkInHeaderText = R.string.STAY_CHECK_IN_TITLE,
                        page = CheckInPage.CHECK_IN,
                        headerIconContentDescription = R.string.BACK_ADA,
                        headerIcon = R.drawable.ic_arrow_back_10,
                        staySelectionItems = emptyList()
                )
        )
    }

    /**
     * Sets the viewState for Check-in Confirmation page
     */
    private fun showCheckInConfirmation() {
        val userRewards = userRewardsModel ?: return
        val tripDetails = tripDetailsModel ?: return
        val propertyInfo = propertyInfoModel ?: return
        val configModel = configModel ?: return
        val trip = trip ?: return

        checkInAnalytics.trackStateCheckInConfirmationPage(
                TrackStateCheckInConfirmationParams(
                        mobileKeyAdded = staySelections.isMobileKeyAdded,
                        reservationNumber = this.tripId,
                        currencySelectedToSubmit = getCurrencySelectedToSubmit(),
                        lateCheckOutRequest = hasPriorityLateCheckOut,
                        isInitialCheckIn = tripDetailsModel?.status == Status.CHECK_IN_ELIGIBLE,
                        housekeepingPlan = CheckInUtils.Housekeeping.getPropertyPlan(
                                propertyHousekeeping = propertyHousekeepingModel,
                                tripDetails = tripDetails,
                                isTripsDTTEnabled = isTripsDTTEnabled
                        ),
                        housekeepingOption = staySelections.housekeepingOption,
                        isOTAReservation = tripDetails.isOTA,
                        agentId = tripDetails.agentId,
                        creatorId = tripDetails.creatorId,
                        isUserFraudRisk = isUserFraudRiskForAnalytics,
                )
        )

        updateState(
                currentState.copy(
                        page = CheckInPage.CHECK_IN_CONFIRMATION,
                        checkInHeaderText = R.string.STAY_CHECK_IN_CONFIRMATION_TITLE,
                        headerIcon = R.drawable.ic_close_10,
                        backgroundColor = R.color.base_background,
                        headerIconContentDescription = R.string.CLOSE_ADA,
                        checkInConfirmationList = createCheckInConfirmationList(
                                propertyInfo = propertyInfo,
                                tripDetails = tripDetails,
                                userRewards = userRewards,
                                configModel = configModel,
                                trip = trip
                        )
                )
        )
        sendEvent(CheckInEvents.ResetMotionLayoutToExpanded)
    }

    /**
     * This function updates the genericItems required
     * to display the Check-In page.
     */
    private fun setCheckInItemList() = viewModelScope.launch {
        // Update UI if all check-in data was fetched, otherwise return.
        val config = configModel ?: return@launch
        val paymentMethods = paymentMethodsModel ?: return@launch
        val userRewards = userRewardsModel ?: return@launch
        val userInfo = userInfoModel ?: return@launch
        val tripDetails = tripDetailsModel ?: return@launch
        val propertyInfo = propertyInfoModel ?: return@launch
        propertyPoliciesModel ?: return@launch
        val trip = trip ?: return@launch

        val items = createCheckInItemList(
                config = config,
                paymentMethods = paymentMethods,
                userRewards = userRewards,
                userInfo = userInfo,
                tripDetails = tripDetails,
                propertyInfo = propertyInfo,
                propertyHouseKeeping = propertyHousekeepingModel,
                trip = trip
        )

        val viewState = currentState.copy(
                checkInItemList = items
        )

        updateState(updated = viewState)
    }

    /**
     * The default arrival time for the property based on [PropertyPoliciesModel.checkInTime].
     *
     * @returns a [Calendar] set to property's default check-in time on start date.
     */
    private fun getPropertyArrivalTime(): Calendar? {
        if (propertyPoliciesModel?.checkInTime.isNullOrBlank()) {
            //Default to standard arrival time (4PM)
            return getStandardArrivalTime()
        }

        val propertyCheckInTime = propertyPoliciesModel?.checkInTime
        val startDate = trip?.startDate ?: return null
        val propertyArrivalTime = Calendar.getInstance(propertyTimeZone)

        return try {
            val dateFormat = contentResolver.getString(R.string.API_DEFAULT_FORMAT)
            val timeFormat = contentResolver.getString(R.string.API_PROPERTY_POLICIES_CHECK_IN_TIME)
            val df = SimpleDateFormat("$dateFormat $timeFormat", Locale.getDefault())
            df.timeZone = propertyTimeZone
            df.parse("$startDate $propertyCheckInTime")?.let { date ->
                propertyArrivalTime.time = date
                propertyArrivalTime
            }
        } catch (e: ParseException) {
            TLogger.e(TAG, "Exception parsing date: $startDate and time: $propertyCheckInTime", e)
            null
        }
    }

    /**
     * The standard arrival time of 4PM on start date.
     *
     * @return a [Calendar] set to 4PM on trip's start date.
     */
    private fun getStandardArrivalTime(): Calendar? {
        val startDate = trip?.startDate ?: return null
        return getCalendar(
                date = startDate,
                time = STANDARD_ARRIVAL_TIME,
                timeZone = propertyTimeZone
        )
    }

    /**
     * The earliest time guest may request check-in.
     *
     * @return a [Calendar] set to 8AM on start date.
     */
    private fun getEarliestCheckInRequestTime(): Calendar? {
        val startDate = trip?.startDate ?: return null
        return getCalendar(
                date = startDate,
                time = EARLIEST_CHECKIN_REQUEST_TIME,
                timeZone = propertyTimeZone
        )
    }

    /**
     * The latest time guest may request check-in.
     *
     * @return a [Calendar] set to 4AM the day after start date.
     */
    private fun getLatestCheckInRequestTime(): Calendar? {
        val startDate = trip?.startDate ?: return null
        val latestArrivalTime = getCalendar(
                date = startDate,
                time = LATEST_CHECKIN_REQUEST_TIME,
                timeZone = propertyTimeZone
        ) ?: return null
        // Add 1 day
        latestArrivalTime.add(Calendar.DAY_OF_YEAR, 1)
        return latestArrivalTime
    }

    /**
     * The earliest time the guest may request check-in given the current date/time.
     *
     * If today is the start date and the time is passed 8AM then we need to calculate how
     * soon the guest may request check-in. If current property time is before 4PM (standard arrival time)
     * then 1-hour from now is earliest guest may check-in. After 4PM, the guest may request check-in as
     * early as 30 minutes from current property time.
     *
     * @return a [Calendar] set the earliest date/time the guest may request check-in.
     */
    private fun getMinimumArrivalTimeFromNow(): Calendar? {
        // 8AM is the earliest time a guest may request check-in
        val earliestCheckInTime = getEarliestCheckInRequestTime() ?: return null

        val currentPropertyTime: Calendar = Calendar.getInstance(propertyTimeZone)

        return if (currentPropertyTime.after(earliestCheckInTime)) {
            if (currentPropertyTime.before(getStandardArrivalTime())) {
                // Add 1 hour when checking in before standard arrival time.
                currentPropertyTime.add(Calendar.HOUR_OF_DAY, IntegerConstants.ONE_HOUR)
            } else {
                // Add need 30 min when checking in after standard arrival time.
                currentPropertyTime.add(Calendar.MINUTE, IntegerConstants.THIRTY_MINUTES)
            }

            // Round up minutes to next 15-minute interval
            val minutes = currentPropertyTime[Calendar.MINUTE]
            val remainder = minutes % 15
            if (remainder > 0) {
                currentPropertyTime.add(Calendar.MINUTE, 15 - remainder)
            }

            currentPropertyTime
        } else {
            earliestCheckInTime
        }
    }

    /**
     * Creates a calendar set to the provided date, time, and time zone.
     *
     * @return a [Calendar] instance set to provided date/time and time zone.
     */
    private fun getCalendar(
            date: String,
            time: String,
            timeZone: TimeZone
    ): Calendar? {
        val standardArrivalTime = Calendar.getInstance(timeZone)
        return try {
            val df = getPropertyDateTimeFormatter(timeZone)
            standardArrivalTime.time = df.parse("$date $time")!!
            standardArrivalTime
        } catch (e: ParseException) {
            TLogger.d(tag = TAG, e.message)
            null
        }
    }

    /**
     * Callback when user taps arrival time, late checkout, parking, or mobile key.
     */
    override fun onTripsSelectionItemClicked(item: TripsSelectionItem) {
        when (item.id) {
            STAY_OPTIONS_ARRIVAL_TIME -> {
                // The default selected arrival time depends on the current property date/time.
                // If the current property date/time is before that property's default arrival time
                // (usually 4PM) then we use property's default time. Otherwise, we calculate the
                // soonest the guest may arrive. See getMinimumArrivalTimeFromNow() for how
                // calculation is made.
                val propertyArrivalTime = getPropertyArrivalTime() ?: return
                val minimumArrivalTimeFromNow = getMinimumArrivalTimeFromNow() ?: return
                val defaultArrivalTime = if (minimumArrivalTimeFromNow.after(propertyArrivalTime)) {
                    minimumArrivalTimeFromNow
                } else {
                    propertyArrivalTime
                }
                val latestCheckInRequestTime = getLatestCheckInRequestTime() ?: return

                val startDate = trip?.startDate?.let {
                    getCalendar(
                            date = it,
                            time = "00:00:00",
                            timeZone = propertyInfoModel?.timeZone ?: TimeZone.getDefault()
                    )
                } ?: return

                checkInAnalytics.trackArrivalTimeClick()
                sendEvent(
                        CheckInEvents.NavigateToArrivalTimeDialog(
                                startDate = startDate,
                                minTime = minimumArrivalTimeFromNow,
                                maxTime = latestCheckInRequestTime,
                                default = defaultArrivalTime,
                                timeZone = propertyTimeZone
                        )
                )
                setCheckInItemList()
            }

            STAY_OPTIONS_PARKING -> {
                showStaySelections(
                        R.string.STAY_CHECK_IN_PARKING_ICON_LABEL,
                        createParkingStaySelectionItemList()
                )
                checkInAnalytics.trackParkingToggleClick()
            }

            STAY_OPTIONS_HOUSEKEEPING -> {
                val propertyPlan = CheckInUtils.Housekeeping.getPropertyPlan(
                        propertyHousekeeping = propertyHousekeepingModel,
                        tripDetails = tripDetailsModel,
                        isTripsDTTEnabled = isTripsDTTEnabled
                )
                // We will ignore the click from the layout if the selection is not enabled
                showStaySelections(
                        R.string.HOUSEKEEPING_TITLE,
                        createHouseKeepingSelectionItemList(propertyPlan)
                )
                checkInAnalytics.trackHousekeepingClick()
            }

            STAY_OPTIONS_LATE_CHECKOUT -> {
                showStaySelections(
                        R.string.CHECK_OUT_TIME_TITLE,
                        createLateCheckoutStaySelectionItemList()
                )
                checkInAnalytics.trackLateCheckoutClick()
            }

            STAY_OPTIONS_CURRENCY -> {
                showStaySelections(
                        R.string.STAY_CHECK_OUT_CURRENCY_HEADING,
                        createCurrencyStaySelectionItemList()
                )
                checkInAnalytics.trackCurrencyClick()
            }
        }
    }

    /**
     * Callback when user selects an arrival time from time picker.
     *
     * @param selectedDateTime the selected date and time
     */
    fun setCheckInArrivalTimeSelections(
            selectedDateTime: Calendar,
    ) {
        staySelections.arrivalTime = dateResolver.getStandardTimeFormatter().formatDate(
                selectedDateTime.time
        )
        staySelections.timeMode = when (selectedDateTime.get(Calendar.AM_PM) == Calendar.AM) {
            true -> timeModeAM
            false -> timeModePM
        }
        showArrivalTimeError = false
        setCheckInItemList()
    }

    /**
     * Callback when user taps a radio option on stay selection page.
     *
     * @see CheckInEvents.NavigateToStaySelection
     */
    override fun onRadioOptionSelected(item: CheckInRadioOptionItem) {
        when (item.id) {
            STAY_OPTIONS_LATE_CHECKOUT -> {
                // update requested late checkout time
                staySelections.lateCheckoutTime = LateCheckoutTimes.fromLabel(
                        label = item.title,
                        contentResolver = contentResolver,
                        dateResolver = dateResolver
                )
                setSelectedRadioOption(item.title)
            }

            STAY_OPTIONS_HOUSEKEEPING -> {
                staySelections.housekeepingOption = item.title == contentResolver.getString(
                        R.string.HOUSEKEEPING_ACCEPT
                )
                setSelectedRadioOption(item.title)
            }

            STAY_OPTIONS_CURRENCY -> {
                // update mobile key
                staySelections.currencySelection = if (item == localCurrencyRadioItem) {
                    CurrencySelection.LOCAL
                } else {
                    CurrencySelection.ALTERNATIVE
                }
                setSelectedRadioOption(item.title)
            }

            STAY_OPTIONS_PARKING -> {
                // update parking option
                val parkingByLocation = getParkingModelByLocation(location = item.title)

                // if null -> no parking was selected;
                // otherwise select option from API
                staySelections.parkingOption = when (parkingByLocation) {
                    null -> defaultTripParkingModel
                    else -> parkingByLocation
                }

                setSelectedRadioOption(item.title)
                showParkingError = false
            }
        }

        viewModelScope.launch {
            // The delay allows the radio button to be visibly selected
            // before navigating the user back to the check-in page.
            delay(750)
            setCheckInItemList()
            navigateBack()
        }
    }

    private fun observeCheckInMFAEvents() = viewModelScope.launch {
        tripsRepo.checkInMFAEvents.collect { mfaEvent ->
            when (mfaEvent) {
                MFACheckInEvent.Cancelled -> {
                    // User abandoned MFA flow
                    CrashReporter.cancelledTransaction(
                            CrashReporterConstants.TRANSACTION_CHECK_IN_MFA,
                            mapOf(CHECK_IN_MFA_SKIPPED to false)
                    )
                }

                MFACheckInEvent.Skipped -> {
                    // User skipped MFA flow using CTA
                    CrashReporter.cancelledTransaction(
                            CrashReporterConstants.TRANSACTION_CHECK_IN_MFA,
                            mapOf(CHECK_IN_MFA_SKIPPED to true)
                    )
                    proceedWithoutKey()
                }

                else -> {
                    // User completed MFA flow
                    CrashReporter.endTransaction(CrashReporterConstants.TRANSACTION_CHECK_IN_MFA)
                    userInfoModel = userInfoModel?.copy(mfaOptIn = true)
                    preValidateCheckIn()
                }
            }
        }
    }

    private fun getParkingModelByLocation(location: String): TripsParkingModel? {
        return tripDetailsModel?.parkingOptions?.firstOrNull { parkingModel ->
            parkingModel.location.equals(location, ignoreCase = true)
        }
    }

    /**
     * Sets the selected radio option in [CheckInState.staySelectionItems]
     * by matching [selectedOptionTitle] against the radio option's label.
     */
    private fun setSelectedRadioOption(selectedOptionTitle: String) {
        currentState.staySelectionItems.forEach { item ->
            (item as? CheckInRadioOptionItem)?.let { radioOptionItem ->
                radioOptionItem.setSelected(radioOptionItem.title == selectedOptionTitle)
            }
        }
    }

    /**
     * Callback when user taps mobile key tooltip.
     */
    override fun onMobileKeyToolTipClicked() {
        sendEvent(CheckInEvents.NavigateToMobileKeyTutorial)
    }

    /**
     * Callback when user taps to add mobile key.
     */
    override fun onToggleMobileKey() {
        checkInAnalytics.trackMobileKeyToggleClick()
        if (staySelections.isMobileKeyAdded.not()) {
            sendEvent(
                    CheckInEvents.ShowMobileKeyAccessPrompts(
                            brandCode = propertyInfoModel?.brandCode.orEmpty(),
                            analyticsPageName = analyticsPageName
                    )
            )
        } else {
            staySelections.isMobileKeyAdded = false
            setCheckInItemList()
        }
    }

    /**
     * Whether the Mobile Key UI should be displayed on check-in.
     */
    private fun shouldShowMobileKeySection(
            tripDetails: TripDetailsModel,
            propertyInfo: PropertyInfoModel,
            config: ConfigModel
    ): Boolean {
        return tripDetails.mobileKeySupported &&
                DeviceUtils.hasBluetooth() &&
                !propertyInfo.isPropertyExcludedForOnity(config.onityExclusionListForMobileKey)
    }

    /**
     * Call this function to create a list of Check-In items based on the current state.
     *
     * @param userInfo user info model which provides the guest name.
     */
    // TODO: We already have an ongoing CheckInViewModel refactor branch where we clean all of these detekt issues up
    // TODO: See APP-25087 or origin/feature/dev/no_ticket/Check-In-Refactor branch
    @Suppress("LongParameterList", "LongMethod", "CyclomaticComplexMethod")
    private suspend fun createCheckInItemList(
            config: ConfigModel,
            paymentMethods: PaymentMethodsModel,
            userRewards: UserRewardsModel,
            userInfo: UserInfoModel,
            tripDetails: TripDetailsModel,
            propertyInfo: PropertyInfoModel,
            propertyHouseKeeping: PropertyHousekeepingModel?,
            trip: Trip
    ): List<GenericItem> {
        val items = mutableListOf<GenericItem>()
        items += CheckInHeaderItem(
                guestName = userInfo.givenName,
                reservationNumber = tripId,
                propertyName = propertyInfo.propertyName,
                propertyImage = propertyInfo.getPrimaryImage()?.imageUrl,
                stayDateAndNights = tripsContentProvider.getStayDateAndNights(
                        trip.startDate,
                        trip.endDate,
                        tripDetails.lengthOfStay
                ),
                numberOfRoomsAndGuests = tripsContentProvider.getReservationDetails(
                        numberOfRooms = tripDetails.numberOfRooms,
                        numberInParty = tripDetails.primaryGuestInfo.numberInParty.getOrDefault()
                ),
                roomDescription = listOfNotNull(
                        tripDetails.roomDetails.roomName,
                        tripDetails.roomDetails.roomDescription
                ).filter { str -> str.isNotEmpty() }.joinToString()
        )

        // TODO: if(tripsAgent == true) Don't add billingInfo, greenChoice, Or CheckOut
        // default arrival time propertyPolicies.checkInTime
        // Arrival Time
        items += TripsSelectionItem(
                id = STAY_OPTIONS_ARRIVAL_TIME,
                title = contentResolver.getString(R.string.STAY_CHECK_IN_ARRIVAL_TIME_ICON_LABEL),
                overlineText = contentResolver.getString(
                        R.string.STAY_CHECK_IN_CUSTOMIZE_YOUR_STAY_TITLE
                ),
                selection = staySelections.arrivalTime,
                guideText = contentResolver.getString(R.string.STAY_CHECK_IN_ARRIVAL_TIME_SUBTITLE),
                bottomDivider = true,
                actionCallback = this,
                errorMessage = if (showArrivalTimeError) {
                    contentResolver.getString(
                            R.string.CHECK_IN_INLINE_ERROR
                    )
                } else {
                    null
                }
        )

        // Parking Selection
        if (tripDetails.parkingOptions.isNotEmpty()) {
            items += TripsSelectionItem(
                    id = STAY_OPTIONS_PARKING,
                    title = contentResolver.getString(R.string.STAY_CHECK_IN_PARKING_ICON_LABEL),
                    selection = staySelections.parkingOption?.location,
                    guideText = contentResolver.getString(
                            R.string.STAY_CHECK_IN_PARKING_OPTIONS_SUBTITLE
                    ),
                    bottomDivider = true,
                    actionCallback = this,
                    errorMessage = if (showParkingError) {
                        contentResolver.getString(
                                R.string.CHECK_IN_INLINE_ERROR
                        )
                    } else {
                        null
                    }
            )
        }

        // Housekeeping
        val propertyPlan = CheckInUtils.Housekeeping.getPropertyPlan(
                propertyHousekeeping = propertyHouseKeeping,
                tripDetails = tripDetails,
                isTripsDTTEnabled = isTripsDTTEnabled
        )

        // HK services provided after checkout due to short stay
        val isShortStay = propertyPlan == HousekeepingType.PLAN_A_EVERY_OTHER_DAY && tripDetails.lengthOfStay == 2
        isInStayHousekeepingAvailable = CheckInUtils.Housekeeping.isHousekeepingAvailable(
                isTripsDTTEnabled = isTripsDTTEnabled,
                isPropertyMigrated = tripDetails.isPropertyMigrated.getOrFalse(),
                housekeepingDetails = tripDetails.housekeeping,
                propertyPlan = propertyPlan,
                lengthOfStay = tripDetails.lengthOfStay
        )
        if (isInStayHousekeepingAvailable || isShortStay) {
            val isModifiable = CheckInUtils.Housekeeping.isHousekeepingModifiable(
                    tripDetails = tripDetails,
                    propertyPlan = propertyPlan,
                    isTripsDTTEnabled = isTripsDTTEnabled,
                    isShortStay = isShortStay

            )

            items += TripsSelectionItem(
                    id = STAY_OPTIONS_HOUSEKEEPING,
                    title = contentResolver.getString(R.string.HOUSEKEEPING_TITLE),
                    selection = when {
                        // when HK is not modifiable we show guide text instead of selection text
                        !isModifiable -> null
                        staySelections.housekeepingOption -> contentResolver.getString(
                                R.string.HOUSEKEEPING_CHECKIN_ACCEPTED_BODY
                        )

                        else -> contentResolver.getString(
                                R.string.HOUSEKEEPING_CHECKIN_DECLINED_BODY
                        )
                    },
                    guideText = when {
                        // when HK is modifiable we show user's selection instead of guide text
                        isModifiable -> null
                        isShortStay -> contentResolver.getString(
                                R.string.HOUSEKEEPING_PREFERENCE_NO_SCHEDULED_SERVICE_BODY
                        )

                        staySelections.housekeepingOption -> contentResolver.getString(
                                R.string.HOUSEKEEPING_CHECKIN_PREVIOUSLY_ACCEPTED_BODY
                        )

                        else -> contentResolver.getString(
                                R.string.HOUSEKEEPING_CHECKIN_PREVIOUSLY_DECLINED_BODY
                        )
                    },
                    bottomDivider = true,
                    actionCallback = this,
                    showArrow = isModifiable,
                    errorMessage = null,
                    isClickable = isModifiable
            )
        }

        // Only users with priority late checkout can request LCO in app.
        if (hasPriorityLateCheckOut) {
            items += TripsSelectionItem(
                    id = STAY_OPTIONS_LATE_CHECKOUT,
                    title = contentResolver.getString(R.string.CHECK_OUT_TIME_TITLE),
                    selection = getCheckOutTimeTitle(
                            propertyPoliciesModel.standardCheckOutTime
                    ),
                    bottomDivider = true,
                    actionCallback = this
            )
        }

        if (shouldAllowCurrencySelection(isTripsDTTEnabled, tripDetails, propertyInfo)) {
            // Currency Selection
            items += TripsSelectionItem(
                    id = STAY_OPTIONS_CURRENCY,
                    title = contentResolver.getString(R.string.STAY_CHECK_OUT_CURRENCY_HEADING),
                    selection = when (staySelections.currencySelection) {
                        CurrencySelection.LOCAL -> contentResolver.getString(
                                R.string.CHECK_IN_LOCAL_CURRENCY
                        )

                        CurrencySelection.ALTERNATIVE -> contentResolver.getString(
                                R.string.STAY_CHECK_OUT_CURRENCY_HOME_BASELINE_BODY
                        )

                        else -> {
                            staySelections.currencySelection = CurrencySelection.LOCAL
                            contentResolver.getString(R.string.CHECK_IN_LOCAL_CURRENCY)
                            // Local is set by default when loading Currency option
                        }
                    },
                    bottomDivider = true,
                    actionCallback = this
            )
        }

        // Mobile Key
        if (shouldShowMobileKeySection(tripDetails, propertyInfo, config)) {
            items += CheckInMobileKeyItem(
                    isMobileKeyChecked = staySelections.isMobileKeyAdded,
                    brandCode = propertyInfo.brandCode.orEmpty(),
                    mobileKeyViewType = getMobileKeyViewType(
                            tripStatus = tripDetails.status,
                            isVisitFrontDesk = fraudMitigationManager.isFraudRisk(),
                            isEditMKOptInEnabled = featureFlagRepo.isFlagEnabled(
                                    FeatureFlagEntry.EDIT_MOBILE_KEY_OPT_IN
                            ),
                            // Checking for null because this value is null if the user hasn't requested a mobile key in the past
                            hasRequestedMobileKey = tripDetails.roomDetails.mobileKeyStatus != null
                    ),
                    actions = this@CheckInViewModel,
            )
        } else {
            //Remove bottom divider from last trip selection item if MK not shown
            (items.last() as? TripsSelectionItem)?.let {
                items[items.size - 1] = it.copy(bottomDivider = false)
            }
        }

        // Billing Info
        if (!tripDetails.isOTA) {
            val paymentMethod = tripDetails.paymentMethods.firstOrNull()
            val creditCard = paymentMethod?.creditCards?.firstOrNull()
            val userCreditCard = paymentMethods.paymentMethods.find {
                it.id == paymentMethod?.id
            }

            items += BillingInformationItem(
                    creditCardPurpose = userCreditCard?.purposeDescription.orEmpty(),
                    creditCardNumber = "••••".plus(creditCard?.lastFourDigits.orEmpty()),
                    creditCardCode = creditCard?.creditCardTypeCode.orEmpty(),
                    creditCardType = creditCard?.creditCardTypeDescription.orEmpty(),
                    isCoBrand = userCreditCard?.isCoBrand ?: false
            )
        }

        items += CheckInGenericButton(
                buttonText = contentResolver.getString(R.string.CHECK_IN_ACTION),
                loadingButtonText = contentResolver.getString(R.string.CHECK_IN_LOADING),
                isLoading = isSubmittingCheckInRequest,
                actions = this
        )

        if (config.anaheimDisclaimerProperties.contains(propertyInfo.propertyCode, true)) {
            items += CheckInDisclaimerItem()
        }

        if (!tripDetails.isOTA) {
            val checkInBenefits = CheckInEliteBenefitsItem(
                    contentResolver = contentResolver,
                    tripsContentProvider = tripsContentProvider,
                    tripDetailsModel = tripDetails,
                    userRewardsModel = userRewards,
                    propertyInfoModel = propertyInfo,
                    configModel = config,
                    isWelcomeGiftMessageV2Enabled = isWelcomeGiftMessageV2Enabled
            )

            if (!isSilverMemberWithLateCheckout(checkInBenefits, userRewards) &&
                    !checkInBenefits.hasNoEliteBenefits() &&
                    !RewardLevelTypes.LevelCode.BASIC.contentEquals(
                            userRewards.currentLevelCode.uppercase(Locale.ROOT)
                    )

            ) {
                /** Add Elite Benefits to view except for:
                 * 1) Silver Members with no LateCheckOut (EdgeCase)
                 * 2) Any Levels with no benefits
                 * 3) All Basic Members
                 **/
                items += checkInBenefits
            }
        }

        return items
    }

    /**
     * Callback when user grants permissions needed to request Mobile Key.
     */
    fun onMobileKeyPermissionsGranted() {
        staySelections.isMobileKeyAdded = true
        setCheckInItemList()
    }

    private fun getCheckOutTimeTitle(lateCheckoutTime: LateCheckoutTimes): String {
        return if (staySelections.lateCheckoutTime == lateCheckoutTime) {
            // Late checkout available but not requested
            contentResolver.getString(
                    R.string.STAY_CHECK_IN_LCO_STANDARD_BODY,
                    staySelections.lateCheckoutTime.getLabel(
                            contentResolver = contentResolver,
                            dateResolver = dateResolver
                    )
            )
        } else {
            // Late checkout is requested
            contentResolver.getString(
                    R.string.STAY_CHECK_IN_LCO_REQUESTED_BODY,
                    staySelections.lateCheckoutTime.getLabel(
                            contentResolver = contentResolver,
                            dateResolver = dateResolver
                    )
            )
        }
    }

    private fun isSilverMemberWithLateCheckout(
            checkInBenefits: CheckInEliteBenefitsItem,
            userRewards: UserRewardsModel
    ): Boolean = RewardLevelTypes.LevelCode.SILVER.contentEquals(
            userRewards.currentLevelCode.uppercase(Locale.ROOT)
    ) &&
            checkInBenefits.showLateCheckOut

    /**
     * Returns a list of adapter items to display the selection page for late checkout time.
     */
    private fun createLateCheckoutStaySelectionItemList(): List<GenericItem> {
        val items = mutableListOf<GenericItem>()
        items += CheckInSelectionDescriptionItem(
                id = STAY_OPTIONS_LATE_CHECKOUT,
                description = contentResolver.getString(
                        R.string.STAY_CHECK_IN_LCO_BENEFITS_MESSAGE,
                        rewardsLevel
                ),
        )

        val isStandardCheckOutTime11AM = propertyPoliciesModel.standardCheckOutTime.name.contentEquals(
                LATE_CHECKOUT_TIME_11_AM.toString()
        )
        if (isStandardCheckOutTime11AM) {
            // Add 11AM Standard time if required by property policy
            items += CheckInRadioOptionItem(
                    id = STAY_OPTIONS_LATE_CHECKOUT,
                    overlineText = contentResolver.getString(
                            R.string.STAY_CHECK_IN_LCO_STANDARD_CHECKOUT_LABEL
                    ),
                    title = LATE_CHECKOUT_TIME_11_AM.getLabel(
                            contentResolver = contentResolver,
                            dateResolver = dateResolver
                    ),
                    initSelectedState = staySelections.lateCheckoutTime == LATE_CHECKOUT_TIME_11_AM,
                    actionCallback = this
            )
        }

        // Depending on 11AM availability will determine if 12PM is standard or requested through (isStandardCheckOutTime11AM)
        items += CheckInRadioOptionItem(
                id = STAY_OPTIONS_LATE_CHECKOUT,
                overlineText = if (isStandardCheckOutTime11AM) {
                    contentResolver.getString(R.string.STAY_CHECK_IN_LCO_BUTTON_LABEL)
                } else {
                    contentResolver.getString(R.string.STAY_CHECK_IN_LCO_STANDARD_CHECKOUT_LABEL)
                },
                title = LATE_CHECKOUT_TIME_12_PM.getLabel(
                        contentResolver = contentResolver,
                        dateResolver = dateResolver
                ),
                initSelectedState = staySelections.lateCheckoutTime == LATE_CHECKOUT_TIME_12_PM,
                bottomDivider = isStandardCheckOutTime11AM,
                actionCallback = this
        )

        // Additional lateCheckoutRequested options
        items += CheckInRadioOptionItem(
                id = STAY_OPTIONS_LATE_CHECKOUT,
                title = LATE_CHECKOUT_TIME_1_PM.getLabel(
                        contentResolver = contentResolver,
                        dateResolver = dateResolver
                ),
                overlineText = if (!isStandardCheckOutTime11AM) {
                    contentResolver.getString(R.string.STAY_CHECK_IN_LCO_BUTTON_LABEL)
                } else {
                    null
                },
                initSelectedState = staySelections.lateCheckoutTime == LATE_CHECKOUT_TIME_1_PM,
                bottomDivider = true,
                actionCallback = this
        )
        items += CheckInRadioOptionItem(
                id = STAY_OPTIONS_LATE_CHECKOUT,
                title = LATE_CHECKOUT_TIME_2_PM.getLabel(
                        contentResolver = contentResolver,
                        dateResolver = dateResolver
                ),
                initSelectedState = staySelections.lateCheckoutTime == LATE_CHECKOUT_TIME_2_PM,
                bottomDivider = true,
                actionCallback = this
        )
        items += CheckInRadioOptionItem(
                id = STAY_OPTIONS_LATE_CHECKOUT,
                title = LATE_CHECKOUT_TIME_3_PM.getLabel(
                        contentResolver = contentResolver,
                        dateResolver = dateResolver
                ),
                initSelectedState = staySelections.lateCheckoutTime == LATE_CHECKOUT_TIME_3_PM,
                bottomDivider = true,
                actionCallback = this
        )
        items += CheckInRadioOptionItem(
                id = STAY_OPTIONS_LATE_CHECKOUT,
                title = LATE_CHECKOUT_TIME_4_PM.getLabel(
                        contentResolver = contentResolver,
                        dateResolver = dateResolver
                ),
                initSelectedState = staySelections.lateCheckoutTime == LATE_CHECKOUT_TIME_4_PM,
                actionCallback = this
        )
        return items
    }

    /**
     * Housekeeping selection list
     * According to UX, if it's plan B, the decline option should be on the top, otherwise - the accept option should be on the top.
     *
     * @param propertyPlan the property's housekeeping plan, e.g. Plan A
     * @return list of generic items for housekeeping selection page
     */
    private fun createHouseKeepingSelectionItemList(
            propertyPlan: HousekeepingType?
    ): List<GenericItem> {
        return if (propertyPlan == HousekeepingType.PLAN_B) {
            listOf<GenericItem>(
                    getHousekeepingSelectionDeclineItem(),
                    getHousekeepingSelectionAcceptItem(propertyPlan)
            )
        } else {
            listOf<GenericItem>(
                    getHousekeepingSelectionAcceptItem(propertyPlan),
                    getHousekeepingSelectionDeclineItem(),
            )
        }
    }

    private fun getHousekeepingSelectionAcceptItem(
            housekeepingType: HousekeepingType?
    ) = CheckInRadioOptionItem(
            id = STAY_OPTIONS_HOUSEKEEPING,
            title = contentResolver.getString(R.string.HOUSEKEEPING_ACCEPT),
            initSelectedState = staySelections.housekeepingOption,
            subtitle = contentResolver.getString(
                    housekeepingType?.preferenceDescription
                            ?: R.string.HOUSEKEEPING_PREFERENCE_PROVIDE_BODY
            ),
            bottomDivider = true,
            actionCallback = this
    )

    private fun getHousekeepingSelectionDeclineItem() = CheckInRadioOptionItem(
            id = STAY_OPTIONS_HOUSEKEEPING,
            title = contentResolver.getString(R.string.HOUSEKEEPING_DECLINE),
            subtitle = contentResolver.getString(
                    R.string.HOUSEKEEPING_PREFERENCE_DO_NOT_PROVIDE_BODY
            ),
            description = if (tripDetailsModel?.lengthOfStay ?: 0 > 6) {
                contentResolver.getString(
                        R.string.HOUSEKEEPING_PREFERENCE_EVERY_SEVEN_DAY_SERVICE_BODY
                )
            } else {
                null
            },
            initSelectedState = !staySelections.housekeepingOption,
            bottomDivider = false,
            actionCallback = this
    )

    /**
     * Returns a list of adapter items to display the selection page for parking.
     */
    private fun createParkingStaySelectionItemList(): List<GenericItem> {
        val items = mutableListOf<GenericItem>()
        items += CheckInSelectionDescriptionItem(
                id = STAY_OPTIONS_PARKING,
                description = contentResolver.getString(
                        R.string.STAY_CHECK_IN_PARKING_OPTIONS_BODY
                ),
        )

        // 'No parking' option
        items += CheckInRadioOptionItem(
                id = STAY_OPTIONS_PARKING,
                title = contentResolver.getString(R.string.STAY_CHECK_IN_NO_PARKING),
                initSelectedState = isNoParkingSelected,
                bottomDivider = true,
                actionCallback = this
        )
        // Other parking options
        val item = tripDetailsModel?.parkingOptions?.last()
        val parkingItems: List<CheckInRadioOptionItem> =
                tripDetailsModel?.parkingOptions?.map { parkingOption ->
                    CheckInRadioOptionItem(
                            id = STAY_OPTIONS_PARKING,
                            title = parkingOption.location,
                            subtitle = parkingOption.price,
                            description = parkingOption.description,
                            initSelectedState = parkingOption == staySelections.parkingOption,
                            bottomDivider = item?.location != parkingOption.location,
                            actionCallback = this
                    )
                }.orEmpty()

        items += parkingItems
        return items
    }

    /**
     * Returns a list of adapter items to display the selection page for currency.
     */
    private fun createCurrencyStaySelectionItemList(): List<GenericItem> {
        val items = mutableListOf<GenericItem>()
        items += CheckInSelectionDescriptionItem(
                id = STAY_OPTIONS_CURRENCY,
                description = contentResolver.getString(R.string.STAY_CHECK_IN_CURRENCY_SUBTITLE),
        )

        // Local currency
        localCurrencyRadioItem.setSelected(
                staySelections.currencySelection == CurrencySelection.LOCAL
        )

        items += localCurrencyRadioItem

        // Alternative currency
        altCurrencyRadioItem.setSelected(
                staySelections.currencySelection == CurrencySelection.ALTERNATIVE
        )
        items += altCurrencyRadioItem
        return items
    }

    /**
     * Generic navigate back
     */
    fun navigateBack() {
        when (currentState.page) {
            CheckInPage.STAY_SELECTION -> {
                showCheckIn()
                sendEvent(CheckInEvents.ClearStaySelections)
            }

            CheckInPage.CHECK_IN_CONFIRMATION -> navigateToStay()
            else -> {
                checkInAnalytics.trackBackButtonClick()
                sendEvent(CheckInEvents.NavigateBack)
            }
        }
    }

    /**
     * This function is provided to navigate back to the stay
     * on CheckInConfirmation page
     */
    fun navigateToStay() = sendEvent(CheckInEvents.NavigateToGuestExperience(tripId))

    override fun onCheckInButtonClicked() {
        preValidateCheckIn()
    }

    private fun findGenericItemPosition(listSelection: String): Int {
        val checkInList = currentState.copy().checkInItemList

        for (position in checkInList.indices) {
            val element = checkInList[position]
            if (element is TripsSelectionItem) {
                if ((element).id == listSelection) {
                    return position
                }
            }
        }
        return 0
    }

    private fun preValidateCheckIn() {
        showParkingError = false
        showArrivalTimeError = false

        // Pre-validation Checks
        if (staySelections.parkingOption?.code == null &&
                staySelections.arrivalTime.isEmpty() &&
                hasParking
        ) {
            //STAY_OPTIONS_ARRIVAL_TIME
            showArrivalTimeError = true
            showParkingError = true
            setCheckInItemList()
            displayErrorAlert(
                    CheckInErrorSnackBar(
                            contentResolver.getString(R.string.CHECK_IN_ARRIVAL_TIME_PARKING_ERROR)
                    )
            )
            sendEvent(
                    CheckInEvents.ScrollToItemPosition(
                            findGenericItemPosition(STAY_OPTIONS_ARRIVAL_TIME)
                    )
            )
        } else if (staySelections.arrivalTime.isEmpty()) {
            showArrivalTimeError = true
            setCheckInItemList()
            displayErrorAlert(
                    CheckInErrorSnackBar(
                            contentResolver.getString(R.string.CHECK_IN_ARRIVAL_TIME_ERROR)
                    )
            )
            sendEvent(
                    CheckInEvents.ScrollToItemPosition(
                            findGenericItemPosition(STAY_OPTIONS_ARRIVAL_TIME)
                    )
            )
        } else if (staySelections.parkingOption?.code == null && hasParking) {
            showParkingError = true
            setCheckInItemList()
            displayErrorAlert(
                    CheckInErrorSnackBar(
                            contentResolver.getString(R.string.CHECK_IN_PARKING_ERROR)
                    )
            )
            sendEvent(
                    CheckInEvents.ScrollToItemPosition(
                            findGenericItemPosition(STAY_OPTIONS_PARKING)
                    )
            )
        } else if (tripDetailsModel != null && !isSubmittingCheckInRequest) {
            viewModelScope.launch {
                if (tripDetailsModel?.mobileKeySupported == true && staySelections.isMobileKeyAdded) {
                    if (shouldShowMFAOptInPrompt()) {
                        setCheckInButtonLoading(false)
                        showMFAOptInPrompt()
                    } else {
                        TLogger.d("MK_CHECK_IN", "Verifying Device Registration")
                        setCheckInButtonLoading(true)
                        attemptMobileKeyRegistration()
                    }
                } else {
                    val tripDetails = tripDetailsModel ?: return@launch
                    val propertyInfo = propertyInfoModel ?: return@launch
                    val config = configModel ?: return@launch

                    setCheckInButtonLoading(true)
                    if (staySelections.isMobileKeyAdded.not() && tripDetailsModel?.status == Status.CHECK_IN_ELIGIBLE &&
                            shouldShowMobileKeySection(
                                    tripDetails, propertyInfo,
                                    config
                            ) && !fraudMitigationManager.isFraudRisk()
                    ) {
                        displayDialogMessage(
                                CheckInDialogMessage(
                                        title = contentResolver.getString(
                                                R.string.STAY_CHECK_IN_WITHOUT_MOBILE_KEY_DIALOG_TITLE
                                        ),
                                        body = contentResolver.getString(
                                                R.string.STAY_CHECK_IN_WITHOUT_MOBILE_KEY_DIALOG_SUB_TITLE
                                        ),
                                        positiveButton = contentResolver.getString(
                                                R.string.CONTINUE_BUTTON_TITLE
                                        ),
                                        negativeButton = contentResolver.getString(
                                                R.string.GENERAL_GO_BACK_TITLE
                                        ),
                                        positiveButtonCallback = { viewModelScope.launch { submitCheckInConfirmation() } },
                                        negativeButtonCallback = { setCheckInButtonLoading(false) },
                                        isCancelable = false
                                )
                        )
                    } else {
                        submitCheckInConfirmation()
                    }
                }
            }
        }
    }

    /**
     * Whether the user should be prompted to turn on MFA.
     *
     * Pre-conditions:
     *  - Arrival MFA feature flag is turned ON
     *  - Enhanced security is turned OFF in settings
     *  - User has US/CA address when MFA US/CA feature flag is turned ON
     *  - We check for mobileKeyStatus == null to know if the user has requested a MK previously
     */
    private suspend fun shouldShowMFAOptInPrompt(): Boolean {
        return if (userInfoModel?.mfaOptIn == false &&
                (
                        (
                                !featureFlagRepo.isFlagEnabled(
                                        FeatureFlagEntry.EDIT_MOBILE_KEY_OPT_IN
                                ) && tripDetailsModel?.status == Status.CHECK_IN_ELIGIBLE
                                ) ||
                                featureFlagRepo.isFlagEnabled(
                                        FeatureFlagEntry.EDIT_MOBILE_KEY_OPT_IN
                                ) && tripDetailsModel?.roomDetails?.mobileKeyStatus == null
                        ) &&
                featureFlagRepo.isFlagEnabled(FeatureFlagEntry.MFA_MOBILE_KEY_PROMPT)
        ) {
            if (featureFlagRepo.isFlagEnabled(FeatureFlagEntry.MFA_USA_AND_CANADA_ONLY_FEATURE)) {
                // MFA is only turned ON for US and Canada users
                userInfoModel?.addresses?.primaryOrFirst()?.isUSorCanadaAddress?.getOrFalse() == true
            } else {
                // MFA is turned ON for all users
                true
            }
        } else {
            // Arrival MFA feature flag is turned OFF or the guest
            // already has enhanced security enabled in settings.
            false
        }
    }

    /**
     * Performs Mobile Key device registration logic then submits check-in.
     */
    private suspend fun attemptMobileKeyRegistration() {
        val trip = trip ?: return
        val tripDetails = tripDetailsModel ?: return
        val vendor = tripDetails.roomDetails.lockVendor ?: return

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
                        registrationType = MobileKeyRegistrationType.CHECK_IN,
                        isPropertyMigrated = tripDetails.isPropertyMigrated
                )
        )
        when (result) {
            RegistrationResult.Complete -> submitCheckInConfirmation()
            is RegistrationResult.Error -> handleMobileKeyRegistrationError(result.isMaxAttempt)
        }
    }

    private suspend fun submitCheckInConfirmation() {
        val trip = trip
        val tripDetails = tripDetailsModel
        val propertyInfo = propertyInfoModel
        val config = configModel

        if (trip == null || tripDetails == null || propertyInfo == null || config == null) {
            return
        }

        CrashReporter.startTransaction(CrashReporterConstants.TRANSACTION_CHECKIN)

        val departureTime = staySelections.lateCheckoutTime
                .takeIf { it != propertyPoliciesModel.standardCheckOutTime }

        val checkInResult = tripsRepo.submitCheckIn(
                params = TripsRepository.SubmitCheckInRepoParams(
                        trip = trip,
                        requestedBy = tripDetails.requestedBy,
                        arrivalTime = getDateToAPIFormat(staySelections.arrivalTime),
                        departureTime = departureTime?.getApiValue(),
                        parkingOption = if (staySelections.parkingOption?.code.isNullOrEmpty()) {
                            null
                        } else {
                            staySelections.parkingOption?.code
                        },
                        currency = getCurrencySelectedToSubmit(),
                        mobileKeyRequested = staySelections.isMobileKeyAdded && shouldShowMobileKeySection(
                                tripDetails,
                                propertyInfo,
                                config,
                        ),
                        houseKeepingRequested = houseKeepingOptionSelectedToSubmit()
                )
        )

        setCheckInButtonLoading(false)

        handleCheckInResult(checkInResult)
    }

    // TODO: We already have an ongoing CheckInViewModel refactor branch where we clean all of these detekt issues up
    // TODO: See APP-25087 or origin/feature/dev/no_ticket/Check-In-Refactor branch
    @Suppress("LongMethod")
    private fun handleCheckInResult(checkInResult: LoadingState<Unit>) {
        if (checkInResult.isSuccess) {
            // Check-in Successful with no issues.
            applicationScope.launch {
                // Adding applicationScope instead of viewModelScope because
                // vmScope has race conditions, which won't update stay details.
                tripsRepo.forceRefreshTripDetails(tripId)
            }
            if (!staySelections.isMobileKeyAdded) {
                trackMobileKeyEvent(MobileKeyAnalyticsEvent.RegistrationSkipped)
            }
            CrashReporter.endTransaction(CrashReporterConstants.TRANSACTION_CHECKIN)
            showCheckInConfirmation()
        } else {
            CrashReporter.failTransaction(CrashReporterConstants.TRANSACTION_CHECKIN)
            val apiError = checkInResult.getApiError()
            val errorMessage: String = apiError?.message.getOrDefault(
                    contentResolver.getString(R.string.API_ERROR_API_IS_DOWN_MESSAGE)
            )
            when {
                apiError?.code == ARRIVAL_TIME_NOTICE -> {
                    displayDialogMessage(
                            CheckInDialogMessage(
                                    title = contentResolver.getString(
                                            R.string.STAY_CHECKING_IN_ERROR
                                    ),
                                    body = errorMessage,
                                    positiveButton = contentResolver.getString(
                                            R.string.GENERAL_DISMISS_BUTTON
                                    ),
                                    isCancelable = false
                            )
                    )
                }

                else -> {
                    displayErrorAlert(
                            CheckInErrorSnackBar(errorMessage)
                    )
                }
            }
        }
    }

    /**
     * Returns the selected HousekeepingOptions if the property is participating in housekeeping else null
     */
    private fun houseKeepingOptionSelectedToSubmit(): Boolean? {
        if (!isInStayHousekeepingAvailable) {
            return null
        }
        return staySelections.housekeepingOption
    }

    private fun setCheckInButtonLoading(isLoading: Boolean) {
        isSubmittingCheckInRequest = isLoading
        setCheckInItemList()
    }

    /**
     * MK callback to retry registering device / bind reservation after first failed attempt.
     */
    private fun tryAgainWithKey() {
        tripDetailsModel?.let {
            setCheckInButtonLoading(true)
            viewModelScope.launch {
                attemptMobileKeyRegistration()
            }
        }
    }

    /**
     * MK callback proceed checking in without MK after one of the following scenarios:
     *      1. Failed attempt to register device or bind reservation
     *      2. User chose to skip MFA verification
     */
    private fun proceedWithoutKey() {
        setCheckInButtonLoading(true)
        staySelections.isMobileKeyAdded = false
        setCheckInItemList()
        viewModelScope.launch {
            submitCheckInConfirmation()
        }
    }

    /**
     * Called when Mobile Key device registration logic fails.
     *
     * @param isMaxRegistrationAttempt true if guest has reached max registration attempt limit.
     */
    private fun handleMobileKeyRegistrationError(isMaxRegistrationAttempt: Boolean) {
        setCheckInButtonLoading(false)
        val titleText: String
        val bodyText: String
        val positiveButtonText: String
        val negativeButtonText = contentResolver.getString(R.string.REGISTRATION_FAIL_SKIP)
        if (isMaxRegistrationAttempt) {
            titleText = contentResolver.getString(R.string.REGISTRATION_RETRY_FAIL_TITLE)
            bodyText = contentResolver.getString(
                    R.string.REGISTRATION_RETRY_FAIL_MOBILE_CHECK_IN_BODY
            )
            positiveButtonText = ""
        } else {
            titleText = contentResolver.getString(R.string.REGISTRATION_FAIL_TITLE)
            bodyText = contentResolver.getString(R.string.REGISTRATION_FAIL_MOBILE_CHECK_IN_BODY)
            positiveButtonText = contentResolver.getString(R.string.TRY_AGAIN)
        }

        displayDialogMessage(
                CheckInDialogMessage(
                        title = titleText,
                        body = bodyText,
                        positiveButton = positiveButtonText,
                        negativeButton = negativeButtonText,
                        positiveButtonCallback = { tryAgainWithKey() },
                        negativeButtonCallback = { proceedWithoutKey() },
                        isCancelable = false
                )
        )
    }

    private fun getCurrencySelectedToSubmit(): String? {
        return if (isTripsDTTEnabled) {
            dttCurrencySelectedToSubmit()
        } else {
            legacyCurrencySelectedToSubmit()
        }
    }

    /**
     * Return alt currency if user selected it or null
     */
    private fun dttCurrencySelectedToSubmit(): String? {
        return if (staySelections.currencySelection == CurrencySelection.ALTERNATIVE) {
            tripDetailsModel?.currency?.altCurrencyCode
        } else {
            null
        }
    }

    /**
     * Return user selected currency or empty string.
     *
     */
    private fun legacyCurrencySelectedToSubmit() = when (staySelections.currencySelection) {
        CurrencySelection.LOCAL -> {
            CURRENCY_CODE_LOCAL // API want "LOC" for Local selection
        }

        CurrencySelection.ALTERNATIVE -> {
            val altCurrency = tripDetailsModel?.currency?.altCurrencyCode.getOrDefault()
            if (altCurrency.lowercase().contentEquals(CURRENCY_CODE_NONE)) {
                "" // API can match Alternative and return "None", which is invalid
            } else {
                altCurrency
            }
        }

        else -> {
            "" // None Scenario
        }
    }

    // TODO: We already have an ongoing CheckInViewModel refactor branch where we clean all of these detekt issues up
    // TODO: See APP-25087 or origin/feature/dev/no_ticket/Check-In-Refactor branch
    @Suppress("LongMethod")
    private fun createCheckInConfirmationList(
            propertyInfo: PropertyInfoModel,
            tripDetails: TripDetailsModel,
            userRewards: UserRewardsModel,
            configModel: ConfigModel,
            trip: Trip
    ): List<GenericItem> {
        val list = arrayListOf<GenericItem>()

        if (userRewards.currentLevelCode.isNotEmpty() && !tripDetails.isVistana && propertyInfo.participatesInRewardsProgram) {
            list += CheckInConfirmationEliteBenefitsItem(
                    tripDetailsModel = tripDetails,
                    userRewardsModel = userRewards,
                    configModel = configModel,
                    propertyInfoModel = propertyInfo,
                    tripsContentProvider = tripsContentProvider,
                    isWelcomeGiftMessageV2Enabled = isWelcomeGiftMessageV2Enabled
            )
        }

        list += CheckInAboutYourStayItem(
                propertyInfo.propertyName,
                tripsContentProvider.getStayDateAndNights(
                        startDate = trip.startDate,
                        endDate = trip.endDate,
                        lengthOfStay = tripDetails.lengthOfStay
                ),
                tripsContentProvider.getReservationDetails(
                        numberOfRooms = tripDetails.numberOfRooms,
                        numberInParty = tripDetails.primaryGuestInfo.numberInParty.getOrDefault()
                ),
                listOfNotNull(
                        tripDetails.roomDetails.roomName,
                        tripDetails.roomDetails.roomDescription
                ).filter { str -> str.isNotEmpty() }.joinToString()
        )

        list += CheckInCustomizationsItem(
                staySelections, propertyInfo.currency.getOrDefault(),
                contentResolver, getCheckoutTime(),
                isInStayHousekeepingAvailable
        )

        list += ReservationNumberItem(reservationNumber = tripId)

        list += PropertyDirectionsItem(
                title = contentResolver.getString(
                        R.string.PROPERTY_MAP_GET_DIRECTIONS_BUTTON_TITLE
                ),
                address = propertyInfo.fullAddress(),
                phoneNumber = PhoneNumberUtils.formatNumber(
                        propertyInfo.phones.firstOrNull().orEmpty(), propertyInfo.countryCode
                ).orEmpty(),
                brandCode = propertyInfo.brandCode.toString(),
                latitude = propertyInfo.latitude.getOrDefault(0.0),
                longitude = propertyInfo.longitude.getOrDefault(0.0),
                countryCode = propertyInfo.countryCode.orEmpty(),
                displayMap = false,
                brandLogo = brandInfo.getBrandLogo(
                        propertyInfo.brandCode,
                        propertyInfo.propertyCode,
                        propertyInfo.hasUniqueLogo
                )
                        .getOrDefault(),
                actions = this@CheckInViewModel,
                sectionMatcher = SECTION_MATCHER_PROPERTY_DIRECTIONS
        )
        return list
    }

    override fun getDirections(lat: Double, long: Double, countryCode: String) {
        sendEvent(
                CheckInEvents.NavigateToMap(
                        lat,
                        long,
                        propertyInfoModel?.propertyName.orEmpty(),
                        propertyInfoModel?.fullAddress().orEmpty(),
                        countryCode
                )
        )
    }

    override fun dialPhoneNumber(phoneNumber: String) {
        sendEvent(CheckInEvents.NavigateToPhoneCall(phoneNumber))
    }

    @VisibleForTesting(otherwise = VisibleForTesting.PRIVATE)
    fun displayErrorDialogForTest(errorDialog: CheckInDialogMessage) {
        displayDialogMessage(errorDialog)
    }

    private fun displayDialogMessage(errorDialog: CheckInDialogMessage) {
        sendEvent(CheckInEvents.DisplayDialogMessage(errorDialog))
    }

    @VisibleForTesting(otherwise = VisibleForTesting.PRIVATE)
    fun displayErrorAlertForTest(errorMessage: CheckInErrorSnackBar) {
        displayErrorAlert(errorMessage)
    }

    private fun displayErrorAlert(errorMessage: CheckInErrorSnackBar) {
        sendEvent(CheckInEvents.DisplayErrorSnackBar(errorMessage))
    }

    private fun trackMobileKeyEvent(event: MobileKeyAnalyticsEvent) = viewModelScope.launch(
            Dispatchers.IO
    ) {
        mobileKeyAnalytics.trackMobileKeyAction(
                event,
                viewName = analyticsPageName,
                propertyCode = trip?.propertyCode.orEmpty(),
                vendorName = tripDetailsModel?.roomDetails?.lockVendor?.name.orEmpty(),
                roomNumber = tripDetailsModel?.roomDetails?.roomNumber.orEmpty()
        )
    }

    private fun getPropertyDateTimeFormatter(timeZone: TimeZone): SimpleDateFormat {
        val dateFormat = contentResolver.getString(R.string.API_DEFAULT_FORMAT)
        val timeFormat = contentResolver.getString(
                R.string.TIME_24H_FORMAT_HOURS_MINUTES_AND_SECONDS
        )
        val df = SimpleDateFormat("$dateFormat $timeFormat", Locale.getDefault())
        df.timeZone = timeZone
        return df
    }

    /**
     * Converts Date to 24h format as requested by the API
     * The time is parsed by the user's devices settings (12/24)
     *  Thu jan 01 15:00:00 -> 15:00:00
     *  @param time: String
     */
    private fun getDateToAPIFormat(time: String): String {
        return SimpleDateFormat(
                contentResolver.getString(R.string.TIME_24H_FORMAT_HOURS_MINUTES_AND_SECONDS)
        ).format(dateResolver.getStandardTimeFormatter().parse(time))
    }
    private fun getCheckoutTime(): String {
        return if (hasPriorityLateCheckOut) {
            getCheckOutTimeTitle(propertyPoliciesModel.standardCheckOutTime)
        } else {
            contentResolver.getString(
                    R.string.STAY_CHECK_IN_LCO_STANDARD_BODY,
                    staySelections.lateCheckoutTime.getLabel(
                            contentResolver = contentResolver,
                            dateResolver = dateResolver
                    )
            )
        }
    }

    /**
     * For fetching the property time zone from the DB (mrt_preload.json).
     */
    private suspend fun getPropertyTimeZoneFromDB() = propertyInfoModel?.let {
        //TODO We cannot rely on gmtOffset value from v2/properties API for getting the right time
        // zone since the value coming is 1hr less than the expected offset and it doesn't consider
        // the daylight saving time. As per iOS and Android legacy code, we use the mrt_preload.json
        // file for getting the timeZone.Unless and until we get this value from GQL API we might
        // need to use it from JSON file.
        dbRunOrNull { preLoadPropertyInfoDao.getPreLoadPropertyInfo(it.propertyCode) }?.run {
            timeZone?.let { timeZone ->
                TimeZone.getTimeZone(timeZone)
            }
        }
    }

    abstract class CheckInFraudScenario(
            featureFlagEntry: FeatureFlagEntry,
            dateResolver: MRTDateResolver,
            userRewards: UserRewardsModel,
            config: ConfigModel,
    ) : FraudMitigationManager.FraudScenario(
            name = featureFlagEntry.flagName,
            featureFlag = featureFlagEntry,
    ) {
        protected val enrollmentDate = userRewards.enrollmentDate?.let {
            dateResolver.genericDateParse(it)
        }

        private val upperBound = Calendar.getInstance().apply { // 0
            this.add(Calendar.DATE, config.fraudMitigationAgeRangeLowerBound.unaryMinus())
        }.time.time
        private val lowerBound = Calendar.getInstance().apply { // 180
            this.add(Calendar.DATE, config.fraudMitigationAgeRangeUpperBound.unaryMinus())
        }.time.time
        private val range = lowerBound..upperBound

        protected val isAccountInAgeRange: Boolean = enrollmentDate?.time in range
    }

    /**
     * A FraudScenario that evaluates true given a user has created their account in the last X days.
     *
     * The threshold default is 90.
     */
    class CheckInFraudScenarioNewAccount(
            featureFlagEntry: FeatureFlagEntry,
            dateResolver: MRTDateResolver,
            userRewards: UserRewardsModel,
            private val config: ConfigModel,
    ) : CheckInFraudScenario(
            featureFlagEntry = featureFlagEntry,
            dateResolver = dateResolver,
            userRewards = userRewards,
            config = config,
    ) {
        override fun calculateFraudRisk(): Boolean {
            return !enrollmentDate?.time?.hasElapsedNDaysToToday(
                    config.fraudMitigationNewAccountDays + 1
            ).getOrFalse()
        }
    }

    /**
     * A FraudScenario that evaluates true given a user has created their account within a certain date range and also has too many payment methods.
     *
     * The range default is 0-180 days.
     *
     * The maximum payment methods default is 7.
     */
    class CheckInFraudScenario1(
            featureFlagEntry: FeatureFlagEntry,
            dateResolver: MRTDateResolver,
            userRewards: UserRewardsModel,
            private val config: ConfigModel,
            private val paymentMethodsModel: PaymentMethodsModel,
    ) : CheckInFraudScenario(
            featureFlagEntry = featureFlagEntry,
            dateResolver = dateResolver,
            userRewards = userRewards,
            config = config,
    ) {
        override fun calculateFraudRisk(): Boolean {
            return isAccountInAgeRange && paymentMethodsModel.paymentMethods.filterNot {
                it.isExpired()
            }.size >= config.fraudMitigationMaxPaymentMethods
        }
    }

    /**
     * A FraudScenario that evaluates true given a user has created their account within a certain date range and also has too many future reservations.
     *
     * The range default is 0-180 days.
     *
     * The maximum future reservations default is 30.
     */
    class CheckInFraudScenario2(
            featureFlagEntry: FeatureFlagEntry,
            dateResolver: MRTDateResolver,
            userRewards: UserRewardsModel,
            private val config: ConfigModel,
            private val tripsModel: TripsModel,
    ) : CheckInFraudScenario(
            featureFlagEntry = featureFlagEntry,
            dateResolver = dateResolver,
            userRewards = userRewards,
            config = config,
    ) {
        override fun calculateFraudRisk(): Boolean {
            return isAccountInAgeRange &&
                    tripsModel.trips.size >= config.fraudMitigationMaxFutureTrips
        }
    }

    companion object {
        private val TAG = CheckInViewModel::class.java.simpleName
        private const val ARRIVAL_TIME_NOTICE = "ARRIVAL_TIME_NOTICE"

        private const val STANDARD_ARRIVAL_TIME = "16:00:00"
        private const val LATEST_CHECKIN_REQUEST_TIME = "4:00:00"
        private const val EARLIEST_CHECKIN_REQUEST_TIME = "8:00:00"

        const val STAY_OPTIONS_ARRIVAL_TIME = "STAY_OPTIONS_ARRIVAL_TIME"
        const val STAY_OPTIONS_HOUSEKEEPING = "STAY_OPTIONS_HOUSEKEEPING"
        const val STAY_OPTIONS_PARKING = "STAY_OPTIONS_PARKING"
        const val STAY_OPTIONS_LATE_CHECKOUT = "STAY_OPTIONS_LATE_CHECKOUT"
        const val STAY_OPTIONS_CURRENCY = "STAY_OPTIONS_CURRENCY"
        const val SECTION_MATCHER_PROPERTY_DIRECTIONS = 3

        // Currency code constants
        private const val CURRENCY_CODE_LOCAL = "LOC"
        private const val CURRENCY_CODE_NONE = "none"

        const val MOBILE_KEY_REGISTRATION_MAX_RETRY = 1
    }
}

/**
 * Function that determines what the UI state should be for the mobile key section
 * on the check in screen
 *
 * @param tripStatus - status used to know if we are in initial check in flow or edit check in flow
 * @param isVisitFrontDesk - whether the user should be flagged for fraud or not
 * @param isEditMKOptInEnabled - whether the edit mobile key opt in feature flag is enabled or not
 * @param hasRequestedMobileKey - whether the user has already requested a mobile key for this trip
 *
 * @return the UI state that we should be showing for the mobile key seciton on the check in screen
 */
fun getMobileKeyViewType(
        tripStatus: Status,
        isVisitFrontDesk: Boolean,
        isEditMKOptInEnabled: Boolean,
        hasRequestedMobileKey: Boolean
): MobileKeyViewType {
    return if (tripStatus == Status.CHECK_IN_ELIGIBLE) {
        if (isVisitFrontDesk) {
            MobileKeyViewType.VISIT_FRONT_DESK
        } else {
            MobileKeyViewType.TOGGLE_ENABLED
        }
    } else {
        if (isEditMKOptInEnabled) {
            if (hasRequestedMobileKey) {
                MobileKeyViewType.MOBILE_KEY_REQUESTED_LABEL
            } else if (isVisitFrontDesk) {
                MobileKeyViewType.VISIT_FRONT_DESK
            } else {
                MobileKeyViewType.TOGGLE_ENABLED
            }
        } else {
            MobileKeyViewType.TOGGLE_DISABLED
        }
    }
}
