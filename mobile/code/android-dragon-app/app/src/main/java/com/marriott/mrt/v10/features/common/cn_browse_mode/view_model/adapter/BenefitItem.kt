package com.marriott.mrt.v10.features.common.cn_browse_mode.view_model.adapter

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.marriott.components.generic_adapter.GenericItem
import com.marriott.mrt.R
import com.marriott.mrt.v10.features.common.cn_browse_mode.view_model.BrowseModeAction

/**
 * benefit Action CTA
 *
 * @param titleString Quick Action CTA title.
 * @param imageRes Quick Action CTA image.
 * @param action the action callback.
 */
data class BenefitItem(
        @StringRes val titleString: Int,
        @DrawableRes val imageRes: Int,
        val action: BrowseModeAction,
) : GenericItem() {
    override fun getItemActionCallback() = action
    override fun getLayoutId() = R.layout.platform_item_browse_mode_quick_action_item_10
}
