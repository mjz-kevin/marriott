package com.marriott.mrt.v10.features.loyalty.sub_features.settings.room_preferences.view

import android.os.Bundle
import android.view.View
import androidx.annotation.StringRes
import androidx.compose.material3.SnackbarDuration
import androidx.compose.runtime.Composable
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.marriott.mrt.R
import com.marriott.mrt.core.vm.observeEvents
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseComposeFragment
import com.marriott.mrt.v10.features.loyalty.account_hub.preferences.view.AccountHubPreferencesFragment.Companion.PREFERENCES_SAVED_RESULT
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.room_preferences.edit_room_preferences.view.EditSettingsRoomPreferencesFragment
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.room_preferences.utils.RoomSubPreferencesModel
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.room_preferences.view_model.SettingsRoomPreferencesEvents
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.room_preferences.view_model.SettingsRoomPreferencesViewModel
import com.marriott.mrt.v10.ui.common.navigation.getNavigationResult
import com.marriott.mrt.v10.ui.common.navigation.navigateSafe
import com.marriott.mrt.v10.ui.common.navigation.setNavigationResult
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class SettingsRoomPreferencesFragment :
        MarriottBaseComposeFragment<SettingsRoomPreferencesViewModel>() {

    override val viewModel: SettingsRoomPreferencesViewModel by viewModels()

    override fun getSignInDestinationId(): Int = R.id.myAccountSignedOutFragment

    @Composable
    override fun Content() {
        SettingsRoomPreferencesView(viewModel)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        findNavController().getNavigationResult<Pair<Int, String>>(
                EditSettingsRoomPreferencesFragment.ROOM_SUB_PREFERENCES_SELECTED_ADD_ON_ID
        )?.observe(viewLifecycleOwner) {
            viewModel.updateSubPrefState(it.first, it.second)
        }

        viewModel.observeEvents(lifecycleScope) {
            when (it) {
                SettingsRoomPreferencesEvents.NavigateBack -> navigateBack()
                is SettingsRoomPreferencesEvents.NavigateEditRoomPreference -> navigateEditRoomPreference(
                        it.titleRes,
                        it.selectedId,
                        it.addOns
                )

                is SettingsRoomPreferencesEvents.SavingSuccess -> {
                    findNavController().setNavigationResult(PREFERENCES_SAVED_RESULT, it.successMsg)
                    navigateBack()
                }

                is SettingsRoomPreferencesEvents.SavingError -> it.errorMsg?.let {
                    showAlertSnackbarWithUserDismiss(it, duration = SnackbarDuration.Short)
                }
            }
        }
    }

    private fun navigateEditRoomPreference(
            @StringRes titleRes: Int,
            selectedId: String?,
            addOns: MutableList<RoomSubPreferencesModel>
    ) {
        findNavController().navigateSafe(
                SettingsRoomPreferencesFragmentDirections.actionRoomPreferencesFragmentToEditRoomPreferencesFragment(
                        titleRes,
                        addOns.toTypedArray(),
                        selectedId
                )
        )
    }

}
