package com.marriott.mrt.v10.features.web.shuttle_tracker.view

import android.os.Bundle
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.navArgs
import com.marriott.mrt.v10.features.web.base.view.BaseWebViewFragment
import com.marriott.mrt.v10.features.web.shuttle_tracker.view_model.ShuttleTrackerWebViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class ShuttleTrackerWebViewFragment : BaseWebViewFragment<ShuttleTrackerWebViewModel>() {

    override val viewModel: ShuttleTrackerWebViewModel by viewModels()

    private val args: ShuttleTrackerWebViewFragmentArgs by navArgs()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        viewModel.init(args.url, args.tripId)
    }
}
