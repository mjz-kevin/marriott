package com.marriott.mrt.v10.features.trips.sub_features.room_directions.view

import android.os.Bundle
import android.view.View
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.navArgs
import com.marriott.mrt.core.vm.observeEvents
import com.marriott.mrt.databinding.TripsFragmentRoomDirections10Binding
import com.marriott.mrt.v10.core.android_components.view.Inflater
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseDataBindingBottomSheetDialogFragment
import com.marriott.mrt.v10.features.trips.sub_features.room_directions.view_model.RoomDirectionsEvents
import com.marriott.mrt.v10.features.trips.sub_features.room_directions.view_model.RoomDirectionsViewModel
import dagger.hilt.android.AndroidEntryPoint

/**
 * Bottom sheet fragment that displays a trip's room directions.
 */
@AndroidEntryPoint
class RoomDirectionsFragment :
    MarriottBaseDataBindingBottomSheetDialogFragment<TripsFragmentRoomDirections10Binding, RoomDirectionsViewModel>() {

    override val viewModel: RoomDirectionsViewModel by viewModels()

    private val args: RoomDirectionsFragmentArgs by navArgs()

    override fun bindingInflater(): Inflater<TripsFragmentRoomDirections10Binding> =
            TripsFragmentRoomDirections10Binding::inflate

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        viewModel.init(args.tripId, args.sharedKeyToken)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel.observeEvents(lifecycleScope) { event ->
            when (event) {
                RoomDirectionsEvents.NavigateBack -> navigateUp()
                RoomDirectionsEvents.DisplayErrorMessage -> displayErrorMessage { viewModel.onRetryClicked() }
            }
        }
    }
}
