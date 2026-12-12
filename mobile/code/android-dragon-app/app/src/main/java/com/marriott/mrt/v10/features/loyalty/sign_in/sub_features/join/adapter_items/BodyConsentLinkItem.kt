package com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.join.adapter_items

import androidx.annotation.ColorRes
import androidx.annotation.StyleRes
import com.marriott.components.generic_adapter.GenericItem
import com.marriott.components.hyperlink.HyperlinkAction
import com.marriott.components.hyperlink.HyperlinkItem
import com.marriott.mrt.R

class BodyConsentLinkItem(
        val content: String,
        val linkList: List<HyperlinkItem> = emptyList(),
        private val termAndConditionAction: TermAndConditionAction,
        @ColorRes val textColor: Int = R.color.default_text,
        @StyleRes val textStyle: Int = R.style.Text_Body_XSmall_Alternate,
        ) : GenericItem(), HyperlinkAction {
    override fun getLayoutId() = R.layout.list_item_join_bonvoy_compliance_body_link_item_10

    override fun onHyperlinkClick(url: String) {
        termAndConditionAction.onTermAndConditionClicked(url)
    }
}
