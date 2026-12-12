package com.marriott.mrt.v10.features.trips.sub_features.mobile_key.shared_keys.adapter

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.marriott.components.generic_adapter.GenericItem
import com.marriott.components.generic_adapter.GenericItemActionCallback
import com.marriott.mrt.R

/**
 * @param titleRes title of shared mobile key menu item
 * @param imageRes image res of menu item
 * @param actions onclick action
 */
data class SharedMobileKeyMenuItem(
        @StringRes val titleRes: Int,
        @DrawableRes val imageRes: Int,
        private val actions: SharedMobileKeyMenuItemAction
) : GenericItem() {

    override fun getItemActionCallback() = actions
    override fun getLayoutId() = R.layout.nomad_item_shared_mobile_key_menu_10
}

interface SharedMobileKeyMenuItemAction : GenericItemActionCallback {
    fun onMenuItemClicked(@StringRes titleRes: Int)
}
