package com.marriott.mrt.v10.features.booking.sub_features.payment_info.select

import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.core_test.DataDefaults.defaultData
import com.marriott.mrt.core_test.MarriottBaseTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.core_test.isTrue
import com.marriott.mrt.v10.core.persistence.models.booking.BookingModel
import com.marriott.mrt.v10.core.persistence.models.booking.PaymentInfoModel
import com.marriott.mrt.v10.core.persistence.models.booking.ReservationModel
import com.marriott.mrt.v10.core.persistence.models.payment.PaymentMethodsModel
import com.marriott.mrt.v10.core.persistence.models.room_product.ProductExtrasModel
import com.marriott.mrt.v10.core.persistence.models.user.UserPaymentMethodModel
import com.marriott.mrt.v10.core.repositories.MRTCustomerModelState
import com.marriott.mrt.v10.core.repositories.MRTModelState
import com.marriott.mrt.v10.core.repositories.accertify.AccertifyRepository
import com.marriott.mrt.v10.core.repositories.booking.BookingRepository
import com.marriott.mrt.v10.core.repositories.carts.CartsRepository
import com.marriott.mrt.v10.core.repositories.cobrand.CoBrandRepository
import com.marriott.mrt.v10.core.repositories.order.OrderRepository
import com.marriott.mrt.v10.core.repositories.paymentmethods.PaymentMethodsRepository
import com.marriott.mrt.v10.core.repositories.paymentmethods.observePaymentMethods
import com.marriott.mrt.v10.core.repositories.products.ProductsRepository
import com.marriott.mrt.v10.core.repositories.products.observeProducts
import com.marriott.mrt.v10.core.repositories.properties.PropertyRepository
import com.marriott.mrt.v10.core.repositories.properties.observeProperty
import com.marriott.mrt.v10.core.repositories.trips.TripsRepository
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.core.util.payments.CreditCardType
import com.marriott.mrt.v10.features.booking.sub_features.payment_info.select.view.adapter_items.CardActionTileItem
import com.marriott.mrt.v10.features.booking.sub_features.payment_info.select.view.adapter_items.PaymentInfoTileItem
import com.marriott.mrt.v10.features.booking.sub_features.payment_info.select.view.adapter_items.PaymentInfoTileSkeletonItem
import com.marriott.mrt.v10.features.booking.sub_features.payment_info.select.view_model.SelectPaymentInfoAnalytics
import com.marriott.mrt.v10.features.booking.sub_features.payment_info.select.view_model.SelectPaymentInfoEvents
import com.marriott.mrt.v10.features.booking.sub_features.payment_info.select.view_model.SelectPaymentInfoIntent
import com.marriott.mrt.v10.features.booking.sub_features.payment_info.select.view_model.SelectPaymentInfoState
import com.marriott.mrt.v10.features.booking.sub_features.payment_info.select.view_model.SelectPaymentInfoViewModel
import com.marriott.mrt.v10.model.property.PropertyInfoModel
import com.marriott.mrt.v10.utils.FakeModels
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.verifyOrder
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import org.junit.Before
import org.junit.Test
import java.text.SimpleDateFormat

class SelectPaymentInfoViewModelTest : MarriottBaseTest() {

    private val authManager: AuthManager = mockk(relaxed = true)
    private val contentResolver: MRTContentResolver = mockk(relaxed = true)
    private val dateResolver: MRTDateResolver = mockk(relaxed = true)
    private val accertifyRepository: AccertifyRepository = mockk(relaxed = true)
    private val bookingRepository: BookingRepository = mockk(relaxed = true)
    private val cartsRepository: CartsRepository = mockk(relaxed = true)
    private val orderRepository: OrderRepository = mockk(relaxed = true)
    private val paymentMethodsRepository: PaymentMethodsRepository = mockk(relaxed = true)
    private val productsRepository: ProductsRepository = mockk(relaxed = true)
    private val propertyRepository: PropertyRepository = mockk(relaxed = true)
    private val tripsRepository: TripsRepository = mockk(relaxed = true)
    private val coBrandRepository: CoBrandRepository = mockk(relaxed = true)
    private val analytics: SelectPaymentInfoAnalytics = mockk(relaxed = true)
    private val paymentMethodsModelState: MRTCustomerModelState<PaymentMethodsModel> = mockk(relaxed = true)
    private val productExtrasModelState: MRTModelState<ProductExtrasModel> = mockk(relaxed = true)
    private val propertyModelState: MRTModelState<PropertyInfoModel> = mockk(relaxed = true)

    private val defaultBooking = BookingModel()

    private lateinit var viewModel: SelectPaymentInfoViewModel
    private val eventObserver: (SelectPaymentInfoEvents) -> Unit = mockk(relaxed = true)

    private val currentState: SelectPaymentInfoState
        get() = viewModel.viewState.value

    @Before
    fun setupResolvers() {
        every { dateResolver.getDateFormatter(any()) } returns SimpleDateFormat("MM/yy")
        every { contentResolver.getString(any()) } returns "someString"
        every { contentResolver.getString(R.string.BOOKING_SELECT_DATES_TEXT) } returns "Please select dates."
        every { contentResolver.getString(R.string.BOOKING_SELECT_LOCATION_TEXT) } returns "Please select a location."
        every { contentResolver.getString(R.string.MANAGE_PAYMENT_SELECTION_INVALID) } returns
            "Please choose a valid payment method for this reservation."
        every { contentResolver.getString(R.string.API_ERROR_API_IS_DOWN_MESSAGE) } returns
            "This service is temporarily unavailable. But don't worry, we're on it. Please try again later."

        every { propertyModelState.observeProperty() } returns flowOf(
            LoadingState.Success(FakeModels.propertyInfoModel()),
        )
        coEvery { propertyRepository.getPropertyInformation(any<String>()) } returns propertyModelState
        coEvery { coBrandRepository.loadCoBrandMarketingTile(any(), any(), any()) } returns LoadingState.Success(null)
    }

    private fun viewModelProvider(): SelectPaymentInfoViewModel =
        SelectPaymentInfoViewModel(
            authManager = authManager,
            contentResolver = contentResolver,
            dateResolver = dateResolver,
            accertifyRepository = accertifyRepository,
            bookingRepository = bookingRepository,
            cartsRepository = cartsRepository,
            orderRepository = orderRepository,
            paymentMethodsRepository = paymentMethodsRepository,
            productsRepository = productsRepository,
            coBrandRepository = coBrandRepository,
            tripsRepository = tripsRepository,
            analytics = analytics,
        )

    private fun setupViewModel() {
        viewModel = viewModelProvider()
        testScope.launch {
            viewModel.events.collect { eventObserver(it) }
        }
    }

    private fun verifyEvents(vararg events: SelectPaymentInfoEvents) {
        verifyOrder {
            events.forEach { event ->
                eventObserver.invoke(event)
            }
        }
    }

    @Test
    fun `initial state check`() {
        every { bookingRepository.booking() } returns flowOf(BookingModel())
        setupUserSignedInState()
        setupViewModel()

        2 isEqualTo viewModel.buildInitialState().listItems
            .filterIsInstance<PaymentInfoTileSkeletonItem>().size
        1 isEqualTo viewModel.buildInitialState().listItems
            .filterIsInstance<CardActionTileItem>().size

        coVerify { paymentMethodsRepository.customerPaymentMethods }

        currentState.listItems.filterIsInstance<PaymentInfoTileSkeletonItem>().isEmpty().isTrue()
    }

    @Test
    fun `verify basic events`() {
        val testId = "paymentMethodId"
        every { bookingRepository.booking() } returns flowOf(BookingModel())
        setupUserSignedInState()
        setupViewModel()

        viewModel.processIntent(SelectPaymentInfoIntent.OnBackClick)
        viewModel.processIntent(SelectPaymentInfoIntent.OnEditPaymentMethod(testId))
        viewModel.processIntent(SelectPaymentInfoIntent.OnAddCardClick)

        verifyEvents(
            SelectPaymentInfoEvents.NavigateBack,
            SelectPaymentInfoEvents.NavigateToEditPaymentInfo(testId),
            SelectPaymentInfoEvents.NavigateToAddPaymentInfo,
        )
    }

    @Test
    fun `payment method tiles display credit card logos`() {
        val mockPaymentMethods = listOf(
            FakeModels.userPaymentMethodModel(id = "0", issuerType = "V"),
            FakeModels.userPaymentMethodModel(id = "1", issuerType = "A"),
            FakeModels.userPaymentMethodModel(id = "2", issuerType = "M"),
            FakeModels.userPaymentMethodModel(id = "3", issuerType = "V", isCoBrand = true),
        )
        coEvery { bookingRepository.updateBooking(any()) } returns Unit
        setupUserSignedInState(paymentMethodList = mockPaymentMethods)
        setupViewModel()

        val paymentMethods = currentState.listItems.filterIsInstance<PaymentInfoTileItem>()

        mockPaymentMethods.size isEqualTo paymentMethods.size
        mockPaymentMethods.forEachIndexed { index, expected ->
            CreditCardType.getLogoResConsideringCoBrand(
                code = expected.issuerType,
                isCoBrand = expected.isCoBrand,
            ) isEqualTo paymentMethods[index].typeIconResId
        }
    }

    @Test
    fun `show error when saving expired payment method`() {
        every { bookingRepository.booking() } returns flowOf(BookingModel())
        coEvery { bookingRepository.updateBooking(any()) } returns Unit
        setupUserSignedInState(
            paymentMethodList = listOf(
                FakeModels.userPaymentMethodModel(id = "0", isPreferred = true),
                FakeModels.userPaymentMethodModel(id = "1", expMonth = 12, expYear = 2019),
            ),
        )
        setupViewModel()

        viewModel.processIntent(SelectPaymentInfoIntent.OnPaymentMethodSelected("1"))
        viewModel.processIntent(SelectPaymentInfoIntent.OnSaveClick)

        verifyEvents(
            SelectPaymentInfoEvents.DisplayErrorMessage(
                "Please choose a valid payment method for this reservation.",
            ),
        )
    }

    @Test
    fun `selecting payment method updates selected id in state`() {
        setupUserSignedInState(
            paymentMethodList = listOf(
                FakeModels.userPaymentMethodModel(id = "0", isPreferred = true),
                FakeModels.userPaymentMethodModel(id = "1"),
                FakeModels.userPaymentMethodModel(id = "2"),
            ),
        )
        every { bookingRepository.booking() } returns flowOf(
            BookingModel(reservation = ReservationModel(paymentMethodId = "0")),
        )
        setupViewModel()

        viewModel.processIntent(SelectPaymentInfoIntent.OnPaymentMethodSelected("2"))

        currentState.selectedPaymentMethodId isEqualTo "2"
    }

    private fun setupUserSignedInState(paymentMethodList: List<UserPaymentMethodModel>? = null) {
        every { authManager.customerIdOrEmpty } returns "customerId"

        val paymentMethods = PaymentMethodsModel(
            id = "customerId",
            paymentMethods = paymentMethodList ?: listOf(FakeModels.userPaymentMethodModel()),
        )
        every { paymentMethodsModelState.observePaymentMethods() } returns
            flowOf(LoadingState.Success(paymentMethods))
        coEvery { paymentMethodsRepository.customerPaymentMethods } returns paymentMethodsModelState

        setupProductMocks()
        every { bookingRepository.booking() } returns flowOf(defaultBooking)
    }

    private fun setupProductMocks() {
        every { productExtrasModelState.observeProducts() } returns flowOf(
            LoadingState.Success(
                defaultData<ProductExtrasModel>().copy(
                    paymentInfo = PaymentInfoModel(
                        acceptedCardTypes = listOf(CreditCardType.AMERICAN_EXPRESS),
                        paymentMethods = listOf(),
                    ),
                ),
            ),
        )
        coEvery { productsRepository.getProductExtras(any(), any()) } returns productExtrasModelState
    }
}
