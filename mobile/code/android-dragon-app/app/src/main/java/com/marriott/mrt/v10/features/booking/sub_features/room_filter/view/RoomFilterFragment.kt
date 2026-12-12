package com.marriott.mrt.v10.features.booking.sub_features.room_filter.view

import android.os.Bundle
import android.view.View
import androidx.compose.runtime.Composable
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.marriott.mrt.v10.core.android_components.view.DESTINATION_NO_SIGN_IN_REQUIRED
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseViewModelComposableFragmentV2
import com.marriott.mrt.v10.features.booking.sub_features.room_filter.view_model.RoomFilterEvents
import com.marriott.mrt.v10.features.booking.sub_features.room_filter.view_model.RoomFilterIntent
import com.marriott.mrt.v10.features.booking.sub_features.room_filter.view_model.RoomFilterViewModel
import com.marriott.mrt.v10.ui.common.navigation.removeNavigationResult
import com.marriott.mrt.v10.ui.common.navigation.setNavigationResult
import dagger.hilt.android.AndroidEntryPoint

/**
 * Fragment which contains the UI for Rooms & Rates -> Filter screen
 *
 * https://marriott.invisionapp.com/console/share/7R2YJ0PZ49
 */
@AndroidEntryPoint
class RoomFilterFragment :
    MarriottBaseViewModelComposableFragmentV2<RoomFilterViewModel>() {

    companion object {
        const val ROOM_FILTERS_SELECTED = "ROOMS_FILTERS_SELECTED"
    }

    override val viewModel: RoomFilterViewModel by viewModels()

    private val args: RoomFilterFragmentArgs by navArgs()

    override fun getSignInDestinationId() = DESTINATION_NO_SIGN_IN_REQUIRED

    @Composable
    override fun Content() {
        RoomFilterUi.BuildUI(
            state = viewModel.getCurrentComposeState(),
            processIntent = viewModel::processIntent,
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        viewModel.processIntent(
            RoomFilterIntent.Initialize(
                filterOptions = args.filterOptions.toList(),
                selectedFilters = args.selectedFilters.toList(),
            ),
        )
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel.observeEvents(viewLifecycleOwner) {
            when (it) {
                RoomFilterEvents.NavigateBack -> navigateBack()
                is RoomFilterEvents.ApplyFilters -> applyFilters(it.selectedFilters)
            }
        }
    }

    override fun onDestroyView() {
        findNavController().removeNavigationResult<List<String>>(ROOM_FILTERS_SELECTED)
        super.onDestroyView()
    }

    private fun applyFilters(selectedFilters: List<String>) {
        findNavController().setNavigationResult(ROOM_FILTERS_SELECTED, selectedFilters)
        navigateBack()
    }
}
