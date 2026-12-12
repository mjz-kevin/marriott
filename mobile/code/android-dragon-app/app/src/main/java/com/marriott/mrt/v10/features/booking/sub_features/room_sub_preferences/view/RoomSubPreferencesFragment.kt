package com.marriott.mrt.v10.features.booking.sub_features.room_sub_preferences.view

import android.os.Bundle
import android.view.View
import androidx.compose.runtime.Composable
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.marriott.mrt.core.vm.observeEvents
import com.marriott.mrt.v10.core.android_components.view.DESTINATION_NO_SIGN_IN_REQUIRED
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseComposeFragment
import com.marriott.mrt.v10.features.booking.sub_features.room_sub_preferences.view_model.RoomSubPreferencesEvents
import com.marriott.mrt.v10.features.booking.sub_features.room_sub_preferences.view_model.RoomSubPreferencesViewModel
import com.marriott.mrt.v10.ui.common.navigation.setNavigationResult
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class RoomSubPreferencesFragment :
    MarriottBaseComposeFragment<RoomSubPreferencesViewModel>() {

    companion object {
        private val TAG: String by lazy { RoomSubPreferencesFragment::class.java.simpleName }
        const val ROOM_SUB_PREFERENCES_SELECTED_ADD_ON_ID =
                "ROOM_SUB_PREFERENCES_SELECTED_ADD_ON_ID"
    }

    override val viewModel: RoomSubPreferencesViewModel by viewModels()

    private val args: RoomSubPreferencesFragmentArgs by navArgs()

    override fun getSignInDestinationId() = DESTINATION_NO_SIGN_IN_REQUIRED

    @Composable
    override fun Content() {
        RoomSubPreferencesView(viewModel = viewModel)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel.observeEvents(lifecycleScope) {
            when (it) {
                is RoomSubPreferencesEvents.NavigateToRoomPreferences -> {
                    findNavController().setNavigationResult(
                            ROOM_SUB_PREFERENCES_SELECTED_ADD_ON_ID,
                            Pair(it.titleRes, it.selectedAddOnId)
                    )
                    navigateBack()
                }
            }
        }

        activity?.onBackPressedDispatcher?.addCallback(
                viewLifecycleOwner,
                object : androidx.activity.OnBackPressedCallback(true) {
                    override fun handleOnBackPressed() {
                        isEnabled = false
                        viewModel.onBackClicked()
                    }
                }
        )

        viewModel.buildSubPreferencesTiles(
                args.titleRes,
            args.addOns.toList(),
            args.selectedId,
            args.disabledId
        )
    }

}
