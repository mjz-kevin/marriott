package com.marriott.mrt.v10.features.loyalty.account_hub.view

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import androidx.compose.runtime.Composable
import androidx.core.os.bundleOf
import androidx.fragment.app.setFragmentResultListener
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.SnackbarAction
import com.marriott.mrt.core.extensions.startShareIntent
import com.marriott.mrt.core.vm.observeEvents
import com.marriott.mrt.v10.core.actionable_share.ActionableShareReceiver
import com.marriott.mrt.v10.core.analytics.MarriottAnalyticsConstants
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseComposeFragment
import com.marriott.mrt.v10.core.deep_links.DeepLinkConstants.Param.FUNCTION_ID
import com.marriott.mrt.v10.core.util.ActionableSharingUtils
import com.marriott.mrt.v10.core.util.PhoneUtils.safeNavigateToDialer
import com.marriott.mrt.v10.features.booking.common.MGPSearchUtils
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details.view.HotelDetailsFragment
import com.marriott.mrt.v10.features.booking.sub_features.offer_details.view.OfferDetailsFragmentArgs
import com.marriott.mrt.v10.features.common.feature_highlights.view_model.adapter_model.AppSource
import com.marriott.mrt.v10.features.common.main.MainActivity
import com.marriott.mrt.v10.features.common.message_dialog.MessageDialogResult
import com.marriott.mrt.v10.features.common.message_dialog.generic_message_dialog.GenericMessageDialogFragment
import com.marriott.mrt.v10.features.loyalty.account_hub.benefits.view.AccountHubBenefitsFragmentArgs
import com.marriott.mrt.v10.features.loyalty.account_hub.earn_redeem_pages.model.EarnRedeemType
import com.marriott.mrt.v10.features.loyalty.account_hub.viewModel.AccountHubEvent
import com.marriott.mrt.v10.features.loyalty.account_hub.viewModel.AccountHubViewModel
import com.marriott.mrt.v10.features.loyalty.sub_features.my_accounts.points_expired_tips.view.PointsExpirationTipsDialogFragmentArgs
import com.marriott.mrt.v10.features.web.WebController
import com.marriott.mrt.v10.features.wishlist.wishListDetails.view.WishListDetailsFragment
import com.marriott.mrt.v10.ui.common.navigation.MRTNavigationBuilder
import com.marriott.mrt.v10.ui.common.navigation.getNavigationResult
import com.marriott.mrt.v10.ui.common.navigation.navigateSafe
import com.marriott.mrt.v10.ui.common.navigation.navigateSafeNestedGraph
import com.marriott.mrt.v10.ui.common.navigation.setNavigationResult
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class AccountHubFragment :
    MarriottBaseComposeFragment<AccountHubViewModel>() {

    companion object {
        val TAG: String by lazy {
            AccountHubFragment::class.java.simpleName ?: "AccountHubFragment"
        }

        const val REQUEST_KEY_NAVIGATE_FROM_FEATURE_HIGHLIGHT =
                "REQUEST_KEY_NAVIGATE_FROM_FEATURE_HIGHLIGHT"
        const val RESULT_KEY_NAVIGATE_FROM_FEATURE_HIGHLIGHT =
                "RESULT_KEY_NAVIGATE_FROM_FEATURE_HIGHLIGHT"
    }

    override fun statusBarIconDisplayColor(): StatusIconColors {
        return StatusIconColors.LIGHT
    }

    override val viewModel: AccountHubViewModel by viewModels()

    @Inject
    lateinit var webController: WebController

    override fun getSignInDestinationId(): Int = R.id.myAccountSignedOutFragment

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        viewModel.resetAnimationFlag()
        viewModel.handleDeeplink(activity?.intent?.data?.getQueryParameter(FUNCTION_ID))
    }

    @Composable
    override fun Content() {
        AccountHubView(viewModel)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        with(viewModel) {
            setDarkModeEnabled(isDarkModeEnabled())
            fetchInitialData()
            setStatusBarColor()
            observeEvents(lifecycleScope) {
                handleEvent(it)
            }
        }

        setFragmentResultListener(
                RESULT_KEY_NAVIGATE_FROM_FEATURE_HIGHLIGHT
        ) { _, bundle ->
            if (bundle.getBoolean(REQUEST_KEY_NAVIGATE_FROM_FEATURE_HIGHLIGHT)) {
                viewModel.handlePointExpirationReminderDialogDisplay()
            }
        }

        observeMessageDialogResult()
    }

    override fun bottomNavigationDisplayBehaviour() = BottomNavigationDisplayBehaviour.SHOW

    @Suppress("LongMethod")
    private fun handleEvent(event: AccountHubEvent) {
        when (event) {
            is AccountHubEvent.ChangeStatusBarIconColors -> handleStateBarIconColors(event)
            is AccountHubEvent.PointsCentralCardClicked -> navigateToPointsWebpage(event.url)
            is AccountHubEvent.PointsExpirationTipsDialog -> event.pointsExpirationTipsDialog()
            is AccountHubEvent.NavigateToWebView -> navigationToWebView(event.url)
            is AccountHubEvent.RewardsOnboardingGetStartedClicked -> navigateToRewardsPage()
            is AccountHubEvent.NavigateToAccountActivity -> navigateToAccountActivityFragment()
            is AccountHubEvent.NavigateToBenefits -> navigateToBenefitsFragment(
                    event.levelCode
            )

            is AccountHubEvent.NavigateToExploreHotels -> navigateToExploreHotels()
            is AccountHubEvent.NavigateToAnnualQualifyingSpendInfo -> navigateToAmbassadorSpendInfo()
            is AccountHubEvent.NavigateToNightsDetail -> {
                navigateToNightsDetailFragment()
            }

            is AccountHubEvent.MakeSupportRequest -> navigateToDialerOrEmail(
                    event.emailOrNumber
            )

            is AccountHubEvent.NavigateToDialer -> safeNavigateToDialer(event.phoneNumber)

            is AccountHubEvent.NavigateToMemberSupport -> navigateToWebViewFragment(
                    event.memberSupportUrl
            )

            AccountHubEvent.NavigateToMyMemberCard -> navigateToMyMemberCardFragment()
            is AccountHubEvent.DisplayAccountHubApiSnackbar -> showAlertSnackbarWithUserDismiss(
                    getString(R.string.GENERAL_RETRY_AGAIN_MESSAGE),
                    additionalAction = SnackbarAction(
                            getString(R.string.GENERAL_RETRY_BUTTON), action = {
                        viewModel.onApiRetry(event.section)
                    })
            )

            is AccountHubEvent.NavigateToRegisteredPromotion -> navigateToRegisteredPromotionDetail(
                    event.promotionId,
                    event.isRegisteredClicked
            )

            is AccountHubEvent.NavigateToBookAStay -> navigateToBookAStay()
            is AccountHubEvent.SharePromotionDetails -> ActionableSharingUtils.onSharePromotions(
                    context = requireContext(),
                    promotionTitle = event.promotionTitle,
                    promotionId = event.promotionId,
                    promotionImageUrl = event.promotionImageUrl,
                    isBypassInterruptEnabled = event.isBypassInterruptEnabled,
                    analyticsPageName = event.analyticsPageName
            )
            is AccountHubEvent.NavigateToRegisteredPromotionNotInProgress ->
                navigateToRegisteredNotInProgressPromotionDetail(
                        event.promotionId
                )

            is AccountHubEvent.NavigateToNewPromotion -> navigateToNewPromotionDetail(
                    event.promotionId,
                    event.registerNewPromotion
            )

            is AccountHubEvent.NavigateToPromotionLanding -> navigateToPromotionsListFragment()
            is AccountHubEvent.NavigateToProfileHub -> navigateToProfileHubFragment()
            is AccountHubEvent.NavigateToRewardsHub -> navigateToRewardsHubFragment()
            is AccountHubEvent.NavigateToCoBrandWebView -> navigateToCoBrandWebViewFragment(
                    event.url
            )

            is AccountHubEvent.CopyOfferDetails -> ActionableSharingUtils.copyToClipboard(
                    activity,
                    event.destinationUrl
            )

            is AccountHubEvent.NavigateToShare -> {
                navigateToShare(event)
            }

            is AccountHubEvent.DisplayFullScreenProgressLoader -> toggleFullScreenLoaderVisibility(
                    event.isVisible
            )

            is AccountHubEvent.NavigateToOfferDetails -> navigateToOfferDetails(
                    event.offerId,
                    event.pageName
            )

            is AccountHubEvent.ShowNewFeatureOnboarding -> navigateToNewFeatureOnboardingDialog()

            is AccountHubEvent.NavigateToWelcomeToProgramScreen -> navigateToWelcomeToTheProgram(
                    event.videoTitle,
                    event.videoUrl,
                    event.videoId,
                    event.shouldAutoplay
            )

            AccountHubEvent.NavigateToExpiredReminderDialog -> showExpiringReminderDialog()

            is AccountHubEvent.NavigateToEarnSummary -> {
                navigateToEarnSummary(
                        propertyCode = event.propertyCode,
                        brandCode = event.brandCode
                )
            }

            AccountHubEvent.NavigateToTrips -> navigateToTrips()
            AccountHubEvent.NavigateToWishList -> navigateToWishList()
            is AccountHubEvent.NavigateToDialerEvent -> safeNavigateToDialer(event.phoneNumber)

            // Used to handle Earn and Redeem page deep links
            is AccountHubEvent.NavigateToEarnPoints -> {
                handleEarnRedeemPointsNavigation(
                        isPageEnabled = event.isPageEnabled,
                        url = event.url,
                        pageType = event.pageType
                )
            }

            is AccountHubEvent.NavigateToRedeemPoints -> {
                handleEarnRedeemPointsNavigation(
                        isPageEnabled = event.isPageEnabled,
                        url = event.url,
                        pageType = event.pageType
                )
            }

            AccountHubEvent.NavigateToWalletDetail -> navigateToWalletDetail()

            is AccountHubEvent.NavigateToHotelDetail -> navigateToHotelDetails(event.propertyCode)

            AccountHubEvent.NavigateToSearchFlow -> navigateToSearchFlow()
            AccountHubEvent.OnGiftCardsClick -> navigateToGiftCards()
        }
    }

    private fun navigateToEarnSummary(propertyCode: String, brandCode: String) {
        findNavController().navigateSafe(
                AccountHubFragmentDirections.actionAccountHubFragmentToEarnSummaryFragment(
                        propertyCode = propertyCode,
                        brandCode = brandCode
                )
        )
    }

    private fun showExpiringReminderDialog() {
        val action =
                AccountHubFragmentDirections.actionAccountHubFragmentToPointExpiredReminderDialogFragment()
        findNavController().navigateSafe(action)
    }

    private fun navigateToNewFeatureOnboardingDialog() {
        val action =
                AccountHubFragmentDirections.actionAccountHubFragmentToNewFeatureOnboardingDialogFragment(
                        AppSource.ACCOUNT
                )
        findNavController().navigateSafe(action)
    }

    private fun navigateToOfferDetails(offerId: String, pageName: String) {
        startActivity(
                MRTNavigationBuilder(R.navigation.home_10, R.id.offerDetailsFragment)
                        .addExtras(OfferDetailsFragmentArgs(offerId, pageName).toBundle())
                        .buildIntent(context)
        )
    }

    private fun handleStateBarIconColors(
            event: AccountHubEvent.ChangeStatusBarIconColors
    ) {
        if (event.isLightColor) {
            setStatusBarIconColor(StatusIconColors.DARK)
        } else {
            setStatusBarIconColor(StatusIconColors.LIGHT)
        }
    }

    private fun navigateToShare(event: AccountHubEvent.NavigateToShare) {
        requireContext().startShareIntent(
                text = event.text,
                broadcastReceiver = ActionableShareReceiver(),
                pageName = event.analyticsPageName,
                location = MarriottAnalyticsConstants.Common.Value.LONG_PRESS_MENU
        )
    }

    private fun navigateToBenefitsFragment(levelCode: String) {
        findNavController().navigateSafe(
                resId = R.id.action_accountHubFragment_to_benefitsFragment,
                args = AccountHubBenefitsFragmentArgs(
                        benefitsLevel = levelCode
                ).toBundle()
        )
    }

    private fun navigateToRewardsHubFragment() {
        findNavController().navigateSafe(
                AccountHubFragmentDirections.actionAccountHubFragmentToRewardsHubFragment()
        )
    }

    private fun navigateToProfileHubFragment() {
        findNavController().navigateSafe(
                AccountHubFragmentDirections.actionAccountHubFragmentToProfileHubFragment()
        )
    }

    private fun AccountHubEvent.PointsExpirationTipsDialog.pointsExpirationTipsDialog() {
        navigateToPointsExpirationTipsDialog(
                this.titleRes,
                this.lastQualifyingDate,
                this.pointsExpireTip,
                this.qualifyingActivityTip,
                this.termsAndConditionsButtonRes,
                this.missingStayButtonRes
        )
    }

    private fun handleEarnRedeemPointsNavigation(
            isPageEnabled: Boolean,
            url: String,
            pageType: EarnRedeemType
    ) {
        if (isPageEnabled) {
            findNavController().navigateSafe(
                    AccountHubFragmentDirections.actionAccountHubFragmentToEarnRedeemFragment(
                            pageType = pageType
                    )
            )
        } else {
            navigateToPointsWebpage(url)
        }
    }

    private fun navigateToPointsWebpage(url: String) {
        webController.openWeb(url, this) { destinationUrl ->
            val action = AccountHubFragmentDirections.actionAccountHubFragmentToWebViewFragment(
                    destinationUrl
            )
            findNavController().navigateSafe(directions = action)
        }
    }

    private fun navigateToPointsExpirationTipsDialog(
            titleRes: Int,
            lastQualifyingDate: String,
            pointsExpireTip: String,
            qualifyingActivityTip: String,
            termsAndConditionsButtonRes: Int,
            missingStayButtonRes: Int
    ) {
        val args = PointsExpirationTipsDialogFragmentArgs(
                titleRes,
                lastQualifyingDate,
                pointsExpireTip,
                qualifyingActivityTip,
                termsAndConditionsButtonRes,
                missingStayButtonRes
        )
        findNavController().navigateSafeNestedGraph(
                nestedGraphId = R.id.shared_components_10,
                resId = R.id.pointsExpirationTipsDialogFragment,
                args = args.toBundle()
        )
    }

    private fun observeMessageDialogResult() {
        findNavController().getNavigationResult<MessageDialogResult?>(
                GenericMessageDialogFragment.MESSAGE_DIALOG_RESULT
        )
                ?.observe(viewLifecycleOwner) { dialogResult ->
                    dialogResult?.let {
                        viewModel.handleMessage(
                                buttonRes = it.buttonRes,
                                buttonPressed = it.buttonPressed
                        )
                        findNavController().setNavigationResult(
                                GenericMessageDialogFragment.MESSAGE_DIALOG_RESULT,
                                null
                        )
                    }
                }
    }

    private fun navigationToWebView(url: String) = webController.openWeb(url, this)

    private fun navigateToAccountActivityFragment() {
        findNavController().navigateSafe(
                AccountHubFragmentDirections.actionAccountHubFragmentToAccountActivityFragment()
        )
    }

    private fun navigateToTrips() {
        startActivity(
            MRTNavigationBuilder(R.navigation.trips_10, R.id.tripsFragment).buildIntent(requireContext())
        )
    }

    private fun navigateToWishList() {
        findNavController().navigateSafe(AccountHubFragmentDirections.actionAccountHubFragmentToWishlistFragment())
    }

    private fun navigateToHotelDetails(propertyCode: String) {
        val bundle = bundleOf(
            HotelDetailsFragment.HOTEL_DETAILS_PROPERTY_CODE to propertyCode,
            HotelDetailsFragment.HOTEL_DETAILS_ORIGIN_NAME to WishListDetailsFragment.Companion.TAG
        )
        startActivity(
            MRTNavigationBuilder(
                R.navigation.home_10,
                R.id.hotelDetailsFragment
            ).addExtras(bundle).buildIntent(context)
        )
    }

    private fun navigateToSearchFlow() {
        (activity as? MainActivity)?.navigateToHome()
        navigateToBookAStay()
    }

    /**
     * This function helps to navigate to Booking Fragment from current fragment(MyAccountFragment)
     */
    private fun navigateToExploreHotels() {
        startActivity(
                MRTNavigationBuilder(
                        R.navigation.home_10,
                        R.id.homeFragment
                ).buildIntent(context)
        )
    }

    private fun navigateToAmbassadorSpendInfo() {
        findNavController().navigateSafe(
                AccountHubFragmentDirections.actionAccountHubFragmentToAmbassadorSpendTooltipFragment()
        )
    }

    private fun navigateToNightsDetailFragment() {
        findNavController().navigateSafe(
                AccountHubFragmentDirections.actionAccountHubFragmentToNightsDetailFragment()
        )
    }

    private fun navigateToRegisteredPromotionDetail(
            promotionId: String,
            isRegisteredClicked: Boolean
    ) {
        val action =
                AccountHubFragmentDirections.actionAccountHubFragmentToRegisteredPromotionDetailFragment(
                        promotionId,
                        isRegisteredClicked,
                        false
                )
        findNavController().navigateSafe(action)
    }

    private fun navigateToBookAStay() {
        MGPSearchUtils.getFragmentNavigationToSearchLocationId(
                origin = TAG,
                isRedesignEnabled = false
        ) {
            startActivity(
                    MRTNavigationBuilder(
                            deepLinkGraphId = R.navigation.home_10,
                            deepLinkDestinationId = it
                    ).buildIntent(context)
            )
        }
    }

    private fun navigateToNewPromotionDetail(
            promotionId: String,
            registerNewPromotion: Boolean = false
    ) {
        val action =
                AccountHubFragmentDirections.actionAccountHubFragmentToNewPromotionDetailFragment(
                        promotionId,
                        registerNewPromotion
                )
        findNavController().navigateSafe(action)
    }

    private fun navigateToRegisteredNotInProgressPromotionDetail(promotionId: String) {
        val action = AccountHubFragmentDirections
                .actionAccountHubFragmentToRegisteredNotInProgressPromotionDetailFragment(
                        promotionId,
                        false
                )
        findNavController().navigateSafe(action)
    }

    private fun navigateToRewardsPage() {
        findNavController().navigateSafe(
                AccountHubFragmentDirections.actionAccountHubFragmentToRewardsHubFragment()
        )
    }

    private fun navigateToPromotionsListFragment() {
        val action = AccountHubFragmentDirections
                .actionAccountHubFragmentToPromotionLandingFragment(promotionId = "")
        findNavController().navigateSafe(action)
    }

    private fun navigateToDialerOrEmail(emailOrNumber: String?) {
        if (emailOrNumber?.contains("@".toRegex()) == true) {
            //Send Email action
            val intent = Intent(Intent.ACTION_SENDTO).apply {
                data = Uri.parse("mailto:") // only email apps should handle this
                putExtra(Intent.EXTRA_EMAIL, arrayOf(emailOrNumber))
            }
            if (intent.resolveActivity(requireContext().packageManager) != null) {
                startActivity(intent)
            }
        } else {
            val numberUri = Uri.parse("tel:$emailOrNumber")
            val dialIntent = Intent(Intent.ACTION_DIAL, numberUri)
            // Start an activity if it's safe
            if (dialIntent.resolveActivity(requireContext().packageManager) != null) {
                requireContext().startActivity(dialIntent)
            }
        }
    }

    private fun navigateToWebViewFragment(webViewUrl: String) {
        webViewUrl.let { url ->
            webController.openWeb(url, activity) {
                findNavController().navigateSafe(
                        AccountHubFragmentDirections.actionAccountHubFragmentToWebViewFragment(it)
                )
            }
        }
    }

    private fun navigateToMyMemberCardFragment() {
        findNavController().navigateSafe(
                AccountHubFragmentDirections.actionAccountHubFragmentToMemberCardFragment()
        )
    }

    /**
     * Check if url is a deeplink if not navigate to the CoBrandWebFragment
     */
    private fun navigateToCoBrandWebViewFragment(url: String) {
        webController.openWeb(urlStr = url, fragment = this, useChromeTab = false) {
            findNavController().navigateSafe(
                    AccountHubFragmentDirections.actionAccountHubFragmentToCoBrandWebFragment(
                            webUrl = url
                    )
            )
        }
    }

    private fun navigateToWelcomeToTheProgram(
            videoTitle: String,
            videoUrl: String,
            videoId: String,
            shouldAutoplay: Boolean
    ) {
        findNavController().navigateSafe(
                AccountHubFragmentDirections.actionAccountHubFragmentToWelcomeToTheProgramFragment(
                        videoTitle = videoTitle,
                        videoUrl = videoUrl,
                        videoId = videoId,
                        shouldAutoplay = shouldAutoplay
                )
        )
    }

    private fun navigateToWalletDetail() {
        findNavController().navigateSafe(
            directions = AccountHubFragmentDirections.actionAccountHubFragmentToWalletDetailFragment(),
        )
    }

    private fun navigateToGiftCards() {
        findNavController().navigateSafe(
            directions = AccountHubFragmentDirections.actionAccountHubFragmentToGiftCardsFragment(),
        )
    }
}
