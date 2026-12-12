package com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.join.view

import com.marriott.components.generic_adapter.GenericItem
import com.marriott.mrt.R

data class PasswordRulesTileListItem(
        var passwordCriteriaMatchIcon: Int = R.drawable.ic_password_criteria_match_default_10,
        var title: String = ""
) : GenericItem() {
    override fun getLayoutId() = R.layout.loyalty_list_item_password_rules_tile_10
}
