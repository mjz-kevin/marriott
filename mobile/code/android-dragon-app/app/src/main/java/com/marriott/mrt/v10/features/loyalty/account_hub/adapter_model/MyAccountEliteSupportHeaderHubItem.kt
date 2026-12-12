package com.marriott.mrt.v10.features.loyalty.account_hub.adapter_model

import androidx.annotation.StringRes
import com.marriott.components.generic_adapter.GenericItem
import com.marriott.mrt.R

class MyAccountEliteSupportHeaderHubItem(@StringRes val titleRes: Int) : GenericItem() {
    override fun getLayoutId() = R.layout.loyalty_list_item_my_account_elite_support_header_tile_hub_10
}
