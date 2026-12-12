package com.marriott.mrt.v10.features.loyalty.account_hub.profile_hub.viewModel

import android.content.SharedPreferences
import androidx.core.content.edit
import androidx.lifecycle.viewModelScope
import com.marriott.components.click_sequence.ClickSequenceView
import com.marriott.components.generic_adapter.GenericItem
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.logging.TLogger
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.core.util.AuthStatus
import com.marriott.mrt.core.vm.MarriottBaseViewModel
import com.marriott.mrt.v10.core.persistence.SharedPreferenceConstants
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModelKeys
import com.marriott.mrt.v10.core.persistence.models.config.getFullMobileNativeAppLink
import com.marriott.mrt.v10.core.persistence.models.config.getGenericMobileNativeAppLink
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.persistence.models.user.FRANCHISE_OWNER
import com.marriott.mrt.v10.core.persistence.models.user.MyProgramPartners
import com.marriott.mrt.v10.core.persistence.models.user.RESIDENCES_CLUB_MEMBER
import com.marriott.mrt.v10.core.persistence.models.user.RESIDENCE_OWNER
import com.marriott.mrt.v10.core.persistence.models.user.RESIDENCE_STATUS_ACTIVE
import com.marriott.mrt.v10.core.persistence.models.user.RESIDENCE_STATUS_PENDING
import com.marriott.mrt.v10.core.persistence.models.user.UserInfoModel
import com.marriott.mrt.v10.core.persistence.models.user.UserRelationshipInformationModel
import com.marriott.mrt.v10.core.persistence.models.user.UserRewardsModel
import com.marriott.mrt.v10.core.persistence.models.user.getLifetimeStatusBadgeDrawable
import com.marriott.mrt.v10.core.push_notification.base.PushNotificationRepository
import com.marriott.mrt.v10.core.repositories.config.ConfigRepository
import com.marriott.mrt.v10.core.repositories.debug.DebugRepository
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.repositories.loyalty_qrv.UserRelationshipRepository
import com.marriott.mrt.v10.core.repositories.loyalty_qrv.observeUserRelationships
import com.marriott.mrt.v10.core.repositories.observeNoCache
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.repositories.user.observeUser
import com.marriott.mrt.v10.core.util.CityUtils.Companion.CHINA_COUNTRY_CODE
import com.marriott.mrt.v10.core.util.DeviceUtils
import com.marriott.mrt.v10.core.util.LocaleUtils
import com.marriott.mrt.v10.core.util.RewardLevelTypes
import com.marriott.mrt.v10.core.util.RewardLevelTypes.findRewardLevelColorByCode
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.core.util.filterTerminalValues
import com.marriott.mrt.v10.core.util.toLoyaltyTier
import com.marriott.mrt.v10.features.common.mfa.utils.HRTMFAEvent
import com.marriott.mrt.v10.features.common.mfa.utils.MFAUtils
import com.marriott.mrt.v10.features.loyalty.account_hub.common.AccountHubUtils.userNameFormat
import com.marriott.mrt.v10.features.loyalty.account_hub.common.QrvUtils
import com.marriott.mrt.v10.features.loyalty.account_hub.common.QrvUtils.isQrvGroupCode
import com.marriott.mrt.v10.features.loyalty.account_hub.profile_hub.viewModel.adapter_model.ProfileHubDebugMenuItem
import com.marriott.mrt.v10.features.loyalty.account_hub.profile_hub.viewModel.adapter_model.ProfileHubDebugMenuItemActions
import com.marriott.mrt.v10.features.loyalty.account_hub.profile_hub.viewModel.adapter_model.ProfileHubMemberRelationshipTileActions
import com.marriott.mrt.v10.features.loyalty.account_hub.profile_hub.viewModel.adapter_model.ProfileHubMemberRelationshipTileItem
import com.marriott.mrt.v10.features.loyalty.account_hub.profile_hub.viewModel.adapter_model.ProfileHubMenu
import com.marriott.mrt.v10.features.loyalty.account_hub.profile_hub.viewModel.adapter_model.ProfileHubMenuActions
import com.marriott.mrt.v10.features.loyalty.account_hub.profile_hub.viewModel.adapter_model.ProfileHubMenuTileItem
import com.marriott.mrt.v10.features.loyalty.sub_features.promotions.common.PromotionUtils.parseDate
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.SkeletonLoaderItem
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Named

@HiltViewModel
class ProfileHubViewModel @Inject constructor(
        private val userRepository: UserRepository,
        private val userRelationshipRepository: UserRelationshipRepository,
        private val debugRepository: DebugRepository,
        private val authManager: AuthManager,
        private val contentResolver: MRTContentResolver,
        private val dateResolver: MRTDateResolver,
        private val pushNotificationRepository: PushNotificationRepository,
        private val configRepository: ConfigRepository,
        private val featureFlagRepository: FeatureFlagRepository,
        private val mfaUtils: MFAUtils,
        private val analytics: ProfileHubAnalytics,
        @Named(SharedPreferenceConstants.KoreanConsentPrefs.NAME) private val koreanSharedPrefs: SharedPreferences,
        @Named(SharedPreferenceConstants.NotificationPrefs.NAME) private val notificationSharedPrefs: SharedPreferences,
        @Named(SharedPreferenceConstants.LoyaltyPrefs.NAME) private val loyaltySharedPrefs: SharedPreferences,
) : MarriottBaseViewModel<ProfileHubState, ProfileHubEvent>(analytics),
    ProfileHubMenuActions,
    ProfileHubMemberRelationshipTileActions,
    ProfileHubDebugMenuItemActions,
    ClickSequenceView.ClickSequenceListener {

    private val TAG = ProfileHubViewModel::class.java.simpleName

    private var memberSupportUrl: String? = null
    private var icpInquiryWebPageUrl: String? = ""
    private var visitHelpCenterUrl: String? = null
    private var collectionPersonalInformationForChinaUrl: String? = null
    private var informationSharedWithThirdPartiesForChinaUrl: String? = null

    private var userInfoLoadingState: LoadingState<UserInfoModel>? = null
    private var userRewardLoadingState: LoadingState<UserRewardsModel>? = null
    private var userProgramPartnersLoadingState: LoadingState<MyProgramPartners>? = null
    private var mfaEventCallbackJob: Job? = null

    private var isHrtEnabled = FeatureFlagEntry.MRT_HRT_403_HANDLING.defaultValueAsBoolean
    private var mobilePhoneAuthFeatureEnable =
            FeatureFlagEntry.MRT_MOBILE_PHONE_AUTH_FEATURE.defaultValueAsBoolean
    private var mobilePhoneVerifyFeatureEnable =
            FeatureFlagEntry.MRT_MOBILE_PHONE_AUTH_PHONE_VERIFY_FEATURE.defaultValueAsBoolean
    private var isQRVFeatureEnabled =
        FeatureFlagEntry.MRT_LOYALTY_QUALIFIED_RATE_VALIDATION.defaultValueAsBoolean
    private var isQRVCorporateEnabled =
        FeatureFlagEntry.MRT_LOYALTY_CORPORATE_QUALIFIED_RATE_VALIDATION.defaultValueAsBoolean

    init {
        viewModelScope.launch {
            isHrtEnabled = featureFlagRepository.isFlagEnabled(
                    FeatureFlagEntry.MRT_HRT_403_HANDLING
            )
            loadFeatureFlags()
            loadConfigModel()
            loadUserInfo()
            updateMenuItems(isLoading = true)
        }
    }

    override fun buildInitialState(): ProfileHubState = ProfileHubState(
            isLoadingData = true,
            appVersion = String.format(
                    contentResolver.getString(
                            R.string.APP_VERSION_LABEL,
                            DeviceUtils.Versions.getVersionNameWithCode()
                    )
            )
    )

    @Suppress("LongMethod")
    override fun onMenuClicked(profileHubMenu: ProfileHubMenu) {
        when (profileHubMenu) {
            ProfileHubMenu.PERSONAL_INFO -> {
                analytics.trackPersonalInfoClick()
                if (isHrtEnabled) {
                    sendEvent(ProfileHubEvent.NavigateToPersonalInformation)
                } else {
                    sendEvent(ProfileHubEvent.ProfileMenuNavigation(ProfileHubMenu.PERSONAL_INFO))
                }
            }

            ProfileHubMenu.WALLET -> {
                analytics.trackWalletClick()
                sendEvent(ProfileHubEvent.ProfileMenuNavigation(ProfileHubMenu.WALLET))
            }

            ProfileHubMenu.PREFERENCES -> {
                analytics.trackPreferencesClick()
                sendEvent(ProfileHubEvent.ProfileMenuNavigation(ProfileHubMenu.PREFERENCES))
            }

            ProfileHubMenu.VERIFIED_SPECIAL_RATES -> {
                sendEvent(ProfileHubEvent.ProfileMenuNavigation(ProfileHubMenu.VERIFIED_SPECIAL_RATES))
            }

            ProfileHubMenu.SECURITY -> {
                analytics.trackSecurityClick()
                sendEvent(ProfileHubEvent.ProfileMenuNavigation(ProfileHubMenu.SECURITY))
            }

            ProfileHubMenu.MEMBER_SUPPORT -> {
                analytics.trackMemberSupportClick()
                memberSupportUrl?.let { url ->
                    sendEvent(ProfileHubEvent.NavigateToMemberSupport(url))
                }
            }

            ProfileHubMenu.COLLECTION_PERSONAL_INFORMATION -> navigateToCollectionPersonalInformationPage()
            ProfileHubMenu.INFORMATION_SHARED_WITH_THIRD_PARTIES -> navigateToInformationSharedPage()

            ProfileHubMenu.PRIVACY_AND_ACCOUNT_MANAGEMENT -> {
                analytics.trackPrivacyClick()
                sendEvent(
                        ProfileHubEvent.ProfileMenuNavigation(
                                ProfileHubMenu.PRIVACY_AND_ACCOUNT_MANAGEMENT
                        )
                )
            }

            ProfileHubMenu.SIGN_OUT -> {
                analytics.trackSignOutClick()
                sendEvent(ProfileHubEvent.ProfileMenuNavigation(ProfileHubMenu.SIGN_OUT))
            }
        }
    }

    override fun onTotalNightsClicked() {
        analytics.trackLifetimeStatusClick()
        sendEvent(ProfileHubEvent.NavigateToLifetimeStatusScreen)
    }

    override fun onDebugMenuItemClicked() {
        sendEvent(ProfileHubEvent.NavigateToDebugMenu)
    }

    override fun onClickSequenceCompleted() {
        if (currentState.isLoadingData) {
            return
        }
        // Check if the debug activity is enabled. If not, we will return from here.
        if (debugRepository.setDebugMenuEnabled(true).not()) {
            return
        }
        val profileHubMenuItems: MutableList<GenericItem> =
                currentState.profileHubMenuItems.toMutableList()
        val debugMenuExists = profileHubMenuItems.any { it is ProfileHubDebugMenuItem }

        if (debugMenuExists.not()) {
            profileHubMenuItems.add(
                    0,
                    buildDebugMenuButton(currentState.iconTintColor)
            )
            updateState {
                copy(
                        profileHubMenuItems = profileHubMenuItems
                )
            }
        }
    }

    fun navigateBack() {
        updateMenuItems(isLoading = true)
        sendEvent(ProfileHubEvent.NavigateBack)
    }

    fun onProfileSavedSuccess() {
        sendEvent(
                ProfileHubEvent.ShowSuccessEvent(
                        contentResolver.getString(
                                R.string.OTP_MANAGE_PROFILE_SUCCESS_HEADER_TEXT
                        ) + "\n" + contentResolver.getString(
                                R.string.OTP_MANAGE_PROFILE_SUCCESS_DETAIL_TEXT
                        )
                )
        )
    }

    /**
     * Stores the stay push subscription status in SharedPreference when the user signs out
     */
    fun storeStayPushSubscriptionStatus() {
        viewModelScope.launch {
            val userInfo = userRepository.userInfo.observeUser().filterTerminalValues().first()
            userInfo.value()?.let { userInfoModel ->
                val offerPushKey =
                        SharedPreferenceConstants.NotificationPrefs.Keys.getStoredStayPushSubscriptionStatus(
                                userInfoModel.customerId.getOrDefault()
                        )
                notificationSharedPrefs.edit {
                    putBoolean(
                        offerPushKey,
                        userInfoModel.isNotificationSubscribed
                    )
                }
            }
        }
    }

    /**
     * Clears all data that is not needed for logged out user
     * We will post the signed out status which will be handled in AuthViewModel
     */
    fun clearAllData() {
        pushNotificationRepository.shouldUpdateStayNotificationFromSharedPrefs = false
        koreanSharedPrefs.edit {
            putBoolean(
                SharedPreferenceConstants.KoreanConsentPrefs.Keys.IS_ALL_TERMS_ACCEPTED,
                false
            )
        }
        loyaltySharedPrefs.edit {
            putBoolean(
                SharedPreferenceConstants.LoyaltyPrefs.Keys.ANIMATE_REWARDS_MEMBER_CARD,
                false
            )
        }
        authManager.postSignInStatus(AuthStatus.UserSignedOutManually)
    }

    /**
     * Refreshes the profile hub data and shows SwipeRefreshLayout loader
     */
    fun refreshProfileHubDetails() {
        updateState { copy(isRefreshing = true) }
        userRepository.rewards.forceUpdate()
        userRepository.userInfo.forceUpdate()
        userRepository.programPartners.forceUpdate()
        viewModelScope.launch {
            shouldShowVerifiedRateMenuItem(true)
        }
    }

    fun triggerAnimationStarted() {
        updateMenuItems(true)
    }

    fun triggerAnimationEnded() {
        updateMenuItems(false)
        sendEvent(ProfileHubEvent.EnterAnimationCompleted)
    }

    fun copyMemberNumberToClipboard(text: String) {
        sendEvent(ProfileHubEvent.CopyMemberNumberToClipboard(text))
    }

    /**
     * Shows the skeleton loader if [isLoading] is true. Else, shows the menu list.
     * @param isLoading if true skeleton should be shown, else false.
     */
    fun updateMenuItems(isLoading: Boolean) {
        if (isLoading) {
            updateState {
                copy(
                        profileHubMenuItems = listOf(
                                SkeletonLoaderItem(
                                        R.layout.loyalty_list_item_profile_hub_menu_skeleton_tile_10
                                )
                        )
                )
            }
        } else {
            viewModelScope.launch {
                debugRepository.isDebugMenuEnabled.collect { isDebugMenuEnabled ->
                    updateState {
                        copy(
                                profileHubMenuItems = buildProfileHubMenuList(
                                        isDebugMenuEnabled,
                                        currentState.iconTintColor
                                )
                        )
                    }
                }
            }
        }
    }

    /**
     * Observes MFA events triggered from MFA flow
     */
    fun observeMFAEvent() {
        if (mfaEventCallbackJob == null) {
            mfaEventCallbackJob = viewModelScope.launch {
                mfaUtils.mfaEvent.collectLatest { mfaEvent ->
                    when (mfaEvent) {
                        is HRTMFAEvent.HRTMFASuccess -> {
                            if (!isHrtEnabled) {
                                sendEvent(ProfileHubEvent.NavigateToPersonalInformation)
                            }
                        }

                        HRTMFAEvent.HRTMFAFailure -> {
                        }
                    }
                }
            }
        }
    }

    /**
     * Cancel Profile Hub Screen MFA event callback observer before we navigate to security screen
     * so that Security MFA event observer observes event gracefully
     */
    fun cancelMFAEventObserver() {
        mfaEventCallbackJob?.cancel()
        mfaEventCallbackJob = null
    }

    private fun loadConfigModel() = viewModelScope.launch {
        configRepository.config().collect {
            memberSupportUrl = it.getGenericMobileNativeAppLink(
                    key = ConfigModelKeys.KEY_CONTACT_MEMBER_SUPPORT_URL,
                    contentResolver = contentResolver
            )
            collectionPersonalInformationForChinaUrl = it.baseUrlZh + it.getGenericMobileNativeAppLink(
                    key = ConfigModelKeys.KEY_COLLECTION_PERSONAL_INFORMATION_URL_ZH,
                    contentResolver = contentResolver
            )
            informationSharedWithThirdPartiesForChinaUrl = it.baseUrlZh + it.getGenericMobileNativeAppLink(
                    key = ConfigModelKeys.KEY_INFORMATION_SHARED_WITH_THIRD_PARTIES_URL_ZH,
                    contentResolver = contentResolver
            )
            icpInquiryWebPageUrl = it.getGenericMobileNativeAppLink(
                    key = ConfigModelKeys.KEY_LINK_ICP_INQUIRY_WEB_PAGE_URL,
                    contentResolver = contentResolver
            )
            visitHelpCenterUrl = it.getFullMobileNativeAppLink(
                    key = ConfigModelKeys.KEY_CONTACT_MEMBER_SUPPORT_URL,
                    contentResolver = contentResolver
            )
        }
    }

    private fun verifyCnPhoneNumber(
            userModel: UserInfoModel?,
            rewards: UserRewardsModel?
    ) {
        viewModelScope.launch {
            mobilePhoneAuthFeatureEnable = featureFlagRepository.isFlagEnabled(
                    FeatureFlagEntry.MRT_MOBILE_PHONE_AUTH_FEATURE
            )
            mobilePhoneVerifyFeatureEnable = featureFlagRepository.isFlagEnabled(
                    FeatureFlagEntry.MRT_MOBILE_PHONE_AUTH_PHONE_VERIFY_FEATURE
            )
            if (userModel != null && rewards != null) {
                val userPhoneNumber = userModel.phones.firstOrNull()?.phoneNumber
                val phoneCountryCode = userModel.phones.firstOrNull()?.countryCode
                val addressCountryCode = userModel.addresses.firstOrNull()?.countryCode
                if (mobilePhoneAuthFeatureEnable && mobilePhoneVerifyFeatureEnable && LocaleUtils.isMainlandChinaLocale() && phoneCountryCode == CHINA_COUNTRY_CODE && addressCountryCode == CHINA_COUNTRY_CODE) {
                    userPhoneNumber?.let {
                        requestCustomerAuthMetadata(it, rewards)
                    }
                }
            }
        }
    }

    private suspend fun requestCustomerAuthMetadata(userPhoneNumber: String, rewards: UserRewardsModel) {
        val rewardNumber: String = rewards.rewardsNumber.getOrDefault()
        val response = userRepository.isMobileAuthEnabled(rewardNumber)
        if (response is LoadingState.Success && response.successValue()?.isPhoneAuthEnabled == false) {
            val message = "${
                contentResolver.getString(
                        R.string.SETTINGS_VERIFY_MOBILE_PHONE
                )
            }\n${
                contentResolver.getString(
                        R.string.SETTINGS_VERIFY_MOBILE_PHONE_REASON
                )
            }"
            sendEvent(ProfileHubEvent.NavigateToVerifyPhonePage(userPhoneNumber, message))
        }
    }

    private suspend fun loadFeatureFlags() {
        isQRVFeatureEnabled = featureFlagRepository.isFlagEnabled(
            FeatureFlagEntry.MRT_LOYALTY_QUALIFIED_RATE_VALIDATION
        )
        isQRVCorporateEnabled = featureFlagRepository.isFlagEnabled(
            FeatureFlagEntry.MRT_LOYALTY_CORPORATE_QUALIFIED_RATE_VALIDATION
        )
    }

    private fun loadUserInfo() = viewModelScope.launch {
        /**
         * We are trying to see if any of the two flows
         * userInfo and userRewards
         * all of these or either of these returned errors
         * UserRewards and UserInfo are heart of Profile screen,
         * we will not be able to show any data without these APIS becoming success
         * Hence if both UserInfo and UserRewards fail we are showing the error message along with the loading state
         * but if any one of the APIs returns success then we will show the data on the screen
         */
        val userInfoLoadingStateFlow = userRepository.userInfo.observeUser()
        val rewardsLoadingStateFlow = userRepository.rewards.observeUser()
        val programPartnerLoadingStateFlow = userRepository.programPartners.observeUser()

        combine(
                userInfoLoadingStateFlow,
                rewardsLoadingStateFlow,
                programPartnerLoadingStateFlow
        ) { userInfo, rewardsInfo, programPartnerInfo ->
            Triple(userInfo, rewardsInfo, programPartnerInfo)
        }.collect {
            val userInfo = it.first
            val rewards = it.second
            val programPartners = it.third

            verifyCnPhoneNumber(userInfo.value(), rewards.value())
            val isSameUser = userInfo.value()?.customerId == rewards.value()?.altCustomerId
            when {
                userInfo.isSuccess || rewards.isSuccess -> {
                    if (isSameUser) {
                        if (userInfoLoadingState != userInfo || userRewardLoadingState != rewards) {
                            buildProfileHub(
                                    userInfo.value(),
                                    rewards.value(),
                                    programPartners.value()
                            )
                            shouldShowVerifiedRateMenuItem(false)
                            userInfoLoadingState = userInfo
                            userRewardLoadingState = rewards
                            userProgramPartnersLoadingState = programPartners
                        }
                        updateState {
                            copy(isRefreshing = false, isLoadingData = false)
                        }
                        //Todo : CrashReporter.endTransaction ==> Will be added here in coming embrace story
                    } else {
                        //Todo : CrashReporter.endTransaction ==> Will be added here in coming embrace story
                    }
                }

                userInfo.isError || rewards.isError -> {
                    updateState {
                        copy(
                                isRefreshing = false
                        )
                    }
                    // Todo : Retry item and CrashReporter.failTransaction will be added here in coming embrace story
                }
            }
            updateMenuItems(isLoading = false)
        }
    }

    private suspend fun buildProfileHub(
            userInfo: UserInfoModel?,
            userRewards: UserRewardsModel?,
            programPartner: MyProgramPartners?
    ) {
        val enrollmentYear = parseDate(userRewards?.enrollmentDate, dateResolver)?.let { date ->
            dateResolver.dateToString(
                    date,
                    R.string.DATE_YEAR
            )
        }.getOrDefault("")

        val enrollmentMonth = parseDate(userRewards?.enrollmentDate, dateResolver)?.let { date ->
            dateResolver.dateToString(
                    date, R.string.DATE_MONTH
            )
        }.getOrDefault("")

        updateState {
            copy(
                    isLoadingData = false,
                    loyaltyTier = userRewards?.currentLevelType.toLoyaltyTier(),
                    iconTintColor = userRewards?.currentLevelType.findRewardLevelColorByCode(),
                    lifetimeStatusBadgeDrawable = userRewards?.getLifetimeStatusBadgeDrawable(),
                    memberName = userInfo?.let {
                        userNameFormat(it)
                    }.getOrDefault(""),
                    memberSinceText = String.format(
                            contentResolver.getString(
                                    R.string.PROFILE_HUB_ENROLLED_SINCE_JOINING,
                                    enrollmentYear, enrollmentMonth
                            )
                    ),
                    memberNumber = userRewards?.rewardsNumber.getOrDefault(""),
                    memberNumberAda = "${
                        contentResolver.getString(R.string.STAY_FOLIO_TEXT_MEMBER_NUMBER)
                    } ${userRewards?.rewardsNumber.getOrDefault("")}"
            )
        }

        // Builds header from user info and appends to list.
        buildMemberRelationshipList(
            userInfo,
            userRewards,
            programPartner
        )
    }

    private suspend fun buildMemberRelationshipList(
        userInfo: UserInfoModel?,
        userRewards: UserRewardsModel?,
        programPartner: MyProgramPartners?
    ) {
        val userDesignationList = buildList {
            // Current elite level status
            buildEliteLevelStatusTileItem(userRewards)?.let { add(it) }

            // Marriott Bonvoy® Card Member
            programPartner?.let {
                buildCardMemberTileItem(it)?.let { add(it) }
            }

            // Partner relationship list
            if (isQRVFeatureEnabled) {
                addAll(buildQRVRelationshipTileItems())
            } else {
                addAll(buildPartnerRelationshipTileItemList(userInfo))
            }
        }
        updateState {
            copy(
                memberRelationships = userDesignationList.sortedBy { it.designationPriority.priority }
            )
        }
    }

    /**
     * Builds QRV-specific relationship tile items based on the user's relationship model.
     */
    private suspend fun buildQRVRelationshipTileItems(): List<ProfileHubMemberRelationshipTileItem> {
        val userRelationshipModel = getUserRelationshipModel(false)
        return userRelationshipModel?.groupCodes?.mapNotNull { groupCode ->
            val designationPriority = QrvUtils.getDesignationPriority(groupCode)
            val designationTitle = if (isQrvGroupCode(groupCode)) {
                userRelationshipModel.groupDescription
            } else {
                designationPriority.designationTitleRes()?.let {
                    contentResolver.getString(it)
                }
            }

            designationTitle?.let {
                ProfileHubMemberRelationshipTileItem(
                    relationshipImage = designationPriority.designationDrawableRes(),
                    relationshipText = it,
                    contentDescription = it,
                    designationPriority = designationPriority
                )
            }
        }.orEmpty()
    }

    /**
     * showVerifiedRateMenuItem : True if the "Verified Special Rates"
     * item should be displayed based on feature flag and if user has special rates and group code available
     */
    private suspend fun shouldShowVerifiedRateMenuItem(forceUpdate: Boolean) {
        if (isQRVFeatureEnabled) {
            val userRelationshipModel = getUserRelationshipModel(forceUpdate)
            updateState {
                copy(
                    showVerifiedRateMenuItem = userRelationshipModel?.rates?.isNotEmpty() == true
                )
            }
            if (forceUpdate) {
                updateMenuItems(false)
                buildMemberRelationshipList(
                    userInfo = userInfoLoadingState?.value(),
                    userRewards = userRewardLoadingState?.value(),
                    programPartner = userProgramPartnersLoadingState?.value(),
                )
            }
        }
    }

    private suspend fun getUserRelationshipModel(forceUpdate: Boolean): UserRelationshipInformationModel? {
        return userRelationshipRepository
            .getUserRelationships(isQRVCorporateEnabled)
            .run {
                if (forceUpdate) observeNoCache() else observeUserRelationships()
            }
            .filterTerminalValues()
            .first()
            .value()
    }

    private fun buildEliteLevelStatusTileItem(
            userRewards: UserRewardsModel?
    ): ProfileHubMemberRelationshipTileItem? {
        userRewards?.let { rewards ->
            val eliteLevelStatus = if (RewardLevelTypes.isLifeTimeAchieved(
                        rewards.eliteLifetimeCode
                )
            ) {
                rewards.eliteLifeTimeLevel.getOrDefault(
                        contentResolver.getString(R.string.PROFILE_HUB_LIFETIME_PROGRESS)
                )
            } else {
                contentResolver.getString(R.string.PROFILE_HUB_LIFETIME_PROGRESS)
            }

            val totalNights = rewards.totalLifeTimeNights ?: 0
            val contentDescription = eliteLevelStatus
                    .plus(" ")
                    .plus(
                            contentResolver.getQuantityString(
                                    R.plurals.PROFILE_HUB_TOTAL_NIGHTS,
                                    totalNights,
                                    totalNights
                            )
                    )
            return ProfileHubMemberRelationshipTileItem(
                relationshipImage = R.drawable.ic_lifetime_small_10,
                relationshipText = eliteLevelStatus,
                totalNights = contentResolver.getQuantityString(
                            R.plurals.PROFILE_HUB_TOTAL_NIGHTS,
                            totalNights,
                            totalNights
                    ),
                totalNightsVisibility = true,
                contentDescription = contentDescription,
                designationPriority = QrvUtils.DesignationPriority.LIFETIME_STATUS,
                actions = this@ProfileHubViewModel
            )
        }
        return null
    }

    private fun buildPartnerRelationshipTileItemList(
            userInfo: UserInfoModel?
    ): List<ProfileHubMemberRelationshipTileItem> {
        val partnershipList: MutableList<ProfileHubMemberRelationshipTileItem> = ArrayList()

        userInfo?.userRelationships?.forEach { userRelationshipModel ->
            when (userRelationshipModel.associationCode) {
                FRANCHISE_OWNER -> {
                    partnershipList.add(
                            ProfileHubMemberRelationshipTileItem(
                                    relationshipImage = R.drawable.ic_my_accounts_hotel_owner_10,
                                    relationshipText = contentResolver.getString(
                                            R.string.HOTEL_OWNER_TITLE
                                    ),
                                    contentDescription = contentResolver.getString(
                                            R.string.HOTEL_OWNER_TITLE
                                    ),
                                    designationPriority = QrvUtils.DesignationPriority.HOTEL_OWNER
                            )
                    )
                }

                RESIDENCES_CLUB_MEMBER -> {
                    partnershipList.add(
                            ProfileHubMemberRelationshipTileItem(
                                    relationshipImage = R.drawable.ic_my_accounts_residences_club_member_10,
                                    relationshipText = contentResolver.getString(
                                            R.string.RESIDENCES_CLUB_MEMBER_TITLE
                                    ),
                                    contentDescription = contentResolver.getString(
                                            R.string.RESIDENCES_CLUB_MEMBER_TITLE
                                    ),
                                    designationPriority = QrvUtils.DesignationPriority.RESIDENCE_CLUB_MEMBER
                            )
                    )
                }

                RESIDENCE_OWNER -> {
                    if (userRelationshipModel.status == RESIDENCE_STATUS_ACTIVE ||
                        userRelationshipModel.status == RESIDENCE_STATUS_PENDING
                    ) {
                        partnershipList.add(
                                ProfileHubMemberRelationshipTileItem(
                                        relationshipImage = R.drawable.ic_my_accounts_residence_owner_10,
                                        relationshipText = contentResolver.getString(
                                                R.string.RESIDENCE_OWNER_TITLE
                                        ),
                                        contentDescription = contentResolver.getString(
                                                R.string.RESIDENCE_OWNER_TITLE
                                        ),
                                        designationPriority = QrvUtils.DesignationPriority.RESIDENCE_OWNER
                                )
                        )
                    }

                }
            }
        }
        return partnershipList
    }

    private fun buildCardMemberTileItem(
            programPartner: MyProgramPartners
    ): ProfileHubMemberRelationshipTileItem? {
        if (programPartner.hasCoBrandPartners()) {
            return ProfileHubMemberRelationshipTileItem(
                    relationshipImage = R.drawable.ic_key_station_small_10,
                    relationshipText = contentResolver.getString(R.string.MEMBER_CARD_DESIGNATION),
                    contentDescription = contentResolver.getString(R.string.MEMBER_CARD_DESIGNATION),
                    designationPriority = QrvUtils.DesignationPriority.CARD_MEMBER
            )
        }
        return null
    }

    private fun buildProfileHubMenuList(
            isDebugMenuEnabled: Boolean,
            profileHubGradient: Int?
    ): List<GenericItem> {
        val profileMenuList = mutableListOf<GenericItem>()

        if (isDebugMenuEnabled && currentState.isLoadingData.not()) {
            profileMenuList.add(
                    0,
                    buildDebugMenuButton(profileHubGradient)
            )
        }

        profileMenuList.apply {
            add(buildPersonalInfoSection())
            add(buildWalletSection())
            add(buildPreferencesTile(currentState.showVerifiedRateMenuItem))
            if (currentState.showVerifiedRateMenuItem) {
                add(buildVerifiedRateTile())
            }
            add(buildSecurityTile())
            add(buildMemberSupportTile())
            if (LocaleUtils.isMainlandChinaLocale()) {
                add(buildCollectionPersonalInformationTile())
                add(buildSharedWithThirdPartiesTile())
            }
            add(buildPrivacyTile())
            add(buildSignOutTile())
        }

        return profileMenuList
    }

    private fun buildDebugMenuButton(profileHubGradient: Int?): GenericItem =
            ProfileHubDebugMenuItem(
                    buttonText = R.string.debug_app_name,
                    backgroundColor = profileHubGradient ?: R.color.base_10,
                    actions = this@ProfileHubViewModel
            )

    private fun buildPersonalInfoSection(): GenericItem =
            ProfileHubMenuTileItem(
                    categoryTitle = R.string.PROFILE_HUB_MY_PROFILE,
                    menuTitle = R.string.PERSONAL_INFORMATION_LABEL,
                    menuStartIcon = R.drawable.ic_person_10,
                    profileHubMenu = ProfileHubMenu.PERSONAL_INFO,
                    actions = this@ProfileHubViewModel
            )

    private fun buildWalletSection(): GenericItem =
        ProfileHubMenuTileItem(
            menuTitle = R.string.WALLET,
            menuStartIcon = R.drawable.ic_wallet,
            profileHubMenu = ProfileHubMenu.WALLET,
            actions = this@ProfileHubViewModel
        )

    private fun buildPreferencesTile(isDividerVisible: Boolean): GenericItem =
            ProfileHubMenuTileItem(
                    menuTitle = R.string.PROFILE_HUB_PREFERENCES,
                    menuStartIcon = R.drawable.ic_heart_10,
                    isDividerVisible = isDividerVisible,
                    profileHubMenu = ProfileHubMenu.PREFERENCES,
                    actions = this@ProfileHubViewModel
            )

    private fun buildVerifiedRateTile(): GenericItem =
        ProfileHubMenuTileItem(
            menuTitle = R.string.PROFILE_HUB_VERIFIED_SPECIAL_RATES,
            menuStartIcon = R.drawable.ic_verified_special_rates_10,
            isDividerVisible = false,
            profileHubMenu = ProfileHubMenu.VERIFIED_SPECIAL_RATES,
            actions = this@ProfileHubViewModel
        )

    private fun buildSecurityTile(): GenericItem =
            ProfileHubMenuTileItem(
                    categoryTitle = R.string.PROFILE_HUB_SETTINGS,
                    topMargin = R.dimen.space_xlarge,
                    menuTitle = R.string.SECURITY_LABEL,
                    profileHubMenu = ProfileHubMenu.SECURITY,
                    actions = this@ProfileHubViewModel
            )

    private fun buildMemberSupportTile(): GenericItem =
            ProfileHubMenuTileItem(
                    menuTitle = R.string.REWARDS_MEMBER_SUPPORT,
                    profileHubMenu = ProfileHubMenu.MEMBER_SUPPORT,
                    actions = this@ProfileHubViewModel
            )

    private fun buildCollectionPersonalInformationTile(): GenericItem =
            ProfileHubMenuTileItem(
                    menuTitle = R.string.SETTINGS_PAGE_COLLECTION_PERSONAL_INFORMATION_TITLE,
                    profileHubMenu = ProfileHubMenu.COLLECTION_PERSONAL_INFORMATION,
                    actions = this@ProfileHubViewModel
            )

    private fun buildSharedWithThirdPartiesTile(): GenericItem =
            ProfileHubMenuTileItem(
                    menuTitle = R.string.SETTINGS_PAGE_INFORMATION_SHARED_WITH_THIRD_PARTIES_TITLE,
                    profileHubMenu = ProfileHubMenu.INFORMATION_SHARED_WITH_THIRD_PARTIES,
                    actions = this@ProfileHubViewModel
            )

    private fun buildPrivacyTile(): GenericItem =
            ProfileHubMenuTileItem(
                    menuTitle = R.string.PROFILE_HUB_PRIVACY_AND_ACCOUNT_MGMT,
                    profileHubMenu = ProfileHubMenu.PRIVACY_AND_ACCOUNT_MANAGEMENT,
                    actions = this@ProfileHubViewModel
            )

    private fun buildSignOutTile(): GenericItem =
            ProfileHubMenuTileItem(
                    menuTitle = R.string.MENU_OPTION_SIGN_OUT,
                    isDividerVisible = false,
                    profileHubMenu = ProfileHubMenu.SIGN_OUT,
                    actions = this@ProfileHubViewModel
            )

    private fun navigateToCollectionPersonalInformationPage() {
        collectionPersonalInformationForChinaUrl?.let {
            sendEvent(ProfileHubEvent.NavigateToWebPage(it))
        }
    }

    private fun navigateToInformationSharedPage() {
        informationSharedWithThirdPartiesForChinaUrl?.let {
            sendEvent(ProfileHubEvent.NavigateToWebPage(it))
        }
    }

    /**
     * Navigate to message dialog
     */
    fun navigateToMessageDialogPage() {
        sendEvent(
                ProfileHubEvent.NavigateToMessageDialogFragment(
                        titleRes = R.string.CN_ICP_DISCLAIMER_TITLE_TEXT,
                        bodyRes = R.string.CN_ICP_DISCLAIMER_BODY_TEXT,
                        buttonRes = R.string.MOBILE_KEY_HELP_FAQ_TITLE,
                        button2Res = R.string.PROFILE_HUB_DIALOG_TEXT_VIEW_ICP,
                        isTitleCenterAligned = true
                )
        )
    }

    /**
     * Navigate to icp inquiry web page
     */
    fun sentNavigateToICPInquiryWebPageEvent() {
        sendEvent(ProfileHubEvent.NavigateToWebPage(icpInquiryWebPageUrl ?: ""))
    }

    /**
     * Handle the message by Button Resource ID
     */
    fun handleMessage(buttonRes: Int) {
        when (buttonRes) {
            R.string.MOBILE_KEY_HELP_FAQ_TITLE -> sendEvent(
                    ProfileHubEvent.NavigateToWebPage(visitHelpCenterUrl ?: "")
            )

            R.string.PROFILE_HUB_DIALOG_TEXT_VIEW_ICP -> sendEvent(
                    ProfileHubEvent.NavigateToWebPage(icpInquiryWebPageUrl ?: "")
            )

            else -> {
                //Should never happen
                TLogger.w(TAG, "unhandled button: ${contentResolver.getString(buttonRes)}")
            }
        }
    }
}
