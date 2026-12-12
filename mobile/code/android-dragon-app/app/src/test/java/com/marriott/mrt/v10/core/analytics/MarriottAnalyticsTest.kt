package com.marriott.mrt.v10.core.analytics

import com.adobe.marketing.mobile.Edge
import com.adobe.marketing.mobile.edge.identity.Identity
import com.marriott.mrt.MainApplication
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.util.AJOBlock
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.core_test.DataDefaults
import com.marriott.mrt.core_test.MarriottBaseTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.v10.core.branch.BranchSDKManager
import com.marriott.mrt.v10.core.persistence.models.user.UserAddressModel
import com.marriott.mrt.v10.core.persistence.models.user.UserInfoModel
import com.marriott.mrt.v10.core.persistence.models.user.UserRewardsModel
import com.marriott.mrt.v10.core.persistence.models.user.daysSinceJoiningFromZero
import com.marriott.mrt.v10.core.repositories.MRTCustomerModelState
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.util.BiometricUtil
import com.marriott.mrt.v10.core.util.RewardLevelTypes
import com.marriott.mrt.v10.features.home.view_model.adapter_model.HomeHeroActions
import com.marriott.mrt.v10.features.home.view_model.adapter_model.HomeHeroTileItem
import io.branch.referral.util.BRANCH_STANDARD_EVENT
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.mockkStatic
import io.mockk.unmockkObject
import io.mockk.unmockkStatic
import io.mockk.verify
import kotlinx.coroutines.flow.flowOf
import org.junit.Test
import java.util.Locale

class MarriottAnalyticsTest : MarriottBaseTest() {

    //mock auth manager
    private val authManager = mockk<AuthManager>(relaxed = true)

    //Mock [UserRepository]
    private val userRepository = mockk<UserRepository>(relaxed = true)

    //Mock BiometricUtil
    private val biometricUtil = mockk<BiometricUtil>(relaxed = true)

    // Mock AnalyticsBatcher
    private val analyticsBatcher = mockk<AnalyticsBatcher>(relaxed = true)

    //Mock Branch SDK Manager
    private val branchSDKManager = mockk<BranchSDKManager>(relaxed = true)

    override fun setup() {
        super.setup()
        mockkObject(MainApplication)
        every { MainApplication.instance.featureFlagRepository } returns mockk<FeatureFlagRepository>(
                relaxed = true
        )
        coEvery { MainApplication.instance.featureFlagRepository.isFlagEnabledFlow(any()) } answers {
            flowOf(true)
        }
    }

    @Test
    fun `Test init when user is not signed in`() {
        val customerId = ""
        // Mock authManager.customerIdFlow
        every { authManager.customerIdFlow } returns flowOf(customerId)
        // Mock BiometricUtil.isBiometricEnabled
        every { biometricUtil.isBiometricEnabled() } returns true
        // Prepare GlobalContextDataMap matching the expected values
        val expectedGlobalContextData = mutableMapOf<String, Any>().globalData()
        // Create MarriottAnalytics object
        val marriottAnalytics = MarriottAnalytics(
                authManager = authManager,
                userRepository = userRepository,
                biometricUtil = biometricUtil,
                analyticsBatcher = analyticsBatcher,
                applicationScope = testScope,
                branchSDKManager = branchSDKManager
        )
        // Check if the globalContextData is as expected
        marriottAnalytics.globalContextData isEqualTo expectedGlobalContextData
    }

    @Test
    fun `Test init when user is signed in`() {
        val customerId = "123456789"
        val rewardsNumber = "123456789"
        // Create object UserInfoModel with dummy values
        val userModel = DataDefaults.defaultData(UserInfoModel::class).copy(
                customerId = customerId,
                addresses = emptyList(),
                isNotificationSubscribed = false,
                isSubscribedForOffer = false
        )
        val userRewardsModel = DataDefaults.defaultData(UserRewardsModel::class)
                .copy(
                        rewardsNumber = rewardsNumber,
                        currentLevelCode = "R",
                        enrollmentDate = "2024-10-23",
                        availablePoints = 100
                )
        every { authManager.customerIdFlow } returns flowOf(customerId)
        // Mock userRepository.userInfo.observe
        val customerModelStateUserInfoModel = mockk<MRTCustomerModelState<UserInfoModel>>()
        every { userRepository.userInfo } returns customerModelStateUserInfoModel
        every { customerModelStateUserInfoModel.observe(any(), any()) } returns flowOf(
                LoadingState.Success(userModel)
        )
        // Mock  userRepository.rewards
        val customerModelStateUserRewardsModel = mockk<MRTCustomerModelState<UserRewardsModel>>()
        every { userRepository.rewards } returns customerModelStateUserRewardsModel
        every { customerModelStateUserRewardsModel.observe(any(), any()) } returns flowOf(
                LoadingState.Success(userRewardsModel)
        )
        every { biometricUtil.isBiometricEnabled() } returns true
        // Prepare GlobalContextDataMap matching the expected values
        val expectedGlobalContextData = mutableMapOf<String, Any>().globalData(
                MarriottAnalyticsConstants.Common.Value.LOGIN_STATUS_AUTHENTICATED
        )
        expectedGlobalContextData[MarriottAnalyticsConstants.Common.Key.REWARDS_CUSTOMER_ID] =
                customerId
        expectedGlobalContextData[MarriottAnalyticsConstants.Common.Key.REWARDS_ACCOUNT_NUMBER] =
                customerId
        expectedGlobalContextData[MarriottAnalyticsConstants.Common.Key.REWARDS_MEMBER_LEVEL] =
                MarriottAnalyticsConstants.Common.Value.PROGRAM_MARRIOTT + ":" +
                        RewardLevelTypes.LevelDescription.BASIC
        userRewardsModel.enrollmentDate?.let { enrollmentDate ->
            expectedGlobalContextData[MarriottAnalyticsConstants.Common.Key.ACCOUNT_CREATED_DATE] =
                    enrollmentDate
        }
        expectedGlobalContextData[MarriottAnalyticsConstants.Common.Key.ACCOUNT_AGE] =
                userRewardsModel.daysSinceJoiningFromZero().toString()
        expectedGlobalContextData[MarriottAnalyticsConstants.Common.Key.POINTS_BALANCE] =
                userRewardsModel.availablePoints.toString()

        // Create MarriottAnalytics object
        val marriottAnalytics = MarriottAnalytics(
                authManager = authManager,
                userRepository = userRepository,
                biometricUtil = biometricUtil,
                analyticsBatcher = analyticsBatcher,
                applicationScope = testScope,
                branchSDKManager = branchSDKManager
        )
        // Check if the globalContextData is as expected
        marriottAnalytics.globalContextData isEqualTo expectedGlobalContextData
    }

    @Test
    fun `Test init when user is signed in and user address is in file`() {
        val customerId = "123456789"
        val rewardsNumber = "123456789"
        // Create object UserInfoModel with dummy values
        val userModel = buildUserInfoModel()
        val userRewardsModel = DataDefaults.defaultData(UserRewardsModel::class)
                .copy(
                        rewardsNumber = rewardsNumber,
                        currentLevelCode = "R",
                        enrollmentDate = "2024-10-23",
                        availablePoints = 100
                )
        every { authManager.customerIdFlow } returns flowOf(customerId)
        // Mock userRepository.userInfo.observe
        val customerModelStateUserInfoModel = mockk<MRTCustomerModelState<UserInfoModel>>()
        every { userRepository.userInfo } returns customerModelStateUserInfoModel
        every { customerModelStateUserInfoModel.observe(any(), any()) } returns flowOf(
                LoadingState.Success(userModel)
        )
        // Mock  userRepository.rewards
        val customerModelStateUserRewardsModel = mockk<MRTCustomerModelState<UserRewardsModel>>()
        every { userRepository.rewards } returns customerModelStateUserRewardsModel
        every { customerModelStateUserRewardsModel.observe(any(), any()) } returns flowOf(
                LoadingState.Success(userRewardsModel)
        )
        every { biometricUtil.isBiometricEnabled() } returns true
        // Prepare GlobalContextDataMap matching the expected values
        val expectedGlobalContextData = mutableMapOf<String, Any>().globalData(
                MarriottAnalyticsConstants.Common.Value.LOGIN_STATUS_AUTHENTICATED
        )
        expectedGlobalContextData[MarriottAnalyticsConstants.Common.Key.REWARDS_CUSTOMER_ID] =
                customerId
        expectedGlobalContextData[MarriottAnalyticsConstants.Common.Key.REWARDS_ACCOUNT_NUMBER] =
                customerId
        expectedGlobalContextData[MarriottAnalyticsConstants.Common.Key.REWARDS_MEMBER_LEVEL] =
                MarriottAnalyticsConstants.Common.Value.PROGRAM_MARRIOTT + ":" +
                        RewardLevelTypes.LevelDescription.BASIC
        expectedGlobalContextData[MarriottAnalyticsConstants.Common.Key.MEMBER_COUNTRY] = "US"
        expectedGlobalContextData[MarriottAnalyticsConstants.Common.Key.MEMBER_STATE] = "MD"
        userRewardsModel.enrollmentDate?.let { enrollmentDate ->
            expectedGlobalContextData[MarriottAnalyticsConstants.Common.Key.ACCOUNT_CREATED_DATE] =
                    enrollmentDate
        }
        expectedGlobalContextData[MarriottAnalyticsConstants.Common.Key.ACCOUNT_AGE] =
                userRewardsModel.daysSinceJoiningFromZero().toString()
        expectedGlobalContextData[MarriottAnalyticsConstants.Common.Key.POINTS_BALANCE] =
                userRewardsModel.availablePoints.toString()
        // Create MarriottAnalytics object
        val marriottAnalytics = MarriottAnalytics(
                authManager = authManager,
                userRepository = userRepository,
                biometricUtil = biometricUtil,
                analyticsBatcher = analyticsBatcher,
                applicationScope = testScope,
                branchSDKManager = branchSDKManager
        )
        // Check if the globalContextData is as expected
        marriottAnalytics.globalContextData isEqualTo expectedGlobalContextData
    }

    @Test
    fun `Test trackState method`() {
        val customerId = ""
        val pageName = "test"
        val uri = "http://www.marriott.com"
        val linkDescription = "linkDescription"
        val product = "product"
        val dynamicContent = "dynamicContent"
        val layoutHint = "layoutHint"
        val flexibleLineupAnalyticsCategory = "flexibleLineupAnalyticsCategory"
        val baseAnalytics = mockk<BaseAnalytics>()
        every { baseAnalytics.addDEMTileForImpressions(any(), any()) } returns Unit
        every { authManager.customerIdFlow } returns flowOf(customerId)
        every { biometricUtil.isBiometricEnabled() } returns true
        val expectedData = createExpectedDataForTrackStateMethod(
                pageName,
                uri,
                linkDescription,
                product,
                dynamicContent,
                layoutHint,
                flexibleLineupAnalyticsCategory
        )
        val marriottAnalytics = MarriottAnalytics(
                authManager = authManager,
                userRepository = userRepository,
                biometricUtil = biometricUtil,
                analyticsBatcher = analyticsBatcher,
                applicationScope = testScope,
                branchSDKManager = branchSDKManager
        )
        val state = AnalyticsEvent.State(pageName)
        state.uri(uri, linkDescription)
        state.products(product)
        state.demImpressions(
                dynamicContent = dynamicContent,
                items = listOf(
                        createMockHomeHeroTileItemObject(
                                layoutHint,
                                flexibleLineupAnalyticsCategory,
                                baseAnalytics
                        )
                )
        )
        state.singleTrackKey = "singleTrackKey"
        marriottAnalytics.trackState(state)
        marriottAnalytics.currentPageLoaded isEqualTo pageName
        state.contextData isEqualTo expectedData
        verify { analyticsBatcher.track(state) }
    }

    private fun createMockHomeHeroTileItemObject(
            layoutHint: String,
            flexibleLineupAnalyticsCategory: String,
            baseAnalytics: BaseAnalytics
    ) =
            HomeHeroTileItem(
                    adobeTargetKey = "adobeTargetKey",
                    category = "category",
                    metaTags = "metaTags",
                    headlineText = "headlineText",
                    callToActionText = "callToActionText",
                    callToActionText2 = "callToActionText2",
                    destinationUrl = "destinationUrl",
                    destinationUrl2 = "destinationUrl2",
                    imageUrl = "imageUrl",
                    analyticsName = "analyticsName",
                    layoutHint = layoutHint,
                    flexibleLineupAnalyticsCategory = flexibleLineupAnalyticsCategory,
                    categorySearchList = emptyList(),
                    heroAction = mockk<HomeHeroActions>(),
                    callToActionImageName2 = "callToActionImage2",
                    analytics = baseAnalytics,
                    event = { _ -> }
            )

    private fun MutableMap<String, Any>.globalData(
            loginStatus: String = MarriottAnalyticsConstants.Common.Value.LOGIN_STATUS_UNAUTHENTICATED
    ) = apply {
        this[MarriottAnalyticsConstants.Common.Key.MARRIOTT_WEBSITES] =
                MarriottAnalyticsConstants.Common.Value.PLATFORM_ANDROID + Locale.getDefault().country.uppercase()
        this[MarriottAnalyticsConstants.Common.Key.LOGIN_STATUS] = loginStatus
        this[MarriottAnalyticsConstants.Common.Key.SETTINGS_PREFERENCES] =
                MarriottAnalyticsConstants.Common.Value
                        .settingsGlobalEvents("Y", "N", "N", "N")
        this[MarriottAnalyticsConstants.Common.Key.CONTEXT_DATA_EDGE] =
                MarriottAnalyticsConstants.Common.Value.EDGE_BRIDGE_ENABLE
    }

    private fun createExpectedDataForTrackStateMethod(
            pageName: String,
            uri: String,
            linkDescription: String,
            product: String,
            dynamicContent: String,
            layoutHint: String,
            flexibleLineupAnalyticsCategory: String
    ): MutableMap<String, Any> {
        val expectedData = mutableMapOf<String, Any>().globalData()
        expectedData[MarriottAnalyticsConstants.Common.Key.PAGE_NAME] = pageName
        expectedData[MarriottAnalyticsConstants.Common.Key.URI] =
                MarriottAnalyticsConstants.Common.Value.uri(pageName, uri, linkDescription)
        expectedData[MarriottAnalyticsConstants.Common.Key.LINK_CLICKS] =
                MarriottAnalyticsConstants.Common.Value.VAL_1
        expectedData[MarriottAnalyticsConstants.Common.Key.PRODUCTS] = ";$product"
        expectedData[MarriottAnalyticsConstants.Common.Key.PROD_VIEW] =
                MarriottAnalyticsConstants.Common.Value.VAL_1
        expectedData[MarriottAnalyticsConstants.Common.Key.MBOX_MESSAGE_LOAD] =
                MarriottAnalyticsConstants.Common.Value.VAL_1
        expectedData[MarriottAnalyticsConstants.Common.Key.DYNAMIC_CONTENT] = dynamicContent
        expectedData[MarriottAnalyticsConstants.Common.Key.GENERAL_SEGMENT] = layoutHint
        expectedData[MarriottAnalyticsConstants.Common.Key.DYNAMIC_LINEUP_NAME] =
                flexibleLineupAnalyticsCategory
        return expectedData
    }

    @Test
    fun `Test trackAction method`() {
        val customerId = ""
        val pageName = "test"
        val actionName = "testAction"
        val adobeTargetKey = "adobeTargetKey"
        val linkDescription = "linkDescription"
        val metaTags = "metaTags"
        val category = "category"
        val dynamicContent = "dynamicContent"
        // Mock authManager.customerIdFlow
        every { authManager.customerIdFlow } returns flowOf(customerId)
        // Mock BiometricUtil.isBiometricEnabled
        every { biometricUtil.isBiometricEnabled() } returns true
        // Prepare GlobalContextDataMap matching the expected values
        val expectedData = mutableMapOf<String, Any>().globalData()
        expectedData[MarriottAnalyticsConstants.Common.Key.PAGE_NAME] = pageName
        expectedData[MarriottAnalyticsConstants.Common.Key.MBOX_MESSAGE_LOAD] =
                MarriottAnalyticsConstants.Common.Value.VAL_1
        expectedData[MarriottAnalyticsConstants.Common.Key.MBOX_MESSAGE_NAME] =
                MarriottAnalyticsConstants.Common.Value.mboxMsg(
                        adobeTargetKey, linkDescription, metaTags, category
                )
        // Create MarriottAnalytics object
        val marriottAnalytics = MarriottAnalytics(
                authManager = authManager,
                userRepository = userRepository,
                biometricUtil = biometricUtil,
                analyticsBatcher = analyticsBatcher,
                applicationScope = testScope,
                branchSDKManager = branchSDKManager
        )
        // Check if the globalContextData is as expected
        val action = AnalyticsEvent.Action(pageName = pageName, action = actionName)
        action.singleTrackKey = "singleTrackKey"
        action.coBrandImpression(adobeTargetKey, linkDescription, metaTags, category)
        marriottAnalytics.trackAction(action)
        marriottAnalytics.currentAction isEqualTo actionName
        action.contextData isEqualTo expectedData
        verify { analyticsBatcher.track(action) }
    }

    @Test
    fun `Test trackAJOPageView method when BlockStatus is BlockAll`() {
        val marriottAnalytics = MarriottAnalytics(
                authManager = authManager,
                userRepository = userRepository,
                biometricUtil = biometricUtil,
                analyticsBatcher = analyticsBatcher,
                applicationScope = testScope,
                branchSDKManager = branchSDKManager
        )
        mockkStatic(Identity::class)
        MarriottAnalytics.AJO_BLOCK_STATUS = AJOBlock.BlockAll
        marriottAnalytics.trackAJOPageView("test")
        verify(exactly = 0) { Identity.updateIdentities(any()) }
    }

    @Test
    fun `Test trackAJOPageView method when BlockStatus is DoNotBlock When User is not logged in`() {
        val marriottAnalytics = MarriottAnalytics(
                authManager = authManager,
                userRepository = userRepository,
                biometricUtil = biometricUtil,
                analyticsBatcher = analyticsBatcher,
                applicationScope = testScope,
                branchSDKManager = branchSDKManager
        )
        mockkStatic(Identity::class)
        mockkStatic(Edge::class)
        MarriottAnalytics.AJO_BLOCK_STATUS = AJOBlock.DoNotBlock
        marriottAnalytics.trackAJOPageView("test")
        verify(exactly = 1) { Identity.updateIdentities(any()) }
        verify(exactly = 1) { Edge.sendEvent(any(), any()) }
    }

    @Test
    fun `Test trackAJOPageView method when BlockStatus is DoNotBlock When User is logged in`() {
        val customerId = "123456789"
        every { authManager.customerId } returns customerId
        val marriottAnalytics = MarriottAnalytics(
                authManager = authManager,
                userRepository = userRepository,
                biometricUtil = biometricUtil,
                analyticsBatcher = analyticsBatcher,
                applicationScope = testScope,
                branchSDKManager = branchSDKManager
        )
        mockkStatic(Identity::class)
        mockkStatic(Edge::class)
        MarriottAnalytics.AJO_BLOCK_STATUS = AJOBlock.DoNotBlock
        marriottAnalytics.trackAJOPageView("test")
        verify(exactly = 1) { Identity.updateIdentities(any()) }
        verify(exactly = 1) { Edge.sendEvent(any(), any()) }
    }

    @Test
    fun `Test logBranchEvent method`() {
        val marriottAnalytics = MarriottAnalytics(
                authManager = authManager,
                userRepository = userRepository,
                biometricUtil = biometricUtil,
                analyticsBatcher = analyticsBatcher,
                applicationScope = testScope,
                branchSDKManager = branchSDKManager
        )
        every { branchSDKManager.logBranchEvent(any(), any()) } returns Unit
        marriottAnalytics.logBranchEvent(BRANCH_STANDARD_EVENT.ADD_TO_CART) {}
        verify(exactly = 1) {
            branchSDKManager.logBranchEvent(any(), any())
        }
    }
    override fun tearDown() {
        super.tearDown()
        unmockkObject(MainApplication)
        unmockkStatic(Identity::class)
        unmockkStatic(Edge::class)
    }

    private fun buildUserInfoModel(): UserInfoModel {
        return DataDefaults.defaultData(UserInfoModel::class).copy(
                customerId = "12345678",
                isNotificationSubscribed = false,
                isSubscribedForOffer = false,
                addresses = listOf(
                        DataDefaults.defaultData(UserAddressModel::class).copy(
                                isPrimaryAddress = true,
                                country = "US",
                                state = "MD",
                                city = "Bethesda",
                                postalCode = "20817",
                                addressLine1 = "10400 Fernwood Rd"
                        )
                )
        )
    }
}
