package com.marriott.mrt.v10.features.loyalty.sub_features.payment_info.add_edit

import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.core_test.DataDefaults.defaultData
import com.marriott.mrt.core_test.MarriottBaseViewModelTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.core_test.isFalse
import com.marriott.mrt.core_test.isNull
import com.marriott.mrt.core_test.isTrue
import com.marriott.mrt.v10.core.persistence.models.booking.BookingModel
import com.marriott.mrt.v10.core.persistence.models.lookup.DataItem
import com.marriott.mrt.v10.core.persistence.models.lookup.LookupModel
import com.marriott.mrt.v10.core.persistence.models.payment.PaymentMethodsModel
import com.marriott.mrt.v10.core.persistence.models.user.UserInfoModel
import com.marriott.mrt.v10.core.persistence.models.user.UserPaymentMethodModel
import com.marriott.mrt.v10.core.persistence.models.user.UserRewardsModel
import com.marriott.mrt.v10.core.repositories.MRTCustomerModelState
import com.marriott.mrt.v10.core.repositories.MRTModelState
import com.marriott.mrt.v10.core.repositories.accertify.AccertifyRepository
import com.marriott.mrt.v10.core.repositories.booking.BookingRepository
import com.marriott.mrt.v10.core.repositories.lookups.LookupsRepository
import com.marriott.mrt.v10.core.repositories.paymentmethods.PaymentMethodsRepository
import com.marriott.mrt.v10.core.repositories.paymentmethods.observePaymentMethods
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.repositories.user.observeUser
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.core.util.payments.CreditCard
import com.marriott.mrt.v10.core.util.payments.CreditCardType
import com.marriott.mrt.v10.features.common.payments.AddEditPaymentEvents
import com.marriott.mrt.v10.features.common.payments.AddEditPaymentInfoNestedViewModel
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.payment_information.add_edit.view_model.LoyaltyAddEditPaymentInfoAnalytics
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.payment_information.add_edit.view_model.LoyaltyAddEditPaymentInfoEvents
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.payment_information.add_edit.view_model.LoyaltyAddEditPaymentInfoState
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.payment_information.add_edit.view_model.LoyaltyAddEditPaymentInfoViewModel
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runTest
import org.junit.Ignore
import org.junit.Test
import java.text.SimpleDateFormat

class LoyaltyAddEditPaymentInfoViewModelTest :
    MarriottBaseViewModelTest<LoyaltyAddEditPaymentInfoState, AddEditPaymentEvents, LoyaltyAddEditPaymentInfoViewModel>() {

    private val authManager: AuthManager = mockk(relaxed = true)
    private val accertifyRepository: AccertifyRepository = mockk(relaxed = true)
    private val bookingRepository: BookingRepository = mockk(relaxed = true)
    private val lookupsRepository: LookupsRepository = mockk(relaxed = true)
    private val paymentMethodsRepository: PaymentMethodsRepository = mockk(relaxed = true)
    private val userRepository: UserRepository = mockk(relaxed = true)
    private val analytics: LoyaltyAddEditPaymentInfoAnalytics = mockk(relaxed = true)
    private val contentResolver: MRTContentResolver = mockk(relaxed = true)
    private val dateResolver: MRTDateResolver = mockk(relaxed = true)
    private val cardTypeModelState: MRTModelState<LookupModel> = mockk(relaxed = true)
    private val purposeModelState: MRTModelState<LookupModel> = mockk(relaxed = true)
    private val paymentMethodsModelState: MRTCustomerModelState<PaymentMethodsModel> = mockk(
            relaxed = true
    )
    private val userRewardsModelState: MRTCustomerModelState<UserRewardsModel> = mockk(
            relaxed = true
    )
    private val userInfoModelState: MRTCustomerModelState<UserInfoModel> = mockk(
            relaxed = true
    )
    private val defaultInAuthId = "inAuthId"
    private val defaultAccertifyId = "accertifyId"
    private val defaultBooking = BookingModel()
    private val apiErrorMsg = "error"
    private val cardTypesLookup = LookupModel(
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

    override fun viewModelProvider(): LoyaltyAddEditPaymentInfoViewModel =
            LoyaltyAddEditPaymentInfoViewModel(
                    authManager,
                    accertifyRepository,
                    lookupsRepository,
                    paymentMethodsRepository,
                    userRepository,
                    dateResolver,
                    contentResolver,
                    analytics
            )

    override fun setup() {
        super.setup()
        every { contentResolver.getString(any()) } returns "testString"
        every {
            contentResolver.getString(
                    R.string.API_ERROR_API_IS_DOWN_MESSAGE
            )
        } returns apiErrorMsg
        every { dateResolver.getDateFormatter(any()) } returns SimpleDateFormat("MM/yy")
    }

    @Test
    fun `given card type dropdown is shown when credit card number changes from VISA to AMEX then expect correct number is set`() {
        //given
        setupPaymentMethods()
        setupAccertifyMocks()
        setupCardTypeAndPurposeDropdowns()
        setupViewModel()

        runTest {
            //when
            // important context for this test - card index 0 is VISA, 1 is AMEX, 2 is MC
            viewModel.initializeAddEditMode()
            //then
            // start with a VISA
            viewModel.onCreditCardNumberChanged.invoke("1234567890123456")
            advanceTimeBy(AddEditPaymentInfoNestedViewModel.CARD_VALIDATION_DELAY_MILLIS)
            currentState.creditCardNumber isEqualTo "1234 5678 9012 3456"
            // swap to AMEX
            viewModel.onCreditCardNumberChanged.invoke("341111111111111")
            advanceTimeBy(AddEditPaymentInfoNestedViewModel.CARD_VALIDATION_DELAY_MILLIS)
            currentState.creditCardNumber isEqualTo "3411 1111 1111 111"
            verify { analytics.trackPageName(isAddCard = true) }
        }
    }

    @Test
    fun `given viewModel initialized when initializeAddEditMode with id called then verify state value`() {
        //given
        setupPaymentMethods()
        setupAccertifyMocks()
        setupCardTypeAndPurposeDropdowns()
        setupViewModel()
        //when
        viewModel.initializeAddEditMode("id")
        //then
        currentState.isPreferred isEqualTo false
        currentState.toolbarTitle isEqualTo R.string.MANAGE_PROFILE_EDIT_CARD_TITLE

    }

    @Test
    fun `given viewModel initialized when initializeAddEditMode with payment failure called then verify DisplayErrorMessage event`() {
        //given
        setupPaymentMethodsFailure()
        setupAccertifyMocks()
        setupCardTypeAndPurposeDropdowns()
        setupViewModel()
        //when
        viewModel.initializeAddEditMode("id")
        //then
        currentState.isPreferred isEqualTo false
        verify { analytics.trackPageName(isAddCard = false) }
        verifyEvent(LoyaltyAddEditPaymentInfoEvents.DisplayErrorMessage("error", true))
    }

    @Test
    fun `given viewModel initialized when initializeAddEditMode with payment, cards and purpose failure called then verify state value`() {
        //given
        setupPaymentMethodsFailure()
        setupAccertifyMocks()
        setupCardTypeAndPurposeDropdownsFailure()
        setupViewModel()
        //when
        viewModel.initializeAddEditMode("id")
        //then
        currentState.isPreferred isEqualTo false
        verify { analytics.trackPageName(isAddCard = false) }
        verifyEvent(LoyaltyAddEditPaymentInfoEvents.DisplayErrorMessage("error", true))
    }

    @Test
    fun `given viewModel initialized when zipcode is updated then expect zip code state to be updated`() {
        //given
        setupPaymentMethods()
        setupCardTypeAndPurposeDropdowns()
        every {
            contentResolver.getString(
                    R.string.CREDIT_CARD_POSTAL_CODE_ERROR
            )
        } returns "Enter a valid ZIP/postal code"
        setupViewModel()
        //when
        val zipCode = "12345"
        viewModel.onZipCodeChanged.invoke(zipCode)
        //then
        zipCode isEqualTo currentState.zipCode
    }

    @Test
    fun `given viewModel initialized when zipcode is blank then expect zip code state to be updated`() {
        //given
        every {
            contentResolver.getString(
                    R.string.CREDIT_CARD_POSTAL_CODE_ERROR
            )
        } returns "Enter a valid ZIP/postal code"
        setupPaymentMethods()
        setupCardTypeAndPurposeDropdowns()
        setupViewModel()
        //when
        val zipCode = ""
        viewModel.onZipCodeChanged.invoke(zipCode)
        //then
        currentState.zipCode isEqualTo zipCode
        currentState.zipCodeError isEqualTo R.string.CREDIT_CARD_POSTAL_CODE_ERROR
    }

    @Test
    fun `given viewModel initialized when onDoneClicked called then verify state values`() {
        //given
        setupPaymentMethods()
        setupCardTypeAndPurposeDropdowns()
        setupViewModel()
        //when

        val zipCode = "12345"
        viewModel.onZipCodeChanged.invoke(zipCode)
        viewModel.addEditCardVM.onExpirationDateChanged.invoke("0739")
        viewModel.populateScanResults(
                CreditCard(cardNumber = "1234567890123456", expirationDate = null, type = null)
        )

        viewModel.onDoneClicked()
        //then
        currentState.isPreferred isEqualTo false
        currentState.zipCodeError isEqualTo null
        currentState.expirationDateError isEqualTo null
        currentState.cardTypeError isEqualTo R.string.SELECT_A_CARD_ERROR

    }

    @Test
    fun `given viewModel initialized when onBackClicked then the correct event is captured`() {
        // given
        setupViewModel()
        // when
        viewModel.onBackClicked()
        // then
        verifyEvent(LoyaltyAddEditPaymentInfoEvents.NavigateBack)
    }

    @Test
    fun `given viewModel initialized when onDeleteCardClicked then the correct event is captured`() {
        // given
        setupViewModel()
        // when
        viewModel.onDeleteCardClicked()
        // then
        verifyEvent(LoyaltyAddEditPaymentInfoEvents.ShowDeleteConfirmationDialog)
    }

    @Test
    fun `given viewModel initialized when onActionTileClicked then the correct event is captured`() {
        // given
        setupViewModel()
        // when
        viewModel.onActionTileClicked()
        // then
        verifyEvent(LoyaltyAddEditPaymentInfoEvents.NavigateToCameraScanCard)
    }

    @Ignore(
            "is this needed because null cannot come back from `accertifyRepository.requestTransactionIDsForProfileFlow()`"
    )
    @Test
    fun `given card is preferred accertify repo returns null when deleting a preferred card then an error message is shown and repo call is not made`() {
        // given
        setupPaymentMethods()
        setupViewModel()
        coEvery {
            accertifyRepository.requestTransactionIDsForProfileFlow()
        } returns Pair("", "")// was null
        viewModel.addEditCardVM.paymentMethodId = "id"
        viewModel.addEditCardVM.didFakeEditPartiallyFail = false
        viewModel.addEditCardVM.setupEditCardData(
                defaultData<UserPaymentMethodModel>()
        )
        // when
        viewModel.deleteCardFromProfile()
        // then
        verifyEvents(
                LoyaltyAddEditPaymentInfoEvents.DisplayFullScreenProgressLoader(false),
                LoyaltyAddEditPaymentInfoEvents.DisplayErrorMessage(
                        contentResolver.getString(R.string.API_ERROR_API_IS_DOWN_MESSAGE)
                )
        )
        coVerify(exactly = 0) {
            paymentMethodsRepository.deletePaymentMethod(
                    paymentMethodId = any(),
                    accertifyId = any(),
                    inAuthId = any()
            )
        }
    }

    @Ignore(
            "is this needed because null cannot come back from `accertifyRepository.requestTransactionIDsForProfileFlow()`"
    )
    @Test
    fun `given card should fake edit and accertify repo returns null when deleting a payment method a null accertify is passed`() {
        // given
        setupPaymentMethods()
        setupViewModel()
        viewModel.addEditCardVM.paymentMethodId = "id"
        viewModel.addEditCardVM.setupEditCardData(
                defaultData<UserPaymentMethodModel>().copy(isPreferred = false)
        )
        coEvery {
            accertifyRepository.requestTransactionIDsForProfileFlow()
        } returns Pair("", "")// was null
        // when
        viewModel.deleteCardFromProfile()
        // then
        verifyEvents(
                LoyaltyAddEditPaymentInfoEvents.DisplayFullScreenProgressLoader(false),
                LoyaltyAddEditPaymentInfoEvents.DisplayErrorMessage(
                        contentResolver.getString(R.string.API_ERROR_API_IS_DOWN_MESSAGE)
                )
        )
        coVerify(exactly = 0) {
            paymentMethodsRepository.deletePaymentMethod(
                    paymentMethodId = any(),
                    accertifyId = any(),
                    inAuthId = any()
            )
        }
    }

    @Test
    fun `given card is not preferred card and should not fake edit when deleting payment method a null accertify is passed and repo call is made with null accertify`() {
        // given
        setupPaymentMethods()
        setupViewModel()
        viewModel.addEditCardVM.paymentMethodId = "id"
        coEvery {
            paymentMethodsRepository.deletePaymentMethod(
                    paymentMethodId = any(),
                    accertifyId = any(),
                    inAuthId = any()
            )
        } returns flowOf(
                LoadingState.Success(
                        Unit
                )
        )
        // when
        viewModel.deleteCardFromProfile()
        // then
        coVerify {
            paymentMethodsRepository.deletePaymentMethod(
                    paymentMethodId = "id",
                    accertifyId = null,
                    inAuthId = null
            )
        }
    }

    @Test
    fun `given card should fake edit and accertify repo doesn't return null when deleting payment method repo is called with correct vals`() {
        // given
        setupPaymentMethods()
        setupUserDataMocks()
        setupViewModel()
        viewModel.addEditCardVM.paymentMethodId = "id"
        coEvery {
            paymentMethodsRepository.deletePaymentMethod(
                    paymentMethodId = any(),
                    accertifyId = any(),
                    inAuthId = any()
            )
        } returns flowOf(
                LoadingState.Success(
                        Unit
                )
        )
        coEvery {
            paymentMethodsRepository.addPaymentMethod(
                    paymentMethodModel = any(),
                    accertifyId = any(),
                    inAuthId = any(),
                    memberInfo = any()
            )
        } returns flowOf(
                LoadingState.Success(
                        defaultData<PaymentMethodsModel>()
                )
        )
        viewModel.addEditCardVM.setupEditCardData(
                defaultData<UserPaymentMethodModel>().copy(isPreferred = false)
        )
        coEvery {
            accertifyRepository.requestTransactionIDsForProfileFlow()
        } returns Pair("First", "Second")
        // when
        viewModel.deleteCardFromProfile()
        // then
        coVerify {
            paymentMethodsRepository.deletePaymentMethod(
                    paymentMethodId = "id",
                    accertifyId = "Second",
                    inAuthId = "First"
            )
        }
    }

    @Test
    fun `given card is preferred and accertify repo doesn't return null when deleting payment method repo is called with correct vals`() {
        // given
        setupPaymentMethods()
        setupUserDataMocks()
        setupViewModel()
        viewModel.addEditCardVM.paymentMethodId = "id"
        coEvery {
            paymentMethodsRepository.deletePaymentMethod(
                    paymentMethodId = any(),
                    accertifyId = any(),
                    inAuthId = any()
            )
        } returns flowOf(
                LoadingState.Success(
                        Unit
                )
        )
        coEvery {
            paymentMethodsRepository.addPaymentMethod(
                    paymentMethodModel = any(),
                    accertifyId = any(),
                    inAuthId = any(),
                    memberInfo = any()
            )
        } returns flowOf(
                LoadingState.Success(
                        defaultData<PaymentMethodsModel>()
                )
        )
        viewModel.addEditCardVM.setupEditCardData(
                defaultData<UserPaymentMethodModel>().copy(isPreferred = true)
        )
        coEvery {
            accertifyRepository.requestTransactionIDsForProfileFlow()
        } returns Pair("First", "Second")
        // when
        viewModel.deleteCardFromProfile()
        // then
        coVerify {
            paymentMethodsRepository.deletePaymentMethod(
                    paymentMethodId = "id",
                    accertifyId = "Second",
                    inAuthId = "First"
            )
        }
    }

    @Test
    fun `given delete card repo called and fake edit is false is made when call is successful then correct methods are called`() {
        // given
        setupPaymentMethods()
        setupUserDataMocks()
        setupViewModel()
        viewModel.addEditCardVM.paymentMethodId = "id"
        coEvery {
            paymentMethodsRepository.deletePaymentMethod(
                    paymentMethodId = any(),
                    accertifyId = any(),
                    inAuthId = any()
            )
        } returns flowOf(
                LoadingState.Success(
                        Unit
                )
        )
        // when
        viewModel.deleteCardFromProfile()
        // then
        verifyEvent(
                LoyaltyAddEditPaymentInfoEvents.NavigateBack
        )
    }

    @Test
    fun `given delete card repo called is made when call fails then correct methods are called`() {
        // given
        setupPaymentMethods()
        setupViewModel()
        viewModel.addEditCardVM.paymentMethodId = "id"
        coEvery {
            paymentMethodsRepository.deletePaymentMethod(
                    paymentMethodId = any(),
                    accertifyId = any(),
                    inAuthId = any()
            )
        } returns flowOf(
                LoadingState.Error(
                        Unit
                )
        )
        every {
            contentResolver.getString(R.string.CREDIT_CARD_ERROR_SAVING)
        } returns "error"
        // when
        viewModel.deleteCardFromProfile()
        // then
        verifyEvents(
                LoyaltyAddEditPaymentInfoEvents.DisplayErrorMessage("error", false),
                LoyaltyAddEditPaymentInfoEvents.DisplayFullScreenProgressLoader(false)
        )
        currentState.isSaveButtonLoading isEqualTo false
    }

    @Test
    fun `given onPrimaryCard is invoke when done by user interactions then verify state changes for onPrimaryCardChanged`() {
        //given
        setupViewModel()
        currentState.isPreferred.isFalse()
        //when
        // primary card toggle is selected
        viewModel.onPrimaryCardChanged()
        //then
        currentState.isPreferred.isTrue()
        // primary card toggle is selected state should be false
        viewModel.onPrimaryCardChanged()
        currentState.isPreferred.isFalse()
    }

    @Test
    fun `given updateScanCardVisibility is invoke when done by user interactions (goes to add or edit screen) then verify state changes for updateScanCardVisibility`() {
        //given
        setupViewModel()
        //when
        viewModel.updateScanCardVisibility()
        //then
        currentState.showScanCardButton.isTrue()
    }

    @Test
    fun `given card is scanned when user taps scan card then verify card scan results`() {
        //given
        setupViewModel()
        //when
        viewModel.populateScanResults(
                CreditCard(cardNumber = "234343", expirationDate = null, type = null)
        )
        //then
        currentState.cardTypeError.isNull()
        currentState.expirationDate.isNull()
        currentState.creditCardNumber isEqualTo "2343 43"
        currentState.creditCardNumberError isEqualTo R.string.VALID_CARD_NUMBER_ERROR
    }

    @Test
    fun `given an expiration date when the user enters it then show correct formatting and validation`() {
        //given
        setupViewModel()
        //when
        viewModel.onExpirationDateChanged.invoke("043")
        //then
        currentState.expirationDateError isEqualTo R.string.EXPIRATION_DATE_ERROR
        "04/3" isEqualTo currentState.expirationDate
    }

    @Test
    fun `given viewModel initialized when nickname changed then verify current state nickname`() {
        //given
        setupViewModel()
        //when
        viewModel.onCardNicknameChanged.invoke("Nick name")
        //then
        currentState.cardNickname isEqualTo "Nick name"
    }

    @Test
    fun `given viewModel initialized when checkInputValidity then verify current state input validity`() {
        //given
        setupViewModel()
        //when
        viewModel.checkInputValidity()
        //then
        currentState.areInputsValid isEqualTo true
    }

    private fun setupCardTypeAndPurposeDropdowns() {
        every { bookingRepository.booking() } returns flowOf(defaultBooking)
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

    private fun setupCardTypeAndPurposeDropdownsFailure() {
        every { bookingRepository.booking() } returns flowOf(defaultBooking)

        every { cardTypeModelState.observe(any(), any()) } returns flowOf(
                LoadingState.Error()
        )
        coEvery { lookupsRepository.creditCardTypes } returns cardTypeModelState
        every { purposeModelState.observe(any(), any()) } returns flowOf(
                LoadingState.Error()
        )
        coEvery { lookupsRepository.purposeTypes } returns purposeModelState
    }

    private fun setupPaymentMethods(paymentMethodList: List<UserPaymentMethodModel>? = null) {
        every { authManager.customerIdOrEmpty } returns "customerId"

        val paymentMethods = PaymentMethodsModel(
                id = "customerId",
                paymentMethods = paymentMethodList ?: listOf(
                        defaultData<UserPaymentMethodModel>().copy(
                                id = "id",
                                customerId = "customerId",
                                encodedPaymentData = "encodedPaymentData",
                                paymentMethodType = "paymentMethodType",
                                issuerType = "A",
                                last4DigitCardNumber = "3456",
                                cardNickName = "nickname",
                                purposeCode = "B",
                                purposeDescription = null,
                                createTimestamp = "",
                                updateTimestamp = "",
                                expMonth = 12,
                                expYear = 2030,
                                isCoBrand = false,
                                coBrandIssuerCode = "PREP",
                                coBrandProductCode = "coBrandProductCode",
                                isPreferred = false,
                                freedomPayToken = "freedomPayToken",
                                revisionToken = "revisionToken"
                        )
                )
        )
        every { paymentMethodsModelState.observePaymentMethods() } returns flowOf(
                LoadingState.Success(paymentMethods)
        )
        coEvery { paymentMethodsRepository.customerPaymentMethods } returns paymentMethodsModelState
    }

    private fun setupPaymentMethodsFailure() {
        every { authManager.customerIdOrEmpty } returns "customerId"
        every { paymentMethodsModelState.observePaymentMethods() } returns flowOf(
                LoadingState.Error()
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

    private fun setupUserDataMocks() {
        coEvery {
            userRepository.rewards
        } returns userRewardsModelState
        coEvery {
            userRepository.userInfo
        } returns userInfoModelState
        coEvery {
            userRewardsModelState.observeUser()
        } returns flowOf(
                LoadingState.Success(
                        defaultData<UserRewardsModel>()
                )
        )

        coEvery {
            userInfoModelState.observeUser()
        } returns flowOf(
                LoadingState.Success(
                        defaultData<UserInfoModel>()
                )
        )
    }
}
