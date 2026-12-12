package com.marriott.mrt.v10.features.loyalty.sub_features.account_hub.earn_summary

import android.content.Context
import android.content.SharedPreferences
import com.marriott.mrt.MainApplication
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.extensions.isDarkModeEnabled
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.core_test.DataDefaults.defaultData
import com.marriott.mrt.core_test.MarriottBaseViewModelTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.v10.core.locale.LocaleManager
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModel
import com.marriott.mrt.v10.core.persistence.models.config.EarningSummaryBrandShops
import com.marriott.mrt.v10.core.persistence.models.user.AccountActivityDetails
import com.marriott.mrt.v10.core.persistence.models.user.AccountActivityDetails.LoyaltyActivity
import com.marriott.mrt.v10.core.persistence.models.user.UserAccountActivityModel
import com.marriott.mrt.v10.core.persistence.models.user.UserAddressModel
import com.marriott.mrt.v10.core.persistence.models.user.UserInfoModel
import com.marriott.mrt.v10.core.persistence.models.user.UserRewardsModel
import com.marriott.mrt.v10.core.repositories.cobrand.CoBrandRepository
import com.marriott.mrt.v10.core.repositories.config.ConfigRepository
import com.marriott.mrt.v10.core.repositories.dem.DEMParameter
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.repositories.properties.PropertyRepository
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.util.RewardLevelTypes.LevelCode
import com.marriott.mrt.v10.core.util.RewardLevelTypes.LevelType
import com.marriott.mrt.v10.features.loyalty.account_hub.earn_summary.view_model.EarnSummaryAnalytics
import com.marriott.mrt.v10.features.loyalty.account_hub.earn_summary.view_model.EarnSummaryEvents
import com.marriott.mrt.v10.features.loyalty.account_hub.earn_summary.view_model.EarnSummaryViewModel
import com.marriott.mrt.v10.features.loyalty.account_hub.earn_summary.view_model.EarnSummaryViewState
import com.marriott.mrt.v10.model.property.PropertyInfoModel
import com.marriott.mrt.v10.ui.common.brands.BrandInfo
import com.marriott.mrt.v10.utils.mockCustomerModelStateError
import com.marriott.mrt.v10.utils.mockCustomerModelStateSuccess
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.mockkStatic
import io.mockk.unmockkAll
import io.mockk.unmockkObject
import kotlinx.coroutines.flow.flowOf
import org.junit.Test

class EarnSummaryViewModelTest :
    MarriottBaseViewModelTest<EarnSummaryViewState, EarnSummaryEvents, EarnSummaryViewModel>() {

    private val propertyRepository: PropertyRepository = mockk(relaxed = true)
    private val userRepository: UserRepository = mockk(relaxed = true)
    private val coBrandRepository: CoBrandRepository = mockk(relaxed = true)
    private val configRepository: ConfigRepository = mockk(relaxed = true)
    private val featureFlagRepository: FeatureFlagRepository = mockk(relaxed = true)
    private val authManager: AuthManager = mockk(relaxed = true)
    private val contentResolver: MRTContentResolver = mockk(relaxed = true)
    private val sharedPrefs: SharedPreferences = mockk(relaxed = true)
    private val brandInfo: BrandInfo = mockk(relaxed = true)
    private val analytics: EarnSummaryAnalytics = mockk(relaxed = true)

    override fun viewModelProvider() = EarnSummaryViewModel(
            propertyRepository = propertyRepository,
            userRepository = userRepository,
            coBrandRepository = coBrandRepository,
            mrtContentResolver = contentResolver,
            featureFlagRepository = featureFlagRepository,
            sharedPrefs = sharedPrefs,
            brandInfo = brandInfo,
            authManager = authManager,
            configRepository = configRepository,
            analytics = analytics
    )

    override fun setup() {
        super.setup()
        mockkObject(LocaleManager.Companion)
        mockkObject(DEMParameter.Companion.Application)
        mockLocaleManager()
        setupUserDataMocks()
        setupAccountActivityMocks()
        setupConfigModelMocks()
        mockPropertyInfo()
        mockDEMInfo()
        mockDarkMode()
    }

    override fun tearDown() {
        unmockkAll()
        unmockkObject(LocaleManager.Companion)
        unmockkObject(DEMParameter.Companion.Application)
        super.tearDown()
    }

    @Test
    fun `given viewModel is initialized when on close clicked then verify NavigateBackEvent event is triggered`() {
        // given
        setupViewModel()

        // when
        viewModel.onCloseClicked()

        // then
        verifyEvent(EarnSummaryEvents.NavigateBackEvent)
    }

//    @Test
//    fun `given viewModel is initialized when on Current Tier Benefits Status clicked then verify NavigateToBenefits event is triggered`() {
//        // given
//        setupViewModel()
//
//        // when
//        viewModel.onWhatYouEarningTileItemClicked(EarnSummaryTileItemType.STATUS_SUMMARY)
//
//        // then
//        verifyEvent(
//                EarnSummaryEvents.NavigateToBenefits(LevelType.BASIC_MRD_MEMBER)
//        )
//    }
//
//    @Test
//    fun `given viewModel is initialized when on Next Tier Benefits Status clicked then verify NavigateToBenefits event is triggered`() {
//        // given
//        setupViewModel()
//
//        // when
//        viewModel.onWhatYouEarningTileItemClicked(EarnSummaryTileItemType.ENC_SUMMARY)
//
//        // then
//        verifyEvent(
//                EarnSummaryEvents.NavigateToBenefits(LevelType.BASIC_MRD_MEMBER)
//        )
//    }

    @Test
    fun `given viewModel is initialized when on Account Activity clicked then verify NavigateToBenefits event is triggered`() {
        // given
        every {
            userRepository.accountActivity
        } returns mockCustomerModelStateError()
        setupViewModel()
        viewModel.init("NYCMQ", "WI")

        // when
        viewModel.onAccountActivityClicked()

        // then
        verifyEvent(
                EarnSummaryEvents.NavigateToAccountActivity
        )
    }

    @Test
    fun `given viewModel is initialized when on Shop Brand Tile clicked then verify NavigateToWebView event is triggered`() {
        // given
        setupViewModel()
        viewModel.init("NYCMQ", "WI")

        // when
        viewModel.onShopBrandClicked()

        // then
        verifyEvent(
                EarnSummaryEvents.NavigateToWebView(currentState.shopBrandCtaUrl)
        )
    }

    @Test
    fun `given viewModel is initialized when property info is set then verify the property name is Marriott Hotel`() {
        // given
        setupViewModel()

        // when
        viewModel.init("NYCMQ", "WI")

        // then
        currentState.propertyName isEqualTo "Marriott Hotel"

    }

    @Test
    fun `given viewModel is initialized when property info is set then verify the property image url is imageURL`() {
        // given
        setupViewModel()

        // when
        viewModel.init("NYCMQ", "WI")

        // then
        currentState.propertyImageUrl isEqualTo "imageURL"

    }

    @Test
    fun `given viewModel is initialized when property info is set then verify the brand code is ABC`() {
        // given
        setupViewModel()

        // when
        viewModel.init("NYCMQ", "WI")

        // then
        currentState.propertyBrandCode isEqualTo "WI"
    }

    @Test
    fun `given viewModel is initialized when property info is set then verify brand logo is ZERO`() {
        // given
        setupViewModel()

        // when
        viewModel.init("NYCMQ", "WI")
        // then
        currentState.hotelLogoResId isEqualTo 0
    }

    @Test
    fun `given brandCode is OTHER when setup viewModel then verify shopBrandCtaUrl is other_shopUrl`() {
        // given
        setupConfigModelMocks(
                brandCode = "OTHER",
                shopUrl = "other_shopUrl"
        )
        // when
        setupViewModel()
        viewModel.init("NYCMQ", "WI")

        // then
        currentState.shopBrandCtaUrl isEqualTo "other_shopUrl"
    }

    @Test
    fun `given brandCode is WI when setup viewModel then verify shopUrl is WI_ShopUrl`() {
        // given
        setupConfigModelMocks(
                brandCode = "WI",
                shopUrl = "WI_ShopUrl"
        )
        // when
        setupViewModel()
        viewModel.init("NYCMQ", "WI")

        // then
        currentState.shopBrandCtaUrl isEqualTo "WI_ShopUrl"
    }

//    @Test
//    fun `given user current level code GOLD when setup viewModel then verify eliteBonusPoints is not NULL`() {
//        // given
//        setupAccountActivityMocks(
//                brandCode = "WI"
//        )
//        setupUserDataMocks(
//                currentLevelCode = LevelCode.GOLD,
//                currentLevelType = LevelType.AMBASSADOR_ACHIEVER_MEMBER
//        )
//        setupEliteBonusPointMessageMocks()
//
//        // when
//        setupViewModel()
//        viewModel.init("NYCMQ", "WI")
//
//        // then
//        (currentState.loyaltyEarningsListItems.get(TargetMbox.EARNING_SUMMARY_ENC_ITEM) as EarningSummaryWhatYouEarnedTileItem).bonusPointsText isEqualTo "+10 Ambassador Elite Bonus Points"
//    }

//    @Test
//    fun `given dem list data when setup viewModel then verify loyaltyEarningsMboxList is list of AccountHubDemMboxTileItem`() {
//        // given
//        coEvery {
//            demContentRepository.fetchDynamicContent(
//                    targetKey = any(),
//                    cachePolicy = any(),
//                    targetExpPolicy = any()
//            )
//        } returns flowOf(
//                LoadingState.Success(
//                        DataDefaults.defaultDataList<DEMModel>(1) { _, demModel ->
//                            demModel.copy(
//                                    adobeTargetKey = "key",
//                                    demContentList = DataDefaults.defaultDataList<DEMContent>(
//                                            1
//                                    ) { _, content ->
//                                        content.copy(headLineText = "headline", imageUrl = "imgUrl")
//                                    }.toMutableList()
//                            )
//                        }
//                )
//        )
//
//        // when
//        setupViewModel()
//        viewModel.init("NYCMQ", "WI")
//
//        // then
//        (currentState.loyaltyEarningsListItems.get(TargetMbox.EARNING_SUMMARY_COBRAND_ITEM) as AccountHubDemMboxTileItem).mboxText isEqualTo "headline"
//    }

//    @Test
//    fun `given StretchMessageType is RENEWAL when setup viewModel then verify nightsAwayStretchMessage is You're Only 4 Nights Away from Renewing`() {
//        // given
//        setupUserDataMocks(
//                currentLevelCode = LevelCode.SILVER,
//                currentLevelType = LevelType.SILVER_LIFETIME_MEMBER
//        )
//        every {
//            contentResolver.getString(
//                    R.string.STRETCH_MESSAGE_RENEWAL_DESCRIPTION,
//                    any<Int>()
//            )
//        } returns "You're Only 4 Nights Away from Renewing"
//
//        // when
//        setupViewModel()
//        viewModel.init("NYCMQ", "WI")
//
//        // then
//        (currentState.loyaltyEarningsListItems.get(TargetMbox.EARNING_SUMMARY_ENC_ITEM) as EarningSummaryWhatYouEarnedTileItem).whatYouEarnedCta isEqualTo "You're Only 4 Nights Away from Renewing"
//    }

//    @Test
//    fun `given StretchMessageType is NEXT_LEVEL when setup viewModel then verify nightsAwayStretchMessage is You're Only 4 Nights Away from Ambassador Elite`() {
//        // given
//        setupUserDataMocks(
//                currentLevelType = LevelType.GOLD_LIFETIME_MEMBER,
//                eliteLifeTimeLevel = LevelType.GOLD_LIFETIME_MEMBER
//        )
//        setupNextLevelStretchMessageMocks()
//
//        // when
//        setupViewModel()
//        viewModel.init("NYCMQ", "WI")
//
//        // then
//        (currentState.loyaltyEarningsListItems.get(TargetMbox.EARNING_SUMMARY_ENC_ITEM) as EarningSummaryWhatYouEarnedTileItem).whatYouEarnedCta isEqualTo "You're Only 4 Nights Away from Gold Elite"
//    }
//
//    @Test
//    fun `given StretchMessageType is NONE when setup viewModel then verify nightsAwayStretchMessage is EMPTY`() {
//        // given
//        setupUserDataMocks(
//                currentLevelCode = LevelCode.PLATINUM,
//                currentLevelType = LevelType.AMBASSADOR_ACHIEVER_MEMBER
//        )
//
//        // when
//        setupViewModel()
//        viewModel.init("NYCMQ", "WI")
//
//        // then
//        (currentState.loyaltyEarningsListItems.get(TargetMbox.EARNING_SUMMARY_ENC_ITEM) as EarningSummaryWhatYouEarnedTileItem).whatYouEarnedCta isEqualTo ""
//    }

    private fun mockDarkMode(darkModeFf: Boolean = false) {
        mockkObject(MainApplication)
        val mockedApp = mockk<MainApplication>(relaxed = true)
        val mockedContext = mockk<Context>(relaxed = true)
        every { MainApplication.instance } returns mockedApp
        every { mockedApp.applicationContext } returns mockedContext
        mockkStatic(Context::isDarkModeEnabled)
        every { mockedContext.isDarkModeEnabled() } returns darkModeFf
    }

    private fun mockDEMInfo() {
        coEvery {
            coBrandRepository.loadCoBrandContent(any())
        } returns LoadingState.Error()
    }

    private fun mockLocaleManager() {
        val localeManager = mockk<LocaleManager>(relaxed = true)
        every { LocaleManager.INSTANCE } returns localeManager
        every { localeManager.getApplicationLocale() } returns LocaleManager.US
    }

//    private fun setupNextLevelStretchMessageMocks() {
//        every {
//            contentResolver.getString(
//                    R.string.STRETCH_MESSAGE_NIGHTS_TO_NEXT_LEVEL
//            )
//        } returns "You're Only 4 Nights Away from Gold Elite"
//
//        mockNameForCurrentRewardsLevel(LevelType.GOLD_LIFETIME_MEMBER)
//
//        every {
//            contentResolver.getString(
//                    R.string.STRETCH_MESSAGE_NIGHTS_TO_NEXT_LEVEL, any<Int>(), any()
//            )
//        } returns "You're Only 4 Nights Away from Gold Elite"
//    }
//
//    private fun setupEliteBonusPointMessageMocks() {
//        every {
//            contentResolver.getString(
//                    R.string.ABOUT_REWARDS_BENEFITS_REWARDS_PLATINUM_PREMIER_ELITE_AMBASSADOR_MEMBER_TITLE_MI
//            )
//        } returns "Ambassador Elite"
//
//        mockNameForCurrentRewardsLevel(LevelType.AMBASSADOR_ACHIEVER_MEMBER)
//
//        every {
//            contentResolver.getString(R.string.EARN_SUMMARY_ELITE_POINTS, any(), any())
//        } returns "+10 Ambassador Elite Bonus Points"
//    }

//    private fun mockNameForCurrentRewardsLevel(levelType: String) {
//        every {
//            RewardLevelTypes.getNameForCurrentRewardsLevel(
//                    contentResolver,
//                    levelType
//            )
//        } returns "Ambassador Elite"
//    }

    private fun setupConfigModelMocks(
            configModel: ConfigModel? = null,
            brandCode: String = "WI",
            shopUrl: String = "shopUrl"
    ) {
        coEvery {
            configRepository.config()
        } returns flowOf(
                configModel ?: defaultData<ConfigModel>().copy(
                        earningSummaryBrandShops = listOf(
                                EarningSummaryBrandShops(
                                        brandCode = brandCode,
                                        shopUrl = shopUrl,
                                        imageUrl = "https://www.marriottdac.com/assetdetails.html/content/dam/marriott-digital/bonvoy/global/en_us/photo/other/unlimited/assets/bonvoy-westin-westin-tea-s-18804-29794.jpg"
                                )
                        )
                )
        )
    }

    private fun setupUserDataMocks(
            currentLevelType: String = LevelType.BASIC_MRD_MEMBER,
            nextLevelType: String = LevelType.BASIC_MRD_MEMBER,
            currentLevelCode: String = LevelCode.BASIC,
            eliteNightsToRenewCurrent: Int = 4,
            eliteNightsToAchieveNext: Int = 2,
            eliteLifeTimeLevel: String = "Lifetime Silver Elite"
    ) {
        coEvery {
            userRepository.userInfo
        } returns mockCustomerModelStateSuccess(
                defaultData<UserInfoModel>().copy(
                        addresses = listOf(
                                UserAddressModel(
                                        addressCode = "",
                                        state = "State",
                                        city = "City",
                                        isMailingAddress = true,
                                        isPrimaryAddress = true,
                                        addressType = "Type",
                                        addressLine1 = "Line1"
                                )
                        )
                )
        )

        every {
            userRepository.rewards
        } returns mockCustomerModelStateSuccess(
                defaultData<UserRewardsModel>().copy(
                        altCustomerId = "customerId",
                        currentLevelType = currentLevelType,
                        nextLevelTypeCode = nextLevelType,
                        currentLevelCode = currentLevelCode,
                        eliteNightsToRenewCurrent = eliteNightsToRenewCurrent,
                        eliteNightsToAchieveNext = eliteNightsToAchieveNext,
                        eliteLifeTimeLevel = eliteLifeTimeLevel
                )
        )
    }

    private fun mockPropertyInfo() {
        coEvery {
            propertyRepository.getPropertyInformation("NYCMQ").observe(any(), any())
        } returns flowOf(
                LoadingState.Success(
                        buildPropertyInfoModel()
                )
        )
        every {
            brandInfo.getBrandLogo(
                    buildPropertyInfoModel().brandCode, buildPropertyInfoModel().propertyCode,
                    buildPropertyInfoModel().hasUniqueLogo
            )
        } returns 0
    }

    private fun setupAccountActivityMocks(
            brandCode: String = "WI"
    ) {
        every {
            userRepository.accountActivity
        } returns mockCustomerModelStateSuccess(
                defaultData<UserAccountActivityModel>().copy(
                        details = listOf(
                                AccountActivityDetails(
                                        _startDate = 0L,
                                        _endDate = 0L,
                                        _postDate = 0L,
                                        propertyId = brandCode,
                                        type = AccountActivityDetails.Type().copy(
                                                AccountActivityDetails.ACTIVITY_TYPE_STAY
                                        ),
                                        activity = LoyaltyActivity(
                                                eliteEarning = 10,
                                                actions = emptyList(),
                                                isQualifyingActivity = false
                                        )
                                )
                        )
                )
        )
    }

    private fun buildPropertyInfoModel() = defaultData<PropertyInfoModel>().copy(
            propertyCode = "NYCMQ",
            propertyName = "Marriott Hotel",
            fallbackPrimaryImageUrl = "imageURL",
            brandCode = "WI",
            hasUniqueLogo = false
    )
}
