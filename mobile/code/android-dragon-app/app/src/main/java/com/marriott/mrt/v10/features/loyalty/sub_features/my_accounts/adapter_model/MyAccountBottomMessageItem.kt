package com.marriott.mrt.v10.features.loyalty.sub_features.my_accounts.adapter_model

import androidx.annotation.StringRes
import com.marriott.components.generic_adapter.GenericItem
import com.marriott.mrt.R

class MyAccountBottomMessageItem(
        @StringRes val bottomMessage: Int
) : GenericItem() {

    override fun getLayoutId(): Int = R.layout.loyalty_layout_list_item_my_accounts_bottom_message_10

}
