package com.marriott.mrt.v10.features.loyalty.sub_features.my_accounts.adapter_model

import com.marriott.components.generic_adapter.GenericItem
import com.marriott.components.generic_adapter.GenericItemActionCallback
import com.marriott.mrt.R

class MyAccountExploreMoreTileItem(
        val imageUrl: String,
        val headerText: String,
        val descriptionText: String,
        val destinationUrl: String,
        val action: ExploreMoreTileItemAction
) : GenericItem() {

    override fun getLayoutId() = R.layout.loyalty_list_item_my_account_explore_more_tile_10
    override fun getItemActionCallback() = action
}

interface ExploreMoreTileItemAction : GenericItemActionCallback {
    fun onExploreMoreItemClicked(destinationUrl: String)
}
