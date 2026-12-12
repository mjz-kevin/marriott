package com.marriott.mrt.v10.features.loyalty.account_hub

import android.content.SharedPreferences
import com.marriott.mrt.MainApplication
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.bonvoy_components.theme.brand.BrandConstants
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.core_test.DataDefaults.defaultData
import com.marriott.mrt.core_test.MarriottBaseViewModelTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.core_test.isNotEqualTo
import com.marriott.mrt.v10.core.persistence.SharedPreferenceConstants
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModel
import com.marriott.mrt.v10.core.persistence.models.config.EarningSummaryBrandShops
import com.marriott.mrt.v10.core.persistence.models.dem.DEMModel
import com.marriott.mrt.v10.core.persistence.models.user.AccountActivityDetails
import com.marriott.mrt.v10.core.persistence.models.user.UserAccountActivityModel
import com.marriott.mrt.v10.core.persistence.models.user.UserInfoModel
import com.marriott.mrt.v10.core.persistence.models.user.UserPromotionsModel
import com.marriott.mrt.v10.core.persistence.models.user.UserRewardsModel
import com.marriott.mrt.v10.core.repositories.cobrand.CoBrandRepository
import com.marriott.mrt.v10.core.repositories.config.ConfigRepository
import com.marriott.mrt.v10.core.repositories.dem.TargetMbox
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.repositories.properties.PropertyRepository
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.util.RewardLevelTypes
import com.marriott.mrt.v10.features.loyalty.account_hub.common.StretchMessageUtils
import com.marriott.mrt.v10.features.loyalty.account_hub.earn_summary.adapter_model.EarnSummaryTileItemType
import com.marriott.mrt.v10.features.loyalty.account_hub.earn_summary.adapter_model.EarningSummaryPromotionDisclaimerTileItem
import com.marriott.mrt.v10.features.loyalty.account_hub.earn_summary.adapter_model.EarningSummaryWhatYouEarnedHeaderTileItem
import com.marriott.mrt.v10.features.loyalty.account_hub.earn_summary.adapter_model.EarningSummaryWhatYouEarnedTileItem
import com.marriott.mrt.v10.features.loyalty.account_hub.earn_summary.utils.EarnSummaryUtils
import com.marriott.mrt.v10.features.loyalty.account_hub.earn_summary.view_model.EarnSummaryAnalytics
import com.marriott.mrt.v10.features.loyalty.account_hub.earn_summary.view_model.EarnSummaryEvents
import com.marriott.mrt.v10.features.loyalty.account_hub.earn_summary.view_model.EarnSummaryViewModel
import com.marriott.mrt.v10.features.loyalty.account_hub.earn_summary.view_model.EarnSummaryViewState
import com.marriott.mrt.v10.model.property.PropertyInfoModel
import com.marriott.mrt.v10.ui.common.brands.BrandInfo
import com.marriott.mrt.v10.utils.mockCustomerModelStateSuccess
import com.marriott.mrt.v10.utils.mockModelStateSuccess
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.mockkStatic
import io.mockk.unmockkObject
import io.mockk.unmockkStatic
import kotlinx.coroutines.flow.flowOf
import org.junit.Test
import java.util.Calendar
import javax.inject.Named

class EarnSummaryViewModelTest :
    MarriottBaseViewModelTest<EarnSummaryViewState, EarnSummaryEvents, EarnSummaryViewModel>() {

    private val propertyRepository: PropertyRepository = mockk(relaxed = true)
    private val userRepository: UserRepository = mockk(relaxed = true)
    private val coBrandRepository: CoBrandRepository = mockk(relaxed = true)
    private val configRepository: ConfigRepository = mockk(relaxed = true)
    private val featureFlagRepository: FeatureFlagRepository = mockk(relaxed = true)
    private val contentResolver: MRTContentResolver = mockk(relaxed = true)

    @Named(SharedPreferenceConstants.LoyaltyPrefs.NAME)
    private val preference: SharedPreferences = mockk(relaxed = true)
    private val authManager: AuthManager = mockk(relaxed = true)
    private val brandInfo: BrandInfo = mockk(relaxed = true)
    private val analytics: EarnSummaryAnalytics = mockk(relaxed = true)
    private val mainApplication: MainApplication = mockk(relaxed = true)

    override fun viewModelProvider() =
            EarnSummaryViewModel(
                    propertyRepository,
                    userRepository,
                    coBrandRepository,
                    configRepository,
                    featureFlagRepository,
                    contentResolver,
                    preference,
                    authManager,
                    brandInfo,
                    analytics
            )

    override fun setup() {
        mockkObject(StretchMessageUtils)
        mockkObject(EarnSummaryUtils)
        mockkStatic(MainApplication::class)
        MainApplication.instance = mainApplication
    }

    override fun tearDown() {
        unmockkObject(StretchMessageUtils)
        unmockkObject(EarnSummaryUtils)
        unmockkStatic(MainApplication::class)
        super.tearDown()
    }

    override fun setupViewModel() {
        super.setupViewModel()
        viewModel.init(
                "propertyCode",
                "brandCode"
        )
    }

    @Test
    fun `given back button is clicked when sending event then NavigateBackEvent is captured`() {
        // given
        setupInitialMocks()
        setupViewModel()

        // when
        viewModel.onCloseClicked()

        // then
        verifyEvent(EarnSummaryEvents.NavigateBackEvent)
    }

    @Test
    fun `given account acitivity button is clicked when sending event then NavigateToAccountAcitivty is captured`() {
        // given
        setupInitialMocks()
        setupViewModel()

        // when
        viewModel.onAccountActivityClicked()

        // then
        verifyEvent(EarnSummaryEvents.NavigateToAccountActivity)
    }

    @Test
    fun `given status summary is clicked when sending event then user is navigated to benefits with their current level`() {
        // given
        setupInitialMocks(
                userRewardsModel = defaultData<UserRewardsModel>().copy(
                        currentLevelType = "currentLevelType"
                )
        )
        setupViewModel()

        // when
        viewModel.onWhatYouEarningTileItemClicked(EarnSummaryTileItemType.STATUS_SUMMARY)

        // then
        verifyEvent(EarnSummaryEvents.NavigateToBenefits("currentLevelType"))
    }

    @Test
    fun `given enc summary is clicked and user sees renewal message when sending event then user is navigated to benefits with their current level`() {
        // given
        setupInitialMocks(
                userRewardsModel = defaultData<UserRewardsModel>().copy(
                        currentLevelType = "currentLevelType"

                )
        )

        every {
            StretchMessageUtils.getStretchMessagingType(
                    any(),
                    any(),
                    any(),
                    any(),
                    any()
            )
        } returns StretchMessageUtils.StretchMessageType.RENEWAL

        setupViewModel()

        // when
        viewModel.onWhatYouEarningTileItemClicked(EarnSummaryTileItemType.ENC_SUMMARY)

        // then
        verifyEvent(EarnSummaryEvents.NavigateToBenefits("currentLevelType"))
    }

    @Test
    fun `given enc summary is clicked and user sees achiever message when sending event then user is navigated to benefits with their next level`() {
        // given
        setupInitialMocks(
                userRewardsModel = defaultData<UserRewardsModel>().copy(
                        nextLevelTypeCode = "nextLevelTypeCode"
                )
        )

        every {
            StretchMessageUtils.getStretchMessagingType(
                    any(),
                    any(),
                    any(),
                    any(),
                    any()
            )
        } returns StretchMessageUtils.StretchMessageType.NEXT_LEVEL

        setupViewModel()

        // when
        viewModel.onWhatYouEarningTileItemClicked(EarnSummaryTileItemType.ENC_SUMMARY)

        // then
        verifyEvent(EarnSummaryEvents.NavigateToBenefits("nextLevelTypeCode"))
    }

    @Test
    fun `given viewModel is initialized when setting the member ribbon then the drawable matching their rewards level is set`() {
        // given
        setupInitialMocks(
                userRewardsModel = defaultData<UserRewardsModel>().copy(
                        currentLevelType = RewardLevelTypes.LevelType.SILVER_ACHIEVER_MEMBER
                )
        )

        // when
        setupViewModel()

        // then
        currentState.memberRibbonImageResourceId isEqualTo R.drawable.bg_earn_summary_member_level_silver_elite_10
    }

    @Test
    fun `given viewmodel is initialized when building what you earned header then copy is correct`() {
        // given
        setupInitialMocks()
        setupViewModel()

        // when
        val whatYouEarnedHeader = currentState.loyaltyEarningsListItems[TargetMbox.EARNING_SUMMARY_WHAT_YOU_EARNED_HEADER] as EarningSummaryWhatYouEarnedHeaderTileItem

        // then
        whatYouEarnedHeader.headerText isEqualTo R.string.EARN_SUMMARY_WHAT_YOU_EARNED
    }

    @Test
    fun `given viewmodel is initialized and tier status should be shown when building the tier status then the data is correct`() {
        // given
        setupInitialMocks(
                userRewardsModel = defaultData<UserRewardsModel>().copy(
                        currentLevelType = RewardLevelTypes.LevelType.SILVER_ACHIEVER_MEMBER,
                        currentLevelTypeDescription = "Silver"
                )
        )

        every {
            preference.getBoolean(any(), false)
        } returns true

        every {
            contentResolver.getString(
                    R.string.EARN_SUMMARY_ELITE_STATUS,
                    "Silver"
            )
        } returns "Silver Status"

        setupViewModel()

        // when
        val eliteStatusItem = currentState.loyaltyEarningsListItems[TargetMbox.EARNING_SUMMARY_EXPLORE_NEW_BENEFITS_ITEM] as EarningSummaryWhatYouEarnedTileItem

        // then
        with(eliteStatusItem) {
            tileIcon isEqualTo R.drawable.ic_ico_elitestatus_10
            tileIconTint isEqualTo R.color.icon_silver
            whatYouEarnedHeader isEqualTo "Silver Status"
            levelType isEqualTo RewardLevelTypes.LevelType.SILVER_ACHIEVER_MEMBER
            tileItemType isEqualTo EarnSummaryTileItemType.STATUS_SUMMARY
        }
    }

    @Test
    fun `given viewmodel is initialized and user did not earn a new tier when building the card this new status tile isnt shown`() {
        // given
        setupInitialMocks(
                userRewardsModel = defaultData<UserRewardsModel>().copy(
                        currentLevelType = RewardLevelTypes.LevelType.SILVER_ACHIEVER_MEMBER,
                        currentLevelTypeDescription = "Silver"
                ),
                storedTierLevel = ""
        )

        // when
        setupViewModel()

        // then
        currentState.loyaltyEarningsListItems.forEach {
            (it as? EarningSummaryWhatYouEarnedTileItem)?.tileItemType isNotEqualTo EarnSummaryTileItemType.STATUS_SUMMARY
        }
    }

    @Test
    fun `given viewModel is initialized and user is 2 nights from achiever when building the enc item then the data is correct`() {
        // given
        setupInitialMocks(
                userRewardsModel = defaultData<UserRewardsModel>().copy(
                        currentLevelType = RewardLevelTypes.LevelType.SILVER_ACHIEVER_MEMBER,
                        nextLevelTypeCode = RewardLevelTypes.LevelType.GOLD_ACHIEVER_MEMBER,
                        eliteNightsToAchieveNext = 2
                )
        )

        every {
            EarnSummaryUtils.getNumberOfEliteNightCredits(
                    any(),
                    any(),
                    any(),
                    any()
            )
        } returns 5

        every {
            StretchMessageUtils.getStretchMessagingType(
                    any(),
                    any(),
                    any(),
                    any(),
                    any()
            )
        } returns StretchMessageUtils.StretchMessageType.NEXT_LEVEL

        every {
            contentResolver.getString(
                    R.string.EARN_SUMMARY_ENC,
                    5
            )
        } returns "5 Elite Night Credits"

        every {
            contentResolver.getString(R.string.ABOUT_REWARDS_BENEFITS_REWARDS_GOLD_ELITE_MEMBER_TITLE_MI)
        } returns "Gold"
        every {
            contentResolver.getString(
                    R.string.EARN_SUMMARY_STRETCH_MESSAGE_ACHIEVER,
                    2,
                    "Gold"
            )
        } returns "You're 2 Nights Away From Gold Elite"

        // when
        setupViewModel()
        val encItem = currentState.loyaltyEarningsListItems[TargetMbox.EARNING_SUMMARY_ENC_ITEM - 1] as EarningSummaryWhatYouEarnedTileItem

        // then
        with(encItem) {
            tileIcon isEqualTo R.drawable.ic_enc_10
            tileIconTint isEqualTo R.color.icon_silver
            whatYouEarnedHeader isEqualTo "5 Elite Night Credits"
            whatYouEarnedCta isEqualTo "You're 2 Nights Away From Gold Elite"
            levelType isEqualTo RewardLevelTypes.LevelType.SILVER_ACHIEVER_MEMBER
            tileItemType isEqualTo EarnSummaryTileItemType.ENC_SUMMARY
        }
    }

    @Test
    fun `given viewModel is initialized and user is 2 nights from renewal when building the enc item then the data is correct`() {
        // given
        setupInitialMocks(
                userRewardsModel = defaultData<UserRewardsModel>().copy(
                        currentLevelType = RewardLevelTypes.LevelType.SILVER_ACHIEVER_MEMBER,
                        eliteNightsToRenewCurrent = 2
                )
        )

        every {
            EarnSummaryUtils.getNumberOfEliteNightCredits(
                    any(),
                    any(),
                    any(),
                    any()
            )
        } returns 5

        every {
            StretchMessageUtils.getStretchMessagingType(
                    any(),
                    any(),
                    any(),
                    any(),
                    any()
            )
        } returns StretchMessageUtils.StretchMessageType.RENEWAL

        every {
            contentResolver.getString(
                    R.string.EARN_SUMMARY_ENC,
                    5
            )
        } returns "5 Elite Night Credits"

        every {
            contentResolver.getString(
                    R.string.EARN_SUMMARY_STRETCH_MESSAGE_RENEWAL,
                    2
            )
        } returns "You're 2 Nights Away From Renewing"

        // when
        setupViewModel()
        val encItem = currentState.loyaltyEarningsListItems[TargetMbox.EARNING_SUMMARY_ENC_ITEM - 1] as EarningSummaryWhatYouEarnedTileItem

        // then
        with(encItem) {
            tileIcon isEqualTo R.drawable.ic_enc_10
            tileIconTint isEqualTo R.color.icon_silver
            whatYouEarnedHeader isEqualTo "5 Elite Night Credits"
            whatYouEarnedCta isEqualTo "You're 2 Nights Away From Renewing"
            levelType isEqualTo RewardLevelTypes.LevelType.SILVER_ACHIEVER_MEMBER
            tileItemType isEqualTo EarnSummaryTileItemType.ENC_SUMMARY
        }
    }

    @Test
    fun `given viewModel is initialized and user has no stretch message when building the enc item then the data is correct`() {
        // given
        setupInitialMocks(
                userRewardsModel = defaultData<UserRewardsModel>().copy(
                        currentLevelType = RewardLevelTypes.LevelType.SILVER_ACHIEVER_MEMBER,
                        eliteNightsToRenewCurrent = 2
                )
        )

        every {
            EarnSummaryUtils.getNumberOfEliteNightCredits(
                    any(),
                    any(),
                    any(),
                    any()
            )
        } returns 5

        every {
            StretchMessageUtils.getStretchMessagingType(
                    any(),
                    any(),
                    any(),
                    any(),
                    any()
            )
        } returns StretchMessageUtils.StretchMessageType.NONE

        every {
            contentResolver.getString(
                    R.string.EARN_SUMMARY_ENC,
                    5
            )
        } returns "5 Elite Night Credits"

        // when
        setupViewModel()
        val encItem = currentState.loyaltyEarningsListItems[TargetMbox.EARNING_SUMMARY_ENC_ITEM - 1] as EarningSummaryWhatYouEarnedTileItem

        // then
        with(encItem) {
            tileIcon isEqualTo R.drawable.ic_enc_10
            tileIconTint isEqualTo R.color.icon_silver
            whatYouEarnedHeader isEqualTo "5 Elite Night Credits"
            whatYouEarnedCta isEqualTo ""
            levelType isEqualTo RewardLevelTypes.LevelType.SILVER_ACHIEVER_MEMBER
            tileItemType isEqualTo EarnSummaryTileItemType.ENC_SUMMARY
        }
    }

    @Test
    fun `given user has a stay that earned 0 enc when building what you earned card the enc item is not shown`() {
        // given
        setupInitialMocks(
                userRewardsModel = defaultData<UserRewardsModel>().copy(
                        currentLevelType = RewardLevelTypes.LevelType.SILVER_ACHIEVER_MEMBER,
                        eliteNightsToRenewCurrent = 2
                )
        )

        every {
            EarnSummaryUtils.getNumberOfEliteNightCredits(
                    any(),
                    any(),
                    any(),
                    any()
            )
        } returns 0

        // when
        setupViewModel()

        // then
        currentState.loyaltyEarningsListItems.forEach {
            (it as? EarningSummaryWhatYouEarnedTileItem)?.tileItemType isNotEqualTo EarnSummaryTileItemType.ENC_SUMMARY
        }
    }

    @Test
    fun `given user earned bonus points but not extra points when building points item extra points item is empty`() {
        // given
        setupInitialMocks(
                userRewardsModel = defaultData<UserRewardsModel>().copy(
                        currentLevelType = RewardLevelTypes.LevelType.SILVER_ACHIEVER_MEMBER,
                        currentLevelTypeDescription = "Silver",
                        eliteNightsToRenewCurrent = 2
                ),
                userAccountActivityModel = defaultData<UserAccountActivityModel>().copy(
                        details = listOf(
                                defaultData<AccountActivityDetails>().copy(
                                        type = AccountActivityDetails.Type(
                                                code = AccountActivityDetails.ACTIVITY_TYPE_STAY
                                        ),
                                        _postDate = Calendar.getInstance().timeInMillis,
                                        pointsEarned = 1110,
                                        activity = AccountActivityDetails.LoyaltyActivity(
                                                isQualifyingActivity = true,
                                                baseEarning = 1000,
                                                eliteEarning = 100,
                                                actions = emptyList()
                                        )
                                )
                        )
                )
        )

        every {
            contentResolver.getString(
                    R.string.EARN_SUMMARY_POINTS,
                    1110
            )
        } returns "1110 Points"

        every {
            contentResolver.getString(
                    R.string.EARN_SUMMARY_BASE_POINTS,
                    1000
            )
        } returns "1000 Base Points"

        every {
            contentResolver.getString(
                    R.string.EARN_SUMMARY_ELITE_POINTS,
                    100,
                    "Silver"
            )
        } returns "100 Elite Points"

        setupViewModel()

        // when
        val list = currentState.loyaltyEarningsListItems
        // Minus one added because tier status will not be inflated inside this mock
        val pointsTileItem = (list[TargetMbox.EARNING_SUMMARY_POINTS_ITEM - 1] as EarningSummaryWhatYouEarnedTileItem)

        // then
        pointsTileItem.tileItemType isEqualTo EarnSummaryTileItemType.POINTS_SUMMARY
        pointsTileItem.tileIcon isEqualTo R.drawable.ic_earn_points_tile_icon
        pointsTileItem.tileIconTint isEqualTo R.color.icon_silver
        pointsTileItem.whatYouEarnedHeader isEqualTo "1110 Points"
        pointsTileItem.basePointsText isEqualTo "1000 Base Points"
        pointsTileItem.bonusPointsText isEqualTo "100 Elite Points"
        pointsTileItem.extraPointsText isEqualTo ""
        pointsTileItem.isDividerVisible isEqualTo false
    }

    @Suppress("LongMethod")
    @Test
    fun `given user earned bonus points and extra points when building points item all points items are shown`() {
        // given
        setupInitialMocks(
                userRewardsModel = defaultData<UserRewardsModel>().copy(
                        currentLevelType = RewardLevelTypes.LevelType.SILVER_ACHIEVER_MEMBER,
                        currentLevelTypeDescription = "Silver",
                        eliteNightsToRenewCurrent = 2
                ),
                userAccountActivityModel = defaultData<UserAccountActivityModel>().copy(
                        details = listOf(
                                defaultData<AccountActivityDetails>().copy(
                                        type = AccountActivityDetails.Type(
                                                code = AccountActivityDetails.ACTIVITY_TYPE_STAY
                                        ),
                                        _postDate = Calendar.getInstance().timeInMillis,
                                        pointsEarned = 1110,
                                        activity = AccountActivityDetails.LoyaltyActivity(
                                                isQualifyingActivity = true,
                                                baseEarning = 1000,
                                                eliteEarning = 100,
                                                extraEarning = 10,
                                                actions = emptyList()
                                        )
                                )
                        )
                )
        )

        every {
            contentResolver.getString(
                    R.string.EARN_SUMMARY_POINTS,
                    1110
            )
        } returns "1110 Points"

        every {
            contentResolver.getString(
                    R.string.EARN_SUMMARY_BASE_POINTS,
                    1000
            )
        } returns "1000 Base Points"

        every {
            contentResolver.getString(
                    R.string.EARN_SUMMARY_ELITE_POINTS,
                    100,
                    "Silver"
            )
        } returns "100 Elite Points"

        every {
            contentResolver.getString(
                    R.string.POINTS_EXTRA,
                    "+10"
            )
        } returns "10 Extra Points"

        setupViewModel()

        // when
        val list = currentState.loyaltyEarningsListItems
        // Minus one added because tier status will not be inflated inside this mock
        val pointsTileItem = (list[TargetMbox.EARNING_SUMMARY_POINTS_ITEM - 1] as EarningSummaryWhatYouEarnedTileItem)

        // then
        pointsTileItem.tileItemType isEqualTo EarnSummaryTileItemType.POINTS_SUMMARY
        pointsTileItem.tileIcon isEqualTo R.drawable.ic_earn_points_tile_icon
        pointsTileItem.tileIconTint isEqualTo R.color.icon_silver
        pointsTileItem.whatYouEarnedHeader isEqualTo "1110 Points"
        pointsTileItem.basePointsText isEqualTo "1000 Base Points"
        pointsTileItem.bonusPointsText isEqualTo "100 Elite Points"
        pointsTileItem.extraPointsText isEqualTo "10 Extra Points"
        pointsTileItem.isDividerVisible isEqualTo false
    }

    @Test
    fun `given user earned did not earn bonus points or extra points when building points item those points items are empty`() {
        // given
        setupInitialMocks(
                userRewardsModel = defaultData<UserRewardsModel>().copy(
                        currentLevelType = RewardLevelTypes.LevelType.SILVER_ACHIEVER_MEMBER,
                        currentLevelTypeDescription = "Silver",
                        eliteNightsToRenewCurrent = 2
                ),
                userAccountActivityModel = defaultData<UserAccountActivityModel>().copy(
                        details = listOf(
                                defaultData<AccountActivityDetails>().copy(
                                        type = AccountActivityDetails.Type(
                                                code = AccountActivityDetails.ACTIVITY_TYPE_STAY
                                        ),
                                        _postDate = Calendar.getInstance().timeInMillis,
                                        pointsEarned = 1110,
                                        activity = AccountActivityDetails.LoyaltyActivity(
                                                isQualifyingActivity = true,
                                                baseEarning = 1000,
                                                eliteEarning = 0,
                                                extraEarning = 0,
                                                actions = emptyList()
                                        )
                                )
                        )
                )
        )

        every {
            contentResolver.getString(
                    R.string.EARN_SUMMARY_POINTS,
                    1110
            )
        } returns "1110 Points"

        every {
            contentResolver.getString(
                    R.string.EARN_SUMMARY_BASE_POINTS,
                    1000
            )
        } returns "1000 Base Points"

        setupViewModel()

        // when
        val list = currentState.loyaltyEarningsListItems
        // Minus one added because tier status will not be inflated inside this mock
        val pointsTileItem = (list[TargetMbox.EARNING_SUMMARY_POINTS_ITEM - 1] as EarningSummaryWhatYouEarnedTileItem)

        // then
        pointsTileItem.tileItemType isEqualTo EarnSummaryTileItemType.POINTS_SUMMARY
        pointsTileItem.tileIcon isEqualTo R.drawable.ic_earn_points_tile_icon
        pointsTileItem.tileIconTint isEqualTo R.color.icon_silver
        pointsTileItem.whatYouEarnedHeader isEqualTo "1110 Points"
        pointsTileItem.basePointsText isEqualTo "1000 Base Points"
        pointsTileItem.bonusPointsText isEqualTo ""
        pointsTileItem.extraPointsText isEqualTo ""
        pointsTileItem.isDividerVisible isEqualTo false
    }

    @Test
    fun `given user is registered for promotion when building card then promotion disclaimer is shown`() {
        // Given
        setupInitialMocks(
                userRewardsModel = defaultData<UserRewardsModel>().copy(
                        currentLevelType = RewardLevelTypes.LevelType.SILVER_ACHIEVER_MEMBER
                )
        )

        every {
            preference.getString(
                    SharedPreferenceConstants.LoyaltyPrefs.Keys.REGISTERED_PROMOTION,
                    null
            )
        } returns "id"

        setupViewModel()

        // when
        val promotionDisclaimerItem = (currentState.loyaltyEarningsListItems[TargetMbox.EARNING_SUMMARY_PROMOTION_MESSAGE_ITEM - 3] as EarningSummaryPromotionDisclaimerTileItem)

        // then
        promotionDisclaimerItem.tileIcon isEqualTo R.drawable.ic_sparkle_trophy_10
        promotionDisclaimerItem.tileIconTint isEqualTo R.color.icon_silver
        promotionDisclaimerItem.cardTint isEqualTo R.color.silver_light
        promotionDisclaimerItem.cardStrokeColor isEqualTo R.color.silver_solid
        promotionDisclaimerItem.promotionDisclaimerText isEqualTo R.string.EARN_SUMMARY_PROMOTION_DISCLAIMER
    }

    @Test
    fun `given user is not registered for promotion when building card then promotion disclaimer is not shown`() {
        // given
        setupInitialMocks()

        every {
            preference.getString(
                    SharedPreferenceConstants.LoyaltyPrefs.Keys.REGISTERED_PROMOTION,
                    null
            )
        } returns null

        // when
        setupViewModel()

        // then
        currentState.loyaltyEarningsListItems.forEach {
            it::class isNotEqualTo EarningSummaryPromotionDisclaimerTileItem::class
        }
    }

    @Test
    fun `given brand shop is in config when building the shop section then correct data is pulled from config`() {
        // given
        every {
            contentResolver.getString(R.string.EARN_SUMMARY_SHOP_BRAND_EDITION_HEADER)
        } returns "shopHeader"

        every {
            contentResolver.getString(R.string.EARN_SUMMARY_SHOP_BRAND_EDITION_DESCRIPTION)
        } returns "shopDescription"

        setupInitialMocks(
                configModel = defaultData<ConfigModel>().copy(
                        earningSummaryBrandShops = listOf(
                                EarningSummaryBrandShops(
                                        brandCode = BrandConstants.BRAND_EB,
                                        shopUrl = "shopUrl",
                                        imageUrl = "imageUrl"
                                )
                        )
                ),
                propertyInfoModel = defaultData<PropertyInfoModel>().copy(
                        brandCode = BrandConstants.BRAND_EB
                )
        )

        // when
        setupViewModel()

        // then
        currentState.shopBrandImgUrl isEqualTo "imageUrl"
        currentState.shopBrandCtaUrl isEqualTo "shopUrl"
        currentState.shopBrandHeader isEqualTo "shopHeader"
        currentState.shopBrandDescription isEqualTo "shopDescription"
    }

    @Test
    fun `given brand shop is not in config when building the shop section then correct data is pulled from config`() {
        // given
        every {
            contentResolver.getString(R.string.EARN_SUMMARY_SHOP_BRAND_OTHER_HEADER)
        } returns "defaultShopHeader"

        every {
            contentResolver.getString(R.string.EARN_SUMMARY_SHOP_BRAND_OTHER_DESCRIPTION)
        } returns "defaultShopDescription"

        setupInitialMocks(
                configModel = defaultData<ConfigModel>().copy(
                        earningSummaryBrandShops = listOf(
                                EarningSummaryBrandShops(
                                        brandCode = "OTHER",
                                        shopUrl = "defaultShopUrl",
                                        imageUrl = "defaultImageUrl"
                                )
                        )
                )
        )

        // when
        setupViewModel()

        // then
        currentState.shopBrandImgUrl isEqualTo "defaultImageUrl"
        currentState.shopBrandCtaUrl isEqualTo "defaultShopUrl"
        currentState.shopBrandHeader isEqualTo "defaultShopHeader"
        currentState.shopBrandDescription isEqualTo "defaultShopDescription"
    }

    @Test
    fun `given viewmodel is initialized when getting property info then state variables are set correctly`() {
        // given
        setupInitialMocks(
                propertyInfoModel = defaultData<PropertyInfoModel>().copy(
                        propertyName = "propertyName",
                        fallbackPrimaryImageUrl = "defaultImageUrl",
                        brandCode = "brandCode",
                        propertyCode = "propertyCode",
                        hasUniqueLogo = true
                )
        )

        every {
            brandInfo.getBrandLogo(
                    "brandCode",
                    "propertyCode",
                    true
            )
        } returns 1

        // when
        setupViewModel()

        // then
        currentState.propertyName isEqualTo "propertyName"
        currentState.propertyImageUrl isEqualTo "defaultImageUrl"
        currentState.propertyBrandCode isEqualTo "brandCode"
        currentState.hotelLogoResId isEqualTo 1
        currentState.isPropertyLoading isEqualTo false
    }

    private fun setupInitialMocks(
            userRewardsModel: UserRewardsModel = defaultData<UserRewardsModel>(),
            userAccountActivityModel: UserAccountActivityModel =
                    defaultData<UserAccountActivityModel>().copy(
                            details = listOf(
                                    defaultData<AccountActivityDetails>().copy(
                                            type = AccountActivityDetails.Type(
                                                    code = AccountActivityDetails.ACTIVITY_TYPE_STAY
                                            ),
                                            _postDate = Calendar.getInstance().timeInMillis
                                    )
                            )
                    ),
            userInfoModel: UserInfoModel = defaultData<UserInfoModel>(),
            propertyInfoModel: PropertyInfoModel = defaultData<PropertyInfoModel>(),
            userPromotionsModel: UserPromotionsModel = defaultData<UserPromotionsModel>(),
            demModel: DEMModel = defaultData<DEMModel>(),
            configModel: ConfigModel = defaultData<ConfigModel>(),
            storedTierLevel: String = "storedTierLevel"
    ) {
        every {
            userRepository.rewards
        } returns mockCustomerModelStateSuccess(userRewardsModel)

        every {
            userRepository.userInfo
        } returns mockCustomerModelStateSuccess(userInfoModel)

        every {
            userRepository.accountActivity
        } returns mockCustomerModelStateSuccess(userAccountActivityModel)

        every {
            configRepository.config()
        } returns flowOf(
                configModel
        )

        every {
            preference.getString(any(), "storedTierLevel")
        } returns storedTierLevel

        coEvery {
            coBrandRepository.loadCoBrandContent(any())
        } returns LoadingState.Success(demModel)

        every {
            propertyRepository.getPropertyInformation("propertyCode")
        } returns mockModelStateSuccess(propertyInfoModel)

        every {
            userRepository.promotions
        } returns mockCustomerModelStateSuccess(userPromotionsModel)
    }
}
