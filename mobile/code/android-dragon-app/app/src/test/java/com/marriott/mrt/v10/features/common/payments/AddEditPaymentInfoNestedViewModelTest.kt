package com.marriott.mrt.v10.features.common.payments

import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.network.v3.services.consumers.common.models.payment_methods.MemberInformation
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.core_test.DataDefaults.defaultData
import com.marriott.mrt.core_test.MarriottBaseNestedViewModelTest
import com.marriott.mrt.core_test.isEmptyString
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.core_test.isFalse
import com.marriott.mrt.core_test.isNotNull
import com.marriott.mrt.core_test.isNull
import com.marriott.mrt.core_test.isTrue
import com.marriott.mrt.v10.core.persistence.models.lookup.DataItem
import com.marriott.mrt.v10.core.persistence.models.lookup.LookupModel
import com.marriott.mrt.v10.core.persistence.models.payment.PaymentMethodsModel
import com.marriott.mrt.v10.core.persistence.models.user.UserInfoModel
import com.marriott.mrt.v10.core.persistence.models.user.UserPaymentMethodModel
import com.marriott.mrt.v10.core.persistence.models.user.UserRewardsModel
import com.marriott.mrt.v10.core.repositories.MRTCustomerModelState
import com.marriott.mrt.v10.core.repositories.MRTModelState
import com.marriott.mrt.v10.core.repositories.lookups.LookupsRepository
import com.marriott.mrt.v10.core.repositories.paymentmethods.PaymentMethodsRepository
import com.marriott.mrt.v10.core.repositories.paymentmethods.observePaymentMethods
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.repositories.user.observeUser
import com.marriott.mrt.v10.core.util.DeviceUtils
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.core.util.payments.CreditCard
import com.marriott.mrt.v10.core.util.payments.CreditCardType
import com.marriott.mrt.v10.features.booking.adapter_model.CardActionTileActions
import com.marriott.mrt.v10.features.booking.adapter_model.CardActionTileItem
import com.marriott.mrt.v10.utils.FakeModels
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Test
import java.text.SimpleDateFormat

class AddEditPaymentInfoNestedViewModelTest :
    MarriottBaseNestedViewModelTest<AddEditPaymentState, AddEditPaymentInfoNestedViewModel>() {
    private val authManager: AuthManager = mockk(relaxed = true)
    private val lookupsRepository: LookupsRepository = mockk(relaxed = true)
    private val paymentMethodsRepository: PaymentMethodsRepository = mockk(relaxed = true)
    private val userRepository: UserRepository = mockk(relaxed = true)

    private val dateResolver: MRTDateResolver = mockk(relaxed = true)

    private val cardTypeModelState: MRTModelState<LookupModel> = mockk(relaxed = true)
    private val purposeModelState: MRTModelState<LookupModel> = mockk(relaxed = true)
    private val paymentMethodsModelState: MRTCustomerModelState<PaymentMethodsModel> = mockk(
            relaxed = true
    )
    private val userInfoModelState: MRTCustomerModelState<UserInfoModel> = mockk(relaxed = true)
    private val userRewardsModelState: MRTCustomerModelState<UserRewardsModel> = mockk(
            relaxed = true
    )

    private val actions: AddEditPaymentActions = mockk(relaxed = true)
    private val cardTileActions: CardActionTileActions = mockk(relaxed = true)

    val cardTypesLookup = LookupModel(
            "cardTypesLookup",
            listOf(
                    DataItem(
                            CreditCardType.VISA.code.orEmpty(),
                            "Visa",
                            "Visa"
                    ),
                    DataItem(
                            CreditCardType.AMERICAN_EXPRESS.code.orEmpty(),
                            "American Express",
                            "American Express"
                    ),
                    DataItem(
                            CreditCardType.MASTERCARD.code.orEmpty(),
                            "Mastercard",
                            "Mastercard"
                    ),
                    DataItem(
                            CreditCardType.DISCOVER.code.orEmpty(),
                            "Discover",
                            "Discover"
                    ),
                    DataItem(
                            CreditCardType.CHINA_UNIONPAY.code.orEmpty(),
                            "Union Pay",
                            "Union Pay"
                    ),
                    DataItem(
                            CreditCardType.DINERS_CLUB.code.orEmpty(),
                            "Diner's Club",
                            "Diner's Club"
                    )
            ),
            "cardTypesLookup"
    )

    val purposeLookup = LookupModel(
            "purposeLookup",
            listOf(
                    DataItem("B", "Business", "Business"),
                    DataItem("P", "Personal", "Personal"),
                    DataItem("O", "Other", "Other"),
            ),
            "purposeLookup"
    )

    override fun viewModelProvider(): AddEditPaymentInfoNestedViewModel {
        every {
            actions.nestedScope
        } returns testScope

        return AddEditPaymentInfoNestedViewModel(
                authManager = authManager,
                lookupsRepository = lookupsRepository,
                paymentMethodsRepository = paymentMethodsRepository,
                userRepository = userRepository,
                dateResolver = dateResolver,
                actions = actions,
                cardTileActions = cardTileActions
        )
    }

    @Test
    fun `given vm init when no action then verify no layout is use`() {
        setupViewModel()
        viewModel.getLayoutId() isEqualTo -1
    }

    @Test
    fun `initial state check`() {
        setupViewModel()

        verifyState(AddEditPaymentState())
    }

    @Test
    fun `given screen is init when scan card is shown then verify CardActionTileItem with the correct params is created`() {
        setupViewModel()

        viewModel.scanCardItem isEqualTo CardActionTileItem(
                startIconResId = R.drawable.ic_camera_10,
                labelResId = R.string.SCAN_CARD_HEADER_LABEL,
                actions = cardTileActions
        )
    }

    @Test
    fun `given no cvv is entered when user taps on done or CVV textfield then show error state`() {
        setupViewModel()
        viewModel.onCvvChanged.invoke("")
        AddEditPaymentViewStates.CVV isEqualTo currentState.viewState
        currentState.cvv?.isEmptyString()
        R.string.VALID_CVV_NUMBER_ERROR isEqualTo currentState.cvvError
    }

    @Test
    fun `given incorrect cvv entered when user enters info on textfield then show error state`() {
        setupCardTypeAndPurposeTypeLists()

        setupViewModel()

        viewModel.cardTypeIndex.value = 0
        viewModel.onCreditCardTypesLoaded(cardTypesLookup, listOf(CreditCardType.VISA), true)
        viewModel.onCvvChanged.invoke("12")

        AddEditPaymentViewStates.CVV isEqualTo currentState.viewState
        "12" isEqualTo currentState.cvv
        R.string.VALID_CVV_NUMBER_ERROR isEqualTo currentState.cvvError
    }

    @Test
    fun `given user has an AMEX card when incorrect cvv entered for american express then show error state`() {
        setupCardTypeAndPurposeTypeLists()

        setupViewModel()

        viewModel.cardTypeIndex.value = 0
        viewModel.onCreditCardTypesLoaded(
                cardTypesLookup,
                listOf(CreditCardType.AMERICAN_EXPRESS),
                true
        )
        viewModel.onCvvChanged.invoke("123")

        AddEditPaymentViewStates.CVV isEqualTo currentState.viewState
        "123" isEqualTo currentState.cvv
        currentState.cvvError isEqualTo R.string.VALID_CVV_NUMBER_ERROR
    }

    @Test
    fun `given american express card when valid cvv entered then show no error state`() {
        setupCardTypeAndPurposeTypeLists()

        setupViewModel()

        viewModel.cardTypeIndex.value = 0
        viewModel.onCreditCardTypesLoaded(
                cardTypesLookup,
                listOf(CreditCardType.AMERICAN_EXPRESS),
                true
        )
        viewModel.onCvvChanged.invoke("1234")

        AddEditPaymentViewStates.CVV isEqualTo currentState.viewState
        "1234" isEqualTo currentState.cvv
        currentState.cvvError.isNull()
    }

    @Test
    fun `given correct cvv entered when user enters info on CVV textfiled then show no error state`() {
        setupCardTypeAndPurposeTypeLists()

        setupViewModel()

        viewModel.cardTypeIndex.value = 0
        viewModel.onCreditCardTypesLoaded(cardTypesLookup, listOf(CreditCardType.VISA), true)
        viewModel.onCvvChanged.invoke("123")

        AddEditPaymentViewStates.CVV isEqualTo currentState.viewState
        "123" isEqualTo currentState.cvv
        currentState.cvvError.isNull()
    }

    @Test
    fun `given an invalid card number length when user entered info then show error state`() {
        setupCardTypeAndPurposeTypeLists()

        setupViewModel()

        runTest {
            viewModel.onCreditCardTypesLoaded(
                    cardTypesLookup,
                    listOf(
                            CreditCardType.VISA,
                            CreditCardType.AMERICAN_EXPRESS
                    ),
                    true
            )
            viewModel.onCreditCardNumberChanged.invoke("234343")
            delay(AddEditPaymentInfoNestedViewModel.CARD_VALIDATION_DELAY_MILLIS)

            AddEditPaymentViewStates.CARD_NUMBER isEqualTo currentState.viewState
            "2343 43" isEqualTo currentState.creditCardNumber
            R.string.VALID_CARD_NUMBER_ERROR isEqualTo currentState.creditCardNumberError
        }
    }

    @Test
    fun `given a valid card amex number length when user entered value then show valid state`() {
        setupCardTypeAndPurposeTypeLists()

        setupViewModel()

        runTest {
            viewModel.onCreditCardTypesLoaded(
                    cardTypesLookup,
                    listOf(
                            CreditCardType.VISA,
                            CreditCardType.AMERICAN_EXPRESS
                    ),
                    true
            )
            viewModel.onCreditCardNumberChanged.invoke("378282246310005")
            delay(AddEditPaymentInfoNestedViewModel.CARD_VALIDATION_DELAY_MILLIS)

            AddEditPaymentViewStates.CARD_NUMBER isEqualTo currentState.viewState
            "3782 822463 10005" isEqualTo currentState.creditCardNumber
            currentState.creditCardNumberError.isNull()
        }
    }

    @Test
    fun `given valid card number length when user entered value then show valid state`() {
        setupCardTypeAndPurposeTypeLists()

        setupViewModel()

        runTest {
            viewModel.onCreditCardTypesLoaded(
                    cardTypesLookup,
                    listOf(
                            CreditCardType.VISA,
                            CreditCardType.AMERICAN_EXPRESS
                    ),
                    true
            )
            viewModel.onCreditCardNumberChanged.invoke("4111111111111111")
            delay(AddEditPaymentInfoNestedViewModel.CARD_VALIDATION_DELAY_MILLIS)

            AddEditPaymentViewStates.CARD_NUMBER isEqualTo currentState.viewState
            "4111 1111 1111 1111" isEqualTo currentState.creditCardNumber
            currentState.creditCardNumberError.isNull()
        }
    }

    @Test
    fun `given the user is editing their payment methods, when they change the cc#, then state updates to reflect validation`() {
        setupCardTypeAndPurposeTypeLists()

        setupViewModel()

        runTest {
            viewModel.onCreditCardTypesLoaded(
                    cardTypesLookup,
                    listOf(
                            CreditCardType.VISA,
                            CreditCardType.AMERICAN_EXPRESS
                    ),
                    true
            )
            viewModel.onCreditCardNumberChanged.invoke("4111111111111111")
            currentState.cardValidationInProgress.isTrue()

            delay(AddEditPaymentInfoNestedViewModel.CARD_VALIDATION_DELAY_MILLIS)
            currentState.cardValidationInProgress.isFalse()
        }
    }

    @Test
    fun `given the user is editing their payment method, when they enter an unrecognized prefix, then no card type is detected`() {
        setupCardTypeAndPurposeTypeLists()
        setupViewModel()

        runTest {
            viewModel.onCreditCardTypesLoaded(
                    cardTypesLookup,
                    listOf(
                            CreditCardType.VISA,
                            CreditCardType.AMERICAN_EXPRESS
                    ),
                    false
            )

            // expect no card type with a number NOT prefixed with 3, 4, 5, or 6
            viewModel.onCreditCardNumberChanged.invoke("1111")
            delay(AddEditPaymentInfoNestedViewModel.CARD_VALIDATION_DELAY_MILLIS)
            -1 isEqualTo viewModel.cardTypeIndex.value
        }
    }

    @Test
    fun `given the user is editing their payment method, when they enter a VISA prefix, then VISA card type is detected`() {
        setupCardTypeAndPurposeTypeLists()
        setupViewModel()

        runTest {
            viewModel.onCreditCardTypesLoaded(
                    cardTypesLookup,
                    listOf(
                            CreditCardType.VISA,
                            CreditCardType.AMERICAN_EXPRESS
                    ),
                    false
            )

            // expect VISA with a number prefixed with 4
            viewModel.onCreditCardNumberChanged.invoke("4111")
            delay(AddEditPaymentInfoNestedViewModel.CARD_VALIDATION_DELAY_MILLIS)
            0 isEqualTo viewModel.cardTypeIndex.value
        }
    }

    @Test
    fun `given the user is editing their payment method, when they enter a AMEX prefix, then AMEX card type is detected`() {
        setupCardTypeAndPurposeTypeLists()
        setupViewModel()

        runTest {
            viewModel.onCreditCardTypesLoaded(
                    cardTypesLookup,
                    listOf(
                            CreditCardType.VISA,
                            CreditCardType.AMERICAN_EXPRESS
                    ),
                    false
            )

            // expect AMEX with a number prefixed with 3
            viewModel.onCreditCardNumberChanged.invoke("3411")
            delay(AddEditPaymentInfoNestedViewModel.CARD_VALIDATION_DELAY_MILLIS)
            1 isEqualTo viewModel.cardTypeIndex.value
        }
    }

    @Test
    fun `given the user is editing their payment method, when they enter a MASTERCARD prefix, then MASTERCARD card type is detected`() {
        setupCardTypeAndPurposeTypeLists()
        setupViewModel()

        runTest {
            viewModel.onCreditCardTypesLoaded(
                    cardTypesLookup,
                    listOf(
                            CreditCardType.VISA,
                            CreditCardType.AMERICAN_EXPRESS
                    ),
                    false
            )

            // expect MASTERCARD with a number prefixed with 5
            viewModel.onCreditCardNumberChanged.invoke("5111")
            delay(AddEditPaymentInfoNestedViewModel.CARD_VALIDATION_DELAY_MILLIS)
            2 isEqualTo viewModel.cardTypeIndex.value
        }
    }

    @Test
    fun `given the user is editing their payment method, when they enter a DISCOVER prefix, then DISCOVER card type is detected`() {
        setupCardTypeAndPurposeTypeLists()
        setupViewModel()

        runTest {
            viewModel.onCreditCardTypesLoaded(
                    cardTypesLookup,
                    listOf(
                            CreditCardType.VISA,
                            CreditCardType.AMERICAN_EXPRESS
                    ),
                    false
            )

            // expect DISCOVER with a number prefixed with 6
            viewModel.onCreditCardNumberChanged.invoke("6011")
            delay(AddEditPaymentInfoNestedViewModel.CARD_VALIDATION_DELAY_MILLIS)
            3 isEqualTo viewModel.cardTypeIndex.value
        }
    }

    @Test
    fun `given the user is editing their payment method, when they enter a DINERS CLUB prefix, then DINERS CLUB card type is detected`() {
        setupCardTypeAndPurposeTypeLists()
        setupViewModel()

        runTest {
            viewModel.onCreditCardTypesLoaded(
                    cardTypesLookup,
                    listOf(
                            CreditCardType.VISA,
                            CreditCardType.AMERICAN_EXPRESS
                    ),
                    false
            )

            // expect DINER'S CLUB with a number prefixed with 36
            viewModel.onCreditCardNumberChanged.invoke("3600")
            delay(AddEditPaymentInfoNestedViewModel.CARD_VALIDATION_DELAY_MILLIS)
            5 isEqualTo viewModel.cardTypeIndex.value
        }
    }

    @Test
    fun `given the user is editing their payment method, when they enter a UNION PAY prefix, then UNION PAY card type is detected`() {
        setupCardTypeAndPurposeTypeLists()
        setupViewModel()

        runTest {
            viewModel.onCreditCardTypesLoaded(
                    cardTypesLookup,
                    listOf(
                            CreditCardType.VISA,
                            CreditCardType.AMERICAN_EXPRESS
                    ),
                    false
            )

            // expect UNION PAY with a number prefixed with 62
            viewModel.onCreditCardNumberChanged.invoke("6200")
            delay(AddEditPaymentInfoNestedViewModel.CARD_VALIDATION_DELAY_MILLIS)
            4 isEqualTo viewModel.cardTypeIndex.value
        }
    }

    @Test
    fun `given the user is editing their payment method, when they enter a card number and type is detected, then type can still be changed manually`() {
        setupCardTypeAndPurposeTypeLists()
        setupViewModel()

        runTest {
            viewModel.onCreditCardTypesLoaded(
                    cardTypesLookup,
                    listOf(
                            CreditCardType.VISA,
                            CreditCardType.AMERICAN_EXPRESS
                    ),
                    false
            )

            // expect UNION PAY with a number prefixed with 62
            viewModel.onCreditCardNumberChanged.invoke("6200")
            delay(AddEditPaymentInfoNestedViewModel.CARD_VALIDATION_DELAY_MILLIS)
            4 isEqualTo viewModel.cardTypeIndex.value

            // expect to still be able to manually change the card type
            viewModel.cardTypeIndex.value = 1
            1 isEqualTo viewModel.cardTypeIndex.value
        }
    }

    @Test
    fun `given an expiration date when the user enters it then show correct formatting and validation`() {
        setupCardTypeAndPurposeTypeLists()
        setupViewModel()

        // exp date formatting + validation
        viewModel.onExpirationDateChanged.invoke("043")
        currentState.expirationDateError isEqualTo R.string.EXPIRATION_DATE_ERROR
        "04/3" isEqualTo currentState.expirationDate

        viewModel.onExpirationDateChanged.invoke("1425")
        currentState.expirationDateError isEqualTo R.string.EXPIRATION_DATE_ERROR
        "14/25" isEqualTo currentState.expirationDate

        viewModel.onExpirationDateChanged.invoke("1219")
        currentState.expirationDateError isEqualTo R.string.EXPIRATION_DATE_ERROR
        "12/19" isEqualTo currentState.expirationDate

        viewModel.onExpirationDateChanged.invoke("0831")
        currentState.expirationDateError.isNull()
        "08/31" isEqualTo currentState.expirationDate
    }

    @Test
    fun `given on card nickname entered when user inputs then show correct view state`() {
        setupViewModel()

        viewModel.onCardNicknameChanged.invoke("Sugar Momma")
        currentState.cardNickname isEqualTo "Sugar Momma"
        AddEditPaymentViewStates.CARD_NICKNAME isEqualTo currentState.viewState
    }

    //
    @Test
    fun `given card is scaned when user taps scan card then verify card scan results`() {
        setupCardTypeAndPurposeTypeLists()

        setupViewModel()

        viewModel.onCreditCardTypesLoaded(
                cardTypesLookup,
                listOf(
                        CreditCardType.VISA,
                        CreditCardType.AMERICAN_EXPRESS
                ),
                false
        )

        // this should never happen because the scan VM verifies the card number is a valid one
        // until one is read and validated no results are sent
        viewModel.populateScanResults(
                CreditCard(cardNumber = "234343", expirationDate = null, type = null)
        )

        // card type and expiration dates states should be untouched
        viewModel.cardTypeIndex.value isEqualTo -1
        currentState.cardTypeError.isNull()
        currentState.expirationDate.isNull()
        currentState.creditCardNumber isEqualTo "2343 43"
        currentState.creditCardNumberError isEqualTo R.string.VALID_CARD_NUMBER_ERROR

        // correct visa card number detected no expiration date detected
        viewModel.populateScanResults(
                CreditCard(cardNumber = "4111111111111111", expirationDate = null, type = "V")
        )

        // expiration dates states should be untouched
        viewModel.cardTypeIndex.value isEqualTo 0 // based on cardTypesLookup list
        currentState.cardTypeError.isNull()
        currentState.expirationDate.isNull()
        currentState.creditCardNumber isEqualTo "4111 1111 1111 1111"
        currentState.creditCardNumberError.isNull()

        // correct american express card number and expiration date detected
        viewModel.populateScanResults(
                CreditCard(cardNumber = "341111111111111", expirationDate = "05/27", type = "A")
        )

        viewModel.cardTypeIndex.value isEqualTo 1 // based on cardTypesLookup list
        currentState.cardTypeError.isNull()
        currentState.expirationDate isEqualTo "05/27"
        currentState.creditCardNumber isEqualTo "3411 111111 11111"
        currentState.creditCardNumberError.isNull()
    }

    @Test
    fun `given onPrimaryCard is invoke when done by user interactions then verify state changes for onPrimaryCardChanged`() {
        setupViewModel()

        currentState.isPreferred.isFalse()
        currentState.viewState isEqualTo AddEditPaymentViewStates.NONE

        // primary card toggle is selected
        viewModel.onPrimaryCardChanged()

        currentState.isPreferred.isTrue()
        currentState.viewState isEqualTo AddEditPaymentViewStates.PRIMARY_CARD

        // primary card toggle is selected state should be false
        viewModel.onPrimaryCardChanged()

        currentState.isPreferred.isFalse()
        currentState.viewState isEqualTo AddEditPaymentViewStates.PRIMARY_CARD
    }

    @Test
    fun `given onCardTypeSelectionChanged is invoke when done by user interactions then verify state changes for onCardTypeSelectionChanged`() {
        setupCardTypeAndPurposeTypeLists()

        setupViewModel()

        viewModel.onCreditCardTypesLoaded(
                cardTypesLookup,
                listOf(
                        CreditCardType.VISA,
                        CreditCardType.AMERICAN_EXPRESS
                ),
                false
        )

        // user selects type of drop down
        viewModel.onCardTypeSelectionChanged(0)

        currentState.cvvError.isNull()
        currentState.viewState isEqualTo AddEditPaymentViewStates.CARD_TYPES

        // no type is selected while user clicks done
        viewModel.onCardTypeSelectionChanged(AddEditPaymentInfoNestedViewModel.INITIAL_INDEX)

        currentState.cvvError.isNull()
        currentState.viewState isEqualTo AddEditPaymentViewStates.CARD_TYPES
    }

    @Test
    fun `given updateScanCardVisibility is invoke when done by user interactions (goes to add or edit screen) then verify state changes for updateScanCardVisibility`() {
        setupViewModel()

        // if isEditMode is false
        viewModel.updateScanCardVisibility()

        currentState.showScanCardButton.isTrue()
        currentState.viewState isEqualTo AddEditPaymentViewStates.SCAN_CARD_VISIBILITY

        // if isEditMode is true
        val userPaymentMethodModel = defaultData<UserPaymentMethodModel>()
        viewModel.setupEditCardData(userPaymentMethodModel)
        viewModel.updateScanCardVisibility()

        currentState.showScanCardButton.isFalse()
        currentState.viewState isEqualTo AddEditPaymentViewStates.SCAN_CARD_VISIBILITY
    }

    @Suppress("LongMethod")
    @Test
    fun `given user is on edit screen when users taps to edit card then verify state changes for setupEditCardData`() {
        setupCardTypeAndPurposeTypeLists()
        every { dateResolver.getDateFormatter(any<Int>()) } returns SimpleDateFormat("MM/yy")

        setupViewModel()
        viewModel.onCreditCardTypesLoaded(
                cardTypesLookup,
                listOf(
                        CreditCardType.VISA,
                        CreditCardType.AMERICAN_EXPRESS,
                        CreditCardType.MASTERCARD
                ),
                false
        )
        viewModel.onCardPurposeLoaded(purposeLookup)

        // scenario 1 card is not a preferred payment, visa, with no purpose code
        val userPaymentMethodModel = defaultData<UserPaymentMethodModel>().copy(
                last4DigitCardNumber = "1234",
                issuerType = "V",
                expMonth = 12,
                expYear = 26,
                isPreferred = false
        )
        viewModel.setupEditCardData(userPaymentMethodModel)

        currentState.creditCardNumber isEqualTo "•••• •••• •••• 1234"
        currentState.expirationDate isEqualTo "12/26"
        currentState.cardNickname isEqualTo null
        currentState.isPreferred.isFalse()
        currentState.isEditMode.isTrue()
        currentState.viewState isEqualTo AddEditPaymentViewStates.SETUP_EDIT_CARD_DATA
        currentState.showScanCardButton.isFalse()
        viewModel.cardTypeIndex.value isEqualTo 0 // visa position based on cardTypesLoaded
        viewModel.cardPurposeIndex.value isEqualTo -1 // no purpose code added

        // scenario 2
        val userPaymentMethodModel2 = defaultData<UserPaymentMethodModel>().copy(
                last4DigitCardNumber = "1234",
                issuerType = "A",
                expMonth = 5,
                expYear = 27,
                isPreferred = false,
                purposeCode = "P"
        )
        viewModel.setupEditCardData(userPaymentMethodModel2)

        currentState.creditCardNumber isEqualTo "•••• •••••• •1234"
        currentState.expirationDate isEqualTo "05/27"
        currentState.cardNickname isEqualTo null
        currentState.isPreferred.isFalse()
        currentState.isEditMode.isTrue()
        currentState.viewState isEqualTo AddEditPaymentViewStates.SETUP_EDIT_CARD_DATA
        currentState.showScanCardButton.isFalse()
        viewModel.cardTypeIndex.value isEqualTo 1 // amex position based on cardTypesLoaded
        viewModel.cardPurposeIndex.value isEqualTo 1 // Personal position based on purposeLookup

        // scenario 3
        val userPaymentMethodModel3 = defaultData<UserPaymentMethodModel>().copy(
                last4DigitCardNumber = "1234",
                issuerType = "M",
                expMonth = 7,
                expYear = 28,
                isPreferred = true,
                purposeCode = "B",
                cardNickName = "el maestro"
        )
        viewModel.setupEditCardData(userPaymentMethodModel3)

        currentState.creditCardNumber isEqualTo "•••• •••• •••• 1234"
        currentState.expirationDate isEqualTo "07/28"
        currentState.cardNickname isEqualTo "el maestro"
        currentState.isPreferred.isTrue()
        currentState.isEditMode.isTrue()
        currentState.viewState isEqualTo AddEditPaymentViewStates.SETUP_EDIT_CARD_DATA
        currentState.showScanCardButton.isFalse()
        viewModel.cardTypeIndex.value isEqualTo 2 // mastercard position based on cardTypesLoaded
        viewModel.cardPurposeIndex.value isEqualTo 0 // Business position based on purposeLookup
    }

    @Test
    fun `given validateCreditCardNumber is invoke when done by user interactions (enters card number) then verify state changes for validateCreditCardNumber`() {
        setupCardTypeAndPurposeTypeLists()

        setupViewModel()
        viewModel.onCreditCardTypesLoaded(
                cardTypesLookup,
                listOf(
                        CreditCardType.VISA,
                        CreditCardType.AMERICAN_EXPRESS,
                        CreditCardType.MASTERCARD
                ),
                false
        )

        // incorrect length
        viewModel.validateCreditCardNumber("1111332")

        currentState.creditCardNumberError isEqualTo R.string.VALID_CARD_NUMBER_ERROR
        currentState.creditCardNumber isEqualTo "1111 332"
        currentState.viewState isEqualTo AddEditPaymentViewStates.CARD_NUMBER

        // correct cc length
        viewModel.cardTypeIndex.value = 0 // visa
        viewModel.validateCreditCardNumber("1111111111111111")
        currentState.creditCardNumberError.isNull()
        currentState.creditCardNumber isEqualTo "1111 1111 1111 1111" // cc format
        currentState.viewState isEqualTo AddEditPaymentViewStates.CARD_NUMBER

        // correct amex length
        viewModel.cardTypeIndex.value = 1 // amex
        viewModel.validateCreditCardNumber("111111111111111")
        currentState.creditCardNumberError.isNull()
        currentState.creditCardNumber isEqualTo "1111 111111 11111" // amex format
        currentState.viewState isEqualTo AddEditPaymentViewStates.CARD_NUMBER

    }

    @Test
    fun `given isFakeEditScenario is invoke when done by user interactions then verify state changes for isFakeEditScenario`() {
        setupCardTypeAndPurposeTypeLists()
        setupViewModel()

        runTest {
            viewModel.onCreditCardTypesLoaded(
                    cardTypesLookup,
                    listOf(
                            CreditCardType.VISA,
                            CreditCardType.AMERICAN_EXPRESS
                    ),
                    false
            )

            // should be false on init
            viewModel.isFakeEditScenario().isFalse()

            // setup edit screen on init state
            val userPaymentMethodModel = defaultData<UserPaymentMethodModel>().copy(
                    last4DigitCardNumber = "1234",
                    issuerType = "V",
                    expMonth = 12,
                    expYear = 26,
                    isPreferred = false
            )
            viewModel.setupEditCardData(userPaymentMethodModel)

            viewModel.isFakeEditScenario().isFalse()

            // change card number after on edit screen with a valid card
            viewModel.onCreditCardNumberChanged.invoke("4111111111111111")
            delay(AddEditPaymentInfoNestedViewModel.CARD_VALIDATION_DELAY_MILLIS)
            viewModel.isFakeEditScenario().isTrue()

            // change card number with a incorrect number
            viewModel.onCreditCardNumberChanged.invoke("411111")
            delay(AddEditPaymentInfoNestedViewModel.CARD_VALIDATION_DELAY_MILLIS)
            viewModel.isFakeEditScenario().isFalse()
        }
    }

    @Test
    fun `given shouldFakeEdit is invoke when done by user interactions then verify state changes for shouldFakeEdit`() {
        setupCardTypeAndPurposeTypeLists()
        setupViewModel()

        runTest {
            viewModel.onCreditCardTypesLoaded(
                    cardTypesLookup,
                    listOf(
                            CreditCardType.VISA,
                            CreditCardType.AMERICAN_EXPRESS
                    ),
                    false
            )

            // should be false on init
            viewModel.shouldFakeEdit().isFalse()

            // setup edit screen on init state
            val userPaymentMethodModel = defaultData<UserPaymentMethodModel>().copy(
                    last4DigitCardNumber = "1234",
                    issuerType = "V",
                    expMonth = 12,
                    expYear = 26,
                    isPreferred = false
            )
            viewModel.setupEditCardData(userPaymentMethodModel)

            viewModel.shouldFakeEdit().isFalse()

            // change card number after on edit screen with a valid card
            viewModel.onCreditCardNumberChanged.invoke("4111111111111111")
            delay(AddEditPaymentInfoNestedViewModel.CARD_VALIDATION_DELAY_MILLIS)

            // here isFakeEditScenario() is true but a partial failure had not occurred yet
            viewModel.shouldFakeEdit().isTrue()

            // a partial failure had already occurred
            viewModel.didFakeEditPartiallyFail = true
            viewModel.shouldFakeEdit().isFalse()
        }
    }

    @Test
    fun `given onCreditCardTypesLoaded is invoke when screen init then verify state changes for onCreditCardTypesLoaded`() {
        setupCardTypeAndPurposeTypeLists()

        setupViewModel()
        viewModel.onCreditCardTypesLoaded(
                cardTypesLookup,
                listOf(
                        CreditCardType.VISA,
                        CreditCardType.AMERICAN_EXPRESS,
                        CreditCardType.MASTERCARD
                ),
                false
        )

        currentState.cardTypeOptions.size isEqualTo 6 // full list not filtered by accepted CCs
        currentState.viewState isEqualTo AddEditPaymentViewStates.CARD_TYPES

        viewModel.onCreditCardTypesLoaded(
                cardTypesLookup,
                listOf(
                        CreditCardType.VISA,
                        CreditCardType.AMERICAN_EXPRESS,
                        CreditCardType.MASTERCARD
                ),
                true
        )

        currentState.cardTypeOptions.size isEqualTo 3 // full list not filtered by accepted CCs
        currentState.viewState isEqualTo AddEditPaymentViewStates.CARD_TYPES

        viewModel.cardTypeIndex.value = 0 // user selected a card type
        viewModel.onCreditCardTypesLoaded(
                cardTypesLookup,
                listOf(
                        CreditCardType.VISA,
                        CreditCardType.AMERICAN_EXPRESS,
                        CreditCardType.MASTERCARD
                ),
                true
        )

        currentState.cardTypeOptions.size isEqualTo 3 // full list not filtered by accepted CCs
        currentState.cardTypeError.isNull()
        currentState.viewState isEqualTo AddEditPaymentViewStates.CARD_TYPES

        viewModel.cardTypeIndex.value = -1 // user selected a card type this should never happen
        viewModel.onCreditCardTypesLoaded(
                cardTypesLookup,
                listOf(
                        CreditCardType.VISA,
                        CreditCardType.AMERICAN_EXPRESS,
                        CreditCardType.MASTERCARD
                ),
                true
        )

        currentState.cardTypeOptions.size isEqualTo 3 // full list not filtered by accepted CCs
        currentState.cardTypeError isEqualTo R.string.SELECT_A_CARD_ERROR
        currentState.viewState isEqualTo AddEditPaymentViewStates.CARD_TYPES
    }

    @Test
    fun `given onCardPurposeLoaded is invoke when screen init then verify state changes for onCardPurposeLoaded`() {
        setupCardTypeAndPurposeTypeLists()

        setupViewModel()
        viewModel.onCardPurposeLoaded(purposeLookup)

        currentState.cardPurposeOptions.size isEqualTo 3 // same size as dataItems in purposeLookup
        currentState.viewState isEqualTo AddEditPaymentViewStates.CARD_PURPOSE

        viewModel.cardPurposeIndex.value = 0 // user selects card purpose type
        viewModel.onCardPurposeLoaded(purposeLookup)

        currentState.cardTypeError.isNull()
        currentState.cardPurposeOptions.size isEqualTo 3 // same size as dataItems in purposeLookup
        currentState.viewState isEqualTo AddEditPaymentViewStates.CARD_PURPOSE

        viewModel.cardPurposeIndex.value = -1 // this should never happen
        viewModel.onCardPurposeLoaded(purposeLookup)

        currentState.cardPurposeError isEqualTo R.string.SELECT_A_CARD_PURPOSE_ERROR
        currentState.cardPurposeOptions.size isEqualTo 3 // same size as dataItems in purposeLookup
        currentState.viewState isEqualTo AddEditPaymentViewStates.CARD_PURPOSE
    }

    @Test
    fun `given onCardPurposeSelectionChanged is invoke when done by user interactions then verify state changes for onCardPurposeSelectionChanged`() {
        setupCardTypeAndPurposeTypeLists()
        setupViewModel()

        viewModel.onCardPurposeLoaded(purposeLookup) // load card purposes
        viewModel.onCardPurposeSelectionChanged(-1) // should not happen

        currentState.cardPurposeError isEqualTo R.string.SELECT_A_CARD_PURPOSE_ERROR
        currentState.viewState isEqualTo AddEditPaymentViewStates.CARD_PURPOSE

        viewModel.onCardPurposeSelectionChanged(0)

        currentState.cardPurposeError.isNull()
        currentState.viewState isEqualTo AddEditPaymentViewStates.CARD_PURPOSE
    }

    @Test
    fun `given getCurrentCardTypeCode is invoked when done by user interactions then verify card type based on cardTypesLookup list`() {
        setupCardTypeAndPurposeTypeLists()
        setupViewModel()
        viewModel.onCreditCardTypesLoaded(
                cardTypesLookup,
                listOf(
                        CreditCardType.VISA,
                        CreditCardType.AMERICAN_EXPRESS,
                        CreditCardType.MASTERCARD
                ),
                false
        )

        // no card type selected
        viewModel.getCurrentCardTypeCode().isNull()

        viewModel.cardTypeIndex.value = 0
        viewModel.getCurrentCardTypeCode() isEqualTo "V"

        viewModel.cardTypeIndex.value = 1
        viewModel.getCurrentCardTypeCode() isEqualTo "A"

        viewModel.cardTypeIndex.value = 2
        viewModel.getCurrentCardTypeCode() isEqualTo "M"

        viewModel.cardTypeIndex.value = 3
        viewModel.getCurrentCardTypeCode() isEqualTo "R"
    }

    @Test
    fun `given getCurrentCardPurposeCode is invoked when done by user interactions then verify purpose code based on purposeLookup list`() {
        setupCardTypeAndPurposeTypeLists()
        setupViewModel()
        viewModel.onCardPurposeLoaded(purposeLookup)

        // no purpose type selected
        viewModel.getCurrentCardPurposeCode().isNull()

        viewModel.cardPurposeIndex.value = 0
        viewModel.getCurrentCardPurposeCode() isEqualTo "B"

        viewModel.cardPurposeIndex.value = 1
        viewModel.getCurrentCardPurposeCode() isEqualTo "P"

        viewModel.cardPurposeIndex.value = 2
        viewModel.getCurrentCardPurposeCode() isEqualTo "O"
    }

    @Test
    fun `given areInputsValid is invoked when done by user interactions then verify the correct boolean values`() {
        setupCardTypeAndPurposeTypeLists()

        setupViewModel()

        runTest {
            viewModel.onCreditCardTypesLoaded(
                    cardTypesLookup,
                    listOf(
                            CreditCardType.VISA,
                            CreditCardType.AMERICAN_EXPRESS,
                            CreditCardType.MASTERCARD
                    ),
                    false
            )

            // enter wrong cc number
            viewModel.onCreditCardNumberChanged.invoke("41111111")
            viewModel.onExpirationDateChanged.invoke("0527")
            delay(AddEditPaymentInfoNestedViewModel.CARD_VALIDATION_DELAY_MILLIS)

            viewModel.areInputsValid().isFalse()

            // enter correct cc number but wrong expiration date
            viewModel.onCreditCardNumberChanged.invoke("4111111111111111")
            viewModel.onExpirationDateChanged.invoke("0524")
            delay(AddEditPaymentInfoNestedViewModel.CARD_VALIDATION_DELAY_MILLIS)

            viewModel.areInputsValid().isFalse()

            // enter correct cc number and expiration date
            viewModel.onCreditCardNumberChanged.invoke("4111111111111111")
            viewModel.onExpirationDateChanged.invoke("0527")
            delay(AddEditPaymentInfoNestedViewModel.CARD_VALIDATION_DELAY_MILLIS)

            viewModel.areInputsValid().isTrue()
        }
    }

    @Test
    fun `given addPaymentMethodLoadingstate is invoke when screen is init then verify addPaymentMethodLoadingState is returning the mock data`() {
        val testPaymentMethodId = DeviceUtils.getUniqueIdentifier()
        coEvery {
            paymentMethodsRepository.addPaymentMethod(any(), any(), any(), any())
        } returns flowOf(
                LoadingState.Success(
                        PaymentMethodsModel(
                                id = "customerId",
                                paymentMethods = listOf(
                                        FakeModels.userPaymentMethodModel(
                                                id = testPaymentMethodId,
                                                last4DigitCardNumber = "1234"
                                        )
                                )
                        )
                )
        )

        setupMemberInfo()
        setupPaymentMethods()
        setupViewModel()

        runTest {
            val test = viewModel.addPaymentMethodLoadingstate(
                    zipCode = "",
                    accertifyId = "",
                    inAuthId = ""
            )

            test.value()?.paymentMethods.isNotNull()
            test.value()?.paymentMethods?.firstOrNull()?.id isEqualTo testPaymentMethodId
            test.value()?.id isEqualTo "customerId"
        }
    }

    private fun setupCardTypeAndPurposeTypeLists() {
        every { cardTypeModelState.observe(any(), any()) } returns flowOf(
                LoadingState.Success(
                        cardTypesLookup
                )
        )
        coEvery { lookupsRepository.creditCardTypes } returns cardTypeModelState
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
}
