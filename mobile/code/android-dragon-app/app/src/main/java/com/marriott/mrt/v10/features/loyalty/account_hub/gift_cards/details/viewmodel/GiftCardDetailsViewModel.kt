package com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.details.viewmodel

import android.content.SharedPreferences
import androidx.annotation.VisibleForTesting
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.bonvoy_components.core.MarriottBaseComposeViewModel
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.v10.core.persistence.SharedPreferenceConstants
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.persistence.models.gift_cards.GiftCardModel
import com.marriott.mrt.v10.core.persistence.models.gift_cards.GiftCardModelBasic
import com.marriott.mrt.v10.core.persistence.models.gift_cards.GiftCardStatus
import com.marriott.mrt.v10.core.persistence.models.gift_cards.GiftCardTransactionModel
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.repositories.giftcards.GiftCardsRepository.Companion.EMPTY_TRANSACTION_HISTORY_ERROR_MESSAGE
import com.marriott.mrt.v10.core.repositories.giftcards.GiftCardsRepository.Companion.MAX_TRANSACTIONS_PER_BATCH
import com.marriott.mrt.v10.core.repositories.giftcards.observeGiftCardTransactions
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.core.util.filterTerminalValues
import com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.ManageGiftCardActionType
import com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.details.model.GiftCardExpiredCardItem
import com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.details.model.GiftCardRedemptionStatusInfoItem
import com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.details.model.GiftCardSecurityActionItem
import com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.details.model.GiftCardSecurityControlActionType
import com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.details.model.GiftCardStatusInfoItem
import com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.details.model.GiftCardTransactionHistory
import com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.details.view.GiftCardDetailsFragmentArgs
import com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.details.viewmodel.GiftCardDetailsEvent.OnErrorShowMessage
import com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.details.viewmodel.GiftCardDetailsEvent.OnHRTAPIFailShowMessage
import com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.formatDate
import com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.mapToGiftCardItem
import com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.model.GiftCardItemStatus
import com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.model.GiftCardsApiError
import com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.usecase.GetGiftCardsUseCase
import com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.utils.GiftCardsUtils.getFormattedGiftCardAmount
import com.marriott.mrt.v10.features.loyalty.account_hub.wallet.usecase.MyGiftCardsCountUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.distinctUntilChangedBy
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Named

@HiltViewModel
class GiftCardDetailsViewModel @Inject constructor(
    private val contentResolver: MRTContentResolver,
    private val giftCardsUseCase: GetGiftCardsUseCase,
    private val userInfoRepository: UserRepository,
    private val featureFlagRepository: FeatureFlagRepository,
    private val mrtDateResolver: MRTDateResolver,
    private val analytics: GiftCardsDetailsAnalytics,
    private val myGiftCardsCountUseCase: MyGiftCardsCountUseCase,
    savedStateHandle: SavedStateHandle,
    @Named(SharedPreferenceConstants.GiftCardPrefs.NAME) private val giftCardPrefs: SharedPreferences
) : MarriottBaseComposeViewModel<GiftCardDetailsState, GiftCardDetailsEvent, GiftCardDetailsIntent>(analytics) {

    @VisibleForTesting(otherwise = VisibleForTesting.PRIVATE)
    internal val _giftCardModel = MutableStateFlow<GiftCardModel?>(null)
    private val giftCardModel: StateFlow<GiftCardModel?> = _giftCardModel
    private var autoRedeem = GiftCardDetailsFragmentArgs.fromSavedStateHandle(savedStateHandle).autoRedeem

    init {
        observeGiftCardModelFlow()
        viewModelScope.launch {
            myGiftCardsCountUseCase.markGiftCardsAsSeen()
        }
    }

    private var giftCardSerialNumber: String? = null

    companion object {
        const val REDEEM_GIFT_CARD_CONTINUE_WITH_GET_GIFT_CARD_INFO = "CONTINUE_WITH_GET_GIFT_CARD_INFO"
    }

    override fun buildInitialState() = GiftCardDetailsState()

    @Suppress("LongMethod")
    override fun processIntent(
        intent: GiftCardDetailsIntent
    ) {
        when (intent) {
            GiftCardDetailsIntent.OnNavigateBackClick -> {
                sendEvent(GiftCardDetailsEvent.OnNavigateBack())
            }

            GiftCardDetailsIntent.OnLockCardClick -> {
                giftCardModel.value?.let {
                    if (!it.isGiftCardLocked()) {
                        updateState { copy(showLockCardDialog = true) }
                    } else {
                        manageGiftCard(ManageGiftCardActionType.RESTORE)
                    }
                }
            }

            GiftCardDetailsIntent.OnReportLostClick -> {
                analytics.trackReportLostCardClicked()
                updateState { copy(showReportLostDialog = true) }
            }

            GiftCardDetailsIntent.OnRemoveCardClick -> {
                analytics.trackRemoveCardClicked()
                updateState { copy(showRemoveCardDialog = true) }
            }

            GiftCardDetailsIntent.OnRedeemGiftCardClick -> {
                analytics.trackRedeemButtonClicked()
                viewModelScope.launch {
                    if (shouldSkipRedemptionDialog()) {
                        getGiftCardInfo()
                    } else {
                        sendEvent(GiftCardDetailsEvent.NavigateToRedeemGiftCardDialogFragment)
                    }
                }
            }

            GiftCardDetailsIntent.OnViewMoreTransactionHistoryClick,
            GiftCardDetailsIntent.OnRetryTransactionHistoryClick -> {
                processTransactionAction()
            }

            GiftCardDetailsIntent.OnLockCardConfirm -> {
                updateState { copy(showLockCardDialog = false) }
                manageGiftCard(ManageGiftCardActionType.HOLD)
            }

            GiftCardDetailsIntent.OnReportLostConfirm -> {
                updateState { copy(showReportLostDialog = false) }
                reportCardAsLost()
            }

            GiftCardDetailsIntent.OnRemoveCardConfirm -> {
                updateState { copy(showRemoveCardDialog = false) }
                removeGiftCard()
            }

            GiftCardDetailsIntent.OnLockCardCancel -> {
                updateState { copy(showLockCardDialog = false) }
                revertLockToggle()
            }

            GiftCardDetailsIntent.OnReportLostCancel -> {
                updateState { copy(showReportLostDialog = false) }
            }

            GiftCardDetailsIntent.OnRemoveCardCancel -> {
                updateState { copy(showRemoveCardDialog = false) }
            }

            is GiftCardDetailsIntent.OnLockSwitchChanged -> {
                analytics.trackLockCardClicked()
                if (intent.isChecked) {
                    updateState { copy(showLockCardDialog = true) }
                } else {
                    manageGiftCard(ManageGiftCardActionType.RESTORE)
                }
            }

            is GiftCardDetailsIntent.OnToggleTransactionList -> {
                updateState {
                    copy(
                        transactionState = transactionState.copy(
                            isTransactionListVisible = intent.isTransactionListVisible
                        )
                    )
                }
            }
        }
    }

    /**
     * On tap Retry or View More on the transaction list
     */
    private fun processTransactionAction() {
        updateState {
            copy(
                transactionHistoryOffset = calculateOffset()
            )
        }
        if (currentState.transactions.size > currentState.transactionHistoryOffset) {
            // VM state has transactions, must have already made an API call
            // show the transactions present and avoid making network call
            showGiftCardTransactionsTileItems()
        } else {
            // transaction are not present in the VM state,
            // go ahead and make the network call
            giftCardModel.value?.let { model ->
                if (model.shouldShowTransactionHistory()) {
                    getTransactionHistory(model)
                }
            }
        }
    }

    private fun shouldSkipRedemptionDialog(): Boolean {
        return getCustomerId()?.let { id ->
            giftCardPrefs.getBoolean(
                SharedPreferenceConstants.GiftCardPrefs.Keys.getRedemptionDontShowAgainKey(id),
                false
            )
        } ?: false
    }

    /**
     * Get gift card information
     */
    fun getGiftCardInfo() {
        val serialNumber = giftCardSerialNumber ?: return
        setRedemptionInfoLoading(true)
        viewModelScope.launch {
            giftCardsUseCase.hrtGiftCardInfo(
                _giftCardModel.value?.cardISO.getOrDefault(),
                serialNumber = serialNumber
            ).let { loadingState ->
                when {
                    loadingState.isSuccess -> {
                        loadingState.successValue()?.let {
                            updateGiftCardStatusInfo(it.cardNumber, it.securityCode)
                        } ?: sendEvent(
                            OnErrorShowMessage(contentResolver.getString(R.string.REDEEM_GIFT_CARD_ERROR_MSG))
                        )
                    }

                    loadingState.isError -> {
                        sendEvent(OnHRTAPIFailShowMessage(R.string.REDEEM_GIFT_CARD_ERROR_MSG))
                    }
                }
                setRedemptionInfoLoading(false)
            }
        }
    }

    private fun setRedemptionInfoLoading(isLoading: Boolean) {
        val current = currentState.redemptionStatusInfoItem ?: return
        updateState { copy(redemptionStatusInfoItem = current.copy(isLoading = isLoading)) }
    }

    /**
     * Calculates the next transaction history offset.
     *
     * If there are no transactions available, the offset is reset to `0`.
     * Otherwise, the offset is advanced by `MAX_TRANSACTIONS_PER_BATCH`
     *
     * @return The updated offset used for fetching the next batch of transactions.
     */
    private fun calculateOffset(): Int = if (currentState.transactions.isEmpty()) {
        0
    } else {
        currentState.transactionHistoryOffset + MAX_TRANSACTIONS_PER_BATCH
    }

    /**
     * Checks whether the gift card tile's button is the "Retry" button.
     */
    private fun isRetryButtonClicked() = currentState.transactionState.buttonLabel == contentResolver.getString(
        R.string.DIGITAL_WALLET_GIFT_CARDS_RETRY
    )

    /**
     * Fetch specific gift card details from view gift cards API response
     * @param serialNo, gift card's serial number of type String
     */
    fun fetchGiftCardDetails(serialNo: String) = viewModelScope.launch {
        giftCardSerialNumber = serialNo
        _giftCardModel.value = giftCardsUseCase.fetchGiftCardDetails(serialNo).firstOrNull()
    }

    private suspend fun updateGiftCardStatusInfo(fullCardNumber: String?, cardPin: String?) {
        giftCardModel.firstOrNull()?.let {
            buildGiftCardDetailItems(
                giftCardModel = it,
                fullCardNumber = fullCardNumber,
                cardPin = cardPin
            )
        }
    }

    private suspend fun userEmailAddress(): String? = userInfoRepository.userEmailAddress().firstOrNull()

    private fun getCustomerId(): String? = userInfoRepository.currentCustomerId()

    /**
     * Method to proceed with the chosen gift card action after user's confirmation
     * @param actionType, of type GiftCardSecurityControlActionType
     */
    fun giftCardSecurityActionConfirmed(actionType: GiftCardSecurityControlActionType) {
        when (actionType) {
            GiftCardSecurityControlActionType.LOCK_CARD -> manageGiftCard(ManageGiftCardActionType.HOLD)
            GiftCardSecurityControlActionType.REPORT_LOST -> reportCardAsLost()
            GiftCardSecurityControlActionType.REMOVE_CARD -> removeGiftCard()
        }
    }

    fun revertLockToggle() {
        updateState { copy(isLockSwitchChecked = false) }
    }

    fun onBackButtonClicked() {
        // when user navigates back clear transactions state
        // this is to avoid showing transaction history of previously
        // access card to next card.
        updateState {
            copy(transactions = emptyList(), transactionHistoryOffset = 0)
        }
        sendEvent(GiftCardDetailsEvent.OnNavigateBack())
    }

    private fun reportCardAsLost() = viewModelScope.launch {
        giftCardModel.value?.let { cardModel ->
            val response = giftCardsUseCase.reportLostOrStolenGiftCard(
                serialNo = cardModel.serialNumber.getOrDefault(),
                cardIso = cardModel.cardISO.getOrDefault()
            )
            when (response) {
                is LoadingState.Loading -> {}
                is LoadingState.Success -> {
                    response.value()?.takeIf { it.serialNumber == cardModel.serialNumber }?.let {
                        _giftCardModel.value =
                            _giftCardModel.value?.copy(cardStatus = GiftCardStatus.ON_HOLD, hasHoldNotLost = false)
                        giftCardsUseCase.forceUpdateGiftCards(userEmailAddress().getOrDefault())
                        //if user report GC, remove the existing transaction history tile item
                        removeAllTransactionHistoryTileItems()
                    }
                }

                is LoadingState.Error -> {
                    sendEvent(
                        OnErrorShowMessage(response.error?.message.getOrDefault())
                    )
                }
            }
        }
    }

    private fun removeAllTransactionHistoryTileItems() {
        updateState {
            copy(
                transactionState = GiftCardTransactionState()
            )
        }
    }

    private fun manageGiftCard(manageCardActionType: ManageGiftCardActionType) =
        viewModelScope.launch {
            updateState { copy(skipTransactionRefresh = true) }
            var modelUpdated = false
            giftCardModel.value?.let { cardModel ->
                val response = giftCardsUseCase.manageGiftCard(
                    actionType = manageCardActionType,
                    cardISO = cardModel.cardISO.getOrDefault(),
                    serialNumber = cardModel.serialNumber.getOrDefault()
                )
                when (response) {
                    is LoadingState.Loading -> {}
                    is LoadingState.Success -> {
                        response.value()?.let { manageCard ->
                            _giftCardModel.value = mapToGiftCardModel(
                                manageCardActionType, manageCard, cardModel
                            )
                            modelUpdated = true
                            giftCardsUseCase.forceUpdateGiftCards(userEmailAddress().getOrDefault())
                        }
                    }

                    is LoadingState.Error -> {
                        revertLockToggle()
                        updateState { copy(skipTransactionRefresh = false) }
                        sendEvent(
                            OnErrorShowMessage(response.error?.message.getOrDefault())
                        )
                    }
                }
            }
            if (!modelUpdated) {
                updateState { copy(skipTransactionRefresh = false) }
            }
        }

    private fun removeGiftCard() {
        viewModelScope.launch {
            val loadingState = giftCardsUseCase.removeGiftCard(
                serialNo = giftCardModel.value?.serialNumber.getOrDefault(),
                cardIso = giftCardModel.value?.cardISO.getOrDefault()
            ).filterTerminalValues().first()

            when (loadingState) {
                is LoadingState.Loading -> {}
                is LoadingState.Success -> {
                    sendEvent(
                        GiftCardDetailsEvent.OnNavigateBack(
                            isCardRemoved = true
                        )
                    )
                }

                is LoadingState.Error -> {
                    sendEvent(
                        OnErrorShowMessage(loadingState.error?.message.getOrDefault())
                    )
                }
            }
        }
    }

    private fun observeGiftCardModelFlow() {
        viewModelScope.launch {
            giftCardModel
                .distinctUntilChangedBy { model ->
                    listOf(
                        model?.cardStatus,
                        model?.certificateBalance,
                        model?.serialNumber
                    )
                }
                .collectLatest { model ->
                    model?.let {
                        buildGiftCardDetailItems(it)
                        when {
                            currentState.skipTransactionRefresh -> {
                                updateState { copy(skipTransactionRefresh = false) }
                            }
                            it.shouldShowTransactionHistory() -> {
                                getTransactionHistory(it)
                            }
                            else -> {
                                updateState {
                                    copy(
                                        transactionState = transactionState.copy(
                                            isTransactionSectionVisible = false
                                        )
                                    )
                                }
                            }
                        }
                        if (autoRedeem) {
                            autoRedeem = false
                            processIntent(GiftCardDetailsIntent.OnRedeemGiftCardClick)
                        }
                    }
                }
        }
    }

    private suspend fun buildGiftCardDetailItems(
        giftCardModel: GiftCardModel,
        fullCardNumber: String? = null,
        cardPin: String? = null
    ) {
        val giftCardItem = giftCardModel.mapToGiftCardItem(mrtDateResolver)
        giftCardItem.also { giftCard ->
            updateState {
                copy(
                    giftCardItem = giftCard,
                )
            }
        }

        buildGiftCardSecurityControls(fullCardNumber, cardPin)
    }

    private suspend fun buildGiftCardSecurityControls(fullCardNumber: String?, cardPin: String?) {
        val giftcard = currentState.giftCardItem ?: return
        when (giftcard.status) {
            GiftCardItemStatus.ReportedLost -> buildReportedLostState()
            GiftCardItemStatus.Expired -> buildExpiredState(giftcard.expirationDate.orEmpty())
            GiftCardItemStatus.Locked -> buildLockedCardActions()
            GiftCardItemStatus.Available,
            GiftCardItemStatus.NoBalance,
            GiftCardItemStatus.ExpiringSoon -> buildAvailableState(
                fullCardNumber = fullCardNumber,
                cardPin = cardPin,
                includeRemove = true
            )
            GiftCardItemStatus.Unknown -> updateState {
                copy(
                    statusInfo = null,
                    redemptionStatusInfoItem = null,
                    securityActions = emptyList(),
                    backgroundColor = R.color.base_background
                )
            }
        }
    }

    private fun buildReportedLostState() {
        updateState {
            copy(
                backgroundColor = R.color.content_background,
                statusInfo = GiftCardStatusInfoItem(
                    iconResId = R.drawable.alert_icon,
                    messageResId = R.string.GIFT_CARD_REPORTED_LOST_INFO_MESSAGE
                ),
                securityActions = listOf(),
                redemptionStatusInfoItem = null
            )
        }
    }

    private fun buildExpiredState(formattedExpirationDate: String) {
        updateState {
            copy(
                expiredCardItem = GiftCardExpiredCardItem(expirationDate = formattedExpirationDate),
                securityActions = listOf(buildRemoveActionItem(showDivider = false)),
                redemptionStatusInfoItem = null
            )
        }
    }

    private suspend fun buildAvailableState(
        fullCardNumber: String?,
        cardPin: String?,
        includeRemove: Boolean
    ) {
        val actions = buildActiveCardActions(includeRemove = includeRemove)
        val redemptionStatus = buildRedemptionStatusInfo(fullCardNumber, cardPin)
        updateState {
            copy(
                statusInfo = null,
                redemptionStatusInfoItem = redemptionStatus,
                securityActions = actions,
                backgroundColor = R.color.base_background
            )
        }
    }

    private fun buildRedemptionStatusInfo(
        fullCardNumber: String?,
        cardPin: String?
    ) = GiftCardRedemptionStatusInfoItem(
        fullCardNumber = fullCardNumber,
        pin = cardPin
    )

    private suspend fun buildActiveCardActions(includeRemove: Boolean): List<GiftCardSecurityActionItem> {
        val actions = mutableListOf<GiftCardSecurityActionItem>()
        if (featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MRT_LOYALTY_GIFT_CARD_LOCK_FEATURE_ENABLED)) {
            actions += GiftCardSecurityActionItem(
                type = GiftCardSecurityControlActionType.LOCK_CARD,
                title = contentResolver.getString(R.string.GIFT_CARD_LOCK_CARD_ACTION),
                startIconResId = R.drawable.ic_lock_10,
                isSwitchVisible = true,
                isSwitchChecked = false,
                shouldDividerVisible = true
            )
        }
        actions += GiftCardSecurityActionItem(
            type = GiftCardSecurityControlActionType.REPORT_LOST,
            title = contentResolver.getString(R.string.GIFT_CARD_REPORT_LOST_ACTION),
            startIconResId = R.drawable.ic_alert_large_10,
            endIconResId = R.drawable.ic_arrow_right_10,
            shouldDividerVisible = true
        )
        if (includeRemove) {
            actions += buildRemoveActionItem(showDivider = true)
        }
        return actions
    }

    private fun buildRemoveActionItem(showDivider: Boolean) = GiftCardSecurityActionItem(
        type = GiftCardSecurityControlActionType.REMOVE_CARD,
        title = contentResolver.getString(R.string.GIFT_CARD_REMOVE_CARD_ACTION),
        startIconResId = R.drawable.ic_delete_10,
        endIconResId = R.drawable.ic_arrow_right_10,
        shouldDividerVisible = showDivider
    )

    private suspend fun buildLockedCardActions() {
        val lockEnabled = featureFlagRepository.isFlagEnabled(
            FeatureFlagEntry.MRT_LOYALTY_GIFT_CARD_LOCK_FEATURE_ENABLED
        )

        // Show InfoTile with locked card warning
        updateState {
            copy(
                statusInfo = GiftCardStatusInfoItem(
                    iconResId = R.drawable.alert_icon,
                    messageResId = R.string.GIFT_CARD_LOCKED_WARNING_MESSAGE
                ),
                securityActions = if (lockEnabled) {
                    listOf(
                        GiftCardSecurityActionItem(
                            type = GiftCardSecurityControlActionType.LOCK_CARD,
                            title = contentResolver.getString(
                                R.string.GIFT_CARD_LOCK_CARD_ACTION
                            ),
                            startIconResId = R.drawable.ic_lock_10,
                            isSwitchVisible = true,
                            isSwitchChecked = true,
                            shouldDividerVisible = false
                        )
                    )
                } else {
                    emptyList()
                },
                isLockSwitchChecked = true,
                redemptionStatusInfoItem = null
            )
        }
    }

    private fun getTransactionHistory(giftCardModel: GiftCardModel) {
        viewModelScope.launch {
            // show transaction skeleton
            updateState {
                copy(
                    transactionState = transactionState.copy(
                        isLoading = true,
                        isTransactionSectionVisible = true
                    )
                )
            }

            // fetch transaction history
            val transactionsLoadingState = giftCardsUseCase.giftCardTransactionHistory(
                cardISO = giftCardModel.cardISO.getOrDefault(),
                serialNumber = giftCardModel.serialNumber.getOrDefault(),
                offset = currentState.transactionHistoryOffset
            ).observeGiftCardTransactions().filterTerminalValues()
                .distinctUntilChanged()
                .first()
            when (transactionsLoadingState) {
                is LoadingState.Loading -> {}
                is LoadingState.Success -> {
                    // if successful, create transaction tile items and show them
                    onGetTransactionSuccess(transactionsLoadingState.value())
                }

                is LoadingState.Error -> {
                    // hide transaction skeleton
                    updateState {
                        copy(
                            transactionState = transactionState.copy(
                                isLoading = false
                            )
                        )
                    }
                    // if transaction history API failed, remove the existing
                    // transaction history tile item
                    transactionsLoadingState.error?.let {
                        // if multiples of 10 transactions (10/20/30 etc.)
                        // are already received and there are no more transactions
                        // should hide "View More" and show "You've reached end of transaction history."
                        if (currentState.transactionHistoryOffset >= MAX_TRANSACTIONS_PER_BATCH &&
                            currentState.transactionHistoryOffset % MAX_TRANSACTIONS_PER_BATCH == 0 &&
                            it.message.equals(EMPTY_TRANSACTION_HISTORY_ERROR_MESSAGE)
                        ) {
                            // display end of transaction history, clear action button if any
                            updateState {
                                copy(
                                    transactionState = transactionState.copy(
                                        buttonLabel = null,
                                        endOfTransactionsMessage = contentResolver.getString(
                                            R.string
                                                .DIGITAL_WALLET_GIFT_CARD_END_OF_TRANSACTIONS_MESSAGE
                                        )
                                    )
                                )
                            }
                        } else {
                            onGetTransactionsError(
                                it.message.getOrDefault()
                            )
                        }
                    }
                }
            }
        }
    }

    private fun onGetTransactionSuccess(model: List<GiftCardTransactionModel>?) {
        model?.let {
            updateState {
                val offset = transactionHistoryOffset
                copy(
                    transactions = if (offset == 0) it else transactions + it,
                    transactionState = transactionState.copy(
                        isLoading = false
                    )
                )
            }

            showGiftCardTransactionsTileItems()
        }
    }

    private fun showGiftCardTransactionsTileItems() {
        val newTransactions = getDisplayTransactions()

        // Footer (View More / End Message)
        val hasMore =
            currentState.transactions.size - currentState.transactionHistoryOffset >= MAX_TRANSACTIONS_PER_BATCH
        if (hasMore) {
            // add transaction view more, clear end message tile if any
            updateState {
                copy(
                    transactionState = transactionState.copy(
                        transactionList = newTransactions,
                        buttonLabel = contentResolver.getString(
                            R.string.DIGITAL_WALLET_GIFT_CARD_TRANSACTIONS_VIEW_MORE
                        ),
                        endOfTransactionsMessage = null
                    )
                )
            }
        } else {
            // display end of message in the transaction history list, clear action button if any
            if (currentState.transactionHistoryOffset > 0) {
                updateState {
                    copy(
                        transactionState = transactionState.copy(
                            transactionList = newTransactions,
                            buttonLabel = null,
                            endOfTransactionsMessage = contentResolver.getString(
                                R.string.DIGITAL_WALLET_GIFT_CARD_END_OF_TRANSACTIONS_MESSAGE
                            )
                        )
                    )
                }
            } else {
                updateState {
                    copy(
                        transactionState = transactionState.copy(
                            transactionList = newTransactions
                        )
                    )
                }
            }
        }
    }

    /**
     * Get the displayed gift card transaction history by appending the next batch
     * of transactions.
     *
     * If previous transaction tiles exist, adding the next batch. Otherwise, the initial batch
     * of transactions is displayed. It also ensures that already displayed transactions
     * are not reloaded by dropping them from the current state based on the pagination offset.
     */
    private fun getDisplayTransactions(): List<GiftCardTransactionHistory> {
        val offset = currentState.transactionHistoryOffset

        return if (offset == 0) {
            currentState.transactions
                .take(MAX_TRANSACTIONS_PER_BATCH)
                .toTransactionTileItems()
        } else {
            val prevTransactions = currentState.transactionState.transactionList
            if (prevTransactions.isNotEmpty()) {
                prevTransactions + currentState.transactions
                    .drop(offset)
                    .take(MAX_TRANSACTIONS_PER_BATCH)
                    .toTransactionTileItems()
            } else {
                currentState.transactions
                    .take(offset + MAX_TRANSACTIONS_PER_BATCH)
                    .toTransactionTileItems()
            }
        }
    }

    private fun onGetTransactionsError(error: String) {
        when {
            // Case when the Offset value is more than 0 and network error occurs
            currentState.transactionHistoryOffset > 0 -> {
                sendEvent(
                    OnErrorShowMessage(
                        error
                    )
                )
            }

            // Case when user navigates to Gift card details page for the first time & clicks on retry to fetch transactions.
            currentState.transactionHistoryOffset == 0 && isRetryButtonClicked() -> {
                sendEvent(
                    OnErrorShowMessage(
                        contentResolver.getString(
                            R.string.REDEEM_GIFT_CARD_ERROR_MSG
                        )
                    )
                )
            }

            else -> {
                updateState {
                    copy(
                        transactions = emptyList(),
                        transactionHistoryOffset = 0,
                        transactionState = transactionState.copy(
                            // clear transaction list
                            transactionList = emptyList(),
                            apiError = GiftCardsApiError(
                                buttonLabel = contentResolver.getString(
                                    R.string.DIGITAL_WALLET_GIFT_CARDS_RETRY
                                ),
                                errorMessage = contentResolver.getString(
                                    R.string.DIGITAL_WALLET_GIFT_CARDS_API_ERROR_RETRY_AGAIN
                                ),
                            )
                        ),
                    )
                }
            }
        }
    }

    private fun List<GiftCardTransactionModel>.toTransactionTileItems(): List<GiftCardTransactionHistory> =
        this.map { item ->
            val formattedDate = formatDate(
                expirationDate = item.transactionLocalDate,
                mrtDateResolver = mrtDateResolver,
            )
            val transactionAmount = item.amount
                .trim()
                .toDoubleOrNull()

            // if transaction amount is being received in proper number format go ahead
            // and format otherwise show as is on gift card details page.
            val formattedTransactionAmount = transactionAmount?.let {
                getFormattedGiftCardAmount(
                    currencyCode = _giftCardModel.value?.cardCurrency.getOrDefault(),
                    giftCardAmount = it,
                    isPlusSignRequired = true,
                    contentResolver = contentResolver
                )
            } ?: item.amount
            GiftCardTransactionHistory(
                transactionDate = formattedDate.getOrDefault(),
                transactionStoreName = item.storeName.getOrDefault(),
                transactionAmount = formattedTransactionAmount,
                transactionSectionId = item.position
            )
        }

    private fun mapToGiftCardModel(
        manageCardActionType: ManageGiftCardActionType,
        manageCard: GiftCardModelBasic,
        existingCard: GiftCardModel
    ) = existingCard.copy(
        cardISO = manageCard.cardISO ?: existingCard.cardISO,
        cardStatus = if (manageCardActionType == ManageGiftCardActionType.HOLD) GiftCardStatus.ON_HOLD else GiftCardStatus.ACTIVE,
        hasHoldNotLost = if (manageCardActionType == ManageGiftCardActionType.HOLD) true else null,
        certificateBalance = manageCard.certificateBalance ?: existingCard.certificateBalance,
        certificateExpirationDate = existingCard.certificateExpirationDate,
        serialNumber = manageCard.serialNumber ?: existingCard.serialNumber
    )
}
