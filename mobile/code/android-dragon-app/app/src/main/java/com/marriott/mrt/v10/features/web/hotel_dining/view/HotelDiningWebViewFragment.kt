package com.marriott.mrt.v10.features.web.hotel_dining.view

import android.os.Bundle
import android.view.View
import androidx.activity.OnBackPressedCallback
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.marriott.mrt.v10.features.web.base.view.BaseWebViewFragment
import com.marriott.mrt.v10.features.web.hotel_dining.view_model.HotelDiningWebViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class HotelDiningWebViewFragment : BaseWebViewFragment<HotelDiningWebViewModel>() {

    override val viewModel: HotelDiningWebViewModel by viewModels()

    private val args: HotelDiningWebViewFragmentArgs by navArgs()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        viewModel.init(args.url, args.token, args.tripId)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.fragmentWebviewCloseButtonImageView.setOnClickListener {
            viewModel.exitHotelDining()
        }
        viewModel.observeHotelDiningEvents(lifecycle) { event ->
            when (event) {
                is HotelDiningWebViewEvents.DisplayErrorMessage -> displayErrorMessage(event.message)
            }
        }
    }

    override fun addOnBackPressedDispatcher() {
        activity?.onBackPressedDispatcher?.addCallback(
                viewLifecycleOwner, // LifecycleOwner
                object : OnBackPressedCallback(true) {
                    override fun handleOnBackPressed() {
                        binding.fragmentWebviewWebView.let {
                            if (it.canGoBack() && !viewModel.isExitHotelDining) {
                                it.goBack()
                                return
                            }
                        }
                        close()
                    }
                }
        )
    }

    // overriding close avoids an issue where the click listener gets
    // sometimes overwritten by the one set in onViewCreated
    override fun close() {
        findNavController().popBackStack()
    }

}
