package com.marriott.mrt.v10.features.loyalty.sub_features.my_accounts.adapter_model

import com.marriott.components.generic_adapter.GenericItem
import com.marriott.components.generic_adapter.GenericItemActionCallback
import com.marriott.mrt.R

class MyAccountFNCTile(
        val badgeCount: String = "0",
        private val actions: MyAccountFNCActions
) : GenericItem() {
    override fun getLayoutId(): Int = R.layout.loyalty_list_item_my_account_free_night_certificates_tile_10
    override fun getItemActionCallback() = actions
}

interface MyAccountFNCActions : GenericItemActionCallback {
    fun onFNCClicked()
}
