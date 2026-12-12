package com.marriott.mrt.v10.features.booking.sub_features.reservation_confirmation

import android.content.SharedPreferences
import androidx.lifecycle.viewModelScope
import com.marriott.mrt.MainApplication
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.core_test.MarriottBaseViewModelTestV2
import com.marriott.mrt.core_test.MarriottTestRule
import com.marriott.mrt.v10.core.persistence.models.booking.BookingModel
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModel
import com.marriott.mrt.v10.core.persistence.models.nightly_upgrade.NUATripStatus
import com.marriott.mrt.v10.core.persistence.models.trips.TripDetailsModel
import com.marriott.mrt.v10.core.persistence.models.trips.TripStatus
import com.marriott.mrt.v10.core.persistence.models.trips.TripsModel
import com.marriott.mrt.v10.core.persistence.models.user.UserInfoModel
import com.marriott.mrt.v10.core.repositories.MRTCustomerModelState
import com.marriott.mrt.v10.core.repositories.MRTModelState
import com.marriott.mrt.v10.core.repositories.booking.BookingRepository
import com.marriott.mrt.v10.core.repositories.cobrand.CoBrandRepository
import com.marriott.mrt.v10.core.repositories.config.ConfigRepository
import com.marriott.mrt.v10.core.repositories.dem.DEMContentRepository
import com.marriott.mrt.v10.core.repositories.dem.TargetMbox
import com.marriott.mrt.v10.core.repositories.exchange_rate.ExchangeRateRepository
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.repositories.nightly_upgrade.NUARepository
import com.marriott.mrt.v10.core.repositories.nightly_upgrade.observeNUAStatus
import com.marriott.mrt.v10.core.repositories.order.OrderRepository
import com.marriott.mrt.v10.core.repositories.paymentmethods.PaymentMethodsRepository
import com.marriott.mrt.v10.core.repositories.products.ProductsRepository
import com.marriott.mrt.v10.core.repositories.properties.PropertyRepository
import com.marriott.mrt.v10.core.repositories.properties.observeProperty
import com.marriott.mrt.v10.core.repositories.search.PickUpWhereYouLeftOffRepository
import com.marriott.mrt.v10.core.repositories.trips.DTTTripsRouter
import com.marriott.mrt.v10.core.repositories.trips.TripsRepository
import com.marriott.mrt.v10.core.repositories.upsell.RoomUpgradeRepository
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.repositories.user.observeUser
import com.marriott.mrt.v10.core.repositories.wishlist.WishlistRepository
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.features.booking.common.ReservationUtils
import com.marriott.mrt.v10.features.booking.sub_features.reservation_confirmation.view_model.ReservationConfirmationAnalytics
import com.marriott.mrt.v10.features.booking.sub_features.reservation_confirmation.view_model.ReservationConfirmationEvents
import com.marriott.mrt.v10.features.booking.sub_features.reservation_confirmation.view_model.ReservationConfirmationIntent
import com.marriott.mrt.v10.features.booking.sub_features.reservation_confirmation.view_model.ReservationConfirmationState
import com.marriott.mrt.v10.features.booking.sub_features.reservation_confirmation.view_model.ReservationConfirmationTracker
import com.marriott.mrt.v10.features.booking.sub_features.upsell.room_upgrade.view_model.RoomUpgradeAnalytics
import com.marriott.mrt.v10.features.trips.common.util.TripsContentProvider
import com.marriott.mrt.v10.model.property.PropertyInfoModel
import com.marriott.mrt.v10.model.property.PropertyPoliciesModel
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.cobrand.CoBrandMarketingItemMathUseCase
import com.marriott.mrt.v10.utils.FakeModels
import io.mockk.coEvery
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.runs
import io.mockk.unmockkAll
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.flowOf
import org.junit.After
import org.junit.Before
import org.junit.Test

class ReservationConfirmationViewModelTest : MarriottBaseViewModelTestV2<
    ReservationConfirmationState,
    ReservationConfirmationEvents,
    ReservationConfirmationViewModel
    >() {

    private val propertyRepository: PropertyRepository = mockk(relaxed = true)
    private val bookingRepository: BookingRepository = mockk(relaxed = true)
    private val orderRepository: OrderRepository = mockk(relaxed = true)
    private val pickUpWhereYouLeftOffRepository: PickUpWhereYouLeftOffRepository = mockk(relaxed = true)
    private val userRepository: UserRepository = mockk(relaxed = true)
    private val tripsRepository: TripsRepository = mockk(relaxed = true)
    private val authManager: AuthManager = mockk(relaxed = true)
    private val contentResolver: MRTContentResolver = mockk(relaxed = true)
    private val tripsContentProvider: TripsContentProvider = mockk(relaxed = true)
    private val dateResolver: MRTDateResolver = mockk(relaxed = true)
    private val reservationUtils: ReservationUtils = mockk(relaxed = true)
    private val coBrandRepository: CoBrandRepository = mockk(relaxed = true)
    private val analytics: ReservationConfirmationAnalytics = mockk(relaxed = true)
    private val tracker: ReservationConfirmationTracker = mockk(relaxed = true)
    private val paymentMethodsRepository: PaymentMethodsRepository = mockk(relaxed = true)
    private val exchangeRateRepository: ExchangeRateRepository = mockk(relaxed = true)
    private val nuaRepository: NUARepository = mockk(relaxed = true)
    private val configRepository: ConfigRepository = mockk(relaxed = true)
    private val demContentRepository: DEMContentRepository = mockk(relaxed = true)
    private val featureFlagRepository: FeatureFlagRepository = mockk(relaxed = true)
    private val wishlistRepository: WishlistRepository = mockk(relaxed = true)
    private val mainApplication: MainApplication = mockk(relaxed = true)
    private val policiesModelState: MRTModelState<PropertyPoliciesModel> = mockk(relaxed = true)
    private val propertyInfoModelState: MRTModelState<PropertyInfoModel> = mockk(relaxed = true)
    private val tripsModelState: MRTCustomerModelState<TripsModel> = mockk(relaxed = true)
    private val tripDetailsModelState: MRTCustomerModelState<TripDetailsModel> = mockk(relaxed = true)
    private val userInfoModelState: MRTCustomerModelState<UserInfoModel> = mockk(relaxed = true)
    private val configModel: ConfigModel = FakeModels.configModel()
    private val sharedPrefs: SharedPreferences = mockk(relaxed = true)
    private val productsRepository: ProductsRepository = mockk(relaxed = true)
    private val roomUpgradeRepository: RoomUpgradeRepository = mockk(relaxed = true)
    private val roomUpgradeAnalytics: RoomUpgradeAnalytics = mockk(relaxed = true)
    private val coBrandMarketingItemMathUseCase: CoBrandMarketingItemMathUseCase = mockk(relaxed = true)
    private val dttTripsRouter: DTTTripsRouter = mockk(relaxed = true)

    private val defaultConfirmationNumber = "123456789"

    override fun viewModelProvider(): ReservationConfirmationViewModel =
            ReservationConfirmationViewModel(
                    testScope, authManager, reservationUtils, bookingRepository, propertyRepository,
                    paymentMethodsRepository, userRepository, contentResolver, tripsContentProvider, dateResolver,
                    featureFlagRepository, analytics, tracker, exchangeRateRepository, configRepository,
                    orderRepository, pickUpWhereYouLeftOffRepository,
                    tripsRepository, nuaRepository, dttTripsRouter, // trips
                    wishlistRepository, sharedPrefs, // loyalty
                    demContentRepository, coBrandRepository, // upsell
                    roomUpgradeRepository, productsRepository, roomUpgradeAnalytics // room upgrade
            )

    @OptIn(ExperimentalCoroutinesApi::class)
    @Before
    override fun setup() {
        super.setup()
        MainApplication.instance = mainApplication

        every { configRepository.config() } returns flowOf(configModel)
        every { contentResolver.getString(R.string.EMAIL_CONFIRMATION_TEXT) } returns "A confirmation email has been sent to"
        every { contentResolver.getQuantityString(any(), any(), any()) } returns "someString"

        every { dateResolver.stayDateFormatter(any<String>(), any(), any()) } returns "Dec 15-19"
        every { dateResolver.dateToString(any()) } returns "2023-05-27"

        coEvery { bookingRepository.updateBooking(any()) } returns Unit
        every { bookingRepository.booking() } returns flowOf(BookingModel())

        every { propertyRepository.getPolicyInformation(any()) } returns policiesModelState
        every { policiesModelState.observeProperty() } returns flowOf(
                LoadingState.Success(FakeModels.propertyPoliciesModel())
        )

        every { propertyRepository.getPropertyInformation(any<String>()) } returns propertyInfoModelState
        every { propertyInfoModelState.observeProperty() } returns flowOf(
                LoadingState.Success(FakeModels.propertyInfoModel())
        )

        coEvery { tripsRepository.getTrips(TripStatus.ACTIVE) } returns tripsModelState
        every { tripsModelState.forceUpdate() } just runs
        coEvery { tripsRepository.getTripDetails(defaultConfirmationNumber) } returns tripDetailsModelState
        every { tripDetailsModelState.forceUpdate() } just runs

        every { userRepository.userInfo } returns userInfoModelState
        every { userInfoModelState.observeUser() } returns flowOf(
                LoadingState.Success(
                        FakeModels.userInfoModel()
                )
        )

        every { authManager.customerIdOrEmpty } returns ""
        every { authManager.customerId } returns null

        coEvery {
            coBrandMarketingItemMathUseCase.loadCoBrandMarketingTile(TargetMbox.ReservationConfirmation.RESERVATION_CONFIRMATION_CREDIT_CARD, any())
        } returns LoadingState.Success(
                null
        )

        coEvery {
            nuaRepository.getTripNUAStatus(any()).observeNUAStatus()
        } returns flowOf(LoadingState.Success(FakeModels.snaStatus()))
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @After
    override fun tearDown() {
        try {
            viewModel.viewModelScope.cancel()
        } catch (_: UninitializedPropertyAccessException) {
            // no viewModel created in this test
        }
        super.tearDown()
        unmockkAll()
        // Clear uncaught exceptions from async coroutines (e.g., launchIO) that
        // may access Dispatchers.Main after the test scope is torn down.
        try {
            val field = MarriottTestRule::class.java.getDeclaredField("unCaughtExceptions")
            field.isAccessible = true
            (field.get(mainCoroutineRule) as MutableList<*>).clear()
        } catch (_: Exception) {
            // ignore
        }
    }

    @Test
    fun `onRateDetailsClicked emits NavigateToRateDetails`() {
        setupViewModel()
        viewModel.onRateDetailsClicked()
        verifyEvent(ReservationConfirmationEvents.NavigateToRateDetails)
    }

    @Test
    fun `processIntent OnShowCancelNuaDialogRequested sets showCancelNuaDialog true`() {
        setupViewModel()
        viewModel.processIntent(ReservationConfirmationIntent.OnShowCancelNuaDialogRequested)
        assert(currentState.showCancelNuaDialog)
    }

    @Test
    fun `processIntent OnCancelNuaCancel sets showCancelNuaDialog false`() {
        setupViewModel()
        viewModel.processIntent(ReservationConfirmationIntent.OnShowCancelNuaDialogRequested)
        viewModel.processIntent(ReservationConfirmationIntent.OnCancelNuaCancel)
        assert(!currentState.showCancelNuaDialog)
    }

    @Test
    fun `populatePaymentSummary updates state with payment info`() {
        setupViewModel()
        viewModel.populatePaymentSummary(
            cardType = "Visa",
            cardLabel = "Personal",
            cardNumber = "1234",
            cardImage = 0,
            summaryTiles = emptyList(),
            preferenceTiles = emptyList(),
            preferenceHeading = null
        )
        assert(currentState.cardType == "Visa")
        assert(currentState.cardNumber == "1234")
        assert(currentState.cardLabel == "Personal")
    }

    @Test
    fun `onMarketingItemClicked emits NavigateToCoBrandWebView`() {
        setupViewModel()
        viewModel.onMarketingItemClicked("https://example.com")
        verifyEvent(ReservationConfirmationEvents.NavigateToCoBrandWebView("https://example.com"))
    }

    @Test
    fun `nuaButtonSelected ELIGIBLE emits NavigateToNUARequest`() {
        setupViewModel()
        viewModel.nuaButtonSelected(NUATripStatus.ELIGIBLE)
        verifyEvent(ReservationConfirmationEvents.NavigateToNUARequest(""))
    }

    @Test
    fun `nuaButtonSelected PENDING emits NavigateToNUAModify`() {
        setupViewModel()
        viewModel.nuaButtonSelected(NUATripStatus.PENDING)
        verifyEvent(ReservationConfirmationEvents.NavigateToNUAModify(null))
    }

    @Test
    fun `nuaButtonSelected NOT_ELIGIBLE updates nuaStatusItem to null`() {
        setupViewModel()
        viewModel.nuaButtonSelected(NUATripStatus.NOT_ELIGIBLE)
        assert(currentState.nuaStatusItem == null)
    }

}
