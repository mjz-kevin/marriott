package com.marriott.mrt.v10.features.common.debug.sub_features.clear_room_db.sub_features.table.view

import android.os.Bundle
import android.view.View
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.navArgs
import com.marriott.mrt.core.vm.observeEvents
import com.marriott.mrt.databinding.PlatformFragmentRoomDbTable10Binding
import com.marriott.mrt.v10.core.android_components.view.DESTINATION_NO_SIGN_IN_REQUIRED
import com.marriott.mrt.v10.core.android_components.view.Inflater
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseViewDataBindingFragment
import com.marriott.mrt.v10.features.common.debug.sub_features.clear_room_db.sub_features.table.view_model.RoomDBTableEvents
import com.marriott.mrt.v10.features.common.debug.sub_features.clear_room_db.sub_features.table.view_model.RoomDBTableViewModel
import com.marriott.mrt.v10.ui.common.snackbar.MRTSnackbar
import dagger.hilt.android.AndroidEntryPoint

/**
 * Fragment for Room DB Table that can have data cleared
 */
@AndroidEntryPoint
class RoomDBTableFragment : MarriottBaseViewDataBindingFragment<PlatformFragmentRoomDbTable10Binding, RoomDBTableViewModel>() {

    override val viewModel: RoomDBTableViewModel by viewModels()

    private val args: RoomDBTableFragmentArgs by navArgs()

    override fun bindingInflater(): Inflater<PlatformFragmentRoomDbTable10Binding> = PlatformFragmentRoomDbTable10Binding::inflate

    override fun getSignInDestinationId() = DESTINATION_NO_SIGN_IN_REQUIRED

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel.initializedRoomDBTable(args.roomDBTable)

        viewModel.observeEvents(lifecycleScope) {
            when (it) {
                RoomDBTableEvents.NavigateBack -> navigateBack()
                is RoomDBTableEvents.ShowMessage ->
                    MRTSnackbar.makeMessageWithUserDismiss(binding.root, it.message).show()
            }
        }
    }
}
