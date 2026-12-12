package com.marriott.mrt.v10.features.loyalty.account_hub.profile_hub.viewModel.adapter_model

import androidx.annotation.ColorRes
import androidx.annotation.StringRes
import com.marriott.components.generic_adapter.GenericItem
import com.marriott.components.generic_adapter.GenericItemActionCallback
import com.marriott.mrt.R

data class ProfileHubDebugMenuItem(
        @StringRes val buttonText: Int,
        @ColorRes val backgroundColor: Int,
        val actions: ProfileHubDebugMenuItemActions
) : GenericItem() {
    override fun getLayoutId() = R.layout.list_item_profile_debug_menu_button
    override fun getItemActionCallback() = actions
}

interface ProfileHubDebugMenuItemActions : GenericItemActionCallback {
    fun onDebugMenuItemClicked()
}
