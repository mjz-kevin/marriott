package com.marriott.mrt.v10.features.trips.sub_features.checkout.view_model

import androidx.lifecycle.viewModelScope
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.extensions.getOrFalse
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.vm.MarriottBaseViewModel
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.CheckOutScreen.PROPERTY_TIMER_CHECK_OUT_CONTENT
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.CheckOutScreen.PROPERTY_TIMER_CHECK_OUT_REQUEST
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.CheckOutScreen.PROPERTY_TIMER_PROPERTY_INFO_CONTENT
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.CheckOutScreen.PROPERTY_TIMER_TRIPS_CONTENT
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.CheckOutScreen.PROPERTY_TIMER_TRIP_DETAILS_CONTENT
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.CheckOutScreen.TRANSACTION
import com.marriott.mrt.v10.core.crash_reporting.addTransactionTimerProperty
import com.marriott.mrt.v10.core.persistence.models.trips.Trip
import com.marriott.mrt.v10.core.persistence.models.trips.TripDetailsModel
import com.marriott.mrt.v10.core.persistence.models.trips.TripStatus
import com.marriott.mrt.v10.core.persistence.models.trips.getTripById
import com.marriott.mrt.v10.core.repositories.MRTCustomerModelState
import com.marriott.mrt.v10.core.repositories.properties.PropertyRepository
import com.marriott.mrt.v10.core.repositories.properties.observeProperty
import com.marriott.mrt.v10.core.repositories.trips.DTTTripsRouter
import com.marriott.mrt.v10.core.repositories.trips.TripsRepository
import com.marriott.mrt.v10.core.repositories.trips.observeTripDetails
import com.marriott.mrt.v10.core.repositories.trips.observeTrips
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.repositories.user.observeUser
import com.marriott.mrt.v10.core.util.ValidationUtils
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.core.util.filterSuccessfulValues
import com.marriott.mrt.v10.core.util.filterTerminalValues
import com.marriott.mrt.v10.features.trips.common.adapter_model.TripsSelectionItem
import com.marriott.mrt.v10.features.trips.common.adapter_model.TripsSelectionItemActionCallback
import com.marriott.mrt.v10.features.trips.sub_features.check_in.CheckInUtils
import com.marriott.mrt.v10.features.trips.sub_features.check_in.CheckInUtils.LateCheckout.standardCheckOutTime
import com.marriott.mrt.v10.features.trips.sub_features.check_in_legacy.adapter.CheckInRadioOptionItem
import com.marriott.mrt.v10.features.trips.sub_features.check_in_legacy.adapter.CheckInRadioOptionItemActionCallback
import com.marriott.mrt.v10.model.property.PropertyInfoModel
import com.marriott.mrt.v10.model.property.PropertyPoliciesModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CheckoutViewModel @Inject constructor(
        private val applicationScope: CoroutineScope,
        private val tripsRepository: TripsRepository,
        private val userRepository: UserRepository,
        private val propertyRepo: PropertyRepository,
        private val dateResolver: MRTDateResolver,
        private val contentResolver: MRTContentResolver,
        private val checkoutAnalytics: CheckoutAnalytics,
        private val dttTripsRouter: DTTTripsRouter
) : MarriottBaseViewModel<CheckoutState, CheckoutEvents>(checkoutAnalytics),
        CheckInRadioOptionItemActionCallback,
        TripsSelectionItemActionCallback {

    companion object {
        private const val CURRENCY_CODE_LOCAL = "LOC"
    }

    private var confirmationNumber: String = ""
    private var selectedCurrencyLabel: String = ""
    private var selectedCurrencyCode = CURRENCY_CODE_LOCAL
    private var trip: Trip? = null
    private var tripDetailsModel: TripDetailsModel? = null
    private var propertyInfoModel: PropertyInfoModel? = null
    private var propertyPoliciesModel: PropertyPoliciesModel? = null
    private var tripDetailsModelState: MRTCustomerModelState<TripDetailsModel>? = null
    private var isTripsDTTEnabled = false

    val emailAddress = fun(email: String) {
        val isValidEmail = ValidationUtils.isEmailValidFormat(email)
        updateState {
            copy(
                    emailErrorMsg = if (isValidEmail) {
                        ""
                    } else {
                        contentResolver.getString(
                                R.string.EDIT_GUEST_INFO_EMAIL_ERROR_TITLE
                        )
                    },
                    isSubmitReady = isValidEmail,
                    email = email
            )
        }
    }

    override fun buildInitialState() = CheckoutState(
            page = CheckoutPage.CHECKOUT,
            headerText = R.string.CHECK_OUT_ACTION,
            headerIcon = R.drawable.ic_arrow_back_10,
            headerIconContentDescription = R.string.BACK_ADA
    )

    /**
     * Callback when user clicks currency list link.
     *
     * @param item the currency list item.
     */
    override fun onTripsSelectionItemClicked(item: TripsSelectionItem) {
        showCurrencySelectionView()
    }

    /**
     * Callback when user selects a currency option.
     *
     * @param item the selected currency item.
     */
    override fun onRadioOptionSelected(item: CheckInRadioOptionItem) {
        currentState.currencyRadioItems.forEach {
            it.setSelected(it == item)
        }

        selectedCurrencyLabel = item.title
        selectedCurrencyCode = if (item.title == contentResolver.getString(R.string.STAY_CHECK_OUT_CURRENCY_LOCAL_BASELINE_BODY)) {
            CURRENCY_CODE_LOCAL
        } else {
            tripDetailsModel?.currency?.altCurrencyCode.orEmpty()
        }

        updateState {
            copy(currencySelectionItem = getCurrencyItem())
        }
        viewModelScope.launch {
            // The delay allows the radio button to be visibly selected
            // before navigating the user back to the check-out page.
            delay(750)
            showCheckoutView()
        }
    }

    /**
     * Loads the checkout page for the provided [confirmationNumber].
     *
     * @param confirmationNumber the trip's confirmation number.
     */
    fun init(confirmationNumber: String) {
        if (this.confirmationNumber == confirmationNumber) return

        checkoutAnalytics.trackState()
        this.confirmationNumber = confirmationNumber
        CrashReporter.startTransaction(TRANSACTION)
        CrashReporter.startTransactionTimerProperty(TRANSACTION, PROPERTY_TIMER_CHECK_OUT_CONTENT)
        viewModelScope.launch {
            isTripsDTTEnabled = dttTripsRouter.isReservationDttEnabled(confirmationNumber)
            loadActiveTrips()
            loadTripDetails(confirmationNumber = confirmationNumber)
        }
    }

    /**
     * Callback when user clicks checkout button.
     */
    fun onCheckoutButtonClicked() = viewModelScope.launch {
        val trip = trip ?: return@launch
        val tripDetailsModel = tripDetailsModel ?: return@launch
        val propertyPoliciesModel = propertyPoliciesModel ?: return@launch
        val propertyInfo = propertyInfoModel ?: return@launch

        sendEvent(CheckoutEvents.DismissKeyboard)
        updateState { copy(isSaveButtonLoading = true) }
        CrashReporter.startTransactionTimerProperty(TRANSACTION, PROPERTY_TIMER_CHECK_OUT_REQUEST)

        val currencyOption = if (isTripsDTTEnabled) {
            dttCurrencySelectedToSubmit(tripDetailsModel)
        } else {
            legacyCurrencySelectedToSubmit(tripDetailsModel, propertyInfo)
        }

        val departureTime = getCheckoutTime(
                tripDetails = tripDetailsModel,
                propertyPolicies = propertyPoliciesModel,
        )

        val result = tripsRepository.submitCheckout(
                trip = trip,
                requestedBy = tripDetailsModel.requestedBy,
                departureTime = departureTime,
                currencyOption = currencyOption,
                emailAddress = currentState.email.orEmpty()
        )
        CrashReporter.endTransactionTimerProperty(TRANSACTION, PROPERTY_TIMER_CHECK_OUT_REQUEST)

        if (result.isSuccess) {
            applicationScope.launch {
                tripsRepository.forceRefreshTripDetails(confirmationNumber)
            }
            showCheckoutConfirmationView(currencyCode = currencyOption)
        } else {
            sendEvent(CheckoutEvents.ShowErrorEvent(contentResolver.getString(R.string.API_ERROR_API_IS_DOWN_MESSAGE)))
            updateState { copy(isSaveButtonLoading = false) }
        }
    }

    /**
     *  Return alternative currency code if selected or null if it was left unmodified
     */
    private fun dttCurrencySelectedToSubmit(tripDetails: TripDetailsModel): String? {
        val labelAlternative = contentResolver.getString(
                R.string.STAY_CHECK_OUT_CURRENCY_HOME_BASELINE_BODY
        )
        return if (selectedCurrencyLabel == labelAlternative) {
            tripDetails.currency.altCurrencyCode
        } else {
            // We should send null if user didn't change currency or if currency is not modifiable
            null
        }
    }

    private fun legacyCurrencySelectedToSubmit(
            tripDetails: TripDetailsModel,
            propertyInfo: PropertyInfoModel
    ): String {
        val shouldShowCurrencySelection = CheckInUtils.Currency.shouldAllowCurrencySelection(
                isTripsDTTEnabled,
                tripDetails,
                propertyInfo
        )
        val labelLocal = contentResolver.getString(
                R.string.STAY_CHECK_OUT_CURRENCY_LOCAL_BASELINE_BODY
        )
        return if (selectedCurrencyLabel == labelLocal || !shouldShowCurrencySelection) {
            // We send local when currency is not an option or when the user selected local radio button in the ui
            CURRENCY_CODE_LOCAL
        } else {
            tripDetails.currency.altCurrencyCode.orEmpty()
        }
    }

    @Suppress("IMPLICIT_CAST_TO_ANY")
    fun navigateBack() = when (currentState.page) {
        CheckoutPage.CHECKOUT -> {
            checkoutAnalytics.trackBackButtonClick()
            sendEvent(CheckoutEvents.NavigateBack)
        }

        CheckoutPage.CURRENCY_SELECTION -> showCheckoutView()
        CheckoutPage.CHECKOUT_CONFIRMATION -> navigateToGuestExperience()
    }

    fun navigateToGuestExperience() =
            sendEvent(CheckoutEvents.NavigateToGuestExperience(confirmationNumber))

    /**
     * Displays the checkout view where guest can submit checkout.
     */
    private fun showCheckoutView() = updateState {
        copy(
                headerText = R.string.CHECK_OUT_ACTION,
                page = CheckoutPage.CHECKOUT
        )
    }

    /**
     * Displays currency radio options user may checkout with.
     */
    private fun showCurrencySelectionView() {
        checkoutAnalytics.trackCurrencyClick()
        updateState {
            copy(
                    page = CheckoutPage.CURRENCY_SELECTION,
                    headerText = R.string.CHECK_IN_CURRENCY,
                    currencyDescriptionRes = when {
                        tripDetailsModel?.isOTA.getOrFalse() -> R.string.STAY_CHECK_IN_CURRENCY_OTA_SUBTITLE
                        else -> R.string.STAY_CHECK_IN_CURRENCY_SUBTITLE
                    },
                    currencyRadioItems = getCurrencyRadioItems()
            )
        }
    }

    /**
     * Displays checkout confirmation view after checkout is submitted.
     */
    private fun showCheckoutConfirmationView(
            currencyCode: String?,
    ) {
        checkoutAnalytics.trackStateConfirmationPage(
                currencyCode,
                tripDetailsModel?.isOTA.getOrFalse(),
                tripDetailsModel?.agentId.orEmpty(),
                tripDetailsModel?.creatorId.orEmpty()
        )
        updateState {
            copy(
                    page = CheckoutPage.CHECKOUT_CONFIRMATION,
                    headerText = R.string.STAY_CHECK_OUT_CONFIRMATION_HEADING,
                    headerIcon = R.drawable.ic_close_10,
                    headerIconContentDescription = R.string.CLOSE_ADA
            )
        }
    }

    private fun loadActiveTrips() = viewModelScope.launch {
        val result = tripsRepository.getTrips(status = TripStatus.ACTIVE)
                .observeTrips()
                .addTransactionTimerProperty(TRANSACTION, PROPERTY_TIMER_TRIPS_CONTENT)
                .filterTerminalValues().first()
        result.value()?.let {
            trip = it.getTripById(confirmationNumber)
            trip?.let { validTrip ->
                loadPropertyInfo(propertyCode = validTrip.propertyCode)
                loadPropertyPolicies(propertyCode = validTrip.propertyCode)
            } ?: run {
                sendErrorEvent()
            }
        } ?: run {
            sendErrorEvent(apiError = result.getApiError())
        }
    }

    private fun loadTripDetails(
            confirmationNumber: String
    ) = viewModelScope.launch {
        tripDetailsModelState = tripsRepository.getTripDetails(confirmationNumber)
        tripDetailsModelState?.observeTripDetails()
                ?.addTransactionTimerProperty(TRANSACTION, PROPERTY_TIMER_TRIP_DETAILS_CONTENT)
                ?.filterTerminalValues()?.collect { ls: LoadingState<TripDetailsModel> ->
                    ls.value()?.let {
                        tripDetailsModel = it
                        tripDetailsModel?.let { tripDetails ->
                            selectedCurrencyLabel = if (tripDetails.currency.altCurrencyCode == tripDetails.currency.currencyCode) {
                                // Set currency to alternate
                                contentResolver.getString(R.string.STAY_CHECK_OUT_CURRENCY_HOME_BASELINE_BODY)
                            } else {
                                // Set currency to local
                                contentResolver.getString(R.string.STAY_CHECK_OUT_CURRENCY_LOCAL_BASELINE_BODY)
                            }

                            updateViewState()
                        }
                    } ?: run {
                        sendErrorEvent(apiError = ls.getApiError())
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
        val result = propertyRepo.getPolicyInformation(propertyCode = propertyCode)
                .observeProperty()
                .filterTerminalValues()
                .first()
        result.value(false)?.let {
            propertyPoliciesModel = it
            updateViewState()
        } ?: run {
            sendErrorEvent(result.getApiError())
        }
    }

    private fun loadPropertyInfo(
            propertyCode: String
    ) = viewModelScope.launch {
        val result = propertyRepo.getPropertyInformation(propertyCode = propertyCode)
                .observeProperty()
                .addTransactionTimerProperty(TRANSACTION, PROPERTY_TIMER_PROPERTY_INFO_CONTENT)
                .filterTerminalValues()
                .first()
        result.value(false)?.let {
            propertyInfoModel = it
            updateViewState()
        } ?: run {
            sendErrorEvent(apiError = result.getApiError())
        }
    }

    /**
     * Updates view state with trip details and property info.
     */
    private suspend fun updateViewState() {
        val tripDetails = tripDetailsModel
        val propertyInfo = propertyInfoModel
        val propertyPolicies = propertyPoliciesModel

        if (tripDetails == null || propertyInfo == null || propertyPolicies == null) {
            return
        }

        val email = if (currentState.email == null) {
            val userInfo = userRepository.userInfo.observeUser().filterSuccessfulValues().first()
            userInfo.emails.firstOrNull()?.emailAddress.orEmpty()
        } else {
            currentState.email
        }

        val currentSelectionItem = if (CheckInUtils.Currency.shouldAllowCurrencySelection(
                        isTripsDTTEnabled,
                        tripDetails,
                        propertyInfo
                )
        ) {
            getCurrencyItem()
        } else {
            null
        }

        updateState {
            copy(
                    email = email,
                    checkoutTime = getCheckoutTime(
                            tripDetails = tripDetails,
                            propertyPolicies = propertyPolicies
                    ).formatForUI(),
                    currencySelectionItem = currentSelectionItem,
                    isSaveButtonLoading = false,
                    isSubmitReady = ValidationUtils.isEmailValidFormat(email),
            )
        }
        CrashReporter.endTransactionTimerProperty(TRANSACTION, PROPERTY_TIMER_CHECK_OUT_CONTENT)
        CrashReporter.endTransaction(TRANSACTION)
    }

    /**
     * Returns the 24-hour API value for checkout time.
     */
    private fun getCheckoutTime(
            tripDetails: TripDetailsModel,
            propertyPolicies: PropertyPoliciesModel,
    ): String {
        return when {
            tripDetails.hasUserSetCheckOutTime && !tripDetails.isLateCheckoutConfirmed ->
                propertyPolicies.standardCheckOutTime.getApiValue()
            else -> tripDetails.estimatedTimeOfDeparture
        }
    }

    /**
     * Formats a 24-hour API time value to hh:mm am/pm for the user interface
     */
    private fun String.formatForUI(): String? = dateResolver.timeFormatter(this)

    private fun getCurrencyItem() = TripsSelectionItem(
            title = contentResolver.getString(R.string.CHECK_IN_CURRENCY),
            guideText = selectedCurrencyLabel,
            actionCallback = this@CheckoutViewModel
    )

    private fun getCurrencyRadioItems(): List<CheckInRadioOptionItem> {
        val isLocalSelected = selectedCurrencyLabel == contentResolver.getString(R.string.STAY_CHECK_OUT_CURRENCY_LOCAL_BASELINE_BODY)
        return listOf(
                CheckInRadioOptionItem(
                        title = contentResolver.getString(R.string.STAY_CHECK_OUT_CURRENCY_LOCAL_BASELINE_BODY),
                        subtitle = contentResolver.getString(R.string.STAY_CHECK_IN_CURRENCY_LOCAL_SMALL_BODY, "USD"),
                        initSelectedState = isLocalSelected,
                        bottomDivider = true,
                        actionCallback = this
                ),
                CheckInRadioOptionItem(
                        title = contentResolver.getString(R.string.STAY_CHECK_OUT_CURRENCY_HOME_BASELINE_BODY),
                        subtitle = contentResolver.getString(R.string.STAY_CHECK_OUT_CURRENCY_HOME_SMALL_BODY),
                        initSelectedState = !isLocalSelected,
                        bottomDivider = false,
                        actionCallback = this
                )
        )
    }

    private fun sendErrorEvent(apiError: ApiError? = null) {
        CrashReporter.endTransactionTimerProperty(TRANSACTION, PROPERTY_TIMER_CHECK_OUT_CONTENT)
        CrashReporter.failTransaction(TRANSACTION, apiError?.details)
        sendEvent(
                CheckoutEvents.ShowErrorEvent(contentResolver.getString(R.string.API_ERROR_API_IS_DOWN_MESSAGE))
        )
    }
}
