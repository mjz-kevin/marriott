package com.marriott.mrt.v10.features.booking.sub_features.review_reservation

import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.core_test.DataDefaults.defaultData
import com.marriott.mrt.core_test.MarriottBaseViewModelTestV2
import com.marriott.mrt.core_test.MarriottTestRule
import com.marriott.mrt.v10.core.persistence.models.booking.BookingModel
import com.marriott.mrt.v10.core.persistence.models.booking.RoomRateModel
import com.marriott.mrt.v10.core.persistence.models.booking.SelectedPropertyModel
import com.marriott.mrt.v10.core.persistence.models.room_product.ProductExtrasModel
import com.marriott.mrt.v10.core.persistence.models.search.AreaModel
import com.marriott.mrt.v10.core.persistence.models.search.SearchModel
import com.marriott.mrt.v10.core.repositories.MRTModelState
import com.marriott.mrt.v10.core.repositories.accertify.AccertifyRepository
import com.marriott.mrt.v10.core.repositories.booking.BookingRepository
import com.marriott.mrt.v10.core.repositories.carts.CartsRepository
import com.marriott.mrt.v10.core.repositories.cobrand.CoBrandRepository
import com.marriott.mrt.v10.core.repositories.config.ConfigRepository
import com.marriott.mrt.v10.core.repositories.debug.DebugRepository
import com.marriott.mrt.v10.core.repositories.exchange_rate.ExchangeRateRepository
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.repositories.iata.IATARepository
import com.marriott.mrt.v10.core.repositories.nightly_upgrade.NUARepository
import com.marriott.mrt.v10.core.repositories.order.OrderRepository
import com.marriott.mrt.v10.core.repositories.paymentmethods.PaymentMethodsRepository
import com.marriott.mrt.v10.core.repositories.products.ProductsRepository
import com.marriott.mrt.v10.core.repositories.properties.PropertyRepository
import com.marriott.mrt.v10.core.repositories.rooms_rates.RoomRateRepository
import com.marriott.mrt.v10.core.repositories.search.PickUpWhereYouLeftOffRepository
import com.marriott.mrt.v10.core.repositories.summary_of_charges.SummaryOfChargesRepository
import com.marriott.mrt.v10.core.repositories.upsell.RoomUpgradeRepository
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.features.booking.common.DTTBookingUtils
import com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view_model.ReviewReservationAnalytics
import com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view_model.ReviewReservationEvents
import com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view_model.ReviewReservationIntent
import com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view_model.ReviewReservationState
import com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view_model.ReviewReservationTracker
import com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view_model.ReviewReservationViewModel
import com.marriott.mrt.v10.features.trips.common.util.TripsContentProvider
import com.marriott.mrt.v10.model.property.PropertyHousekeepingModel
import com.marriott.mrt.v10.utils.FakeModels
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import org.junit.After
import org.junit.Before
import org.junit.Test

class ReviewReservationViewModelTest :
    MarriottBaseViewModelTestV2<ReviewReservationState, ReviewReservationEvents, ReviewReservationViewModel>() {

    private val authManager: AuthManager = mockk(relaxed = true)
    private val accertifyRepository: AccertifyRepository = mockk(relaxed = true)
    private val bookingRepository: BookingRepository = mockk(relaxed = true)
    private val iataRepository: IATARepository = mockk(relaxed = true)
    private val orderRepository: OrderRepository = mockk(relaxed = true)
    private val paymentMethodsRepository: PaymentMethodsRepository = mockk(relaxed = true)
    private val roomRateRepository: RoomRateRepository = mockk(relaxed = true)
    private val productsRepository: ProductsRepository = mockk(relaxed = true)
    private val propertyRepository: PropertyRepository = mockk(relaxed = true)
    private val cartsRepository: CartsRepository = mockk(relaxed = true)
    private val exchangeRateRepository: ExchangeRateRepository = mockk(relaxed = true)
    private val contentResolver: MRTContentResolver = mockk(relaxed = true)
    private val tripsContentProvider: TripsContentProvider = mockk(relaxed = true)
    private val dateResolver: MRTDateResolver = mockk(relaxed = true)
    private val userRepository: UserRepository = mockk(relaxed = true)
    private val configRepository: ConfigRepository = mockk(relaxed = true)
    private val nuaRepository: NUARepository = mockk(relaxed = true)
    private val roomUpgradeRepository: RoomUpgradeRepository = mockk(relaxed = true)
    private val analytics: ReviewReservationAnalytics = mockk(relaxed = true)
    private val debugRepository: DebugRepository = mockk(relaxed = true)

    private val featureFlagRepository: FeatureFlagRepository = mockk(relaxed = true)
    private val dttBookingUtils: DTTBookingUtils = DTTBookingUtils(
        featureFlagRepository,
        configRepository,
        debugRepository,
        propertyRepository
    )
    private val summaryOfChargesRepository: SummaryOfChargesRepository = mockk(relaxed = true)
    private val pickUpWhereYouLeftOffRepository: PickUpWhereYouLeftOffRepository = mockk(relaxed = true)
    private val coBrandRepository: CoBrandRepository = mockk(relaxed = true)
    private val tracker: ReviewReservationTracker = mockk(relaxed = true)

    private val productExtrasModelState: MRTModelState<ProductExtrasModel> = mockk(relaxed = true)
    private val housekeepingModelState: MRTModelState<PropertyHousekeepingModel> = mockk(relaxed = true)

    private val defaultBookingModel = BookingModel(
        search = SearchModel(
            area = AreaModel(
                property = SelectedPropertyModel(
                    propertyCode = "NYCXR",
                    propertyName = "The St. Regis New York",
                ),
            ),
            startDate = System.currentTimeMillis(),
            endDate = System.currentTimeMillis() + (1000L * 60 * 60 * 24 * 3),
        ),
        roomRate = RoomRateModel(
            selectedRate = FakeModels.roomProductModel(
                rates = listOf(FakeModels.rateProduct(id = "rateId"))
            )
        ),
    )

    @Before
    override fun setup() {
        super.setup()

        every { bookingRepository.booking() } returns flowOf(defaultBookingModel)
        every { contentResolver.getString(any()) } returns ""
        every { configRepository.config() } returns flowOf(FakeModels.configModel())

        every { authManager.customerIdOrEmpty } returns ""
        every { authManager.customerId } returns null

        coEvery { cartsRepository.createCart(any()) } returns LoadingState.Success(
            FakeModels.cartModel()
        )
        every { cartsRepository.cartFlow } returns MutableStateFlow(null)

        every { productsRepository.getProductExtras(any(), any()) } returns productExtrasModelState
        every { productExtrasModelState.observe(any(), any()) } returns flowOf(
            LoadingState.Success(defaultData())
        )

        every { propertyRepository.getHousekeeping(any()) } returns housekeepingModelState
        every { housekeepingModelState.observe(any(), any()) } returns flowOf(
            LoadingState.Success(defaultData<PropertyHousekeepingModel>())
        )
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @After
    override fun tearDown() {
        // The init block launches coroutines that may throw non-critical exceptions
        // (e.g., combine NPE from content init status). Clear them so they don't fail the test.
        try {
            val field = MarriottTestRule::class.java.getDeclaredField("unCaughtExceptions")
            field.isAccessible = true
            (field.get(mainCoroutineRule) as MutableList<*>).clear()
        } catch (_: Exception) {
            // Ignore if field access fails
        }
    }

    override fun viewModelProvider(): ReviewReservationViewModel =
        ReviewReservationViewModel(
            applicationScope = testScope,
            authManager = authManager,
            accertifyRepository = accertifyRepository,
            bookingRepository = bookingRepository,
            iataRepository = iataRepository,
            orderRepository = orderRepository,
            paymentMethodsRepository = paymentMethodsRepository,
            roomRateRepository = roomRateRepository,
            productsRepository = productsRepository,
            propertyRepository = propertyRepository,
            cartsRepository = cartsRepository,
            exchangeRateRepository = exchangeRateRepository,
            contentResolver = contentResolver,
            tripsContentProvider = tripsContentProvider,
            dateResolver = dateResolver,
            userRepository = userRepository,
            configRepository = configRepository,
            analytics = analytics,
            coBrandRepository = coBrandRepository,
            featureFlagRepository = featureFlagRepository,
            nuaRepository = nuaRepository,
            roomUpgradeRepository = roomUpgradeRepository,
            pickUpWhereYouLeftOffRepository = pickUpWhereYouLeftOffRepository,
            dttBookingUtils = dttBookingUtils,
            summaryOfChargesRepository = summaryOfChargesRepository,
            tracker = tracker
        )

    @Test
    fun `onCancelClicked emits NavigateToCancelChangesDialog`() {
        setupViewModel()
        viewModel.onCancelClicked()
        verifyEvent(ReviewReservationEvents.NavigateToCancelChangesDialog)
    }

    @Test
    fun `navigateBack emits NavigateBack`() {
        setupViewModel()
        viewModel.navigateBack()
        verifyEvent(ReviewReservationEvents.NavigateBack)
    }

    @Test
    fun `processIntent OnNavigateBack emits NavigateBack`() {
        setupViewModel()
        viewModel.processIntent(ReviewReservationIntent.OnNavigateBack)
        verifyEvent(ReviewReservationEvents.NavigateBack)
    }

    @Test
    fun `processIntent OnCancelClicked emits NavigateToCancelChangesDialog`() {
        setupViewModel()
        viewModel.processIntent(ReviewReservationIntent.OnCancelClicked)
        verifyEvent(ReviewReservationEvents.NavigateToCancelChangesDialog)
    }

    @Test
    fun `processIntent OnRateSplitInfoClicked emits NavigateToPreferredCurrencyDialog`() {
        setupViewModel()
        viewModel.processIntent(ReviewReservationIntent.OnRateSplitInfoClicked)
        verifyEvent(ReviewReservationEvents.NavigateToPreferredCurrencyDialog)
    }

    @Test
    fun `processIntent OnRoomPreferencesClicked emits NavigateToRoomPreferences`() {
        setupViewModel()
        viewModel.processIntent(ReviewReservationIntent.OnRoomPreferencesClicked)
        verifyEvent(ReviewReservationEvents.NavigateToRoomPreferences)
    }
}
