package com.marriott.mrt.v10.features.trips.sub_features.nua.view

import android.os.Bundle
import android.view.View
import androidx.core.os.bundleOf
import androidx.fragment.app.viewModels
import androidx.lifecycle.coroutineScope
import androidx.navigation.NavOptions
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import androidx.navigation.navOptions
import com.marriott.mrt.R
import com.marriott.mrt.core.vm.observeEvents
import com.marriott.mrt.databinding.FragmentNuaRequestFlow10Binding
import com.marriott.mrt.v10.core.android_components.view.Inflater
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseViewDataBindingFragment
import com.marriott.mrt.v10.features.booking.sub_features.room_details.view.RoomDetailsFragmentArgs
import com.marriott.mrt.v10.features.common.main.MainActivity
import com.marriott.mrt.v10.features.trips.sub_features.nua.view_model.NUARequestFlowEvent
import com.marriott.mrt.v10.features.trips.sub_features.nua.view_model.NUARequestFlowViewModel
import com.marriott.mrt.v10.features.trips.sub_features.trip_updates.view.TripUpdatesFragment
import com.marriott.mrt.v10.ui.common.navigation.navigateSafe
import com.marriott.mrt.v10.ui.common.navigation.navigateSafeNestedGraph
import com.marriott.mrt.v10.ui.common.navigation.setNavigationResult
import com.marriott.mrt.v10.ui.common.snackbar.MRTSnackbar
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class NUARequestFlowFragment :
        MarriottBaseViewDataBindingFragment<FragmentNuaRequestFlow10Binding, NUARequestFlowViewModel>() {

    companion object {
        val TAG: String by lazy { NUARequestFlowFragment::class.simpleName ?: "NUARequestFlowFragment" }

        const val NUA_REQUEST_RESULT = "NUA_REQUEST_RESULT"
        const val NUA_REQUEST_TRIP_ID = "tripId"
        const val NUA_REQUEST_IS_EDIT = "isEdit"
        const val NUA_REQUEST_TO_TRIP_UPDATE_ON_SUCCESS = "NUA_REQUEST_TO_TRIP_UPDATE_ON_SUCCESS"
    }

    private val args by navArgs<NUARequestFlowFragmentArgs>()

    override val viewModel: NUARequestFlowViewModel by viewModels()

    override fun getSignInDestinationId(): Int =
            R.id.tripsSignedOutFragment

    override fun bindingInflater(): Inflater<FragmentNuaRequestFlow10Binding> =
            FragmentNuaRequestFlow10Binding::inflate

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel.setNUATripInfo(args.tripId, args.isEdit)
        viewModel.observeEvents(lifecycle.coroutineScope) {
            when (it) {
                NUARequestFlowEvent.BackPressed -> navigateBack()
                is NUARequestFlowEvent.Success -> handleSuccess()
                NUARequestFlowEvent.NavigateNUAInfo -> navigateToNUAInfo()
                is NUARequestFlowEvent.NavigateToRoomDetails -> navigateToRoomDetails(it.propertyCode, it.roomTypeId)
                is NUARequestFlowEvent.NavigateToTripRoomDetails -> navigateToTripRoomDetails(it.tripId)
                is NUARequestFlowEvent.Error -> displayErrorMessage(it.message)
            }
        }
    }

    private fun handleSuccess() {
        findNavController().setNavigationResult(NUA_REQUEST_RESULT, true)
        (activity as? MainActivity)?.mainCoordinatorLayout?.let { view ->
            MRTSnackbar.makeMessageWithUserDismiss(
                view = view,
                messageResId = R.string.SNA_REQUEST_SUCCESS,
                respectAnchor = false,
            ).show()
        }
        // if it's comes from GE screen to NUARequestFlow and submit the request,
        // it is navigate to trips update screen otherwise navigate back.
        if (arguments?.getBoolean(NUA_REQUEST_TO_TRIP_UPDATE_ON_SUCCESS) == true) {
            val bundle = bundleOf(
                    TripUpdatesFragment.TRIP_UPDATES_CONFIRMATION_NUMBER to args.tripId,
                    TripUpdatesFragment.TRIP_UPDATES_IS_FROM_PUSH to false
            )
            val navOptions: NavOptions = navOptions {
                popUpTo(R.id.nuaRequestFlowFragment) { inclusive = true }
            }
            findNavController().navigateSafe(
                    R.id.action_nuaRequest_to_tripUpdatesFragment,
                    args = bundle,
                    navOptions = navOptions
            )
        } else {
            navigateBack()
        }
    }

    private fun navigateToNUAInfo() {
        findNavController().navigate(NUARequestFlowFragmentDirections.actionNuaRequestToNuaInfoFragment())
    }

    private fun navigateToRoomDetails(propertyCode: String, roomTypeId: String) {
        val args = RoomDetailsFragmentArgs(propertyCode = propertyCode, roomTypeId = roomTypeId)
        findNavController().navigateSafeNestedGraph(
                nestedGraphId = R.id.shared_booking_10,
                resId = R.id.roomDetailsFragment,
                args = args.toBundle()
        )
    }

    private fun navigateToTripRoomDetails(tripId: String) {
        val args = RoomDetailsFragmentArgs(tripId = tripId)
        findNavController().navigateSafeNestedGraph(
                nestedGraphId = R.id.shared_booking_10,
                resId = R.id.roomDetailsFragment,
                args = args.toBundle()
        )
    }
}
