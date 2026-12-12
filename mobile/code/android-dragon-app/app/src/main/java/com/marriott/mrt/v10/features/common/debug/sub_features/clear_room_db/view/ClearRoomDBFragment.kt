package com.marriott.mrt.v10.features.common.debug.sub_features.clear_room_db.view

import android.os.Bundle
import android.view.View
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.marriott.mrt.R
import com.marriott.mrt.core.vm.observeEvents
import com.marriott.mrt.databinding.PlatformFragmentClearRoomDb10Binding
import com.marriott.mrt.v10.core.android_components.view.DESTINATION_NO_SIGN_IN_REQUIRED
import com.marriott.mrt.v10.core.android_components.view.Inflater
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseViewDataBindingFragment
import com.marriott.mrt.v10.features.common.debug.sub_features.clear_room_db.sub_features.table.view.RoomDBTableFragmentArgs
import com.marriott.mrt.v10.features.common.debug.sub_features.clear_room_db.view_model.ClearRoomDBEvents
import com.marriott.mrt.v10.features.common.debug.sub_features.clear_room_db.view_model.ClearRoomDBViewModel
import com.marriott.mrt.v10.ui.common.navigation.navigateSafe
import dagger.hilt.android.AndroidEntryPoint

/**
 * Fragment for List of Room DB Tables that can have data cleared
 */
@AndroidEntryPoint
class ClearRoomDBFragment : MarriottBaseViewDataBindingFragment<PlatformFragmentClearRoomDb10Binding, ClearRoomDBViewModel>() {

    override val viewModel: ClearRoomDBViewModel by viewModels()
    override fun bindingInflater(): Inflater<PlatformFragmentClearRoomDb10Binding> = PlatformFragmentClearRoomDb10Binding::inflate

    override fun getSignInDestinationId() = DESTINATION_NO_SIGN_IN_REQUIRED

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel.observeEvents(lifecycleScope) {
            when (it) {
                ClearRoomDBEvents.NavigateBack -> navigateBack()

                is ClearRoomDBEvents.NavigateToTable -> {
                    findNavController().navigateSafe(
                            resId = R.id.action_clearRoomDBFragment_to_roomDBTableFragment,
                            args = RoomDBTableFragmentArgs(roomDBTable = it.roomDBTable).toBundle()
                    )
                }
            }
        }
    }
}
