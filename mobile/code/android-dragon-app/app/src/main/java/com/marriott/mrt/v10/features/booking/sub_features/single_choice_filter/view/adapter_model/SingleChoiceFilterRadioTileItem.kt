package com.marriott.mrt.v10.features.booking.sub_features.single_choice_filter.view.adapter_model

/**
 * A header label and radio button for a selectable filter for the SingleChoiceFilterFragment screen.
 */
data class SingleChoiceFilterRadioTileItem(
        val index: Int,
        val label: String,
        val id: Int,
        val defaultSelection: Boolean = false,
        val buttonSelected: Boolean = false,
        val onRadioSelected: () -> Unit
)