package com.marriott.mrt.v10.features.loyalty.account_hub.earn_summary.adapter_model

import androidx.annotation.DrawableRes
import com.marriott.components.generic_adapter.GenericItem
import com.marriott.components.generic_adapter.GenericItemActionCallback
import com.marriott.mrt.R

class EarningSummaryWhatYouEarnedTileItem(
        @DrawableRes val tileIcon: Int,
        @DrawableRes val tileIconTint: Int,
        val whatYouEarnedHeader: String,
        val whatYouEarnedCta: String = "",
        val basePointsText: String = "",
        val bonusPointsText: String = "",
        val extraPointsText: String = "",
        val levelType: String = "",
        val isDividerVisible: Boolean = true,
        val tileItemType: EarnSummaryTileItemType,
        val actions: EarnSummaryWhatYouEarnedTileItemActions
) : GenericItem() {

    override fun getLayoutId(): Int = R.layout.loyalty_list_item_earn_summary_what_you_earned_10

    override fun getItemActionCallback() = actions
}

interface EarnSummaryWhatYouEarnedTileItemActions : GenericItemActionCallback {
    fun onWhatYouEarningTileItemClicked(earnSummaryTileItemType: EarnSummaryTileItemType)
}

enum class EarnSummaryTileItemType {
    STATUS_SUMMARY,
    POINTS_SUMMARY,
    ENC_SUMMARY
}
