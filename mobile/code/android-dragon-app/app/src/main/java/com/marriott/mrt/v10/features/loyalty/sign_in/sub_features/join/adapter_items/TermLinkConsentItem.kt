package com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.join.adapter_items

import androidx.annotation.ColorRes
import com.marriott.components.generic_adapter.GenericItem
import com.marriott.components.generic_adapter.GenericItemActionCallback
import com.marriott.mrt.R

class TermLinkConsentItem(
        val content: String,
        val termsUrl: String,
        private val action: TermAndConditionAction,
        @ColorRes val bgColor: Int = android.R.color.transparent,
) : GenericItem() {
    override fun getLayoutId() = R.layout.list_item_join_bonvoy_compliance_terms_item_10

    override fun getItemActionCallback() = action
}

interface TermAndConditionAction : GenericItemActionCallback {
    fun onTermAndConditionClicked(url: String)
}
