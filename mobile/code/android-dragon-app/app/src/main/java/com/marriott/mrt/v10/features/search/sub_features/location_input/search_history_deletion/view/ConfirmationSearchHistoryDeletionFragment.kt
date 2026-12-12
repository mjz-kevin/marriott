package com.marriott.mrt.v10.features.search.sub_features.location_input.search_history_deletion.view

import android.os.Bundle
import android.view.View
import androidx.compose.runtime.Composable
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import com.marriott.mrt.core.vm.observeEvents
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseComposeBottomSheetDialogFragment
import com.marriott.mrt.v10.features.search.sub_features.location_input.search_history_deletion.view_model.ConfirmationSearchHistoryDeletionDialogEvent
import com.marriott.mrt.v10.features.search.sub_features.location_input.search_history_deletion.view_model.ConfirmationSearchHistoryDeletionViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlin.getValue

@AndroidEntryPoint
class ConfirmationSearchHistoryDeletionFragment :
    MarriottBaseComposeBottomSheetDialogFragment<ConfirmationSearchHistoryDeletionViewModel>() {
    @Composable
    override fun Content() {
        ConfirmationSearchHistoryDeletionView(viewModel)
    }

    override val viewModel: ConfirmationSearchHistoryDeletionViewModel by viewModels()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel.observeEvents(lifecycleScope) { event ->
            when (event) {
                ConfirmationSearchHistoryDeletionDialogEvent.NavigateBackEvent -> navigateUp()
            }
        }
    }
}