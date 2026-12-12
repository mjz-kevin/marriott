package com.marriott.mrt.v10.features.loyalty.sub_features.sna.view_model

import com.marriott.components.generic_adapter.GenericItem
import com.marriott.mrt.R

data class SuiteNightAwardsState(
        val header: String = "",
        val totalSnaAwards: String = "",
        val snaAwardsThisYear: String = "",
        val backgroundColor: Int = R.drawable.bg_rewards_account_level_rewards_member_10,
        val textColor: Int? = 0,
        val snaList: List<GenericItem> = emptyList()
)
