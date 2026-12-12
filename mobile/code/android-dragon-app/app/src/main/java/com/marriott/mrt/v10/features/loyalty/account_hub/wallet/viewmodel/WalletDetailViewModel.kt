package com.marriott.mrt.v10.features.loyalty.account_hub.wallet.viewmodel

import androidx.lifecycle.viewModelScope
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.bonvoy_components.core.MarriottBaseComposeViewModel
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.AccountHub
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.PROPERTY_TIMER_USER_INFO
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.PROPERTY_TIMER_USER_REWARDS
import com.marriott.mrt.v10.core.crash_reporting.addTransactionTimerProperty
import com.marriott.mrt.v10.core.persistence.models.config.getFullMobileNativeAppLink
import com.marriott.mrt.v10.core.persistence.models.gift_cards.GiftCardsModel
import com.marriott.mrt.v10.core.persistence.models.user.UserInfoModel
import com.marriott.mrt.v10.core.persistence.models.user.UserRewardsModel
import com.marriott.mrt.v10.core.repositories.MRTCustomerModelState
import com.marriott.mrt.v10.core.repositories.config.ConfigRepository
import com.marriott.mrt.v10.core.repositories.giftcards.observeGiftCards
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.repositories.user.observeUser
import com.marriott.mrt.v10.core.util.RewardLevelTypes.getRewardsLevel
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.core.util.filterSuccessfulValues
import com.marriott.mrt.v10.features.discovery.utils.DiscoverConstants
import com.marriott.mrt.v10.features.loyalty.account_hub.common.AccountHubUtils
import com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.mapToGiftCardItem
import com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.model.GiftCardItemStatus
import com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.usecase.CheckForNewGiftCardsUseCase
import com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.usecase.GetGiftCardsUseCase
import com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.utils.GiftCardsUtils
import com.marriott.mrt.v10.features.loyalty.account_hub.viewModel.adapter_model.WalletRewardsItem
import com.marriott.mrt.v10.features.loyalty.account_hub.wallet.mapToWalletRewardsItem
import com.marriott.mrt.v10.features.loyalty.account_hub.wallet.mapToWalletRewardsItemFlow
import com.marriott.mrt.v10.features.loyalty.account_hub.wallet.model.WalletDetailEvents
import com.marriott.mrt.v10.features.loyalty.account_hub.wallet.model.WalletDetailIntent
import com.marriott.mrt.v10.features.loyalty.account_hub.wallet.model.WalletDetailState
import com.marriott.mrt.v10.features.loyalty.account_hub.wallet.model.WalletGiftCardItem
import com.marriott.mrt.v10.features.loyalty.account_hub.wallet.model.WalletMemberCardItem
import com.marriott.mrt.v10.features.loyalty.account_hub.wallet.model.WalletMoreBottomSheetItem
import com.marriott.mrt.v10.features.loyalty.account_hub.wallet.sortedForWalletCarousel
import com.marriott.mrt.v10.features.loyalty.account_hub.wallet.toWalletRewardsItemStatus
import com.marriott.mrt.v10.features.loyalty.account_hub.wallet.usecase.MyGiftCardsCountUseCase
import com.marriott.mrt.v10.features.loyalty.account_hub.wallet.usecase.MyPaymentsCountUseCase
import com.marriott.mrt.v10.features.loyalty.account_hub.wallet.usecase.MyRewardsCountUseCase
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.cobrand.CoBrandLoyaltyOfferItemsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class WalletDetailViewModel @Inject constructor(
    private val configRepository: ConfigRepository,
    private val contentResolver: MRTContentResolver,
    userRepository: UserRepository,
    private val authManager: AuthManager,
    private val mrtDateResolver: MRTDateResolver,
    private val myRewardsCountUseCase: MyRewardsCountUseCase,
    private val myGiftCardsCountUseCase: MyGiftCardsCountUseCase,
    private val myPaymentsCountUseCase: MyPaymentsCountUseCase,
    private val getGiftCardsUseCase: GetGiftCardsUseCase,
    private val checkForNewGiftCardsUseCase: CheckForNewGiftCardsUseCase,
    private val coBrandLoyaltyOfferItemsUseCase: CoBrandLoyaltyOfferItemsUseCase,
    private val analytics: WalletDetailAnalytics,
) : MarriottBaseComposeViewModel<WalletDetailState, WalletDetailEvents, WalletDetailIntent>(analytics) {

    private val userRewardsModelState = userRepository.rewards
        .observeUser()
        .addTransactionTimerProperty(
            transactionTag = AccountHub.TRANSACTION,
            timerPropertyKey = PROPERTY_TIMER_USER_REWARDS,
        )
        .filter { it.isSuccess && authManager.customerIdOrEmpty.isNotEmpty() }
        .map(LoadingState<UserRewardsModel>::value)

    private val userInfoModelState = userRepository.userInfo
        .observeUser()
        .addTransactionTimerProperty(
            transactionTag = AccountHub.TRANSACTION,
            timerPropertyKey = PROPERTY_TIMER_USER_INFO,
        )
        .filter { it.isSuccess && authManager.customerIdOrEmpty.isNotEmpty() }
        .map(LoadingState<UserInfoModel>::value)

    @OptIn(ExperimentalCoroutinesApi::class)
    private val giftCardsFlow = getGiftCardsUseCase()
        .flatMapLatest(MRTCustomerModelState<GiftCardsModel>::observeGiftCards)
        .filterSuccessfulValues()
        .map { giftCardsModel ->
            GiftCardsUtils.getAvailableGiftCardsExcludingStoredValueAndCancelledCards(giftCardsModel.giftCards)
                .sortedForWalletCarousel(mrtDateResolver)
                .mapToGiftCardItem(mrtDateResolver)
                .filter { item ->
                    item.status == GiftCardItemStatus.Available ||
                        item.status == GiftCardItemStatus.ExpiringSoon
                }
        }
        .onStart { emit(emptyList()) }

    init {
        loadHeaderCardsInfo()
        observeActionListItems()
        loadCoBrandLoyaltyOffer()
        checkForNewGiftCardsAndPromptUser()
    }

    override fun buildInitialState() = WalletDetailState()

    override fun processIntent(intent: WalletDetailIntent) {
        when (intent) {
            WalletDetailIntent.OnNavigateBackClick -> sendEvent(WalletDetailEvents.OnNavigateBackClick)
            is WalletDetailIntent.OnMoreButtonSheetItemClick -> handleMoreButtonSheetItemClick(intent.item)
            WalletDetailIntent.OnMemberCardClick -> {
                analytics.trackMemberCardClick()
                handleShowQrCode()
            }

            WalletDetailIntent.OnShowQrCodeClick -> {
                analytics.trackQrCodeClick()
                handleShowQrCode()
            }

            is WalletDetailIntent.OnNavigateToWeb -> sendEvent(WalletDetailEvents.OpenWeb(intent.url))
            is WalletDetailIntent.OnRedemptionGiftCardClick -> handleOnRedemptionGiftCardClick(intent.item)
            is WalletDetailIntent.KeyActions -> handleKeyActions(intent)
            WalletDetailIntent.OnMoreOptionsClick -> analytics.trackMoreOptionsClick()
            is WalletDetailIntent.OnNavigateToGiftCardDetails -> handleOnNavigateToGiftCardDetailsClick(intent.item)
        }
    }

    private fun loadHeaderCardsInfo() {
        viewModelScope.launch {
            combine(
                userRewardsModelState,
                userInfoModelState,
            ) { userRewards, userInfo ->
                WalletMemberCardItem(
                    cardNumber = userRewards?.rewardsNumber.orEmpty(),
                    points = userRewards?.availablePoints.getOrDefault(),
                    userName = userInfo?.run { AccountHubUtils.userNameFormat(this) }.orEmpty(),
                    level = getRewardsLevel(currentLevel = userRewards?.currentLevelType),
                )
            }.collectLatest {
                updateState { copy(memberCard = it) }
            }
        }
        viewModelScope.launch {
            combine(
                userRewardsModelState,
                giftCardsFlow,
            ) { userRewards, giftCards ->
                val level = getRewardsLevel(currentLevel = userRewards?.currentLevelType)
                giftCards.map {
                    WalletGiftCardItem(
                        giftCard = it,
                        level = level,
                    )
                }
            }.collectLatest {
                updateState { copy(giftCards = it) }
            }
        }
    }

    private fun observeActionListItems() {
        viewModelScope.launch {
            myRewardsCountUseCase()
                .map(Triple<Boolean, Int, Int>::mapToWalletRewardsItem)
                .collectLatest { rewards ->
                    updateState { copy(rewardsItem = rewards) }
                }
        }
        viewModelScope.launch {
            myGiftCardsCountUseCase()
                .mapToWalletRewardsItemFlow(mrtDateResolver)
                .collectLatest { giftCards ->
                    updateState { copy(giftCardsItem = giftCards) }
                }
        }
        viewModelScope.launch {
            myPaymentsCountUseCase().map {
                WalletRewardsItem(
                    total = it.paymentMethods.size.toString(),
                    status = it.paymentMethods.toWalletRewardsItemStatus(),
                )
            }.collectLatest { payments ->
                updateState { copy(paymentsItem = payments) }
            }
        }
    }

    private fun handleMoreButtonSheetItemClick(item: WalletMoreBottomSheetItem) {
        viewModelScope.launch {
            val url = when (item) {
                WalletMoreBottomSheetItem.Redeem -> DiscoverConstants.DEEPLINK_LOYALTY_REDEEM
                WalletMoreBottomSheetItem.Earn -> DiscoverConstants.DEEPLINK_LOYALTY_EARN
                else -> configRepository.config().first().getFullMobileNativeAppLink(
                    key = item.key,
                    contentResolver = contentResolver,
                )
            }
            sendEvent(WalletDetailEvents.OpenWeb(url))
        }

        analytics.trackMoreOptionsItemClick(item)
    }

    private fun handleKeyActions(intent: WalletDetailIntent.KeyActions) {
        when (intent) {
            WalletDetailIntent.KeyActions.OnRewardsClick -> handleOnAwardsClick()
            WalletDetailIntent.KeyActions.OnGiftCardsClick -> handleOnGiftCardsClick()
            WalletDetailIntent.KeyActions.OnPaymentsClick -> sendEvent(WalletDetailEvents.OnPaymentsClick)
            WalletDetailIntent.KeyActions.OnActivitiesClick -> sendEvent(WalletDetailEvents.OnActivitiesClick)
        }

        analytics.trackKeyActionListItemClick(intent)
    }

    private fun handleOnAwardsClick() {
        sendEvent(WalletDetailEvents.OnRewardsClick)

        updateState {
            copy(
                rewardsItem = rewardsItem?.copy(
                    status = myRewardsCountUseCase.saveMyAwards(
                        currentStatus = rewardsItem.status,
                    )
                ),
            )
        }
    }

    private fun handleShowQrCode() {
        sendEvent(WalletDetailEvents.OnShowQrCodeClick)
    }

    private fun handleOnGiftCardsClick() {
        viewModelScope.launch {
            myGiftCardsCountUseCase.markGiftCardsAsSeen()
        }
        sendEvent(WalletDetailEvents.OnGiftCardsClick)
    }

    private fun handleOnRedemptionGiftCardClick(item: WalletGiftCardItem) {
        item.giftCard.serialNumber?.let { cardNumber ->
            sendEvent(WalletDetailEvents.NavigateToGiftCardDetails(cardNumber, autoRedeem = true))
        }
    }

    private fun handleOnNavigateToGiftCardDetailsClick(item: WalletGiftCardItem) {
        item.giftCard.serialNumber?.let { cardNumber ->
            sendEvent(WalletDetailEvents.NavigateToGiftCardDetails(cardNumber, autoRedeem = false))
        }
    }

    private fun loadCoBrandLoyaltyOffer() {
        viewModelScope.launch {
            val items = coBrandLoyaltyOfferItemsUseCase(analytics)
            updateState {
                copy(coBrandLoyaltyOfferItems = items.orEmpty())
            }
        }
    }

    private fun checkForNewGiftCardsAndPromptUser() {
        viewModelScope.launch {
            authManager.customerIdFlow.collectLatest { customerId ->
                if (customerId.isNotEmpty()) {
                    checkForNewGiftCardsUseCase()?.let { result ->
                        sendEvent(
                            WalletDetailEvents.NavigateToGiftCardFulfillmentFragment(
                                newGiftCard = result.cardToShow
                            )
                        )
                        getGiftCardsUseCase.markGiftCardsAsSeen(result.cardsToMarkAsSeen)
                        getGiftCardsUseCase.forceUpdateGiftCards(result.emailAddress)
                    }
                }
            }
        }
    }
}
