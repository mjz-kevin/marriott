package com.marriott.mrt.v10.features.booking.sub_features.offer_details.view

import android.os.Bundle
import android.view.View
import androidx.core.os.bundleOf
import androidx.core.view.doOnLayout
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.marriott.mrt.R
import com.marriott.mrt.core.extensions.startShareIntent
import com.marriott.mrt.core.vm.observeEvents
import com.marriott.mrt.databinding.FragmentOfferDetails10Binding
import com.marriott.mrt.v10.core.actionable_share.ActionableShareReceiver
import com.marriott.mrt.v10.core.analytics.MarriottAnalyticsConstants
import com.marriott.mrt.v10.core.android_components.view.DESTINATION_NO_SIGN_IN_REQUIRED
import com.marriott.mrt.v10.core.android_components.view.Inflater
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseViewDataBindingFragment
import com.marriott.mrt.v10.core.util.DeviceUtils.dp
import com.marriott.mrt.v10.features.booking.sub_features.calendar.search.view.BookingCalendarDialogFragmentArgs
import com.marriott.mrt.v10.features.booking.sub_features.offer_details.view_model.OfferDetailsEvents
import com.marriott.mrt.v10.features.booking.sub_features.offer_details.view_model.OfferDetailsViewModel
import com.marriott.mrt.v10.features.booking.sub_features.search_results.view.SearchResultsFragment
import com.marriott.mrt.v10.features.search.sub_features.flex.view.FlexBookingCalendarDialogFragmentArgs
import com.marriott.mrt.v10.ui.common.navigation.navigateSafe
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class OfferDetailsFragment :
    MarriottBaseViewDataBindingFragment<FragmentOfferDetails10Binding, OfferDetailsViewModel>() {

    companion object {
        val TAG: String by lazy { OfferDetailsFragment::class.simpleName ?: "OfferDetailsFragment" }

        private const val PEEK_HEIGHT_PERCENT = 0.7
        private const val TOOL_BAR_OFFSET = 80
    }

    override val viewModel: OfferDetailsViewModel by viewModels()

    private val args: OfferDetailsFragmentArgs by navArgs()

    override fun bindingInflater(): Inflater<FragmentOfferDetails10Binding> {
        return FragmentOfferDetails10Binding::inflate
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        // load offer details from navigation args (if we have them), forcing refresh to accommodate authentication changes
        viewModel.fetchOfferDetails(
                offerId = args.offerId,
                offerOriginPageName = args.originPageName,
                offerIsFromHotelDetails = args.isFromHotelDetails,
                offerFallbackImageRes = args.fallbackImageRes
        )

        viewModel.observeEvents(lifecycleScope) {
            when (it) {
                OfferDetailsEvents.NavigateBack -> navigateBack()
                is OfferDetailsEvents.NavigateToSearchLocation -> navigateToSearchLocation()

                is OfferDetailsEvents.NavigateToFlexCalendar -> navigateToFlexCalendar()

                OfferDetailsEvents.NavigateToRoomList -> navigateToRoomList()
                is OfferDetailsEvents.DisplayErrorMessage -> displayErrorMessage(
                        errorMessageResId = it.errorResId,
                        navigateBack = true
                )
                // This is a workaround until APP-35222 is fixed by platform
                is OfferDetailsEvents.NavigateBackThenDisplayErrorMessage -> displayErrorMessage(
                        errorMessage = it.errorMessage,
                        navigateBack = true,
                        view = activity?.window?.decorView?.rootView ?: binding.root
                )

                is OfferDetailsEvents.OnShareClicked -> it.offerUrl?.let { offerUrl ->
                    context?.startShareIntent(
                            text = offerUrl,
                            pageName = it.pageName,
                            location = MarriottAnalyticsConstants.Common.Value.LONG_PRESS_MENU,
                            broadcastReceiver = ActionableShareReceiver()
                    )
                }

                is OfferDetailsEvents.NavigateToCalendar -> navigateToCalendar(
                        it.showOfferNudge,
                        it.isMGPYourSearchEnabled
                )

                is OfferDetailsEvents.NavigateToTerms -> navigateToTerms(it.terms)
            }
        }

        setupBottomSheetAndToolbar()
    }

    override fun getSignInDestinationId() = DESTINATION_NO_SIGN_IN_REQUIRED

    private fun setupBottomSheetAndToolbar() {
        val bottomBehavior = BottomSheetBehavior.from(binding.offerDetailsBottomSheetContainer)
        bottomBehavior.state = BottomSheetBehavior.STATE_COLLAPSED
        binding.offerDetailsRootLayout.doOnLayout {
            bottomBehavior.setPeekHeight(
                    (binding.offerDetailsRootLayout.height * PEEK_HEIGHT_PERCENT).toInt(),
                    false
            )
        }

        // tool bar
        bottomBehavior.expandedOffset = TOOL_BAR_OFFSET.dp()

        bottomBehavior.addBottomSheetCallback(object : BottomSheetBehavior.BottomSheetCallback() {
            override fun onSlide(bottomSheet: View, slideOffset: Float) {}
            override fun onStateChanged(bottomSheet: View, newState: Int) {
                viewModel.setToolbarVisibility(newState == BottomSheetBehavior.STATE_EXPANDED)
            }
        })

        binding.offerDetailsToolbar.menu.findItem(R.id.action_share).contentDescription =
                "${getString(R.string.SHARE_SHEET_SHARE)} ${getString(R.string.BUTTON_ADA)}"
        binding.offerDetailsToolbar.navigationContentDescription = getString(R.string.BACK_ADA)
        binding.offerDetailsToolbar.setNavigationOnClickListener { viewModel.onBackClicked() }
        binding.offerDetailsToolbar.menu.findItem(R.id.action_share).setOnMenuItemClickListener {
            viewModel.onShareClicked()
            true
        }
    }

    private fun navigateToSearchLocation() =
            findNavController().navigateSafe(R.id.action_offerDetailsFragment_to_locationInputDialogFragment)

    private fun navigateToCalendar(
            showOfferNudge: Boolean,
            isMGPYourSearchEnabled: Boolean
    ) {
        if (isMGPYourSearchEnabled) {
            val bundle = bundleOf(SearchResultsFragment.SHOW_YOUR_SEARCH_ARGS_KEY to true)
            findNavController().navigateSafe(
                    R.id.action_offerDetailsFragment_to_searchResultsFragment,
                    bundle
            )
        } else {
            val calendarArgs = BookingCalendarDialogFragmentArgs(
                    showOfferNudge = showOfferNudge,
                    moveToNextAfterApplying = true,
                    isFromHotelDetailsOffer = args.isFromHotelDetails,
            )
            findNavController().navigateSafe(
                    R.id.action_offerDetailsFragment_to_searchCalendarDialogFragment,
                    calendarArgs.toBundle(),
            )
        }
    }

    private fun navigateToFlexCalendar() {
        val flexCalendarArgs = FlexBookingCalendarDialogFragmentArgs(
                isFromHotelDetailsOffer = args.isFromHotelDetails,
        )
        findNavController().navigateSafe(
                R.id.action_offerDetailsFragment_to_flexBookingCalendarDialogFragment,
                flexCalendarArgs.toBundle(),
        )
    }

    private fun navigateToRoomList() {
        findNavController().navigateSafe(R.id.action_offerDetailsFragment_to_roomListFragment)
    }

    private fun navigateToTerms(terms: String) {
        findNavController().navigateSafe(
                OfferDetailsFragmentDirections.actionOfferDetailsFragmentToOfferDetailsTermsFragment(
                        terms = terms
                )
        )
    }
}
