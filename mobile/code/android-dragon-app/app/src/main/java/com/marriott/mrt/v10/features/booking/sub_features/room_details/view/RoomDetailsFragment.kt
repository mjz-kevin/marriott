package com.marriott.mrt.v10.features.booking.sub_features.room_details.view

import android.os.Bundle
import android.view.View
import androidx.compose.runtime.Composable
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.navArgs
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseComposeBottomSheetDialogFragmentV2
import com.marriott.mrt.v10.features.booking.sub_features.room_details.view_model.RoomDetailsEvents
import com.marriott.mrt.v10.features.booking.sub_features.room_details.view_model.RoomDetailsViewModel
import dagger.hilt.android.AndroidEntryPoint

/**
 * Fragment which contains the UI for Room Details screen
 *
 * https://confluence.marriott.com/pages/viewpage.action?pageId=184875105
 *
 * https://marriott.invisionapp.com/console/share/BZ2YDQNM7T/743749733/inspect
 */
@AndroidEntryPoint
class RoomDetailsFragment :
    MarriottBaseComposeBottomSheetDialogFragmentV2<RoomDetailsViewModel>() {

    val args: RoomDetailsFragmentArgs by navArgs()

    override val viewModel: RoomDetailsViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        viewModel.initRoomDetails(args.tripId, args.propertyCode, args.roomTypeId)
        // clear any arguments so they aren't re-used.
        arguments?.clear()
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel.observeEvents(viewLifecycleOwner) {
            when (it) {
                RoomDetailsEvents.NavigateBack -> navigateUp()
                RoomDetailsEvents.DisplayErrorMessage -> displayErrorMessage { viewModel.loadRoomDetails() }
            }
        }
    }

    @Composable
    override fun Content() {
        RoomDetailsUI.BuildUI(
            state = viewModel.getCurrentComposeState(),
            processIntent = viewModel::processIntent,
        )
    }
}
