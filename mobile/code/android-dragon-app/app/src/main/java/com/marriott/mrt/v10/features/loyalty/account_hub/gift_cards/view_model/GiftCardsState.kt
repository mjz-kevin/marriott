package com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.view_model

import com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.model.GiftCardItem
import com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.model.GiftCardsApiError
import com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.model.GiftCardsFAQHeader
import com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.model.GiftCardsFAQsTileItem
import com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.model.GiftCardsPurchaseGiftCard

/**
 * @property hideRightButton : true(hide) = [giftCards] are empty / false(show) = [giftCards] are available & API gets failed
 * @property giftCards : List of gift cards to display
 * @property isUnavailableCardsExpanded : whether the unavailable cards section is expanded (locked, 0 balance, expired, cancelled)
 * @property purchaseGiftCard: Purchase gift card section
 * @property fAQHeader: FAQ header, if no faq got from API, only show faq header
 * @property faqs: FAQ content, got from API
 */
data class GiftCardsState(
    val hideRightButton: Boolean = false,
    val giftCards: List<GiftCardItem> = emptyList(),
    val isUnavailableCardsExpanded: Boolean = false,
    val purchaseGiftCard: GiftCardsPurchaseGiftCard? = null,
    val fAQHeader: GiftCardsFAQHeader? = null,
    val faqs: List<GiftCardsFAQsTileItem> = emptyList(),
    val hasEmailSetup: Boolean = true,
    val isLoading: Boolean = false,
    val apiError: GiftCardsApiError? = null
)
