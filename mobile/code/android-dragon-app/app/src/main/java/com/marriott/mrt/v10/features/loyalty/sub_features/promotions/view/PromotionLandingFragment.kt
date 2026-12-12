package com.marriott.mrt.v10.features.loyalty.sub_features.promotions.view

import android.os.Bundle
import android.view.View
import androidx.compose.runtime.Composable
import androidx.core.os.bundleOf
import androidx.fragment.app.setFragmentResult
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.marriott.mrt.R
import com.marriott.mrt.core.extensions.startShareIntent
import com.marriott.mrt.core.vm.observeEvents
import com.marriott.mrt.v10.core.actionable_share.ActionableShareReceiver
import com.marriott.mrt.v10.core.analytics.MarriottAnalyticsConstants.Common.Value.LONG_PRESS_MENU
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseComposeFragment
import com.marriott.mrt.v10.core.deep_links.DeepLinkConstants
import com.marriott.mrt.v10.core.deep_links.DeepLinkUtils
import com.marriott.mrt.v10.core.util.ActionableSharingUtils
import com.marriott.mrt.v10.features.booking.common.MGPSearchUtils
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details.view.HotelDetailsFragment
import com.marriott.mrt.v10.features.booking.sub_features.offer_details.view.OfferDetailsFragmentArgs
import com.marriott.mrt.v10.features.common.utils.CommonConstants
import com.marriott.mrt.v10.features.loyalty.sub_features.promotions.view_model.PromotionEvents
import com.marriott.mrt.v10.features.loyalty.sub_features.promotions.view_model.PromotionsLandingViewModel
import com.marriott.mrt.v10.features.web.WebController
import com.marriott.mrt.v10.ui.common.navigation.MRTNavigationBuilder
import com.marriott.mrt.v10.ui.common.navigation.navigateSafe
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

/**
 *
 * Fragment which contains the UI for Promotion landing screen
 * https://marriott.invisionapp.com/console/N.App-Redesign---Loyalty-ckqn0bnyt7gzh01v2q5lyyey3/ckqn0n5nv7z0f01v25du2m3fb/
 */
@AndroidEntryPoint
class PromotionLandingFragment :
        MarriottBaseComposeFragment<PromotionsLandingViewModel>() {

    @Inject
    lateinit var webController: WebController

    override val viewModel: PromotionsLandingViewModel by viewModels()

    private val args: PromotionLandingFragmentArgs by navArgs()

    companion object {
        val TAG: String by lazy {
            PromotionLandingFragment::class.java.simpleName ?: "PromotionLandingFragment"
        }

        const val REQUEST_KEY_NAVIGATE_FROM_PROMOTION = "REQUEST_KEY_NAVIGATE_FROM_PROMOTION"
        const val RESULT_KEY_NAVIGATE_FROM_PROMOTION = "RESULT_KEY_NAVIGATE_FROM_PROMOTION"
    }

    @Composable
    override fun Content() {
        PromotionLandingView(viewModel = viewModel)
    }
    
    override fun getSignInDestinationId() = R.id.myAccountSignedOutFragment

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (arguments != null && args.promotionId.isNotEmpty()) {
            viewModel.deeplinkPromotionDetailsRedirection(
                    promotionId = args.promotionId,
                    registerNewPromotion = DeepLinkUtils.fidForIntent(activity?.intent) == DeepLinkConstants.Screen.PROMOTION_REGISTER
            )
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel.observeEvents(lifecycleScope) {
            when (it) {
                is PromotionEvents.NavigateToNewPromotion -> navigateToNewPromotionDetail(
                        it.promotionId,
                        it.registerNewPromotion
                )

                is PromotionEvents.NavigateToRegisteredPromotion -> navigateToRegisteredPromotionDetail(
                        it.promotionId,
                        it.isRegisteredClicked
                )

                is PromotionEvents.NavigateToPastPromotion -> navigateToPastPromotionDetail(
                        it.promotionId
                )

                is PromotionEvents.NavigateToRegisteredNotInProgressPromotion -> navigateToRegisteredNotInProgressPromotionDetail(
                        it.promotionId
                )

                is PromotionEvents.NavigateToShare -> requireContext().startShareIntent(
                        text = it.text,
                        broadcastReceiver = ActionableShareReceiver(),
                        pageName = it.analyticsPageName,
                        location = LONG_PRESS_MENU
                )

                is PromotionEvents.SharePromotionDetails -> ActionableSharingUtils.onSharePromotions(
                        context = requireContext(),
                        promotionTitle = it.promotionTitle,
                        promotionId = it.promotionId,
                        promotionImageUrl = it.promotionImageUrl,
                        isBypassInterruptEnabled = it.isBypassInterruptEnabled,
                        analyticsPageName = it.analyticsPageName
                )
                is PromotionEvents.CopyOfferDetails -> ActionableSharingUtils.copyToClipboard(
                                    activity,
                                    it.destinationUrl)
                is PromotionEvents.OnBackClicked -> {
                    setFragmentResult(
                            RESULT_KEY_NAVIGATE_FROM_PROMOTION,
                            bundleOf(
                                    REQUEST_KEY_NAVIGATE_FROM_PROMOTION to true
                            )
                    )
                    navigateBack()
                }

                is PromotionEvents.NavigateToBookAStay -> navigateToBookAStay(it.isMGPLocationSearchRedesignEnabled)
                is PromotionEvents.OnRegisterFailed -> showFailureMessage(it.message)
                PromotionEvents.OnRegisterSuccess -> showSuccessMessage()
                is PromotionEvents.PromotionNotAvailableError -> {
                    showPromotionNotAvailableErrorMessage()
                    if (arguments != null && args.promotionId.isNotEmpty()) {
                        arguments = null
                    }
                }

                is PromotionEvents.DisplayFullScreenProgressLoader -> toggleFullScreenLoaderVisibility(it.isVisible)
                is PromotionEvents.NavigateToOfferDetails -> navigateToOfferDetails(it.offerId, it.pageName)
                is PromotionEvents.NavigateToWeb -> navigateToWeb(it)
                is PromotionEvents.NavigateToHotelDetails -> navigateToHotelDetails(it.propertyCode)
                else -> {}
            }
        }
    }

    private fun navigateToNewPromotionDetail(promotionId: String, registerNewPromotion: Boolean = false) {
        val action = PromotionLandingFragmentDirections.actionPromotionLandingFragmentToNewPromotionDetailFragment(
                promotionId,
                registerNewPromotion
        )
        findNavController().navigateSafe(action)
    }

    private fun navigateToRegisteredPromotionDetail(promotionId: String, isRegisteredClicked: Boolean) {
        val action = PromotionLandingFragmentDirections.actionPromotionLandingFragmentToRegisteredPromotionDetailFragment(
                promotionId,
                isRegisteredClicked,
                arguments != null && args.promotionId.isNotEmpty()
        )
        findNavController().navigateSafe(action)
        if (arguments != null && args.promotionId.isNotEmpty()) {
            arguments = null
        }
    }

    private fun navigateToOfferDetails(offerId: String, pageName: String) {
        startActivity(
                MRTNavigationBuilder(R.navigation.home_10, R.id.offerDetailsFragment)
                        .addExtras(OfferDetailsFragmentArgs(offerId, pageName).toBundle())
                        .buildIntent(context)
        )
    }

    private fun navigateToHotelDetails(propertyCode: String) {
        val bundle = bundleOf(HotelDetailsFragment.HOTEL_DETAILS_PROPERTY_CODE to propertyCode)
        startActivity(
                MRTNavigationBuilder(R.navigation.home_10, R.id.hotelDetailsFragment)
                        .addExtras(bundle)
                        .buildIntent(context)
        )
    }

    private fun navigateToPastPromotionDetail(promotionId: String) {
        val action = PromotionLandingFragmentDirections.actionPromotionLandingFragmentToPastPromotionDetailFragment(
                promotionId
        )
        findNavController().navigateSafe(action)
    }

    private fun navigateToRegisteredNotInProgressPromotionDetail(promotionId: String) {
        val action = PromotionLandingFragmentDirections.actionPromotionLandingFragmentToRegisteredNotInProgressPromotionDetailFragment(
                promotionId,
                arguments != null && args.promotionId.isNotEmpty()
        )
        findNavController().navigateSafe(action)
        if (arguments != null && args.promotionId.isNotEmpty()) {
            arguments = null
        }
    }

    private fun navigateToBookAStay(isMGPLocationSearchRedesignEnabled: Boolean) {
        MGPSearchUtils.getFragmentNavigationToSearchLocationId(
                origin = TAG,
                isRedesignEnabled = isMGPLocationSearchRedesignEnabled
        ) {
            val bundle = Bundle().apply {
                putInt(CommonConstants.HOST_GRAPH_ID, findNavController().graph.id)
            }
            startActivity(
                    MRTNavigationBuilder(
                            deepLinkGraphId = R.navigation.home_10,
                            deepLinkDestinationId = it
                    ).addExtras(bundle).buildIntent(context)
            )
        }
    }

    private fun showSuccessMessage() {
        showMessageSnackbarWithUserDismiss(getString(R.string.PROMOTIONS_REGISTRATION_SUCCESSFUL))
    }

    private fun showFailureMessage(errorMessage: String?) {
        errorMessage?.let {
            showAlertSnackbarWithUserDismiss(errorMessage)
        }
    }

    /**
     * This function should show the error toast message
     * if the promotion is not available which coming from the deeplink redirection
     *
     */
    private fun showPromotionNotAvailableErrorMessage() {
        showMessageSnackbarWithUserDismiss(getString(R.string.PROMOTION_NOT_AVAILABLE_ERROR))
    }

    private fun navigateToWeb(event: PromotionEvents.NavigateToWeb) {
        webController.openWeb(
            urlStr = event.url,
            fragment = this,
            title = event.title,
        )
    }

}
