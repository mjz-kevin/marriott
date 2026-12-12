package com.marriott.mrt.v10.features.myaccount.sub_features.payment_info

import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.core_test.DataDefaults.defaultData
import com.marriott.mrt.core_test.MarriottBaseTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.core_test.isTrue
import com.marriott.mrt.v10.core.persistence.models.payment.PaymentMethodsModel
import com.marriott.mrt.v10.core.persistence.models.user.UserPaymentMethodModel
import com.marriott.mrt.v10.core.repositories.MRTCustomerModelState
import com.marriott.mrt.v10.core.repositories.cobrand.CoBrandRepository
import com.marriott.mrt.v10.core.repositories.dem.TargetMbox
import com.marriott.mrt.v10.core.repositories.paymentmethods.PaymentMethodsRepository
import com.marriott.mrt.v10.core.repositories.paymentmethods.observePaymentMethods
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.core.util.payments.CreditCardType
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.payment_information.view.adapter_items.PaymentInformationSkeletonItem
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.payment_information.view.adapter_items.PaymentInformationTileItem
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.payment_information.view_model.PaymentInformationAnalytics
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.payment_information.view_model.PaymentInformationEvents
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.payment_information.view_model.PaymentInformationIntent
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.payment_information.view_model.PaymentInformationState
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.payment_information.view_model.PaymentInformationViewModel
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

class PaymentInformationViewModelTest : MarriottBaseTest() {

    private val authManager: AuthManager = mockk(relaxed = true)
    private val paymentMethodsRepository: PaymentMethodsRepository = mockk(relaxed = true)
    private val dateResolver: MRTDateResolver = mockk(relaxed = true)
    private val contentResolver: MRTContentResolver = mockk(relaxed = true)
    private val coBrandRepository: CoBrandRepository = mockk(relaxed = true)
    private val paymentMethodModelState: MRTCustomerModelState<PaymentMethodsModel> = mockk(relaxed = true)
    private val analytics: PaymentInformationAnalytics = mockk(relaxed = true)

    private lateinit var viewModel: PaymentInformationViewModel
    private val eventObserver: (PaymentInformationEvents) -> Unit = mockk(relaxed = true)

    private val currentState: PaymentInformationState
        get() = viewModel.viewState.value

    @Before
    fun setupDateResolvers() {
        every { dateResolver.getDateFormatter(R.string.DATE_CARD_EXPIRY) } returns SimpleDateFormat("MM/yy")
        every { contentResolver.getString(any()) } returns "someString"
    }

    private fun viewModelProvider(): PaymentInformationViewModel =
        PaymentInformationViewModel(
            authManager = authManager,
            paymentMethodsRepository = paymentMethodsRepository,
            dateResolver = dateResolver,
            contentResolver = contentResolver,
            coBrandRepository = coBrandRepository,
            analytics = analytics,
        )

    private fun setupViewModel() {
        viewModel = viewModelProvider()
        testScope.launch {
            viewModel.events.collect { eventObserver(it) }
        }
    }

    private fun verifyEvents(vararg events: PaymentInformationEvents) {
        verifyOrder {
            events.forEach { event ->
                eventObserver.invoke(event)
            }
        }
    }

    @Test
    fun `given viewModel is initialized when user signed in then init state check`() {
        setupUserSignedInState()
        coEvery { coBrandRepository.loadCoBrandMarketingTile(any(), any(), any()) } returns LoadingState.Error()
        setupViewModel()

        3 isEqualTo viewModel.buildInitialState().listItems
            .filterIsInstance<PaymentInformationSkeletonItem>().size
        currentState.listItems.filterIsInstance<PaymentInformationTileItem>().size isEqualTo 1
    }

    @Test
    fun `given viewModel is initialized when OnBackClick intent then verify NavigateBack event`() {
        setupUserSignedInState()
        coEvery { coBrandRepository.loadCoBrandMarketingTile(any(), any(), any()) } returns LoadingState.Error()
        setupViewModel()

        viewModel.processIntent(PaymentInformationIntent.OnBackClick)

        verifyEvents(PaymentInformationEvents.NavigateBack)
    }

    @Test
    fun `given viewModel is initialized when OnCardClick intent then verify NavigateToEditCard event`() {
        setupUserSignedInState()
        coEvery { coBrandRepository.loadCoBrandMarketingTile(any(), any(), any()) } returns LoadingState.Error()
        setupViewModel()

        viewModel.processIntent(PaymentInformationIntent.OnCardClick("id"))

        verifyEvents(PaymentInformationEvents.NavigateToEditCard("id"))
    }

    @Test
    fun `given UserSignedInState when viewModel is initialized then verify NavigateToCoBrandWebView event is not triggered`() {
        setupUserSignedInState()
        coEvery {
            coBrandRepository.loadCoBrandMarketingTile(
                TargetMbox.SelectPaymentInfo.SELECT_PAYMENT_INFO_ACCOUNT_CREDIT_CARD,
                analytics,
                any(),
            )
        } returns LoadingState.Success(null)
        setupViewModel()

        verifyEvents()
    }

    @Test
    fun `given UserSignedInStateError when viewModel is initialized then verify user navigates back by NavigateBack event`() {
        setupUserSignedInStateError()
        coEvery { coBrandRepository.loadCoBrandMarketingTile(any(), any(), any()) } returns LoadingState.Error()
        setupViewModel()

        verifyEvents(PaymentInformationEvents.NavigateBack)
    }

    @Test
    fun `given payment method available when viewModel initialized then show relevant expiring and expired error message`() {
        setupUserSignedInState(
            listOf(
                defaultData<UserPaymentMethodModel>().copy(isPreferred = true),
                defaultData<UserPaymentMethodModel>().copy(expMonth = 9, expYear = 2020),
                defaultData<UserPaymentMethodModel>().copy(expMonth = 8, expYear = 9025),
            ),
        )
        coEvery { coBrandRepository.loadCoBrandMarketingTile(any(), any(), any()) } returns LoadingState.Error()
        setupViewModel()

        coVerify { paymentMethodsRepository.customerPaymentMethods }
        val tiles = currentState.listItems.filterIsInstance<PaymentInformationTileItem>()
        tiles[0].isPreferred isEqualTo true
        tiles[1].isExpired isEqualTo true
        tiles[2].isExpired isEqualTo false
    }

    @Test
    fun `given payment info available when viewModel initialized then show credit card logos`() {
        val mockPaymentMethods = listOf(
            defaultData<UserPaymentMethodModel>().copy(id = "0", issuerType = "V"),
            defaultData<UserPaymentMethodModel>().copy(id = "1", issuerType = "A"),
            defaultData<UserPaymentMethodModel>().copy(id = "2", issuerType = "M"),
            defaultData<UserPaymentMethodModel>().copy(
                id = "3",
                issuerType = "V",
                isCoBrand = true,
            ),
        )
        setupUserSignedInState(mockPaymentMethods)
        coEvery { coBrandRepository.loadCoBrandMarketingTile(any(), any(), any()) } returns LoadingState.Error()
        setupViewModel()

        val paymentMethods = currentState.listItems.filterIsInstance<PaymentInformationTileItem>()
        mockPaymentMethods.size isEqualTo paymentMethods.size
        mockPaymentMethods.forEachIndexed { index, expected ->
            CreditCardType.getLogoResConsideringCoBrand(expected.issuerType, expected.isCoBrand) isEqualTo
                paymentMethods[index].typeIconResId
        }
    }

    @Test
    fun `initial skeleton state is replaced after payment methods load`() {
        setupUserSignedInState()
        coEvery { coBrandRepository.loadCoBrandMarketingTile(any(), any(), any()) } returns LoadingState.Error()
        setupViewModel()

        currentState.listItems.filterIsInstance<PaymentInformationSkeletonItem>().isEmpty().isTrue()
    }

    private fun setupUserSignedInState(paymentMethodsModel: List<UserPaymentMethodModel>? = null) {
        every { authManager.customerIdOrEmpty } returns "customerId"
        val paymentMethods = PaymentMethodsModel(
            id = "customerId",
            paymentMethods = paymentMethodsModel ?: listOf(
                defaultData<UserPaymentMethodModel>(),
            ),
        )
        every { paymentMethodModelState.observePaymentMethods() } returns flowOf(
            LoadingState.Success(paymentMethods),
        )
        coEvery { paymentMethodsRepository.customerPaymentMethods } returns paymentMethodModelState
    }

    private fun setupUserSignedInStateError(
        paymentMethodsModel: List<UserPaymentMethodModel>? = null,
    ) {
        every { authManager.customerIdOrEmpty } returns ""
        val paymentMethods = PaymentMethodsModel(
            id = "",
            paymentMethods = paymentMethodsModel ?: listOf(
                defaultData<UserPaymentMethodModel>(),
            ),
        )
        every { paymentMethodModelState.observePaymentMethods() } returns flowOf(
            LoadingState.Success(paymentMethods),
        )
        coEvery { paymentMethodsRepository.customerPaymentMethods } returns paymentMethodModelState
    }
}
