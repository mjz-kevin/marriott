package com.marriott.mrt.v10.features.loyalty.celebration.adapter_model

import androidx.annotation.DrawableRes
import com.marriott.components.generic_adapter.GenericItem
import com.marriott.mrt.R

class AnniversaryCelebrationItem(
        @DrawableRes val celebrationIcon: Int,
        val celebrationText: String = ""
) : GenericItem() {

    override fun getLayoutId(): Int = R.layout.loyalty_list_item_celebration_anniversary_10
}
