package com.marriott.mrt.v10.features.loyalty.sub_features.sna.view

import com.marriott.components.generic_adapter.GenericItem
import com.marriott.mrt.R

data class SuiteNightAwardsItem(
        val issueDate: String = "",
        val expiryDate: String = "",
        val snaDescription: String = ""
) : GenericItem() {
    override fun getLayoutId() = R.layout.loyalty_list_item_sna_10
}
