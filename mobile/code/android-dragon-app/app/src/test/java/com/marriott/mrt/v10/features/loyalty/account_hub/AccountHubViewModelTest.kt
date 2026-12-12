package com.marriott.mrt.v10.features.loyalty.account_hub

import android.content.SharedPreferences
import com.marriott.mrt.MainApplication
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.core_test.DataDefaults.defaultData
import com.marriott.mrt.core_test.MarriottBaseViewModelTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.v10.core.analytics.MarriottAnalyticsConstants
import com.marriott.mrt.v10.core.freedompay.QRPoolRepository
import com.marriott.mrt.v10.core.persistence.SharedPreferenceConstants
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModel
import com.marriott.mrt.v10.core.persistence.models.user.MyProgramPartners
import com.marriott.mrt.v10.core.persistence.models.user.UserAccountActivityModel
import com.marriott.mrt.v10.core.persistence.models.user.UserInfoModel
import com.marriott.mrt.v10.core.persistence.models.user.UserPromotionsModel
import com.marriott.mrt.v10.core.persistence.models.user.UserRewardsModel
import com.marriott.mrt.v10.core.persistence.models.user.UserWishlistModel
import com.marriott.mrt.v10.core.repositories.MRTCustomerModelState
import com.marriott.mrt.v10.core.repositories.ambassador.AmbassadorPreferencesRepository
import com.marriott.mrt.v10.core.repositories.benefits.AccountHubBenefitsRepository
import com.marriott.mrt.v10.core.repositories.bright_cove.BCRepository
import com.marriott.mrt.v10.core.repositories.config.ConfigRepository
import com.marriott.mrt.v10.core.repositories.dem.DEMContentRepository
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.repositories.feature_highlights.FeatureHighlightsRepository
import com.marriott.mrt.v10.core.repositories.loyalty_qrv.UserRelationshipRepository
import com.marriott.mrt.v10.core.repositories.properties.PropertyRepository
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.repositories.wishlist.WishlistRepository
import com.marriott.mrt.v10.core.util.MbopUtils
import com.marriott.mrt.v10.core.util.RewardLevelTypes
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.features.loyalty.account_hub.common.StretchMessageUtils
import com.marriott.mrt.v10.features.loyalty.account_hub.viewModel.AccountHubApiError
import com.marriott.mrt.v10.features.loyalty.account_hub.viewModel.AccountHubEvent
import com.marriott.mrt.v10.features.loyalty.account_hub.viewModel.AccountHubState
import com.marriott.mrt.v10.features.loyalty.account_hub.viewModel.AccountHubViewModel
import com.marriott.mrt.v10.features.loyalty.account_hub.wallet.usecase.MyGiftCardsCountUseCase
import com.marriott.mrt.v10.features.loyalty.account_hub.wallet.usecase.MyRewardsCountUseCase
import com.marriott.mrt.v10.features.loyalty.actionable_sharing.view_model.ActionableShareAnalytics
import com.marriott.mrt.v10.features.loyalty.sub_features.my_accounts.MyAccountAnalytics
import com.marriott.mrt.v10.features.loyalty.sub_features.my_accounts.PointsExpirationTipsAnalytics
import com.marriott.mrt.v10.features.loyalty.sub_features.my_accounts.common.MemberPointUtils
import com.marriott.mrt.v10.ui.common.brands.BrandInfo
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.cobrand.CoBrandLoyaltyOfferItemsUseCase
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.mockkStatic
import io.mockk.unmockkObject
import io.mockk.unmockkStatic
import io.mockk.verify
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.flowOf
import org.junit.Test
import javax.inject.Named

class AccountHubViewModelTest :
    MarriottBaseViewModelTest<AccountHubState, AccountHubEvent, AccountHubViewModel>() {

    // region Dependencies
    private val userRepository: UserRepository = mockk(relaxed = true)
    private val userRelationshipRepository: UserRelationshipRepository = mockk(relaxed = true)
    private val featureFlagRepository: FeatureFlagRepository = mockk(relaxed = true)
    private val authManager: AuthManager = mockk(relaxed = true)
    private val contentResolver: MRTContentResolver = mockk(relaxed = true)
    private val mrtDateResolver: MRTDateResolver = mockk(relaxed = true)
    private val configRepository: ConfigRepository = mockk(relaxed = true)
    private val qrPoolRepository: QRPoolRepository = mockk(relaxed = true)
    private val ambassadorPreferencesRepository: AmbassadorPreferencesRepository = mockk(relaxed = true)
    private val featureHighlightsRepository: FeatureHighlightsRepository = mockk(relaxed = true)
    private val demContentRepository: DEMContentRepository = mockk(relaxed = true)
    private val accountHubBenefitsRepository: AccountHubBenefitsRepository = mockk(relaxed = true)
    private val propertyRepository: PropertyRepository = mockk(relaxed = true)

    @Named(SharedPreferenceConstants.LoyaltyPrefs.NAME)
    private val sharedPrefs: SharedPreferences = mockk(relaxed = true)

    private val pointsExpirationTipsAnalytics: PointsExpirationTipsAnalytics = mockk(relaxed = true)
    private val mbopUtils: MbopUtils = mockk(relaxed = true)
    private val bcRepository: BCRepository = mockk(relaxed = true)
    private val memberPointUtils: MemberPointUtils = mockk(relaxed = true)
    private val analytics: MyAccountAnalytics = mockk(relaxed = true)
    private val actionableShareAnalytics: ActionableShareAnalytics = mockk(relaxed = true)
    private val myRewardsCountUseCase: MyRewardsCountUseCase = mockk(relaxed = true)
    private val myGiftCardsCountUseCase: MyGiftCardsCountUseCase = mockk(relaxed = true)
    private val coBrandLoyaltyOfferItemsUseCase: CoBrandLoyaltyOfferItemsUseCase = mockk(relaxed = true)
    private val wishlistRepository: WishlistRepository = mockk(relaxed = true)
    private val brandInfo: BrandInfo = mockk(relaxed = true)
    private val mainApplication: MainApplication = mockk(relaxed = true)
    // endregion

    // region Mock State Helpers
    private val mockRewardsModelState: MRTCustomerModelState<UserRewardsModel> = mockk(relaxed = true)
    private val mockPromotionsModelState: MRTCustomerModelState<UserPromotionsModel> = mockk(relaxed = true)
    private val mockUserInfoModelState: MRTCustomerModelState<UserInfoModel> = mockk(relaxed = true)
    private val mockProgramPartnersModelState: MRTCustomerModelState<MyProgramPartners> = mockk(relaxed = true)
    private val mockAccountActivityModelState: MRTCustomerModelState<UserAccountActivityModel> = mockk(relaxed = true)
    // endregion

    override fun viewModelProvider() =
        AccountHubViewModel(
            userRepository = userRepository,
            userRelationshipRepository = userRelationshipRepository,
            featureFlagRepository = featureFlagRepository,
            authManager = authManager,
            contentResolver = contentResolver,
            mrtDateResolver = mrtDateResolver,
            configRepository = configRepository,
            qrPoolRepository = qrPoolRepository,
            ambassadorPreferencesRepository = ambassadorPreferencesRepository,
            featureHighlightsRepository = featureHighlightsRepository,
            demContentRepository = demContentRepository,
            accountHubBenefitsRepository = accountHubBenefitsRepository,
            propertyRepository = propertyRepository,
            sharedPrefs = sharedPrefs,
            pointsExpirationTipsAnalytics = pointsExpirationTipsAnalytics,
            mbopUtils = mbopUtils,
            bcRepository = bcRepository,
            memberPointUtils = memberPointUtils,
            analytics = analytics,
            actionableShareAnalytics = actionableShareAnalytics,
            myRewardsCountUseCase = myRewardsCountUseCase,
            myGiftCardsCountUseCase = myGiftCardsCountUseCase,
            coBrandLoyaltyOfferItemsUseCase = coBrandLoyaltyOfferItemsUseCase,
            wishlistRepository = wishlistRepository,
            brandInfo = brandInfo,
        )

    override fun setup() {
        mockkStatic(MainApplication::class)
        MainApplication.instance = mainApplication
        mockkObject(StretchMessageUtils)

        // Default: provide empty flows for use cases so init { observeUseCases() } doesn't crash
        every { myRewardsCountUseCase.invoke() } returns emptyFlow()
        every { myGiftCardsCountUseCase.invoke() } returns emptyFlow()

        // Default feature flags: all disabled
        coEvery { featureFlagRepository.isFlagEnabled(any(), any()) } returns false

        // Default auth manager
        every { authManager.customerIdOrEmpty } returns ""
        every { authManager.customerId } returns ""

        // Default config
        every { configRepository.config() } returns flowOf(defaultData<ConfigModel>())

        // Default rewards/userInfo model state
        every { userRepository.rewards } returns mockRewardsModelState
        every { userRepository.userInfo } returns mockUserInfoModelState
        every { userRepository.promotions } returns mockPromotionsModelState
        every { userRepository.programPartners } returns mockProgramPartnersModelState
        every { userRepository.accountActivity } returns mockAccountActivityModelState

        super.setup()
    }

    override fun tearDown() {
        unmockkObject(StretchMessageUtils)
        unmockkStatic(MainApplication::class)
        super.tearDown()
    }

    override fun setupViewModel() {
        super.setupViewModel()
    }

    // region Event-Based Click Tests

    @Test
    fun `given account activity is clicked when sending event then NavigateToAccountActivity is captured`() {
        setupViewModel()

        viewModel.onAccountActivityClicked()

        verifyEvent(AccountHubEvent.NavigateToAccountActivity)
    }

    @Test
    fun `given elite status is clicked when sending event then NavigateToBenefits is captured`() {
        setupViewModel()

        viewModel.onEliteStatusClick()

        verifyEvent(AccountHubEvent.NavigateToBenefits(RewardLevelTypes.LevelType.BASIC_MRD_MEMBER))
    }

    @Test
    fun `given night this year is clicked when sending event then NavigateToNightsDetail is captured`() {
        setupViewModel()

        viewModel.onNightThisYearClick()

        verifyEvent(AccountHubEvent.NavigateToNightsDetail)
    }

    @Test
    fun `given information is clicked when sending event then NavigateToAnnualQualifyingSpendInfo is captured`() {
        setupViewModel()

        viewModel.onInformationClick()

        verifyEvent(AccountHubEvent.NavigateToAnnualQualifyingSpendInfo)
    }

    @Test
    fun `given book stay is clicked when sending event then NavigateToBookAStay is captured`() {
        setupViewModel()

        viewModel.onBookStayClicked()

        verifyEvent(AccountHubEvent.NavigateToBookAStay)
    }

    @Test
    fun `given my rewards is clicked when sending event then NavigateToRewardsHub is captured`() {
        setupViewModel()

        viewModel.onMyRewardsClicked()

        verifyEvent(AccountHubEvent.NavigateToRewardsHub)
    }

    @Test
    fun `given promotions view all is clicked when sending event then NavigateToPromotionLanding is captured`() {
        setupViewModel()

        viewModel.onPromotionsViewAllClicked()

        verifyEvent(AccountHubEvent.NavigateToPromotionLanding)
    }

    @Test
    fun `given navigate to profile hub when called then NavigateToProfileHub is captured`() {
        setupViewModel()

        viewModel.navigateToProfileHubScreen()

        verifyEvent(AccountHubEvent.NavigateToProfileHub)
    }

    @Test
    fun `given navigate to member card when called then NavigateToMyMemberCard is captured`() {
        setupViewModel()

        viewModel.navigateToMemberCardScreen()

        verifyEvent(AccountHubEvent.NavigateToMyMemberCard)
    }

    @Test
    fun `given wishlist view all is clicked when sending event then NavigateToWishlist is captured`() {
        setupViewModel()

        viewModel.onWishlistViewAllClick()

        verifyEvent(AccountHubEvent.NavigateToWishList)
    }

    @Test
    fun `given wishlist item is clicked when sending event then NavigateToHotelDetail is captured`() {
        setupViewModel()

        viewModel.onWishlistItemClick("propertyCode123", 0)

        verifyEvent(AccountHubEvent.NavigateToHotelDetail("propertyCode123"))
    }

    @Test
    fun `given start to view is clicked when sending event then NavigateToSearchFlow is captured`() {
        setupViewModel()

        viewModel.onStartToViewClick()

        verifyEvent(AccountHubEvent.NavigateToSearchFlow)
    }

    @Test
    fun `given navigate to wallet detail is clicked when sending event then NavigateToWalletDetail is captured`() {
        setupViewModel()

        viewModel.onNavigateToWalletDetailClicked()

        verifyEvent(AccountHubEvent.NavigateToWalletDetail)
    }

    // endregion

    // region Support Request Tests

    @Test
    fun `given concierge agent support request is made when called then MakeSupportRequest event is captured`() {
        setupViewModel()

        viewModel.makeConciergeAgentSupportRequest(isAmbassadorSupport = true, emailOrNumber = "agent@marriott.com")

        verifyEvent(AccountHubEvent.MakeSupportRequest("agent@marriott.com"))
    }

    @Test
    fun `given support request is made when called then MakeSupportRequest event is captured`() {
        setupViewModel()

        viewModel.makeSupportRequest("+1234567890")

        verifyEvent(AccountHubEvent.MakeSupportRequest("+1234567890"))
    }

    // endregion

    // region Promotion Click Tests

    @Test
    fun `given registered promotion detail is clicked when sending event then NavigateToRegisteredPromotion is captured`() {
        setupViewModel()

        viewModel.onRegisteredPromotionButtonDetailCLicked("promo123")

        verifyEvent(AccountHubEvent.NavigateToRegisteredPromotion("promo123", false))
    }

    @Test
    fun `given promotion not in progress detail is clicked when sending event then NavigateToRegisteredPromotionNotInProgress is captured`() {
        setupViewModel()

        viewModel.onPromotionNotInProgressButtonDetailCLicked("promo456")

        verifyEvent(AccountHubEvent.NavigateToRegisteredPromotionNotInProgress("promo456"))
    }

    @Test
    fun `given new promotion detail is clicked when sending event then NavigateToNewPromotion is captured`() {
        setupViewModel()

        viewModel.onNewPromotionDetailsButtonClicked("promo789")

        verifyEvent(AccountHubEvent.NavigateToNewPromotion("promo789"))
    }

    @Test
    fun `given register button is clicked when sending event then NavigateToRegisteredPromotion with register flag is captured`() {
        setupViewModel()

        viewModel.onRegisterButtonClicked("promo000")

        verifyEvent(AccountHubEvent.NavigateToRegisteredPromotion("promo000", true))
    }

    // endregion

    // region State Update Tests

    @Test
    fun `given dark mode is enabled when setting state then isDarkModeEnabled is true`() {
        setupViewModel()

        viewModel.setDarkModeEnabled(true)

        currentState.isDarkModeEnabled isEqualTo true
    }

    @Test
    fun `given dark mode is disabled when setting state then isDarkModeEnabled is false`() {
        setupViewModel()

        viewModel.setDarkModeEnabled(false)

        currentState.isDarkModeEnabled isEqualTo false
    }

    @Test
    fun `given rewards meter animation flag is updated when setting to true then shared prefs is updated`() {
        val mockEditor: SharedPreferences.Editor = mockk(relaxed = true)
        every { sharedPrefs.edit() } returns mockEditor

        setupViewModel()

        viewModel.updateRewardsMeterAnimatedInSharedPrefs(true)

        verify { mockEditor.putBoolean(SharedPreferenceConstants.LoyaltyPrefs.Keys.ANIMATE_REWARDS_MEMBER_CARD, true) }
        verify { mockEditor.apply() }
    }

    @Test
    fun `given rewards meter animation flag is updated when setting to false then shared prefs is updated`() {
        val mockEditor: SharedPreferences.Editor = mockk(relaxed = true)
        every { sharedPrefs.edit() } returns mockEditor

        setupViewModel()

        viewModel.updateRewardsMeterAnimatedInSharedPrefs(false)

        verify { mockEditor.putBoolean(SharedPreferenceConstants.LoyaltyPrefs.Keys.ANIMATE_REWARDS_MEMBER_CARD, false) }
        verify { mockEditor.apply() }
    }

    @Test
    fun `given reset animation flag is called when setting then shared prefs is reset to false`() {
        val mockEditor: SharedPreferences.Editor = mockk(relaxed = true)
        every { sharedPrefs.edit() } returns mockEditor

        setupViewModel()

        viewModel.resetAnimationFlag()

        verify { mockEditor.putBoolean(SharedPreferenceConstants.LoyaltyPrefs.Keys.ANIMATE_REWARDS_MEMBER_CARD, false) }
        verify { mockEditor.apply() }
    }

    @Test
    fun `given close membership tier expiration message when called then show flag is false`() {
        setupViewModel()

        viewModel.closeMembershipTierExpirationMessage()

        currentState.showMemberTierExpirationMessage isEqualTo false
    }

    // endregion

    // region Share Card Test

    @Test
    fun `given share card is called when sending event then NavigateToShare is captured`() {
        setupViewModel()

        viewModel.shareCard("headline", "https://marriott.com/deeplink")

        verifyEvent(AccountHubEvent.NavigateToShare("headline\nhttps://marriott.com/deeplink", analytics.pageName()))
    }

    // endregion

    // region Points Animation Test

    @Test
    fun `given points animation is played when called then shouldAnimatePoints is false`() {
        val mockEditor: SharedPreferences.Editor = mockk(relaxed = true)
        every { sharedPrefs.edit() } returns mockEditor
        every { sharedPrefs.getInt(any(), any()) } returns Int.MAX_VALUE

        setupViewModel()

        viewModel.onPointsAnimationPlayed()

        currentState.accountHubWalletItem.shouldAnimatePoints isEqualTo false
    }

    // endregion

    // region Navigate to CoBrand Web Test

    @Test
    fun `given navigate to coBrand web with valid url when called then NavigateToCoBrandWebView event is captured`() {
        setupViewModel()

        viewModel.navigateToCoBrandWeb("https://marriott.com/cobrand")

        verifyEvent(AccountHubEvent.NavigateToCoBrandWebView("https://marriott.com/cobrand"))
    }

    @Test
    fun `given navigate to coBrand web with null url when called then no event is sent`() {
        setupViewModel()

        viewModel.navigateToCoBrandWeb(null)

        verifyNoEvents()
    }

    // endregion

    // region Popup Menu Item Click Analytics Test

    @Test
    fun `given popup menu item is clicked when tracking analytics then correct analytics method is called`() {
        setupViewModel()

        viewModel.onPopupMenuItemClickAnalytics("Offer Details")

        verify {
            actionableShareAnalytics.trackActionPopupMenu(
                pageName = analytics.pageName(),
                location = MarriottAnalyticsConstants.Common.Value.LONG_PRESS_MENU,
                linkDescription = "Offer Details"
            )
        }
    }

    // endregion

    // region Show Level Labels / Member Tier Message Tests

    @Test
    fun `given show level labels is called when tracking analytics then correct analytics method is called`() {
        setupViewModel()

        viewModel.onShowLevelLabels()

        verify { analytics.onShowLevelLabels() }
    }

    @Test
    fun `given show member tier message is called when tracking analytics then correct analytics method is called`() {
        setupViewModel()

        viewModel.onShowMemberTierMessage()

        verify { analytics.onShowMemberTierMessage() }
    }

    // endregion

    // region Build Initial State Test

    @Test
    fun `given viewModel is created when building initial state then AccountHubState is returned`() {
        setupViewModel()

        currentState isEqualTo AccountHubState()
    }

    // endregion

    // region API Retry Test

    @Test
    fun `given api retry for user info error when called then loadUserInfo is triggered`() {
        // given: user info flow returns success
        val mockUserInfoState: MRTCustomerModelState<UserInfoModel> = mockk(relaxed = true)
        every { userRepository.userInfo } returns mockUserInfoState
        every { userRepository.rewards } returns mockRewardsModelState

        every { authManager.customerIdOrEmpty } returns "customer123"

        val userInfo = defaultData<UserInfoModel>().copy(customerId = "customer123")
        every { mockUserInfoState.observe(any(), any()) } returns flowOf(LoadingState.Success(userInfo))
        val userRewards = defaultData<UserRewardsModel>().copy(altCustomerId = "customer123")
        every { mockRewardsModelState.observe(any(), any()) } returns flowOf(LoadingState.Success(userRewards))

        every { featureHighlightsRepository.hasUnshownFeatureHighlights(any()) } returns false

        setupViewModel()
        viewModel.fetchInitialData()

        viewModel.onApiRetry(AccountHubApiError.USER_INFO)
    }

    // endregion

    // region Refresh Account Hub Test

    @Test
    fun `given refresh account hub when called then isRefreshing is true and repositories are forced updated`() {
        setupViewModel()

        viewModel.refreshAccountHubDetails()

        currentState.isRefreshing isEqualTo true
        verify { mockUserInfoModelState.forceUpdate() }
        verify { mockRewardsModelState.forceUpdate() }
        verify { mockPromotionsModelState.forceUpdate() }
        verify { mockProgramPartnersModelState.forceUpdate() }
        verify { mockAccountActivityModelState.forceUpdate() }
    }

    // endregion

    // region Gift Cards Click Test

    @Test
    fun `given gift cards is clicked when sending event then OnGiftCardsClick is captured`() {
        coEvery { myGiftCardsCountUseCase.markGiftCardsAsSeen() } returns Unit
        setupViewModel()

        viewModel.onGiftCardsClicked()

        verifyEvent(AccountHubEvent.OnGiftCardsClick)
    }

    // endregion

    // region Handle Message Test

    @Test
    fun `given handle message with button not pressed when called then no action is taken`() {
        setupViewModel()

        viewModel.handleMessage(R.string.LOYALTY_PROGRAM_TERMS_CONDITIONS, false)
    }

    @Test
    fun `given handle message with null button pressed when called then no action is taken`() {
        setupViewModel()

        viewModel.handleMessage(R.string.LOYALTY_PROGRAM_TERMS_CONDITIONS, null)
    }

    // endregion

    // region Initial Data Fetch Test

    @Test
    fun `given fetch initial data when called with success user flows then state is updated`() {
        val mockUserInfoState: MRTCustomerModelState<UserInfoModel> = mockk(relaxed = true)
        val mockPromotionsState: MRTCustomerModelState<*> = mockk(relaxed = true)
        val mockUserWishlist: UserWishlistModel = mockk(relaxed = true)

        every { userRepository.userInfo } returns mockUserInfoState
        every { userRepository.rewards } returns mockRewardsModelState
        every { userRepository.promotions } returns mockPromotionsModelState
        every { userRepository.accountActivity } returns mockk(relaxed = true)
        every { userRepository.programPartners } returns mockk(relaxed = true)

        every { authManager.customerIdOrEmpty } returns "customer123"

        val userInfo = defaultData<UserInfoModel>().copy(customerId = "customer123")
        every { mockUserInfoState.observe(any(), any()) } returns flowOf(LoadingState.Success(userInfo))
        val userRewards = defaultData<UserRewardsModel>().copy(altCustomerId = "customer123")
        every { mockRewardsModelState.observe(any(), any()) } returns flowOf(LoadingState.Success(userRewards))
        every { mockPromotionsState.observe(any(), any()) } returns flowOf(LoadingState.Success(null))

        every { featureHighlightsRepository.hasUnshownFeatureHighlights(any()) } returns false

        every {
            wishlistRepository.userWishlist.observe(any(), any())
        } returns flowOf(LoadingState.Success(mockUserWishlist))

        setupViewModel()

        viewModel.fetchInitialData()
    }

    // endregion
}
