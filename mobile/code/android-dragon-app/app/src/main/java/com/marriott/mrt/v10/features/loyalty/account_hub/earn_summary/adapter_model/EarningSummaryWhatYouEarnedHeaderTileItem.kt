package com.marriott.mrt.v10.features.loyalty.account_hub.earn_summary.adapter_model

import androidx.annotation.StringRes
import com.marriott.components.generic_adapter.GenericItem
import com.marriott.mrt.R

class EarningSummaryWhatYouEarnedHeaderTileItem(
        @StringRes val headerText: Int
) : GenericItem() {

    override fun getLayoutId(): Int = R.layout.loyalty_list_item_earn_summary_header_10
}
