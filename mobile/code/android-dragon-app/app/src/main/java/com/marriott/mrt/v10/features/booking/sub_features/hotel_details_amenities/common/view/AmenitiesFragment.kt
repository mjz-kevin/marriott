package com.marriott.mrt.v10.features.booking.sub_features.hotel_details_amenities.common.view

import android.os.Bundle
import android.view.View
import androidx.core.os.bundleOf
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.marriott.mrt.R
import com.marriott.mrt.core.vm.observeEvents
import com.marriott.mrt.v10.core.android_components.view.DESTINATION_NO_SIGN_IN_REQUIRED
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseComposeFragment
import com.marriott.mrt.v10.core.util.PhoneUtils.safeNavigateToDialer
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details_amenities.common.view_model.AmenitiesState
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details_amenities.common.view_model.AmenitiesViewModel
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details_amenities.common.view_model.HotelAmenitiesEvents
import com.marriott.mrt.v10.features.web.WebController
import com.marriott.mrt.v10.features.web.base.view.BaseWebViewFragment.Companion.KEY_ARG_WEBVIEW_URL
import com.marriott.mrt.v10.ui.common.navigation.navigateSafe
import javax.inject.Inject

abstract class AmenitiesFragment<S: AmenitiesState, U : AmenitiesViewModel<S>> :
        MarriottBaseComposeFragment<U>() {

    @Inject
    lateinit var webController: WebController

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        observeEvents()
    }

    open fun observeEvents() = viewModel.observeEvents(lifecycleScope) { event ->
        when (event) {
            is HotelAmenitiesEvents.NavigateBack -> navigateBack()
            is HotelAmenitiesEvents.NavigateToDialer -> safeNavigateToDialer(event.phoneNumber)
            is HotelAmenitiesEvents.NavigateToWebView -> startWebView(event.url)
            is HotelAmenitiesEvents.DisplayErrorMessage -> displayErrorMessage { viewModel.getSelectedProperty() }
            else -> {}
        }
    }

    override fun getSignInDestinationId(): Int = DESTINATION_NO_SIGN_IN_REQUIRED

    protected fun startWebView(url: String) {
        webController.openWeb(url, activity) {
            findNavController().navigateSafe(
                    R.id.webViewFragment,
                    bundleOf(KEY_ARG_WEBVIEW_URL to it)
            )
        }
    }
}
