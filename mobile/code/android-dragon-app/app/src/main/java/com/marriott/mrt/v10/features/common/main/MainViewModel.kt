package com.marriott.mrt.v10.features.common.main

import android.content.SharedPreferences
import androidx.lifecycle.viewModelScope
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.extensions.orNull
import com.marriott.mrt.core.push.PushNotificationModel
import com.marriott.mrt.core.push.PushNotificationProvider.Companion.DESTINATION_URL
import com.marriott.mrt.core.util.AJOBlock
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.core.vm.MarriottBaseViewModel
import com.marriott.mrt.v10.core.analytics.MarriottAnalytics
import com.marriott.mrt.v10.core.deep_links.DeepLinkConstants
import com.marriott.mrt.v10.core.deep_links.DeepLinkConstants.Screen.CHECK_IN
import com.marriott.mrt.v10.core.deep_links.DeepLinkConstants.Screen.CHECK_IN_ELIGIBLE
import com.marriott.mrt.v10.core.deep_links.DeepLinkConstants.Screen.COBRAND_WEB_VIEW
import com.marriott.mrt.v10.core.deep_links.DeepLinkConstants.Screen.IN_STAY_SURVEY
import com.marriott.mrt.v10.core.deep_links.DeepLinkConstants.Screen.MOBILE_KEY_SHARE
import com.marriott.mrt.v10.core.deep_links.DeepLinkConstants.Screen.WHAT_TO_EXPECT
import com.marriott.mrt.v10.core.deep_links.DeepLinkConstants.Value.BYPASS_INTERRUPT_NO
import com.marriott.mrt.v10.core.deep_links.DeepLinkUtils
import com.marriott.mrt.v10.core.dependency_injection.CoreModule
import com.marriott.mrt.v10.core.persistence.SharedPreferenceConstants
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FLAG_RECIPE_C
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.persistence.models.trips.TripStatus
import com.marriott.mrt.v10.core.persistence.models.user.UserInfoModel
import com.marriott.mrt.v10.core.persistence.models.user.UserRewardsModel
import com.marriott.mrt.v10.core.persistence.models.user.daysSinceJoining
import com.marriott.mrt.v10.core.persistence.models.user.primaryOrFirst
import com.marriott.mrt.v10.core.push_notification.base.PushNotificationRepository
import com.marriott.mrt.v10.core.repositories.celebration.CelebrationRepository
import com.marriott.mrt.v10.core.repositories.chat.ChatRepository
import com.marriott.mrt.v10.core.repositories.config.ConfigRepository
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.repositories.feature_highlights.FeatureHighlightsRepository
import com.marriott.mrt.v10.core.repositories.observe
import com.marriott.mrt.v10.core.repositories.trips.ReservationRepository
import com.marriott.mrt.v10.core.repositories.trips.TripsRepository
import com.marriott.mrt.v10.core.repositories.trips.observeTrips
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.repositories.user.observeCommunicationPreferences
import com.marriott.mrt.v10.core.repositories.user.observeUser
import com.marriott.mrt.v10.core.util.AdsPageUtils
import com.marriott.mrt.v10.core.util.DateUtils.isWithinXDays
import com.marriott.mrt.v10.core.util.DeviceUtils
import com.marriott.mrt.v10.core.util.RewardLevelTypes
import com.marriott.mrt.v10.core.util.RewardLevelTypes.isLifeTimeAchieved
import com.marriott.mrt.v10.core.util.RewardLevelTypes.isUserLevelDowngraded
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.core.util.filterSuccessfulValues
import com.marriott.mrt.v10.core.util.filterTerminalValues
import com.marriott.mrt.v10.features.discovery.inspiration.InspirationService
import com.marriott.mrt.v10.features.discovery.inspiration.merchandising_cards.MerchandisingTargetResponse
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.profile_refresh.util.ProfileRefreshEvent
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.profile_refresh.util.ProfileRefreshUtils
import com.marriott.mrt.v10.features.loyalty.sub_features.nudges.common.AnnualEliteProgramRepository
import com.marriott.mrt.v10.features.loyalty.sub_features.nudges.common.NudgeUtils
import com.marriott.mrt.v10.features.loyalty.sub_features.nudges.common.NudgeViewType
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.Locale
import javax.inject.Inject
import javax.inject.Named

/**
 * ViewModel for [MainActivity], the main activity for the Marriott
 * Android app. Data fetches and logic needed app-wide can be performed
 * here.
 */
@HiltViewModel
class MainViewModel @Inject constructor(
        private val celebrationRepository: CelebrationRepository,
        private val authManager: AuthManager,
        private val userRepository: UserRepository,
        private val dateResolver: MRTDateResolver,
        private val featureFlagRepository: FeatureFlagRepository,
        private val tripsRepository: TripsRepository,
        private val reservationRepository: ReservationRepository,
        private val inspirationService: InspirationService,
        private val chatRepository: ChatRepository,
        private val pushNotificationRepository: PushNotificationRepository,
        private val featureHighlightsRepository: FeatureHighlightsRepository,
        private val configRepository: ConfigRepository,
        @Named(SharedPreferenceConstants.OnboardPrefs.NAME) val sharedPrefs: SharedPreferences,
        private val analytics: MainNavAnalytics,
        private val nudgeUtils: NudgeUtils,
        private val annualEliteProgramRepository: AnnualEliteProgramRepository,
        private val adsPageUtils: AdsPageUtils,
        @Named(SharedPreferenceConstants.NotificationPrefs.NAME)
        private val notificationPreferences: SharedPreferences,
        private val profileRefreshUtils: ProfileRefreshUtils,
        @Named(CoreModule.DISPATCHER_IO)
        private val dispatcherIO: CoroutineDispatcher,
        @Named(SharedPreferenceConstants.LoyaltyPrefs.NAME)
        private val loyaltySharedPrefs: SharedPreferences
) : MarriottBaseViewModel<MainState, MainEvents>(analytics) {

    private val celebratoryMomentsBirthdayDateFormat by lazy {
        dateResolver.getDateFormatter(R.string.CELEBRATORY_MOMENTS_BIRTHDAY_MONTH_DATE_YEAR_LONG)
    }

    private var sharedMobileKeyToken: String = ""
    private var isPhoneNumberAuthEnabled: Boolean = true

    private val navAnalyticsDelay = 500L
    private val nudgeDelayTimeMillis: Long = 1000L
    private val programPartnerPreferences =
            userRepository.programPartners.observeCommunicationPreferences()
                    .filterSuccessfulValues()

    override fun buildInitialState() = MainState()

    init {
        fetchInspirationContent()
        observeForUnreadUpdates()
        viewModelScope.launch {
            val defaultNudgeDelay =
                    configRepository.config().first().defaultProfileRefreshNudgeAskDays
            val intervalDays = nudgeUtils.getIntervalDaysOfDisplayProfileRefreshNudge()
            if (intervalDays != NudgeUtils.PROFILE_REFRESH_INTERVAL_IN_DAYS_POST_VERIFICATION && intervalDays != NudgeUtils.PROFILE_REFRESH_INTERVAL_IN_DAYS_POST_CLOSE) {
                nudgeUtils.setDefaultProfileRefreshNudgeAskDays(defaultNudgeDelay)
            }
            /**
             * Collecting on customer id to display confetti animation for join
             */
            authManager.customerIdFlow.collect { customerId ->
                if (customerId.isNotEmpty()) {
                    checkAndUpdateStayPushSubscriptionStatus()
                }
            }
        }
        showOnboardingScreen()
        viewModelScope.launch {
            inspirationService.observeSignInStatusForFetchingInspirationContent()
        }
        if (featureHighlightsRepository.shouldBypassInterrupt.not()) {
            handleCelebratoryMoments()
        }
        handleProgramPartner()
    }

    /**
     *To display profile refresh nudge
     */
    fun showProfileRefreshDialog() {
        viewModelScope.launch {
            val userInfoModel = userRepository.userInfo.observeUser().first().successValue()
            if (nudgeUtils.hasLastSeenProfileRefreshNudgeElapsed()) {
                val isChineseUser = userInfoModel?.isChineseUser() ?: false
                val phone = userInfoModel?.phones?.firstOrNull()?.phoneNumber
                observeEditProfileResult()

                delay(nudgeDelayTimeMillis)
                if (isChineseUser && phone.isNullOrEmpty().not()) {
                    isPhoneNumberAuthEnabled()
                } else {
                    nudgeUtils.resetIntervalDaysOfDisplayProfileRefreshNudge(false)
                    nudgeUtils.resetProfileRefreshTime()
                    sendEvent(
                            MainEvents.NavigateToProfileRefreshNudgeFragment(
                                    isPhoneNumberAuthEnabled
                            )
                    )
                }
            } else {
                showConsentDialog()
            }
        }
    }

    /**
     * Displays the logo reveal OR the Chinese launch ads if certain conditions are met.
     *
     * This method checks if the provided data string is not a deep link, the application is the China version,
     * and the user is signed in. If these conditions are met, it further checks if the ad image is available
     * in the cache. If the image is available, it navigates to the launch screen ads activity. Otherwise, it
     * starts the logo reveal process. Regardless of the outcome, it starts fetching the launch ads content in
     * the background.
     *
     * @param dataString The data string to be checked for deep link and other conditions.
     */
    fun showLogoRevealOrAdScreen(dataString: String) = viewModelScope.launch(dispatcherIO) {
        if (adsPageUtils.shouldShowAdsScreen(dataString)) {
            // Check if the image is available to display
            if (adsPageUtils.isCachedAdsExist()) {
                // We have image in cache; open Ad screen
                sendEvent(MainEvents.NavigateToLaunchScreenAdsActivity)
            } else {
                //Requisite data is not available.Let go with BAU
                sendEvent(MainEvents.StartLogoReveal)
            }
        } else {
            sendEvent(MainEvents.StartLogoReveal)
        }
    }

    private fun observeEditProfileResult() {
        viewModelScope.launch {
            profileRefreshUtils.profileRefreshEvent.collectLatest { event ->
                when (event) {
                    is ProfileRefreshEvent.ProfileRefreshSuccess -> {
                        nudgeUtils.resetIntervalDaysOfDisplayProfileRefreshNudge(true)
                        showConsentDialog()
                    }

                    is ProfileRefreshEvent.MFASuccess -> {
                        delay(nudgeDelayTimeMillis)
                        sendEvent(MainEvents.NavigateToPersonalInformationFragment)
                    }

                    is ProfileRefreshEvent.ShowProfileRefreshNudge -> {
                        delay(nudgeDelayTimeMillis)
                        sendEvent(
                                MainEvents.NavigateToProfileRefreshNudgeFragment(
                                        isPhoneNumberAuthEnabled
                                )
                        )
                    }

                    is ProfileRefreshEvent.CloseNudge -> {
                        showConsentDialog()
                    }
                }
            }
        }
    }

    private fun handleCelebratoryMoments() {
        /**
         * Checking for Birthday celebration animation and
         * Collecting on userInfo as birthday will be checked when ever value gets updated
         */
        viewModelScope.launch {
            userRepository.userInfo.observeUser().filterSuccessfulValues()
                    .collect { userInfoModel ->
                        if (shouldDisplayBirthdayCelebration(userInfoModel) &&
                            featureHighlightsRepository.shouldBypassInterrupt.not()
                        ) {
                            MarriottAnalytics.AJO_BLOCK_STATUS = AJOBlock.blockAJOTemporarily()
                            delay(nudgeDelayTimeMillis)
                            sendEvent(
                                    MainEvents.NavigateToMRTCelebrationFragment(
                                            CelebrationTypes.BIRTHDAY_CELEBRATION
                                    )
                            )
                        }
                    }
        }

        /**
         * Collecting on rewards since all the elite level updates will happen with
         * UserRewards Model getting updated
         */
        viewModelScope.launch {
            userRepository.rewards.observe().filterSuccessfulValues().collect { userRewardsModel ->
                when {
                    shouldDisplayWelcomeEliteLevelCelebration(userRewardsModel) -> {
                        MarriottAnalytics.AJO_BLOCK_STATUS = AJOBlock.blockAJOTemporarily()
                        delay(nudgeDelayTimeMillis)
                        sendEvent(
                                MainEvents.NavigateToWelcomeCelebrationFragment(
                                        CelebrationTypes.WELCOME_ELITE_LEVEL
                                )
                        )
                    }

                    shouldDisplayLifeTimeAchievementCelebration(userRewardsModel) -> {
                        MarriottAnalytics.AJO_BLOCK_STATUS = AJOBlock.blockAJOTemporarily()
                        delay(nudgeDelayTimeMillis)
                        sendEvent(
                                MainEvents.NavigateToMRTCelebrationFragment(
                                        CelebrationTypes.LIFETIME_ACHIEVEMENT_CELEBRATION
                                )
                        )
                    }

                    shouldDisplayRenewCurrentLevelCelebration(userRewardsModel) -> {
                        MarriottAnalytics.AJO_BLOCK_STATUS = AJOBlock.blockAJOTemporarily()
                        delay(nudgeDelayTimeMillis)
                        sendEvent(
                                MainEvents.NavigateToWelcomeCelebrationFragment(
                                        CelebrationTypes.WELCOME_RENEWED_LEVEL
                                )
                        )
                    }
                }
            }
        }
    }

    private fun handleProgramPartner() {
        viewModelScope.launch {
            programPartnerPreferences.collect {
                // no-op, calling early to cache data
            }
        }
    }

    private fun showOnboardingScreen() {
        if (!sharedPrefs.getBoolean(
                    SharedPreferenceConstants.OnboardPrefs.Keys.ON_BOARD_DISPLAYED, false
            ) &&
            featureHighlightsRepository.shouldBypassInterrupt.not() &&
            authManager.customerId == null
        ) {
            MarriottAnalytics.AJO_BLOCK_STATUS = AJOBlock.blockAJOTemporarily()
            sendEvent(MainEvents.NavigateToOnboardingPhaseOneFragment)
        }
    }

    /**
     * Send an event to show SharedMobileKeyInvitationFragment if there is a sharedMobileKeyToken
     */
    private fun checkSharedMobileKeyToken(sharedMobileKeyToken: String) {
        this.sharedMobileKeyToken = sharedMobileKeyToken
        authManager.customerId?.let {
            showSharedMobileKeyInvitation()
        }
    }

    private fun showSharedMobileKeyInvitation() {
        if (!sharedMobileKeyToken.isNullOrEmpty()) {
            sendEvent(MainEvents.NavigateToSharedMobileKeyInvitationFragment(sharedMobileKeyToken))
            sharedMobileKeyToken = ""
        }
    }

    private fun showAnnualEliteProgramScreen() {
        viewModelScope.launch {
            val rewardsModel = userRepository.rewards.observe().filterSuccessfulValues().first()

            // Show annual elite interrupt only if MRT_ANNUAL_ELITE_PROCESSING_INTERRUPT feature flag is ON
            // Account should be older than 60 days to be eligible to display annual elite nudge.
            // Annual elite program should show after 30 days
            if (featureFlagRepository.isFlagEnabled(
                        FeatureFlagEntry.MRT_ANNUAL_PROCESSING_INTERRUPT
                ) &&
                rewardsModel.daysSinceJoining(dateResolver) >= 60 &&
                annualEliteProgramRepository.hasLastSeenAnnualEliteProgramNudgeTimeElapsed()
            ) {
                MarriottAnalytics.AJO_BLOCK_STATUS = AJOBlock.blockAJOTemporarily()
                delay(nudgeDelayTimeMillis)
                sendEvent(MainEvents.NavigateToAnnualEliteProgramFragment)
            } else {
                showFeatureHighlightOrConsentDialog()
            }
        }
    }

    /**
     * Function to extract params from the deeplink URL.
     *
     * Note: ONLY deep links that require special logic before navigation should be handled here.
     * For example, shared mobile key must check its feature flag and validate the SMK token prior
     * to navigating. All other deep links can and should be handled by defining a <deepLink> tag
     * in the navigation graph and allowing the navigation framework to handle the deep link
     * automatically.
     *
     * @param deeplinkUrl contained the deeplink URL
     */
    fun handleDeepLink(deeplinkUrl: String?) {
        viewModelScope.launch {
            deeplinkUrl?.let { url ->
                val deeplinkQueryParams = DeepLinkUtils.parseUri(url)
                when (deeplinkQueryParams[DeepLinkConstants.Param.FUNCTION_ID]) {
                    MOBILE_KEY_SHARE ->
                        //Check if recipient FF is ON and show invitation modal
                        if (featureFlagRepository.isFlagEnabled(
                                    FeatureFlagEntry.MOBILE_KEY_SHARE_RECIPIENT_FLOW
                            )
                        ) {
                            val sharedKeyToken =
                                    deeplinkQueryParams[DeepLinkConstants.Param.SHARED_KEY_TOKEN]
                            //check the token, so that the invitation modal will be shown
                            checkSharedMobileKeyToken(sharedKeyToken ?: "")
                        }

                    WHAT_TO_EXPECT -> deeplinkQueryParams[DeepLinkConstants.Param.CONFIRMATION_NUMBER]?.let {
                        navigateToWhatToExpect(it, WHAT_TO_EXPECT)
                    }

                    CHECK_IN_ELIGIBLE,
                    CHECK_IN -> {
                        val confirmationNumber =
                                deeplinkQueryParams[DeepLinkConstants.Param.CONFIRMATION_NUMBER]
                                        ?: return@launch
                        navigateToCheckIn(confirmationNumber)
                    }

                    IN_STAY_SURVEY -> {
                        val surveyId = deeplinkQueryParams[DeepLinkConstants.Param.SURVEY_ID]
                                ?: return@launch
                        val confirmationNumber =
                                deeplinkQueryParams[DeepLinkConstants.Param.CONFIRMATION_NUMBER]
                                        ?: return@launch
                        navigateToInStaySurvey(
                                surveyId = surveyId,
                                confirmationNumber = confirmationNumber
                        )
                    }

                    // DESTINATION_URL need to be lowercase to properly evaluate the key
                    COBRAND_WEB_VIEW -> deeplinkQueryParams[DESTINATION_URL.lowercase()]?.let {
                        navigateToCoBrandWebView(it)
                    }

                }
            }
        }
    }

    /**
     * Fun to show EnableNotificationDialog or MarketingNotification screen after checking necessary conditions.
     */
    private fun showConsentDialog() {
        viewModelScope.launch {
            userRepository.userInfo.observeUser().filterSuccessfulValues().first().let { userInfo ->
                val isDualNudgeEnabled = featureFlagRepository.isFlagEnabled(
                        FeatureFlagEntry.MRT_SHOW_DUAL_NUDGE
                )
                val isMarketingNudgeEnabled = featureFlagRepository.isFlagEnabled(
                        FeatureFlagEntry.MRT_SHOW_MARKETING_NUDGE
                )
                val anyActiveTrips = areThereActiveTripsFlows()

                when (
                    nudgeUtils.getNudgeViewType(
                            userInfo,
                            isDualNudgeEnabled,
                            isMarketingNudgeEnabled,
                            anyActiveTrips
                    )
                ) {
                    NudgeViewType.DUAL_NUDGE -> {
                        delay(nudgeDelayTimeMillis)
                        if (celebrationRepository.getIsNewJoiner()) {
                            sendEvent(MainEvents.NavigateToEnableNotificationFragment)
                        } else {
                            if (featureHighlightsRepository.shouldBypassInterrupt.not()) {
                                sendEvent(MainEvents.NavigateToEnableNotificationNudgeFragment)
                            }
                        }
                    }

                    NudgeViewType.MARKETING_NUDGE -> {
                        delay(nudgeDelayTimeMillis)
                        if (featureHighlightsRepository.shouldBypassInterrupt.not()) {
                            sendEvent(MainEvents.NavigateToMarketingConsentFragment)
                        }
                    }

                    NudgeViewType.NONE -> {
                        // no-op
                    }
                }
            }
            // Reset the value once all interrupts are bypassed.
            featureHighlightsRepository.updateBypassInterrupt(BYPASS_INTERRUPT_NO)
        }
    }

    /**
     * Returns true for any Trip that is ACTIVE.
     *
     * An ACTIVE trip is any trip that is BOOKED, RESERVED, PAV, or in current day.
     *
     * @return true if any trip is active. Otherwise, false.
     */
    private suspend fun areThereActiveTripsFlows() = tripsRepository
            .getTrips(status = TripStatus.ACTIVE)
            .observeTrips()
            .filterSuccessfulValues()
            .first()
            .trips
            .any()

    /**
     * Function to check and update the stay push subscription status
     */
    private suspend fun checkAndUpdateStayPushSubscriptionStatus() {
        userRepository.userInfo.observeUser().filterSuccessfulValues().collect { userInfoModel ->
            if (!pushNotificationRepository.shouldUpdateStayNotificationFromSharedPrefs) {
                val storedIsStayPushSubscribedKey =
                        SharedPreferenceConstants.NotificationPrefs.Keys.getStoredStayPushSubscriptionStatus(
                                userInfoModel.customerId
                        )
                val storedIsStayPushSubscribed = notificationPreferences.getBoolean(
                        storedIsStayPushSubscribedKey,
                        false
                )

                //Checking if the stored value differs from the API value
                if (storedIsStayPushSubscribed != userInfoModel.isNotificationSubscribed) {
                    // Make the call to update the stay push subscription status using the stored value
                    userRepository.toggleStayPush(
                            stayPushInd = storedIsStayPushSubscribed,
                            deviceId = DeviceUtils.Application.getDeviceId(),
                            guestServiceId = pushNotificationRepository.getGuestServiceId()
                    ).filterTerminalValues().first()

                    delay(nudgeDelayTimeMillis)
                    userRepository.userInfo.forceUpdate()
                }

                //Reset the sharedPrefs value after the update to avoid unnecessary checks unless the user signs in
                pushNotificationRepository.shouldUpdateStayNotificationFromSharedPrefs = true
            }
            showAnnualEliteProgramScreen()
        }
    }

    /**
     * Check if the WelcomeCelebrationFragment should be shown and tell the UI to show it if so.
     */
    fun showWelcomeCelebrationDialog() {
        viewModelScope.launch {
            if (celebrationRepository.getIsNewJoiner()) {
                celebrationRepository.saveIsNewJoiner(false)
                sendEvent(MainEvents.NavigateToOnboardingPhaseOneWelcomeScreenFragment)
            }
        }
    }

    fun showEnhancedSecurityNudge() {
        viewModelScope.launch {
            val isMFANudgeEnabled = featureFlagRepository.isFlagEnabled(
                    FeatureFlagEntry.MFA_SIGNIN_MODAL_NUDGE_FEATURE
            )
            val isGlobalMFAEnabled =
                    featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MFA_GLOBAL_FEATURE)
            val isUSCanadaMFAEnabled = featureFlagRepository.isFlagEnabled(
                    FeatureFlagEntry.MFA_USA_AND_CANADA_ONLY_FEATURE
            )

            val userInfoModel =
                    userRepository.userInfo.observeUser().filterTerminalValues().first().value()

            if (shouldDisplayEnhancedSecurityNudge(
                        mfaNudgeEnabled = isMFANudgeEnabled,
                        isUserMFAOptedIn = userInfoModel?.mfaOptIn.getOrDefault(),
                        isGlobalMFAEnabled = isGlobalMFAEnabled,
                        isUSCanadaMFAEnabled = isUSCanadaMFAEnabled,
                        countryCode = userInfoModel?.addresses?.primaryOrFirst()?.countryCode.orEmpty()
                )
            ) {
                MarriottAnalytics.AJO_BLOCK_STATUS = AJOBlock.blockAJOTemporarily()
                delay(nudgeDelayTimeMillis)
                if (celebrationRepository.getIsNewJoiner()) {
                    sendEvent(MainEvents.NavigateToEnhancedSecurityFragment)
                } else {
                    if (featureHighlightsRepository.shouldBypassInterrupt.not()) {
                        sendEvent(MainEvents.NavigateToEnhancedSecurityNudgeFragment)
                    }
                }

            } else {
                showWelcomeCelebrationDialog()
            }
        }

    }

    /**
     * Respond to nav changes from the UI.
     *
     * @param navFromTabClick boolean indicating if this navigation event is from a bottom tab click
     */
    fun navChangeEvent(navFromTabClick: Boolean) = viewModelScope.launch {
        if (navFromTabClick && featureFlagRepository.isFlagEnabled(
                    FeatureFlagEntry.MRT_NAV_TAB_ANALYTICS
            )
        ) {
            delay(navAnalyticsDelay) // delay to make sure new page name was set.
            analytics.trackNavChange()
        }
    }

    fun showFeatureHighlightOrConsentDialog() {
        viewModelScope.launch {
            if (sharedMobileKeyToken.isNotEmpty()) {
                MarriottAnalytics.AJO_BLOCK_STATUS = AJOBlock.blockAJOTemporarily()
                sendEvent(
                        MainEvents.NavigateToSharedMobileKeyInvitationFragment(sharedMobileKeyToken)
                )
                sharedMobileKeyToken = ""
            }

            val profileRefreshNudgeFeatureFlag = featureFlagRepository.isFlagEnabled(
                    FeatureFlagEntry.MRT_PROFILE_REFRESH_NUDGE_FEATURE
            )
            // Show Feature Highlights dialog if there are any items to show
            when {
                featureHighlightsRepository.hasUnshownFeatureHighlights() &&
                        featureHighlightsRepository.shouldBypassInterrupt.not() -> {
                    MarriottAnalytics.AJO_BLOCK_STATUS = AJOBlock.blockAJOTemporarily()
                    delay(nudgeDelayTimeMillis)
                    sendEvent(MainEvents.NavigateToFeatureHighlightsFragment)
                }

                profileRefreshNudgeFeatureFlag &&
                        nudgeUtils.hasLastSeenProfileRefreshNudgeElapsed() -> showProfileRefreshDialog()

                else -> showConsentDialog()
            }
        }
    }

    private suspend fun shouldDisplayBirthdayCelebration(userInfoModel: UserInfoModel): Boolean {
        if (featureFlagRepository.isFlagEnabled(
                    FeatureFlagEntry.CELEBRATORY_MOMENTS_BIRTHDAY_FEATURE
            )
        ) {
            if (userInfoModel.birthday.isNotBlank()) {
                val birthDate = celebratoryMomentsBirthdayDateFormat.parse(
                        "${userInfoModel.birthday}-${
                            Calendar.getInstance().get(Calendar.YEAR)
                        }"
                )
                /**
                 * Check if birthday of user is within a week and if yes
                 * then show the celebration Since we get the birthday in
                 * MM-dd format adding year at the end to parse the date
                 */
                return (
                        birthDate != null &&
                                birthDate.time.isWithinXDays(7) &&
                                celebrationRepository.getBirthdayCelebrationShownYearValue() != Calendar.getInstance()
                                .get(Calendar.YEAR)
                        )
            }
        }
        return false
    }

    private suspend fun shouldDisplayLifeTimeAchievementCelebration(
            userRewardsModel: UserRewardsModel
    ): Boolean {
        val eliteLifeTimeAchievementEnabled = featureFlagRepository.isFlagEnabled(
                FeatureFlagEntry.CELEBRATORY_MOMENTS_LIFETIME_FEATURE
        )
        val eliteLifeTimeLevel = userRewardsModel.eliteLifeTimeLevelCode?.orNull()
                ?: userRewardsModel.currentLevelType
        val storedLifeTimeLevel = celebrationRepository.getSavedLifeTimeLevelValue()
        val achieveLevelReasonCode = userRewardsModel.achieveLevelReasonCode

        if (storedLifeTimeLevel.isNullOrEmpty()) {
            celebrationRepository.saveLifeTimeLevelValue(eliteLifeTimeLevel)
        } else if (storedLifeTimeLevel != eliteLifeTimeLevel && isLifeTimeAchieved(
                    eliteLifeTimeLevel
            ) &&
            eliteLifeTimeAchievementEnabled && !isUserLevelDowngraded(achieveLevelReasonCode)
        ) {
            celebrationRepository.saveLifeTimeLevelValue(eliteLifeTimeLevel)
            return true
        }
        return false
    }

    /**
     * Check if we need to show Welcome celebration for elite level
     * achieved
     */
    private suspend fun shouldDisplayWelcomeEliteLevelCelebration(
            userRewardsModel: UserRewardsModel
    ): Boolean {
        if (featureHighlightsRepository.shouldBypassInterrupt) {
            return false
        }

        return shouldDisplayWelcomeEliteLevelCelebrationHelper(userRewardsModel)
    }

    private suspend fun shouldDisplayWelcomeEliteLevelCelebrationHelper(
            userRewardsModel: UserRewardsModel
    ): Boolean {
        val nextLevelFeatureFlagEnabled = featureFlagRepository.isFlagEnabled(
                FeatureFlagEntry.CELEBRATORY_MOMENTS_NEXT_LEVEL_FEATURE
        )
        val storedMemberLevelCode = celebrationRepository.getMemberLevelCode()
        val currentLevel = RewardLevelTypes.getRewardsLevel(userRewardsModel.currentLevelType)

        //Keep updating preference with latest rewards level
        if (storedMemberLevelCode != currentLevel.toString()) {
            celebrationRepository.saveMemberLevelCode(
                    RewardLevelTypes.getRewardsLevel(userRewardsModel.currentLevelType).toString()
            )
        }

        if (storedMemberLevelCode.isNullOrEmpty()) {
            celebrationRepository.saveMemberLevelCode(
                    RewardLevelTypes.getRewardsLevel(userRewardsModel.currentLevelType).toString()
            )
        } else {
            val storedMemberLevelOrdinal = RewardLevelTypes.RewardsLevels.valueOf(
                    storedMemberLevelCode.toString()
            ).ordinal
            val eliteLifeTimeLevel = userRewardsModel.eliteLifeTimeLevelCode?.orNull()
                    ?: userRewardsModel.currentLevelType
            if (storedMemberLevelCode != currentLevel.toString() &&
                storedMemberLevelOrdinal < currentLevel.ordinal && //To suppress downgrade of Elite Level
                !isLifeTimeAchieved(
                        eliteLifeTimeLevel
                ) && // To suppress higher Elite Level to lifetime Elite level
                nextLevelFeatureFlagEnabled
            ) {
                celebrationRepository.saveMemberLevelCode(
                        RewardLevelTypes.getRewardsLevel(userRewardsModel.currentLevelType)
                                .toString()
                )
                return true
            }
        }

        return false
    }

    /**
     * Check if we need to show celebration for renewal of current level
     */
    private suspend fun shouldDisplayRenewCurrentLevelCelebration(
            userRewardsModel: UserRewardsModel
    ): Boolean {
        if (featureHighlightsRepository.shouldBypassInterrupt) {
            return false
        }

        return shouldDisplayRenewCurrentLevelCelebrationHelper(userRewardsModel)
    }

    private suspend fun shouldDisplayRenewCurrentLevelCelebrationHelper(
            userRewardsModel: UserRewardsModel
    ): Boolean {
        val renewCurrentLevelFeatureFlagEnabled = featureFlagRepository.isFlagEnabled(
                FeatureFlagEntry.SHOW_REWARDS_RENEW_NIGHTS_COPY_FEATURE
        )

        if (renewCurrentLevelFeatureFlagEnabled) {
            var shouldRenew = false
            when {
                RewardLevelTypes.isRenewingCurrentLevel(
                        userRewardsModel.eliteNightsToRenewCurrent.getOrDefault(),
                        userRewardsModel.currentLevelTypeDescription.getOrDefault(),
                        userRewardsModel.currentLevelType.getOrDefault(),
                        userRewardsModel.totalRevenue,
                        configRepository.config().first().rewardsAccountRequiredLevelRevenue
                ) -> {
                    celebrationRepository.saveRenewalYear(Calendar.getInstance().get(Calendar.YEAR))
                    shouldRenew = false
                }

                celebrationRepository.getRenewalYear() > 0 && celebrationRepository.getRenewalYear() == Calendar.getInstance()
                        .get(Calendar.YEAR) -> {
                    celebrationRepository.saveRenewalYear(0)
                    shouldRenew = true
                }
            }
            return shouldRenew
        }

        return false
    }

    /**
     * Check if the enhanced security nudge should be shown only if...
     *      1. MFA Nudge Feature Flag is true
     *      2. User is not opted into MFA
     *      3. For US and Canada Users when MRTMultiFactorUSandCanadaOnlyFeature is enabled
     *      4. For all users except China when MRTMultiFactorAuthenticationFeature is enabled.
     *
     * @param mfaNudgeEnabled true if feature flag MRTMultiFactorSignInModalNudgeFeature is true, otherwise false
     * @param isUserMFAOptedIn true if user data is available and user is opted into MFA, otherwise false
     * @param isGlobalMFAEnabled true if feature flag MRTMultiFactorAuthenticationFeature is true, otherwise false
     * @param isUSCanadaMFAEnabled true if feature flag MRTMultiFactorUSandCanadaOnlyFeature is true, otherwise false
     * @param countryCode User's country code or empty
     */
    private fun shouldDisplayEnhancedSecurityNudge(
            mfaNudgeEnabled: Boolean,
            isUserMFAOptedIn: Boolean,
            isGlobalMFAEnabled: Boolean,
            isUSCanadaMFAEnabled: Boolean,
            countryCode: String
    ): Boolean = mfaNudgeEnabled &&
            isUserMFAOptedIn.not() &&
            featureHighlightsRepository.shouldBypassInterrupt.not() &&
            isUSCanadaMFAEnabled(isUSCanadaMFAEnabled, countryCode, isGlobalMFAEnabled)

    private fun isUSCanadaMFAEnabled(
            isUSCanadaMFAEnabled: Boolean,
            countryCode: String,
            isGlobalMFAEnabled: Boolean
    ) =
            (
                    isUSCanadaMFAEnabled && (countryCode == Locale.US.country || countryCode == Locale.CANADA.country) ||
                            isGlobalMFAEnabled && countryCode != Locale.CHINA.country
                    )

    private fun observeForUnreadUpdates() = viewModelScope.launch {
        launch {
            val isReservationRepositoryFeatureEnabled = featureFlagRepository.isFlagEnabled(
                FeatureFlagEntry.MRT_TRIP_UPDATES_RESERVATION_REPOSITORY_FEATURE
            )
            val isDttRecipeCEnabled = featureFlagRepository.isFlagEnabled(
                FeatureFlagEntry.MRT_DTT_TRIPS_DOMAIN_ENABLED,
                FLAG_RECIPE_C
            )
            val unreadTripUpdatesFlow = if (isReservationRepositoryFeatureEnabled && isDttRecipeCEnabled) {
                reservationRepository.hasUnreadActiveReservationUpdates()
            } else {
                tripsRepository.hasUnreadActiveTripUpdates()
            }

            unreadTripUpdatesFlow.combine(chatRepository.observeUnreadMessages()) { hasUnreadUpdates, hasUnreadChat ->
                hasUnreadUpdates || hasUnreadChat
            }.distinctUntilChanged().collect {
                updateState { copy(hasUnread = it) }
            }
        }
        launch {
            inspirationService.hasMerchNotificationFlow.collect {
                updateState { copy(hasMerchNotification = it) }
            }
        }
    }

    private fun fetchInspirationContent() = viewModelScope.launch {
        inspirationService.inspirationResponsesStateFlow.filter { it is LoadingState.Success }
                .collectLatest { loadingState ->
                    val merchandisingCardItem = loadingState.value()
                            ?.firstNotNullOfOrNull { it as? MerchandisingTargetResponse }
                            ?.contentList
                            ?.first()
                            ?.content
                    val unReadItems = inspirationService.unReadMerchItems(merchandisingCardItem)
                    inspirationService.updateMerchNotification(unReadItems.isNotEmpty())
                }
    }

    fun checkForNewChats(push: PushNotificationModel) = viewModelScope.launch {
        push.confirmationNumber?.let {
            chatRepository.checkForNewMessages(it)
        }
    }

    private fun navigateToWhatToExpect(confirmationNumber: String, navActionId: String) {
        sendEvent(MainEvents.NavigateToGuestExperienceFragment(confirmationNumber, navActionId))
    }

    private suspend fun navigateToCheckIn(confirmationNumber: String) {
        val isCheckInRefreshEnabled = featureFlagRepository
                .isFlagEnabled(FeatureFlagEntry.MRT_CHECK_IN_REFRESH_FEATURE)

        sendEvent(
                MainEvents.NavigateToCheckIn(
                        confirmationNumber = confirmationNumber,
                        isRedesignEnabled = isCheckInRefreshEnabled
                )
        )
    }

    /**
     * Navigates to the guest experience page and shows a survey regarding the reservation
     * @param surveyId: Form ID which is used to determine which survey form to show
     * @param confirmationNumber: confirmation number for the reservation that is tied to the survey
     */
    private fun navigateToInStaySurvey(surveyId: String, confirmationNumber: String) {
        sendEvent(
                MainEvents.NavigateToGuestExperienceFragment(
                        confirmationNumber = confirmationNumber,
                        navActionId = IN_STAY_SURVEY,
                        surveyId = surveyId
                )
        )
    }

    private fun navigateToCoBrandWebView(webUrl: String) {
        sendEvent(
                MainEvents.NavigateToCoBrandWebFragment(
                        webUrl = webUrl
                )
        )
    }

    private suspend fun isPhoneNumberAuthEnabled() {
        viewModelScope.launch {
            val rewardsModel = userRepository.rewards.observeUser().first().successValue()
            rewardsModel?.let {
                val result = userRepository.isMobileAuthEnabled(it.rewardsNumber)
                if (result.isSuccess) {
                    nudgeUtils.resetIntervalDaysOfDisplayProfileRefreshNudge(false)
                    nudgeUtils.resetProfileRefreshTime()
                    isPhoneNumberAuthEnabled = result.successValue()?.isPhoneAuthEnabled ?: false
                    sendEvent(
                            MainEvents.NavigateToProfileRefreshNudgeFragment(
                                    isPhoneNumberAuthEnabled
                            )
                    )
                } else {
                    showConsentDialog()
                }
            } ?: showConsentDialog()
        }
    }

    enum class CelebrationTypes {
        BIRTHDAY_CELEBRATION,
        LIFETIME_ACHIEVEMENT_CELEBRATION,
        WELCOME_JOIN,
        WELCOME_ELITE_LEVEL,
        WELCOME_RENEWED_LEVEL
    }
}
