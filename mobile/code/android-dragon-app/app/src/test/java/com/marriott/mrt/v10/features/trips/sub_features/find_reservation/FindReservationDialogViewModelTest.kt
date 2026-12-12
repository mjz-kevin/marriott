package com.marriott.mrt.v10.features.trips.sub_features.find_reservation

import com.google.android.material.datepicker.MaterialDatePicker
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.extensions.getOrFalse
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.core_test.MarriottBaseViewModelTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.core_test.isNotNull
import com.marriott.mrt.core_test.isNull
import com.marriott.mrt.v10.core.persistence.models.addDefaultModelData
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FLAG_RECIPE_A
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.persistence.models.trips.TripDetailsModel
import com.marriott.mrt.v10.core.persistence.models.user.UserInfoModel
import com.marriott.mrt.v10.core.repositories.MRTCustomerModelState
import com.marriott.mrt.v10.core.repositories.config.ConfigRepository
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.repositories.trips.TripsRepository
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.repositories.user.observeUser
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.core.util.date.formatMs
import com.marriott.mrt.v10.features.trips.sub_features.find_reservation.view_model.FindReservationAnalytics
import com.marriott.mrt.v10.features.trips.sub_features.find_reservation.view_model.FindReservationDialogEvent
import com.marriott.mrt.v10.features.trips.sub_features.find_reservation.view_model.FindReservationDialogState
import com.marriott.mrt.v10.features.trips.sub_features.find_reservation.view_model.FindReservationDialogViewModel
import com.marriott.mrt.v10.utils.FakeModels
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import org.junit.Before
import org.junit.Test
import org.mockito.ArgumentMatchers.anyString
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

class FindReservationDialogViewModelTest :
        MarriottBaseViewModelTest<FindReservationDialogState, FindReservationDialogEvent, FindReservationDialogViewModel>() {

    private val userRepo: UserRepository = mockk(relaxed = true)
    private val configRepo: ConfigRepository = mockk(relaxed = true)
    private val tripsRepo: TripsRepository = mockk(relaxed = true)
    private val featureFlagRepo: FeatureFlagRepository = mockk(relaxed = true)
    private val authManager: AuthManager = mockk(relaxed = true)
    private val dateResolver: MRTDateResolver = mockk(relaxed = true)
    private val contentResolver: MRTContentResolver = mockk(relaxed = true)
    private val analytics: FindReservationAnalytics = mockk(relaxed = true)
    private val gmtTimeZone: TimeZone = TimeZone.getTimeZone("GMT")
    private var selectedDate: Long = MaterialDatePicker.todayInUtcMilliseconds()

    private var confirmationNumber: String = "11111111"
    private val checkInDate: String = ""
    private val endDate: String = ""
    private val itemId: String = ""
    private val propertyCode: String = ""
    private var signedInUserLastName: String? = null

    private val userInfoModelState: MRTCustomerModelState<UserInfoModel> = mockk(relaxed = true)

    private lateinit var selectedDateFormat: SimpleDateFormat
    private lateinit var displayedDateFormat: SimpleDateFormat

    private val validUserInfoModel = FakeModels.userInfoModel().copy(
            givenName = "John",
            lastName = "Smith"
    ).addDefaultModelData()

    override fun viewModelProvider(): FindReservationDialogViewModel =
            FindReservationDialogViewModel(
                    userRepo = userRepo,
                    dateResolver = dateResolver,
                    tripsRepo = tripsRepo,
                    configRepo = configRepo,
                    contentResolver = contentResolver,
                    featureFlagRepository = featureFlagRepo,
                    findReservationAnalytics = analytics,
                    authManager = authManager
            )

    @Before
    fun setUp() {
        selectedDateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        displayedDateFormat = SimpleDateFormat("MMMM dd, yyyy", Locale.getDefault())

        every { dateResolver.getDateFormatter(R.string.API_DEFAULT_FORMAT) } returns selectedDateFormat
        every { dateResolver.getDateFormatter(R.string.DATE_MONTH_DAY_YEAR_FULL) } returns displayedDateFormat
        coEvery {
            featureFlagRepo.isFlagEnabled(
                    FeatureFlagEntry.MRT_DTT_TRIPS_DOMAIN_ENABLED, FLAG_RECIPE_A
            )
        } returns true
    }

    @Test
    fun `Initial state check`() {
        setUpUserInfo(validUserInfoModel)
        every { authManager.customerIdOrEmpty } returns "customerId"
        setupViewModel()
        viewModel.buildInitialState() isEqualTo FindReservationDialogState()
    }

    @Test
    fun `verify basic events`() {
        setUpUserInfo(validUserInfoModel)
        every { authManager.customerIdOrEmpty } returns "customerId"
        setupViewModel()
        viewModel.onBackClicked()
        viewModel.onConfirmationNumberInfoClicked()

        verifyEvent(FindReservationDialogEvent.NavigateBackEvent)
        verifyEvent(FindReservationDialogEvent.NavigateToConfirmationInfoDialog)
    }

    @Test
    fun `verify first name with value`() {
        setUpUserInfo(validUserInfoModel)
        every { authManager.customerIdOrEmpty } returns "customerId"
        setupViewModel()

        val firstName = "Jack"
        viewModel.onFirstNameChanged(firstName)
        currentState.firstNameErrorMsg.isNull()
        firstName isEqualTo currentState.firstName
    }

    @Test
    fun `verify first name with no value`() {
        setUpUserInfo(validUserInfoModel)
        every { authManager.customerIdOrEmpty } returns "customerId"
        setupViewModel()

        val firstName = ""
        viewModel.onFirstNameChanged(firstName)
        currentState.firstNameErrorMsg.isNotNull()
        firstName isEqualTo currentState.firstName
    }

    @Test
    fun `verify last name with value`() {
        setUpUserInfo(validUserInfoModel)
        every { authManager.customerIdOrEmpty } returns "customerId"
        setupViewModel()

        val lastName = "Gates"
        viewModel.onLastNameChanged(lastName)
        currentState.lastNameErrorMsg.isNull()
        lastName isEqualTo currentState.lastName
    }

    @Test
    fun `verify last name with no value`() {
        setUpUserInfo(validUserInfoModel)
        every { authManager.customerIdOrEmpty } returns "customerId"
        setupViewModel()

        val lastName = ""
        viewModel.onLastNameChanged(lastName)
        currentState.lastNameErrorMsg.isNotNull()
        lastName isEqualTo currentState.lastName
    }

    @Test
    fun `verify confirmation number validation with value`() {
        setUpUserInfo(validUserInfoModel)
        every { authManager.customerIdOrEmpty } returns "customerId"
        setupViewModel()

        val confirmationNumber = "12345678"
        viewModel.onConfirmationNumberChanged(confirmationNumber)
        confirmationNumber isEqualTo currentState.confirmationNumber
    }

    @Test
    fun `verify confirmation number validation with no value`() {
        setUpUserInfo(validUserInfoModel)
        every { authManager.customerIdOrEmpty } returns "customerId"
        setupViewModel()

        val confirmationNumber = ""
        viewModel.onConfirmationNumberChanged(confirmationNumber)
        confirmationNumber isEqualTo currentState.confirmationNumber
    }

    @Test
    fun `test set reservation date selection`() {
        selectedDateFormat.timeZone = gmtTimeZone
        displayedDateFormat.timeZone = gmtTimeZone
        val checkInDisplayedDateText = displayedDateFormat.formatMs(selectedDate)
        val checkInDateAPIText = selectedDateFormat.formatMs(selectedDate)
        setUpUserInfo(validUserInfoModel)
        every { authManager.customerIdOrEmpty } returns "customerId"
        setupViewModel()

        viewModel.setReservationDateSelection(selectedDate)

        checkInDisplayedDateText isEqualTo currentState.checkInDisplayedDateText
        checkInDateAPIText isEqualTo currentState.checkInDateAPIText
    }

    @Test
    fun `test update find reservation, Success`() {
        coEvery { featureFlagRepo.isFlagEnabled(any()) } returns true
        setUpUserInfo(validUserInfoModel)
        every { authManager.customerIdOrEmpty } returns "customerId"
        setupViewModel()
        signedInUserLastName = "Smith"
        coEvery {
            tripsRepo.updateFindReservation(
                    any(),
                    any(),
                    any(),
                    any(),
            )
        } returns flowOf(
                LoadingState.Success(
                        Pair(
                                FakeModels.tripModel(
                                        itemId = itemId,
                                        startDate = checkInDate,
                                        endDate = endDate,
                                        propertyCode = propertyCode
                                ),
                                FakeModels.tripDetailsMock(confirmationNumber = confirmationNumber, primaryGuestInfo = FakeModels.tripsPrimaryGuestInfoModel(lastName = signedInUserLastName!!))
                        )
                )
        )

        every { authManager.customerIdOrEmpty } returns "customerId"
        viewModel.getExistingReservation()

        val isGuestNameMismatch = isGuestNameMismatch(FakeModels.tripDetailsMock(confirmationNumber))
        val customerId = authManager.customerIdOrEmpty

        true isEqualTo customerId.isNotEmpty()
        true isEqualTo isGuestNameMismatch

        verifyEvent(
                FindReservationDialogEvent.NavigateToReservationDetailsEvent(
                        anyString(),
                        anyString(),
                        anyString(),
                        anyString(),
                        anyString(),
                        anyString()
                )
        )
    }

    @Test
    fun `test update find reservation, Error`() {
        setUpUserInfo(validUserInfoModel)
        every { authManager.customerIdOrEmpty } returns "customerId"
        setupViewModel()
        coEvery {
            tripsRepo.updateFindReservation(
                    any(),
                    any(),
                    any(),
                    any(),
            )
        } returns flowOf(
                LoadingState.Error()
        )
        viewModel.getExistingReservation()

        verifyEvent(
                FindReservationDialogEvent.OnFirstFailureEvent(
                        anyString()
                )
        )
    }

    @Test
    fun `test on continue click`() {
        setUpUserInfo(validUserInfoModel)
        every { authManager.customerIdOrEmpty } returns "customerId"
        setupViewModel()

        val givenName = "John"
        viewModel.onFirstNameChanged(givenName)
        givenName isEqualTo currentState.firstName

        val lastName = "Smith"
        viewModel.onLastNameChanged(lastName)
        lastName isEqualTo currentState.lastName

        val confirmationNumber = "12345678"
        viewModel.onConfirmationNumberChanged(confirmationNumber)
        confirmationNumber isEqualTo currentState.confirmationNumber

        viewModel.onContinueClicked()
    }

    @Test
    fun `verify signed in user info load`() {
        setUpUserInfo(validUserInfoModel)
        every { authManager.customerIdOrEmpty } returns "customerId"
        setupViewModel()
        validUserInfoModel.givenName isEqualTo "John"
        validUserInfoModel.lastName isEqualTo "Smith"
    }

    private fun setUpUserInfo(userInfoModel: UserInfoModel? = null) {
        every { userInfoModelState.observeUser() } returns flowOf(
                LoadingState.Success(userInfoModel ?: FakeModels.userInfoModel())
        )
        every { userRepo.userInfo } returns userInfoModelState
    }

    private fun isGuestNameMismatch(tripDetailsModel: TripDetailsModel): Boolean =
        signedInUserLastName ?.equals(
                tripDetailsModel.primaryGuestInfo.lastName,
                true
        ).getOrFalse().not()

}
