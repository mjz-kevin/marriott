package com.marriott.mrt.v10.features.loyalty.sub_features.settings.payment_information.add_edit.view_model

import androidx.lifecycle.viewModelScope
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.bonvoy_api.network.proceedOnSuccess
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.logging.TLogger
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.core.vm.MarriottBaseViewModel
import com.marriott.mrt.v10.core.repositories.accertify.AccertifyRepository
import com.marriott.mrt.v10.core.repositories.lookups.LookupsRepository
import com.marriott.mrt.v10.core.repositories.paymentmethods.PaymentMethodsRepository
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.core.util.filterTerminalValues
import com.marriott.mrt.v10.core.util.payments.CreditCard
import com.marriott.mrt.v10.features.booking.adapter_model.CardActionTileActions
import com.marriott.mrt.v10.features.booking.sub_features.payment_info.add_edit.view.adapter_items.PaymentInputTileItemSkeleton
import com.marriott.mrt.v10.features.common.payments.AddEditPaymentActions
import com.marriott.mrt.v10.features.common.payments.AddEditPaymentEvents
import com.marriott.mrt.v10.features.common.payments.AddEditPaymentInfoNestedViewModel
import com.marriott.mrt.v10.features.common.payments.AddEditPaymentInfoNestedViewModel.Companion.INITIAL_INDEX
import com.marriott.mrt.v10.features.common.payments.AddEditPaymentViewStates
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LoyaltyAddEditPaymentInfoViewModel @Inject constructor(
        private val authManager: AuthManager,
        private val accertifyRepository: AccertifyRepository,
        private val lookupsRepository: LookupsRepository,
        private val paymentMethodsRepository: PaymentMethodsRepository,
        private val userRepository: UserRepository,
        private val dateResolver: MRTDateResolver,
        private val contentResolver: MRTContentResolver,
        private val analytics: LoyaltyAddEditPaymentInfoAnalytics
) : MarriottBaseViewModel<LoyaltyAddEditPaymentInfoState, AddEditPaymentEvents>(analytics),
        CardActionTileActions,
        AddEditPaymentActions {

    companion object {
        private val TAG = LoyaltyAddEditPaymentInfoViewModel::class.simpleName
    }

    override val nestedScope: CoroutineScope = viewModelScope

    val addEditCardVM: AddEditPaymentInfoNestedViewModel by lazy {
        AddEditPaymentInfoNestedViewModel(
                authManager = authManager,
                lookupsRepository = lookupsRepository,
                paymentMethodsRepository = paymentMethodsRepository,
                userRepository = userRepository,
                dateResolver = dateResolver,
                actions = this,
                cardTileActions = this
        )
    }

    val onZipCodeChanged = fun(zip: String) {
        updateState {
            copy(
                    zipCodeError = if (zip.isBlank()) {
                        R.string.CREDIT_CARD_POSTAL_CODE_ERROR
                    } else {
                        null
                    },
                    zipCode = zip
            )
        }
    }

    private val onFailureCallback = fun() {
        sendEvent(
                LoyaltyAddEditPaymentInfoEvents.DisplayErrorMessage(
                        contentResolver.getString(R.string.API_ERROR_API_IS_DOWN_MESSAGE),
                        true
                )
        )
    }

    // pass through accessors to access nested VM functions
    val scanCardItem = addEditCardVM.scanCardItem
    val onCreditCardNumberChanged = addEditCardVM.onCreditCardNumberChanged
    val cardTypeIndex = addEditCardVM.cardTypeIndex
    val onExpirationDateChanged = addEditCardVM.onExpirationDateChanged
    val cardPurposeIndex = addEditCardVM.cardPurposeIndex
    val onCardNicknameChanged = addEditCardVM.onCardNicknameChanged
    fun onPrimaryCardChanged() = addEditCardVM.onPrimaryCardChanged()
    fun updateScanCardVisibility() = addEditCardVM.updateScanCardVisibility()
    fun populateScanResults(card: CreditCard) = addEditCardVM.populateScanResults(card)

    init {
        viewModelScope.launch {
            accertifyRepository.initializeAccertifySDK()
        }

        // observe changes in nested VM view state via a kotlin flow
        viewModelScope.launch {
            addEditCardVM.viewStateflow.collect {
                when (it.viewState) {
                    AddEditPaymentViewStates.EXPIRATION_DATE -> {
                        updateState {
                            copy(
                                    expirationDate = it.expirationDate,
                                    expirationDateError = it.expirationDateError
                            )
                        }
                    }

                    AddEditPaymentViewStates.CARD_NICKNAME -> {
                        updateState {
                            copy(
                                    cardNickname = it.cardNickname
                            )
                        }
                    }

                    AddEditPaymentViewStates.CARD_TYPES -> {
                        updateState {
                            copy(
                                    cardTypeError = it.cardTypeError,
                                    cardTypeOptions = it.cardTypeOptions
                            )
                        }
                    }

                    AddEditPaymentViewStates.PRIMARY_CARD -> {
                        TLogger.d(AddEditPaymentInfoNestedViewModel.TAG, "PRIMARY_CARD_CHANGED")
                        updateState {
                            copy(
                                    isPreferred = it.isPreferred
                            )
                        }
                    }

                    AddEditPaymentViewStates.SCAN_CARD_VISIBILITY -> {
                        updateState {
                            copy(
                                    showScanCardButton = it.showScanCardButton
                            )
                        }
                    }

                    AddEditPaymentViewStates.SETUP_EDIT_CARD_DATA -> {
                        updateState {
                            copy(
                                    creditCardNumber = it.creditCardNumber,
                                    expirationDate = it.expirationDate,
                                    isEditMode = it.isEditMode,
                                    cardNickname = it.cardNickname,
                                    isPreferred = it.isPreferred,
                                    showScanCardButton = it.showScanCardButton,
                            )
                        }
                    }

                    AddEditPaymentViewStates.CARD_NUMBER -> {
                        updateState {
                            copy(
                                    creditCardNumberError = it.creditCardNumberError,
                                    creditCardNumber = it.creditCardNumber
                            )
                        }
                    }

                    AddEditPaymentViewStates.CARD_PURPOSE -> {
                        updateState {
                            copy(
                                    cardPurposeOptions = it.cardPurposeOptions,
                                    cardPurposeError = it.cardPurposeError
                            )
                        }
                    }

                    AddEditPaymentViewStates.NONE, AddEditPaymentViewStates.CVV -> {} // do nothing initial state change no CVV on page
                }
            }
        }
    }

    override fun buildInitialState() = LoyaltyAddEditPaymentInfoState(
            skeletonListItems = listOf(
                    PaymentInputTileItemSkeleton(),
                    PaymentInputTileItemSkeleton(),
                    PaymentInputTileItemSkeleton(),
                    PaymentInputTileItemSkeleton(),
                    PaymentInputTileItemSkeleton(),
                    PaymentInputTileItemSkeleton(),
                    PaymentInputTileItemSkeleton()
            )
    )

    override fun onActionTileClicked() {
        sendEvent(LoyaltyAddEditPaymentInfoEvents.NavigateToCameraScanCard)
    }

    /**
     * Waits until after card type and purpose options are loaded.
     * Initializes the screen in edit mode if payment id is present. Otherwise screen is in add mode.
     * Hides the skeleton loading view once complete.
     */
    fun initializeAddEditMode(id: String? = null) {
        if (currentState.showSkeletonView) { // prevents re-initialization due to fragment recreation
            viewModelScope.launch {
                listOf(addEditCardVM.cardTypeCall, addEditCardVM.cardPurposeCall).awaitAll().proceedOnSuccess(
                        onSuccessCallback = {
                            addEditCardVM.onCreditCardTypesLoaded(it[0])
                            addEditCardVM.onCardPurposeLoaded(it[1])
                            updateState { copy(showSkeletonView = false, skeletonListItems = emptyList()) }
                        },
                        onFailureCallback = {
                            onFailureCallback
                        }
                )
                displayPrimaryCardUI(id)
                if (id != null) {
                    initializeEditCard(id)
                    addEditCardVM.paymentMethodId = id
                    analytics.trackPageName(isAddCard = false)
                } else {
                    analytics.trackPageName(isAddCard = true)
                    updateState { copy(toolbarTitle = R.string.MANAGE_PROFILE_ADD_CARD_TITLE) }
                }
            }
        }
    }

    fun onBackClicked() {
        sendEvent(LoyaltyAddEditPaymentInfoEvents.NavigateBack)
    }

    fun onDeleteCardClicked() {
        sendEvent(LoyaltyAddEditPaymentInfoEvents.ShowDeleteConfirmationDialog)
    }

    /**
     * Rechecks validity of all inputs before submitting.
     * If an invalid input is found, disables the done button.
     */
    fun onDoneClicked() {
        addEditCardVM.validateCreditCardNumber(currentState.creditCardNumber.orEmpty())
        addEditCardVM.onCardTypeSelectionChanged(addEditCardVM.cardTypeIndex.value ?: INITIAL_INDEX)
        addEditCardVM.onExpirationDateChanged.invoke(currentState.expirationDate.orEmpty())
        addEditCardVM.onCardPurposeSelectionChanged(addEditCardVM.cardPurposeIndex.value ?: INITIAL_INDEX)

        onZipCodeChanged.invoke(currentState.zipCode.orEmpty())

        if (areInputsValid()) {
            viewModelScope.launch {
                updateState { copy(isSaveButtonLoading = true) }
                val accertify = accertifyRepository.requestTransactionIDsForProfileFlow()
                when {
                    addEditCardVM.shouldFakeEdit() -> deleteCardFromProfile(showFullScreenProgressLoader = false)
                    currentState.isEditMode && addEditCardVM.didFakeEditPartiallyFail -> addNewCardToProfile(
                        accertify
                    )
                    currentState.isEditMode -> editCardOnProfile(accertify)
                    else -> addNewCardToProfile(accertify)
                }
            }
        } else {
            TLogger.e(TAG, "onDoneClicked but NOT all inputs valid: $currentState")
        }
    }

    /**
     * Rechecks the validity of all inputs and updates viewState if the validity has changed.
     */
    fun checkInputValidity() {
        if (currentState.areInputsValid != areInputsValid()) {
            updateState { copy(areInputsValid = areInputsValid()) }
        }
    }

    /**
     * Generates the Accertify IDs as needed, then deletes the card with [paymentMethodId] from the user's profile.
     */
    fun deleteCardFromProfile(showFullScreenProgressLoader: Boolean = true) {
        analytics.trackRemoveCardClick()
        //For fake edit of card number loading will be shown on saving button hence full screen progress not needed.
        if (showFullScreenProgressLoader) {
            sendEvent(LoyaltyAddEditPaymentInfoEvents.DisplayFullScreenProgressLoader(true))
        }
        viewModelScope.launch {
            addEditCardVM.paymentMethodId?.let { id ->
                val accertify = if (currentState.isPreferred || addEditCardVM.shouldFakeEdit()) {
                    // only need to generate accertify IDs if deleting the preferred card
                    // in order to edit and set another card as preferred
                    accertifyRepository.requestTransactionIDsForProfileFlow()
                } else {
                    null
                }

                val deletePaymentMethodsLoadingState = paymentMethodsRepository.deletePaymentMethod(
                        paymentMethodId = id,
                        accertifyId = accertify?.second,
                        inAuthId = accertify?.first
                ).filterTerminalValues().first()

                if (deletePaymentMethodsLoadingState.isSuccess) {
                    handleDeleteSuccess(accertify)
                } else {
                    handleDeleteFailure(deletePaymentMethodsLoadingState.getApiError()?.message)
                }
            }
        }
    }

    /**
     * To check whether the permission reminder needs to be shown or not
     */
    fun handleCameraPermissionReminderCheck() {
        if (addEditCardVM.needShowPermissionReminderDialog()) {
            sendEvent(LoyaltyAddEditPaymentInfoEvents.ShowCameraPermissionReminder)
        } else {
            sendEvent(LoyaltyAddEditPaymentInfoEvents.RequestCameraPermission)
        }
    }

    private fun handleDeleteSuccess(accertify: Pair<String, String>?) = viewModelScope.launch {
        if (addEditCardVM.shouldFakeEdit()) {
            addNewCardToProfile(accertify)
        } else {
            sendEvent(LoyaltyAddEditPaymentInfoEvents.NavigateBack)
        }
    }

    private fun handleDeleteFailure(errorMessage: String?) {
        TLogger.e(TAG, errorMessage)
        sendEvent(
                LoyaltyAddEditPaymentInfoEvents.DisplayErrorMessage(
                        errorMessage.getOrDefault(
                                contentResolver.getString(R.string.CREDIT_CARD_ERROR_SAVING)
                        )
                )
        )
        // Dismiss full screen progress loader once API failure msg shown
        updateState { copy(isSaveButtonLoading = false) }
        sendEvent(LoyaltyAddEditPaymentInfoEvents.DisplayFullScreenProgressLoader(false))
    }

    /**
     * Initializes the screen in edit mode for the [paymentMethodId].
     * Looks up the card type and purpose indices based on the options stored in
     * [cardTypeCodes] and [cardPurposeCodes].
     */
    private suspend fun initializeEditCard(paymentMethodId: String) {
        addEditCardVM.customerPaymentMethodsFlow.first().let { loadingState ->
            if (loadingState.isSuccess) {
                loadingState.value()?.paymentMethods
                        ?.firstOrNull { paymentMethodId == it.id }?.let {
                            addEditCardVM.setupEditCardData(it)

                            updateState {
                                copy(
                                        toolbarTitle = R.string.MANAGE_PROFILE_EDIT_CARD_TITLE
                                )
                            }
                        }
            } else {
                // TERMINAL ERROR: cannot load saved payment methods - navigate back
                sendEvent(
                        LoyaltyAddEditPaymentInfoEvents.DisplayErrorMessage(
                                contentResolver.getString(R.string.API_ERROR_API_IS_DOWN_MESSAGE),
                                true
                        )
                )
            }
        }
    }

    /**
     * fun responsible to decide whether should display Primary toggle button for all none preferred cards and for 1st payment method
     * by default its primary hence no need to display option
     */
    private suspend fun displayPrimaryCardUI(paymentMethodId: String?) {
        addEditCardVM.customerPaymentMethodsFlow.first().takeIf { it.isSuccess }?.let { loadingState ->
            if (loadingState.value()?.paymentMethods?.isNotEmpty() == true) {
                val isPrimary = loadingState.value()?.paymentMethods?.firstOrNull {
                    it.id == paymentMethodId
                }?.isPreferred
                // In Add card mode isPrimary always null and should always gives option to make card as primary
                isPrimary?.let { !it }.getOrDefault(true)
            } else {
                // When no payment method added, return false so that UI won't have option and by default it will be cosidered as primary
                false
            }.also { result ->
                updateState {
                    copy(shouldDisplayPrimaryCardToggle = result)
                }
            }
        }
    }

    /**
     * Determines if any errors are present on the relevant input fields.
     */
    private fun areInputsValid() =
            addEditCardVM.areInputsValid() &&
                    currentState.cardPurposeError == null &&
                    currentState.zipCodeError == null

    /**
     * Saves the modified payment method to the user's profile.
     * Displays loading state on the done button until an error is hit.
     */
    private suspend fun editCardOnProfile(accertify: Pair<String, String>) {
        val editPaymentMethodsLoadingState = addEditCardVM.editPaymentMethodLoadingState(
                zipCode = currentState.zipCode,
                accertifyId = accertify.second,
                inAuthId = accertify.first
        )

        when (editPaymentMethodsLoadingState) {
            is LoadingState.Loading -> {
            } //do Nothing
            is LoadingState.Success -> {
                sendEvent(LoyaltyAddEditPaymentInfoEvents.NavigateBack)
            }

            is LoadingState.Error -> {
                TLogger.e(TAG, editPaymentMethodsLoadingState.error?.message)
                // TODO: future story - display the error directly on the field
                updateState { copy(isSaveButtonLoading = false) }
                sendEvent(LoyaltyAddEditPaymentInfoEvents.DisplayFullScreenProgressLoader(false))
                sendEvent(
                        LoyaltyAddEditPaymentInfoEvents.DisplayErrorMessage(
                                editPaymentMethodsLoadingState.error?.message.getOrDefault(
                                        contentResolver.getString(R.string.CREDIT_CARD_ERROR_SAVING)
                                )
                        )
                )
            }
        }
    }

    /**
     * Saves the new payment method to the user's profile and makes it the selected payment method.
     * Displays loading state on the done button until an error is hit.
     *
     * @param accertify should NOT actually be nullable
     */
    private suspend fun addNewCardToProfile(accertify: Pair<String, String>?) {
        analytics.trackAddCardDoneClick()
        val addPaymentMethodLoadingState = addEditCardVM.addPaymentMethodLoadingstate(
                zipCode = currentState.zipCode,
                accertifyId = accertify?.second,
                inAuthId = accertify?.first
        )

        if (addPaymentMethodLoadingState.isSuccess) {
            sendEvent(LoyaltyAddEditPaymentInfoEvents.NavigateBack)
        } else {
            TLogger.e(TAG, addPaymentMethodLoadingState.getApiError()?.message)
            if (addEditCardVM.isFakeEditScenario()) {
                // remember if this Add card call failed as part of a "Fake-Edit" scenario
                addEditCardVM.didFakeEditPartiallyFail = true
            }
            updateState { copy(isSaveButtonLoading = false) }
            sendEvent(LoyaltyAddEditPaymentInfoEvents.DisplayFullScreenProgressLoader(false))
            // TODO: future story - display the error directly on the field
            sendEvent(
                    LoyaltyAddEditPaymentInfoEvents.DisplayErrorMessage(
                            addPaymentMethodLoadingState.getApiError()?.message.getOrDefault(
                                    contentResolver.getString(R.string.CREDIT_CARD_ERROR_SAVING)
                            )
                    )
            )
        }
    }
}
