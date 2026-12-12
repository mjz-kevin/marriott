package com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.model

import androidx.annotation.DrawableRes
import com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.view.GiftCardsFAQHeaderView

/**
 * Data class representing a faw header in the Gift Cards FAQ section.
 * Used by the Compose composable [GiftCardsFAQHeaderView] to render a header with a label and optional end icon.
 */
data class GiftCardsFAQHeader(
    val label: String = "",
    @DrawableRes val endIconResId: Int = 0
)
