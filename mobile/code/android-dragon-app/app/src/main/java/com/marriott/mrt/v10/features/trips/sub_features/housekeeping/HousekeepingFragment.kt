package com.marriott.mrt.v10.features.trips.sub_features.housekeeping

import android.os.Bundle
import android.view.View
import androidx.fragment.app.viewModels
import com.marriott.mrt.R
import com.marriott.mrt.core.vm.observeEvents
import com.marriott.mrt.databinding.TripsFragmentHousekeeping10Binding
import com.marriott.mrt.v10.core.android_components.view.Inflater
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseViewDataBindingFragment
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class HousekeepingFragment :
    MarriottBaseViewDataBindingFragment<TripsFragmentHousekeeping10Binding, HousekeepingViewModel>() {

    override val viewModel: HousekeepingViewModel by viewModels()

    override fun getSignInDestinationId(): Int = R.id.tripsSignedOutFragment

    override fun bindingInflater(): Inflater<TripsFragmentHousekeeping10Binding> {
        return TripsFragmentHousekeeping10Binding::inflate
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel.observeEvents(viewLifecycleOwner.lifecycle) { event ->
            when (event) {
                is HousekeepingEvent.NavigateBack -> navigateBack()
            }
        }
    }
}
