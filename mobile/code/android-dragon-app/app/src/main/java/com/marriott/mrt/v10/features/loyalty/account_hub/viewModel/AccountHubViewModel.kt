package com.marriott.mrt.v10.features.loyalty.account_hub.viewModel

import android.content.SharedPreferences
import android.icu.util.Calendar
import androidx.annotation.StringRes
import androidx.core.content.edit
import androidx.lifecycle.viewModelScope
import com.marriott.components.generic_adapter.GenericItem
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.extensions.contains
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.extensions.nullIfEmpty
import com.marriott.mrt.core.logging.TLogger
import com.marriott.mrt.core.network.services.config.response.ContentResponse
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.core.vm.MarriottBaseViewModel
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.AccountHub
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.PROPERTY_TIMER_USER_INFO
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.PROPERTY_TIMER_USER_REWARDS
import com.marriott.mrt.v10.core.crash_reporting.addTransactionTimerProperty
import com.marriott.mrt.v10.core.deep_links.DeepLinkConstants.Screen.EARNING_SUMMARY
import com.marriott.mrt.v10.core.deep_links.DeepLinkConstants.Screen.EARN_PAGE
import com.marriott.mrt.v10.core.deep_links.DeepLinkConstants.Screen.REDEEM_PAGE
import com.marriott.mrt.v10.core.deep_links.DeepLinkUtils
import com.marriott.mrt.v10.core.freedompay.QRPoolRepository
import com.marriott.mrt.v10.core.persistence.SharedPreferenceConstants
import com.marriott.mrt.v10.core.persistence.models.ambassador.AmbassadorConciergeAgentModel
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModel
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModelKeys
import com.marriott.mrt.v10.core.persistence.models.config.getFullMobileNativeAppLink
import com.marriott.mrt.v10.core.persistence.models.config.getGenericMobileNativeAppPhoneNumbers
import com.marriott.mrt.v10.core.persistence.models.dem.DEMContent
import com.marriott.mrt.v10.core.persistence.models.dem.DEMModel
import com.marriott.mrt.v10.core.persistence.models.dem.getContentListOrNull
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.persistence.models.user.AccountActivityDetails
import com.marriott.mrt.v10.core.persistence.models.user.FRANCHISE_OWNER
import com.marriott.mrt.v10.core.persistence.models.user.PromotionsModel
import com.marriott.mrt.v10.core.persistence.models.user.RESIDENCES_CLUB_MEMBER
import com.marriott.mrt.v10.core.persistence.models.user.RESIDENCE_OWNER
import com.marriott.mrt.v10.core.persistence.models.user.RESIDENCE_STATUS_ACTIVE
import com.marriott.mrt.v10.core.persistence.models.user.RESIDENCE_STATUS_PENDING
import com.marriott.mrt.v10.core.persistence.models.user.UserAccountActivityModel
import com.marriott.mrt.v10.core.persistence.models.user.UserInfoModel
import com.marriott.mrt.v10.core.persistence.models.user.UserPromotionsModel
import com.marriott.mrt.v10.core.persistence.models.user.UserRewardsModel
import com.marriott.mrt.v10.core.persistence.models.user.UserWishlist
import com.marriott.mrt.v10.core.persistence.models.user.daysSinceJoining
import com.marriott.mrt.v10.core.persistence.models.user.getNewPromotions
import com.marriott.mrt.v10.core.persistence.models.user.isPastPromotions
import com.marriott.mrt.v10.core.persistence.models.user.isRegisteredInProgressPromotion
import com.marriott.mrt.v10.core.persistence.models.user.isRegisteredNotInProgressPromotion
import com.marriott.mrt.v10.core.repositories.ambassador.AmbassadorPreferencesRepository
import com.marriott.mrt.v10.core.repositories.ambassador.observedAmbassadorService
import com.marriott.mrt.v10.core.repositories.benefits.AccountHubBenefitsRepository
import com.marriott.mrt.v10.core.repositories.bright_cove.BCRepository
import com.marriott.mrt.v10.core.repositories.bright_cove.observeVideoModel
import com.marriott.mrt.v10.core.repositories.config.ConfigRepository
import com.marriott.mrt.v10.core.repositories.dem.DEMContentRepository
import com.marriott.mrt.v10.core.repositories.dem.DEMParameter
import com.marriott.mrt.v10.core.repositories.dem.TargetMbox
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.repositories.feature_highlights.FeatureHighlightsRepository
import com.marriott.mrt.v10.core.repositories.loyalty_qrv.UserRelationshipRepository
import com.marriott.mrt.v10.core.repositories.loyalty_qrv.observeUserRelationships
import com.marriott.mrt.v10.core.repositories.observeNoCache
import com.marriott.mrt.v10.core.repositories.properties.PropertyRepository
import com.marriott.mrt.v10.core.repositories.properties.observeProperties
import com.marriott.mrt.v10.core.repositories.properties.observeProperty
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.repositories.user.observeCommunicationPreferences
import com.marriott.mrt.v10.core.repositories.user.observeUser
import com.marriott.mrt.v10.core.repositories.wishlist.WishlistRepository
import com.marriott.mrt.v10.core.repositories.wishlist.observeUserWishlist
import com.marriott.mrt.v10.core.util.DateUtils.getDaysFromNowToFuture
import com.marriott.mrt.v10.core.util.DateUtils.getTodayCalendar
import com.marriott.mrt.v10.core.util.DateUtils.hasElapsedNDaysToToday
import com.marriott.mrt.v10.core.util.LocaleUtils
import com.marriott.mrt.v10.core.util.MbopUtils
import com.marriott.mrt.v10.core.util.RewardLevelTypes
import com.marriott.mrt.v10.core.util.RewardLevelTypes.getCoBrandLoyaltyOfferColor
import com.marriott.mrt.v10.core.util.RewardLevelTypes.getMaximumLNights
import com.marriott.mrt.v10.core.util.RewardLevelTypes.getMemberIconBackgroundDrawable
import com.marriott.mrt.v10.core.util.RewardLevelTypes.getPromotionsProgressDrawable
import com.marriott.mrt.v10.core.util.RewardLevelTypes.getRewardLevelDescription
import com.marriott.mrt.v10.core.util.RewardLevelTypes.getRewardsLevel
import com.marriott.mrt.v10.core.util.RewardLevelTypes.getTotalQualifiedSpendAmount
import com.marriott.mrt.v10.core.util.RewardLevelTypes.isLifeTimeAchieved
import com.marriott.mrt.v10.core.util.RewardLevelTypes.isUserLevelDowngraded
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.core.util.filterSignedIn
import com.marriott.mrt.v10.core.util.filterSuccessfulValues
import com.marriott.mrt.v10.core.util.filterTerminalValues
import com.marriott.mrt.v10.features.common.feature_highlights.view_model.adapter_model.AppSource
import com.marriott.mrt.v10.features.discovery.utils.DiscoverConstants
import com.marriott.mrt.v10.features.loyalty.account_hub.adapter_model.AmbassadorConciergeAgentSupportHubItem
import com.marriott.mrt.v10.features.loyalty.account_hub.adapter_model.MyAccountAmbassadorSupportHubItem
import com.marriott.mrt.v10.features.loyalty.account_hub.benefits.toAccountHubBenefitsTileItem
import com.marriott.mrt.v10.features.loyalty.account_hub.common.AccountHubUtils.userNameFormat
import com.marriott.mrt.v10.features.loyalty.account_hub.common.EliteSupportPhoneDetails
import com.marriott.mrt.v10.features.loyalty.account_hub.common.QrvUtils
import com.marriott.mrt.v10.features.loyalty.account_hub.common.QrvUtils.isQrvGroupCode
import com.marriott.mrt.v10.features.loyalty.account_hub.common.StretchMessageUtils
import com.marriott.mrt.v10.features.loyalty.account_hub.common.StretchMessageUtils.getStretchMessagingType
import com.marriott.mrt.v10.features.loyalty.account_hub.earn_redeem_pages.model.EarnRedeemType
import com.marriott.mrt.v10.features.loyalty.account_hub.earn_summary.utils.EarnSummaryUtils.getEarnSummaryInfo
import com.marriott.mrt.v10.features.loyalty.account_hub.view.PointsLinkCardItemType
import com.marriott.mrt.v10.features.loyalty.account_hub.viewModel.adapter_model.AccountHubEarningsTileItem
import com.marriott.mrt.v10.features.loyalty.account_hub.viewModel.adapter_model.AccountHubHeaderArcTileItem
import com.marriott.mrt.v10.features.loyalty.account_hub.viewModel.adapter_model.AccountHubWishlist
import com.marriott.mrt.v10.features.loyalty.account_hub.viewModel.adapter_model.WishlistHotelItem
import com.marriott.mrt.v10.features.loyalty.account_hub.wallet.mapToWalletRewardsItem
import com.marriott.mrt.v10.features.loyalty.account_hub.wallet.mapToWalletRewardsItemFlow
import com.marriott.mrt.v10.features.loyalty.account_hub.wallet.usecase.MyGiftCardsCountUseCase
import com.marriott.mrt.v10.features.loyalty.account_hub.wallet.usecase.MyRewardsCountUseCase
import com.marriott.mrt.v10.features.loyalty.account_hub.welcome_to_the_program.view.WelcomeToTheProgramTileItem
import com.marriott.mrt.v10.features.loyalty.actionable_sharing.view_model.ActionableShareAnalytics
import com.marriott.mrt.v10.features.loyalty.sub_features.my_accounts.MyAccountAnalytics
import com.marriott.mrt.v10.features.loyalty.sub_features.my_accounts.PointsExpirationTipsAnalytics
import com.marriott.mrt.v10.features.loyalty.sub_features.my_accounts.common.MemberPointUtils
import com.marriott.mrt.v10.features.loyalty.sub_features.promotions.common.PromotionUtils
import com.marriott.mrt.v10.features.loyalty.sub_features.promotions.common.PromotionUtils.parseDate
import com.marriott.mrt.v10.features.loyalty.sub_features.promotions.view.adapter_model.RegisteredPromotionInProgressItem
import com.marriott.mrt.v10.features.loyalty.sub_features.promotions.view.adapter_model.RegisteredPromotionNotInProgressItem
import com.marriott.mrt.v10.model.property.PropertyInfoModel
import com.marriott.mrt.v10.ui.common.brands.BrandInfo
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.BaseDEMTileItem
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.PromotionTileItem
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.base.CarouselBaseTileListItem
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.cobrand.CoBrandLoyaltyOfferItemsUseCase
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.cobrand.toCoBrandLoyaltyOfferItem
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.toStandardCardItems
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject
import javax.inject.Named

@HiltViewModel
class AccountHubViewModel @Inject constructor(
    private val userRepository: UserRepository,
    private val userRelationshipRepository: UserRelationshipRepository,
    private val featureFlagRepository: FeatureFlagRepository,
    private val authManager: AuthManager,
    private val contentResolver: MRTContentResolver,
    private val mrtDateResolver: MRTDateResolver,
    private val configRepository: ConfigRepository,
    private val qrPoolRepository: QRPoolRepository,
    private val ambassadorPreferencesRepository: AmbassadorPreferencesRepository,
    private val featureHighlightsRepository: FeatureHighlightsRepository,
    private val demContentRepository: DEMContentRepository,
    private val accountHubBenefitsRepository: AccountHubBenefitsRepository,
    private val propertyRepository: PropertyRepository,
    @Named(SharedPreferenceConstants.LoyaltyPrefs.NAME) private val sharedPrefs: SharedPreferences,
    private val pointsExpirationTipsAnalytics: PointsExpirationTipsAnalytics,
    private val mbopUtils: MbopUtils,
    private val bcRepository: BCRepository,
    private val memberPointUtils: MemberPointUtils,
    private val analytics: MyAccountAnalytics,
    private val actionableShareAnalytics: ActionableShareAnalytics,
    private val myRewardsCountUseCase: MyRewardsCountUseCase,
    private val myGiftCardsCountUseCase: MyGiftCardsCountUseCase,
    private val coBrandLoyaltyOfferItemsUseCase: CoBrandLoyaltyOfferItemsUseCase,
    private val wishlistRepository: WishlistRepository,
    private val brandInfo: BrandInfo,
) : MarriottBaseViewModel<AccountHubState, AccountHubEvent>(analytics) {

    companion object {
        val TAG = AccountHubViewModel::class.simpleName
        const val MEMBER_ACCOUNT_AGE = 100
        const val EARNING_MAX_DAYS = 6
        const val REWARDS_QUICK_ACCESS_EXPIRATION_LIMIT = 60
        private const val POINT_EXPIRED_DATE_IN_NINETY_DAYS = 90
        private const val POINT_EXPIRED_DATE_IN_THIRTY_DAYS = 30
        private const val ONE_DAY_MILLS = 24 * 60 * 60 * 1000L
        private const val WISHLIST_COUNT_LIMIT = 5
    }

    private var isSourceFromDeepLink = false

    private var shouldShowContextMenu: Boolean =
        FeatureFlagEntry.CONTEXT_MENU_GLOBAL.defaultValueAsBoolean
    private var isBypassInterruptEnabled: Boolean =
        FeatureFlagEntry.MRT_BYPASS_INTERRUPT_DEEPLINK_FEATURE.defaultValueAsBoolean
    private var isAmbassadorConciergeEnabled: Boolean =
        FeatureFlagEntry.MRT_AMBASSADOR_CONCIERGE_FEATURE.defaultValueAsBoolean
    private var isLoyaltyEarningsSummaryEnabled: Boolean =
        FeatureFlagEntry.MRT_LOYALTY_EARNINGS_SUMMARY.defaultValueAsBoolean
    private var isEarnPageEnabled: Boolean =
        FeatureFlagEntry.MRT_LOYALTY_EARN_PAGE.defaultValueAsBoolean
    private var isRedeemPageEnabled: Boolean =
        FeatureFlagEntry.MRT_LOYALTY_REDEEM_PAGE.defaultValueAsBoolean
    private var isQRVEnabled: Boolean =
        FeatureFlagEntry.MRT_LOYALTY_QUALIFIED_RATE_VALIDATION.defaultValueAsBoolean
    private var isQRVCorporateEnabled: Boolean =
        FeatureFlagEntry.MRT_LOYALTY_CORPORATE_QUALIFIED_RATE_VALIDATION.defaultValueAsBoolean

    private var configModel: ConfigModel? = null
    private var userInfo: UserInfoModel? = null
    private var userRewards: UserRewardsModel? = null
    private var userPromotion: UserPromotionsModel? = null

    private var accountHubDataWrapper = AccountHubDataWrapper()

    private var accountActivityModel: UserAccountActivityModel? = null
    private var isCoBrandCardAvailable: Boolean = false
    private val designationDataWrapper: DesignationDataWrapper = DesignationDataWrapper()

    private val userRewardsModelState by lazy {
        userRepository.rewards.observeUser().addTransactionTimerProperty(
            AccountHub.TRANSACTION, PROPERTY_TIMER_USER_REWARDS
        ).filter { authManager.customerIdOrEmpty.isNotEmpty() }

    }

    private val userInfoModelState by lazy {
        userRepository.userInfo.observeUser().addTransactionTimerProperty(
            AccountHub.TRANSACTION, PROPERTY_TIMER_USER_INFO
        ).filter { authManager.customerIdOrEmpty.isNotEmpty() }
    }

    private val programPartnerPreferences by lazy {
        userRepository.programPartners.observeCommunicationPreferences()
            .filter { authManager.customerIdOrEmpty.isNotEmpty() }
    }

    private val promotionModelState by lazy {
        userRepository.promotions.observeUser().addTransactionTimerProperty(
            AccountHub.TRANSACTION, AccountHub.PROPERTY_TIMER_PROMOTION_CONTENT
        ).filter { authManager.customerIdOrEmpty.isNotEmpty() }
    }

    private val accountActivityModelState by lazy {
        userRepository.accountActivity.observeUser().filterSuccessfulValues()
    }

    private val wishlistFlow by lazy {
        wishlistRepository.userWishlist.observeUserWishlist().filterTerminalValues()
            .filterSignedIn(authManager)
    }

    init {
        observeUseCases()
    }

    /**
     * Invokes all necessary remote data sources to inflate the calling Fragment.
     *
     * This should only be called during the calling Fragment's onViewCreated() state.
     */
    fun fetchInitialData() {
        startEmbraceTracking()

        viewModelScope.launch {
            loadFeatureFlags()
            loadConfigModel()
            fetchUserAccountActivityState()
            loadUserInfo()
        }

        getSupportPhoneNumber { phoneNumber ->
            updateState { copy(customerSupportPhoneNo = phoneNumber) }
        }

        loadWishList()
    }

    override fun buildInitialState() = AccountHubState()

    fun onAccountActivityClicked() {
        analytics.trackAccountActivityClick()
        sendEvent(AccountHubEvent.NavigateToAccountActivity)
    }

    fun onEliteStatusClick() {
        analytics.trackYourLevelClick()
        sendEvent(
            AccountHubEvent.NavigateToBenefits(
                userRewards?.currentLevelType
                    ?: RewardLevelTypes.LevelType.BASIC_MRD_MEMBER
            )
        )
    }

    fun onNightThisYearClick() {
        analytics.trackNightsThisYearClick()
        sendEvent(AccountHubEvent.NavigateToNightsDetail)
    }

    fun updateRewardsMeterAnimatedInSharedPrefs(hasAnimated: Boolean) {
        sharedPrefs.edit {
            putBoolean(
                SharedPreferenceConstants.LoyaltyPrefs.Keys.ANIMATE_REWARDS_MEMBER_CARD, hasAnimated
            )
        }
        updateState {
            copy(
                headerArcTile = this.headerArcTile?.copy(
                    myAccountMemberRewardsMeterData = this.headerArcTile.myAccountMemberRewardsMeterData.copy(
                        hasAnimated = hasAnimated
                    )
                )
            )
        }
    }

    fun onInformationClick() {
        sendEvent(AccountHubEvent.NavigateToAnnualQualifyingSpendInfo)
    }

    fun makeConciergeAgentSupportRequest(
        isAmbassadorSupport: Boolean, emailOrNumber: String
    ) {
        sendEvent(AccountHubEvent.MakeSupportRequest(emailOrNumber))
        analytics.trackAmbassadorSupport(
            isAmbassadorSupport, emailOrNumber.run { contains("@".toRegex()) })
    }

    fun makeSupportRequest(emailOrNumber: String) {
        sendEvent(AccountHubEvent.MakeSupportRequest(emailOrNumber))
    }

    fun onRegisteredPromotionButtonDetailCLicked(promotionId: String) {
        sendEvent(AccountHubEvent.NavigateToRegisteredPromotion(promotionId, false))
    }

    fun onBookStayClicked() {
        sendEvent(AccountHubEvent.NavigateToBookAStay)
    }

    fun onPromotionNotInProgressButtonDetailCLicked(promotionId: String) {
        sendEvent(AccountHubEvent.NavigateToRegisteredPromotionNotInProgress(promotionId))
    }

    fun onNewPromotionDetailsButtonClicked(promotionId: String) {
        sendEvent(AccountHubEvent.NavigateToNewPromotion(promotionId))
    }

    fun onRegisterButtonClicked(promotionId: String) {
        sendEvent(AccountHubEvent.NavigateToRegisteredPromotion(promotionId, true))
    }

    private fun saveMyAwards() {
        updateState {
            currentState.copy(
                accountHubWalletItem = accountHubWalletItem.copy(
                    rewardsItem = accountHubWalletItem.rewardsItem?.copy(
                        status = myRewardsCountUseCase.saveMyAwards(
                            currentStatus = currentState.accountHubWalletItem.rewardsItem?.status,
                        ),
                    )
                )
            )
        }
    }

    private fun getSupportPhoneNumber(callback: (String) -> Unit) {
        viewModelScope.launch {
            configRepository.config().first().let {
                val phoneNumber = if (LocaleUtils.isCNLocale()) {
                    it.getGenericMobileNativeAppPhoneNumbers(
                        key = ConfigModelKeys.REWARDS_LOGIN_HELP_CN,
                        contentResolver = contentResolver
                    )
                } else {
                    val currentLocale = ConfigModelKeys.CURRENT_LOCALE + Locale.getDefault().country
                    it.getGenericMobileNativeAppPhoneNumbers(
                        key = currentLocale, contentResolver = contentResolver
                    )
                }
                callback.invoke(phoneNumber)
            }
        }
    }

    fun onPointsCarouselItemClicked(type: PointsLinkCardItemType) {
        sendEvent(
            AccountHubEvent.PointsCentralCardClicked(
                url = when (type) {
                    PointsLinkCardItemType.REDEEM -> {
                        analytics.trackWalletRedeemPointsClick()
                        DiscoverConstants.DEEPLINK_LOYALTY_REDEEM
                    }

                    PointsLinkCardItemType.EARN -> {
                        analytics.trackWalletEarnPointsClick()
                        DiscoverConstants.DEEPLINK_LOYALTY_EARN
                    }

                    PointsLinkCardItemType.BUY -> {
                        analytics.trackWalletBuyPointsClick()
                        getFullMobileNativeAppLink(ContentResponse.KEY_LINK_POINTS_PROGRAM_BUY_POINTS_WALLET)
                    }

                    PointsLinkCardItemType.GIFT -> {
                        analytics.trackWalletBuyAndGiftPointsClick()
                        getFullMobileNativeAppLink(ContentResponse.KEY_LINK_POINTS_PROGRAM_GIFT_POINTS_WALLET)
                    }
                } ?: return
            )
        )
    }

    private fun getFullMobileNativeAppLink(key: String): String? {
        return configModel?.getFullMobileNativeAppLink(key, contentResolver)
    }

    fun onPointsExpiredDateClicked() {
        val date = userRewards?.lastQualifyingActivityDate
        val lastQualifyingActivityDate = if (date.isNullOrEmpty()) {
            ""
        } else {
            formatDate(date, R.string.POINT_EXPIRATION_TIPS_BODY)
        }
        val pointExpireTipsConsent2 = if (lastQualifyingActivityDate.isEmpty()) {
            ""
        } else {
            contentResolver.getString(R.string.POINT_EXPIRE_TIPS_CONSENT2)
        }
        sendEvent(
            AccountHubEvent.PointsExpirationTipsDialog(
                titleRes = R.string.POINT_EXPIRE_TIPS_TITLE,
                lastQualifyingDate = lastQualifyingActivityDate,
                pointsExpireTip = formatDate(
                    userRewards?.expiredDate, R.string.POINT_EXPIRE_TIPS_CONSENT1
                ), qualifyingActivityTip = pointExpireTipsConsent2,
                termsAndConditionsButtonRes = R.string.LOYALTY_PROGRAM_TERMS_CONDITIONS,
                missingStayButtonRes = R.string.MISSING_STAY_REQUEST_FORM
            )
        )

        pointsExpirationTipsAnalytics.trackPointsExpirationTipsAction()
    }

    fun onSaveNewPoints() {
        val customerId = userInfo?.customerId ?: authManager.customerIdOrEmpty

        // Retrieve previousPoints from SharedPreferences for the specific user
        val previousPointsKey =
            SharedPreferenceConstants.CelebrationConfettiPrefs.Keys.getMyAccountPreviousPoints(
                customerId
            )
        val previousPoints = sharedPrefs.getInt(previousPointsKey, Integer.MAX_VALUE)
        val currentPoints = userRewards?.availablePoints.getOrDefault()

        // Save the users' current points regardless if points has decreased or increased
        if (previousPoints != currentPoints) {
            sharedPrefs.edit { putInt(previousPointsKey, currentPoints) }
        }
    }

    fun onPromotionsViewAllClicked() {
        analytics.trackPromotionAndOffersViewAllClick()
        sendEvent(AccountHubEvent.NavigateToPromotionLanding)
    }

    fun onShowLevelLabels() {
        analytics.onShowLevelLabels()
    }

    fun onShowMemberTierMessage() {
        analytics.onShowMemberTierMessage()
    }

    fun onMyRewardsClicked() {
        analytics.trackWalletAwardsClick()
        saveMyAwards()
        sendEvent(
            AccountHubEvent.NavigateToRewardsHub
        )
    }

    fun onGiftCardsClicked() {
        viewModelScope.launch {
            myGiftCardsCountUseCase.markGiftCardsAsSeen()
        }

        sendEvent(AccountHubEvent.OnGiftCardsClick)
    }

    fun onQuickAccessCustomerSupportClicked() {
        analytics.onQuickAccessCustomerSupportClicked()
        getSupportPhoneNumber {
            sendEvent(
                AccountHubEvent.NavigateToDialerEvent(it)
            )
        }
    }

    /**
     * Method send event to share property card to different share channels
     * @param headlineText Message for header
     * @param destinationUrl URL uri for deeplink
     */
    fun shareCard(headlineText: String?, destinationUrl: String?) {
        sendEvent(
            AccountHubEvent.NavigateToShare(
                "$headlineText\n$destinationUrl", analyticsPageName = analytics.pageName()
            )
        )
    }

    /**
     * Called when user click retry option in snack bar,
     * when a particular network call is failed.
     */
    fun onApiRetry(accountHubApiError: AccountHubApiError) {
        viewModelScope.launch {
            if (accountHubApiError == AccountHubApiError.USER_INFO) {
                loadUserInfo()
            }
        }
    }

    fun onPopupMenuItemClickAnalytics(linkDescription: String) {
        actionableShareAnalytics.trackActionPopupMenu(
            pageName = analytics.pageName(), linkDescription = linkDescription
        )
    }

    fun navigateToProfileHubScreen() {
        analytics.trackMemberHeaderClick()
        sendEvent(AccountHubEvent.NavigateToProfileHub)
    }

    fun navigateToMemberCardScreen() {
        analytics.trackMemberCardClick()
        sendEvent(AccountHubEvent.NavigateToMyMemberCard)
    }

    fun handleMessage(buttonRes: Int, buttonPressed: Boolean?) = viewModelScope.launch {
        if (buttonPressed == null || buttonPressed == false) return@launch
        val configModel = configRepository.config().first()
        when (buttonRes) {
            R.string.LOYALTY_PROGRAM_TERMS_CONDITIONS -> {
                val url = configModel.getFullMobileNativeAppLink(
                    key = ConfigModelKeys.KEY_LOYALTY_PROGRAM_TERMS_CONDITIONS_URL,
                    contentResolver = contentResolver
                )
                processUrl(url)
            }

            R.string.MISSING_STAY_REQUEST_FORM -> processUrl(
                configModel.getFullMobileNativeAppLink(
                    key = ConfigModelKeys.KEY_MISSING_PAST_STAY_URL,
                    contentResolver = contentResolver
                )
            )
        }
    }

    /**
     * Called by fragment to set the status bar color
     */
    fun setStatusBarColor() {
        viewModelScope.launch {
            val rewardsModel = userRewardsModelState.first().value()
            rewardsModel?.let {
                checkForStatusBarColors(it.currentLevelType)
            }
        }
    }

    /**
     * Called when trying to refresh the user's account info
     */
    fun refreshAccountHubDetails() {
        updateState { copy(isRefreshing = true) }
        userRepository.userInfo.forceUpdate()
        userRepository.rewards.forceUpdate()
        userRepository.promotions.forceUpdate()
        userRepository.programPartners.forceUpdate()
        userRepository.accountActivity.forceUpdate()
        viewModelScope.launch {
            updateDesignation(true)
        }
        viewModelScope.launch {
            myGiftCardsCountUseCase.forceUpdate()
        }
    }

    /**
     * Fetch welcome to marriott program DME content
     */
    suspend fun loadVideoForPromotion() {
        if (featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MRT_WELCOME_VIDEO_ACCOUNT)) {
            userRewardsModelState.collectLatest { rewardsState ->
                if (rewardsState.isSuccess) {
                    if (shouldShowVideo(rewardsState.value())) {
                        val welcomeVideoMbox = DEMParameter.Builder().setMbox(
                            TargetMbox.MyAccount.MY_ACCOUNT_WELCOME_TO_THE_PROGRAM
                        ).addLastPointAccountActivity(
                            activity = accountActivityModel
                        ).build()
                        val videoItem = demContentRepository.fetchDynamicContent(
                            welcomeVideoMbox
                        ).filterTerminalValues().first().value()?.firstOrNull()

                        videoItem?.let { item ->
                            val videoContents = item.demContentList.filter { demContent ->
                                demContent.videoUrl.isNotEmpty() && demContent.videoId.isNotEmpty()
                            }
                            buildPromotionVideos(videoContents)
                        }
                    }
                }
            }
        }
    }

    fun resetAnimationFlag() {
        updateRewardsMeterAnimatedInSharedPrefs(false)
    }

    /**
     * Function to extract params from the deeplink URL.
     *
     * Note: ONLY deep links that require special logic before navigation should be handled here.
     * For example, earn key must check its feature flag and validate the SMK token prior
     * to navigating. All other deep links can and should be handled by defining a <deepLink> tag
     * in the loyalty_account_hub_10 navigation graph and allowing the navigation framework to handle the deep link
     * automatically.
     *
     * In future any deeplink operation related to AccountHub should be handle here
     *
     * @param fid contained the fid from Deeplink
     */
    fun handleDeeplink(fid: String?) = viewModelScope.launch {
        when {
            fid.equals(
                EARNING_SUMMARY, ignoreCase = true
            ) && featureFlagRepository.isFlagEnabled(
                FeatureFlagEntry.MRT_LOYALTY_EARNINGS_SUMMARY
            ) -> {
                isSourceFromDeepLink = true
            }

            fid.equals(EARN_PAGE) || fid.equals(REDEEM_PAGE) -> {
                handleEarnRedeemDeeplink(fid)
            }

            else -> {
                TLogger.d("AccountHub", "No-Operation")
            }
        }
    }

    fun setDarkModeEnabled(isEnable: Boolean) {
        updateState {
            copy(
                isDarkModeEnabled = isEnable
            )
        }
    }

    fun onWishlistViewAllClick() {
        analytics.trackViewWishlistClick()
        sendEvent(AccountHubEvent.NavigateToWishList)
    }

    fun onWishlistItemClick(propertyCode: String, index: Int) {
        analytics.trackViewWishlistItemClick(index)
        sendEvent(AccountHubEvent.NavigateToHotelDetail(propertyCode))
    }

    fun onStartToViewClick() {
        analytics.trackStartBrowseClick()
        sendEvent(AccountHubEvent.NavigateToSearchFlow)
    }

    /**
     * Start the Embrace transaction with user info
     */
    private fun startEmbraceTracking() {
        CrashReporter.startTransaction(
            tag = AccountHub.TRANSACTION, shouldRestart = false
        )
        CrashReporter.startTransactionTimerProperty(
            transactionTag = AccountHub.TRANSACTION,
            timePropertyKey = CrashReporter.CrashReporterConstants.TIMER_SCREEN_LOAD
        )
    }

    private suspend fun loadUserInfo() {
        /**
         * We are trying to see if any of the two flows
         * userInfo and userRewards
         * all of these or either of these returned errors
         * UserRewards and UserInfo are heart of AccountHub screen, we will not be able to show any data without these APIS becoming success
         * Hence if both UserInfo and UserRewards fail we are showing the error message along with the loading state
         * but if any one of the APIs returns success then we will show the data on the screen
         */
        combine(
            userInfoModelState, userRewardsModelState, promotionModelState
        ) { userInfoModel, rewardsModel, promotionsModel ->
            Triple(userInfoModel, rewardsModel, promotionsModel)
        }.collect { accountHubData ->
            val userInfoLoadingState = accountHubData.first
            val rewardsLoadingState = accountHubData.second
            val promotionsLoadingState = accountHubData.third
            val isUserInfoError = userInfoLoadingState.isError
            val isSameUser =
                userInfoLoadingState.value()?.customerId == rewardsLoadingState.value()?.altCustomerId

            if (currentState.isRefreshing.not()) {
                showNewFeatureOnboardingIfEligible()
            }
            when {
                rewardsLoadingState.isSuccess || userInfoLoadingState.isSuccess -> {
                    updateState { copy(isRefreshing = false) }
                    if (isSameUser) {
                        endAccountHubLoadTransactionTimer()
                        CrashReporter.endTransaction(tag = AccountHub.TRANSACTION)
                        if (userRewards != rewardsLoadingState.value() || userInfo != userInfoLoadingState.value()) {
                            userRewards = rewardsLoadingState.value()
                            userInfo = userInfoLoadingState.value()
                            handleRewardsSuccess(userInfo, userRewards, isUserInfoError)
                            // Fetch all the dynamic Content
                            updateAccountHubDataWrapper(
                                userInfoLoadingState, rewardsLoadingState
                            )
                        }
                    }
                }

                rewardsLoadingState.isError || userInfoLoadingState.isError -> {
                    updateState { copy(isRefreshing = false) }

                    endAccountHubLoadTransactionTimer()
                    logEmbraceApiFailure(
                        accountHubData.first.getApiError()
                            ?: accountHubData.second.getApiError()
                    )
                }

                else -> {
                    // Do nothing
                }
            }
            if (promotionsLoadingState.isSuccess) {
                loadPromotions(promotionsLoadingState.value())
                accountHubDataWrapper = accountHubDataWrapper.copy(userPromotions = userPromotion)
            }
        }
    }

    private fun loadWishList() {
        viewModelScope.launch {
            wishlistFlow.collectLatest { wishlistState ->
                when {
                    wishlistState.isSuccess -> {
                        val wishLists = wishlistState.value()?.wishlistList.orEmpty()
                        val properties = wishLists.flatMap { it.properties ?: emptyList() }
                        if (properties.isEmpty()) {
                            showEmptyWishList()
                        } else {
                            showWishlist(wishLists)
                        }
                    }
                    wishlistState.isError -> {
                        showEmptyWishList()
                    }
                }
            }
        }
    }

    private fun showEmptyWishList() {
        updateState {
            copy(accountHubWishlist = AccountHubWishlist(wishlist = emptyList()))
        }
    }

    private suspend fun showWishlist(wishLists: List<UserWishlist>) {
        val propertyFolderNameMap = mutableMapOf<String, String>()
        val properties = mutableListOf<String>()

        wishLists.forEach { item ->
            val wishlistItemProperties = item.properties.orEmpty()
            wishlistItemProperties.reversed().forEach { prop ->
                if (properties.size < WISHLIST_COUNT_LIMIT && !properties.contains(prop, ignoreCase = true)) {
                    properties.add(prop)
                    propertyFolderNameMap[prop] = item.name
                }
            }
        }

        val propertyInfoList = propertyRepository
            .getPropertyInformation(properties)
            .observeProperties(properties.size)
            .filterTerminalValues()
            .first()
            .value()
            .orEmpty()

        val wishlist = mutableListOf<WishlistHotelItem>()

        properties.take(WISHLIST_COUNT_LIMIT).forEach { propertyCode ->
            val property = propertyInfoList.firstOrNull { it.propertyCode.equals(propertyCode, true) }
            property?.let { prop ->
                val imageUrl = prop.getPrimaryImage()?.imageUrl ?: ""
                wishlist.add(
                    WishlistHotelItem(
                        propertyCode = propertyCode,
                        imageUrl = imageUrl,
                        brandLogoResourceId = brandInfo.getBrandLogo(prop.brandCode, prop.propertyCode) ?: 0,
                        folderName = propertyFolderNameMap[propertyCode] ?: "",
                        hotelName = prop.getLocalizedPropertyName()
                    )
                )
            }
        }

        updateState {
            copy(accountHubWishlist = AccountHubWishlist(wishlist = wishlist))
        }
    }

    private suspend fun fetchUserAccountActivityState() {
        accountActivityModel = accountActivityModelState.firstOrNull()
    }

    private fun updateAccountHubDataWrapper(
        userInfoLoadingState: LoadingState<UserInfoModel>,
        rewardsLoadingState: LoadingState<UserRewardsModel>
    ) {
        accountHubDataWrapper = accountHubDataWrapper.copy(
            name = userInfoLoadingState.value()?.getUserFirstName().orEmpty(),
            country = userInfoLoadingState.value()?.addresses?.firstOrNull()?.countryCode.orEmpty(),
            city = userInfoLoadingState.value()?.addresses?.firstOrNull()?.city.orEmpty(),
            level = rewardsLoadingState.value()?.currentLevelDescription.orEmpty(),
            levelCode = rewardsLoadingState.value()?.currentLevelCode.orEmpty(),
            levelType = rewardsLoadingState.value()?.currentLevelType,
            points = rewardsLoadingState.value()?.availablePoints.getOrDefault(),
            rewardsNumber = rewardsLoadingState.value()?.rewardsNumber.orEmpty(),
            totalNightsThisYear = rewardsLoadingState.value()?.totalNightsThisYear.getOrDefault(),
            daysSinceJoining = rewardsLoadingState.value()?.daysSinceJoining(mrtDateResolver)
                .getOrDefault(), promotionId = rewardsLoadingState.value()?.programCode,
            userRewards = rewardsLoadingState.value()
        )
    }

    private fun endAccountHubLoadTransactionTimer() {
        CrashReporter.endTransactionTimerProperty(
            transactionTag = AccountHub.TRANSACTION,
            timePropertyKey = CrashReporter.CrashReporterConstants.TIMER_SCREEN_LOAD
        )
    }

    private fun logEmbraceApiFailure(apiError: ApiError?) {
        CrashReporter.failTransaction(
            tag = AccountHub.TRANSACTION,
            reason = apiError?.code,
        )
    }

    private suspend fun handleRewardsSuccess(
        userInfo: UserInfoModel?, rewards: UserRewardsModel?, isUserInfoError: Boolean
    ) {
        if (rewards != null) {
            if (userInfo != null) {
                buildPersonalInfoHeader(userInfo, rewards)
            }
            buildProgramPartner()
            updateState { copy(userRewards = rewards) }
        }
        //Since UserInfo and Rewards are heart of Account load ambassador data only when these api's are success else display error state
        var ambAgentModelState: LoadingState<AmbassadorConciergeAgentModel>? = null
        if (isAmbassadorConciergeEnabled && RewardLevelTypes.isAmbassador(
                rewards?.currentLevelType
            )
        ) {
            ambAgentModelState =
                ambassadorPreferencesRepository.getAgentInfo().observedAmbassadorService()
                    .filterTerminalValues().first()
        }
        if (isUserInfoError || userInfo == null) {
            sendEvent(
                AccountHubEvent.DisplayAccountHubApiSnackbar(
                    AccountHubApiError.USER_INFO
                )
            )
        }

        rewards?.let { userRewards ->
            buildMemberHeaderAndArc(userInfo, userRewards)
            //should always be the case if we are here and success.
            checkForStatusBarColors(userRewards.currentLevelType)

            buildWalletItem(userRewards)
            loadCoBrandLoyaltyOffer()
            buildEliteAgentSupport(
                ambAgentModelState, userRewards, configRepository.config().first()
            )
            buildBenefitsCarousel(userRewards)
            loadAccountActivity(userInfo = userInfo, userRewards = userRewards)
        }

        buildQRCode(userInfo?.customerId)
        updatePriorityDesignations()
    }

    /**
     * return true if the point expiration date is near 90 or 30 days.
     * the dialog only shows once the point expiration date is between 0 to 30 days or 31 to 90 days.
     * If the reminder dialog displayed at the first time is between 0 to 30 days, it will only display once between 0 to 90 days.
     * If the expiration date has already passed, do nothing.
     */
    fun handlePointExpirationReminderDialogDisplay() {
        viewModelScope.launch {
            userRewardsModelState.first().value()?.expiredDate?.let { expiredDateString ->
                val daysToExpiration = getDaysToExpiration(expiredDateString)

                //If the daysExpired is negative, do nothing.
                if (daysToExpiration < 0) {
                    return@launch
                }

                if (isPointExpirationChanged(expiredDateString)) {
                    userRepository.removePointExpiredReminderShownFlag()
                    // if the expiration date is in 90 days, then display the reminder dialog
                    if (daysToExpiration <= POINT_EXPIRED_DATE_IN_NINETY_DAYS) {
                        userRepository.updatePointExpiredReminderShownFlag(
                            expiredDateString, daysToExpiration
                        )
                        sendEvent(AccountHubEvent.NavigateToExpiredReminderDialog)
                        pointsExpirationTipsAnalytics.trackDaysOfPointsExpirationState(
                            daysToExpiration
                        )
                    }
                } else {
                    val theLeftDaysOfLastShown = userRepository.getPointExpiredDaysLeft()

                    //The reminder dialog doesn't need to display If the reminder dialog displayed last time
                    // is at the due date approaching 30 days.
                    if (theLeftDaysOfLastShown > POINT_EXPIRED_DATE_IN_THIRTY_DAYS) {
                        if (needShowPointExpiredReminderDialog(
                                daysToExpiration, POINT_EXPIRED_DATE_IN_THIRTY_DAYS
                            )
                        ) {
                            userRepository.updatePointExpiredReminderShownFlag(
                                expiredDateString, POINT_EXPIRED_DATE_IN_THIRTY_DAYS
                            )
                            pointsExpirationTipsAnalytics.trackDaysOfPointsExpirationState(
                                daysToExpiration
                            )
                            sendEvent(AccountHubEvent.NavigateToExpiredReminderDialog)
                        }
                    }
                }
            }
        }
    }

    private fun getUserLatestEarnSummary(): String? = sharedPrefs.getString(
        SharedPreferenceConstants.LoyaltyPrefs.Keys.getEarnSummaryMostRecentTrip(
            authManager.customerId
        ), ""
    )

    private fun updatePriorityDesignations() {
        updateState {
            copy(
                designations = designationDataWrapper.getList().take(2),
            )
        }
    }

    /**
     * Gets the days from now to expiration date. return -1 once the date has already passed.
     */
    private fun getDaysToExpiration(expiredDate: String) =
        mrtDateResolver.genericDateParse(expiredDate)?.let {
            if (it.before(getTodayCalendar().time)) {
                -1
            } else {
                getDaysFromNowToFuture(it)
            }
        } ?: Integer.MAX_VALUE

    /**
     * Return true if the expired date cache is empty or a different date.
     */
    private fun isPointExpirationChanged(expiredDate: String): Boolean {
        val lastExpiredDate = userRepository.getPointExpiredDate()
        return (lastExpiredDate == null || lastExpiredDate != expiredDate)
    }

    /**
     * return true if the daysExpired less than inDays
     */
    private fun needShowPointExpiredReminderDialog(daysExpired: Int, inDays: Int) =
        daysExpired <= inDays

    private fun showNewFeatureOnboardingIfEligible() {
        if (featureHighlightsRepository.hasUnshownFeatureHighlights(AppSource.ACCOUNT)) {
            sendEvent(AccountHubEvent.ShowNewFeatureOnboarding)
        } else {
            handlePointExpirationReminderDialogDisplay()
        }
    }

    private suspend fun buildQRCode(customerId: String?) {
        CrashReporter.startTransactionTimerProperty(
            AccountHub.TRANSACTION, AccountHub.PROPERTY_TIMER_QRCODE_CONTENT
        )
        configModel?.let {
            qrPoolRepository.fetchQRCode(
                customerId = customerId.orEmpty(), maxQRCount = it.qrCodePoolSize
            )?.let {
                logInfo(message = "QR Code loaded")
                CrashReporter.endTransactionTimerProperty(
                    AccountHub.TRANSACTION, AccountHub.PROPERTY_TIMER_QRCODE_CONTENT
                )
            }
        }
    }

    private suspend fun loadFeatureFlags() {
        shouldShowContextMenu = featureFlagRepository.isFlagEnabled(
            FeatureFlagEntry.CONTEXT_MENU_GLOBAL
        )
        isBypassInterruptEnabled = featureFlagRepository.isFlagEnabled(
            FeatureFlagEntry.MRT_BYPASS_INTERRUPT_DEEPLINK_FEATURE
        )
        isAmbassadorConciergeEnabled = featureFlagRepository.isFlagEnabled(
            FeatureFlagEntry.MRT_AMBASSADOR_CONCIERGE_FEATURE
        )
        isLoyaltyEarningsSummaryEnabled = featureFlagRepository.isFlagEnabled(
            FeatureFlagEntry.MRT_LOYALTY_EARNINGS_SUMMARY
        )
        isEarnPageEnabled = featureFlagRepository.isFlagEnabled(
            FeatureFlagEntry.MRT_LOYALTY_EARN_PAGE
        )
        isRedeemPageEnabled = featureFlagRepository.isFlagEnabled(
            FeatureFlagEntry.MRT_LOYALTY_REDEEM_PAGE
        )
        isQRVEnabled = featureFlagRepository.isFlagEnabled(
            FeatureFlagEntry.MRT_LOYALTY_QUALIFIED_RATE_VALIDATION
        )
        isQRVCorporateEnabled = featureFlagRepository.isFlagEnabled(
            FeatureFlagEntry.MRT_LOYALTY_CORPORATE_QUALIFIED_RATE_VALIDATION
        )
    }

    private suspend fun buildMemberHeaderAndArc(
        userInfo: UserInfoModel?, userRewards: UserRewardsModel
    ) {
        this.userInfo = userInfo
        val myAccountMemberRewardsMeterItem = getMyAccountMemberRewardsMeterItem(
            userRewards
        )

        val myAccountHeader = getAccountHubHeaderArcTileItem(
            userRewards, myAccountMemberRewardsMeterItem
        )

        updateState {
            currentState.copy(
                headerArcTile = myAccountHeader
            )
        }
    }

    /**
     * Builds the header above the points central carousel ite
     */
    private fun buildWalletItem(userRewards: UserRewardsModel) {
        // When the system language is Korean, hide the expiration date in UI.
        // When API available but points expiration date field is missing, hide the expiration date in UI.
        // When member points is 0, hide the expiration date.
        // When member is lifetime status, hide the expiration date.
        val pointsCouldExpire = userRewards.run {
            !expiredDate.isNullOrEmpty() && availablePoints != 0 && !RewardLevelTypes.isLifetime(
                eliteLifetimeCode
            )
        }
        val isShowExpireDate = pointsCouldExpire && isShowExpireDateByExpireDate(userRewards)
        val showExpirationWarning = pointsCouldExpire && userRewards.expiredDate?.let {
            val days = getDaysToExpiration(it)
            days > 0 && days <= POINT_EXPIRED_DATE_IN_NINETY_DAYS
        } ?: false

        var previousPoints = fetchPreviousPoints()
        if (previousPoints == Integer.MAX_VALUE) {
            previousPoints = userRewards.availablePoints
            val previousPointsKey =
                SharedPreferenceConstants.CelebrationConfettiPrefs.Keys.getMyAccountPreviousPoints(
                    userInfo?.customerId.getOrDefault()
                )
            sharedPrefs.edit { putInt(previousPointsKey, previousPoints) }
        }

        updateState {
            copy(
                accountHubWalletItem = accountHubWalletItem.copy(
                    currentPoints = userRewards.availablePoints,
                    previousPoints = previousPoints,
                    expiredDate = if (isShowExpireDate) {
                        formatDate(
                            date = userRewards.expiredDate,
                            textRes = R.string.REWARDS_SUITE_NIGHT_AWARDS_EXPIRATION_DATE,
                        )
                    } else {
                        null
                    },
                    showExpirationWarning = showExpirationWarning,
                    rewardsLevel = getRewardsLevel(userRewards.currentLevelType),
                    shouldAnimatePoints = userRewards.shouldDisplayPointsAnimation(
                        customerId = userInfo?.customerId.getOrDefault()
                    ),
                )
            )
        }
    }

    private fun observeUseCases() {
        viewModelScope.launch {
            myRewardsCountUseCase()
                .map(Triple<Boolean, Int, Int>::mapToWalletRewardsItem)
                .collectLatest { rewardsItem ->
                    updateState { copy(accountHubWalletItem = accountHubWalletItem.copy(rewardsItem = rewardsItem)) }
                }
        }
        viewModelScope.launch {
            myGiftCardsCountUseCase()
                .mapToWalletRewardsItemFlow(mrtDateResolver)
                .collectLatest { giftCardItem ->
                    updateState { copy(accountHubWalletItem = accountHubWalletItem.copy(giftCardItem = giftCardItem)) }
                }
        }
    }

    /**
     * Called by load user info after user info and rewards completes
     * Load Elite agent support contacts(Email,Phone)
     */
    private fun buildEliteAgentSupport(
        ambAgentModelState: LoadingState<AmbassadorConciergeAgentModel>?,
        userRewards: UserRewardsModel, configModel: ConfigModel
    ) {
        viewModelScope.launch {
            val eliteSupportPhoneDetails: EliteSupportPhoneDetails?
            var phoneNumberToDisplay: String?
            val daysSinceJoining = userRewards.daysSinceJoining(mrtDateResolver).getOrDefault()
            val currentRewardLevel = userRewards.currentLevelType

            if (RewardLevelTypes.isAmbassador(currentRewardLevel)) {
                eliteSupportPhoneDetails = getAmbassadorSupportPhoneDetails(configModel)
                phoneNumberToDisplay = eliteSupportPhoneDetails.getPhoneNumberToDisplay()
                phoneNumberToDisplay = fetchAmbassadorPhoneNumberMbox(
                    daysSinceJoining, phoneNumberToDisplay
                )

                val info = if (isAmbassadorConciergeEnabled) {
                    val title = contentResolver.getString(R.string.AMBASSADOR_CONCIERGE_HEADER)
                        .uppercase()

                    val personalSupportItem =
                        ambAgentModelState?.successValue()?.let { ambassadorAgent ->
                            val isAmbassadorAgentEmpty =
                                ambassadorAgent.agentEmail.isEmpty() || ambassadorAgent.agentNumber.isEmpty() || ambassadorAgent.agentName.isEmpty()
                            if (isAmbassadorAgentEmpty) {
                                null
                            } else {
                                AmbassadorConciergeAgentSupportHubItem(
                                    title = ambassadorAgent.agentName,
                                    numberForAgentName = contentResolver.getString(
                                        R.string.CALL_AMBASSADOR_CONCIERGE_AGENT_BODY,
                                        ambassadorAgent.agentName
                                    ), emailForAgentName = contentResolver.getString(
                                    R.string.EMAIL_AMBASSADOR_CONCIERGE_AGENT_BODY,
                                    ambassadorAgent.agentName
                                ), subtitle1 = contentResolver.getString(
                                    R.string.AMBASSADOR_CONCIERGE_HEADER_BODY
                                ),
                                    subtitle2 = ambassadorAgent.agentSupportTime.ifEmpty { null },
                                    numberToCallAgent = ambassadorAgent.agentNumber,
                                    emailToAgent = ambassadorAgent.agentEmail
                                )
                            }
                        }

                    val anytimeSupportItem = AmbassadorConciergeAgentSupportHubItem(
                        title = contentResolver.getString(
                            R.string.AMBASSADOR_ANYTIME_TEAM_TITLE
                        ), numberForAgentName = contentResolver.getString(
                        R.string.CALL_AMBASSADOR_SUPPORT_TITLE
                    ), emailForAgentName = contentResolver.getString(
                        R.string.EMAIL_AMBASSADOR_SUPPORT_TITLE
                    ), subtitle1 = contentResolver.getString(
                        R.string.AMBASSADOR_ANYTIME_SUPPORT_TITLE_BODY
                    ), subtitle2 = null, numberToCallAgent = phoneNumberToDisplay,
                        emailToAgent = contentResolver.getString(
                            R.string.ambassador_support_email
                        ), showDetailsByDefault = personalSupportItem == null
                    )
                    AmbassadorSupportInfo(anytimeSupportItem, personalSupportItem, title = title)
                } else {
                    val title = contentResolver.getString(R.string.AMBASSADOR_ELITE_SUPPORT)
                    AmbassadorSupportInfo(
                        null, null, listOf(
                        MyAccountAmbassadorSupportHubItem(
                            titleResourceId = R.string.CALL_AMBASSADOR_SERVICE,
                            emailOrNumber = phoneNumberToDisplay,
                            endIcon = R.drawable.ic_call_10,
                            tollFreeMsg = if (eliteSupportPhoneDetails.hasTollFreePhoneNumber()) {
                                contentResolver.getString(
                                    R.string.TOLL_FREE
                                )
                            } else {
                                null
                            }
                        ), MyAccountAmbassadorSupportHubItem(
                        titleResourceId = R.string.EMAIL_AMBASSADOR_SERVICE,
                        emailOrNumber = contentResolver.getString(
                            R.string.ambassador_support_email
                        ),
                        endIcon = R.drawable.ic_mail_10,
                    )
                    ), title = title
                    )
                }

                updateState { copy(ambassadorSupportInfo = info) }
            }
        }
    }

    /**
     * Fetches Ambassador Phone Number from MBOX.
     */
    private suspend fun fetchAmbassadorPhoneNumberMbox(
        daysSinceJoining: Int, currentPhoneNumberToDisplay: String
    ): String {
        var phoneNumberToDisplay = currentPhoneNumberToDisplay
        val promotionId = getRegisteredPromotionId()
        val params = demParametersForAmbassadorSupport(daysSinceJoining, promotionId)

        val demRes = demContentRepository.fetchDynamicContent(
            params
        ).filterTerminalValues().first().value()
        demRes?.firstOrNull()
            ?.takeIf { it.demContentList.isNotEmpty() }?.demContentList?.firstOrNull { demContent ->
                demContent.callToActionText.isNotEmpty()
            }?.let { demContent ->
                phoneNumberToDisplay = demContent.callToActionText
            }
        return phoneNumberToDisplay
    }

    private fun demParametersForAmbassadorSupport(
        daysSinceJoining: Int, promotionId: String?
    ) = listOf(
        DEMParameter.Builder().setMbox(TargetMbox.MyAccount.AMB_ACCOUNT_SUPPORT_NUMBER)
            .addTargetParams(
                daysSinceJoining = daysSinceJoining, userRewards,
                promotionId = promotionId
            ).addPromotionsParams(userPromotionsModel = userPromotion)
            .addLastPointAccountActivity(activity = accountActivityModel).build()
    )

    private fun getAmbassadorSupportPhoneDetails(
        configModel: ConfigModel
    ): EliteSupportPhoneDetails {
        val phoneNumberTollFree: String?
        val phoneNumberDirect: String?
        if (Locale.getDefault().country.equals(Locale.US.country, true)) {
            phoneNumberTollFree = configModel.getGenericMobileNativeAppPhoneNumbers(
                key = ConfigModelKeys.KEY_REWARDS_AMBASSADOR_TOLL_FREE_NUMBER,
                contentResolver = contentResolver
            )
            phoneNumberDirect = configModel.getGenericMobileNativeAppPhoneNumbers(
                key = ConfigModelKeys.KEY_REWARDS_AMBASSADOR_DIRECT_NUMBER,
                contentResolver = contentResolver
            )
        } else {
            phoneNumberTollFree = configModel.getGenericMobileNativeAppPhoneNumbers(
                key = "${ConfigModelKeys.KEY_REWARDS_AMBASSADOR_TOLL_FREE_NUMBER}_${Locale.getDefault().country}",
                contentResolver = contentResolver
            )
            phoneNumberDirect = configModel.getGenericMobileNativeAppPhoneNumbers(
                key = "${ConfigModelKeys.KEY_REWARDS_AMBASSADOR_DIRECT_NUMBER}_${Locale.getDefault().country}",
                contentResolver = contentResolver
            )
        }
        return EliteSupportPhoneDetails(
            phoneNumberTollFree = phoneNumberTollFree, phoneNumberDirect = phoneNumberDirect
        )
    }

    private fun getRegisteredPromotionId() = sharedPrefs.getString(
        SharedPreferenceConstants.LoyaltyPrefs.Keys.REGISTERED_PROMOTION, null
    )

    private suspend fun getAccountHubHeaderArcTileItem(
        userRewards: UserRewardsModel,
        myAccountMemberRewardsMeterItem: MyAccountMemberRewardsMeterData
    ): AccountHubHeaderArcTileItem {
        val thresholdCalendar = getTodayCalendar()
        thresholdCalendar.set(Calendar.MONTH, 10)
        thresholdCalendar.set(Calendar.DAY_OF_MONTH, 1)
        thresholdCalendar.set(Calendar.HOUR_OF_DAY, 0)
        thresholdCalendar.set(Calendar.MINUTE, 0)
        thresholdCalendar.set(Calendar.SECOND, 0)
        thresholdCalendar.set(Calendar.MILLISECOND, 0)

        val isWithin2Months = getTodayCalendar().time.time >= thresholdCalendar.time.time

        val membershipTierExpirationMessage =
            if (isWithin2Months && userRewards.eliteNightsToRenewCurrent > 0 && !RewardLevelTypes.isLifetime(
                    userRewards.currentLevelType
                )
            ) {
                contentResolver.getString(R.string.ACCOUNT_HUB_TIER_EXPIRATION_WARNING)
            } else null

        val activeBenefitsCount = userRewards.currentLevelType.getRewardLevelDescription().let {
            accountHubBenefitsRepository.getBenefits(it).filter { item ->
                item.active == com.marriott.mrt.v10.features.loyalty.account_hub.benefits.view_model.FilteredBenefitItem.Companion.ACTIVE_YES
            }
        }.size

        return AccountHubHeaderArcTileItem(
            memberLevel = userRewards.currentLevelType,
            memberLevelText = getMemberLevelText(userRewards),
            stretchMessage = getStretchMessage(
                userRewards, featureFlagRepository.isFlagEnabled(
                FeatureFlagEntry.MRT_STRETCH_MESSAGE_FEATURE
            )
            ),
            memberIconBackground = RewardLevelTypes.LevelType.getMemberIconBackgroundDrawable(
                userRewards.currentLevelType
            ),
            myAccountMemberRewardsMeterData = myAccountMemberRewardsMeterItem,
            isRevenueCountVisible = RewardLevelTypes.isTotalQualifiedSpendTextVisible(
                userRewards.currentLevelType, featureFlagRepository.isFlagEnabled(
                FeatureFlagEntry.MRT_UNITED_SPEND_TRACKER
            )
            ),
            isBasicMember = RewardLevelTypes.isBasicMember(
                userRewards.currentLevelCode
            ),
            availablePoints = userRewards.availablePoints,
            totalRevenue = userRewards.totalRevenue,
            displayTotalRevenue = contentResolver.getString(
                R.string.SPEND_TO_REACH_GOLD_PLATINUM_DOLLARS,
                NumberFormat.getInstance(Locale.getDefault())
                    .format(userRewards.totalRevenue)
            ),
            memberTierExpirationMessage = membershipTierExpirationMessage,
            activeBenefitsCount = activeBenefitsCount,
        )
    }

    fun closeMembershipTierExpirationMessage() {
        updateState { copy(showMemberTierExpirationMessage = false) }
    }

    private fun getMemberLevelText(
        userRewards: UserRewardsModel?
    ) = if (RewardLevelTypes.isLifetime(
            userRewards?.currentLevelType
        )
    ) {
        RewardLevelTypes.getNameForCurrentRewardsLevel(
            contentResolver, userRewards?.currentLevelType
        )
    } else {
        userRewards?.currentLevelTypeDescription
    }

    private fun getStretchMessage(
        rewards: UserRewardsModel?, isStretchMessageEnabled: Boolean
    ): String? {
        val eliteLifetimeLevel = if (rewards?.eliteLifeTimeLevelCode.isNullOrEmpty().not()) {
            rewards?.eliteLifeTimeLevelCode.orEmpty()
        } else {
            rewards?.currentLevelType.orEmpty()
        }

        val messagingType = getStretchMessagingType(
            eliteNightsToAchieveNextLevel = rewards?.eliteNightsToAchieveNext.getOrDefault(),
            eliteNightsToRenewCurrentLevel = rewards?.eliteNightsToRenewCurrent.getOrDefault(),
            currentLevel = rewards?.currentLevelType.orEmpty(),
            eliteLifetimeLevel = eliteLifetimeLevel,
            isStretchMessageEnabled = isStretchMessageEnabled
        )

        return when (messagingType) {
            StretchMessageUtils.StretchMessageType.RENEWAL -> {
                contentResolver.getString(
                    R.string.STRETCH_MESSAGE_RENEWAL_DESCRIPTION,
                    rewards?.eliteNightsToRenewCurrent.toString()
                )
            }

            StretchMessageUtils.StretchMessageType.NEXT_LEVEL -> {
                contentResolver.getString(
                    R.string.STRETCH_MESSAGE_NIGHTS_TO_NEXT_LEVEL,
                    rewards?.eliteNightsToAchieveNext.toString(),
                    RewardLevelTypes.getNameForCurrentRewardsLevel(
                        contentResolver, rewards?.nextLevelTypeCode
                    )
                )
            }

            StretchMessageUtils.StretchMessageType.NONE -> null
        }
    }

    private suspend fun getMyAccountMemberRewardsMeterItem(
        userRewards: UserRewardsModel
    ): MyAccountMemberRewardsMeterData {
        val revenueToBeSpentValue =
            configRepository.config().first().rewardsAccountRequiredLevelRevenue
        val qualifiedAmount = getTotalQualifiedSpendAmount(
            revenueToBeSpentValue, getRewardsLevel(userRewards.currentLevelType)
        ).getOrDefault(0)

        val memberTierMessage = if (RewardLevelTypes.isTitanium(userRewards.currentLevelType)) {
            if (userRewards.eliteNightsToRenewCurrent > 0) {
                contentResolver.getString(
                    R.string.ACCOUNT_TAB_ACCOUNT_HEADER_ARC_TIER_MESSAGE_RENEWAL,
                    userRewards.eliteNightsToRenewCurrent
                )
            } else if (userRewards.eliteNightsToAchieveNext > 0) {
                contentResolver.getString(
                    R.string.ACCOUNT_TAB_ACCOUNT_HEADER_ARC_TIER_MESSAGE_NIGHTS_AND_SPEND_TO_NEXT_LEVEL,
                    userRewards.eliteNightsToAchieveNext
                )
            } else if (qualifiedAmount > userRewards.totalRevenue) {
                contentResolver.getString(
                    R.string.ACCOUNT_TAB_ACCOUNT_HEADER_ARC_TIER_MESSAGE_SPENT_TO_NEXT_LEVEL
                )
            } else null
        } else if (RewardLevelTypes.isAmbassador(userRewards.currentLevelType)) {
            if (userRewards.eliteNightsToRenewCurrent > 0 && qualifiedAmount > userRewards.totalRevenue) {
                contentResolver.getString(
                    R.string.ACCOUNT_TAB_ACCOUNT_HEADER_ARC_TIER_MESSAGE_RENEWAL_NIGHTS_AND_SPEND,
                    userRewards.eliteNightsToRenewCurrent
                )
            } else if (qualifiedAmount > userRewards.totalRevenue) {
                contentResolver.getString(
                    R.string.ACCOUNT_TAB_ACCOUNT_HEADER_ARC_TIER_MESSAGE_RENEWAL_SPEND
                )
            } else null
        } else if (userRewards.eliteNightsToRenewCurrent > 0) {
            contentResolver.getString(
                R.string.ACCOUNT_TAB_ACCOUNT_HEADER_ARC_TIER_MESSAGE_RENEWAL,
                userRewards.eliteNightsToRenewCurrent
            )
        } else if (userRewards.eliteNightsToAchieveNext > 0) {
            contentResolver.getString(
                R.string.ACCOUNT_TAB_ACCOUNT_HEADER_ARC_TIER_MESSAGE_NIGHTS_TO_NEXT_LEVEL,
                userRewards.eliteNightsToAchieveNext
            )
        } else null

        return MyAccountMemberRewardsMeterData(
            totalNightsThisYear = userRewards.totalNightsThisYear,
            nightsMeterMaxValue = getMaximumLNights(
                userRewards.currentLevelType
            ), currentLevelType = userRewards.currentLevelType,
            hasAnimated = sharedPrefs.getBoolean(
                SharedPreferenceConstants.LoyaltyPrefs.Keys.ANIMATE_REWARDS_MEMBER_CARD,
                false
            ), isNoPointsMember = isBasicMemberOrNoPointsMember(userRewards),
            memberTierMessage = memberTierMessage
        )
    }

    /**
     * Called by init to collect promotions display them with the appropriate header
     */
    private suspend fun loadPromotions(userPromotionModel: UserPromotionsModel?) {
        // Fetch User's promotions
        if (userPromotion != userPromotionModel) {
            buildPromotionComponents(userPromotionModel)
            userPromotion = userPromotionModel
        }
    }

    /**
     * Staging promotion tile items
     * @param promotionModel
     */
    private suspend fun buildPromotionComponents(promotionModel: UserPromotionsModel?) {
        val promotionList = promotionModel?.promotions?.filter {
            it.promotionType?.isPastPromotions() != true
        }?.distinct()
        val newPromotions = promotionList?.getNewPromotions()?.buildNewPromotions()
        val registeredInProgressPromotions =
            promotionList?.filter { it.promotionType?.isRegisteredInProgressPromotion() == true }
                ?.buildRegisteredPromotionInProgress()
        val registeredNotInProgressPromotions =
            promotionList?.filter { it.promotionType?.isRegisteredNotInProgressPromotion() == true }
                ?.buildRegisteredPromotionNotInProgress()

        //build Co-brand tile item
        val activationMboxes = loadLoyaltyActivationMBOX()

        val promotionInfo = PromotionInfo(
            newPromotions = newPromotions,
            registeredInProgressPromotions = registeredInProgressPromotions,
            registeredNotInProgressPromotions = registeredNotInProgressPromotions,
            activationMboxes = activationMboxes,
        )
        updateState { copy(promotionInfo = promotionInfo) }
    }

    private suspend fun loadLoyaltyActivationMBOX(): List<GenericItem>? {
        val demResponse = demContentRepository.fetchDynamicContent(
            demList = accountHubDataWrapper.getLoyaltyActivationDEMTargetNames()
        ).first()

        return demResponse.successValue()?.mapNotNull { demModel ->
            buildDEMItems(demModel)
        }
    }

    private fun List<PromotionsModel>.buildNewPromotions(): List<PromotionTileItem> {
        return this.mapIndexed { index, promotion ->
            PromotionTileItem(
                promotionId = promotion.promotionId, title = promotion.titleText,
                body = promotion.shortDescription.toString(), itemIndex = index + 1,
                totalCards = this.size, tileDescription = listOf(
                promotion.titleText.orEmpty(), promotion.shortDescription.orEmpty()
            ).joinToString(), imageUrl = promotion.imageUrl,
                imageUrlADA = promotion.imageAlternateText
            )
        }
    }

    private fun List<PromotionsModel>.buildRegisteredPromotionInProgress(): List<RegisteredPromotionInProgressItem> {
        return this.map { promotionModel ->
            val endDate = parseDate(promotionModel.endDate, mrtDateResolver)?.let { date ->
                mrtDateResolver.dateToString(
                    date, R.string.MONTH_DATE_YEAR
                )
            }
            val promotionNoOfStay = if (PromotionUtils.isNightsPromotion(promotionModel)) {
                contentResolver.getString(
                    R.string.PROMOTIONS_NIGHTS_MAXIMUM, promotionModel.maxHurdle
                )
            } else {
                contentResolver.getString(
                    R.string.NUM_OF_STAYS, promotionModel.maxHurdle,
                    promotionModel.hurdleAchieved
                )
            }

            getRegisteredPromotionInProgressItem(
                promotionModel, endDate, promotionNoOfStay
            )

        }
    }

    private fun getRegisteredPromotionInProgressItem(
        promotion: PromotionsModel, endDate: String?, promotionNoOfStay: String
    ) = RegisteredPromotionInProgressItem(
        promotionId = promotion.promotionId, promotionImageUrl = promotion.imageUrl,
        promotionHeader = PromotionUtils.getPromotionTitleText(
            promotion, contentResolver
        ), promotionBody = promotion.description,
        promotionPointsEarned = PromotionUtils.formatPointsEarned(
            promotion.pointsEarned
        ), maxHurdle = promotion.maxHurdle.toInt(), hurdleAchieved = promotion.hurdleAchieved,
        promotionNoOfStay = promotionNoOfStay,
        promotionButtonDetail = contentResolver.getString(R.string.BOOK_A_STAY),
        endDate = "${contentResolver.getString(R.string.EARN_UNTIL)} $endDate",
        hurdleProgress = promotion.hurdleAchieved,
        progressDrawable = userRewards?.currentLevelType?.getPromotionsProgressDrawable()
            .getOrDefault(), hurdleAchievedString = promotion.hurdleAchieved.toString(),
        isNightsPromotion = PromotionUtils.isNightsPromotion(promotion),
        isTasteOfGoldPromotion = PromotionUtils.shouldHideBonusPoints(
            promotion.promotionId
        ), promotionPointsEarnedTitle = R.string.BONUS_POINTS_EARNED,
        isGlobalPromotion = PromotionUtils.shouldShowBonusEliteNightCredits(
            promotion.promotionId
        ), rewardLevelType = userRewards?.currentLevelType
    )

    private fun List<PromotionsModel>.buildRegisteredPromotionNotInProgress(): List<RegisteredPromotionNotInProgressItem> {
        return this.map { promotionModel ->

            val endDate = parseDate(promotionModel.endDate, mrtDateResolver)?.let { date ->
                mrtDateResolver.dateToString(
                    date, R.string.MONTH_DATE_YEAR_SHORT
                )
            }
            getRegisteredPromotionNotInProgressItem(
                promotionModel, endDate
            )
        }
    }

    private fun getRegisteredPromotionNotInProgressItem(
        promotion: PromotionsModel, endDate: String?
    ) = RegisteredPromotionNotInProgressItem(
        promotionId = promotion.promotionId, promotionImageUrl = promotion.imageUrl,
        promotionHeader = PromotionUtils.getPromotionTitleText(
            promotion, contentResolver
        ), promotionPointsEarned = PromotionUtils.formatPointsEarned(
        promotion.pointsEarned
    ), endDate = "${contentResolver.getString(R.string.EARN_UNTIL)} $endDate",
        isTasteOfGoldPromotion = PromotionUtils.shouldHideBonusPoints(
            promotion.promotionId
        ), promotionPointsEarnedTitle = R.string.BONUS_POINTS_EARNED,
        hurdleAchievedString = promotion.hurdleAchieved.toString(),
        isGlobalPromotion = PromotionUtils.shouldShowBonusEliteNightCredits(
            promotion.promotionId
        )
    )

    /**
     * Checks status bar color and updates UI accordingly based on rewards level
     */
    private fun checkForStatusBarColors(currentLevelType: String) {
        when (currentLevelType) {
            RewardLevelTypes.LevelType.BASIC_MRD_MEMBER,
            RewardLevelTypes.LevelType.BASIC_MGD_MEMBER,
                -> {
                if (currentState.isDarkModeEnabled) {
                    sendEvent(AccountHubEvent.ChangeStatusBarIconColors(true))
                } else {
                    sendEvent(AccountHubEvent.ChangeStatusBarIconColors(false))
                }
            }
        }
    }

    /**
     * Utility that returns true if the user is basic and has no points
     */
    private fun isBasicMemberOrNoPointsMember(model: UserRewardsModel?) =
        (model?.totalNightsThisYear == 0 && (model.currentLevelType == RewardLevelTypes.LevelType.BASIC_MRD_MEMBER || model.currentLevelType == RewardLevelTypes.LevelType.BASIC_MGD_MEMBER))

    /**
     * Checks if the animation should be shown based on the comparison of availablePoints and previousPoints
     * if availablePoints is greater that previousPoints, the animation is shown
     */
    private fun UserRewardsModel.shouldDisplayPointsAnimation(customerId: String): Boolean {
        if (customerId.isBlank()) {
            return false
        }

        // Retrieve previousPoints from SharedPreferences for the specific user
        val previousPointsKey =
            SharedPreferenceConstants.CelebrationConfettiPrefs.Keys.getMyAccountPreviousPoints(
                customerId
            )
        val previousPoints = sharedPrefs.getInt(previousPointsKey, Integer.MAX_VALUE)

        val currentPoints = this.availablePoints.getOrDefault()

        return previousPoints < currentPoints
    }

    /**
     * show corresponding text according to textRes
     * @param date the date string
     * @param textRes Resource id to be replaced
     */
    private fun formatDate(date: String?, @StringRes textRes: Int): String {
        return date?.let {
            mrtDateResolver.genericDateParse(it)?.run {
                mrtDateResolver.dateToString(this, R.string.DATE_MONTH_DAY_YEAR_SHORT)
            } ?: ""
        }?.let {
            contentResolver.getString(textRes, it)
        } ?: ""
    }

    /**
     * Retrieve previousPoints from SharedPreferences for the specific user
     */
    private fun fetchPreviousPoints(): Int {
        val previousPointsKey = userInfo?.customerId?.let {
            SharedPreferenceConstants.CelebrationConfettiPrefs.Keys.getMyAccountPreviousPoints(
                it
            )
        }
        return sharedPrefs.getInt(previousPointsKey, Integer.MAX_VALUE)
    }

    /**
     * @return if the expiration date is big than the current time in the system, return true, otherwise, return false
     * e.g expired day is 2025-11-18, it should be 2025-11-18 23:59:59, not 2025-11-18 00:00:00
     */
    private fun isShowExpireDateByExpireDate(userRewards: UserRewardsModel): Boolean {
        val expiredDate = userRewards.expiredDate
        if (expiredDate.isNullOrEmpty()) return false
        val expireTime = mrtDateResolver.genericDateParse(expiredDate)?.time ?: 0L
        val currentTime = Date().time
        return (expireTime + ONE_DAY_MILLS) > currentTime
    }

    private fun loadConfigModel() {
        viewModelScope.launch {
            configRepository.config().collect {
                configModel = it
            }
        }
    }

    /**
     * This function handles the launch of URL after checking if browser based authentication is
     * required or not.
     */
    private fun processUrl(url: String) {
        sendEvent(AccountHubEvent.NavigateToWebView(url))
    }

    /**
     * Log the embrace with userName and error detail in case api failure
     */
    private fun logInfo(
        message: String, userInfo: UserInfoModel? = null, apiError: ApiError? = null
    ) {
        val properties = HashMap<String, Any>().apply {
            userInfo?.let {
                this["userName"] = it.givenName
            }
            putAll(CrashReporter.getErrorInfo(error = apiError))
        }

        CrashReporter.logInfo(
            message = message, properties = properties, tag = AccountHub.TRANSACTION
        )
    }

    /**
     * Builds the Personal Information Header view.
     *
     * @param userInfo the member user data
     * @param rewards the member rewards data
     */
    private suspend fun buildPersonalInfoHeader(
        userInfo: UserInfoModel, rewards: UserRewardsModel
    ) {
        val enrollmentYear = parseDate(userRewards?.enrollmentDate, mrtDateResolver)?.let { date ->
            mrtDateResolver.dateToString(
                date, R.string.DATE_YEAR
            )
        }.getOrDefault("")
        val enrollmentMonth = parseDate(userRewards?.enrollmentDate, mrtDateResolver)?.let { date ->
            mrtDateResolver.dateToString(
                date, R.string.DATE_MONTH
            )
        }.getOrDefault("")
        val memberSinceText = String.format(
            contentResolver.getString(
                R.string.PROFILE_HUB_ENROLLED_SINCE_JOINING, enrollmentYear, enrollmentMonth
            )
        )

        if (isLifeTimeAchieved(rewards.eliteLifetimeCode)) {
            designationDataWrapper.updateLifetime(
                DesignationData(
                    designationTitle = getLifetimeStatusText(rewards),
                    designationIcon = R.drawable.ic_lifetime_small_10,
                    designationPriority = QrvUtils.DesignationPriority.LIFETIME_STATUS
                )
            )
        }
        updateDesignation(false)

        updateState {
            copy(
                memberLevel = rewards.currentLevelType, memberName = userNameFormat(userInfo),
                enrollmentDateText = memberSinceText
            )
        }
    }

    private suspend fun updateDesignation(forceUpdate: Boolean) {
        if (isQRVEnabled) {
            addQrvDesignationsToDesignationList(forceUpdate)
        } else {
            addPartnershipDesignationsToDesignationList(contentResolver, userInfo)
        }
        updatePriorityDesignations()
    }

    /**
     * Builds the Program Partner in Header view.
     * @param rewards the member rewards data
     */
    private fun buildProgramPartner() {
        viewModelScope.launch {
            programPartnerPreferences.collect { loadingState ->
                if (loadingState.isSuccess) {
                    loadingState.value()?.let { programPartner ->
                        if (programPartner.hasCoBrandPartners()) {
                            isCoBrandCardAvailable = true
                            designationDataWrapper.updateProgramPartner(
                                DesignationData(
                                    designationIcon = R.drawable.ic_key_station_small_10,
                                    designationTitle = contentResolver.getString(
                                        R.string.MEMBER_CARD_DESIGNATION
                                    ),
                                    designationPriority = QrvUtils.DesignationPriority.CARD_MEMBER
                                )
                            )
                        }
                        updatePriorityDesignations()
                    }
                }
            }
        }
    }

    private fun getLifetimeStatusText(
        userRewards: UserRewardsModel,
    ): String {
        return if (isLifeTimeAchieved(userRewards.eliteLifetimeCode)) {
            userRewards.eliteLifeTimeLevel.getOrDefault(
                contentResolver.getString(R.string.NIGHTS_DETAIL_LIFETIME_STATUS)
            )
        } else {
            RewardLevelTypes.getNameForCurrentRewardsLevel(
                contentResolver, userRewards.currentLevelTypeDescription
            )
        }
    }

    /**
     * function to build benefits section
     * @param userRewards
     */
    private fun buildBenefitsCarousel(userRewards: UserRewardsModel) {
        val eliteLevel = userRewards.currentLevelType.getRewardLevelDescription()

        val items = accountHubBenefitsRepository.getBenefitsForLanding(
            eliteLevel
        ).map {
            it.toAccountHubBenefitsTileItem(
                contentResolver, accountHubBenefitsRepository, eliteLevel
            )
        }

        val title = contentResolver.getString(
            R.string.REWARDS_PAGE_BENEFITS_TITLE,
            RewardLevelTypes.getNameForCurrentRewardsLevel(
                contentResolver, userRewards.currentLevelType
            )
        )

        updateState { copy(benefitsInfo = BenefitsInfo(title, items)) }
    }

    fun navigateToCoBrandWeb(destinationUrl: String?) = destinationUrl.nullIfEmpty()?.let {
        sendEvent(AccountHubEvent.NavigateToCoBrandWebView(it))
    }

    private fun buildDEMItems(model: DEMModel): GenericItem? {
        val item = when (model.adobeTargetKey) {
            TargetMbox.MyAccount.ACCOUNT_HUB_LOYALTY_OFFER.mbox -> {
                val demContent = model.demContentList.firstOrNull()
                demContent?.toCoBrandLoyaltyOfferItem(
                    formattedUrl = demContent.destinationUrl,
                    analytics = analytics,
                    ribbonColorResourceId = accountHubDataWrapper.levelType.getCoBrandLoyaltyOfferColor(),
                ) {
                    it.navigateToWeb()
                }
            }

            TargetMbox.MyAccount.ACCOUNT_HUB_LOYALTY_ACTIVATION.mbox -> model.getContentListOrNull()
                ?.let { demContents ->
                    buildStandardCardCarousel(
                        demContents,
                        CarouselBaseTileListItem.TileItemType.ACCOUNT_HUB_PROMOTION_EXPLORE
                    )
                }

            else -> null
        }
        if (item == null) {
            TLogger.d(TAG, model.adobeTargetKey)
            val map = mutableMapOf<String, Any>("path" to "AccountHubViewModel")
            map["isContentListEmpty"] = model.demContentList.isEmpty()
            CrashReporter.logWarning("Unknown MBox", model.adobeTargetKey, map)
        }
        return item
    }

    /**
     * Function to build Generic Standard Carousel
     */
    private fun buildStandardCardCarousel(
        model: List<DEMContent>,
        carouselType: CarouselBaseTileListItem.TileItemType,
        compact: Boolean = false,
        title: String? = null,
    ): GenericItem =
        CarouselBaseTileListItem(
            tileItemType = carouselType, laneTitle = title, includeHeader = false,
            carouselTileList = model.toStandardCardItems(
                isCompact = compact,
                analytics = analytics
            ) {
                viewModelScope.launch {
                    it.destinationUrl?.let { url ->
                        mbopUtils.handleMBOPOffer(
                            url = url,
                            displayFullProgressLoaderEvent = ::sendDisplayFullProgressLoaderEvent,
                            navigateToOfferDetailsEvent = ::sendNavigateToOfferDetailsEvent
                        )
                    } ?: run {
                        it.navigateToWeb()
                    }
                }
            }, contentResolver = contentResolver
        )

    private fun BaseDEMTileItem.navigateToWeb() = destinationUrl?.let {
        if (it.isNotEmpty()) {
            processUrl(it)
        }
    }

    private fun sendDisplayFullProgressLoaderEvent(isVisible: Boolean) {
        sendEvent(AccountHubEvent.DisplayFullScreenProgressLoader(isVisible))
    }

    /**
     * Function to navigate to the offer details screen.
     * If the url is a deep link, navigate via web controller.
     * If the url is a web url with params, convert it to a deep link and navigate via web controller.
     * Otherwise, navigate to the offer details screen with the offer id.
     */
    private fun sendNavigateToOfferDetailsEvent(url: String, offerId: String) {
        viewModelScope.launch {
            val isMbopLocationFlagEnabled = featureFlagRepository.isFlagEnabled(
                FeatureFlagEntry.MBOP_LOCATION_DEEPLINK_FEATURE
            )
            when {
                isMbopLocationFlagEnabled && DeepLinkUtils.isDeepLink(url) -> {
                    sendEvent(AccountHubEvent.NavigateToWebView(url))
                }

                isMbopLocationFlagEnabled && DeepLinkUtils.hasParams(url) -> {
                    sendEvent(
                        AccountHubEvent.NavigateToWebView(
                            mbopUtils.convertWebUrlToDeepLink(url)
                        )
                    )
                }

                else -> sendEvent(
                    AccountHubEvent.NavigateToOfferDetails(offerId, analytics.pageName())
                )
            }
        }
    }

    private fun shouldShowVideo(rewardsModel: UserRewardsModel?): Boolean {
        val userSubceedsAccountAge =
            (rewardsModel?.daysSinceJoining(mrtDateResolver) ?: 0) <= MEMBER_ACCOUNT_AGE
        val hasNoPoints = (rewardsModel?.availablePoints ?: 0) == 0
        return userSubceedsAccountAge && hasNoPoints && LocaleUtils.isLocaleLanguageSupported()
    }

    private suspend fun buildPromotionVideos(videoContents: List<DEMContent>) {
        val welcomeItems = videoContents.mapNotNull { videoContent ->
            getBrightCoveVideoContent(videoContent.videoId)?.let { (url, id) ->
                videoContent.toWelcomeToTheProgramTileItem(url, id)
            }
        }

        updateState {
            copy(
                welcomeItems = welcomeItems,
                showWelcomeItemsLast = memberPointUtils.shouldDisplayWelcomeToTheProgram()
            )
        }
    }

    private suspend fun getBrightCoveVideoContent(videoId: String) =
        bcRepository.getVideoContent(videoId).observeVideoModel().filterTerminalValues().first()
            .value()?.getPreferredVideo()

    private fun DEMContent.toWelcomeToTheProgramTileItem(
        bcVideoUrl: String,
        bcVideoId: String,
    ): WelcomeToTheProgramTileItem {
        return WelcomeToTheProgramTileItem(
            adobeTargetKey = adobeTargetKey, headlineText = headLineText, imageUrl = imageUrl,
            analytics = analytics, event = {
            onPlayVideoButtonClicked(
                analyticsName = analyticsName, videoTitle = headLineText, videoId = bcVideoId,
                videoUrl = bcVideoUrl, shouldAutoplay = shouldAutoplay
            )
        })
    }

    private fun onPlayVideoButtonClicked(
        videoTitle: String, videoUrl: String, videoId: String, analyticsName: String,
        shouldAutoplay: Boolean
    ) {
        analytics.trackWelcomeToTheProgramVideo(analyticsName = analyticsName)
        sendEvent(
            AccountHubEvent.NavigateToWelcomeToProgramScreen(
                videoTitle, videoUrl, videoId, shouldAutoplay
            )
        )
    }

    private suspend fun loadAccountActivity(
        userInfo: UserInfoModel?, userRewards: UserRewardsModel
    ) = accountActivityModel?.let { activityModel ->

        val pastTrip = activityModel.pastTripDetails.firstOrNull()
        val tripsPostDate = pastTrip?.postDate
        val hasMaxDaysElapsed = tripsPostDate?.time?.hasElapsedNDaysToToday(
            EARNING_MAX_DAYS
        )
        val earnSummaryInfo = getEarnSummaryInfo(pastTrip)

        val shouldShowEarningSummary =
            isLoyaltyEarningsSummaryEnabled && hasMaxDaysElapsed == false && getUserLatestEarnSummary()?.equals(
                earnSummaryInfo
            ) == false

        if (shouldShowEarningSummary) {
            fetchShouldShowStatusUpgrade(
                userRewards.currentLevelType, userRewards.achieveLevelReasonCode
            )
            fetchPropertyInformation(pastTrip, earnSummaryInfo)
        }
    }

    private suspend fun fetchPropertyInformation(
        pastTrips: AccountActivityDetails?, earnSummaryInfo: String
    ) {
        pastTrips?.propertyId?.let {
            val propertyInfo = propertyRepository.getPropertyInformation(it).observeProperty()
                .filterTerminalValues().first().value()

            setLoyaltyEarningsTile(
                propertyInfo = propertyInfo, pointsEarned = pastTrips.pointsEarned,
                earnSummaryInfo = earnSummaryInfo
            )

            shouldNavigateToEarnSummary(
                propertyCode = propertyInfo?.propertyCode.getOrDefault(),
                brandCode = propertyInfo?.brandCode.getOrDefault()
            )
        }
    }

    private fun fetchShouldShowStatusUpgrade(
        currentLevelType: String, achieveLevelReasonCode: String
    ) {
        val memberLevelKey =
            SharedPreferenceConstants.LoyaltyPrefs.Keys.getEarnSummaryMemberLevelKey(
                customerId = authManager.customerId
            )

        val storedTierLevel = sharedPrefs.getString(
            memberLevelKey, ""
        )

        // Update stored tier value but only set should show status if it's an upgrade
        if (storedTierLevel != currentLevelType) {
            sharedPrefs.edit {
                putString(memberLevelKey, currentLevelType)
            }
            if (!isUserLevelDowngraded(achieveLevelReasonCode)) {
                val shouldShowStatusUpgradeKey =
                    SharedPreferenceConstants.LoyaltyPrefs.Keys.getEarnSummaryShouldShowStatusUpgradeKey(
                        customerId = authManager.customerId
                    )
                sharedPrefs.edit {
                    putBoolean(shouldShowStatusUpgradeKey, true)
                }
            }
        }
    }

    private fun setLoyaltyEarningsTile(
        propertyInfo: PropertyInfoModel?, pointsEarned: Int, earnSummaryInfo: String
    ) {
        val earnings = getLoyaltyEarningsItems(
            propertyInfo, pointsEarned, earnSummaryInfo
        )
        updateState {
            copy(
                headerArcTile = currentState.headerArcTile?.copy(
                    headerTiles = earnings
                )
            )
        }

        analytics.trackEarningsTileImpression()
    }

    private fun getLoyaltyEarningsItems(
        propertyInfo: PropertyInfoModel?, pointsEarned: Int, earnSummaryInfo: String
    ): MutableList<AccountHubEarningsTileItem> {
        val propertyName = propertyInfo?.propertyName.toString()
        val imageUrl = propertyInfo?.getPrimaryImage()?.imageUrl.getOrDefault()
        val propertyCode = propertyInfo?.propertyCode.getOrDefault()
        val brandCode = propertyInfo?.brandCode.getOrDefault()

        return arrayListOf(
            AccountHubEarningsTileItem(
                propertyName = contentResolver.getString(
                    R.string.EARN_SUMMARY_YOUR_STAY_AT, propertyName
                ), pointsText = contentResolver.getString(
                R.string.FORMATTED_POINTS_EARNED, pointsEarned
            ), imageUrl = imageUrl, propertyCode = propertyCode, brandCode = brandCode,
                earnSummaryInfo = earnSummaryInfo
            )
        )
    }

    private fun shouldNavigateToEarnSummary(
        propertyCode: String, brandCode: String
    ) {
        if (isSourceFromDeepLink) {
            sendEvent(
                AccountHubEvent.NavigateToEarnSummary(
                    propertyCode = propertyCode, brandCode = brandCode
                )
            )
            isSourceFromDeepLink = false
        }
    }

    fun onPointsAnimationPlayed() {
        updateState {
            copy(
                accountHubWalletItem = accountHubWalletItem.copy(
                    shouldAnimatePoints = false
                )
            )
        }
        onSaveNewPoints()
    }

    private suspend fun handleEarnRedeemDeeplink(fid: String?) {
        when {
            fid.equals(EARN_PAGE, true) -> {
                configRepository.config().collect { configModel ->
                    val url = configModel.getFullMobileNativeAppLink(
                        key = ContentResponse.KEY_LINK_POINT_CENTRAL_EARN_POINTS_URL,
                        contentResolver = contentResolver
                    )

                    sendEvent(
                        AccountHubEvent.NavigateToEarnPoints(
                            isPageEnabled = featureFlagRepository.isFlagEnabled(
                                FeatureFlagEntry.MRT_LOYALTY_EARN_PAGE
                            ), url = url, pageType = EarnRedeemType.EARN_POINTS
                        )
                    )
                }
            }

            fid.equals(REDEEM_PAGE, true) -> {
                configRepository.config().collect { configModel ->
                    val url = configModel.getFullMobileNativeAppLink(
                        key = ContentResponse.KEY_LINK_POINT_CENTRAL_REDEEM_POINTS_URL,
                        contentResolver = contentResolver
                    )
                    sendEvent(
                        AccountHubEvent.NavigateToRedeemPoints(
                            isPageEnabled = featureFlagRepository.isFlagEnabled(
                                FeatureFlagEntry.MRT_LOYALTY_REDEEM_PAGE
                            ), url = url, pageType = EarnRedeemType.REDEEM_POINTS
                        )
                    )
                }
            }
        }
    }

    private fun addPartnershipDesignationsToDesignationList(
        contentResolver: MRTContentResolver, userInfo: UserInfoModel?
    ) {
        designationDataWrapper.clear()
        userInfo?.userRelationships?.forEach { userRelationshipModel ->
            when (userRelationshipModel.associationCode) {
                FRANCHISE_OWNER -> {
                    designationDataWrapper.addDesignationToList(
                        DesignationData(
                            designationIcon = R.drawable.ic_my_accounts_hotel_owner_small_10,
                            designationTitle = contentResolver.getString(
                                R.string.HOTEL_OWNER_TITLE
                            ),
                            designationPriority = QrvUtils.DesignationPriority.HOTEL_OWNER
                        )
                    )
                }

                RESIDENCES_CLUB_MEMBER -> {
                    designationDataWrapper.addDesignationToList(
                        DesignationData(
                            designationIcon = R.drawable.ic_my_accounts_residences_club_member_10,
                            designationTitle = contentResolver.getString(
                                R.string.RESIDENCES_CLUB_MEMBER_TITLE
                            ),
                            designationPriority = QrvUtils.DesignationPriority.RESIDENCE_CLUB_MEMBER
                        )
                    )
                }

                RESIDENCE_OWNER -> {
                    if (userRelationshipModel.status == RESIDENCE_STATUS_ACTIVE || userRelationshipModel.status == RESIDENCE_STATUS_PENDING) {
                        designationDataWrapper.addDesignationToList(
                            DesignationData(
                                designationIcon = R.drawable.ic_my_accounts_residence_owner_10,
                                designationTitle = contentResolver.getString(
                                    R.string.RESIDENCE_OWNER_TITLE
                                ),
                                designationPriority = QrvUtils.DesignationPriority.RESIDENCE_OWNER
                            )
                        )
                    }
                }
            }
        }
    }

    /**
     * Builds the Qrv Designation in Header view.
     */
    private suspend fun addQrvDesignationsToDesignationList(forceUpdate: Boolean) {
        if (!isQRVEnabled) return

        val userRelationshipInformation = userRelationshipRepository
            .getUserRelationships(isQRVCorporateEnabled)
            .run {
                if (forceUpdate) observeNoCache() else observeUserRelationships()
            }
            .filterTerminalValues()
            .first()
            .value()

        if (userRelationshipInformation == null) {
            return
        }

        val designationList = userRelationshipInformation.groupCodes.mapNotNull { groupCode ->
            val designation = QrvUtils.getDesignationPriority(groupCode)
            val designationTitle = if (isQrvGroupCode(groupCode)) {
                userRelationshipInformation.groupDescription
            } else {
                designation.designationTitleRes()?.let {
                    contentResolver.getString(it)
                }
            }

            designationTitle?.let {
                DesignationData(
                    designationTitle = it,
                    designationPriority = designation,
                    designationIcon = designation.designationDrawableRes()
                )
            }
        }
        designationDataWrapper.clear()
        designationList.forEach {
            designationDataWrapper.addDesignationToList(it)
        }
    }

    fun onNavigateToWalletDetailClicked() {
        analytics.trackViewWalletClick()
        sendEvent(AccountHubEvent.NavigateToWalletDetail)
    }

    private fun loadCoBrandLoyaltyOffer() {
        viewModelScope.launch {
            val items = coBrandLoyaltyOfferItemsUseCase(analytics)
            updateState {
                copy(accountHubWalletItem = accountHubWalletItem.copy(coBrandLoyaltyOfferItems = items))
            }
        }
    }
}
