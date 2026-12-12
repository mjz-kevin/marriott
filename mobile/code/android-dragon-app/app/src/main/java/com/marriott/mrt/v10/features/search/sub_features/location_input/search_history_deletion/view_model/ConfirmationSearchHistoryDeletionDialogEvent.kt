package com.marriott.mrt.v10.features.search.sub_features.location_input.search_history_deletion.view_model

sealed class ConfirmationSearchHistoryDeletionDialogEvent {
    object NavigateBackEvent: ConfirmationSearchHistoryDeletionDialogEvent()
}