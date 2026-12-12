package com.marriott.mrt.v10.features.trips.sub_features.check_in_legacy

import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core_test.MarriottBaseViewModelTest
import com.marriott.mrt.v10.core.models.persistence.property.PreLoadPropertyInfoDao
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.persistence.models.payment.PaymentMethodsModel
import com.marriott.mrt.v10.core.persistence.models.trips.Trip
import com.marriott.mrt.v10.core.persistence.models.trips.TripDetailsModel
import com.marriott.mrt.v10.core.persistence.models.trips.TripStatus
import com.marriott.mrt.v10.core.persistence.models.trips.TripsModel
import com.marriott.mrt.v10.core.persistence.models.user.UserInfoModel
import com.marriott.mrt.v10.core.persistence.models.user.UserRewardsModel
import com.marriott.mrt.v10.core.repositories.MRTCustomerModelState
import com.marriott.mrt.v10.core.repositories.MRTModelState
import com.marriott.mrt.v10.core.repositories.cobrand.CoBrandRepository
import com.marriott.mrt.v10.core.repositories.config.ConfigRepository
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.repositories.mobile_key.MobileKeyRepository
import com.marriott.mrt.v10.core.repositories.paymentmethods.PaymentMethodsRepository
import com.marriott.mrt.v10.core.repositories.paymentmethods.observePaymentMethods
import com.marriott.mrt.v10.core.repositories.properties.PropertyRepository
import com.marriott.mrt.v10.core.repositories.properties.observeProperty
import com.marriott.mrt.v10.core.repositories.trips.DTTTripsRouter
import com.marriott.mrt.v10.core.repositories.trips.TripsRepository
import com.marriott.mrt.v10.core.repositories.trips.observeTrips
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.repositories.user.observeUser
import com.marriott.mrt.v10.core.util.RewardLevelTypes
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.features.trips.common.util.TripsContentProvider
import com.marriott.mrt.v10.features.trips.sub_features.check_in.analytics.CheckInAnalytics
import com.marriott.mrt.v10.features.trips.sub_features.check_in.view_model.MFASecureYourAccountAnalytics
import com.marriott.mrt.v10.features.trips.sub_features.check_in_legacy.view_model.CheckInEvents
import com.marriott.mrt.v10.features.trips.sub_features.check_in_legacy.view_model.CheckInState
import com.marriott.mrt.v10.features.trips.sub_features.check_in_legacy.view_model.CheckInViewModel
import com.marriott.mrt.v10.features.trips.sub_features.mobile_key.common.MobileKeyCardAnalytics
import com.marriott.mrt.v10.model.property.PropertyInfoModel
import com.marriott.mrt.v10.ui.common.brands.BrandInfo
import com.marriott.mrt.v10.utils.FakeModels
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import junit.framework.TestCase.assertEquals
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test
import java.text.SimpleDateFormat
import java.util.Calendar

@Deprecated("This is a unit test for the legacy CheckInViewModel. It will removed once the check in refresh is stable")
class CheckInViewModelTest :
    MarriottBaseViewModelTest<CheckInState, CheckInEvents, CheckInViewModel>() {
    private val applicationScope: CoroutineScope = mockk(relaxed = true)

    // repository mocks
    private val featureFlagRepo: FeatureFlagRepository = mockk(relaxed = true)
    private val configRepo: ConfigRepository = mockk(relaxed = true)
    private val userRepo: UserRepository = mockk(relaxed = true)
    private val tripsRepo: TripsRepository = mockk(relaxed = true)
    private val propertyRepo: PropertyRepository = mockk(relaxed = true)
    private val mobileKeyRepo: MobileKeyRepository = mockk(relaxed = true)
    private val paymentMethodsRepo: PaymentMethodsRepository = mockk(relaxed = true)
    private val contentResolver: MRTContentResolver = mockk(relaxed = true)
    private val tripsContentProvider: TripsContentProvider = mockk(relaxed = true)
    private val dateResolver: MRTDateResolver = mockk(relaxed = true)
    private val preLoadPropertyInfoDao: PreLoadPropertyInfoDao = mockk(relaxed = true)

    // model state mocks
    private val userInfoModelState: MRTCustomerModelState<UserInfoModel> = mockk(relaxed = true)
    private val userRewardsModelState: MRTCustomerModelState<UserRewardsModel> = mockk(relaxed = true)
    private val paymentMethodsModelState: MRTCustomerModelState<PaymentMethodsModel> = mockk(relaxed = true)
    private val tripsModelState: MRTCustomerModelState<TripsModel> = mockk(relaxed = true)
    private val tripDetailsState: MRTCustomerModelState<TripDetailsModel> = mockk(relaxed = true)
    private val propertyInfoState: MRTModelState<PropertyInfoModel> = mockk(relaxed = true)
    private val coBrandRepository: CoBrandRepository = mockk(relaxed = true)
    private val analytics: MobileKeyCardAnalytics = mockk(relaxed = true)
    private val checkInAnalytics: CheckInAnalytics = mockk(relaxed = true)
    private val mfaSecureYourAccountAnalytics: MFASecureYourAccountAnalytics = mockk(relaxed = true)
    private val brandInfo: BrandInfo = mockk(relaxed = true)
    private val dttTripsRouter: DTTTripsRouter = mockk(relaxed = true)

    // trip data
    private var confirmationNumber: String = "11111111"
    private var propertyCode: String = "PCODE"
    private var startDate: String = "2021-01-02"
    private var endDate: String = "2021-01-09"
    private var itemId: String = "2021-01-09"
    private var cancellationNumber: String = ""

    override fun viewModelProvider(): CheckInViewModel =
        CheckInViewModel(
                applicationScope = applicationScope,
                configRepo = configRepo,
                userRepo = userRepo,
                tripsRepo = tripsRepo,
                propertyRepo = propertyRepo,
                mobileKeyRepo = mobileKeyRepo,
                paymentMethodsRepo = paymentMethodsRepo,
                featureFlagRepo = featureFlagRepo,
                contentResolver = contentResolver,
                tripsContentProvider = tripsContentProvider,
                dateResolver = dateResolver,
                brandInfo = brandInfo,
                checkInAnalytics = checkInAnalytics,
                preLoadPropertyInfoDao = preLoadPropertyInfoDao,
                mobileKeyAnalytics = analytics,
                coBrandRepo = coBrandRepository,
                dttTripsRouter = dttTripsRouter,
                mfaSecureYourAccountAnalytics = mfaSecureYourAccountAnalytics
        )

    private fun setupModelState() {
        // user rewards model mock
        every { userRewardsModelState.observeUser() } returns flowOf(
            LoadingState.Success(
            FakeModels.userRewardsModel(
                rewardsNumber = "rewardsNumber",
                currentLevelCode = RewardLevelTypes.LevelCode.BASIC,
                currentLevelType = RewardLevelTypes.LevelType.BASIC_MRD_MEMBER,
                currentLevelDescription = RewardLevelTypes.RewardsLevels.BASIC.name
            )
        )
        )
        every { userRepo.rewards } returns userRewardsModelState

        // user info model mock
        every { userInfoModelState.observeUser() } returns
            flowOf(LoadingState.Success(FakeModels.userInfoModel()))
        every { userRepo.userInfo } returns userInfoModelState

        // config model mock
        every { configRepo.config() } returns flowOf(FakeModels.configModel())

        // user payment methods mock
        val paymentMethods = PaymentMethodsModel(
            id = "customerId",
            paymentMethods = listOf(FakeModels.userPaymentMethodModel())
        )
        every { paymentMethodsModelState.observePaymentMethods() } returns
            flowOf(LoadingState.Success(paymentMethods))
        coEvery { paymentMethodsRepo.customerPaymentMethods } returns paymentMethodsModelState

        // trips model mock
        val trip = Trip(
            confirmationNumber = confirmationNumber,
            propertyCode = propertyCode,
            itemId = itemId,
            startDate = startDate,
            endDate = endDate,
            cancellationNumber = cancellationNumber
        )
        every { tripsModelState.observeTrips() } returns flowOf(
            LoadingState.Success(
                FakeModels.tripsModel(
                status = TripStatus.ACTIVE,
                trips = listOf(trip)
            )
            )
        )
        coEvery { tripsRepo.getTrips(TripStatus.ACTIVE) } returns tripsModelState

        // trip details mock
        every { tripDetailsState.observeTrips() } returns flowOf(
            LoadingState.Success(
                FakeModels.tripDetailsMock(
                confirmationNumber = confirmationNumber
            )
            )
        )
        coEvery { tripsRepo.getTripDetails(confirmationNumber) } returns tripDetailsState

        // property info mock
        every { propertyInfoState.observeProperty() } returns flowOf(
            LoadingState.Success(FakeModels.propertyInfoModel())
        )
        coEvery { propertyRepo.getPropertyInformation(propertyCode = propertyCode) } returns propertyInfoState

        every { contentResolver.getString(any()) } returns "Test"
        every { contentResolver.getQuantityString(any(), any()) } returns "Test"
        every { contentResolver.getQuantityString(any(), any(), any()) } returns "Test"
    }

    @Before
    fun testSetup() {
        setupViewModel()
        setupModelState()
    }

    private fun checkInFraudScenarioNewAccountTest(
            enrollmentDate: Int,
            threshold: Int,
            expectedIsFraudRiskResult: Boolean,
    ) = runTest {
        val calendar = Calendar.getInstance()
        val offsetDate = calendar.apply {
            add(Calendar.DAY_OF_YEAR, -enrollmentDate)
        }.time

        every { dateResolver.genericDateParse(any()) } returns offsetDate

        val formattedDate = SimpleDateFormat("yyyy-MM-dd").format(offsetDate)

        val fakeScenarioNewAccount = CheckInViewModel.CheckInFraudScenarioNewAccount(
                featureFlagEntry = FeatureFlagEntry.MOBILE_KEY_FRAUD_SCENARIO_NEW_ACCOUNT,
                dateResolver = dateResolver,
                userRewards = FakeModels.userRewardsModel(
                        enrollmentDate = formattedDate
                ),
                config = configRepo.config().first().copy(
                        fraudMitigationNewAccountDays = threshold
                )
        )

        assertEquals(expectedIsFraudRiskResult, fakeScenarioNewAccount.calculateFraudRisk())
    }

    @Test
    fun `given the enrollment date is after the threshold the user is not a fraud risk`() =
            checkInFraudScenarioNewAccountTest(
                    enrollmentDate = 91,
                    threshold = 90,
                    expectedIsFraudRiskResult = false
            )

    @Test
    fun `given the enrollment date is the same as the threshold the user is a fraud risk`() =
            checkInFraudScenarioNewAccountTest(
                    enrollmentDate = 90,
                    threshold = 90,
                    expectedIsFraudRiskResult = true
            )

    @Test
    fun `given the enrollment date is within the threshold the user is a fraud risk`() =
            checkInFraudScenarioNewAccountTest(
                    enrollmentDate = 89,
                    threshold = 90,
                    expectedIsFraudRiskResult = true
            )

    @Test
    fun `given the user account is 0 days old and the threshold is 0 the user is a fraud risk`() =
            checkInFraudScenarioNewAccountTest(
                    enrollmentDate = 0,
                    threshold = 0,
                    expectedIsFraudRiskResult = true
            )

//    @Test TODO: fix this test because it is breaking for some reason
//    fun `given the user account is 1 day old and the threshold is 0 the user is not a fraud risk`() =
//            checkInFraudScenarioNewAccountTest(
//                    enrollmentDate = 1,
//                    threshold = 0,
//                    expectedIsFraudRiskResult = false
//            )

    /*
    @Test
    fun `initial state check`() {
        setupViewModel()
        val checkInState = viewModel.buildInitialState()

        // verify check-in state
        checkInState.staySelectionItems.isEmpty().isTrue()
        checkInState.checkInConfirmationList.isEmpty().isTrue()

        // verify loading state
        val skeletonLoadingItems = listOf(
            CheckInHeaderSkeletonItem(),
            CheckInSkeletonItem(displayOverline = true, bottomDivider = true),
            CheckInSkeletonItem(bottomDivider = true),
            CheckInSkeletonItem(bottomDivider = true),
            CheckInSkeletonItem()
        )
        checkInState.checkInItemList isEqualTo skeletonLoadingItems
    }

    @Test
    fun `initial data loading`() {
        setupModelState()
        setupViewModel()
        viewModel.init(confirmationNumber = confirmationNumber)

        //TODO: fix verification
        currentState.checkInButtonVisible.isTrue()

    }

    @Test
    fun `verify check in events`() {
        setupViewModel()
        val errorDialog = CheckInDialogMessage("", "", "", "", false)
        val errorSnackBar = CheckInErrorSnackBar("")
        viewModel.navigateBack()
        viewModel.onMobileKeyToolTipClicked()
        viewModel.displayErrorAlertForTest(errorSnackBar)
        viewModel.displayErrorDialogForTest(errorDialog)

        verifyEvents(
                CheckInEvents.NavigateBack,
                CheckInEvents.NavigateToMobileKey,
                CheckInEvents.DisplayErrorSnackBar(errorSnackBar),
                CheckInEvents.DisplayDialogMessage(errorDialog),
        )
    }

    @Test
    fun `verify modify arrival time click displays time picker`() {
        setupViewModel()

        val item = TripsSelectionItem(
            id = CheckInViewModel.STAY_OPTIONS_ARRIVAL_TIME,
            title = "Arrival Time",
            actionCallback = viewModel
        )
        viewModel.onTripsSelectionItemClicked(item)

//        verifyEvents(
//            CheckInEvents.NavigateToArrivalTimeDialog(
//                    Calendar.getInstance(),
//                    Calendar.getInstance(),
//                    Calendar.getInstance(),
//                    Calendar.getInstance()
//            ),
//        )
    }

    @Test
    fun `verify modify parking option click displays parking selection page`() {
        // setup default model state mocks
        setupModelState()

        // mock overrides
        val mockedParkingOptions = listOf(
            TripsParkingModel(
                code = "556",
                location = "Self Parking",
                description = "Register with doorman. Park in the garage on any level except reserved. Take elevator to 11th floor.",
                price = "$33.00",
                selected = false
            ),
            TripsParkingModel(
                code = "557",
                location = "Valet Parking",
                description = "Valet will park your car for you and provide you with a ticket",
                price = "$46.00",
                selected = false
            )
        )
        // trip details mock with parking options
        every { tripDetailsState.observeTrips() } returns flowOf(
            LoadingState.Success(FakeModels.tripDetailsMock(
                confirmationNumber = confirmationNumber,
                parkingOptions = mockedParkingOptions
            )))
        coEvery { tripsRepo.getTripDetails(confirmationNumber) } returns tripDetailsState
        every {
            propertyRepo.getPolicyInformation(propertyCode = propertyCode)
                    .observeProperty()
                    // TODO: Do we want to handle non-successful values? Should we show error if property info fails to load?
                    .filterSuccessfulValues()
        } returns flow {
            LoadingState.Success(
                    FakeModels.propertyPoliciesModel()
            )
        }

        mockkStatic(MainApplication::class)
        every { MainApplication.getInstance() } returns mockk(relaxed = true)

        // initialize view model
        setupViewModel()
        viewModel.init(confirmationNumber = confirmationNumber)

        // mock string resources needed for parking selection page
        every { contentResolver.getString(R.string.STAY_CHECK_IN_PARKING_OPTIONS_BODY) } returns "Select your preferred parking option. Parking is based on availability and additional fees may apply."
        every { contentResolver.getString(R.string.STAY_CHECK_IN_NO_PARKING) } returns "No Parking"
        every { contentResolver.getString(R.string.STAY_CHECK_IN_PARKING_ICON_LABEL) } returns "Select Parking Title"

        // trigger click event
        viewModel.onTripsSelectionItemClicked(
            item = TripsSelectionItem(
                id = CheckInViewModel.STAY_OPTIONS_PARKING,
                title = "Parking",
                actionCallback = viewModel
            )
        )

        val selfParkingOption = mockedParkingOptions.first()
        val valetParkingOption = mockedParkingOptions[1]

        // the expected items displayed on parking selection page
        val expectedParkingStaySelectionItems = listOf(
            CheckInSelectionDescriptionItem(
                id = CheckInViewModel.STAY_OPTIONS_PARKING,
                description = "Select your preferred parking option. Parking is based on availability and additional fees may apply.",
            ),
            // 'No parking' option
            CheckInRadioOptionItem(
                id = CheckInViewModel.STAY_OPTIONS_PARKING,
                title = "No Parking",
                initSelectedState = false,
                bottomDivider = true,
                actionCallback = viewModel
            ),
            // 'Self Parking' option
            CheckInRadioOptionItem(
                id = CheckInViewModel.STAY_OPTIONS_PARKING,
                title = selfParkingOption.location,
                subtitle = selfParkingOption.price,
                description = selfParkingOption.description,
                initSelectedState = false,
                bottomDivider = true,
                actionCallback = viewModel
            ),
            // 'Valet' option
            CheckInRadioOptionItem(
                id = CheckInViewModel.STAY_OPTIONS_PARKING,
                title = valetParkingOption.location,
                subtitle = valetParkingOption.price,
                description = valetParkingOption.description,
                initSelectedState = false,
                bottomDivider = true,
                actionCallback = viewModel
            )
        )

        //Initial Checkin state false
        val viewState = viewModel.viewState.value!!
        viewState.checkInHeaderText isEqualTo "Select Parking Title"
        viewState.staySelectionItems isEqualTo expectedParkingStaySelectionItems

        verifyEvents(
            CheckInEvents.NavigateToStaySelection,
        )
    }

    @Test
    fun `verify modify late checkout click displays late checkout selection page`() {
        // setup default model state mocks
        setupModelState()

        // initialize view model
        setupViewModel()
        viewModel.init(confirmationNumber = confirmationNumber)

        // mock string resources needed for late checkout selection page
        every { contentResolver.getString(R.string.CHECK_OUT_TIME_TITLE) } returns "Checkout Time"
        every { contentResolver.getString(R.string.STAY_CHECK_IN_LCO_BENEFITS_MESSAGE, "BASIC") } returns "As a BASIC member, your benefits include priority late checkout. We’ll do our best to accommodate your request upon your arrival."
        every { contentResolver.getString(R.string.STAY_CHECK_IN_LCO_STANDARD_CHECKOUT_LABEL) } returns "Standard Checkout"
        every { contentResolver.getString(R.string.STAY_CHECK_IN_LCO_BUTTON_LABEL) } returns "Request Late Checkout"

        // trigger click event
        viewModel.onTripsSelectionItemClicked(
            item = TripsSelectionItem(
                id = CheckInViewModel.STAY_OPTIONS_LATE_CHECKOUT,
                title = "Late Checkout",
                actionCallback = viewModel
            )
        )

        // the expected items displayed on late checkout selection page
        val expectedCheckoutOptions = listOf(
            CheckInSelectionDescriptionItem(
                id = CheckInViewModel.STAY_OPTIONS_LATE_CHECKOUT,
                description = "As a BASIC member, your benefits include priority late checkout. " +
                    "We’ll do our best to accommodate your request upon your arrival."
            ),
            // Default standard checkout option
            CheckInRadioOptionItem(
                id = CheckInViewModel.STAY_OPTIONS_LATE_CHECKOUT,
                overlineText = "Standard Checkout",
                title = LATE_CHECKOUT_TIME_11_AM.getLabel(),
                initSelectedState = true,
                actionCallback = viewModel
            ),
            // Late checkout options
            CheckInRadioOptionItem(
                id = CheckInViewModel.STAY_OPTIONS_LATE_CHECKOUT,
                overlineText = "Request Late Checkout",
                title = LATE_CHECKOUT_TIME_12_PM.getLabel(),
                initSelectedState = false,
                bottomDivider = true,
                actionCallback = viewModel
            ),
            CheckInRadioOptionItem(
                id = CheckInViewModel.STAY_OPTIONS_LATE_CHECKOUT,
                title = LATE_CHECKOUT_TIME_1_PM.getLabel(),
                initSelectedState = false,
                bottomDivider = true,
                actionCallback = viewModel
            ),
            CheckInRadioOptionItem(
                id = CheckInViewModel.STAY_OPTIONS_LATE_CHECKOUT,
                title = LATE_CHECKOUT_TIME_2_PM.getLabel(),
                initSelectedState = false,
                bottomDivider = true,
                actionCallback = viewModel
            ),
            CheckInRadioOptionItem(
                id = CheckInViewModel.STAY_OPTIONS_LATE_CHECKOUT,
                title = LATE_CHECKOUT_TIME_3_PM.getLabel(),
                initSelectedState = false,
                bottomDivider = true,
                actionCallback = viewModel
            ),
            CheckInRadioOptionItem(
                id = CheckInViewModel.STAY_OPTIONS_LATE_CHECKOUT,
                title = LATE_CHECKOUT_TIME_4_PM.getLabel(),
                initSelectedState = false,
                actionCallback = viewModel
            )
        )

        val viewState = viewModel.viewState.value!!
        viewState.checkInHeaderText isEqualTo "Checkout Time"
        viewState.staySelectionItems isEqualTo expectedCheckoutOptions

        verifyEvents(
            CheckInEvents.NavigateToStaySelection,
        )
    }

    @Test
    fun `verify modify currency click displays currency selection page`() {
        // setup default model state mocks
        setupModelState()

        // trip details mock with currency
        every { tripDetailsState.observeTrips() } returns flowOf(
            LoadingState.Success(FakeModels.tripDetailsMock(
                confirmationNumber = confirmationNumber,
                currencyCode = "currencyCode"
            )))
        coEvery { tripsRepo.getTripDetails(confirmationNumber) } returns tripDetailsState

        // mock string resources needed for late checkout selection page
        every { contentResolver.getString(R.string.STAY_CHECK_OUT_CURRENCY_HEADING) } returns "Currency"
        every { contentResolver.getString(R.string.STAY_CHECK_IN_CURRENCY_SUBTITLE) } returns "Select your preferred currency for charges."
        every { contentResolver.getString(R.string.CHECK_IN_LOCAL_CURRENCY) } returns "Local"
        every { contentResolver.getString(R.string.STAY_CHECK_IN_CURRENCY_LOCAL_SUBTITLE, "") } returns "Your card will be charged in the hotel\\'s local currency, currencyCode."
        every { contentResolver.getString(R.string.STAY_CHECK_OUT_CURRENCY_HOME_BASELINE_BODY) } returns "Alternative"
        every { contentResolver.getString(R.string.STAY_CHECK_IN_CURRENCY_HOME_SMALL_BODY) } returns "View charges in the same currency as your other credit card charges."

        // initialize view model
        setupViewModel()

        viewModel.init(confirmationNumber = confirmationNumber)

        // trigger click event
        viewModel.onTripsSelectionItemClicked(
            item = TripsSelectionItem(
                id = CheckInViewModel.STAY_OPTIONS_CURRENCY,
                title = "Currency",
                actionCallback = viewModel
            )
        )

        // the expected items displayed on late checkout selection page
        val expectedCurrencyOptions = listOf(
            CheckInSelectionDescriptionItem(
                id = CheckInViewModel.STAY_OPTIONS_CURRENCY,
                description = "Select your preferred currency for charges."
            ),
            // Default standard checkout option
            CheckInRadioOptionItem(
                id = CheckInViewModel.STAY_OPTIONS_CURRENCY,
                title = "Local",
                subtitle = "Your card will be charged in the hotel\\'s local currency, currencyCode.",//Your card will be charged in the hotel\'s local currency, currencyCode.
                bottomDivider = true,
                actionCallback = viewModel
            ),
            CheckInRadioOptionItem(
                id = CheckInViewModel.STAY_OPTIONS_CURRENCY,
                title = "Alternative",
                subtitle = "View charges in the same currency as your other credit card charges.",
                actionCallback = viewModel
            )
        )

        val viewState = viewModel.viewState.value!!
        viewState.checkInHeaderText isEqualTo "Currency"
        viewState.staySelectionItems isEqualTo expectedCurrencyOptions

        verifyEvents(
            CheckInEvents.NavigateToStaySelection,
        )
    }

    @Test
    fun `verify parking selection updates state`() {
        // setup default model state mocks
        setupModelState()

        // mock overrides
        val mockedParkingOptions = listOf(
            TripsParkingModel(
                code = "556",
                location = "Self Parking",
                description = "Register with doorman. Park in the garage on any level except reserved. Take elevator to 11th floor.",
                price = "$33.00",
                selected = false
            ),
            TripsParkingModel(
                code = "557",
                location = "Valet Parking",
                description = "Valet will park your car for you and provide you with a ticket",
                price = "$46.00",
                selected = false
            )
        )
        // trip details mock with parking options
        every { tripDetailsState.observeTrips() } returns flowOf(
            LoadingState.Success(FakeModels.tripDetailsMock(
                confirmationNumber = confirmationNumber,
                parkingOptions = mockedParkingOptions
            )))
        coEvery { tripsRepo.getTripDetails(confirmationNumber) } returns tripDetailsState

        mockkStatic(MainApplication::class)
        every { MainApplication.getInstance() } returns mockk(relaxed = true)

        // initialize view model
        setupViewModel()
        viewModel.init(confirmationNumber = confirmationNumber)

        // verify initial parking option state
        viewModel.staySelections.parkingOption isEqualTo null

        // trigger parking selection click event
        val item = CheckInRadioOptionItem(
            id = CheckInViewModel.STAY_OPTIONS_PARKING,
            title = mockedParkingOptions[1].location,
            subtitle = mockedParkingOptions[1].price,
            description = mockedParkingOptions[1].description,
            initSelectedState = false,
            bottomDivider = true,
            actionCallback = viewModel
        )
        viewModel.onRadioOptionSelected(item)

        // verify updated parking option state
        viewModel.staySelections.parkingOption isEqualTo mockedParkingOptions[1]
    }

    @Test
    fun `verify late checkout selection updates state`() {
        setupViewModel()
        // init (lateInit) staySelections
        viewModel.staySelections = CheckInStaySelections()
        // verify initial late checkout state
        viewModel.staySelections.lateCheckoutTime isEqualTo LATE_CHECKOUT_TIME_11_AM

        // trigger late checkout selection click event
        val item = CheckInRadioOptionItem(
            id = CheckInViewModel.STAY_OPTIONS_LATE_CHECKOUT,
            title = LATE_CHECKOUT_TIME_1_PM.getLabel(),
            initSelectedState = false,
            bottomDivider = true,
            actionCallback = viewModel
        )
        viewModel.onRadioOptionSelected(item)

        // verify updated late checkout state
        viewModel.staySelections.lateCheckoutTime isEqualTo LATE_CHECKOUT_TIME_1_PM
    }

    @Test
    fun `verify currency selection updates state`() {
        setupViewModel()
        // init (lateInit) staySelections
        viewModel.staySelections = CheckInStaySelections()
        // verify initial late checkout state
        viewModel.staySelections.currencySelection isEqualTo CurrencySelection.LOCAL

        // trigger late checkout selection click event
        val item = CheckInRadioOptionItem(
                id = CheckInViewModel.STAY_OPTIONS_CURRENCY,
                title = "Alternative",
                subtitle = "View charges in the same currency as your other credit card charges.",
                initSelectedState = false,
                actionCallback = viewModel
            )
        viewModel.onRadioOptionSelected(item)

        // verify updated late checkout state
        viewModel.staySelections.currencySelection isEqualTo CurrencySelection.ALTERNATIVE
    }

    @Test
    fun `verify request mobile key toggle event`() {
        setupViewModel()
        // init (lateInit) staySelections
        viewModel.staySelections = CheckInStaySelections()

        // verify initial state
        viewModel.staySelections.isMobileKeyAdded.isFalse()

        // trigger add mobile key click
        viewModel.onToggleMobileKey()

        // verify new state
        viewModel.staySelections.isMobileKeyAdded.isTrue()
    }

     */
}
