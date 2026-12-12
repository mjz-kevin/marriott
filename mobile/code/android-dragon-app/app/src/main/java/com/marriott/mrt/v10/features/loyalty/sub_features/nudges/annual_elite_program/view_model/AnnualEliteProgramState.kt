package com.marriott.mrt.v10.features.loyalty.sub_features.nudges.annual_elite_program.view_model

import androidx.annotation.DrawableRes
import com.marriott.mrt.R

data class AnnualEliteProgramState(
        @DrawableRes val backgroundDrawable: Int = R.drawable.bg_annual_elite_rewards_level_member_10,
        val title: String = "",
        val description: String = ""
)
