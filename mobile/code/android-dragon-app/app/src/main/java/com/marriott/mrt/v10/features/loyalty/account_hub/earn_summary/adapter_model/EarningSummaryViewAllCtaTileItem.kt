package com.marriott.mrt.v10.features.loyalty.account_hub.earn_summary.adapter_model

import com.marriott.components.generic_adapter.GenericItem
import com.marriott.components.generic_adapter.GenericItemActionCallback
import com.marriott.mrt.R

class EarningSummaryViewAllCtaTileItem(
        val action: EarningSummaryViewAllCtaAction
) : GenericItem() {
    override fun getLayoutId(): Int = R.layout.loyalty_list_item_earn_summary_view_all_cta_10

    override fun getItemActionCallback() = action
}

interface EarningSummaryViewAllCtaAction : GenericItemActionCallback {
    fun onAccountActivityClicked()
}
