package com.marriott.mrt.v10.features.booking.sub_features.single_choice_filter.view_model

/**
 * To handle the events related to between SingleChoiceFilterFragment and SingleChoiceFilterViewModel.kt
 */
sealed class SingleChoiceFilterEvents {
    object NavigateBack : SingleChoiceFilterEvents()
}
