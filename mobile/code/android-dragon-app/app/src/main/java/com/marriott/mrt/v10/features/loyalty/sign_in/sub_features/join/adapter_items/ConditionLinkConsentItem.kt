package com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.join.adapter_items

import androidx.annotation.ColorRes
import com.marriott.components.generic_adapter.GenericItem
import com.marriott.mrt.R

class ConditionLinkConsentItem(
        val content: String,
        val conditionUrl: String,
        private val action: TermAndConditionAction,
        @ColorRes val bgColor: Int = android.R.color.transparent,
) : GenericItem() {
    override fun getLayoutId() = R.layout.list_item_join_bonvoy_compliance_condition_item_10

    override fun getItemActionCallback() = action
}
