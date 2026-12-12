package com.marriott.mrt.v10.features.booking.sub_features.guest_info.view

import android.os.Bundle
import android.view.View
import androidx.compose.runtime.Composable
import androidx.core.os.bundleOf
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import com.marriott.mrt.R
import com.marriott.mrt.v10.core.android_components.view.DESTINATION_NO_SIGN_IN_REQUIRED
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseViewModelComposableFragmentV2
import com.marriott.mrt.v10.features.booking.sub_features.guest_info.view_model.GuestInfoEvents
import com.marriott.mrt.v10.features.booking.sub_features.guest_info.view_model.GuestInfoViewModel
import com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view.REVIEW_RESERVATION_API_ERROR_MESSAGE
import com.marriott.mrt.v10.features.common.country_state.common.CountryOrStateListUtils
import com.marriott.mrt.v10.features.common.country_state.common.CountryOrStateSelectionData
import com.marriott.mrt.v10.features.common.country_state.view.CountryOrStateListFragmentArgs
import com.marriott.mrt.v10.features.web.WebController
import com.marriott.mrt.v10.features.web.base.view.BaseWebViewFragment
import com.marriott.mrt.v10.ui.common.navigation.getNavigationResult
import com.marriott.mrt.v10.ui.common.navigation.navigateSafe
import com.marriott.mrt.v10.ui.common.navigation.navigateSafeNestedGraph
import com.marriott.mrt.v10.ui.common.navigation.removeNavigationResult
import com.marriott.mrt.v10.ui.common.navigation.setNavigationResult
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class GuestInfoFragment :
    MarriottBaseViewModelComposableFragmentV2<GuestInfoViewModel>() {

    override val viewModel: GuestInfoViewModel by viewModels()

    @Inject
    lateinit var webController: WebController

    override fun getSignInDestinationId() = DESTINATION_NO_SIGN_IN_REQUIRED

    @Composable
    override fun Content() {
        GuestInfoUi().BuildUI(
            state = viewModel.getCurrentComposeState(),
            processIntent = viewModel::processIntent,
        )
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel.observeEvents(viewLifecycleOwner) {
            when (it) {
                GuestInfoEvents.NavigateBack -> findNavController().navigateUp()
                GuestInfoEvents.HideSoftKeyboard -> dismissKeyboard()
                GuestInfoEvents.AccessibilityErrorAnnouncement -> Unit
                is GuestInfoEvents.NavigateToWebView -> openDestinationUrlInWebView(it.destinationUrl)
                is GuestInfoEvents.DisplayErrorMessage -> displayErrorMessage(
                    errorMessage = it.errorMessage,
                    navigateBack = it.navigateBack
                )

                is GuestInfoEvents.TrackApiError -> findNavController().setNavigationResult(
                    key = REVIEW_RESERVATION_API_ERROR_MESSAGE,
                    result = it.errorMessage,
                )

                is GuestInfoEvents.NavigateToStateList -> navigateToCountryOrStateList(
                    selectedCountryCode = it.selectedCountryCode,
                    isRegionCodeSelect = false,
                    isStateList = true
                )

                is GuestInfoEvents.NavigateToCountryList -> navigateToCountryOrStateList(
                    selectedCountryCode = it.selectedCountryCode,
                    isRegionCodeSelect = it.isRegionCodeSelect,
                    isStateList = false
                )

                is GuestInfoEvents.ScrollToViewId -> Unit
            }
        }

        findNavController().getNavigationResult<CountryOrStateSelectionData>(
            CountryOrStateListUtils.KEY_COUNTRY_SELECT_RESULT
        )?.observe(viewLifecycleOwner) { selectedCountryOrState ->
            viewModel.setCountrySelection(
                countryCode = selectedCountryOrState.countryOrStateCode,
                countryName = selectedCountryOrState.countryOrStateName,
                regionCode = selectedCountryOrState.regionCode
            )
            findNavController().removeNavigationResult<CountryOrStateSelectionData>(
                CountryOrStateListUtils.KEY_COUNTRY_SELECT_RESULT
            )
        }

        findNavController().getNavigationResult<CountryOrStateSelectionData>(
            CountryOrStateListUtils.KEY_STATE_SELECT_RESULT
        )?.observe(viewLifecycleOwner) { selectedState ->
            viewModel.setStateSelection(selectedState.countryOrStateCode)
            findNavController().removeNavigationResult<CountryOrStateSelectionData>(
                CountryOrStateListUtils.KEY_STATE_SELECT_RESULT
            )
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.viewState
                    .collectLatest {
                        viewModel.checkInputValidity()
                    }
            }
        }
    }

    private fun navigateToCountryOrStateList(
        selectedCountryCode: String,
        isRegionCodeSelect: Boolean,
        isStateList: Boolean
    ) {
        findNavController().navigateSafeNestedGraph(
            nestedGraphId = R.id.sign_in,
            resId = R.id.countryListFragment,
            args = CountryOrStateListFragmentArgs(
                countryCode = selectedCountryCode,
                isRegionCodeSelect = isRegionCodeSelect,
                isStateList = isStateList
            ).toBundle()
        )
    }

    private fun openDestinationUrlInWebView(destinationUrl: String) {
        webController.openWeb(
            urlStr = destinationUrl,
            fragment = this,
        ) {
            findNavController().navigateSafe(
                resId = R.id.webViewFragment,
                args = bundleOf(BaseWebViewFragment.KEY_ARG_WEBVIEW_URL to it),
            )
            true
        }
    }
}
