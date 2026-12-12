package com.marriott.mrt.v10.features.loyalty.account_hub.earn_redeem_pages.view_model.adapter_model

import android.content.res.Resources
import androidx.annotation.DimenRes
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.marriott.components.generic_adapter.GenericItem
import com.marriott.mrt.R

typealias MoreMenuClickAction = (EarnRedeemMoreMenuTileItem) -> Unit

data class EarnRedeemMoreMenuTileItem(
        val position: Int = 0,
        val category: String,
        @StringRes val categoryTitle: Int = Resources.ID_NULL,
        @StringRes val menuTitle: Int = Resources.ID_NULL,
        @DrawableRes val menuStartIcon: Int = Resources.ID_NULL,
        @DimenRes val topMargin: Int = R.dimen.space_none,
        var isDividerVisible: Boolean = false,
        var isHeaderDividerVisible: Boolean = false,
        val action: MoreMenuClickAction
) : GenericItem(
        itemPosition = position
) {
    override fun getLayoutId(): Int = R.layout.loyalty_list_item_earn_redeem_more_menu_tile_10
}
