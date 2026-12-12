package com.marriott.mrt.v10.features.search.sub_features.location_input.search_history_deletion.view_model

import androidx.lifecycle.viewModelScope
import com.marriott.mrt.core.vm.MarriottBaseViewModel
import com.marriott.mrt.v10.core.repositories.search.RecentBookingSearchRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject
import kotlinx.coroutines.launch

@HiltViewModel
class ConfirmationSearchHistoryDeletionViewModel @Inject constructor(
        private val recentBookingSearchRepository: RecentBookingSearchRepository
) :
    MarriottBaseViewModel<ConfirmationSearchHistoryDeletionDialogState, ConfirmationSearchHistoryDeletionDialogEvent>() {
    override fun buildInitialState(): ConfirmationSearchHistoryDeletionDialogState {
        return ConfirmationSearchHistoryDeletionDialogState()
    }

    fun onCloseButtonClick() =
            sendEvent(ConfirmationSearchHistoryDeletionDialogEvent.NavigateBackEvent)

    fun onConfirmDeleteAllButtonClick() {
        viewModelScope.launch {
            recentBookingSearchRepository.clearRecentBookingSearch()
            sendEvent(ConfirmationSearchHistoryDeletionDialogEvent.NavigateBackEvent)
        }
    }

}

class ConfirmationSearchHistoryDeletionDialogState
