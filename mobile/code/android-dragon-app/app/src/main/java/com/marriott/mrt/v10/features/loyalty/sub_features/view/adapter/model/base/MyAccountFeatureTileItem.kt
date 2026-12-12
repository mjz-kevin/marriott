package com.marriott.mrt.v10.features.loyalty.sub_features.view.adapter.model.base

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.marriott.components.generic_adapter.GenericItem
import com.marriott.components.generic_adapter.GenericItemActionCallback
import com.marriott.mrt.R

/**
 *  Created by vjoy121 on 05/05/2021
 *
 * Model class which contains the data for Feature Tile item
 */
class MyAccountFeatureTileItem(
        @StringRes val titleResourceId: Int,
        @DrawableRes val endImageIconId: Int = R.drawable.ic_arrow_right_10,
        private val actions: MyAccountFeatureActions,
        val isHorizontalDividerVisible: Boolean = true
) : GenericItem() {
    override fun getLayoutId() = R.layout.loyalty_list_item_my_account_feature_base_tile_10
    override fun getItemActionCallback() = actions
    val adaRole = if (titleResourceId == R.string.REWARDS_MEMBER_SUPPORT) {
        R.string.LINK_ROLE_ADA
    } else {
        R.string.BUTTON_ADA
    }
}

interface MyAccountFeatureActions : GenericItemActionCallback {
    fun onFeatureTileIconClicked(@StringRes stringResourceId: Int)
}
