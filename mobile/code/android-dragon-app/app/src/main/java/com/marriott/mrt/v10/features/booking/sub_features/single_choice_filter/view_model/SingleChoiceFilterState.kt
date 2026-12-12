package com.marriott.mrt.v10.features.booking.sub_features.single_choice_filter.view_model

import com.marriott.mrt.v10.features.booking.sub_features.single_choice_filter.view.adapter_model.SingleChoiceFilterRadioTileItem

data class SingleChoiceFilterState(
        val choiceItems: List<SingleChoiceFilterRadioTileItem> = emptyList(),
        val isButtonLoading: Boolean = false
)
