package com.marriott.mrt.v10.features.trips.sub_features.find_reservation.view_model

import androidx.core.text.isDigitsOnly
import androidx.lifecycle.viewModelScope
import com.marriott.mrt.R
import com.marriott.mrt.core.extensions.getOrFalse
import com.marriott.mrt.core.logging.TLogger
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.core.vm.MarriottBaseViewModel
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.FindReservationScreen
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.FindReservationScreen.PROPERTY_TIMER_EXISTING_RESERVATION_CONTENT
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.FindReservationScreen.PROPERTY_TIMER_GLOBAL_RESERVATION_SUPPORT_NUMBER_CONTENT
import com.marriott.mrt.v10.core.crash_reporting.addTransactionTimerProperty
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FLAG_RECIPE_A
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.persistence.models.trips.Trip
import com.marriott.mrt.v10.core.persistence.models.trips.TripDetailsModel
import com.marriott.mrt.v10.core.repositories.config.ConfigRepository
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.repositories.trips.TripsRepository
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.repositories.user.observeUser
import com.marriott.mrt.v10.core.util.ValidationUtils
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.core.util.date.formatMs
import com.marriott.mrt.v10.core.util.filterSignedIn
import com.marriott.mrt.v10.core.util.filterTerminalValues
import com.marriott.mrt.v10.features.trips.common.util.TripUtils
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.util.TimeZone
import javax.inject.Inject

@HiltViewModel
class FindReservationDialogViewModel @Inject constructor(
        private val userRepo: UserRepository,
        private val dateResolver: MRTDateResolver,
        private val tripsRepo: TripsRepository,
        private val configRepo: ConfigRepository,
        private val contentResolver: MRTContentResolver,
        private val featureFlagRepository: FeatureFlagRepository,
        findReservationAnalytics: FindReservationAnalytics,
        private val authManager: AuthManager
) : MarriottBaseViewModel<FindReservationDialogState, FindReservationDialogEvent>(
        findReservationAnalytics
) {

    companion object {
        private val TAG by lazy { FindReservationDialogViewModel::class.simpleName }
        private const val FIND_RESERVATION_ATTEMPTS = 2
        private const val CONFIRMATION_NUMBER_LENGTH_NON_DTT = 8
    }

    private val gmtTimeZone: TimeZone = TimeZone.getTimeZone("GMT")
    private var findReservationAttempts: Int = 0
    private var signedInUserLastName: String? = null
    private var isTripsDTTFeatureEnabled = false
    private val selectedDateFormatter by lazy {
        dateResolver.getDateFormatter(R.string.API_DEFAULT_FORMAT)
    }
    private val displayedDateFormatter by lazy {
        dateResolver.getDateFormatter(R.string.DATE_MONTH_DAY_YEAR_FULL)
    }

    fun onFirstNameChanged(firstName: String) = updateState {
        copy(
                firstName = firstName,
                firstNameErrorMsg = when {
                    firstName.isBlank() -> R.string.ENTER_FIRST_NAME_ERROR_TITLE
                    firstName.containsSpecialChar() -> R.string.INVALID_CHARACTERS_ERROR
                    else -> null
                }
        )
    }

    fun onLastNameChanged(lastName: String) = updateState {
        copy(
                lastName = lastName,
                lastNameErrorMsg = when {
                    lastName.isBlank() -> R.string.ENTER_LAST_NAME_ERROR_TITLE
                    lastName.containsSpecialChar() -> R.string.INVALID_CHARACTERS_ERROR
                    else -> null
                }
        )
    }

    fun onConfirmationNumberChanged(confirmationNumber: String) = updateState {
        copy(
                confirmationNumber = confirmationNumber,
                confirmationNumberErrorMsg = when {
                    confirmationNumber.isBlank() -> R.string.ENTER_CONFIRMATION_NUMBER_TITLE
                    !isTripsDTTFeatureEnabled && confirmationNumber.validateConfirmationNumber()
                            .not() -> R.string.ENTER_CONF_NUMBER_LENGTH

                    else -> null
                }
        )
    }

    init {
        viewModelScope.launch {
            isTripsDTTFeatureEnabled = !featureFlagRepository.isFlagEnabled(
                featureFlagEntry = FeatureFlagEntry.MRT_DTT_TRIPS_DOMAIN_ENABLED,
                enabledValue = FLAG_RECIPE_A
            )
            if (isTripsDTTFeatureEnabled) {
                updateState { copy(confirmationNumberDigitsOnly = false) }
            }
        }

        loadUserInfo()
        val currentTimeMillis = System.currentTimeMillis()
        updateState {
            copy(
                    checkInDisplayedDateText = displayedDateFormatter.formatMs(currentTimeMillis),
                    checkInDateAPIText = selectedDateFormatter.formatMs(currentTimeMillis)
            )
        }
    }

    override fun buildInitialState(): FindReservationDialogState = FindReservationDialogState()

    fun onBackClicked() = sendEvent(FindReservationDialogEvent.NavigateBackEvent)
    fun onConfirmationNumberInfoClicked() =
            sendEvent(FindReservationDialogEvent.NavigateToConfirmationInfoDialog)

    fun setReservationDateSelection(selectedDate: Long) {
        displayedDateFormatter.timeZone = gmtTimeZone
        selectedDateFormatter.timeZone = gmtTimeZone
        updateState {
            copy(
                    checkInDisplayedDateText = displayedDateFormatter.formatMs(selectedDate),
                    checkInDateAPIText = selectedDateFormatter.formatMs(selectedDate)
            )
        }
    }

    fun onContinueClicked() {
        onFirstNameChanged(currentState.firstName.orEmpty())
        onLastNameChanged(currentState.lastName.orEmpty())
        onConfirmationNumberChanged(currentState.confirmationNumber.orEmpty())

        if (areInputsValid()) {
            getExistingReservation()
        } else {
            TLogger.e(TAG, "onContinueClicked but NOT all inputs valid: $currentState")
            when {
                currentState.firstNameErrorMsg != null -> updateState {
                    copy(focusRequestedFor = FocusRequestElement.FIRST_NAME_INPUT)
                }

                currentState.lastNameErrorMsg != null -> updateState {
                    copy(focusRequestedFor = FocusRequestElement.LAST_NAME_INPUT)
                }

                currentState.confirmationNumberErrorMsg != null -> updateState {
                    copy(focusRequestedFor = FocusRequestElement.CONFIRMATION_NUMBER_INPUT)
                }
            }
        }
    }

    fun getExistingReservation() = viewModelScope.launch {
        val embraceProperties = mapOf("isGuestUser" to signedInUserLastName.isNullOrEmpty())
        CrashReporter.startTransaction(FindReservationScreen.TRANSACTION, embraceProperties)
        CrashReporter.startTransactionTimerProperty(
                FindReservationScreen.TRANSACTION,
                PROPERTY_TIMER_EXISTING_RESERVATION_CONTENT
        )
        updateState {
            copy(isContinueButtonLoading = true)
        }

        val loadingState = tripsRepo.updateFindReservation(
                firstName = currentState.firstName?.trim().orEmpty(),
                lastName = currentState.lastName?.trim().orEmpty(),
                confirmationNumber = currentState.confirmationNumber?.trim()?.uppercase().orEmpty(),
                checkInDate = currentState.checkInDateAPIText.orEmpty()
        ).filterTerminalValues().first()

        loadingState.value()?.let { pair ->
            val trip = pair.first
            val tripDetails = pair.second
            //Show error if GuestLastName in the Reservation doesn't match with SignedIn User.
            if (authManager.customerIdOrEmpty.isNotEmpty() && isGuestNameMismatch(tripDetails)) {
                showErrorMessageOnAttempt(
                        contentResolver.getString(R.string.ATTACH_RESERVATION_LAST_NAME_MISMATCH)
                )
            } else {
                navigateToReservationDetails(trip)
            }
            CrashReporter.endTransaction(
                    tag = FindReservationScreen.TRANSACTION,
                    properties = embraceProperties
            )
        } ?: run {
            val error = loadingState.getApiError()
            //If we are trying to Find a Cancelled reservation, then the error
            // message which has to be shown to the UI will be in the ApiError object
            // and the system value will be null. If the ApiError object is coming
            // from GQL, then it will have the system value as androidFindMyReservation
            if (error?.message?.isNotBlank() == true &&
                error.system.isNullOrEmpty()
            ) {
                sendEvent(FindReservationDialogEvent.OnFirstFailureEvent(error.message))
            } else {
                showErrorMessageOnAttempt(
                        contentResolver.getString(R.string.ATTACH_RESERVATION_NO_RESULT_ERROR_1)
                )
            }
            CrashReporter.failTransaction(
                    tag = FindReservationScreen.TRANSACTION,
                    reason = error?.message.orEmpty(),
                    properties = embraceProperties
            )
        }

        updateState {
            copy(isContinueButtonLoading = false)
        }
        CrashReporter.endTransactionTimerProperty(
                FindReservationScreen.TRANSACTION,
                PROPERTY_TIMER_EXISTING_RESERVATION_CONTENT
        )
    }

    private fun loadUserInfo() = viewModelScope.launch {
        // Get user's name from user info model.
        userRepo.userInfo.observeUser()
                .filterSignedIn(authManager)
                .addTransactionTimerProperty(
                        FindReservationScreen.TRANSACTION,
                        CrashReporter.CrashReporterConstants.PROPERTY_TIMER_USER_INFO
                )
                .filterTerminalValues().first().value()?.let {
                    updateState {
                        copy(
                                firstName = it.givenName,
                                lastName = it.lastName
                        )
                    }
                    signedInUserLastName = it.lastName
                }
    }

    /**
     * Checking if the number of digits of confirmation number is 8
     */
    private fun String.validateConfirmationNumber() = isDigitsOnly() &&
            count() == CONFIRMATION_NUMBER_LENGTH_NON_DTT

    /**
     * Determines if any errors are present on the relevant input fields.
     */
    private fun areInputsValid() = currentState.firstNameErrorMsg == null &&
            currentState.lastNameErrorMsg == null &&
            currentState.confirmationNumberErrorMsg == null

    private fun String.containsSpecialChar() =
            !ValidationUtils.isInputValid(this, ValidationUtils.REGEX_NAME_VALIDATION)

    private fun showErrorMessageOnAttempt(errorMessage: String) = viewModelScope.launch {
        findReservationAttempts += 1
        if (findReservationAttempts < FIND_RESERVATION_ATTEMPTS) {
            sendEvent(FindReservationDialogEvent.OnFirstFailureEvent(errorMessage))
        } else {
            CrashReporter.startTransactionTimerProperty(
                    FindReservationScreen.TRANSACTION,
                    PROPERTY_TIMER_GLOBAL_RESERVATION_SUPPORT_NUMBER_CONTENT
            )
            val supportNumber = TripUtils.getGlobalReservationSupportNumber(
                    configRepository = configRepo,
                    userRepository = userRepo,
                    authManager = authManager,
                    contentResolver = contentResolver
            )
            sendEvent(
                    FindReservationDialogEvent.OnMultipleFailureEvent(
                            errorMessage = contentResolver.getString(
                                    R.string.ATTACH_RESERVATION_NO_RESULT_ERROR_2,
                                    supportNumber
                            ),
                            callCustomerCareNumber = supportNumber
                    )
            )
            CrashReporter.endTransactionTimerProperty(
                    FindReservationScreen.TRANSACTION,
                    PROPERTY_TIMER_GLOBAL_RESERVATION_SUPPORT_NUMBER_CONTENT
            )
        }
    }

    /**
     * Compares the GuestLastName with the last name of the Signed-In User
     */
    private fun isGuestNameMismatch(tripDetailsModel: TripDetailsModel): Boolean =
            signedInUserLastName
                    ?.equals(
                            tripDetailsModel.primaryGuestInfo.lastName,
                            true
                    ).getOrFalse().not()

    private fun navigateToReservationDetails(trip: Trip) = viewModelScope.launch {
        val isNewReservationDetailsEnabled = featureFlagRepository.isFlagEnabled(
                FeatureFlagEntry.MRT_NEW_RESERVATION_DETAILS
        )

        if (isNewReservationDetailsEnabled) {
            FindReservationDialogEvent.NavigateToReservationDetailsEvent(
                    confirmationNumber = trip.confirmationNumber,
                    startDate = trip.startDate,
                    endDate = trip.endDate,
                    itemId = trip.itemId,
                    propertyCode = trip.propertyCode,
                    orderId = trip.orderId
            )
        } else {
            FindReservationDialogEvent.NavigateToLegacyReservationDetailsEvent(
                    confirmationNumber = trip.confirmationNumber,
                    startDate = trip.startDate,
                    endDate = trip.endDate,
                    itemId = trip.itemId,
                    propertyCode = trip.propertyCode,
                    orderId = trip.orderId
            )
        }.run {
            sendEvent(this)
        }
    }

    fun clearFocusRequest() {
        updateState { copy(focusRequestedFor = null) }
    }
}
