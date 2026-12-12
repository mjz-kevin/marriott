package com.marriott.mrt.v10.features.booking.sub_features.room_preferences.view

import android.os.Bundle
import android.view.View
import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.marriott.mrt.v10.core.android_components.view.DESTINATION_NO_SIGN_IN_REQUIRED
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseViewModelComposableFragmentV2
import com.marriott.mrt.v10.core.persistence.models.reservation.RoomAddOn
import com.marriott.mrt.v10.features.booking.sub_features.room_preferences.view_model.RoomPreferencesEvents
import com.marriott.mrt.v10.features.booking.sub_features.room_preferences.view_model.RoomPreferencesViewModel
import com.marriott.mrt.v10.features.booking.sub_features.room_sub_preferences.view.RoomSubPreferencesFragment
import com.marriott.mrt.v10.ui.common.navigation.getNavigationResult
import com.marriott.mrt.v10.ui.common.navigation.navigateSafe
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class RoomPreferencesFragment :
    MarriottBaseViewModelComposableFragmentV2<RoomPreferencesViewModel>() {

    override val viewModel: RoomPreferencesViewModel by viewModels()

    override fun getSignInDestinationId() = DESTINATION_NO_SIGN_IN_REQUIRED

    @Composable
    override fun Content() {
        RoomPreferencesUi.BuildUI(
            state = viewModel.getCurrentComposeState(),
            processIntent = viewModel::processIntent,
        )
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        findNavController().getNavigationResult<Pair<Int?, String?>>(
            RoomSubPreferencesFragment.ROOM_SUB_PREFERENCES_SELECTED_ADD_ON_ID,
        )?.observe(viewLifecycleOwner) {
            viewModel.processAddOnSelection(it.first, it.second)
        }

        viewModel.observeEvents(viewLifecycleOwner) {
            when (it) {
                is RoomPreferencesEvents.NavigateBack -> navigateBack()
                is RoomPreferencesEvents.NavigateToRoomSubPreferences -> navigateToRoomSubPreferences(
                    it.titleRes,
                    it.addOns,
                    it.selectedId,
                    it.disabledId,
                    it.roomNumber,
                )

                is RoomPreferencesEvents.DisplayErrorMessage -> {
                    toggleFullScreenLoaderVisibility(false)
                    displayErrorMessage(errorMessage = it.errorMsg, navigateBack = it.navigateBack)
                }
            }
        }
    }

    private fun navigateToRoomSubPreferences(
        @StringRes titleRes: Int,
        addOns: List<RoomAddOn>,
        selectedId: String?,
        disabledId: String?,
        roomNumber: Int,
    ) {
        findNavController().navigateSafe(
            RoomPreferencesFragmentDirections
                .actionRoomPreferencesFragmentToRoomSubPreferencesFragment(
                    titleRes = titleRes,
                    addOns = addOns.toTypedArray(),
                    selectedId = selectedId,
                    disabledId = disabledId,
                    roomNum = roomNumber,
                ),
        )
    }
}
