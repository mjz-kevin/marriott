package com.marriott.mrt.v10.features.booking.sub_features.payment_info.add_edit

import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.network.v3.services.consumers.common.models.payment_methods.MemberInformation
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.core_test.DataDefaults.defaultData
import com.marriott.mrt.core_test.MarriottBaseTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.core_test.isFalse
import com.marriott.mrt.core_test.isNotNull
import com.marriott.mrt.core_test.isNull
import com.marriott.mrt.core_test.isTrue
import com.marriott.mrt.v10.core.persistence.models.booking.BookingModel
import com.marriott.mrt.v10.core.persistence.models.booking.PaymentInfoModel
import com.marriott.mrt.v10.core.persistence.models.booking.ProductPaymentMethods
import com.marriott.mrt.v10.core.persistence.models.carts.CartModel
import com.marriott.mrt.v10.core.persistence.models.lookup.DataItem
import com.marriott.mrt.v10.core.persistence.models.lookup.LookupModel
import com.marriott.mrt.v10.core.persistence.models.payment.PaymentMethodsModel
import com.marriott.mrt.v10.core.persistence.models.room_product.ProductExtrasModel
import com.marriott.mrt.v10.core.persistence.models.user.UserInfoModel
import com.marriott.mrt.v10.core.persistence.models.user.UserPaymentMethodModel
import com.marriott.mrt.v10.core.persistence.models.user.UserRewardsModel
import com.marriott.mrt.v10.core.repositories.MRTCustomerModelState
import com.marriott.mrt.v10.core.repositories.MRTModelState
import com.marriott.mrt.v10.core.repositories.accertify.AccertifyRepository
import com.marriott.mrt.v10.core.repositories.booking.BookingRepository
import com.marriott.mrt.v10.core.repositories.carts.CartsRepository
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.repositories.lookups.LookupsRepository
import com.marriott.mrt.v10.core.repositories.order.OrderRepository
import com.marriott.mrt.v10.core.repositories.paymentmethods.PaymentMethodsRepository
import com.marriott.mrt.v10.core.repositories.paymentmethods.observePaymentMethods
import com.marriott.mrt.v10.core.repositories.products.ProductsRepository
import com.marriott.mrt.v10.core.repositories.products.observeProducts
import com.marriott.mrt.v10.core.repositories.trips.TripsRepository
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.repositories.user.observeUser
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.core.util.payments.CreditCardType
import com.marriott.mrt.v10.features.booking.sub_features.payment_info.add_edit.view_model.BookingAddEditPaymentInfoEvents
import com.marriott.mrt.v10.features.booking.sub_features.payment_info.add_edit.view_model.BookingAddEditPaymentInfoState
import com.marriott.mrt.v10.features.booking.sub_features.payment_info.add_edit.view_model.BookingAddEditPaymentInfoViewModel
import com.marriott.mrt.v10.features.common.payments.AddEditPaymentInfoNestedViewModel
import com.marriott.mrt.v10.utils.FakeModels
import io.mockk.called
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import io.mockk.verifyOrder
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test
import java.text.SimpleDateFormat

class BookingAddEditPaymentInfoViewModelTest : MarriottBaseTest() {

    private var _viewModel: BookingAddEditPaymentInfoViewModel? = null
    private val viewModel: BookingAddEditPaymentInfoViewModel by lazy { _viewModel!! }
    private val currentState: BookingAddEditPaymentInfoState
        get() = viewModel.viewState.value

    private val eventObserver: (BookingAddEditPaymentInfoEvents) -> Unit = mockk(relaxed = true)

    private fun setupViewModel() {
        _viewModel = viewModelProvider()
        testScope.launch { _viewModel?.observeEvents(this, eventObserver) }
    }

    private fun verifyEvents(vararg events: BookingAddEditPaymentInfoEvents) {
        verifyOrder {
            events.forEach { eventObserver.invoke(it) }
        }
    }

    private val authManager: AuthManager = mockk(relaxed = true)

    private val accertifyRepository: AccertifyRepository = mockk(relaxed = true)
    private val bookingRepository: BookingRepository = mockk(relaxed = true)
    private val cartsRepository: CartsRepository = mockk(relaxed = true)
    private val orderRepository: OrderRepository = mockk(relaxed = true)
    private val lookupsRepository: LookupsRepository = mockk(relaxed = true)
    private val paymentMethodsRepository: PaymentMethodsRepository = mockk(relaxed = true)
    private val productsRepository: ProductsRepository = mockk(relaxed = true)
    private val tripsRepository: TripsRepository = mockk(relaxed = true)
    private val userRepository: UserRepository = mockk(relaxed = true)
    private val featureFlagRepository: FeatureFlagRepository = mockk(relaxed = true)

    private val contentResolver: MRTContentResolver = mockk(relaxed = true)
    private val dateResolver: MRTDateResolver = mockk(relaxed = true)

    private val cardTypeModelState: MRTModelState<LookupModel> = mockk(relaxed = true)
    private val purposeModelState: MRTModelState<LookupModel> = mockk(relaxed = true)
    private val paymentMethodsModelState: MRTCustomerModelState<PaymentMethodsModel> = mockk(
            relaxed = true
    )
    private val productExtrasModelState: MRTModelState<ProductExtrasModel> = mockk(relaxed = true)
    private val userInfoModelState: MRTCustomerModelState<UserInfoModel> = mockk(relaxed = true)
    private val userRewardsModelState: MRTCustomerModelState<UserRewardsModel> = mockk(
            relaxed = true
    )

    private val defaultInAuthId = "inAuthId"
    private val defaultAccertifyId = "accertifyId"

//    private val defaultRateId = "rateId"
//    private val defaultStartDate = System.currentTimeMillis()
//    private val defaultSelectedProperty = SelectedPropertyModel(
//            propertyCode = "NYCXR",
//            propertyName = "The St. Regis New York"
//    )

    private val defaultBooking = BookingModel()
    private val apiErrorMsg =
            "This service is temporarily unavailable. But don't worry, we're on it. Please try again later."

    private fun viewModelProvider(): BookingAddEditPaymentInfoViewModel =
            BookingAddEditPaymentInfoViewModel(
                    authManager = authManager,
                    accertifyRepository = accertifyRepository,
                    bookingRepository = bookingRepository,
                    cartsRepository = cartsRepository,
                    orderRepository = orderRepository,
                    lookupsRepository = lookupsRepository,
                    paymentMethodsRepository = paymentMethodsRepository,
                    productsRepository = productsRepository,
                    tripsRepository = tripsRepository,
                    userRepository = userRepository,
                    featureFlagRepository = featureFlagRepository,
                    contentResolver = contentResolver,
                    dateResolver = dateResolver
            )

    @Before
    fun `content and date resolvers setup`() {
        every { contentResolver.getString(any()) } returns "testString"
        every {
            contentResolver.getString(
                    R.string.API_ERROR_API_IS_DOWN_MESSAGE
            )
        } returns apiErrorMsg
        every { dateResolver.getDateFormatter(any()) } returns SimpleDateFormat("MM/yy")
    }

    @Test
    fun `initial state check - user signed in`() {
        setupPaymentMethods()
        setupCardTypeAndPurposeDropdowns()
        every { authManager.customerIdOrEmpty } returns "customerId"

        setupViewModel()
        viewModel.buildInitialState().skeletonListItems.isNotEmpty()
        viewModel.buildInitialState().showSaveToggle.isTrue()
    }

    @Test
    fun `initial state check - user signed out`() {
        setupPaymentMethods()
        setupCardTypeAndPurposeDropdowns()
        every { authManager.customerIdOrEmpty } returns ""

        setupViewModel()
        viewModel.buildInitialState().skeletonListItems.isNotEmpty()
        viewModel.buildInitialState().showSaveToggle.isFalse()
    }

    @Test
    fun `verify basic events`() {
        setupPaymentMethods()
        setupCardTypeAndPurposeDropdowns()
        setupViewModel()
        viewModel.onBackClicked()
        viewModel.onActionTileClicked()

        verifyEvents(
                BookingAddEditPaymentInfoEvents.NavigateBack,
                BookingAddEditPaymentInfoEvents.NavigateToCameraScanCard
        )
    }

    /*
        @Test
        fun `initialize screen in Add Card mode with save toggle if user signed in`() {
            val testTitleString = R.string.MANAGE_PROFILE_ADD_CARD_TITLE

            setupPaymentMethods()
            setupAccertifyMocks()
            setupCardTypeAndPurposeDropdowns()

            every { bookingRepository.booking() } returns flowOf(defaultBooking)
            setupViewModel()

            viewModel.initializeAddEditMode(null)

            currentState.isEditMode.isFalse()
            currentState.showSkeletonView.isFalse()
            testTitleString isEqualTo currentState.toolbarTitle
            // only accepted card types displayed
            listOf("American Express") isEqualTo currentState.cardTypeOptions
            listOf("Business", "Personal", "Other") isEqualTo currentState.cardPurposeOptions
            currentState.showSaveToggle.isTrue()
        }
     */

    @Test
    fun `Add Card does NOT show save toggle if user NOT signed in`() {
        setupCardTypeAndPurposeDropdowns()
        setupAccertifyMocks()

        every { authManager.customerIdOrEmpty } returns ""
        every { bookingRepository.booking() } returns flowOf(defaultBooking)
        setupViewModel()

        viewModel.initializeAddEditMode(null)

        currentState.isEditMode.isFalse()
        currentState.showSaveToggle.isFalse()
    }

    @Test
    fun `Add Card does NOT show save toggle if user already has max # payment cards`() {
        val testPaymentMethods = mutableListOf<UserPaymentMethodModel>()
        repeat(10) { testPaymentMethods += FakeModels.userPaymentMethodModel() }

        setupCardTypeAndPurposeDropdowns()
        setupAccertifyMocks()
        setupPaymentMethods(testPaymentMethods)

        every { authManager.customerIdOrEmpty } returns ""
        every { bookingRepository.booking() } returns flowOf(defaultBooking)
        setupViewModel()

        viewModel.initializeAddEditMode(null)

        currentState.isEditMode.isFalse()
        currentState.showSaveToggle.isFalse()
    }

    /*
    @Test
    fun `initialize screen in Edit Card mode with valid inputs`() {
        val testTitleString = R.string.MANAGE_PROFILE_EDIT_CARD_TITLE

        setupPaymentMethods(paymentMethodList = listOf(
                FakeModels.userPaymentMethodModel(id = "0", issuerType = "V", purposeCode = "B"),
                FakeModels.userPaymentMethodModel(id = "1", issuerType = "A", purposeCode = "O",
                        last4DigitCardNumber = "4111", expMonth = 12, expYear = 23,
                        cardNickName = "Travel Rewards Card", isPreferred = true),
                FakeModels.userPaymentMethodModel(id = "2", issuerType = "M", purposeCode = "P"),
        ))
        setupAccertifyMocks()
        setupCardTypeAndPurposeDropdowns()
        setupViewModel()

        // set up edit mode
        viewModel.initializeAddEditMode("1")

        currentState.showSkeletonView.isFalse()

        1 isEqualTo viewModel.cardTypeIndex.value
        2 isEqualTo viewModel.cardPurposeIndex.value

        verifyState(
                BookingAddEditPaymentInfoState(
                        showSkeletonView = false,
                        isEditMode = true,
                        showScanCardButton = false,
                        toolbarTitle = testTitleString,
                        creditCardNumber = "•••• •••• •••• 4111",
                        expirationDate = "12/23",
                        cardNickname = "Travel Rewards Card",
                        isPreferred = true,
                        // all card types displayed in Edit mode
                        cardTypeOptions = listOf("Visa", "American Express", "Mastercard"),
                        cardPurposeOptions = listOf("Business", "Personal", "Other"),
                        shouldSaveCard = true,
                        showSaveToggle = false
                )
        )

        // recheck input validity
        viewModel.checkInputValidity()
        currentState.areInputsValid.isTrue()
        currentState.showSkeletonView.isFalse()
    }

    @Test
    fun `initialize screen in Add Card mode with scan results`() {
        val testCreditCardNumber = "371449635398431"
        val formattedTestCreditCardNumber = "3714 496353 98431"
        val testExpDate = "10/25"
        val testCardCode = "A"
        val card = CreditCard(testCreditCardNumber, testExpDate, testCardCode)

        setupPaymentMethods()
        setupCardTypeAndPurposeDropdowns()
        setupViewModel()

        viewModel.initializeAddEditMode()
        viewModel.populateScanResults(card)

        formattedTestCreditCardNumber isEqualTo currentState.creditCardNumber
        testExpDate isEqualTo currentState.expirationDate
        "American Express" isEqualTo currentState.cardTypeOptions[viewModel.cardTypeIndex.value!!]

        currentState.showSkeletonView.isFalse()
    }
*/

    @Test
    fun `screen initializes without errors`() {
        setupPaymentMethods()
        setupCardTypeAndPurposeDropdowns()
        setupViewModel()

        // screen initializes without error messages
        viewModel.checkInputValidity()
        currentState.areInputsValid.isTrue()
    }

    /*
    @Test
    fun `error completing card type lookup displays error and navigates back`() {
        setupPaymentMethods()
        setupCardTypeAndPurposeDropdowns()
        every { cardTypeModelState.observeLookup() } returns flowOf(LoadingState.Error())

        setupViewModel()

        viewModel.initializeAddEditMode()

        currentState.showSkeletonView.isTrue()

        verifyEvents(
                BookingAddEditPaymentInfoEvents.DisplayErrorMessage(errorMessage = apiErrorMsg, navigateBack = true)
        )
    }

    @Test
    fun `error completing card purpose lookup displays error and navigates back`() {
        setupPaymentMethods()
        setupCardTypeAndPurposeDropdowns()
        every { purposeModelState.observeLookup() } returns flowOf(LoadingState.Error())

        setupViewModel()

        viewModel.initializeAddEditMode()

        currentState.showSkeletonView.isTrue()

        verifyEvents(
                BookingAddEditPaymentInfoEvents.DisplayErrorMessage(errorMessage = apiErrorMsg, navigateBack = true)
        )
    }
     */

    @Test
    fun `credit card number formatting and validation`() {
        setupPaymentMethods()
        setupCardTypeAndPurposeDropdowns()
        setupViewModel()

        runTest {
            // credit card # formatting + validation
            viewModel.onCreditCardNumberChanged.invoke("123")
            delay(AddEditPaymentInfoNestedViewModel.CARD_VALIDATION_DELAY_MILLIS)
            currentState.creditCardNumberError.isNotNull()
            "123" isEqualTo currentState.creditCardNumber

            viewModel.onCreditCardNumberChanged.invoke("1234567890123456")
            delay(AddEditPaymentInfoNestedViewModel.CARD_VALIDATION_DELAY_MILLIS)
            currentState.creditCardNumberError.isNull()
            "1234 5678 9012 3456" isEqualTo currentState.creditCardNumber
        }
    }

    @Test
    fun `given card type dropdown is shown when credit card number changes from VISA to AMEX then expect correct number is set`() {
        setupPaymentMethods()
        setupAccertifyMocks()
        setupCartMocks()
        setupCardTypeAndPurposeDropdowns()
        setupViewModel()

        runTest {
            // important context for this test - card index 0 is VISA, 1 is AMEX, 2 is MC
            viewModel.initializeAddEditMode()

            // start with a VISA
            viewModel.onCreditCardNumberChanged.invoke("1234567890123456")
            delay(AddEditPaymentInfoNestedViewModel.CARD_VALIDATION_DELAY_MILLIS)
            "1234 5678 9012 3456" isEqualTo currentState.creditCardNumber

            // swap to AMEX
            viewModel.onCreditCardNumberChanged.invoke("341111111111111")
            delay(AddEditPaymentInfoNestedViewModel.CARD_VALIDATION_DELAY_MILLIS)
            "3411 111111 11111" isEqualTo currentState.creditCardNumber
        }
    }

    private fun setupCartMocks() {
        coEvery {
            cartsRepository.getExistingCart()
        } returns defaultData<CartModel>().copy(
                paymentInfo = defaultData<PaymentInfoModel>().copy(
                        acceptedCardTypes = listOf(
                                CreditCardType.AMERICAN_EXPRESS,
                                CreditCardType.VISA,
                                CreditCardType.MASTERCARD
                        )
                )
        )
    }

    @Test
    fun `card holder name validation and stored in state`() {
        setupPaymentMethods()
        setupCardTypeAndPurposeDropdowns()
        setupViewModel()

        val cardHolderName = "Effie Trinket"
        // cardholder name formatting + validation
        viewModel.onCardHolderNameChanged.invoke(cardHolderName)
        cardHolderName isEqualTo currentState.cardHolderName
        currentState.cardHolderNameError.isNull()

        viewModel.onCardHolderNameChanged.invoke("")
        currentState.cardHolderNameError.isNotNull()
    }

    @Test
    fun `cvv validation and stored in state`() {
        setupPaymentMethods()
        setupCardTypeAndPurposeDropdowns()
        setupViewModel()

        val cvv = "123"
        // cvv name formatting + validation
        viewModel.onCvvChanged.invoke(cvv)
        cvv isEqualTo currentState.cvv
        currentState.cvvError.isNull()

        viewModel.onCvvChanged.invoke("")
        currentState.cvvError.isNotNull()
    }

    @Test
    fun `given zipcode when zipcode is updated then expect zip code state to be updated`() {
        setupPaymentMethods()
        setupCardTypeAndPurposeDropdowns()
        setupViewModel()

        val zipCode = "12345"
        viewModel.onZipCodeChanged.invoke(zipCode)
        zipCode isEqualTo currentState.zipCode
    }

    @Test
    fun `save card input toggle`() {
        setupPaymentMethods()
        setupCardTypeAndPurposeDropdowns()
        setupViewModel()

        // save toggle
        viewModel.onSaveCardChanged()
        currentState.shouldSaveCard.isTrue()
        viewModel.onSaveCardChanged()
        currentState.shouldSaveCard.isFalse()
    }

    /*
    @Test
    fun `card purpose dropdown validation`() {
        setupPaymentMethods()
        setupAccertifyMocks()
        setupCardTypeAndPurposeDropdowns()
        setupViewModel()

        viewModel.initializeAddEditMode()

        // card purpose error handling
        viewModel.cardPurposeIndex.value = -2
        currentState.cardPurposeError.isNotNull()

        viewModel.cardPurposeIndex.value = 1
        currentState.cardPurposeError.isNull()
    }
*/
    @Test
    fun `primary card input toggle`() {
        setupPaymentMethods()
        setupCardTypeAndPurposeDropdowns()
        setupViewModel()

        // primary card toggle
        viewModel.onPrimaryCardChanged()
        currentState.isPreferred.isTrue()
        viewModel.onPrimaryCardChanged()
        currentState.isPreferred.isFalse()
    }

    /*
        @Test
        fun `all inputs validation - temporary card`() {
            setupPaymentMethods()
            setupAccertifyMocks()
            setupCardTypeAndPurposeDropdowns()
            setupViewModel()

            provideValidInputsToAddScreenTemporaryCard()

            // recheck input validity
            viewModel.checkInputValidity()
            currentState.areInputsValid.isTrue()
        }

        @Test
        fun `all inputs validation - save card`() {
            setupPaymentMethods()
            setupAccertifyMocks()
            setupCardTypeAndPurposeDropdowns()
            setupViewModel()

            provideValidInputsToAddScreenSaveCard()

            // recheck input validity
            viewModel.checkInputValidity()
            currentState.areInputsValid.isTrue()
        }
     */
    @Test
    fun `clicking done button rechecks all inputs`() {
        setupPaymentMethods()
        setupCardTypeAndPurposeDropdowns()
        setupViewModel()

        // screen initializes without error
        viewModel.checkInputValidity()
        currentState.areInputsValid.isTrue()

        viewModel.onDoneClicked()

        // screen now displays errors
        viewModel.checkInputValidity()
        currentState.areInputsValid.isFalse()

        verify {
            accertifyRepository wasNot called
            paymentMethodsRepository.usePaymentMethod(
                    any(), any(), any(), any(), any(), any()
            ) wasNot called
            paymentMethodsRepository.addPaymentMethod(any(), any(), any(), any()) wasNot called
            paymentMethodsRepository.editPaymentMethod(any(), any(), any()) wasNot called
        }
    }

    /*
    @Test
    fun `accertify IDs generated before submitting temporary card to API`() {
        setupPaymentMethods()
        setupCardTypeAndPurposeDropdowns()
        setupAccertifyMocks()
        every { paymentMethodsRepository.usePaymentMethod(any(), any(), any(), any(), any()) } returns flowOf()
        setupViewModel()

        provideValidInputsToAddScreenTemporaryCard()

        viewModel.onDoneClicked()

        coVerify {
            // generate Accertify IDs
            accertifyRepository.requestTransactionIDsForBookingFlow(any(), any(), any(), any())

            // verify bookingModel has the correct accertify + inAuth ID
            bookingRepository.updateBooking(
                    match {
                        defaultInAuthId == it.inAuthTransactionId
                                && defaultAccertifyId == it.accertifyTransactionId
                    }
            )

            // payment method is submitted to API
            paymentMethodsRepository.usePaymentMethod(any(), defaultSelectedProperty.propertyCode, defaultAccertifyId, defaultInAuthId, any())
        }
    }

    @Test
    fun `accertify IDs generated before submitting save new card to API`() {
        setupPaymentMethods()
        setupMemberInfo()
        setupCardTypeAndPurposeDropdowns()
        setupAccertifyMocks()
        every { paymentMethodsRepository.addPaymentMethod(any(), any(), any(), any()) } returns flowOf()
        setupViewModel()

        provideValidInputsToAddScreenSaveCard()

        viewModel.onDoneClicked()

        coVerify {
            // generate Accertify IDs
            accertifyRepository.requestTransactionIDsForBookingFlow(any(), any(), any(), any())

            // verify bookingModel has the correct accertify + inAuth ID
            bookingRepository.updateBooking(
                    match {
                        defaultInAuthId == it.inAuthTransactionId
                                && defaultAccertifyId == it.accertifyTransactionId
                    }
            )

            // payment method is submitted to API
            paymentMethodsRepository.addPaymentMethod(any(), defaultAccertifyId, defaultInAuthId, any())
        }
    }

    @Test
    fun `accertify IDs generated before submitting edit card to API`() {
        setupPaymentMethods(paymentMethodList = listOf(
                FakeModels.userPaymentMethodModel(id = "0", issuerType = "V", purposeCode = "B"),
                FakeModels.userPaymentMethodModel(id = "1", issuerType = "A", purposeCode = "O",
                        last4DigitCardNumber = "4111", expMonth = 12, expYear = 23,
                        cardNickName = "Travel Rewards Card", isPreferred = true),
                FakeModels.userPaymentMethodModel(id = "2", issuerType = "M", purposeCode = "P"),
        ))
        setupCardTypeAndPurposeDropdowns()
        setupAccertifyMocks()
        every { paymentMethodsRepository.editPaymentMethod(any(), any(), any()) } returns flowOf(
                LoadingState.Success(PaymentMethodsModel(id = "customerId")))
        setupViewModel()

        // set up edit mode
        viewModel.initializeAddEditMode("1")

        viewModel.onDoneClicked()

        coVerify {
            // generate Accertify IDs
            accertifyRepository.requestTransactionIDsForBookingFlow(any(), any(), any(), any())

            // verify bookingModel has the correct accertify + inAuth ID
            bookingRepository.updateBooking(
                    match {
                        defaultInAuthId == it.inAuthTransactionId
                                && defaultAccertifyId == it.accertifyTransactionId
                    }
            )

            // payment method is submitted to API
            paymentMethodsRepository.editPaymentMethod(any(), defaultAccertifyId, defaultInAuthId)
        }
        verifyEvents(BookingAddEditPaymentInfoEvents.NavigateBack)
    }

    @Test
    fun `accertify IDs generated before deleting preferred card`() {
        setupPaymentMethods(paymentMethodList = listOf(
                FakeModels.userPaymentMethodModel(id = "0", issuerType = "V", purposeCode = "B"),
                FakeModels.userPaymentMethodModel(id = "1", issuerType = "A", purposeCode = "O",
                        last4DigitCardNumber = "4111", expMonth = 12, expYear = 23,
                        cardNickName = "Travel Rewards Card", isPreferred = true),
                FakeModels.userPaymentMethodModel(id = "2", issuerType = "M", purposeCode = "P"),
        ))
        setupCardTypeAndPurposeDropdowns()
        setupAccertifyMocks()
        every { paymentMethodsRepository.deletePaymentMethod(any(), any(), any()) } returns flowOf()
        setupViewModel()

        // set up edit mode
        viewModel.initializeAddEditMode("1")

        viewModel.deleteCardFromProfile()

        coVerify {
            // generate Accertify IDs
            accertifyRepository.requestTransactionIDsForBookingFlow(any(), any(), any(), any())

            // verify bookingModel has the correct accertify + inAuth ID
            bookingRepository.updateBooking(
                    match {
                        defaultInAuthId == it.inAuthTransactionId
                                && defaultAccertifyId == it.accertifyTransactionId
                    }
            )
        }
        verify {
            // delete payment method with accertify IDs
            paymentMethodsRepository.deletePaymentMethod(any(), defaultAccertifyId, defaultInAuthId)
        }
    }

    @Test
    fun `accertify IDs NOT generated when deleting a NOT preferred card`() {
        setupPaymentMethods(paymentMethodList = listOf(
                FakeModels.userPaymentMethodModel(id = "0"),
                FakeModels.userPaymentMethodModel(id = "1", isPreferred = false),
                FakeModels.userPaymentMethodModel(id = "2", isPreferred = true),
        ))
        setupCardTypeAndPurposeDropdowns()
        setupAccertifyMocks()
        every { paymentMethodsRepository.deletePaymentMethod(any(), any(), any()) } returns flowOf()
        setupViewModel()

        // set up edit mode
        viewModel.initializeAddEditMode("1")

        viewModel.deleteCardFromProfile()

        coVerify(exactly = 0) {
            // do NOT generate Accertify IDs
            accertifyRepository.requestTransactionIDsForBookingFlow(any(), any(), any(), any())

            // verify bookingModel does NOT get updated with an accertify + inAuth ID
            bookingRepository.updateBooking(
                    match {
                        defaultInAuthId == it.inAuthTransactionId
                                && defaultAccertifyId == it.accertifyTransactionId
                    }
            )
        }
        verify {
            // payment method is submitted to API with NO accertify IDs
            paymentMethodsRepository.deletePaymentMethod(any(), null, null)
        }
    }

    @Test
    fun `member info submitted when saving new card to user profile`() {
        setupPaymentMethods()
        val testMemberInfo = setupMemberInfo()
        setupCardTypeAndPurposeDropdowns()
        setupAccertifyMocks()
        every { paymentMethodsRepository.addPaymentMethod(any(), any(), any(), any()) } returns flowOf()
        setupViewModel()

        provideValidInputsToAddScreenSaveCard()

        viewModel.onDoneClicked()

        coVerify {
            paymentMethodsRepository.addPaymentMethod(any(), any(), any(), eq(testMemberInfo))
        }
    }

    @Test
    fun `display loading state on button when submitting temporary card`() {
        setupPaymentMethods()
        setupAccertifyMocks()
        setupCardTypeAndPurposeDropdowns()
        every { paymentMethodsRepository.usePaymentMethod(any(), any(), any(), any(), any()) } returns flowOf(LoadingState.Loading())
        setupViewModel()

        provideValidInputsToAddScreenTemporaryCard()

        viewModel.onDoneClicked()

        verify { paymentMethodsRepository.usePaymentMethod(any(), any(), any(), any(), any()) }
        currentState.isSaveButtonLoading.isTrue()
    }

    @Test
    fun `display loading state on button when saving new card to profile`() {
        setupPaymentMethods()
        setupMemberInfo()
        setupAccertifyMocks()
        setupCardTypeAndPurposeDropdowns()
        every { paymentMethodsRepository.addPaymentMethod(any(), any(), any(), any()) } returns flowOf(LoadingState.Loading())
        setupViewModel()

        provideValidInputsToAddScreenSaveCard()

        viewModel.onDoneClicked()

        verify { paymentMethodsRepository.addPaymentMethod(any(), any(), any(), any()) }
        currentState.isSaveButtonLoading.isTrue()
    }

    @Test
    fun `display loading state on button when editing card`() {
        setupPaymentMethods(paymentMethodList = listOf(
                FakeModels.userPaymentMethodModel(id = "0", last4DigitCardNumber = "0000"),
                FakeModels.userPaymentMethodModel(id = "1", last4DigitCardNumber = "1111", isPreferred = true)
        ))
        setupAccertifyMocks()
        setupCardTypeAndPurposeDropdowns()
        every { paymentMethodsRepository.editPaymentMethod(any(), any(), any()) } returns flowOf(LoadingState.Loading())
        setupViewModel()

        viewModel.initializeAddEditMode("1")

        viewModel.onDoneClicked()

        currentState.isSaveButtonLoading.isTrue()
        verify { paymentMethodsRepository.editPaymentMethod(any(), any(), any()) }
    }

    @Test
    fun `display loading view when deleting card`() {
        setupPaymentMethods(paymentMethodList = listOf(
                FakeModels.userPaymentMethodModel(id = "0"),
                FakeModels.userPaymentMethodModel(id = "1", isPreferred = true)
        ))
        setupCardTypeAndPurposeDropdowns()
        setupAccertifyMocks()
        every { paymentMethodsRepository.deletePaymentMethod(any(), any(), any()) } returns flowOf(LoadingState.Loading())
        setupViewModel()

        viewModel.initializeAddEditMode("1")

        viewModel.deleteCardFromProfile()

        verifyEvents(BookingAddEditPaymentInfoEvents.DisplayFullScreenProgressLoader(true))
        verify { paymentMethodsRepository.deletePaymentMethod(any(), any(), any()) }
    }

    @Test
    fun `newly created temporary payment card is the selected payment method`() {
        setupPaymentMethods()
        setupCardTypeAndPurposeDropdowns()
        setupAccertifyMocks()

        coEvery {
            paymentMethodsRepository.usePaymentMethod(any(), any(), any(), any(), any())
        } returns flowOf(LoadingState.Success(PaymentMethodsModel(id = TEMPORARY_PAYMENT_METHOD_ID)))

        setupViewModel()

        provideValidInputsToAddScreenTemporaryCard()

        viewModel.onDoneClicked()

        coVerify {
            // payment method is submitted to API
            paymentMethodsRepository.usePaymentMethod(any(), defaultSelectedProperty.propertyCode, defaultAccertifyId, defaultInAuthId, any())

            // newly created card is the selected card
            bookingRepository.updateBooking(
                    match { TEMPORARY_PAYMENT_METHOD_ID == it.paymentMethodId }
            )
        }
        verifyEvents(BookingAddEditPaymentInfoEvents.UseTemporaryCard)
    }

    @Test
    fun `saving temporary card in modify booking flow navigates back`() {
        val confirmationNumber = "1234567890"
        val itemId = "92841"
        val confirmationModel = FakeModels.reservationConfirmationModel(
                itemId = itemId,
                confirmationNumber = confirmationNumber
        )
        val actualPaymentMethodId = UUID.randomUUID().toString()
        val tempCard = FakeModels.userPaymentMethodModel(id = actualPaymentMethodId)
        val paymentMethodBodyParams = listOf(PaymentMethodBodyParams(actualPaymentMethodId, true))
        setupPaymentMethods()
        setupCardTypeAndPurposeDropdowns()
        setupAccertifyMocks()

        coEvery {
            paymentMethodsRepository.usePaymentMethod(any(), any(), any(), any(), any())
        } returns flowOf(LoadingState.Success(PaymentMethodsModel(id = TEMPORARY_PAYMENT_METHOD_ID,
                paymentMethods = listOf(tempCard))))

        // this is a Modify Booking / Payment flow
        every { bookingRepository.booking() } returns flowOf(defaultBooking.copy(
                confirmation = confirmationModel,
                accertifyTransactionId = defaultAccertifyId,
                inAuthTransactionId = defaultInAuthId
        ))

        coEvery {
            paymentMethodsRepository.temporaryPaymentMethod
        } returns flowOf(PaymentMethodsModel(
                id = TEMPORARY_PAYMENT_METHOD_ID,
                paymentMethods = listOf(tempCard)
        ))
        coEvery { paymentMethodsRepository.clearTemporaryPaymentMethod() } just Runs

        coEvery { tripsRepository.forceRefreshTripDetails(confirmationNumber) } returns Unit

        coEvery {
            bookingRepository.modifyTripPaymentMethod(
                    confirmationNumber, itemId, paymentMethodBodyParams, defaultAccertifyId
            )
        } returns LoadingState.Success(confirmationModel)

        setupViewModel()

        provideValidInputsToAddScreenTemporaryCard(navToTrips = true)

        viewModel.onDoneClicked()

        coVerify {
            // payment method is submitted to API
            paymentMethodsRepository.usePaymentMethod(any(), defaultSelectedProperty.propertyCode, defaultAccertifyId, defaultInAuthId, any())

            // newly created card is the selected card
            bookingRepository.updateBooking(
                    match { TEMPORARY_PAYMENT_METHOD_ID == it.paymentMethodId }
            )

            // product details is fetched to determine accepted credit card types
            roomRateRepository.getProductDetails(defaultRateId)
            productModelState.observeProductDetails()

            // temp card if fetched from repo
            paymentMethodsRepository.temporaryPaymentMethod

            // submit Modify Payment call
            bookingRepository.modifyTripPaymentMethod(
                    confirmationNumber, itemId, paymentMethodBodyParams, defaultAccertifyId
            )

            // booking should be updated with new confirmation model
            bookingRepository.updateBooking(match { confirmationModel == it.confirmation })

            // temp payment data should be cleared
            paymentMethodsRepository.clearTemporaryPaymentMethod()

            // force refresh trips data
            tripsRepository.forceRefreshTripDetails(confirmationNumber)
        }
        verifyEvents(
                BookingAddEditPaymentInfoEvents.DisplayMessage(R.string.MODIFY_BOOKING_PAYMENT_SUCCESS),
                BookingAddEditPaymentInfoEvents.NavigateToReservationDetails(confirmationNumber)
        )
    }

    @Test
    fun `newly saved payment card is the selected payment method`() {
        setupPaymentMethods()
        setupMemberInfo()
        setupCardTypeAndPurposeDropdowns()
        setupAccertifyMocks()

        val testPaymentMethodId = DeviceUtils.getUniqueIdentifier()
        val testCardNumber = "0000 0000 0000 1234"

        coEvery {
            paymentMethodsRepository.addPaymentMethod(any(), any(), any(), any())
        } returns flowOf(LoadingState.Success(
                PaymentMethodsModel(
                        id = "customerId",
                        paymentMethods = listOf(
                                FakeModels.userPaymentMethodModel(
                                        id = testPaymentMethodId,
                                        last4DigitCardNumber = "1234"
                                )
                        )
                )
        ))

        setupViewModel()
        provideValidInputsToAddScreenSaveCard()
        viewModel.onCreditCardNumberChanged(testCardNumber)

        viewModel.onDoneClicked()

        coVerify {
            // payment method is submitted to API
            paymentMethodsRepository.addPaymentMethod(any(), defaultAccertifyId, defaultInAuthId, any())

            // newly created card is the selected card
            bookingRepository.updateBooking(match { testPaymentMethodId == it.paymentMethodId })
        }
        verifyEvents(BookingAddEditPaymentInfoEvents.NavigateBack)
    }

    @Test
    fun `deleting a selected card sets the next preferred one as selected`() {
        val testPaymentMethodId = "1"

        every { authManager.customerIdOrEmpty } returns "customerId"

        every { paymentMethodsModelState.observePaymentMethods() }.returnsMany(
                flowOf(LoadingState.Success(
                        PaymentMethodsModel(
                                id = "customerId",
                                paymentMethods = listOf(
                                        FakeModels.userPaymentMethodModel(id = "0"),
                                        FakeModels.userPaymentMethodModel(id = testPaymentMethodId, isPreferred = true),
                                        FakeModels.userPaymentMethodModel(id = "2"),
                                )
                        )
                ))) andThen
                flowOf(LoadingState.Success(PaymentMethodsModel(
                        id = "customerId",
                        paymentMethods = listOf(
                                FakeModels.userPaymentMethodModel(id = "0", isPreferred = true),
                                FakeModels.userPaymentMethodModel(id = "2"),
                        )
                )))
        coEvery { paymentMethodsRepository.customerPaymentMethods } returns paymentMethodsModelState

        setupCardTypeAndPurposeDropdowns()
        setupAccertifyMocks()
        every { bookingRepository.booking() } returns flowOf(
                BookingModel(
                        startDate = defaultStartDate,
                        property = defaultSelectedProperty,
                        paymentMethodId = testPaymentMethodId,
                        accertifyTransactionId = defaultAccertifyId,
                        inAuthTransactionId = defaultInAuthId
                )
        )
        every { paymentMethodsRepository.deletePaymentMethod(any(), any(), any()) } returns flowOf(LoadingState.Success(Unit))
        setupViewModel()

        // set up edit mode
        viewModel.initializeAddEditMode(testPaymentMethodId, false)

        viewModel.deleteCardFromProfile()

        verify {
            // payment method is submitted to API with accertify IDs for editing the new preferred card
            paymentMethodsRepository.deletePaymentMethod(testPaymentMethodId, defaultAccertifyId, defaultInAuthId)

            // refetch to get new preferred card ID
            paymentMethodsRepository.customerPaymentMethods
        }
        coVerify {
            // booking repo updated with new preferred card ID as selected payment method
            bookingRepository.updateBooking(
                    match { "0" == it.paymentMethodId }
            )
        }
        verifyEvents(BookingAddEditPaymentInfoEvents.NavigateBack)
    }

     */

    private fun setupCardTypeAndPurposeDropdowns() {
        every { productExtrasModelState.observeProducts() } returns
                flowOf(
                        LoadingState.Success(
                                defaultData<ProductExtrasModel>().copy(
                                        paymentInfo = PaymentInfoModel(
                                                acceptedCardTypes = listOf(
                                                        CreditCardType.AMERICAN_EXPRESS
                                                ),
                                                paymentMethods = listOf(
                                                        ProductPaymentMethods("8.PMT", false, true)
                                                )
                                        )
                                )
                        )
                )
        coEvery {
            productsRepository.getProductExtras(
                    any(), any()
            )
        } returns productExtrasModelState
        every { bookingRepository.booking() } returns flowOf(defaultBooking)

        val cardTypesLookup = LookupModel(
                "cardTypesLookup",
                listOf(
                        DataItem("V", "Visa", "Visa"),
                        DataItem(
                                CreditCardType.AMERICAN_EXPRESS.code.orEmpty(),
                                "American Express",
                                "American Express"
                        ),
                        DataItem("M", "Mastercard", "Mastercard"),
                        DataItem("R", "Discover", "Discover")
                ),
                "cardTypesLookup"
        )
        every { cardTypeModelState.observe(any(), any()) } returns flowOf(
                LoadingState.Success(
                        cardTypesLookup
                )
        )
        coEvery { lookupsRepository.creditCardTypes } returns cardTypeModelState

        val purposeLookup = LookupModel(
                "purposeLookup",
                listOf(
                        DataItem("B", "Business", "Business"),
                        DataItem("P", "Personal", "Personal"),
                        DataItem("O", "Other", "Other"),
                ),
                "purposeLookup"
        )
        every { purposeModelState.observe(any(), any()) } returns flowOf(
                LoadingState.Success(
                        purposeLookup
                )
        )
        coEvery { lookupsRepository.purposeTypes } returns purposeModelState
    }

    private fun setupPaymentMethods(paymentMethodList: List<UserPaymentMethodModel>? = null) {
        every { authManager.customerIdOrEmpty } returns "customerId"

        val paymentMethods = PaymentMethodsModel(
                id = "customerId",
                paymentMethods = paymentMethodList ?: listOf(FakeModels.userPaymentMethodModel())
        )
        every { paymentMethodsModelState.observePaymentMethods() } returns flowOf(
                LoadingState.Success(paymentMethods)
        )
        coEvery { paymentMethodsRepository.customerPaymentMethods } returns paymentMethodsModelState
    }

    private fun setupAccertifyMocks() {
        every { bookingRepository.booking() } returns flowOf(defaultBooking)
        coEvery { bookingRepository.updateBooking(any()) } returns Unit
        coEvery {
            accertifyRepository.requestTransactionIDsForBookingFlow(
                    any(), any(), any(), any(), any()
            )
        } returns Pair(defaultInAuthId, defaultAccertifyId)
    }

    //Used in tests that were commented out
    @Suppress("UnusedPrivateMember")
    private fun setupMemberInfo(memberInfo: MemberInformation? = null): MemberInformation {
        val testData: MemberInformation = memberInfo ?: MemberInformation(
                "rewardsNumber",
                "currentLevelCode",
                "katniss.everdeen@hungergames.com",
                "Philadelphia",
                "USA",
                "19128"
        )

        every { authManager.customerIdOrEmpty } returns "customerId"

        every { userInfoModelState.observeUser() } returns flowOf(
                LoadingState.Success(
                        FakeModels.userInfoModel(
                                emails = listOf(
                                        FakeModels.userEmailModel(),
                                        FakeModels.userEmailModel(
                                                emailAddress = testData.memberEmailAddress,
                                                isPrimary = true
                                        ),
                                ),
                                addresses = listOf(
                                        FakeModels.userAddressModel(),
                                        FakeModels.userAddressModel(
                                                city = testData.memberCity,
                                                countryCode = testData.memberCountry,
                                                postalCode = testData.memberPostalCode,
                                                isPrimaryAddress = true
                                        )
                                )
                        )
                )
        )
        every { userRepository.userInfo } returns userInfoModelState

        every { userRewardsModelState.observeUser() } returns flowOf(
                LoadingState.Success(
                        FakeModels.userRewardsModel(
                                rewardsNumber = testData.memberId,
                                currentLevelCode = testData.memberLevel
                        )
                )
        )
        every { userRepository.rewards } returns userRewardsModelState

        return testData
    }

    /**
     * Helper method to provide valid inputs to the Add screen - temporary payment method.
     */
    //Used in tests that were commented out
    @Suppress("UnusedPrivateMember")
    private fun provideValidInputsToAddScreenTemporaryCard(navToTrips: Boolean = false) {
        viewModel.initializeAddEditMode(navToTrips = navToTrips)
        viewModel.addEditCardVM.onCreditCardNumberChanged.invoke("1234567890123456")
        viewModel.addEditCardVM.cardTypeIndex.value = 0
        viewModel.addEditCardVM.onExpirationDateChanged.invoke("0831")
        viewModel.onCardHolderNameChanged.invoke("Peeta Mellark")
        viewModel.addEditCardVM.onCvvChanged.invoke("1234")
    }

    /**
     * Helper method to provide valid inputs to the Add screen - save payment method.
     */
    //Used in tests that were commented out
    @Suppress("UnusedPrivateMember")
    private fun provideValidInputsToAddScreenSaveCard() {
        viewModel.initializeAddEditMode()
        viewModel.addEditCardVM.onCreditCardNumberChanged.invoke("1234567890123456")
        viewModel.addEditCardVM.cardTypeIndex.value = 0
        viewModel.addEditCardVM.onExpirationDateChanged.invoke("0831")
        viewModel.onCardHolderNameChanged.invoke("Peeta Mellark")
        viewModel.addEditCardVM.onCvvChanged.invoke("1234")
        viewModel.onSaveCardChanged()
        viewModel.addEditCardVM.cardPurposeIndex.value = 2
    }
}
