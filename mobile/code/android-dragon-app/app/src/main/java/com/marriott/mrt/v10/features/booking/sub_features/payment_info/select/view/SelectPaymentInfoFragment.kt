package com.marriott.mrt.v10.features.booking.sub_features.payment_info.select.view

import android.os.Bundle
import android.view.View
import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.Dp
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.marriott.mrt.v10.core.android_components.view.ComposeSnackbarHostProvider
import com.marriott.mrt.v10.core.android_components.view.DESTINATION_NO_SIGN_IN_REQUIRED
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseViewModelComposableFragmentV2
import com.marriott.mrt.v10.core.repositories.booking.BookingDeepLinkBuilder.Companion.BOOKING_DEEP_LINK_TRIP_ID
import com.marriott.mrt.v10.features.booking.sub_features.payment_info.select.view_model.SelectPaymentInfoEvents
import com.marriott.mrt.v10.features.booking.sub_features.payment_info.select.view_model.SelectPaymentInfoViewModel
import com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view.REVIEW_RESERVATION_API_ERROR_MESSAGE
import com.marriott.mrt.v10.features.web.WebController
import com.marriott.mrt.v10.ui.common.navigation.getNavigationResult
import com.marriott.mrt.v10.ui.common.navigation.navigateSafe
import com.marriott.mrt.v10.ui.common.navigation.setNavigationResult
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class SelectPaymentInfoFragment : MarriottBaseViewModelComposableFragmentV2<SelectPaymentInfoViewModel>() {

    @Inject
    lateinit var webController: WebController

    override val viewModel: SelectPaymentInfoViewModel by viewModels()

    private var measuredBottomBarPadding: Dp = Dp.Unspecified

    override val composeSnackbarBottomPadding: Dp
        get() = measuredBottomBarPadding.takeIf { it != Dp.Unspecified }
            ?: super.composeSnackbarBottomPadding

    override fun getSignInDestinationId() = DESTINATION_NO_SIGN_IN_REQUIRED

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.getString(BOOKING_DEEP_LINK_TRIP_ID)?.let {
            viewModel.initializeBookingFromReservation(it)
        }
        arguments?.clear()
    }

    @Composable
    override fun Content() {
        SelectPaymentInfoUi(
            onBottomBarHeightChanged = { padding ->
                measuredBottomBarPadding = padding
                if (isResumed) {
                    (activity as? ComposeSnackbarHostProvider)?.setSnackbarBottomPadding(padding)
                }
            },
        ).BuildUI(
            state = viewModel.getCurrentComposeState(),
            processIntent = viewModel::processIntent,
        )
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        findNavController().getNavigationResult<String>(REVIEW_RESERVATION_API_ERROR_MESSAGE)
            ?.observe(viewLifecycleOwner) {
                trackApiError(it)
            }

        viewModel.observeEvents(viewLifecycleOwner) {
            when (it) {
                SelectPaymentInfoEvents.NavigateBack -> navigateBack()
                SelectPaymentInfoEvents.NavigateToAddPaymentInfo -> navigateToAddPaymentInfo()
                SelectPaymentInfoEvents.OnSaveSelection -> navigateBack()
                is SelectPaymentInfoEvents.NavigateToCoBrandWebView -> startCoBrandWebView(it.url)
                is SelectPaymentInfoEvents.NavigateToEditPaymentInfo -> navigateToEditPaymentInfo(it.id)
                is SelectPaymentInfoEvents.DisplayFullScreenProgressLoader -> toggleFullScreenLoaderVisibility(
                    isVisible = it.isVisible,
                )

                is SelectPaymentInfoEvents.DisplayMessage -> showMessageSnackbarWithUserDismiss(it.message)
                is SelectPaymentInfoEvents.DisplayErrorMessage -> displayErrorMessage(
                    errorMessage = it.errorMessage,
                    navigateBack = it.navigateBack,
                )

                is SelectPaymentInfoEvents.TrackApiError -> trackApiError(it.errorMessage)
                SelectPaymentInfoEvents.ScrollToTop -> Unit
            }
        }
    }

    private fun navigateToAddPaymentInfo() {
        findNavController().navigateSafe(
            SelectPaymentInfoFragmentDirections.actionSelectPaymentInfoFragmentToAddEditPaymentInfoFragment(
                shouldNavigateBackToTrips = viewModel.shouldNavigateBackToTrips,
            ),
        )
    }

    private fun navigateToEditPaymentInfo(id: String) {
        findNavController().navigateSafe(
            SelectPaymentInfoFragmentDirections
                .actionSelectPaymentInfoFragmentToAddEditPaymentInfoFragment(
                    paymentMethodId = id,
                ),
        )
    }

    private fun startCoBrandWebView(url: String) {
        webController.openWeb(
            urlStr = url,
            fragment = this,
            useChromeTab = false,
        ) {
            findNavController().navigateSafe(
                SelectPaymentInfoFragmentDirections.actionSelectPaymentFragmentToCoBrandWebFragment(
                    webUrl = url,
                ),
            )
        }
    }

    private fun trackApiError(errorMessage: String) {
        findNavController().setNavigationResult(
            key = REVIEW_RESERVATION_API_ERROR_MESSAGE,
            result = errorMessage,
        )
    }

    private fun showMessageSnackbarWithUserDismiss(@StringRes message: Int) {
        showMessageSnackbarWithUserDismiss(messageResId = message)
    }
}
