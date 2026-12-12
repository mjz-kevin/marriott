package com.marriott.mrt.v10.features.loyalty.sub_features.view.adapter.model.base

import com.marriott.components.generic_adapter.GenericItem
import com.marriott.components.generic_adapter.GenericItemActionCallback
import com.marriott.mrt.R

/**
 *  Created by vjoy121 on 05/05/2021
 *
 * Model class for Call Support tile
 */
class MyAccountCallSupportTileItem(
        val subHeader: String,
        val phoneNumber: String,
        private val actions: MyAccountCallSupportActions,
) : GenericItem() {
    override fun getLayoutId() = R.layout.loyalty_list_item_my_account_call_support_base_tile_10
    override fun getItemActionCallback() = actions

}

interface MyAccountCallSupportActions : GenericItemActionCallback {
    fun onCallSupportClicked(phoneNumber: String)
}
