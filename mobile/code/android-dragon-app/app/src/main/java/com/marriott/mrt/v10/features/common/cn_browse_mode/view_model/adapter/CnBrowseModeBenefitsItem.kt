package com.marriott.mrt.v10.features.common.cn_browse_mode.view_model.adapter

import com.marriott.components.generic_adapter.GenericItem
import com.marriott.mrt.R

data class CnBrowseModeBenefitsItem(val quickActionItems: List<GenericItem>) : GenericItem() {
    override fun getLayoutId() = R.layout.platform_list_item_cn_browse_mode_benefits_10
}
