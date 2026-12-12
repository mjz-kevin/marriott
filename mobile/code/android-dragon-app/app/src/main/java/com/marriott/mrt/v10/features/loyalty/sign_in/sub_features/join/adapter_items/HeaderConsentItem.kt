package com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.join.adapter_items

import androidx.annotation.ColorRes
import com.marriott.components.generic_adapter.GenericItem
import com.marriott.mrt.R

data class HeaderConsentItem(
        val content: String,
        @ColorRes val bgColor: Int = android.R.color.transparent,
        @ColorRes val textColor: Int = R.color.default_text,
) : GenericItem() {
    override fun getLayoutId() = R.layout.list_item_join_bonvoy_compliance_header_item_10
}
