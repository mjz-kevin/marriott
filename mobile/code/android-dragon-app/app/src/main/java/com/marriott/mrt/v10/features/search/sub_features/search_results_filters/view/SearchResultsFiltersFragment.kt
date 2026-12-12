package com.marriott.mrt.v10.features.search.sub_features.search_results_filters.view

import android.os.Bundle
import android.view.View
import androidx.compose.runtime.Composable
import androidx.fragment.app.viewModels
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseComposeBottomSheetDialogFragmentV2
import com.marriott.mrt.v10.features.search.sub_features.search_results_filters.view_model.SearchResultsFiltersEvents
import com.marriott.mrt.v10.features.search.sub_features.search_results_filters.view_model.SearchResultsFiltersViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class SearchResultsFiltersFragment :
    MarriottBaseComposeBottomSheetDialogFragmentV2<SearchResultsFiltersViewModel>() {

    override val viewModel: SearchResultsFiltersViewModel by viewModels()

    @Composable
    override fun Content() {
        SearchResultsFiltersUi().BuildUI(
            state = viewModel.getCurrentComposeState(),
            processIntent = viewModel::processIntent,
        )
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel.observeEvents(viewLifecycleOwner) {
            when (it) {
                is SearchResultsFiltersEvents.NavigateBack -> navigateUp()
            }
        }
    }
}
