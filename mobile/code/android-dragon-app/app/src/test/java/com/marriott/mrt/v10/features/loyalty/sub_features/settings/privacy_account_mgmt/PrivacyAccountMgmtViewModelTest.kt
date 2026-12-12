package com.marriott.mrt.v10.features.loyalty.sub_features.settings.privacy_account_mgmt

import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.core_test.DataDefaults.defaultData
import com.marriott.mrt.core_test.MarriottBaseViewModelTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModel
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModelKeys
import com.marriott.mrt.v10.core.persistence.models.user.UserAddressModel
import com.marriott.mrt.v10.core.persistence.models.user.UserInfoModel
import com.marriott.mrt.v10.core.repositories.config.ConfigRepository
import com.marriott.mrt.v10.core.repositories.user.RedDotInPrivacyCenterRepository
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.repositories.user.observeUser
import com.marriott.mrt.v10.core.util.LocaleUtils
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.privacy_account_mgmt.view_model.PrivacyAccountMgmtAnalytics
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.privacy_account_mgmt.view_model.PrivacyAccountMgmtEvents
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.privacy_account_mgmt.view_model.PrivacyAccountMgmtState
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.privacy_account_mgmt.view_model.PrivacyAccountMgmtViewModel
import io.mockk.coEvery
import io.mockk.coJustRun
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.unmockkAll
import kotlinx.coroutines.flow.flowOf
import org.junit.Before
import org.junit.Test

class PrivacyAccountMgmtViewModelTest :
    MarriottBaseViewModelTest<PrivacyAccountMgmtState, PrivacyAccountMgmtEvents, PrivacyAccountMgmtViewModel>() {

    private val userRepository: UserRepository = mockk(relaxed = true)
    private val configRepository: ConfigRepository = mockk(relaxed = true)
    private val redDotInPrivacyCenterRepository: RedDotInPrivacyCenterRepository =
        mockk(relaxed = true)
    private val contentResolver: MRTContentResolver = mockk(relaxed = true)
    private val authManager: AuthManager = mockk(relaxed = true)
    private val analytics: PrivacyAccountMgmtAnalytics = mockk(relaxed = true)

    override fun viewModelProvider(): PrivacyAccountMgmtViewModel =
        PrivacyAccountMgmtViewModel(
            configRepository = configRepository,
            userRepository = userRepository,
            redDotInPrivacyCenterRepository = redDotInPrivacyCenterRepository,
            contentResolver = contentResolver,
            analytics = analytics,
            authManager = authManager
        )

    @Before
    override fun setup() {
        super.setup()
        mockkObject(LocaleUtils)
        every { authManager.customerId } returns "customerId"
        every { LocaleUtils.isMainlandChinaLocale() } returns true
        configModelMock()
        mockCountryCode()
        coJustRun {
            redDotInPrivacyCenterRepository.saveRedDotInfoInPrivacyCenter(
                "customerId",
                "1.0"
            )
        }
    }

    override fun tearDown() {
        super.tearDown()
        unmockkAll()
    }

    @Test
    fun `initial state check`() {
        mockCountryCode()
        setupViewModel()
        viewModel.buildInitialState() isEqualTo PrivacyAccountMgmtState(
            isUsMember = true,
            isChineseMainland = LocaleUtils.isMainlandChinaLocale(),
            isShowRedDotOnPrivacyCenterItem = false
        )
    }

    @Test
    fun `given viewModel is initialized when back button clicked then expect NavigateBack event`() {
        // given
        setupViewModel()

        // when
        viewModel.onBackClicked()

        // then
        verifyEvent(PrivacyAccountMgmtEvents.NavigateBack)
    }

    @Test
    fun `given viewModel is initialized when Terms And Conditions is clicked then expect NavigateToTermsAndCondition event`() {
        // given
        setupViewModel()

        // when
        viewModel.onClickTermsAndConditions()

        // then
        verifyEvent(PrivacyAccountMgmtEvents.NavigateToTermsAndCondition)
    }

    @Test
    fun `given viewModel is initialized when DataCnPrivacySummary is clicked then expect NavigateToCnPrivacySummary event`() {
        // given
        configModelMock(
            defaultData<ConfigModel>().copy(
                mobileNativeAppLinks = mapOf(
                    Pair(
                        ConfigModelKeys.KEY_ABOUT_PRIVACY_URL,
                        "aboutPrivacyUrl"
                    )
                ),
            )
        )
        setupViewModel()

        // when
        viewModel.onClickDataCnPrivacySummary()

        // then
        verifyEvent(
            PrivacyAccountMgmtEvents.NavigateToCnPrivacySummary("aboutPrivacyUrl")
        )
    }

    @Test
    fun `given viewModel is initialized when Your Privacy Rights is clicked then expect NavigateToYourPrivacyRights event`() {
        // given
        configModelMock(
            defaultData<ConfigModel>().copy(
                mobileNativeAppLinks = mapOf(
                    Pair(
                        ConfigModelKeys.KEY_YOUR_PRIVACY_RIGHTS,
                        "yourPrivacyRightsUrl"
                    )
                ),
            )
        )
        setupViewModel()

        // when
        viewModel.onClickYourPrivacyRights()

        // then
        verifyEvent(
            PrivacyAccountMgmtEvents.NavigateToYourPrivacyRights("yourPrivacyRightsUrl")
        )
    }

    @Test
    fun `given viewModel is initialized when CCPA is clicked then expect NavigateToCaliforniaStatement event`() {
        // given
        configModelMock(
            defaultData<ConfigModel>().copy(
                californiaPrivacyActStmtUrl = "californiaPrivacyActStmtUrl",
            )
        )
        setupViewModel()

        // when
        viewModel.onClickCCPA()

        // then
        verifyEvent(
            PrivacyAccountMgmtEvents.NavigateToCaliforniaStatement("californiaPrivacyActStmtUrl")
        )
    }

    @Test
    fun `given viewModel is initialized when Open Source Licensing is clicked then expect NavigateOpenSourceLicenses event`() {
        // given
        setupViewModel()

        // when
        viewModel.onClickOpenSourceLicensing()

        // then
        verifyEvent(
            PrivacyAccountMgmtEvents.NavigateOpenSourceLicenses
        )
    }

    @Test
    fun `given viewModel is initialized when Cancel Or Delete Account is clicked then expect NavigateToCancelOrDeleteAccount event`() {
        // given
        setupViewModel()

        // when
        viewModel.onClickCancelOrDeleteAccount()

        // then
        verifyEvent(
            PrivacyAccountMgmtEvents.NavigateToCancelOrDeleteAccount
        )
    }

    @Test
    fun `given viewModel is initialized when Cn Personalized Recommendation is clicked then expect NavigateToCnPersonalizedRecommendation event`() {
        // given
        setupViewModel()

        // when
        viewModel.onClickCnPersonalizedRecommendation()

        // then
        verifyEvent(
            PrivacyAccountMgmtEvents.NavigateToCnPersonalizedRecommendation
        )
    }

    @Test
    fun `given viewModel is initialized when Data Privacy Center is clicked then expect NavigateToDataPrivacyCenter event`() {
        // given
        coEvery {
            redDotInPrivacyCenterRepository.isShowRedDotInPrivacyCenter(
                "customerId",
                "1.0"
            )
        } returns true
        setupViewModel()

        // when
        viewModel.onClickDataPrivacyCenter()

        // then
        currentState.isShowRedDotOnPrivacyCenterItem isEqualTo false
        verifyEvent(PrivacyAccountMgmtEvents.NavigateToDataPrivacyCenter(""))
    }

    @Test
    fun `given viewModel is initialized when main land china locale is false then expect the isShowRedDotOnPrivacyCenterItem state is false`() {
        // given
        coEvery {
            redDotInPrivacyCenterRepository.isShowRedDotInPrivacyCenter(
                "customerId",
                "1.0"
            )
        } returns false
        setupViewModel()

        // when
        every { LocaleUtils.isMainlandChinaLocale() } returns false

        // then
        currentState.isShowRedDotOnPrivacyCenterItem isEqualTo false
    }

    @Test
    fun `given isShowRedDotOnPrivacyCenterItem is true when viewModel is initialized then expect the isShowRedDotOnPrivacyCenterItem state is true`() {
        // given
        coEvery {
            redDotInPrivacyCenterRepository.isShowRedDotInPrivacyCenter(
                "customerId",
                "1.0"
            )
        } returns true

        // when
        setupViewModel()

        // then
        currentState.isShowRedDotOnPrivacyCenterItem isEqualTo true
    }

    private fun mockCountryCode(countryCode: String = "US") {
        every { userRepository.userInfo.observeUser() } returns flowOf(
            LoadingState.Success(
                getCountrySpecificUser(countryCode)
            )
        )
    }

    private fun getCountrySpecificUser(countryCode: String = "US") =
        defaultData<UserInfoModel>().copy(
            addresses = listOf(
                defaultData<UserAddressModel>().copy(
                    isPrimaryAddress = true,
                    countryCode = countryCode
                )
            )
        )

    private fun configModelMock(configModel: ConfigModel = defaultData()) {
        coEvery {
            configRepository.config()
        } returns flowOf(
            configModel.copy(
                privacyCenterUrlVersion = "1.0"
            )
        )
    }

}
