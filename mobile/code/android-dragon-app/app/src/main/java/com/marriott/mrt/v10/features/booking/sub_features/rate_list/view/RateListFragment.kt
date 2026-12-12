package com.marriott.mrt.v10.features.booking.sub_features.rate_list.view

import android.os.Bundle
import android.view.View
import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.google.android.material.snackbar.Snackbar
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.HotelRoomRateRestrictedType
import com.marriott.mrt.core.extensions.getOrFalse
import com.marriott.mrt.v10.core.android_components.view.DESTINATION_NO_SIGN_IN_REQUIRED
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseViewModelComposableFragmentV2
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details_photos.photo.view.PhotoFragmentArgs
import com.marriott.mrt.v10.features.booking.sub_features.member_prompt.view.MemberPromptFragmentArgs
import com.marriott.mrt.v10.features.booking.sub_features.rate_details.view.RateDetailsFragmentArgs
import com.marriott.mrt.v10.features.booking.sub_features.rate_list.view_model.RATE_LIST_TRACKING_PAGE_NAME
import com.marriott.mrt.v10.features.booking.sub_features.rate_list.view_model.RateListEvents
import com.marriott.mrt.v10.features.booking.sub_features.rate_list.view_model.RateListViewModel
import com.marriott.mrt.v10.features.booking.sub_features.rate_verification.view.RateVerificationFragmentArgs
import com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view.REVIEW_RESERVATION_PURCHASE_POINTS_SELECTED
import com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view.REVIEW_RESERVATION_TERMINAL_ERROR
import com.marriott.mrt.v10.features.booking.sub_features.room_list.view_model.LegacyRoomListViewModel.Companion.REFRESH_ROOM_RATES
import com.marriott.mrt.v10.features.web.WebController
import com.marriott.mrt.v10.features.web.qrv_corporate.view.RESULT_KEY_QRV_CORPORATE
import com.marriott.mrt.v10.ui.common.navigation.getNavigationResult
import com.marriott.mrt.v10.ui.common.navigation.getNavigationResultForEntry
import com.marriott.mrt.v10.ui.common.navigation.navigateSafe
import com.marriott.mrt.v10.ui.common.navigation.navigateSafeNestedGraph
import com.marriott.mrt.v10.ui.common.navigation.removeNavigationResult
import com.marriott.mrt.v10.ui.common.navigation.setNavigationResult
import com.marriott.mrt.v10.ui.common.snackbar.MRTSnackbar
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

private const val PAGE_SOURCE = "Rate List"

/**
 * Fragment which contains the UI for Rate List screen for RLM redesign
 *
 * https://confluence.marriott.com/pages/viewpage.action?pageId=356567061
 */
@AndroidEntryPoint
class RateListFragment :
    MarriottBaseViewModelComposableFragmentV2<RateListViewModel>() {

    override val viewModel: RateListViewModel by viewModels()

    override val pageName = RATE_LIST_TRACKING_PAGE_NAME

    @Inject
    lateinit var webController: WebController

    override fun getSignInDestinationId() = DESTINATION_NO_SIGN_IN_REQUIRED

    @Composable
    override fun Content() {
        BuildUIRateListScreen(
            state = viewModel.getCurrentComposeState(),
            processIntent = viewModel::processIntent,
        )
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel.startEmbraceMoment()
        viewModel.observeEvents(viewLifecycleOwner) {
            when (it) {
                RateListEvents.NavigateBack -> navigateBack()
                RateListEvents.NavigateToRoomListAndRefreshRates -> navigateToRoomListAndRefreshRates()
                RateListEvents.NavigateToRoomDetails -> navigateToRoomDetails()
                RateListEvents.NavigateToReviewReservation -> navigateToReviewReservation()
                RateListEvents.NavigateToFreeNightAwardsInfo -> navigateToFreeNightAwardsInfo()
                RateListEvents.NavigateToRateDetails -> navigateToRateDetails()
                RateListEvents.NavigateToCustomizeYourStay -> navigateToCustomizeYourStay()
                is RateListEvents.NavigateToMemberRate -> navigateToMemberRate(it.isQrvMemberRate)
                is RateListEvents.NavigateToQrvRateVerification -> navigateToQrvRateVerification(it.rateType)
                is RateListEvents.DisplayMessage -> MRTSnackbar.makeMessageWithUserDismiss(
                    requireView(),
                    it.message
                ).show()

                is RateListEvents.DisplayErrorMessage -> displayErrorMessage(
                    errorMessage = it.errorMessage,
                    navigateBack = it.navigateBack
                )

                is RateListEvents.ShowSnackBarToWebView -> displayCompleteBookingInBrowserSnackBar(
                    it.url,
                    it.message
                )

                is RateListEvents.NavigateToPhotoFragment -> navigateToPhotoFragment(
                    it.category,
                    it.imageUrl
                )

                is RateListEvents.CompleteBookingInBrowser -> navigateToWebView(it.url)
                is RateListEvents.DisplayFullScreenProgressLoader -> toggleFullScreenLoaderVisibility(
                    it.isVisible
                )
            }
        }

        navigationResultListener()
        initFragmentResultListener()
        viewModel.trackRoomInfo()
    }

    /**
     * When a user has an issue with their booking and they agree to fix it,
     * this function takes them to the webview to continue their booking
     * In this instance, they will be navigating back from reservationFragment
     */
    private fun navigationResultListener() {
        if (findNavController().getNavigationResult<Boolean>(
                REVIEW_RESERVATION_PURCHASE_POINTS_SELECTED
            )?.value.getOrFalse()
        ) {
            viewModel.openBrowserAndContinueBookingInBrowser()
            findNavController().removeNavigationResult<Boolean>(
                REVIEW_RESERVATION_PURCHASE_POINTS_SELECTED
            )
        }

        if (findNavController().getNavigationResult<Boolean>(
                REVIEW_RESERVATION_TERMINAL_ERROR
            )?.value.getOrFalse()
        ) {
            findNavController().removeNavigationResult<Boolean>(REVIEW_RESERVATION_TERMINAL_ERROR)
            findNavController().setNavigationResult(REFRESH_ROOM_RATES, true)
            viewModel.reservationErrorNavigateBack()
        }
    }

    private fun initFragmentResultListener() {
        findNavController().run {
            getNavigationResultForEntry<Boolean>(R.id.rateListFragment, RESULT_KEY_QRV_CORPORATE)
                ?.observe(viewLifecycleOwner) { success ->
                    getBackStackEntry(R.id.rateListFragment).savedStateHandle.remove<Boolean>(RESULT_KEY_QRV_CORPORATE)
                    if (success) {
                        MRTSnackbar.makeMessageAutoDismiss(
                            messageResId = R.string.CORPORATE_VERIFIED_SUCCESSFUL_MESSAGE,
                            view = requireActivity().window.decorView,
                        ).addAction(R.string.GENERAL_DISMISS_BUTTON).show()

                        navigateToRoomListAndRefreshRates()
                    } else {
                        MRTSnackbar.makeAlertWithUserDismiss(
                            messageResId = R.string.CORPORATE_VERIFIED_FAILED_MESSAGE,
                            view = requireActivity().window.decorView,
                        ).show()
                    }
                }
        }
    }

    private fun navigateToPhotoFragment(category: String?, imageUrl: String) {
        val args = PhotoFragmentArgs(roomType = category, image = imageUrl)
        findNavController().navigateSafeNestedGraph(
            nestedGraphId = R.id.shared_booking_10,
            resId = R.id.photoFragment,
            args = args.toBundle()
        )
    }

    private fun displayCompleteBookingInBrowserSnackBar(url: String, @StringRes message: Int) {
        CrashReporter.leaveBreadCrumb(
            RateListFragment::class.java,
            "displayCompleteBookingInBrowserSnackBar",
            "weblink url: $url"
        )

        MRTSnackbar.makeMessageWithUserDismiss(
            requireView(),
            message,
            Snackbar.LENGTH_INDEFINITE,
            dismissOnDetach = true
        ).apply {
            addAction(R.string.CONTINUE_BUTTON_TITLE) {
                navigateToWebView(url)
                dismiss()
            }
        }.show()
    }

    private fun navigateToWebView(url: String) {
        webController.openWeb(url, activity) {
            findNavController().navigateSafe(
                RateListFragmentDirections.actionRateListFragmentToWebFragment(url)
            )
        }
    }

    private fun navigateToReviewReservation() {
        findNavController().navigateSafe(R.id.action_rateListFragment_to_reviewReservationFragment)
    }

    private fun navigateToMemberRate(isQrvMemberRate: Boolean = false) {
        findNavController().navigateSafeNestedGraph(
            R.id.sign_in,
            R.id.memberPromptFragment,
            MemberPromptFragmentArgs(
                isQrvMemberRate = isQrvMemberRate,
                pageSource = if (isQrvMemberRate) {
                    "${PAGE_SOURCE}|QRV Login and Join"
                } else {
                    PAGE_SOURCE
                },
            ).toBundle()
        )
    }

    private fun navigateToRoomDetails() {
        findNavController().navigateSafeNestedGraph(
            R.id.shared_booking_10,
            R.id.roomDetailsFragment
        )
    }

    private fun navigateToRateDetails() {
        val args = RateDetailsFragmentArgs(isRateListScreen = true)
        findNavController().navigateSafeNestedGraph(
            nestedGraphId = R.id.shared_booking_10,
            resId = R.id.rateDetailsFragment,
            args = args.toBundle()
        )
    }

    private fun navigateToFreeNightAwardsInfo() {
        findNavController().navigateSafe(
            R.id.action_rateListFragment_to_freeNightAwardsInfoFragment
        )
    }

    private fun navigateToCustomizeYourStay() {
        CrashReporter.leaveBreadCrumb(
            RateListFragment::class.java,
            "navigateToNonRoomProducts",
            "User is directed to select NRPs"
        )
        findNavController().navigateSafe(
            R.id.action_rateListFragment_to_customizeYourStayDialogFragment
        )
    }

    /**
     * When a user signs in for a QRV rate, navigate user back to Room List and refresh rates
     */
    private fun navigateToRoomListAndRefreshRates() {
        findNavController().setNavigationResult(REFRESH_ROOM_RATES, true, R.id.roomListFragment)
        findNavController().popBackStack(R.id.roomListFragment, inclusive = false)
    }

    private fun navigateToQrvRateVerification(rateType: HotelRoomRateRestrictedType) {
        findNavController().navigateSafeNestedGraph(
            nestedGraphId = R.id.shared_booking_10,
            resId = R.id.rateVerificationFragment,
            args = RateVerificationFragmentArgs(
                rateType = rateType,
                pageSource = PAGE_SOURCE,
            ).toBundle()
        )
    }
}
