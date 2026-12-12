package com.marriott.mrt.v10.features.common.quick_action_horizontal_item

import android.content.res.Resources
import androidx.annotation.ColorRes
import androidx.annotation.DrawableRes
import com.marriott.components.generic_adapter.GenericItem
import com.marriott.components.generic_adapter.GenericItemActionCallback
import com.marriott.mrt.R

open class QuickActionHorizontalGenericItem(
        open var title: String = "",
        open var subTitle: String = "",
        open val imageUrl: String = "",
        @DrawableRes open val imageDrawableRes: Int = Resources.ID_NULL,
        @ColorRes open val imageRewardLevelTint: Int = Resources.ID_NULL,
        @DrawableRes open val backgroundImage: Int = Resources.ID_NULL,
        open val actions: QuickActionHorizontalAction,
) : GenericItem() {

    override fun getLayoutId() = R.layout.list_item_quick_action_horizontal_tile_10

    override fun getItemActionCallback(): QuickActionHorizontalAction? = actions

}

interface QuickActionHorizontalAction : GenericItemActionCallback {
    fun onTileClicked(item: GenericItem)
}
