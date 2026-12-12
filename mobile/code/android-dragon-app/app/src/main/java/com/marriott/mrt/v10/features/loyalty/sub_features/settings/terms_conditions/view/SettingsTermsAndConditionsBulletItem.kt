package com.marriott.mrt.v10.features.loyalty.sub_features.settings.terms_conditions.view

import com.marriott.components.generic_adapter.GenericItem
import com.marriott.mrt.R

data class SettingsTermsAndConditionsBulletItem(
        val bulletText: String = ""
) : GenericItem() {
    override fun getLayoutId() = R.layout.loyalty_list_item_terms_conditions_bullet_points_tile
}
