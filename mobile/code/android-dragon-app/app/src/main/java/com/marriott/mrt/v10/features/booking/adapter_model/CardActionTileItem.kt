package com.marriott.mrt.v10.features.booking.adapter_model

import androidx.annotation.ColorRes
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.marriott.components.generic_adapter.GenericItem
import com.marriott.components.generic_adapter.GenericItemActionCallback
import com.marriott.mrt.R

/**
 * A Quick Action Horizontal Card with a start icon, label, and optional end icon.
 * The icons may be independently tinted.
 *
 * https://marriott.invisionapp.com/console/Marriott-Native-Library-3.0-ckqn0bo9zges901y4c7y8b9y7/ckqn0nojh5yz201vdot2plddo/play
 */
data class CardActionTileItem(
        @DrawableRes val startIconResId: Int,
        @ColorRes val startIconColorResId: Int = R.color.icon_default,
        @StringRes val labelResId: Int,
        @DrawableRes val endIconResId: Int? = null,
        @ColorRes val endIconColorResId: Int = R.color.icon_default,
        private val actions: CardActionTileActions
) : GenericItem() {

    override fun getLayoutId() = R.layout.platform_list_item_card_action_tile_10

    override fun getItemActionCallback(): GenericItemActionCallback = actions
}

interface CardActionTileActions : GenericItemActionCallback {
    fun onActionTileClicked()
}
