package com.marriott.mrt.v10.features.search.sub_features.special_rates.view_model

import androidx.annotation.ColorRes
import com.marriott.mrt.R
import com.marriott.mrt.v10.core.android_components.MarriottStateGenericItem

/**
 * This class consists of a header text, checkbox, divider, delete button,
 * error visibility and drag icon for different tiles in Rate Code Options screen
 * TODO: APP-17821 - rename and move to special_rates package
 */
data class SpecialRatesTileItem(
        val rateName: String,
        val isDividerVisible: Boolean = false,
        val isUserAddedRateCode: Boolean = false,
        val initialIsChecked: Boolean,
        var isChecked: Boolean,
        val isUsePoints: Boolean,
        private val isRedesign: Boolean = false, // TODO: APP-17821 - remove and retire
) : MarriottStateGenericItem<RateCodeOptionState>() {

    val isCodeSelected: Boolean
        get() = currentState.isChecked

    override fun buildInitialState() = RateCodeOptionState(isChecked = initialIsChecked)
    override fun getItemId(): Int = rateName.hashCode()
    override fun getLayoutId() = 0

}

data class RateCodeOptionState(
        val isChecked: Boolean,
        val isEnabled: Boolean = true,
        val isCheckBoxVisible: Boolean = true,
        val isDeleteButtonVisible: Boolean = false,
        @ColorRes val rateCodeNameColor: Int = R.color.action_background
)
