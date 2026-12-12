package com.marriott.mrt.v10.features.common.payments

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.asFlow
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.extensions.getOrFalse
import com.marriott.mrt.core.extensions.removeWhitespace
import com.marriott.mrt.core.logging.TLogger
import com.marriott.mrt.core.network.v3.services.consumers.common.models.payment_methods.MemberInformation
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.core.vm.MarriottNestedViewModel
import com.marriott.mrt.core.vm.NestedVMProvider
import com.marriott.mrt.v10.core.persistence.models.lookup.DataItem
import com.marriott.mrt.v10.core.persistence.models.lookup.LookupModel
import com.marriott.mrt.v10.core.persistence.models.payment.PaymentMethodsModel
import com.marriott.mrt.v10.core.persistence.models.user.UserPaymentMethodModel
import com.marriott.mrt.v10.core.persistence.models.user.formattedExpiryDate
import com.marriott.mrt.v10.core.repositories.lookups.LookupsRepository
import com.marriott.mrt.v10.core.repositories.lookups.observeLookup
import com.marriott.mrt.v10.core.repositories.paymentmethods.ModifiedPaymentMethod
import com.marriott.mrt.v10.core.repositories.paymentmethods.PaymentMethodsRepository
import com.marriott.mrt.v10.core.repositories.paymentmethods.UnsavedPaymentMethod
import com.marriott.mrt.v10.core.repositories.paymentmethods.observePaymentMethods
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.repositories.user.observeUser
import com.marriott.mrt.v10.core.util.LocaleUtils
import com.marriott.mrt.v10.core.util.ValidationUtils
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.core.util.filterSuccessfulValues
import com.marriott.mrt.v10.core.util.filterTerminalValues
import com.marriott.mrt.v10.core.util.payments.CreditCard
import com.marriott.mrt.v10.core.util.payments.CreditCardType
import com.marriott.mrt.v10.core.util.payments.PaymentCardUtils
import com.marriott.mrt.v10.features.booking.adapter_model.CardActionTileActions
import com.marriott.mrt.v10.features.booking.adapter_model.CardActionTileItem
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * Add edit payment info nested view model is a shared vm used in both booking
 * and loyal add/edit card screens. The logic on the VM that is used on both
 * screens are:
 *
 * card validation [validateCreditCardNumber],
 * edit mode [setupEditCardData]
 * card purpose [onCardPurposeLoaded]
 * card type [onCreditCardTypesLoaded],
 * add and edit payment API calls [editPaymentMethodLoadingState] [addPaymentMethodLoadingstate],
 * card scanner logic [populateScanResults],
 * text watchers [onCvvChanged], [onExpirationDateChanged], [onCardNicknameChanged]
 */
class AddEditPaymentInfoNestedViewModel(
        private val authManager: AuthManager,
        private val lookupsRepository: LookupsRepository,
        private val paymentMethodsRepository: PaymentMethodsRepository,
        private val userRepository: UserRepository,
        private val dateResolver: MRTDateResolver,
        private val actions: AddEditPaymentActions,
        private val cardTileActions: CardActionTileActions
) : MarriottNestedViewModel<AddEditPaymentState>(actions) {
    companion object {
        const val TAG = "AddEditPaymentInfoNestedViewModel"
        const val INITIAL_INDEX = -1
        const val MAX_PAYMENT_METHODS_ALLOWED_ON_PROFILE = 10
        const val LAST_FOUR_DIGITS = 4
        const val CARD_VALIDATION_DELAY_MILLIS: Long = 500
    }

    override fun buildInitialState(): AddEditPaymentState = AddEditPaymentState()

    val scanCardItem = getScanCardItem(cardTileActions)

    val isUserSignedIn: Boolean = authManager.customerIdOrEmpty.isNotEmpty()
    val customerPaymentMethodsFlow: Flow<LoadingState<PaymentMethodsModel>> =
            paymentMethodsRepository.customerPaymentMethods.observePaymentMethods().filterTerminalValues()

    // must be public for two-way databinding - initialize with no selection
    val cardTypeIndex = MutableLiveData<Int>().apply { value = INITIAL_INDEX }
    val cardPurposeIndex = MutableLiveData<Int>().apply { value = INITIAL_INDEX }

    // used to check if card type / purposes have already been loaded
    var paymentMethodId: String? = null
    var revisionToken: String? = null

    // used to compare model cc last four digit with current one for fake edit
    private var creditCardLast4Digit: String? = null
    var didFakeEditPartiallyFail: Boolean = false

    // used to look up the selected card type code when formatting / validating credit card #
    // and to lookup the correct index when pre-filling the dropdowns
    private var cardValidationJob: Job? = null
    private var cardTypeCodes: List<String> = emptyList()
    private var cardPurposeCodes: List<String> = emptyList()

    // observer used by the parent VM to call update state
    // initial state can be ignore since should be identical as Parent VMs
    val viewStateflow = viewState.asFlow().distinctUntilChanged()

    val cardTypeCall: Deferred<LoadingState<LookupModel>> = scope.async { getCardTypes() }
    val cardPurposeCall: Deferred<LoadingState<LookupModel>> = scope.async { getCardPurposes() }

    init {
        scope.launch {
            cardTypeIndex.asFlow().distinctUntilChanged()
                    .drop(1) // exclude initial state to prevent initializing with error
                    .collect { onCardTypeSelectionChanged(it) }
        }

        scope.launch {
            cardPurposeIndex.asFlow().distinctUntilChanged()
                    .drop(1) // exclude initial state to prevent initializing with error
                    .collect { onCardPurposeSelectionChanged(it) }
        }
    }

    /**
     * Checks if the newly entered CVV / CVC meets the requirements.
     */
    val onCvvChanged = fun(cvv: String) {
        updateState {
            copy(
                    cvvError = if (PaymentCardUtils.isCompleteCvv(cvv, getCurrentCardTypeCode())) {
                        null
                    } else {
                        R.string.VALID_CVV_NUMBER_ERROR
                    },
                    cvv = cvv,
                    viewState = AddEditPaymentViewStates.CVV
            )
        }
    }

    /**
     * When the credit card number is changed, attempt to auto-select the card type before performing validation and formatting.
     */
    val onCreditCardNumberChanged = fun(cardNumber: String) {
        // if we have an active validation task, cancel & restart it
        if (cardValidationJob?.isActive == true) {
            cardValidationJob?.cancel()
        }

        cardValidationJob = scope.launch {
            // initiate card validation
            updateState {
                copy(
                        cardValidationInProgress = true,
                        creditCardNumber = PaymentCardUtils.formatCreditCardNumber(cardNumber, getCurrentCardTypeCode()),
                        viewState = AddEditPaymentViewStates.CARD_NUMBER
                )
            }

            delay(CARD_VALIDATION_DELAY_MILLIS)

            // attempt to auto-populate card type based on the entered number
            val matchingCardType = CreditCardType.getCreditCardTypeFromNumber(cardNumber)
            cardTypeIndex.value = cardTypeCodes.indexOf(matchingCardType.code)

            // validate & format the number
            validateCreditCardNumber(cardNumber)
        }
    }

    /**
     * Formats the expiration date and checks for an error.
     */
    val onExpirationDateChanged = fun(expDate: String) {
        val formattedExpDate = PaymentCardUtils.formatExpirationDate(expDate)
        updateState {
            copy(
                    expirationDateError = if (PaymentCardUtils.isValidExpirationDate(formattedExpDate)) {
                        null
                    } else {
                        R.string.EXPIRATION_DATE_ERROR
                    },
                    expirationDate = formattedExpDate,
                    viewState = AddEditPaymentViewStates.EXPIRATION_DATE
            )
        }
    }

    val onCardNicknameChanged = fun(nickname: String) { // move
        updateState {
            copy(
                    cardNickname = nickname,
                    viewState = AddEditPaymentViewStates.CARD_NICKNAME
            )
        }
    }

    /**
     * Populate scan results from the navigation saved state provided from the ScanPaymentCard screen
     *
     * @param card
     */
    fun populateScanResults(card: CreditCard) {
        cardTypeCodes.find { it == card.type.orEmpty() }?.let { code ->
            if (cardTypeCodes.indexOf(code) >= 0) {
                cardTypeIndex.value = cardTypeCodes.indexOf(code)
            }
        }
        validateCreditCardNumber(card.cardNumber.orEmpty())
        card.expirationDate?.let {
            onExpirationDateChanged.invoke(it)
        }
    }

    /**
     * Checks for errors on the selected card type [index].
     */
    fun onCardTypeSelectionChanged(index: Int) {
        currentState.cvv?.let { onCvvChanged.invoke(it) }
        updateState {
            copy(
                    cardTypeError = if (ValidationUtils.isDropdownSelectionValid(index, cardTypeCodes.size)) {
                        null
                    } else {
                        R.string.SELECT_A_CARD_ERROR
                    },
                    viewState = AddEditPaymentViewStates.CARD_TYPES
            )
        }
    }

    fun onPrimaryCardChanged() {
        updateState {
            copy(
                    isPreferred = !currentState.isPreferred,
                    viewState = AddEditPaymentViewStates.PRIMARY_CARD
            )
        }
    }

    /**
     * Only displays the scan card button if the screen is in Add mode.
     */
    fun updateScanCardVisibility() {
        updateState {
            copy(
                    showScanCardButton = !currentState.isEditMode,
                    viewState = AddEditPaymentViewStates.SCAN_CARD_VISIBILITY
            )
        }
    }

    /**
     * Setup edit card data for card payment screen when in edit
     * mode
     *
     * @param userPaymentMethodModel
     */
    fun setupEditCardData(userPaymentMethodModel: UserPaymentMethodModel) {
        revisionToken = userPaymentMethodModel.revisionToken
        creditCardLast4Digit = userPaymentMethodModel.last4DigitCardNumber

        // card type dropdown
        val typeIndex = cardTypeCodes.indexOf(userPaymentMethodModel.issuerType)
        if (typeIndex >= 0) {
            cardTypeIndex.value = typeIndex
        }

        // card purpose index
        val purposeIndex = cardPurposeCodes.indexOf(userPaymentMethodModel.purposeCode)
        if (purposeIndex >= 0) {
            cardPurposeIndex.value = purposeIndex
        }

        updateState {
            copy(
                    creditCardNumber = PaymentCardUtils.getMaskedCCNumber(
                            userPaymentMethodModel.last4DigitCardNumber,
                            userPaymentMethodModel.issuerType
                    ),
                    expirationDate = userPaymentMethodModel.formattedExpiryDate(
                            dateResolver.getDateFormatter(R.string.DATE_CARD_EXPIRY)
                    ),
                    isEditMode = true,
                    cardNickname = userPaymentMethodModel.cardNickName,
                    isPreferred = userPaymentMethodModel.isPreferred,
                    showScanCardButton = false,
                    viewState = AddEditPaymentViewStates.SETUP_EDIT_CARD_DATA
            )
        }

    }

    /**
     * Formats the credit card number based on card type and checks for an error based on required card number length.
     */
    fun validateCreditCardNumber(cardNumber: String) {
        val formattedCardNumber = PaymentCardUtils.formatCreditCardNumber(cardNumber, getCurrentCardTypeCode())
        val creditCardNumberError = if (PaymentCardUtils.isCompleteCreditCardNumber(
                        formattedCardNumber,
                        getCurrentCardTypeCode()
                )
        ) {
            null
        } else {
            R.string.VALID_CARD_NUMBER_ERROR
        }

        updateState {
            copy(
                    creditCardNumberError = creditCardNumberError,
                    cardValidationInProgress = false,
                    creditCardNumber = formattedCardNumber,
                    viewState = AddEditPaymentViewStates.CARD_NUMBER
            )
        }
    }

    /**
     * Determines whether or not this is a "fake-edit" scenario, regardless of previous errors.
     * This is only when the screen is in Edit mode and the card number changed.
     */
    fun isFakeEditScenario(): Boolean = currentState.isEditMode && didCardNumberChange()

    /**
     * Determines whether or not a "fake-edit" (delete existing + add new card) should occur.
     * This should only occur if the screen is in Edit mode, the card number changed,
     * AND there wasn't already a partial-failure on a previous fake-edit attempt.
     */
    fun shouldFakeEdit(): Boolean = isFakeEditScenario() && !didFakeEditPartiallyFail

    /**
     * If in Add mode, determines which payment card types are accepted at the selected property
     * and only provides those options to the user in the dropdown. In Edit mode, shows all
     * payment card types available.
     *
     * Stores the [cardTypeCodes] and sets the card type options for the dropdown in viewState.
     * Then, restores the selected [cardTypeIndex] if one is set.
     *
     * If [acceptedCardTypes] is null due to an error when fetching, will fallback to all
     * payment card types being displayed as "accepted" to allow user to continue in booking flow.
     *
     * NOTE: for Loyalty Page [acceptedCardTypes] and [filterByAccepted] will always be null and false.
     */
    fun onCreditCardTypesLoaded(
            model: LookupModel,
            acceptedCardTypes: List<CreditCardType>? = null,
            filterByAccepted: Boolean = false
    ) {
        val cardTypeLookups: List<DataItem> = if (filterByAccepted) {
            model.dataItemList.filter { dataItem ->
                acceptedCardTypes?.contains(CreditCardType.getCreditCardTypeFromCode(dataItem.code)).getOrFalse()
            }
        } else {
            model.dataItemList
        }

        cardTypeCodes = cardTypeLookups.map { it.code }

        updateState {
            copy(
                    cardTypeOptions = cardTypeLookups.mapNotNull { it.label },
                    viewState = AddEditPaymentViewStates.CARD_TYPES
            )
        }
        cardTypeIndex.value?.let {
            cardTypeIndex.value = it
            if (it >= 0) {
                onCardTypeSelectionChanged(it)
            }
        }
    }

    /**
     * Sets the card purpose options for the dropdown in viewState.
     * Then, restores the selected [cardPurposeIndex] if one is set.
     */
    fun onCardPurposeLoaded(model: LookupModel) {
        cardPurposeCodes = model.dataItemList.map { it.code }
        updateState {
            copy(
                    cardPurposeOptions = model.dataItemList.mapNotNull { it.label },
                    viewState = AddEditPaymentViewStates.CARD_PURPOSE
            )
        }
        cardPurposeIndex.value?.let {
            cardPurposeIndex.value = it
            if (it >= 0) {
                onCardPurposeSelectionChanged(it)
            }
        }
    }

    /**
     * Checks for errors on the selected card purpose [index].
     */
    fun onCardPurposeSelectionChanged(index: Int) {
        updateState {
            copy(
                    cardPurposeError = if (ValidationUtils.isDropdownSelectionValid(
                                    index,
                                    cardPurposeCodes.size
                            )
                    ) {
                        null
                    } else {
                        R.string.SELECT_A_CARD_PURPOSE_ERROR
                    },
                    viewState = AddEditPaymentViewStates.CARD_PURPOSE
            )
        }
    }

    /**
     * Return true if the device locale is China mainland
     * else return false.
     */
    fun needShowPermissionReminderDialog(): Boolean = LocaleUtils.isMainlandChinaLocale()

    /**
     * Method used on both parent VMs to get the edit payment method loading State
     *
     * @param purposeCode - default value for loyalty page
     */
    suspend fun editPaymentMethodLoadingState(
            purposeCode: String = getCurrentCardPurposeCode().orEmpty(),
            zipCode: String?,
            accertifyId: String?,
            inAuthId: String?
    ) = paymentMethodsRepository.editPaymentMethod(
            paymentMethodModel = ModifiedPaymentMethod(
                    paymentId = paymentMethodId.orEmpty(),
                    expiryDate = currentState.expirationDate.orEmpty(),
                    isPreferred = currentState.isPreferred.getOrFalse(),
                    typeCode = getCurrentCardTypeCode().orEmpty(),
                    purposeCode = purposeCode,
                    nickname = currentState.cardNickname.orEmpty(),
                    zipCode = zipCode,
                    revisionToken = revisionToken.orEmpty()
            ),
            accertifyId = accertifyId,
            inAuthId = inAuthId
    ).filterTerminalValues().first()

    /**
     * Method used on both parent VMs to get the add payment method loading State
     *
     * @param purposeCode - default value for loyalty page
     * @param nickname - default value for loyalty page
     * @param cvv - default value for commerce page
     */
    suspend fun addPaymentMethodLoadingstate(
            purposeCode: String = getCurrentCardPurposeCode().orEmpty(),
            nickname: String = currentState.cardNickname.orEmpty(),
            zipCode: String?,
            accertifyId: String?,
            inAuthId: String?,
            cvv: String = currentState.cvv.orEmpty()
    ) = paymentMethodsRepository.addPaymentMethod(
            paymentMethodModel = UnsavedPaymentMethod(
                    creditCardNumber = currentState.creditCardNumber?.removeWhitespace().orEmpty(),
                    expiryDate = currentState.expirationDate.orEmpty(),
                    isPreferred = currentState.isPreferred.getOrFalse(),
                    typeCode = getCurrentCardTypeCode().orEmpty(),
                    purposeCode = purposeCode,
                    nickname = nickname,
                    cvv = cvv,
                    zipCode = zipCode
            ),
            accertifyId = accertifyId,
            inAuthId = inAuthId,
            memberInfo = getMemberInfo()
    ).filterTerminalValues().first()

    /**
     * Returns the card type code based on the user's current selection, or null.
     */
    fun getCurrentCardTypeCode(): String? =
            try {
                cardTypeIndex.value?.let { cardTypeCodes[it] }
            } catch (e: IndexOutOfBoundsException) {
                TLogger.e(TAG, "Could not get card type code $e")
                null
            }

    /**
     * Returns the card purpose code based on the user's current selection, or null.
     */
    fun getCurrentCardPurposeCode(): String? =
            try {
                cardPurposeIndex.value?.let { cardPurposeCodes[it] }
            } catch (e: IndexOutOfBoundsException) {
                TLogger.e(TAG, "Could not get card purpose code $e")
                null
            }

    suspend fun getCardTypes(): LoadingState<LookupModel> =
            lookupsRepository.creditCardTypes.observeLookup().filterTerminalValues().first()

    suspend fun getCardPurposes(): LoadingState<LookupModel> =
            lookupsRepository.purposeTypes.observeLookup().filterTerminalValues().first()

    fun areInputsValid() = currentState.creditCardNumberError == null &&
            currentState.expirationDateError == null &&
            currentState.cardTypeError == null &&
            !currentState.cardValidationInProgress

    /**
     * Get [MemberInformation] to  include in the request to save a new card to user profile.
     * This is to help with Fraud / Risk checks.
     */
    private suspend fun getMemberInfo(): MemberInformation? {
        val userInfo = userRepository.userInfo.observeUser().filterSuccessfulValues().first()
        val rewardsInfo = userRepository.rewards.observeUser().filterSuccessfulValues().first()
        return if (isUserSignedIn) {
            val primaryAddress = userInfo.addresses.firstOrNull { it.isPrimaryAddress }
            MemberInformation(
                    rewardsInfo.rewardsNumber,
                    rewardsInfo.currentLevelCode,
                    userInfo.emails.firstOrNull { it.isPrimary }?.emailAddress,
                    primaryAddress?.city,
                    primaryAddress?.countryCode,
                    primaryAddress?.postalCode
            )
        } else {
            null
        }
    }

    /**
     * Determines if the payment credit card number changed in Edit mode.
     * If this is Add mode or there is an error on the card number, this returns false.
     */
    private fun didCardNumberChange(): Boolean {
        if (!currentState.isEditMode || currentState.creditCardNumberError != null) {
            return false
        }
        return creditCardLast4Digit != currentState.creditCardNumber?.takeLast(LAST_FOUR_DIGITS)
    }

    private fun getScanCardItem(actions: CardActionTileActions): CardActionTileItem =
            CardActionTileItem(
                    startIconResId = R.drawable.ic_camera_10,
                    labelResId = R.string.SCAN_CARD_HEADER_LABEL,
                    actions = actions
            )
}

interface AddEditPaymentActions : NestedVMProvider<AddEditPaymentEvents>

/**
 * Add edit payment events is a common interface so that both event classes from Loyalty and
 * Booking pages can be used with this nested VM.
 */
interface AddEditPaymentEvents
