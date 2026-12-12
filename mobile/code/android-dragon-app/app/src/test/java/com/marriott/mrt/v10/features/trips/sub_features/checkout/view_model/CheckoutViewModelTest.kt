package com.marriott.mrt.v10.features.trips.sub_features.checkout.view_model

import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core_test.MarriottBaseViewModelTest
import com.marriott.mrt.core_test.awaitThenVerify
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.core_test.isFalse
import com.marriott.mrt.core_test.isNotNull
import com.marriott.mrt.core_test.isNull
import com.marriott.mrt.core_test.isTrue
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FLAG_RECIPE_A
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.persistence.models.trips.Trip
import com.marriott.mrt.v10.core.persistence.models.trips.TripDetailsModel
import com.marriott.mrt.v10.core.persistence.models.trips.TripStatus
import com.marriott.mrt.v10.core.persistence.models.trips.TripsModel
import com.marriott.mrt.v10.core.persistence.models.user.UserInfoModel
import com.marriott.mrt.v10.core.repositories.MRTCustomerModelState
import com.marriott.mrt.v10.core.repositories.MRTModelState
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.repositories.properties.PropertyRepository
import com.marriott.mrt.v10.core.repositories.trips.DTTTripsRouter
import com.marriott.mrt.v10.core.repositories.trips.TripsRepository
import com.marriott.mrt.v10.core.repositories.trips.observeTripDetails
import com.marriott.mrt.v10.core.repositories.trips.observeTrips
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.repositories.user.observeUser
import com.marriott.mrt.v10.core.util.ValidationUtils
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.features.trips.sub_features.check_in.CheckInUtils
import com.marriott.mrt.v10.features.trips.sub_features.check_in.CheckInUtils.Currency.shouldAllowCurrencySelection
import com.marriott.mrt.v10.features.trips.sub_features.check_in_legacy.adapter.CheckInRadioOptionItem
import com.marriott.mrt.v10.model.property.PropertyInfoModel
import com.marriott.mrt.v10.model.property.PropertyPoliciesModel
import com.marriott.mrt.v10.utils.FakeModels
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.verify
import kotlinx.coroutines.flow.flowOf
import org.junit.Test

class CheckoutViewModelTest :
        MarriottBaseViewModelTest<CheckoutState, CheckoutEvents, CheckoutViewModel>() {
    private val tripsRepository: TripsRepository = mockk(relaxed = true)
    private val userRepository: UserRepository = mockk(relaxed = true)
    private val propertyRepo: PropertyRepository = mockk(relaxed = true)
    private val featureFlagRepo: FeatureFlagRepository = mockk(relaxed = true)
    private val dateResolver: MRTDateResolver = mockk(relaxed = true)
    private val contentResolver: MRTContentResolver = mockk(relaxed = true)
    private val checkoutAnalytics: CheckoutAnalytics = mockk(relaxed = true)

    private val tripsModelState: MRTCustomerModelState<TripsModel> = mockk(relaxed = true)
    private val tripDetailsModelState: MRTCustomerModelState<TripDetailsModel> = mockk(relaxed = true)
    private val propertyInfoModelState: MRTModelState<PropertyInfoModel> = mockk(relaxed = true)
    private val propertyPoliciesModelState: MRTModelState<PropertyPoliciesModel> = mockk(relaxed = true)
    private val userInfoModelState: MRTCustomerModelState<UserInfoModel> = mockk(relaxed = true)
    private val dttTripsRouter: DTTTripsRouter = mockk(relaxed = true)

    private val mockTrip = Trip(
            confirmationNumber = CONFIRMATION_NUMBER,
            propertyCode = PROPERTY_CODE,
            itemId = itemId,
            startDate = startDate,
            endDate = endDate,
            cancellationNumber = cancellationNumber
    )
    private val mockTripDetails = FakeModels.tripDetailsMock(
            confirmationNumber = CONFIRMATION_NUMBER,
            currencyCode = CURRENCY_CODE_LOCAL,
            estimatedTimeOfDeparture = TIME_OF_DEPARTURE,
    )
    private val mockPropertyPoliciesModel = FakeModels.propertyPoliciesModel()

    companion object {
        private const val CONFIRMATION_NUMBER = "123456"
        private const val PROPERTY_CODE = "BOSLW"
        private const val TIME_OF_DEPARTURE = "11:00:00"

        private var startDate: String = "2021-01-02"
        private var endDate: String = "2021-01-09"
        private var itemId: String = "2021-01-09"
        private var cancellationNumber: String = ""

        private const val LOCAL_CURRENCY_VALUE = "Local"
        private const val ALT_CURRENCY_VALUE = "Alternative"
        private const val CURRENCY_CODE_LOCAL = "LOC"
        private const val CURRENCY_CODE_ALT = "EUR"
        private const val API_ERROR_MESSAGE = "This in an API error message."
    }

    override fun viewModelProvider(): CheckoutViewModel = CheckoutViewModel(
            testScope,
            tripsRepository,
            userRepository,
            propertyRepo,
            dateResolver,
            contentResolver,
            checkoutAnalytics,
            dttTripsRouter
    )

    override fun setup() {
        super.setup()
        coEvery {
            featureFlagRepo.isFlagEnabled(
                    FeatureFlagEntry.MRT_DTT_TRIPS_DOMAIN_ENABLED, FLAG_RECIPE_A
            )
        } returns true
        setupViewModel()
        setupMock()
    }

    val viewState: CheckoutState
        get() = viewModel.viewState.value!!

    @Test
    fun `Initial state check - verify default values`() {
        viewModel.buildInitialState() isEqualTo CheckoutState()
    }

    @Test
    fun `Initial state check - verify actual values when local currency option selected`() {
        // setup additional mocks
        mockkObject(CheckInUtils.Currency)
        every {
            shouldAllowCurrencySelection(
                isTripsDTTEnabled = any(),
                                         tripDetails = any<TripDetailsModel>(),
                                         propertyInfo = any<PropertyInfoModel>()
            )
        } returns true

        // init view model
        viewModel.init(CONFIRMATION_NUMBER)

        // verify state
        verify {
            contentResolver.getString(R.string.STAY_CHECK_OUT_CURRENCY_LOCAL_BASELINE_BODY)
        }
        viewState.currencySelectionItem?.guideText isEqualTo LOCAL_CURRENCY_VALUE
    }

    @Test
    fun `Initial state check - verify actual values when alternative currency option selected`() {
        // setup additional mocks
        coEvery {
            tripDetailsModelState.observeTripDetails()
        } returns flowOf(
                LoadingState.Success(
                        FakeModels.tripDetailsMock(
                                confirmationNumber = CONFIRMATION_NUMBER,
                                currencyCode = "matchingCodes",
                                altCurrencyCode = "matchingCodes"
                        )
                )
        )
        mockkObject(CheckInUtils.Currency)
        every {
            shouldAllowCurrencySelection(
                isTripsDTTEnabled = any(),
                                         tripDetails = any<TripDetailsModel>(),
                                         propertyInfo = any<PropertyInfoModel>()
            )
        } returns true

        // init view model
        viewModel.init(CONFIRMATION_NUMBER)

        // verify state
        verify {
            contentResolver.getString(R.string.STAY_CHECK_OUT_CURRENCY_HOME_BASELINE_BODY)
        }
        viewState.currencySelectionItem?.guideText isEqualTo ALT_CURRENCY_VALUE
    }

    @Test
    fun `Initial state check - verify actual values when currency selection not available`() {
        // setup additional mocks
        mockkObject(CheckInUtils.Currency)
        every {
            shouldAllowCurrencySelection(
                isTripsDTTEnabled = any(),
                                         tripDetails = any<TripDetailsModel>(),
                                         propertyInfo = any<PropertyInfoModel>()
            )
        } returns false

        // init view model
        viewModel.init(CONFIRMATION_NUMBER)

        // verify state
        viewState.currencySelectionItem.isNull()
    }

    @Test
    fun `Initial state check - verify checkout time`() {
        val estimatedTimeOfDeparture = "12:00:00"
        val expectedCheckoutTime = "12:00 PM"

        // setup additional mocks
        coEvery {
            tripDetailsModelState.observeTripDetails()
        } returns flowOf(
                LoadingState.Success(
                        FakeModels.tripDetailsMock(
                                confirmationNumber = CONFIRMATION_NUMBER,
                                estimatedTimeOfDeparture = estimatedTimeOfDeparture
                        )
                )
        )
        every {
            dateResolver.timeFormatter(estimatedTimeOfDeparture)
        } returns expectedCheckoutTime

        // init view model
        viewModel.init(CONFIRMATION_NUMBER)

        // verify state
        viewState.checkoutTime isEqualTo expectedCheckoutTime
    }

    @Test
    fun `Initial state check - verify email comes from user info`() {
        // setup additional mocks
        coEvery {
            userInfoModelState.observeUser()
        } returns flowOf(
                LoadingState.Success(FakeModels.userInfoModel(emails = listOf(FakeModels.userEmailModel("unit-test@marriott.com"))))
        )

        // init view model
        viewModel.init(CONFIRMATION_NUMBER)

        // verify state
        viewState.email isEqualTo "unit-test@marriott.com"
    }

    @Test
    fun `Initial state check - verify submit button enabled when email valid`() {
        // setup additional mocks
        mockkObject(ValidationUtils)
        every {
            ValidationUtils.isEmailValidFormat(any())
        } returns true

        // init view model
        viewModel.init(CONFIRMATION_NUMBER)

        // verify state
        viewState.isSubmitReady.isTrue()
    }

    @Test
    fun `Initial state check - verify submit button disabled when email not valid`() {
        // setup additional mocks
        mockkObject(ValidationUtils)
        every {
            ValidationUtils.isEmailValidFormat(any())
        } returns false

        // init view model
        viewModel.init(CONFIRMATION_NUMBER)

        // verify state
        viewState.isSubmitReady.isFalse()
    }

    @Test
    fun `Verify error state when trip details fails`() {
        // setup additional mocks
        coEvery {
            tripDetailsModelState.observeTripDetails()
        } returns flowOf(
                LoadingState.Error(
                        error = ApiError(message = "errorMessage")
                )
        )
        every {
            contentResolver.getString(R.string.API_ERROR_API_IS_DOWN_MESSAGE)
        } returns API_ERROR_MESSAGE

        // init view model
        viewModel.init(CONFIRMATION_NUMBER)

        // verify state
        verify {
            contentResolver.getString(R.string.API_ERROR_API_IS_DOWN_MESSAGE)
        }
        verifyEvent(CheckoutEvents.ShowErrorEvent(API_ERROR_MESSAGE))
    }

    @Test
    fun `Verify error state when active trips fails`() {
        // setup additional mocks
        coEvery {
            tripsModelState.observeTrips()
        } returns flowOf(
                LoadingState.Error(
                        error = ApiError(message = "errorMessage")
                )
        )
        every {
            contentResolver.getString(R.string.API_ERROR_API_IS_DOWN_MESSAGE)
        } returns API_ERROR_MESSAGE

        // init view model
        viewModel.init(CONFIRMATION_NUMBER)

        // verify state
        verify {
            contentResolver.getString(R.string.API_ERROR_API_IS_DOWN_MESSAGE)
        }
        verifyEvent(CheckoutEvents.ShowErrorEvent(API_ERROR_MESSAGE))
    }

    @Test
    fun `Verify error state when property info fails`() {
        // setup additional mocks
        coEvery {
            propertyInfoModelState.observe(any(), any())
        } returns flowOf(
                LoadingState.Error(
                        error = ApiError(message = "errorMessage")
                )
        )
        every {
            contentResolver.getString(R.string.API_ERROR_API_IS_DOWN_MESSAGE)
        } returns API_ERROR_MESSAGE

        // init view model
        viewModel.init(CONFIRMATION_NUMBER)

        // verify state
        verify {
            contentResolver.getString(R.string.API_ERROR_API_IS_DOWN_MESSAGE)
        }
        verifyEvent(CheckoutEvents.ShowErrorEvent(API_ERROR_MESSAGE))
    }

    @Test
    fun `Verify basic events`() {
        // init view model
        viewModel.init(CONFIRMATION_NUMBER)

        // invoke VM for first 3 events
        viewModel.navigateBack()
        viewModel.onCheckoutButtonClicked()
        viewModel.navigateToGuestExperience()

        // invoke VM for last event
        viewModel.navigateToGuestExperience()

        // verify events
        verifyEvents(
                CheckoutEvents.NavigateBack,
                CheckoutEvents.DismissKeyboard,
                CheckoutEvents.NavigateToGuestExperience(CONFIRMATION_NUMBER),
        )
    }

    @Test
    fun `Verify state when currency list link clicked`() {
        // invoke list link callback
        viewModel.onTripsSelectionItemClicked(mockk())

        // verify state
        viewState.page isEqualTo CheckoutPage.CURRENCY_SELECTION
        viewState.headerText isEqualTo R.string.CHECK_IN_CURRENCY
        viewState.currencyDescriptionRes.isNotNull()
        viewState.currencyRadioItems.isNotEmpty()
    }

    @Test
    fun `Verify state when local currency radio button selected`() {
        // invoke radio button callback
        viewModel.onRadioOptionSelected(
                CheckInRadioOptionItem(title = LOCAL_CURRENCY_VALUE, actionCallback = mockk())
        )

        // verify state
        viewState.currencySelectionItem.isNotNull()
        viewState.currencySelectionItem?.guideText isEqualTo LOCAL_CURRENCY_VALUE
        viewState.page isEqualTo CheckoutPage.CHECKOUT
        viewState.headerText isEqualTo R.string.CHECK_OUT_ACTION
    }

    @Test
    fun `Verify state when alternative currency radio button selected`() {
        // invoke radio button callback
        viewModel.onRadioOptionSelected(
                CheckInRadioOptionItem(title = ALT_CURRENCY_VALUE, actionCallback = mockk())
        )

        // verify state
        viewState.currencySelectionItem.isNotNull()
        viewState.currencySelectionItem?.guideText isEqualTo ALT_CURRENCY_VALUE
        viewState.page isEqualTo CheckoutPage.CHECKOUT
        viewState.headerText isEqualTo R.string.CHECK_OUT_ACTION
    }

    @Test
    fun `Verify state when valid email address is entered`() {
        // setup additional mocks
        mockkObject(ValidationUtils)
        every {
            ValidationUtils.isEmailValidFormat(any())
        } returns true

        // enter email address
        viewModel.emailAddress("validEmailAddress")

        // verify state
        viewState.email isEqualTo "validEmailAddress"
        viewState.emailErrorMsg.isNullOrEmpty().isTrue()
        viewState.isSubmitReady.isTrue()
    }

    @Test
    fun `Verify state when invalid email address is entered`() {
        // setup additional mocks
        mockkObject(ValidationUtils)
        every {
            ValidationUtils.isEmailValidFormat(any())
        } returns false
        every {
            contentResolver.getString(R.string.EDIT_GUEST_INFO_EMAIL_ERROR_TITLE)
        } returns "emailErrorMsg"

        // enter email address
        viewModel.emailAddress("invalidEmailAddress")

        // verify state
        verify {
            contentResolver.getString(R.string.EDIT_GUEST_INFO_EMAIL_ERROR_TITLE)
        }
        viewState.email isEqualTo "invalidEmailAddress"
        viewState.emailErrorMsg isEqualTo "emailErrorMsg"
        viewState.isSubmitReady.isFalse()
    }

    @Test
    fun `Verify events when submit checkout button clicked`() {
        // init view model
        viewModel.init(CONFIRMATION_NUMBER)

        // invoke submit button
        viewModel.onCheckoutButtonClicked()

        // verify event
        verifyEvent(CheckoutEvents.DismissKeyboard)
    }

    @Test
    fun `Verify state when submit checkout button clicked`() {
        coEvery {
            tripsRepository.submitCheckout(any(), any(), any(), any(), any())
        } returns LoadingState.Success(Unit)
        // init view model
        viewModel.init(CONFIRMATION_NUMBER)

        // invoke submit button
        viewModel.onCheckoutButtonClicked()

        viewModel.viewState.awaitThenVerify {
            it?.isSaveButtonLoading isEqualTo true
        }
    }

    @Test
    fun `Verify trip details is refreshed after checkout complete`() {
        // setup additional mock
        coEvery {
            tripsRepository.submitCheckout(any(), any(), any(), any(), any())
        } returns LoadingState.Success(Unit)

        // invoke view model
        viewModel.init(CONFIRMATION_NUMBER)
        viewModel.onCheckoutButtonClicked()

        // verify TD is refreshed
        coVerify {
            tripsRepository.forceRefreshTripDetails(any())
        }
    }

    @Test
    fun `Verify state when submit checkout successful`() {
        // setup additional mock
        coEvery {
            tripsRepository.submitCheckout(any(), any(), any(), any(), any())
        } returns LoadingState.Success(Unit)

        // init view model
        viewModel.init(CONFIRMATION_NUMBER)

        // invoke submit button
        viewModel.onCheckoutButtonClicked()

        // verify checkout confirmation state
        viewState.page isEqualTo CheckoutPage.CHECKOUT_CONFIRMATION
        viewState.headerText isEqualTo R.string.STAY_CHECK_OUT_CONFIRMATION_HEADING
        viewState.headerIcon isEqualTo R.drawable.ic_close_10
        viewState.headerIconContentDescription isEqualTo R.string.CLOSE_ADA
    }

    @Test
    fun `Verify error event when submit checkout fails`() {
        // setup additional mock
        every {
            contentResolver.getString(R.string.API_ERROR_API_IS_DOWN_MESSAGE)
        } returns API_ERROR_MESSAGE

        coEvery {
            tripsRepository.submitCheckout(any(), any(), any(), any(), any())
        } returns LoadingState.Error(error = ApiError(message = "error message"))

        // init view model
        viewModel.init(CONFIRMATION_NUMBER)

        // invoke submit button
        viewModel.onCheckoutButtonClicked()

        // verify event
        verifyEvent(CheckoutEvents.ShowErrorEvent(API_ERROR_MESSAGE))
    }

    @Test
    fun `Verify loading state when submit checkout fails`() {
        // setup additional mock
        coEvery {
            tripsRepository.submitCheckout(any(), any(), any(), any(), any())
        } returns LoadingState.Error(error = ApiError(message = "error message"))

        // init view model
        viewModel.init(CONFIRMATION_NUMBER)

        // invoke submit button
        viewModel.onCheckoutButtonClicked()

        // verify event
        viewState.isSaveButtonLoading.isFalse()
    }

    @Test
    fun `Verify submitCheckout input values when checking out, standard checkout time did not request late checkout`() {
        viewModel.init(CONFIRMATION_NUMBER)
        viewModel.onCheckoutButtonClicked()

        coVerify {
            tripsRepository.submitCheckout(
                trip = mockTrip,
                currencyOption = any(),
                departureTime = TIME_OF_DEPARTURE,
                emailAddress = any(),
                requestedBy = any(),
            )
        }
    }

    @Test
    fun `Verify submitCheckout input values when checking out, late checkout time user requested late checkout and it is confirmed`() {
        val checkoutTime = "12:00:00"
        val testCaseTripDetails = FakeModels.tripDetailsMock(
                estimatedTimeOfDeparture = checkoutTime,
                hasUserSetCheckOutTime = true,
                isLateCheckoutConfirmed = true,
        )

        coEvery {
            tripDetailsModelState.observeTripDetails()
        } returns flowOf(
                LoadingState.Success(testCaseTripDetails)
        )

        viewModel.init(CONFIRMATION_NUMBER)
        viewModel.onCheckoutButtonClicked()

        coVerify {
            tripsRepository.submitCheckout(
                    trip = mockTrip,
                    currencyOption = any(),
                    departureTime = checkoutTime,
                    emailAddress = any(),
                    requestedBy = any(),
            )
        }
    }

    @Test
    fun `Verify submitCheckout input values when checking out, late checkout time user requested late checkout and it is not confirmed`() {
        val requestedCheckoutTime = "12:00:00"
        val propertyDefaultCheckoutTime = "11:00:00"
        val testCaseTripDetails = FakeModels.tripDetailsMock(
                estimatedTimeOfDeparture = requestedCheckoutTime,
                hasUserSetCheckOutTime = true,
                isLateCheckoutConfirmed = false,
        )
        val testCasePropertyPolicies = FakeModels.propertyPoliciesModel(
                checkOutTime = propertyDefaultCheckoutTime
        )

        coEvery {
            tripDetailsModelState.observeTripDetails()
        } returns flowOf(
                LoadingState.Success(testCaseTripDetails)
        )

        coEvery {
            propertyPoliciesModelState.observe(any(), any())
        } returns flowOf(
                LoadingState.Success(testCasePropertyPolicies)
        )

        viewModel.init(CONFIRMATION_NUMBER)
        viewModel.onCheckoutButtonClicked()

        coVerify {
            tripsRepository.submitCheckout(
                    trip = mockTrip,
                    currencyOption = any(),
                    departureTime = propertyDefaultCheckoutTime,
                    emailAddress = any(),
                    requestedBy = any(),
            )
        }
    }

    @Test
    fun `Verify submitCheckout input values when checking out, user did not select alt currency during check in or check out`() {
        viewModel.init(CONFIRMATION_NUMBER)
        viewModel.onCheckoutButtonClicked()

        coVerify {
            tripsRepository.submitCheckout(
                    trip = mockTrip,
                    currencyOption = CURRENCY_CODE_LOCAL,
                    departureTime = any(),
                    emailAddress = any(),
                    requestedBy = any(),
            )
        }
    }

    @Test
    fun `Verify submitCheckout input values when checking out, user selected alt currency during check in and did not interact with currency ui`() {
        val testCaseTripDetails = FakeModels.tripDetailsMock(
                currencyCode = CURRENCY_CODE_ALT,
                altCurrencyCode = CURRENCY_CODE_ALT
        )
        val testCasePropertyInfo = FakeModels.propertyInfoModel(
                currency = "USD"
        )

        coEvery {
            tripDetailsModelState.observeTripDetails()
        } returns flowOf(
                LoadingState.Success(testCaseTripDetails)
        )

        coEvery {
            propertyInfoModelState.observe(any(), any())
        } returns flowOf(
                LoadingState.Success(testCasePropertyInfo)
        )

        viewModel.init(CONFIRMATION_NUMBER)
        viewModel.onCheckoutButtonClicked()

        coVerify {
            tripsRepository.submitCheckout(
                    trip = mockTrip,
                    currencyOption = CURRENCY_CODE_ALT,
                    departureTime = any(),
                    emailAddress = any(),
                    requestedBy = any(),
            )
        }
    }

    @Test
    fun `Verify submitCheckout input values when checking out, user did not select alt currency during check in and did not interact with currency ui`() {
        val testCaseTripDetails = FakeModels.tripDetailsMock(
                currencyCode = CURRENCY_CODE_LOCAL,
                altCurrencyCode = CURRENCY_CODE_ALT
        )
        val testCasePropertyInfo = FakeModels.propertyInfoModel(
                currency = "USD"
        )

        coEvery {
            tripDetailsModelState.observeTripDetails()
        } returns flowOf(
                LoadingState.Success(testCaseTripDetails)
        )

        coEvery {
            propertyInfoModelState.observe(any(), any())
        } returns flowOf(
                LoadingState.Success(testCasePropertyInfo)
        )

        viewModel.init(CONFIRMATION_NUMBER)
        viewModel.onCheckoutButtonClicked()

        coVerify {
            tripsRepository.submitCheckout(
                    trip = mockTrip,
                    currencyOption = CURRENCY_CODE_LOCAL,
                    departureTime = any(),
                    emailAddress = any(),
                    requestedBy = any(),
            )
        }
    }

    @Test
    fun `Verify submitCheckout input values when checking out, user selected local currency during check in and changed their selection during check out`() {
        val testCaseTripDetails = FakeModels.tripDetailsMock(
                currencyCode = CURRENCY_CODE_LOCAL,
                altCurrencyCode = CURRENCY_CODE_ALT
        )
        val testCasePropertyInfo = FakeModels.propertyInfoModel(
                currency = "USD"
        )

        val testCaseRadioOptionItem: CheckInRadioOptionItem = mockk(relaxed = true)

        every {
            testCaseRadioOptionItem.title
        } returns ALT_CURRENCY_VALUE

        coEvery {
            tripDetailsModelState.observeTripDetails()
        } returns flowOf(
                LoadingState.Success(testCaseTripDetails)
        )

        coEvery {
            propertyInfoModelState.observe(any(), any())
        } returns flowOf(
                LoadingState.Success(testCasePropertyInfo)
        )

        viewModel.init(CONFIRMATION_NUMBER)
        viewModel.onRadioOptionSelected(testCaseRadioOptionItem)
        viewModel.onCheckoutButtonClicked()

        coVerify {
            tripsRepository.submitCheckout(
                    trip = mockTrip,
                    currencyOption = CURRENCY_CODE_ALT,
                    departureTime = any(),
                    emailAddress = any(),
                    requestedBy = any(),
            )
        }
    }

    @Test
    fun `Verify submitCheckout input values when checking out, user selected alt currency during check in and changed their selection during check out`() {
        val testCaseTripDetails = FakeModels.tripDetailsMock(
                currencyCode = CURRENCY_CODE_ALT,
                altCurrencyCode = CURRENCY_CODE_ALT
        )
        val testCasePropertyInfo = FakeModels.propertyInfoModel(
                currency = "USD"
        )

        val testCaseRadioOptionItem: CheckInRadioOptionItem = mockk(relaxed = true)

        every {
            testCaseRadioOptionItem.title
        } returns LOCAL_CURRENCY_VALUE

        coEvery {
            tripDetailsModelState.observeTripDetails()
        } returns flowOf(
                LoadingState.Success(testCaseTripDetails)
        )

        coEvery {
            propertyInfoModelState.observe(any(), any())
        } returns flowOf(
                LoadingState.Success(testCasePropertyInfo)
        )

        viewModel.init(CONFIRMATION_NUMBER)
        viewModel.onRadioOptionSelected(testCaseRadioOptionItem)
        viewModel.onCheckoutButtonClicked()

        coVerify {
            tripsRepository.submitCheckout(
                    trip = mockTrip,
                    currencyOption = CURRENCY_CODE_LOCAL,
                    departureTime = any(),
                    emailAddress = any(),
                    requestedBy = any(),
            )
        }
    }

    private fun setupMock() {
        every {
            contentResolver.getString(R.string.STAY_CHECK_OUT_CURRENCY_LOCAL_BASELINE_BODY)
        } returns LOCAL_CURRENCY_VALUE

        every {
            contentResolver.getString(R.string.STAY_CHECK_OUT_CURRENCY_HOME_BASELINE_BODY)
        } returns ALT_CURRENCY_VALUE

        every {
            dateResolver.timeFormatter(any())
        } returns "11:00"

        // Create stubs for model state flows
        coEvery { tripsModelState.observeTrips() } returns flowOf(
                LoadingState.Success(
                        FakeModels.tripsModel(
                                status = TripStatus.ACTIVE,
                                trips = listOf(mockTrip)
                        )
                )
        )

        // trip details mock
        coEvery {
            tripDetailsModelState.observeTripDetails()
        } returns flowOf(
                LoadingState.Success(mockTripDetails)
        )

        // property info mock
        coEvery {
            propertyInfoModelState.observe(any(), any())
        } returns flowOf(
                LoadingState.Success(FakeModels.propertyInfoModel(propertyCode = PROPERTY_CODE))
        )

        // user info model mock
        coEvery {
            userInfoModelState.observeUser()
        } returns flowOf(LoadingState.Success(FakeModels.userInfoModel()))

        // Create stubs for repo calls

        every {
            tripsRepository.getTrips(TripStatus.ACTIVE)
        } returns tripsModelState

        coEvery {
            tripsRepository.getTripDetails(CONFIRMATION_NUMBER)
        } returns tripDetailsModelState

        every {
            propertyRepo.getPropertyInformation(PROPERTY_CODE)
        } returns propertyInfoModelState

        every {
            userRepository.userInfo
        } returns userInfoModelState

        setupPropertyPolicyMock()
    }

    private fun setupPropertyPolicyMock() {
        coEvery {
            propertyPoliciesModelState.observe(any(), any())
        } returns flowOf(
                LoadingState.Success(mockPropertyPoliciesModel)
        )

        every {
            propertyRepo.getPolicyInformation(any())
        } returns propertyPoliciesModelState
    }
}
