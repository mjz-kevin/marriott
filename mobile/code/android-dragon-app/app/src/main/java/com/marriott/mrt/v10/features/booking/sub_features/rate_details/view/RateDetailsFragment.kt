package com.marriott.mrt.v10.features.booking.sub_features.rate_details.view

import android.os.Bundle
import android.view.View
import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.google.android.material.snackbar.Snackbar
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.HotelRoomRateRestrictedType
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseComposeBottomSheetDialogFragmentV2
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter
import com.marriott.mrt.v10.features.booking.sub_features.member_prompt.view.MemberPromptFragmentArgs
import com.marriott.mrt.v10.features.booking.sub_features.rate_details.view_model.RateDetailsEvents
import com.marriott.mrt.v10.features.booking.sub_features.rate_details.view_model.RateDetailsIntent
import com.marriott.mrt.v10.features.booking.sub_features.rate_details.view_model.RateDetailsViewModel
import com.marriott.mrt.v10.features.booking.sub_features.rate_list.view.RateListFragment
import com.marriott.mrt.v10.features.booking.sub_features.room_list.view_model.LegacyRoomListViewModel.Companion.REFRESH_ROOM_RATES
import com.marriott.mrt.v10.features.web.WebController
import com.marriott.mrt.v10.ui.common.navigation.navigateSafe
import com.marriott.mrt.v10.ui.common.navigation.navigateSafeNestedGraph
import com.marriott.mrt.v10.ui.common.navigation.setNavigationResult
import com.marriott.mrt.v10.ui.common.snackbar.MRTSnackbar
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

private const val PAGE_SOURCE = "Rate List|Rate Details"

@AndroidEntryPoint
class RateDetailsFragment : MarriottBaseComposeBottomSheetDialogFragmentV2<RateDetailsViewModel>() {

    override val viewModel: RateDetailsViewModel by viewModels()

    private val args: RateDetailsFragmentArgs by navArgs()

    @Inject
    lateinit var webController: WebController

    @Composable
    override fun Content() {
        RateDetailsScreen.BuildUI(
            state = viewModel.getCurrentComposeState(),
            processIntent = viewModel::processIntent,
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        viewModel.processIntent(
            RateDetailsIntent.InitRateDetails(
                isTerms = args.isTerms,
                confirmationNumber = args.tripId,
                isRateListScreen = args.isRateListScreen,
            ),
        )

        // clear any arguments so they aren't re-used.
        arguments?.clear()
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel.observeEvents(viewLifecycleOwner) { event ->
            when (event) {
                RateDetailsEvents.NavigateToReviewReservation -> navigateToReviewReservation()
                RateDetailsEvents.NavigateBack -> navigateUp()
                RateDetailsEvents.DisplayErrorMessage -> displayErrorMessage(
                    backCallback = { navigateUp() },
                    tryAgainCallback = { viewModel.processIntent(RateDetailsIntent.OnRetryClicked) },
                )

                RateDetailsEvents.NavigateToCustomizeYourStay -> navigateToCustomizeYourStay()

                is RateDetailsEvents.NavigateToMemberRate -> navigateToMemberRate(event.isQrvMemberRate)
                is RateDetailsEvents.ShowSnackBarToWebView -> displayCompleteBookingInBrowserSnackBar(
                    event.url,
                    event.message,
                )

                is RateDetailsEvents.NavigateToQrvRateVerification -> navigateToQrvRateVerification(event.rateType)
                RateDetailsEvents.NavigateToRoomListAndRefreshRates -> navigateToRoomListAndRefreshRates()
            }
        }
    }

    private fun navigateToReviewReservation() {
        findNavController().navigateSafe(R.id.action_rateDetailsFragment_to_reviewReservationFragment)
    }

    private fun navigateToCustomizeYourStay() {
        findNavController().navigateSafe(R.id.action_rateDetailsFragment_to_customizeYourStayDialogFragment)
    }

    private fun navigateToMemberRate(isQrvMemberRate: Boolean = false) {
        findNavController().navigateSafeNestedGraph(
            R.id.sign_in,
            R.id.memberPromptFragment,
            MemberPromptFragmentArgs(
                isQrvMemberRate = isQrvMemberRate,
                pageSource = if (isQrvMemberRate) {
                    "$PAGE_SOURCE|QRV Login and Join"
                } else {
                    PAGE_SOURCE
                },
            ).toBundle(),
        )
    }

    private fun displayCompleteBookingInBrowserSnackBar(url: String, @StringRes message: Int) {
        val snackbarHostView = view ?: return
        CrashReporter.leaveBreadCrumb(
            RateListFragment::class.java,
            "displayCompleteBookingInBrowserSnackBar",
            "weblink url: $url",
        )
        MRTSnackbar.makeMessageWithUserDismiss(
            snackbarHostView,
            message,
            Snackbar.LENGTH_INDEFINITE,
            dismissOnDetach = true,
        ).apply {
            addAction(R.string.CONTINUE_BUTTON_TITLE) {
                navigateToWebView(url)
                navigateUp()
            }
        }.show()
    }

    private fun navigateToWebView(url: String) {
        webController.openWeb(url, activity) {
            findNavController().navigateSafe(
                RateDetailsFragmentDirections.actionRateDetailsFragmentToWebViewFragment(url),
            )
        }
    }

    /**
     * When a user signs in for a QRV rate, navigate user back to Room List and refresh rates
     */
    private fun navigateToRoomListAndRefreshRates() {
        findNavController().setNavigationResult(REFRESH_ROOM_RATES, true, R.id.roomListFragment)
        findNavController().popBackStack(R.id.roomListFragment, inclusive = false)
    }

    private fun navigateToQrvRateVerification(rateType: HotelRoomRateRestrictedType) {
        findNavController().navigateSafe(
            directions = RateDetailsFragmentDirections.actionRateDetailsFragmentToRateVerificationFragment(
                rateType = rateType,
                pageSource = PAGE_SOURCE,
            ),
        )
    }
}
