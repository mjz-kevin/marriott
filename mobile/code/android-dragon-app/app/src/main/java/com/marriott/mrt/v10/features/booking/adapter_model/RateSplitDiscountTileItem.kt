package com.marriott.mrt.v10.features.booking.adapter_model

import androidx.annotation.StringRes
import com.marriott.mrt.R
import kotlinx.parcelize.Parcelize

/**
 * This class consists of a date text and rate text for different tiles in Rate Variations and
 * Review Reservation Screen.
 * It also displays a strike through the original value to visually indicate a discount in the charges.
 *
 * https://marriott.invisionapp.com/console/N.App-Redesign---Commerce-ckqn0bo5n9qh201xeb70kxw6v/ckzzvwnyy00g601ws8znm2oj5/play
 */
@Parcelize
data class RateSplitDiscountTileItem(
        val date: String,
        @StringRes val discountReason: Int,
        val originalRate: String,
        val originalRateContentDescription: String,
        val discountAmount: String? = null,
        val discountAmountContentDescription: String?,
        val actualAmountLabel: String? = null,
        val actualAmount: String? = null,
        val actualAmountContentDescription: String?,
        val isDividerVisible: Boolean = false
) : ParcelableGenericItem() {

    override fun getLayoutId() = R.layout.list_item_rate_split_discount_tile_10
}
