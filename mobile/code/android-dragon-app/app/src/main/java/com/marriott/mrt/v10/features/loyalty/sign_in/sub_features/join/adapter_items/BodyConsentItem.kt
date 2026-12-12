package com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.join.adapter_items

import androidx.annotation.ColorRes
import androidx.annotation.StyleRes
import com.marriott.components.generic_adapter.GenericItem
import com.marriott.mrt.R

class BodyConsentItem(
        val content: String,
        val showDivider: Boolean = true,
        @StyleRes val textStyle: Int = R.style.Text_Body_XSmall,
        @ColorRes val bgColor: Int = android.R.color.transparent,
) : GenericItem() {
    override fun getLayoutId() = R.layout.list_item_join_bonvoy_compliance_body_item_10
}
