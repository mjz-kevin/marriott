package com.marriott.mrt.v10.features.booking.sub_features.payment_info.add_edit.view_model

import androidx.annotation.StringRes
import androidx.lifecycle.asFlow
import androidx.lifecycle.viewModelScope
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.bonvoy_api.network.proceedOnSuccess
import com.marriott.mrt.bonvoy_components.core.MarriottBaseComposeViewModel
import com.marriott.mrt.core.extensions.DialogSelection
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.extensions.getOrFalse
import com.marriott.mrt.core.extensions.removeWhitespace
import com.marriott.mrt.core.logging.TLogger
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter
import com.marriott.mrt.v10.core.persistence.models.booking.BookingModel
import com.marriott.mrt.v10.core.persistence.models.booking.ProductPaymentMethods
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.persistence.models.payment.PaymentMethodsModel
import com.marriott.mrt.v10.core.persistence.models.room_product.ProductExtrasModel
import com.marriott.mrt.v10.core.repositories.accertify.AccertifyRepository
import com.marriott.mrt.v10.core.repositories.booking.BookingRepository
import com.marriott.mrt.v10.core.repositories.carts.CartsRepository
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.repositories.lookups.LookupsRepository
import com.marriott.mrt.v10.core.repositories.order.OrderRepository
import com.marriott.mrt.v10.core.repositories.paymentmethods.PaymentMethodsRepository
import com.marriott.mrt.v10.core.repositories.paymentmethods.TEMPORARY_PAYMENT_METHOD_ID
import com.marriott.mrt.v10.core.repositories.paymentmethods.TemporaryPaymentMethod
import com.marriott.mrt.v10.core.repositories.products.ProductsRepository
import com.marriott.mrt.v10.core.repositories.products.observeProducts
import com.marriott.mrt.v10.core.repositories.trips.TripsRepository
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.core.util.filterTerminalValues
import com.marriott.mrt.v10.core.util.payments.CreditCard
import com.marriott.mrt.v10.core.util.payments.CreditCardType
import com.marriott.mrt.v10.features.booking.adapter_model.CardActionTileActions
import com.marriott.mrt.v10.features.booking.sub_features.payment_info.add_edit.view.adapter_items.PaymentInputTileItemSkeleton
import com.marriott.mrt.v10.features.common.payments.AddEditPaymentActions
import com.marriott.mrt.v10.features.common.payments.AddEditPaymentEvents
import com.marriott.mrt.v10.features.common.payments.AddEditPaymentInfoNestedViewModel
import com.marriott.mrt.v10.features.common.payments.AddEditPaymentInfoNestedViewModel.Companion.INITIAL_INDEX
import com.marriott.mrt.v10.features.common.payments.AddEditPaymentInfoNestedViewModel.Companion.LAST_FOUR_DIGITS
import com.marriott.mrt.v10.features.common.payments.AddEditPaymentInfoNestedViewModel.Companion.MAX_PAYMENT_METHODS_ALLOWED_ON_PROFILE
import com.marriott.mrt.v10.features.common.payments.AddEditPaymentViewStates
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.flow.distinctUntilChangedBy
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class BookingAddEditPaymentInfoViewModel @Inject constructor(
        private val authManager: AuthManager,
        private val accertifyRepository: AccertifyRepository,
        private val bookingRepository: BookingRepository,
        private val cartsRepository: CartsRepository,
        private val orderRepository: OrderRepository,
        private val lookupsRepository: LookupsRepository,
        private val paymentMethodsRepository: PaymentMethodsRepository,
        private val productsRepository: ProductsRepository,
        private val tripsRepository: TripsRepository,
        private val userRepository: UserRepository,
        private val featureFlagRepository: FeatureFlagRepository,
        private val contentResolver: MRTContentResolver,
        private val dateResolver: MRTDateResolver,
) : MarriottBaseComposeViewModel<
        BookingAddEditPaymentInfoState,
        AddEditPaymentEvents,
        BookingAddEditPaymentInfoIntent
        >(),
    CardActionTileActions,
    AddEditPaymentActions {

    companion object {
        private val TAG by lazy { BookingAddEditPaymentInfoViewModel::class.simpleName }
    }

    // make sure nested scope override is initialized before nestedVM
    override val nestedScope: CoroutineScope = viewModelScope

    val addEditCardVM = AddEditPaymentInfoNestedViewModel(
            authManager = authManager,
            lookupsRepository = lookupsRepository,
            paymentMethodsRepository = paymentMethodsRepository,
            userRepository = userRepository,
            dateResolver = dateResolver,
            actions = this,
            cardTileActions = this
    )

    /**
     * Checks if the newly entered card holder name has an error.
     */
    val onCardHolderNameChanged = fun(name: String) {
        updateState {
            copy(
                    cardHolderNameError = if (name.isBlank()) {
                        R.string.NAME_ON_CARD_ERROR_VALIDATION
                    } else {
                        null
                    },
                    cardHolderName = name,
            )
        }
    }

    // pass through accessors to access nested VM functions
    val scanCardItem = addEditCardVM.scanCardItem
    val onCreditCardNumberChanged = addEditCardVM.onCreditCardNumberChanged
    val cardTypeIndex = addEditCardVM.cardTypeIndex
    val onExpirationDateChanged = addEditCardVM.onExpirationDateChanged
    val onCvvChanged = addEditCardVM.onCvvChanged
    val cardPurposeIndex = addEditCardVM.cardPurposeIndex
    val onCardNicknameChanged = addEditCardVM.onCardNicknameChanged
    fun onPrimaryCardChanged() = addEditCardVM.onPrimaryCardChanged()
    fun updateScanCardVisibility() = addEditCardVM.updateScanCardVisibility()
    fun populateScanResults(card: CreditCard) = addEditCardVM.populateScanResults(card)

    val onZipCodeChanged = fun(zip: String) {
        updateState { copy(zipCode = zip) }
    }

    private val customerPaymentsModelState = paymentMethodsRepository.customerPaymentMethods

    /**
     * Returns [ProductExtrasModel] that has list of strings with the accepted payment card
     * type codes for the selected property. Can return [null] in case of error, in which case
     * the failure is ignored (and all card types are shown).
     *
     * Do NOT read the value of [productExtras] directly -- use [getProductExtras].
     */
    private var productExtras: ProductExtrasModel? = null
    private val productExtrasCall: Deferred<ProductExtrasModel?> = viewModelScope.async {
        bookingRepository.booking().first().let {
            val productId = it.roomRate.getRateProductId()
            val propertyCode = it.propertyCode

            return@async if (productId == null || propertyCode == null) {
                null // skip making the call to ProductExtras.
            } else {
                productsRepository.getProductExtras(
                        productId,
                        propertyCode
                ).observeProducts().filterTerminalValues().first().value()
            }
        }
    }

    private val onFailureCallback = fun(methodName: String, message: String, error: ApiError?) {
        logInfo(methodName, message, error)
        showErrorMessageResId(navigateBack = true)
    }

    // used for temporary cards in modify payment flow
    private var shouldNavigateBackToTrips: Boolean = false

    init {
        if (addEditCardVM.isUserSignedIn) {
            viewModelScope.launch {
                addEditCardVM.customerPaymentMethodsFlow.distinctUntilChangedBy { it.value()?.paymentMethods?.size }
                        .collect {
                            refreshCustomerPaymentMethods(it)
                        }
            }
        }

        viewModelScope.launch {
            addEditCardVM.cardTypeIndex.asFlow().collect { index ->
                updateState { copy(cardTypeIndex = index) }
            }
        }

        viewModelScope.launch {
            addEditCardVM.cardPurposeIndex.asFlow().collect { index ->
                updateState { copy(cardPurposeIndex = index) }
            }
        }

        viewModelScope.launch {
            viewState.collect {
                checkInputValidity()
            }
        }

        // observe changes in nested VM view state via a kotlin flow
        viewModelScope.launch {
            addEditCardVM.viewStateflow.collect {
                when (it.viewState) {
                    AddEditPaymentViewStates.CVV -> {
                        updateState {
                            copy(
                                    cvv = it.cvv,
                                    cvvError = it.cvvError
                            )
                        }
                    }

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
                                    initialCreditCardNumber = it.creditCardNumber,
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

                    AddEditPaymentViewStates.NONE -> {} // do nothing initial state change
                }
            }
        }
    }

    override fun processIntent(intent: BookingAddEditPaymentInfoIntent) {
        when (intent) {
            BookingAddEditPaymentInfoIntent.OnBackClicked -> onBackClicked()
            BookingAddEditPaymentInfoIntent.OnDoneClicked -> onDoneClicked()
            BookingAddEditPaymentInfoIntent.OnDeleteCardClicked -> onDeleteCardClicked()
            is BookingAddEditPaymentInfoIntent.OnDeleteConfirmationSelected ->
                onDeleteConfirmationSelected(intent.selection)
            BookingAddEditPaymentInfoIntent.OnScanCardClicked -> onActionTileClicked()
            is BookingAddEditPaymentInfoIntent.OnCreditCardNumberChanged ->
                onCreditCardNumberChanged.invoke(intent.number)
            is BookingAddEditPaymentInfoIntent.OnExpirationDateChanged ->
                onExpirationDateChanged.invoke(intent.date)
            is BookingAddEditPaymentInfoIntent.OnCvvChanged -> onCvvChanged.invoke(intent.cvv)
            is BookingAddEditPaymentInfoIntent.OnCardHolderNameChanged ->
                onCardHolderNameChanged.invoke(intent.name)
            is BookingAddEditPaymentInfoIntent.OnZipCodeChanged -> onZipCodeChanged.invoke(intent.zip)
            is BookingAddEditPaymentInfoIntent.OnCardNicknameChanged ->
                onCardNicknameChanged.invoke(intent.nickname)
            is BookingAddEditPaymentInfoIntent.OnCardTypeSelected ->
                addEditCardVM.cardTypeIndex.value = intent.index
            is BookingAddEditPaymentInfoIntent.OnCardPurposeSelected ->
                addEditCardVM.cardPurposeIndex.value = intent.index
            BookingAddEditPaymentInfoIntent.OnSaveCardChanged -> onSaveCardChanged()
            BookingAddEditPaymentInfoIntent.OnPrimaryCardChanged -> onPrimaryCardChanged()
        }
    }

    override fun buildInitialState() = BookingAddEditPaymentInfoState(
            skeletonListItems = listOf(
                    PaymentInputTileItemSkeleton(),
                    PaymentInputTileItemSkeleton(),
                    PaymentInputTileItemSkeleton(),
                    PaymentInputTileItemSkeleton(),
                    PaymentInputTileItemSkeleton(),
                    PaymentInputTileItemSkeleton(),
                    PaymentInputTileItemSkeleton()
            ),
            showSaveToggle = addEditCardVM.isUserSignedIn
    )

    override fun onActionTileClicked() {
        sendEvent(BookingAddEditPaymentInfoEvents.NavigateToCameraScanCard)
    }

    /**
     * Waits until after card type and purpose options are loaded.
     * Initializes the screen in edit mode if payment id is present. Otherwise screen is in add mode.
     * Hides the skeleton loading view once complete.
     */
    fun initializeAddEditMode(id: String? = null, navToTrips: Boolean = false) {
        shouldNavigateBackToTrips = navToTrips
        if (currentState.showSkeletonView) { // prevents re-initialization due to fragment recreation
            viewModelScope.launch {
                listOf(
                        addEditCardVM.cardTypeCall,
                        addEditCardVM.cardPurposeCall
                ).awaitAll().proceedOnSuccess(
                        onSuccessCallback = {
                            /**
                             * For DTT Payment Information will come from Cart response as advance payment isnt known till
                             * cart is created. Check the cart first if the payment information is there use it otherwise
                             * get the payment information from product.
                             * When NULL that means there was some failure fetching from backend
                             */
                            val acceptedCardTypes: List<CreditCardType>? =
                                    cartsRepository.getExistingCart()?.paymentInfo?.acceptedCardTypes
                                            ?: getProductExtras()?.paymentInfo?.acceptedCardTypes

                            addEditCardVM.onCreditCardTypesLoaded(
                                    model = it[0],
                                    acceptedCardTypes = acceptedCardTypes,
                                    filterByAccepted = id == null
                            )
                            addEditCardVM.onCardPurposeLoaded(it[1])
                            updateState {
                                copy(
                                        showSkeletonView = false,
                                        skeletonListItems = emptyList()
                                )
                            }
                        },
                        onFailureCallback = {
                            onFailureCallback(
                                    "initializeAddEditMode",
                                    "Lookups for card types / purposes failed to load",
                                    null
                            )
                        }
                )
                if (id != null) {
                    initializeEditCard(id)
                    addEditCardVM.paymentMethodId = id
                } else {
                    updateState { copy(toolbarTitle = R.string.MANAGE_PROFILE_ADD_CARD_TITLE) }
                }
            }
        }
    }

    fun onBackClicked() {
        sendEvent(BookingAddEditPaymentInfoEvents.NavigateBack)
    }

    fun onDeleteCardClicked() {
        updateState { copy(showDeleteConfirmationDialog = true) }
    }

    private fun onDeleteConfirmationSelected(selection: DialogSelection) {
        updateState { copy(showDeleteConfirmationDialog = false) }
        if (selection == DialogSelection.Positive) {
            deleteCardFromProfile()
        }
    }

    /**
     * Rechecks validity of all inputs before submitting.
     * If an invalid input is found, disables the done button.
     */
    fun onDoneClicked() {
        sendEvent(BookingAddEditPaymentInfoEvents.HideSoftKeyboard)

        addEditCardVM.validateCreditCardNumber(currentState.creditCardNumber.orEmpty())
        addEditCardVM.onCardTypeSelectionChanged(addEditCardVM.cardTypeIndex.value ?: INITIAL_INDEX)
        addEditCardVM.onExpirationDateChanged.invoke(currentState.expirationDate.orEmpty())

        // only care about cardholder name / cvv in Add mode
        if (!currentState.isEditMode) {
            onCardHolderNameChanged.invoke(currentState.cardHolderName.orEmpty())
            addEditCardVM.onCvvChanged.invoke(currentState.cvv.orEmpty())
        }

        // only care about card purpose if in Edit mode OR save enabled in Add mode
        if (currentState.isEditMode || currentState.shouldSaveCard) {
            addEditCardVM.onCardPurposeSelectionChanged(
                    addEditCardVM.cardPurposeIndex.value
                            ?: INITIAL_INDEX
            )
        }

        if (areInputsValid()) {
            viewModelScope.launch {
                updateState { copy(isSaveButtonLoading = true) }
                generateAccertifyAndAuthIdsForBooking()
                val model = bookingRepository.booking().first().reservation
                if (!model.inAuthTransactionId.isNullOrEmpty() && !model.accertifyTransactionId.isNullOrEmpty()) {
                    when {
                        addEditCardVM.shouldFakeEdit() -> deleteCardFromProfile(
                                showFullScreenProgressLoader = false
                        )

                        currentState.isEditMode && addEditCardVM.didFakeEditPartiallyFail -> addNewCardToProfile()
                        currentState.isEditMode -> editCardOnProfile()
                        currentState.shouldSaveCard -> addNewCardToProfile()
                        else -> useTemporaryCardForBooking()
                    }
                } else {
                    logInfo("onDoneClicked", "Accertify IDs missing")
                    showErrorMessageResId(R.string.CREDIT_CARD_ERROR_SAVING)
                }
            }
        } else {
            TLogger.e(TAG, "onDoneClicked but NOT all inputs valid: $currentState")
        }
    }

    fun onSaveCardChanged() {
        updateState {
            copy(
                    shouldSaveCard = !currentState.shouldSaveCard,
            )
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
     *
     * @param showFullScreenProgressLoader - for a "fake edit" of a payment card the progress loader
     *                  will be shown on saving button hence full screen loader not needed
     */
    fun deleteCardFromProfile(showFullScreenProgressLoader: Boolean = true) {
        if (showFullScreenProgressLoader) {
            sendEvent(BookingAddEditPaymentInfoEvents.DisplayFullScreenProgressLoader(true))
        }
        viewModelScope.launch {
            addEditCardVM.paymentMethodId?.let { id ->
                if (currentState.isPreferred || addEditCardVM.shouldFakeEdit()) {
                    // only need to generate accertify IDs if deleting the preferred card
                    // in order to edit and set another card as preferred
                    // OR if fake editing since that will call delete+add
                    generateAccertifyAndAuthIdsForBooking()

                    // require accertify IDs before proceeding with delete
                    bookingRepository.booking().first().reservation.let { model ->
                        if (model.accertifyTransactionId.isNullOrBlank() ||
                            model.inAuthTransactionId.isNullOrBlank()
                        ) {
                            showErrorMessageResId(navigateBack = true)
                            return@launch
                        }
                    }
                }
                val model = bookingRepository.booking().first().reservation
                val result = paymentMethodsRepository.deletePaymentMethod(
                        paymentMethodId = id,
                        accertifyId = model.accertifyTransactionId,
                        inAuthId = model.inAuthTransactionId
                ).filterTerminalValues().first()

                if (result.isSuccess) {
                    if (addEditCardVM.shouldFakeEdit()) {
                        addNewCardToProfile()
                    } else {
                        // if this was the selected payment method and user is logged in
                        // default back to preferred or next in line
                        setSelectedCardToPreferred()
                        sendEvent(
                                BookingAddEditPaymentInfoEvents.DisplayFullScreenProgressLoader(
                                        false
                                )
                        )
                        sendEvent(BookingAddEditPaymentInfoEvents.NavigateBack)
                    }
                } else {
                    TLogger.e(TAG, result.getApiError()?.message)
                    logInfo(
                            "deleteCardFromProfile",
                            "Delete Payment Card from Profile failed",
                            result.getApiError()
                    )
                    showErrorMessageResId(navigateBack = true)
                }
            }
        }
    }

    /**
     * To check whether the permission reminder needs to be shown or not
     */
    fun handleCameraPermissionReminderCheck() {
        if (addEditCardVM.needShowPermissionReminderDialog()) {
            sendEvent(BookingAddEditPaymentInfoEvents.ShowCameraPermissionReminder)
        } else {
            sendEvent(BookingAddEditPaymentInfoEvents.RequestCameraPermission)
        }
    }

    private suspend fun getProductExtras(): ProductExtrasModel? {
        if (productExtras == null) {
            productExtras = productExtrasCall.await()
        }
        return productExtras
    }

    private fun refreshCustomerPaymentMethods(loadingState: LoadingState<PaymentMethodsModel>) {
        val showSaveToggle: Boolean = loadingState.value()?.let {
            // only show save toggle if user is signed in, on add mode, with less than 10 cards
            loadingState.isSuccess && !currentState.isEditMode && it.paymentMethods.size < MAX_PAYMENT_METHODS_ALLOWED_ON_PROFILE
        } ?: false
        updateState { copy(showSaveToggle = showSaveToggle) }
    }

    /**
     * Initializes the screen in edit mode for the [paymentMethodId].
     * Looks up the card type and purpose indices based on the options stored in
     * [cardTypeCodes] and [cardPurposeCodes].
     */
    private fun initializeEditCard(paymentMethodId: String) {
        customerPaymentsModelState.currentValue.let { loadingState ->
            if (loadingState.isSuccess) {
                loadingState.value()?.paymentMethods
                        ?.firstOrNull { paymentMethodId == it.id }?.let {
                            addEditCardVM.setupEditCardData(it)

                            updateState {
                                copy(
                                        toolbarTitle = R.string.MANAGE_PROFILE_EDIT_CARD_TITLE,
                                        showSaveToggle = false,
                                        shouldSaveCard = true
                                )
                            }
                        }
            } else {
                // TERMINAL ERROR: cannot load saved payment methods - navigate back
                onFailureCallback(
                        "initializeEditCard",
                        "Consumer (User) Payment Methods failed to load",
                        loadingState.getApiError()
                )
            }
        }
    }

    /**
     * Determines if any errors are present on the relevant input fields.
     */
    private fun areInputsValid() = addEditCardVM.areInputsValid() &&
            // only care about cardholder name in Add mode
            (currentState.cardHolderNameError == null || currentState.isEditMode) &&
            // only care about cvv in Add mode
            (currentState.cvvError == null || currentState.isEditMode) &&
            // only care about card purpose if in Edit mode OR save enabled in Add mode
            (currentState.creditCardNumberError == null || currentState.isEditMode || !currentState.shouldSaveCard)

    /**
     * Generates and stores the Accertify ID and Auth ID in the BookingModel, if not already present.
     * These are used for Fraud / Risk checks of payment card information.
     * Logs error if there is no property or start date selected.
     */
    private suspend fun generateAccertifyAndAuthIdsForBooking() {
        val booking = bookingRepository.booking().first()

        when {
            booking.search.startDate == null -> {
                TLogger.e(TAG, "generateAccertifyAndAuthIds: null start date")
                showErrorMessageResId(R.string.BOOKING_SELECT_DATES_TEXT)
            }

            booking.search.area.property?.propertyCode == null -> {
                TLogger.e(TAG, "generateAccertifyAndAuthIds: null property code")
                showErrorMessageResId(R.string.BOOKING_SELECT_LOCATION_TEXT)
            }

            else -> {
                accertifyRepository.requestTransactionIDsForBookingFlow(
                        inAuthTransactionId = booking.reservation.inAuthTransactionId,
                        accertifyTransactionId = booking.reservation.accertifyTransactionId,
                        propertyMarshaCode = booking.search.area.property.propertyCode,
                        startDate = booking.search.startDate.getOrDefault(),
                        orderRevisionNumber = booking.reservation.confirmation?.orderRevisionNumber
                ).let {
                    bookingRepository.updateReservation {
                        copy(
                                inAuthTransactionId = it.first,
                                accertifyTransactionId = it.second
                        )
                    }
                    TLogger.d(
                            TAG,
                            "Accertify ID [${
                                bookingRepository.booking()
                                        .first().reservation.accertifyTransactionId
                            }] stored in BookingModel"
                    )
                }
            }
        }
    }

    /**
     * Saves the modified payment method to the user's profile.
     * Displays loading state on the done button until an error is hit.
     */
    private suspend fun editCardOnProfile() {
        val model = bookingRepository.booking().first().reservation

        val purposeCode = if (currentState.isEditMode || currentState.shouldSaveCard) {
            addEditCardVM.getCurrentCardPurposeCode().orEmpty()
        } else {
            ""
        }

        val result = addEditCardVM.editPaymentMethodLoadingState(
                purposeCode = purposeCode,
                zipCode = currentState.zipCode,
                accertifyId = model.accertifyTransactionId,
                inAuthId = model.inAuthTransactionId
        )

        if (result.isSuccess) {
            sendEvent(BookingAddEditPaymentInfoEvents.NavigateBack)
        } else {
            TLogger.e(TAG, result.getApiError()?.message)
            logInfo(
                    "editCardOnProfile",
                    "Edit Payment Card on Profile failed",
                    result.getApiError()
            )
            showErrorMessage(
                    result.getApiError()?.message.getOrDefault(
                            contentResolver.getString(R.string.CREDIT_CARD_ERROR_SAVING)
                    )
            )
        }
    }

    /**
     * Saves the new payment method to the user's profile and makes it the selected payment method.
     * Displays loading state on the done button until an error is hit.
     *
     * If this was a fake-edit scenario then this does NOT make it the selected payment method.
     */
    private suspend fun addNewCardToProfile() {
        val booking = bookingRepository.booking().first()

        val purposeCode = if (currentState.isEditMode || currentState.shouldSaveCard) {
            addEditCardVM.getCurrentCardPurposeCode().orEmpty()
        } else {
            ""
        }

        val nickName = if (currentState.isEditMode || currentState.shouldSaveCard) {
            currentState.cardNickname.orEmpty()
        } else {
            ""
        }

        val result = addEditCardVM.addPaymentMethodLoadingstate(
                purposeCode = purposeCode,
                zipCode = currentState.zipCode,
                nickname = nickName,
                accertifyId = booking.reservation.accertifyTransactionId,
                inAuthId = booking.reservation.inAuthTransactionId
        )

        if (result.isSuccess) {
            if (!currentState.isEditMode) {
                // make this new payment method the selected payment method in Add mode
                val paymentMethodId = result.value()?.paymentMethods?.firstOrNull { paymentModel ->
                    paymentModel.last4DigitCardNumber ==
                            currentState.creditCardNumber?.removeWhitespace().orEmpty()
                                    .takeLast(LAST_FOUR_DIGITS)
                }?.id
                bookingRepository.updateReservation { copy(paymentMethodId = paymentMethodId) }
            }
            sendEvent(BookingAddEditPaymentInfoEvents.NavigateBack)
        } else {
            TLogger.e(TAG, result.getApiError()?.message)
            logInfo(
                    "addNewCardToProfile",
                    "Save New Payment Card to Profile failed",
                    result.getApiError()
            )
            if (addEditCardVM.isFakeEditScenario()) {
                // remember if this Add card call failed as part of a "Fake-Edit" scenario
                addEditCardVM.didFakeEditPartiallyFail = true
            }
            showErrorMessage(
                    result.getApiError()?.message.getOrDefault(
                            contentResolver.getString(R.string.CREDIT_CARD_ERROR_SAVING)
                    )
            )
        }
    }

    /**
     * Uses a temporary card for the booking.
     * Displays loading state on the done button until an error is hit.
     */
    private suspend fun useTemporaryCardForBooking() {
        val booking = bookingRepository.booking().first()
        val propertyId = booking.propertyCode.orEmpty()
        val productPaymentMethods = booking.roomRate.getRateProductId()?.let {
            productsRepository.getProductExtras(it, propertyId)
                    .observeProducts().filterTerminalValues().first().value()
        }?.paymentInfo?.paymentMethods

        val result = paymentMethodsRepository.usePaymentMethod(
                TemporaryPaymentMethod(
                        creditCardNumber = currentState.creditCardNumber?.removeWhitespace()
                                .orEmpty(),
                        expiryDate = currentState.expirationDate.orEmpty(),
                        typeCode = addEditCardVM.getCurrentCardTypeCode().orEmpty(),
                        cardholderName = currentState.cardHolderName.orEmpty(),
                        cvv = currentState.cvv.orEmpty(),
                        zipCode = currentState.zipCode
                ),
                propertyId = booking.search.area.property?.propertyCode.orEmpty(),
                uxlMigrationStatusHeader = booking.roomRate.uxlMigrationStatusHeader,
                accertifyId = booking.reservation.accertifyTransactionId,
                inAuthId = booking.reservation.inAuthTransactionId,
                productPaymentMethods = productPaymentMethods
        ).filterTerminalValues().first()

        if (result.isSuccess) {
            val paymentMethodId = result.value()?.id
                    ?: TEMPORARY_PAYMENT_METHOD_ID // use the temporary const for the payment ID
            bookingRepository.updateReservation { copy(paymentMethodId = paymentMethodId) }

            if (!booking.reservation.isExistingReservation() || !shouldNavigateBackToTrips) {
                // regular booking flow OR full modify booking should pop back to ReviewRes
                sendEvent(BookingAddEditPaymentInfoEvents.UseTemporaryCard)
            } else {
                // modify payment flow
                modifyReservationPaymentInfo()
            }
        } else {
            TLogger.e(TAG, result.getApiError()?.message)
            logInfo(
                    "useTemporaryCardForBooking",
                    "Create Temporary Payment Card on Profile failed",
                    result.getApiError()
            )
            showErrorMessage(
                    result.getApiError()?.message.getOrDefault(
                            contentResolver.getString(R.string.CREDIT_CARD_ERROR_SAVING)
                    )
            )
        }
    }

    /**
     * If the card that was just deleted was the selected card, sets the selected
     * payment method to the user's preferred payment method, if available.
     * If not, resets the payment method ID selection to nothing.
     */
    private suspend fun setSelectedCardToPreferred() {
        val booking = bookingRepository.booking().first()
        if (booking.reservation.paymentMethodId == addEditCardVM.paymentMethodId) {
            val paymentMethodId = if (addEditCardVM.isUserSignedIn) {
                val preferredCardId = customerPaymentsModelState.currentValue.value()
                        ?.paymentMethods?.firstOrNull { it.isPreferred }?.id
                // will clear out if there is NO preferred card on the user's profile or error in fetching
                preferredCardId
            } else {
                null // will clear out selection if the user is signed out
            }
            bookingRepository.updateReservation { copy(paymentMethodId = paymentMethodId) }
        }
    }

    /**
     * Determines if the selected payment method can be used as payment,
     * and then submits request to modify an existing reservation's payment method.
     *
     * If there is an error, it displays generic error message.
     *
     * Call is enabled to take either paymentMethod
     * PaymentMethodBodyParams (eapi) OR CommerceOrderPaymentMethodInput (dtt)
     */
    private suspend fun modifyReservationPaymentInfo() {
        updateState { copy(isSaveButtonLoading = true) }
        val booking: BookingModel = bookingRepository.booking().first()
        val confirmationNumber =
                booking.reservation.confirmation?.roomReservationMetadata?.firstOrNull()?.confirmationNumber

        //Check the cart first. If no Cart or no Payment Methods on cart use Product Extras
        val isPayment: Boolean = cartsRepository.cartFlow.firstOrNull()?.paymentInfo?.paymentMethods?.firstOrNull {
            ProductPaymentMethods.ccPaymentTypes.contains(
                    it.id
            )
        }?.asPayment ?: getProductExtras()?.paymentInfo?.paymentMethods
                ?.firstOrNull { ProductPaymentMethods.ccPaymentTypes.contains(it.id) }
                ?.asPayment.getOrFalse()

        val actualPaymentMethodId = paymentMethodsRepository.temporaryPaymentMethod.first()
                ?.paymentMethods?.firstOrNull()?.id

        val modifyResponse = orderRepository.modifyTripPaymentMethod(
                booking = booking,
                isAdvancePayment = isPayment,
                paymentMethodId = actualPaymentMethodId.getOrDefault(
                        booking.reservation.paymentMethodId
                ),
        )

        if (modifyResponse.isSuccess) {
            bookingRepository.updateReservation { copy(confirmation = modifyResponse.value()) }
            paymentMethodsRepository.clearTemporaryPaymentMethod()

            sendEvent(
                    BookingAddEditPaymentInfoEvents.DisplayMessage(
                            R.string.MODIFY_BOOKING_PAYMENT_SUCCESS
                    )
            )

            // force refresh trip details
            confirmationNumber?.let { tripId ->
                tripsRepository.forceRefreshTripDetails(tripId)
                navigateToReservationDetails(tripId)
            }
        } else {
            TLogger.e(
                    TAG,
                    "Failed to modify payment info for reservation: $confirmationNumber"
            )
            logInfo(
                    "modifyReservationPaymentInfo",
                    "Modify Payment Info for Reservation failed",
                    modifyResponse.getApiError()
            )
            showErrorMessageResId()
        }
    }

    /**
     * Hides any progress loaders displaying on the button or full screen.
     * Displays the error message resource ID as a Snackbar then navigates back (if specified).
     */
    private fun showErrorMessageResId(
            @StringRes errorMsgResId: Int = R.string.API_ERROR_API_IS_DOWN_MESSAGE,
            navigateBack: Boolean = false
    ) {
        showErrorMessage(contentResolver.getString(errorMsgResId), navigateBack)
    }

    /**
     * Hides any progress loaders displaying on the button or full screen.
     * Displays the error message as a Snackbar then navigates back (if specified).
     */
    private fun showErrorMessage(errorMsg: String, navigateBack: Boolean = false) {
        updateState { copy(isSaveButtonLoading = false) }
        sendEvent(BookingAddEditPaymentInfoEvents.DisplayFullScreenProgressLoader(false))
        sendEvent(BookingAddEditPaymentInfoEvents.DisplayErrorMessage(errorMsg, navigateBack))
    }

    /**
     * Submits Booking error breadcrumb as part of an existing transaction to CrashReporter for remote tracking.
     */
    private fun logInfo(methodName: String, message: String, apiError: ApiError? = null) {
        sendEvent(BookingAddEditPaymentInfoEvents.TrackApiError(message))
        CrashReporter.logInfo(
                message = message,
                properties = mutableMapOf<String, Any>().apply {
                    this["className"] = BookingAddEditPaymentInfoViewModel::class.java.simpleName
                    this["methodName"] = methodName
                    this["errorDescription"] = message
                    this["isEditMode"] = currentState.isEditMode
                    if (!currentState.isEditMode) {
                        // in add mode -- temporary card
                        this["isTemporaryCard"] = currentState.shouldSaveCard
                    } else {
                        // in edit mode -- fake edit
                        this["isFakeEdit"] = addEditCardVM.isFakeEditScenario()
                    }
                    putAll(CrashReporter.getErrorInfo(error = apiError))
                }
        )
    }

    private suspend fun navigateToReservationDetails(tripId: String) {
        val isNewReservationDetailsEnabled = featureFlagRepository.isFlagEnabled(
                FeatureFlagEntry.MRT_NEW_RESERVATION_DETAILS
        )

        if (isNewReservationDetailsEnabled) {
            BookingAddEditPaymentInfoEvents.NavigateToReservationDetails(tripId)
        } else {
            BookingAddEditPaymentInfoEvents.NavigateToLegacyReservationDetails(tripId)
        }.run {
            sendEvent(this)
        }
    }
}
