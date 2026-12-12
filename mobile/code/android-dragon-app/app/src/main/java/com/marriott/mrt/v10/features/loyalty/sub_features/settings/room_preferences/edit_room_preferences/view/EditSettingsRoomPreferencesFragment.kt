package com.marriott.mrt.v10.features.loyalty.sub_features.settings.room_preferences.edit_room_preferences.view

import android.content.Context
import android.os.Bundle
import android.view.View
import androidx.compose.runtime.Composable
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.marriott.mrt.R
import com.marriott.mrt.core.vm.observeEvents
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseComposeFragment
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.room_preferences.edit_room_preferences.view_model.EditSettingsRoomPreferencesEvents
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.room_preferences.edit_room_preferences.view_model.EditSettingsRoomPreferencesViewModel
import com.marriott.mrt.v10.ui.common.navigation.setNavigationResult
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class EditSettingsRoomPreferencesFragment :
        MarriottBaseComposeFragment<EditSettingsRoomPreferencesViewModel>() {

    private val args by navArgs<EditSettingsRoomPreferencesFragmentArgs>()

    override val viewModel: EditSettingsRoomPreferencesViewModel by viewModels()

    companion object {
        const val ROOM_SUB_PREFERENCES_SELECTED_ADD_ON_ID = "ROOM_SUB_PREFERENCES_SELECTED_ADD_ON_ID"
    }

    // For Jetpack Compose conversion: This cannot be removed until Compose navigation is used.
    // Reason: A composable BackHandler would be triggered by calling navigateBack() (implemented in onViewCreated)
    override fun onAttach(context: Context) {
        super.onAttach(context)

        requireActivity().onBackPressedDispatcher.addCallback(
                this, // LifecycleOwner
                object : androidx.activity.OnBackPressedCallback(true) {
                    override fun handleOnBackPressed() {
                        //set flag to false which controls the callback is removed(true for add) to the dispatcher
                        isEnabled = false
                        viewModel.onBackClicked()
                    }
                }
        )
    }

    @Composable
    override fun Content() {
        EditSettingsRoomPreferencesView(viewModel)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel.observeEvents(lifecycle) {
            when (it) {
                is EditSettingsRoomPreferencesEvents.NavigateBackWithAddOn -> {
                    findNavController().setNavigationResult(
                            ROOM_SUB_PREFERENCES_SELECTED_ADD_ON_ID,
                            Pair(it.labelResId, it.selectedAddOn)
                    )
                    navigateBack()
                }
            }
        }

        viewModel.buildTiles(args.titleRes, args.addOns.toList(), args.selectedId)
    }

    override fun getSignInDestinationId(): Int = R.id.myAccountSignedOutFragment
}
