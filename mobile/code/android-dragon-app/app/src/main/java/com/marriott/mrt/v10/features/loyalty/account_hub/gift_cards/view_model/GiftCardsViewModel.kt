package com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.view_model

import android.content.res.Resources
import androidx.lifecycle.viewModelScope
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.bonvoy_components.core.MarriottBaseComposeViewModel
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.v10.core.persistence.models.gift_cards.GiftCardAemFaqItemModel
import com.marriott.mrt.v10.core.repositories.giftcards.observeGiftCardAemFaqs
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.core.util.filterTerminalValues
import com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.mapToGiftCardItem
import com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.model.GiftCardItemStatus
import com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.model.GiftCardsApiError
import com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.model.GiftCardsFAQHeader
import com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.model.GiftCardsFAQsTileItem
import com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.model.GiftCardsPurchaseGiftCard
import com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.usecase.CheckForNewGiftCardsUseCase
import com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.usecase.GetGiftCardsUseCase
import com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.utils.GiftCardsUtils
import com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.view_model.GiftCardsEvent.NavigateToWebView
import com.marriott.mrt.v10.features.loyalty.account_hub.wallet.sortedForWalletCarousel
import com.marriott.mrt.v10.features.loyalty.account_hub.wallet.usecase.MyGiftCardsCountUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import javax.inject.Inject

private const val GIFT_CARDS_FAQ_URL = "https://help.marriott.com/s/article/purchase-marriott-gift-cards"
private const val GIFT_CARDS_PURCHASE_GIFT_CARD_URL = "https://gifts.marriott.com"

@HiltViewModel
class GiftCardsViewModel @Inject constructor(
    private val giftCardsUseCase: GetGiftCardsUseCase,
    private val checkForNewGiftCardsUseCase: CheckForNewGiftCardsUseCase,
    private val myGiftCardsCountUseCase: MyGiftCardsCountUseCase,
    private val contentResolver: MRTContentResolver,
    private val mrtDateResolver: MRTDateResolver,
    private val userInfoRepository: UserRepository,
    private val analytics: GiftCardsAnalytics,
    private val authManager: AuthManager
) : MarriottBaseComposeViewModel<GiftCardsState, GiftCardsEvent, GiftCardsIntent>(analytics) {
    private var shouldForceUpdateOnce = true

    init {
        viewModelScope.launch {
            buildPurchaseGiftCardSection()
            buildFaqsSection()
        }
        viewModelScope.launch {
            userInfoRepository.userEmailAddress().collectLatest { email ->
                updateState {
                    copy(
                        hasEmailSetup = email != null && email.isNotEmpty()
                    )
                }
            }
        }
        viewModelScope.launch {
            authManager.customerIdFlow.collectLatest { customerId ->
                if (customerId.isNotEmpty()) {
                    checkForNewGiftCardsAndPromptUser()
                }
            }
        }
    }

    override fun buildInitialState(): GiftCardsState = GiftCardsState()

    override fun processIntent(intent: GiftCardsIntent) {
        when (intent) {
            GiftCardsIntent.OnNavigateBackClick -> sendEvent(GiftCardsEvent.OnBackClicked)
            is GiftCardsIntent.OnNavigateToWeb -> sendEvent(NavigateToWebView(intent.url))
            is GiftCardsIntent.OnGiftCardClick -> handleOnGiftCardClick(intent.cardNumber)
            is GiftCardsIntent.OnAddGiftCardClick -> addGiftCard(intent.isIcon)
            GiftCardsIntent.OnPurchaseGiftCardClick -> onPurchaseGiftCardItemClicked()
            GiftCardsIntent.OnFAQHeaderClick -> onFAQHeaderClick()
            is GiftCardsIntent.OnFAQTileClick -> analytics.trackFaqClick()
            GiftCardsIntent.OnToggleUnavailableCards -> toggleUnavailableCards()
            is GiftCardsIntent.OnSetupEmailClick -> sendEvent(GiftCardsEvent.NavigateToSetupEmail)
            GiftCardsIntent.OnRetryButtonClick -> onRetryButtonClick()
        }
    }

    private fun onRetryButtonClick() {
        // clear error content
        updateState {
            copy(apiError = null)
        }
        viewModelScope.launch {
            giftCardsUseCase.forceUpdateGiftCards(userEmailAddress().getOrDefault())
        }
    }

    private fun toggleUnavailableCards() {
        updateState {
            copy(isUnavailableCardsExpanded = !isUnavailableCardsExpanded)
        }
        analytics.trackHideOrUnhideClick()
    }

    private fun handleOnGiftCardClick(cardNumber: String) {
        sendEvent(GiftCardsEvent.NavigateToGiftCardDetailsPage(giftCardNumber = cardNumber))
        analytics.trackCardCoverClick()
    }

    private fun addGiftCard(isIcon: Boolean) {
        sendEvent(GiftCardsEvent.NavigateToAddCard)

        if (isIcon) {
            analytics.trackAddACardIconClick()
        } else {
            analytics.trackAddACardButtonClick()
        }
    }

    private fun onPurchaseGiftCardItemClicked() {
        sendEvent(NavigateToWebView(GIFT_CARDS_PURCHASE_GIFT_CARD_URL))
        analytics.trackPurchaseCardClick()
    }

    private fun onFAQHeaderClick() {
        sendEvent(NavigateToWebView(GIFT_CARDS_FAQ_URL))
        analytics.trackFaqClick()
    }

    /**
     * Builds and observes the gift cards list, updating the UI state accordingly.
     *
     * This function launches a coroutine in [viewModelScope] that:
     * - Optionally forces an update of gift cards.
     * - Observes gift cards loading state.
     * - Handles success and error states appropriately.
     * - Triggers a one-time force refresh when the screen is opened via deep link
     *   or when a gift card number is provided.
     * - Handles navigation/fulfillment logic for the provided gift card number
     *   after the initial successful load.
     *
     * @param giftCardNumber Optional gift card number used for fulfillment or navigation.
     * @param isFromDeeplink Indicates whether the screen was opened via a deep link.
     */
    fun buildGiftCardsItem(giftCardNumber: String, isFromDeeplink: Boolean) =
        viewModelScope.launch {
            val email = userEmailAddress().getOrDefault()
            giftCardsUseCase.viewGiftCards(email)
                .onEach { myGiftCardsCountUseCase.markGiftCardsAsSeen() }
                .collectLatest { loadingState ->
                    when (loadingState) {
                        is LoadingState.Success -> {
                            val giftCards = GiftCardsUtils
                                .getAvailableGiftCardsExcludingStoredValueAndCancelledCards(
                                    loadingState.value.giftCards
                                )
                                .sortedForWalletCarousel(mrtDateResolver)
                                .mapToGiftCardItem(mrtDateResolver)
                                .filter { item ->
                                    item.status != GiftCardItemStatus.Unknown
                                }

                            updateState {
                                copy(
                                    giftCards = giftCards
                                )
                            }

                            // Trigger a one-time refresh when the screen is launched via deep link or through bottom-sheet
                            if (shouldForceUpdateOnce && (isFromDeeplink || giftCardNumber.isNotEmpty())) {
                                shouldForceUpdateOnce = false
                                giftCardsUseCase.forceUpdateGiftCards(email)
                                onReceivingGiftCardNumberInArguments(
                                    giftCardNumber,
                                    isFromDeeplink
                                )
                            }
                        }

                        is LoadingState.Error -> {
                            showRetryItems()
                            hideRightButton(isHidden = false)
                        }

                        is LoadingState.Loading -> {
                            // Optionally show loading indicator
                        }
                    }
                }
        }

    /**
     * Navigates to the gift card details page unless the screen was opened via a deep link.
     */
    private fun onReceivingGiftCardNumberInArguments(
        giftCardNumber: String,
        isFromDeepLink: Boolean
    ) {
        if (!isFromDeepLink) {
            sendEvent(GiftCardsEvent.NavigateToGiftCardDetailsPage(giftCardNumber))
        }
    }

    /**
     * Builds the FAQ section by fetching FAQ data from AEM and staging
     * [GiftCardsFAQsTileItem] items for Compose rendering.
     */
    private fun buildFaqsSection() = viewModelScope.launch {
        // Show loading
        updateState {
            copy(
                isLoading = true
            )
        }

        try {
            val loadingState = giftCardsUseCase.getGiftCardFaqs()
                .observeGiftCardAemFaqs()
                .filterTerminalValues()
                .first()

            when {
                loadingState.isSuccess -> {
                    val faqs = loadingState.successValue().orEmpty()
                    if (faqs.isNotEmpty()) {
                        updateState {
                            copy(
                                fAQHeader = buildFaqHeader(),
                                faqs = buildFAQs(faqs),
                                isLoading = false
                            )
                        }
                    }
                }

                loadingState.isError -> {
                    // FAQ fetch failed, show faq header only
                    updateState {
                        copy(
                            fAQHeader = buildFaqHeader(true),
                            isLoading = false
                        )
                    }
                }
            }
        } catch (_: Exception) {
            // Silently handle FAQ fetch failures
            updateState {
                copy(
                    fAQHeader = buildFaqHeader(true),
                    isLoading = false
                )
            }
        }
    }

    /**
     * 1. Hide header nav bar top right add (+) button if giftCards are empty
     * 2. Show header nav bar top right add (+) button if giftCards are available
     * 3. Show header nav bar top right add (+) button if API gets failed
     */
    private fun hideRightButton(isHidden: Boolean) {
        updateState {
            copy(hideRightButton = isHidden)
        }
    }

    private suspend fun userEmailAddress(): String? = userInfoRepository.userEmailAddress().firstOrNull()

    /**
     * Show retry items when the gift card list fetch fails.
     * Clears the gift-card and shop positions and stages a purchase card with retry context.
     */
    private fun showRetryItems() {
        updateState {
            copy(
                apiError = GiftCardsApiError(
                    buttonLabel = contentResolver.getString(
                        R.string.DIGITAL_WALLET_GIFT_CARDS_RETRY
                    ),
                    errorMessage = contentResolver.getString(
                        R.string.DIGITAL_WALLET_GIFT_CARDS_API_ERROR_RETRY_AGAIN
                    ),
                )
            )
        }
    }

    /**
     * Builds a single [GiftCardsPurchaseGiftCard] for the purchase gift card section.
     */
    private fun buildPurchaseGiftCardSection() {
        updateState {
            copy(
                purchaseGiftCard = GiftCardsPurchaseGiftCard(
                    title = contentResolver.getString(
                        R.string.DIGITAL_WALLET_GIFT_CARDS_SHOP_GIFT_CARDS_TITLE
                    ),
                    subTitle = contentResolver.getString(
                        R.string.DIGITAL_WALLET_GIFT_CARDS_SHOP_GIFT_CARDS_SUBTITLE
                    ),
                )
            )
        }
    }

    private fun buildFaqHeader(isFailedState: Boolean = false): GiftCardsFAQHeader {
        return GiftCardsFAQHeader(
            label = contentResolver.getString(R.string.DIGITAL_WALLET_GIFT_CARDS_FAQ_TITLE),
            endIconResId = if (isFailedState) R.drawable.ic_arrow_right_10 else Resources.ID_NULL,
        )
    }

    /**
     * Builds a list of [GiftCardsFAQsTileItem] from the AEM FAQ data.
     */
    private fun buildFAQs(faqs: List<GiftCardAemFaqItemModel>): List<GiftCardsFAQsTileItem> =
        faqs.mapIndexed { index, item ->
            GiftCardsFAQsTileItem(
                question = item.question,
                answer = item.answer,
                showDivider = index != faqs.lastIndex
            )
        }

    /**
     * Function to make the androidViewGiftCards call for new cards
     * 1) prompt the user if new card(s) exist
     * 2) make an api call to reset new card flag for all new cards
     */
    private suspend fun checkForNewGiftCardsAndPromptUser() {
        checkForNewGiftCardsUseCase()?.let { result ->
            sendEvent(
                GiftCardsEvent.NavigateToGiftCardFulfillmentFragment(
                    newGiftCard = result.cardToShow
                )
            )
            giftCardsUseCase.markGiftCardsAsSeen(result.cardsToMarkAsSeen)
            giftCardsUseCase.forceUpdateGiftCards(result.emailAddress)
        }
    }
}
