package com.marriott.mrt.v10.features.loyalty.sub_features.view.adapter.model.base

import com.marriott.components.generic_adapter.GenericItem
import com.marriott.components.generic_adapter.GenericItemActionCallback
import com.marriott.mrt.R

/**
 * Model class which contains the data for Lifetime Status Tile item
 */
class MyAccountLifetimeStatusTileItem(
        val backgroundDrawable: Int,
        val lifeTimeStatusText: String,
        val textColor: Int,
        val isBasicMemberOrNoPointsMember: Boolean = false,
        val actions: MyAccountLifetimeStatusActions
) : GenericItem() {

    override fun getLayoutId() =
            R.layout.loyalty_list_item_my_account_lifetime_status_10

    override fun getItemActionCallback() = actions
}

interface MyAccountLifetimeStatusActions : GenericItemActionCallback {
    fun onLifetimeStatusClicked()
}
