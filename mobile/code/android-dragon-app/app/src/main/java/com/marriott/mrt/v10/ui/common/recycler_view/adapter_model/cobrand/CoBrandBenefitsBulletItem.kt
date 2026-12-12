package com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.cobrand

import androidx.annotation.DrawableRes
import com.marriott.components.generic_adapter.GenericItem
import com.marriott.mrt.R

data class CoBrandBenefitsBulletItem(
        @DrawableRes val iconName: Int,
        val description: String,
        val ribbonColorResourceId: Int
) : GenericItem() {
    override fun getLayoutId() = R.layout.upsell_cobrand_bullet_item
}
