package com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view.adapter_items.summary_of_charges

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
sealed class SummaryOfChargesUiItem : Parcelable {
    @Parcelize
    data class RateSplit(
        val label: String,
        val rate: String,
        val isDividerVisible: Boolean = false,
        val isAlternateStyle: Boolean = false,
    ) : SummaryOfChargesUiItem()

    @Parcelize
    data class RateSplitDiscount(
        val date: String,
        val discountReason: Int,
        val originalRate: String,
        val originalRateContentDescription: String,
        val discountAmount: String? = null,
        val discountAmountContentDescription: String? = null,
        val actualAmountLabel: String? = null,
        val actualAmount: String? = null,
        val actualAmountContentDescription: String? = null,
        val isDividerVisible: Boolean = false,
    ) : SummaryOfChargesUiItem()

    @Parcelize
    data class TotalPrice(
        val description: String,
        val pointsBeforeDiscount: String? = null,
        val pointsBeforeDiscountContentDescription: String? = null,
        val amount: String,
        val isDividerVisible: Boolean = false,
    ) : SummaryOfChargesUiItem()

    @Parcelize
    data class RateSplitInfo(
        val label: String,
        val rate: String,
    ) : SummaryOfChargesUiItem()
}
