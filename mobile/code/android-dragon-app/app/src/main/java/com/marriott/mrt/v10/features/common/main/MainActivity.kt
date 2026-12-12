package com.marriott.mrt.v10.features.common.main

import android.app.ActivityOptions
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.ViewGroup
import androidx.activity.addCallback
import androidx.activity.viewModels
import androidx.annotation.StringRes
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.coordinatorlayout.widget.CoordinatorLayout
import androidx.core.net.toUri
import androidx.core.view.doOnAttach
import androidx.lifecycle.ProcessLifecycleOwner
import androidx.lifecycle.lifecycleScope
import androidx.navigation.NavController
import androidx.navigation.NavOptions
import androidx.navigation.fragment.NavHostFragment
import com.google.android.material.snackbar.Snackbar
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.SnackbarDelegate
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.push.NotificationTypes
import com.marriott.mrt.core.push.PushNotificationModel
import com.marriott.mrt.core.util.AJOBlock
import com.marriott.mrt.core.vm.observeEvents
import com.marriott.mrt.databinding.PlatformActivityMain10Binding
import com.marriott.mrt.v10.core.analytics.MarriottAnalytics
import com.marriott.mrt.v10.core.android_components.view.ActivityComposeSnackbarHost
import com.marriott.mrt.v10.core.android_components.view.ComposeSnackbarHostProvider
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseDataBindingActivity
import com.marriott.mrt.v10.core.branch.BranchSDKManager
import com.marriott.mrt.v10.core.branch.BranchSDKUtils
import com.marriott.mrt.v10.core.deep_links.DeepLinkConstants
import com.marriott.mrt.v10.core.deep_links.DeepLinkCoordinator
import com.marriott.mrt.v10.core.deep_links.DeepLinkUtils
import com.marriott.mrt.v10.core.deep_links.DeepLinkUtils.isNewDeepLinkFlow
import com.marriott.mrt.v10.core.deep_links.DeepLinkUtils.isReslinkDeeplink
import com.marriott.mrt.v10.core.extensions.clearClipboard
import com.marriott.mrt.v10.core.extensions.getFromClipboard
import com.marriott.mrt.v10.core.push_notification.base.PushNotificationRepository
import com.marriott.mrt.v10.features.booking.sub_features.group_reservations.entry.GroupReservationEntryDialogFragmentArgs
import com.marriott.mrt.v10.features.common.launch_ads.view.LaunchScreenAdsActivity
import com.marriott.mrt.v10.features.loyalty.celebration.view.MRTCelebrationFragmentArgs
import com.marriott.mrt.v10.features.loyalty.celebration.view.WelcomeCelebrationFragmentArgs
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.profile_refresh.view.ProfileRefreshNudgeFragmentArgs
import com.marriott.mrt.v10.features.trips.sub_features.check_in.view.CheckInFragmentArgs
import com.marriott.mrt.v10.features.trips.sub_features.guest_experience.view.GuestExperienceFragmentArgs
import com.marriott.mrt.v10.features.trips.sub_features.mobile_key.shared_keys.view.MobileKeySharedKeysInvitationFragmentArgs
import com.marriott.mrt.v10.features.web.WebController
import com.marriott.mrt.v10.features.web.base.manager.WebViewManager
import com.marriott.mrt.v10.features.web.cobrand.view.CoBrandWebFragmentArgs
import com.marriott.mrt.v10.ui.common.navigation.MRTBottomNavigationHost
import com.marriott.mrt.v10.ui.common.navigation.MRTNavigationBuilder
import com.marriott.mrt.v10.ui.common.navigation.navigateSafeNestedGraph
import com.marriott.mrt.v10.ui.common.snackbar.MRTSnackbar
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject
import com.marriott.mrt.v10.features.trips.sub_features.check_in_legacy.view.CheckInFragmentArgs as LegacyCheckInFragmentArgs

/**
 * The main activity for the Marriott Android app. This holds the bottom
 * navigation view and displays the fragments the app navigates between.
 */
@AndroidEntryPoint
class MainActivity :
    MarriottBaseDataBindingActivity<PlatformActivityMain10Binding, MainViewModel>(),
    ComposeSnackbarHostProvider {

    var mrtBottomNavigationView: MRTBottomNavigationHost? = null

    var mainCoordinatorLayout: CoordinatorLayout? = null

    private var activitySnackbarDelegate: SnackbarDelegate? = null
    private var snackbarBottomPaddingState by mutableStateOf(0.dp)

    override fun getActivitySnackbarDelegate(): SnackbarDelegate? = activitySnackbarDelegate

    override fun setSnackbarBottomPadding(padding: Dp) {
        snackbarBottomPaddingState = padding
    }

    private var backPressTimeStamp = 0L
    var backPressSnackBar: MRTSnackbar? = null

    @Inject
    lateinit var webController: WebController

    @Inject
    lateinit var deepLinkCoordinator: DeepLinkCoordinator

    @Inject
    lateinit var pushNotificationRepository: PushNotificationRepository

    @Inject
    lateinit var branchSDKManager: BranchSDKManager

    override val viewModel: MainViewModel by viewModels()

    override fun layoutResId() = R.layout.platform_activity_main_10

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setupNavigationBarEdgeToEdge(binding.root)
        onBackPressedDispatcher.addCallback {
            handleHomeBackPress()
        }
        // Initialize the Push notification service. We are just initializing the service here but not registering with the backend service until user's consent.
        pushNotificationRepository.onServiceInitialized()
        ProcessLifecycleOwner.get().lifecycle.addObserver(pushNotificationRepository)
        mrtBottomNavigationView = binding.marriottBottomNavigationView
        // Fix CNAPP-6703, will remove after compose-bom upgrade to 2025.12.00
        mrtBottomNavigationView?.doOnAttach {
            (it as ViewGroup).getChildAt(0).isFocusable = false
        }
        mainCoordinatorLayout = binding.mainCoordinatorLayout
        setupComposeSnackbarHost(binding.composeSnackbarHost)

        viewModel.observeEvents(lifecycleScope) {
            handleMainEvent(it)
        }
        WebViewManager.prepare(applicationContext)

        if (savedInstanceState == null) {
            updateIntentFlag()
            viewModel.handleDeepLink(intent?.dataString)
            setupBottomNavigationBar(intent, null)
            binding.logoRevealView.showProgressIndicator(false)
            viewModel.showLogoRevealOrAdScreen(intent?.dataString.orEmpty())
            routeDeepLinkIntent(intent = intent, allowLegacyHandleDeepLinks = false)
        } else {
            // restoring state - deep link already handled so don't provide Intent
            setupBottomNavigationBar(
                intent = null,
                selectedItemId = savedInstanceState.getInt(KEY_NAVIGATION_SELECTED_ITEM_ID)
            )
        }

        viewModel.viewState.observe(this) {
            mrtBottomNavigationView?.toggleBadgeOnItem(R.id.trips, it.hasUnread)
            mrtBottomNavigationView?.toggleBadgeOnItem(R.id.discover, it.hasMerchNotification)
        }

        lifecycle.addObserver(pushNotificationRepository)
        observeToastPushNotifications()
        observeDirectPushNotifications()
    }

    /**
     * when app in killed state , use external deeplink to launch app
     * will call obtainNavHostFragment(in MRTBottomNavigationView) -- onGraphCreated (NavController) --
     * handleDeepLink (NavController) which might finish current activity and recreate
     * set this flag to fix this issue
     */
    private fun updateIntentFlag() {
        if (intent.data != null && isTaskRoot) {
            val flags = intent.flags
            if ((flags and Intent.FLAG_ACTIVITY_NEW_TASK) != 0) {
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK)
            }
        }
    }

    fun handleHomeBackPress() {
        if ((System.currentTimeMillis() - backPressTimeStamp) < BACK_PRESS_TO_BACKGROUND_INTERVAL) {
            backPressSnackBar?.dismiss()
            //when the user is on the top level nav items and presses back, just background the app.
            //This would be similar to the user pressing the "home" button, but will take user to home tab too
            mrtBottomNavigationView?.selectedItemId = R.id.home
            moveTaskToBack(true)
        } else {
            backPressSnackBar = MRTSnackbar.makeMessageAutoDismiss(
                view = binding.mainCoordinatorLayout,
                messageResId = R.string.TAP_AGAIN_TO_QUIT_BONVOY_APP,
                duration = Snackbar.LENGTH_SHORT,
                respectAnchor = false
            )
            backPressSnackBar?.show()
            backPressTimeStamp = System.currentTimeMillis()
        }
    }

    override fun onStart() {
        super.onStart()
        webController.launchCustomTabService()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        viewModel.handleDeepLink(intent.dataString)
        routeDeepLinkIntent(intent = intent, allowLegacyHandleDeepLinks = true)
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putInt(
            KEY_NAVIGATION_SELECTED_ITEM_ID,
            mrtBottomNavigationView?.selectedItemId.getOrDefault(0)
        )
    }

    override fun onPause() {
        super.onPause()
        // for the case like : back_press -> show snack bar -> click any in app browser item
        backPressSnackBar?.dismiss()
    }

    override fun onDestroy() {
        activitySnackbarDelegate = null
        super.onDestroy()
        WebViewManager.destroy()
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) {
            checkClipboardForReslink()
        }
    }

    private fun checkClipboardForReslink() {
        if (!intent?.dataString.isNullOrEmpty() && intent?.data?.isReslinkDeeplink() != true) return

        getFromClipboard()?.let { textFromClipboard ->
            val hasBranchDeepLink = DeepLinkUtils.isBranchIODeepLink(textFromClipboard)
            if (hasBranchDeepLink) {
                BranchSDKUtils.getBranchParamsJson(
                    activity = this,
                    uri = textFromClipboard.toUri(),
                    branchSDKManager = branchSDKManager,
                    hasBranchDeepLink = true
                ) { branchParamsJson ->
                    val deeplinkUri = BranchSDKUtils.getBranchIODeepLink(branchParamsJson)
                    if (deeplinkUri?.isReslinkDeeplink() == true) {
                        processReslink(deeplinkUri.toString())
                    }
                }
            }
        }
    }

    private fun processReslink(deeplink: String) {
        clearClipboard()
        findMainNavController()?.navigateSafeNestedGraph(
            nestedGraphId = R.id.shared_components_10,
            resId = R.id.groupReservationEntryDialogFragment,
            args = GroupReservationEntryDialogFragmentArgs(deeplink = deeplink).toBundle()
        )
    }

    fun navigateToHome() {
        mrtBottomNavigationView?.selectedItemId = R.id.home
    }

    fun onFeatureHighlightsDialogClosed() {
        viewModel.showProfileRefreshDialog()
    }

    fun onEnableNotificationDialogClosed() {
        viewModel.showEnhancedSecurityNudge()
    }

    fun onEnhancedSecurityNudgeClosed() {
        viewModel.showWelcomeCelebrationDialog()
    }

    fun onAnnualEliteProgramInterruptClosed() {
        viewModel.showFeatureHighlightOrConsentDialog()
    }

    /**
     * @param allowLegacyHandleDeepLinks When true ([onNewIntent]), non–new-flow links use
     * [MRTBottomNavigationHost.handleDeepLinks]. When false (cold start), only new-flow links run.
     */
    private fun routeDeepLinkIntent(
        intent: Intent?,
        allowLegacyHandleDeepLinks: Boolean,
    ) {
        val deepLinkUri = intent?.data
        if (deepLinkUri != null && deepLinkUri.isNewDeepLinkFlow()) {
            deepLinkCoordinator.handle(
                uri = deepLinkUri,
                activity = this,
                baseIntent = intent,
                handleTabDeepLink = { navIntent ->
                    mrtBottomNavigationView?.handleDeepLinks(navIntent)
                },
            )
            intent.data = null
            return
        }
        if (allowLegacyHandleDeepLinks && intent != null) {
            mrtBottomNavigationView?.handleDeepLinks(intent)
        }
    }

    /**
     * Helper function to return the navController from the fragment instead of the View. This
     * helps avoid crashes where the view may not be added to the fragment yet thus it wouldn't have
     * an NavController. Pulling it from the fragment is therefore safer.
     */
    private fun findMainNavController(): NavController? {
        val navHostFragment =
            supportFragmentManager.findFragmentById(R.id.content_layout) as? NavHostFragment
        return navHostFragment?.navController
    }

    private fun clearDeepLinkIntent() {
        // Clear intent so app doesn't persist deeplink on future sessions.
        intent = null
    }

    /**
     * navigate to full screen notification prompt
     */
    private fun displayEnableNotificationFragment() {
        findMainNavController()?.navigateSafeNestedGraph(
            R.id.sign_in,
            R.id.enableNotificationFragment
        )
    }

    /**
     * navigate to notification  nudge
     */
    private fun displayEnableNotificationNudgeFragment() {
        findMainNavController()?.navigateSafeNestedGraph(
            R.id.sign_in,
            R.id.enableNotificationNudgeFragment
        )
    }

    private fun displayMarketConsentModalFragment() {
        findMainNavController()
            ?.navigateSafeNestedGraph(R.id.sign_in, R.id.marketingPushNotificationNudgeFragment)
    }

    private fun displaySharedMobileKeyInvitationTakeOver(sharedKeyToken: String) {
        val args = MobileKeySharedKeysInvitationFragmentArgs(sharedKeyToken = sharedKeyToken)
        findMainNavController()
            ?.navigateSafeNestedGraph(
                R.id.sign_in,
                R.id.mobileKeySharedKeysInvitationFragment,
                args.toBundle(),
                NavOptions.Builder().setPopUpTo(
                    destinationId = R.id.mobileKeySharedKeysInvitationFragment,
                    inclusive = true
                ).build()
            )
        clearDeepLinkIntent()
    }

    private fun displayEnhancedSecurityFragment() {
        findMainNavController()
            ?.navigateSafeNestedGraph(
                R.id.sign_in,
                R.id.protectYourAccountPhaseOneDialogFragment
            )
    }

    private fun displayLaunchAdsActivity() {
        MarriottAnalytics.AJO_BLOCK_STATUS = AJOBlock.blockAJOTemporarily()
        val options = ActivityOptions.makeCustomAnimation(
            this,
            0,
            0
        )
        // hide the logo reveal view as we navigate to the ad screen so it isn't still showing when
        // the user returns to the main app
        binding.logoRevealView.hideLogoRevealView()
        startActivity(Intent(this, LaunchScreenAdsActivity::class.java), options.toBundle())
    }

    private fun displayEnhancedSecurityNudgeFragment() {
        findMainNavController()
            ?.navigateSafeNestedGraph(R.id.sign_in, R.id.protectYourAccountNudgeFragment)
    }

    private fun setupBottomNavigationBar(intent: Intent?, selectedItemId: Int?) {
        val navGraphIds = listOf(
            R.navigation.home_10,
            R.navigation.discover_10,
            R.navigation.trips_10,
            R.navigation.loyalty_account_hub_10
        )

        mrtBottomNavigationView?.setupWithNavController(
            selectedItemId,
            navGraphIds,
            supportFragmentManager,
            R.id.content_layout,
            intent,
            this
        )?.observe(this) {
            viewModel.navChangeEvent(it.second)
        }
    }

    private fun displayWelcomeCelebrationFragment(
        celebrationType: Enum<MainViewModel.CelebrationTypes>
    ) {
        val args = WelcomeCelebrationFragmentArgs(celebrationType = celebrationType.name)
        findMainNavController()
            ?.navigateSafeNestedGraph(
                R.id.sign_in,
                R.id.welcomeCelebrationFragment,
                args.toBundle()
            )
    }

    private fun displayPhaseOneWelcomeCelebrationFragment() {
        findMainNavController()
            ?.navigateSafeNestedGraph(
                R.id.sign_in,
                R.id.onboardingPhaseOneWelcomeCelebrationFragment
            )
    }

    private fun displayCelebrationFragment(celebrationType: Enum<MainViewModel.CelebrationTypes>) {
        val args = MRTCelebrationFragmentArgs(celebrationType = celebrationType.name)
        findMainNavController()
            ?.navigateSafeNestedGraph(
                R.id.sign_in,
                R.id.mrtCelebrationFragment,
                args.toBundle()
            )
    }

    private fun displayOnboardingPhaseOneFragment() {
        findMainNavController()
            ?.navigateSafeNestedGraph(R.id.sign_in, R.id.onboardingFragment)
    }

    private fun displayFeatureHighlightsFragment() {
        findMainNavController()
            ?.navigateSafeNestedGraph(R.id.sign_in, R.id.featureHighlightsFragment)
    }

    private fun displayAnnualEliteProgramFragment() {
        findMainNavController()
            ?.navigateSafeNestedGraph(R.id.sign_in, R.id.annualEliteProgramFragment)
    }

    private fun displayProfileRefreshNudgeFragment(isPhoneNumberAuthEnabled: Boolean) {
        findMainNavController()?.navigateSafeNestedGraph(
            R.id.sign_in,
            R.id.profileRefreshNudgeFragment,
            ProfileRefreshNudgeFragmentArgs(isPhoneNumberAuthEnabled).toBundle()
        )
    }

    private fun navigateToPersonalInformationPage() {
        findMainNavController()?.navigateSafeNestedGraph(
            R.id.sign_in,
            R.id.editPersonalInformationFragment
        )
    }

    private fun displayGuestExperienceFragment(
        confirmationNumber: String,
        navActionId: String,
        surveyId: String?
    ) {
        val args = GuestExperienceFragmentArgs(
            tripId = confirmationNumber,
            navActionId = navActionId,
            surveyId = surveyId
        )
        startActivity(
            MRTNavigationBuilder(R.navigation.trips_10, R.id.guestExperienceFragment)
                .addExtras(args.toBundle())
                .buildIntent(this)
        )
    }

    private fun displayCheckInFragment(
        confirmationNumber: String,
        isRedesignEnabled: Boolean,
    ) {
        if (isRedesignEnabled) {
            val args = CheckInFragmentArgs(
                confirmationNumber = confirmationNumber,
                isFromPush = true,
            )
            startActivity(
                MRTNavigationBuilder(R.navigation.trips_10, R.id.checkInFragment)
                    .addExtras(args.toBundle())
                    .buildIntent(this)
            )
        } else {
            val args = LegacyCheckInFragmentArgs(
                tripId = confirmationNumber,
                isFromPush = true,
            )

            startActivity(
                MRTNavigationBuilder(R.navigation.trips_10, R.id.legacyCheckInFragment)
                    .addExtras(args.toBundle())
                    .buildIntent(this)
            )
        }
    }

    private fun displayCoBrandWebView(webUrl: String) {
        val args = CoBrandWebFragmentArgs(webUrl = webUrl)
        startActivity(
            MRTNavigationBuilder(R.navigation.home_10, R.id.coBrandWebFragment)
                .addExtras(args.toBundle())
                .buildIntent(this)
        )
    }

    private fun observeDirectPushNotifications() = lifecycleScope.launch {
        pushNotificationRepository.onPushNotificationEvent(
            NotificationTypes.RoomReadyNotification,
            NotificationTypes.RoomUpgradeNotification,
            NotificationTypes.RoomReadyUpgradeSkipFrontDeskNotification,
            NotificationTypes.RoomReadyUpgradeSeeFrontDeskNotification,
            NotificationTypes.RoomReadySeeFrontDeskNotification,
            NotificationTypes.MobileKeyReadySkipFrontDeskNotification,
            NotificationTypes.MobileKeyReadySeeFrontDeskNotification,
            NotificationTypes.RoomReadyMobileKeyReadySkipFrontDeskNotification,
            NotificationTypes.RoomReadyMobileKeyReadySeeFrontDeskNotification,
            NotificationTypes.SharedMobileKeyAccessRequestNotification, //Shared Mobile Key
            NotificationTypes.SharedMobileKeyIdRequiredNotification, //Shared Mobile Key Id Required
            NotificationTypes.SharedMobileKeyReadyNotification //Shared MK Ready
        ).collect { push ->
            navigateToDeeplink(push)
        }
    }

    private fun observeToastPushNotifications() = lifecycleScope.launch {
        pushNotificationRepository.onPushNotificationEvent(
            //Check-In-Out
            NotificationTypes.CheckInNotification,
            NotificationTypes.CheckOutNotification,
            //SNA
            NotificationTypes.SNADeniedNotification,
            NotificationTypes.SNAGuaranteedNotification,
            //Chat
            NotificationTypes.ChatNotification
        ).collect { push ->
            displayPushNotification(push)
        }
    }

    private fun displayPushNotification(push: PushNotificationModel) {
        when {
            push.isCheckOutNotification -> {
                showSnackBarMessage(R.string.CHECK_OUT_ACTION, push)
            }

            push.isCheckInNotification -> {
                showSnackBarMessage(R.string.STAY_CHECK_IN_TITLE, push) {
                    val deeplinkUri = createDeeplinkUri(push)
                    viewModel.handleDeepLink(deeplinkUri.toString())
                }
            }
            //Chat
            push.isChatNotification -> {
                viewModel.checkForNewChats(push)
                //We show the toast message if user not in chat screen.
                if (findMainNavController()?.currentDestination?.id != R.id.chatMessageFragment) {
                    showSnackBarMessage(R.string.GENERAL_OPEN_BUTTON, push)
                }
            }

            else -> {
                showSnackBarMessage(R.string.GENERAL_OPEN_BUTTON, push)
            }
        }
    }

    /**
     * Generic Push Snackbar function that shows the snack bar with the
     * body of the push and links the user to a destination based on the
     * action id and the optional confirmation number.
     *
     * @param positiveAction The action string resId used to get the name of the action.
     * @param push The push notification model that is being used for the body text of the snack bar.
     * @param action The action to be performed when the positiveAction has been pressed.
     */
    private fun showSnackBarMessage(
        @StringRes positiveAction: Int,
        push: PushNotificationModel,
        action: () -> Unit = {
            navigateToDeeplink(push)
        },
    ) {
        MRTSnackbar.makeMessageWithUserDismiss(
            view = binding.mainCoordinatorLayout,
            message = push.body.orEmpty()
        )
            .addAction(getString(positiveAction)) {
                it.isClickable = false //Prevent Double Clicking
                action()
            }.show()
    }

    private fun navigateToDeeplink(push: PushNotificationModel) {
        val deeplinkUri = createDeeplinkUri(push)
        startActivity(
            MRTNavigationBuilder(deeplinkUri)
                .buildIntent(this@MainActivity)
        )
    }

    private fun createDeeplinkUri(push: PushNotificationModel): Uri {
        val deeplinkParams = mutableMapOf(
            DeepLinkConstants.Param.FUNCTION_ID to push.actionId.orEmpty()
        )

        push.confirmationNumber?.let { confirmationNumber ->
            deeplinkParams.put(DeepLinkConstants.Param.CONFIRMATION_NUMBER, confirmationNumber)
        }
        push.sharedToken?.let { sharedToken ->
            deeplinkParams.put(DeepLinkConstants.Param.SHARE_TOKEN, sharedToken)
        }

        deeplinkParams[DeepLinkConstants.Param.IS_FROM_PUSH] = true.toString()

        return DeepLinkUtils.createDeepLinkUri(deeplinkParams)
    }

    private fun handleMainEvent(event: MainEvents) {
        when (event) {
            is MainEvents.NavigateToWelcomeCelebrationFragment -> displayWelcomeCelebrationFragment(
                event.celebrationType
            )

            is MainEvents.NavigateToOnboardingPhaseOneWelcomeScreenFragment -> displayPhaseOneWelcomeCelebrationFragment()
            is MainEvents.NavigateToMRTCelebrationFragment -> displayCelebrationFragment(
                event.celebrationType
            )

            is MainEvents.NavigateToMarketingConsentFragment -> displayMarketConsentModalFragment()
            is MainEvents.NavigateToOnboardingPhaseOneFragment -> displayOnboardingPhaseOneFragment()
            MainEvents.NavigateToFeatureHighlightsFragment -> displayFeatureHighlightsFragment()

            is MainEvents.NavigateToSharedMobileKeyInvitationFragment -> displaySharedMobileKeyInvitationTakeOver(
                event.sharedKeyToken
            )

            is MainEvents.NavigateToGuestExperienceFragment -> displayGuestExperienceFragment(
                event.confirmationNumber,
                event.navActionId,
                event.surveyId
            )

            is MainEvents.NavigateToCheckIn -> displayCheckInFragment(
                event.confirmationNumber,
                event.isRedesignEnabled,
            )

            is MainEvents.NavigateToAnnualEliteProgramFragment -> displayAnnualEliteProgramFragment()
            is MainEvents.NavigateToEnableNotificationFragment -> displayEnableNotificationFragment()
            is MainEvents.NavigateToEnableNotificationNudgeFragment -> displayEnableNotificationNudgeFragment()
            is MainEvents.NavigateToEnhancedSecurityFragment -> displayEnhancedSecurityFragment()
            is MainEvents.NavigateToProfileRefreshNudgeFragment -> displayProfileRefreshNudgeFragment(
                event.isPhoneNumberAuthEnabled
            )

            is MainEvents.NavigateToPersonalInformationFragment -> navigateToPersonalInformationPage()
            is MainEvents.NavigateToEnhancedSecurityNudgeFragment -> {
                displayEnhancedSecurityNudgeFragment()
            }

            is MainEvents.NavigateToCoBrandWebFragment -> displayCoBrandWebView(event.webUrl)
            MainEvents.NavigateToLaunchScreenAdsActivity -> displayLaunchAdsActivity()
            MainEvents.StartLogoReveal -> binding.logoRevealView.showRevealAnimation()
        }
    }

    private fun setupComposeSnackbarHost(composeSnackbarHost: ComposeView) {
        composeSnackbarHost.setContent {
            BonvoyTheme {
                ActivityComposeSnackbarHost(
                    bottomPadding = snackbarBottomPaddingState,
                    onDelegateReady = { activitySnackbarDelegate = it },
                )
            }
        }
    }

    companion object {
        private const val KEY_NAVIGATION_SELECTED_ITEM_ID = "navigation_selected_item_id"

        private const val BACK_PRESS_TO_BACKGROUND_INTERVAL = 3000L
    }
}
