package com.marriott.mrt.v10.features.loyalty.sub_features.account_hub.support

import com.marriott.components.generic_adapter.GenericItem
import com.marriott.mrt.MainApplication
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.core_test.DataDefaults
import com.marriott.mrt.core_test.MarriottBaseViewModelTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.core_test.isFalse
import com.marriott.mrt.core_test.isTrue
import com.marriott.mrt.v10.core.persistence.models.ambassador.AmbassadorConciergeAgentModel
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModel
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModelKeys
import com.marriott.mrt.v10.core.persistence.models.user.UserRewardsModel
import com.marriott.mrt.v10.core.repositories.MRTCustomerModelState
import com.marriott.mrt.v10.core.repositories.ambassador.AmbassadorPreferencesRepository
import com.marriott.mrt.v10.core.repositories.ambassador.observedAmbassadorService
import com.marriott.mrt.v10.core.repositories.config.ConfigRepository
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.repositories.user.observeUser
import com.marriott.mrt.v10.core.util.RewardLevelTypes
import com.marriott.mrt.v10.features.loyalty.account_hub.support.view_model.AccountHubSupportAnalytics
import com.marriott.mrt.v10.features.loyalty.account_hub.support.view_model.AccountHubSupportEvent
import com.marriott.mrt.v10.features.loyalty.account_hub.support.view_model.AccountHubSupportState
import com.marriott.mrt.v10.features.loyalty.account_hub.support.view_model.AccountHubSupportTileItem
import com.marriott.mrt.v10.features.loyalty.account_hub.support.view_model.AccountHubSupportTileItemTypes
import com.marriott.mrt.v10.features.loyalty.account_hub.support.view_model.AccountHubSupportViewModel
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.view_model.SettingAnalytics
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.unmockkAll
import junit.framework.TestCase.assertEquals
import kotlinx.coroutines.flow.flowOf
import org.junit.Test
import java.util.Locale

class AccountHubSupportViewModelTest :
        MarriottBaseViewModelTest<AccountHubSupportState, AccountHubSupportEvent, AccountHubSupportViewModel>() {

    private val userRepository: UserRepository = mockk(relaxed = true)
    private val ambassadorPreferencesRepository: AmbassadorPreferencesRepository = mockk(relaxed = true)
    private val configRepository: ConfigRepository = mockk(relaxed = true)
    private val contentResolver: MRTContentResolver = mockk(relaxed = true)
    private val authManager: AuthManager = mockk(relaxed = true)
    private val analytics: AccountHubSupportAnalytics = mockk(relaxed = true)
    private val settingAnalytics: SettingAnalytics = mockk(relaxed = true)
    private val userRewardsModelState: MRTCustomerModelState<UserRewardsModel> = mockk(relaxed = true)
    private val mainApplication: MainApplication = mockk(relaxed = true)

    override fun viewModelProvider() =
            AccountHubSupportViewModel(
                    userRepository = userRepository,
                    ambassadorPreferencesRepository = ambassadorPreferencesRepository,
                    configRepository = configRepository,
                    authManager = authManager,
                    contentResolver = contentResolver,
                    settingAnalytics = settingAnalytics,
                    analytics = analytics
            )

    override fun setup() {
        super.setup()
        mockkStatic(MainApplication::class)
    }

    override fun tearDown() {
        super.tearDown()
        unmockkAll()
    }

    @Test
    fun `given viewmodel is initialized when setting up initial state then initial state is correct`() {
        // given
        setupInitialMocks()
        setupViewModel()

        // when
        val initialState = viewModel.buildInitialState()

        // then
        assertEquals(emptyList<GenericItem>(), initialState.supportItems)
    }

    @Test
    fun `given user is not ambassador when building support page then ambassador service tiles are not shown`() {
        // given
        setupInitialMocks(
                userRewardsModel = DataDefaults.defaultData<UserRewardsModel>().copy(
                        currentLevelType = RewardLevelTypes.LevelType.BASIC_MRD_MEMBER
                )
        )

        setupInitialMocks()
        // when
        setupViewModel()

        // then
        currentState.ambassadorSupportInfo isEqualTo null
    }

    @Suppress("LongMethod")
    @Test
    fun `given user is ambassador when building support page then ambassador service tiles are shown`() {
        // given
        setupInitialMocks(
                userRewardsModel = DataDefaults.defaultData<UserRewardsModel>().copy(
                        currentLevelType = RewardLevelTypes.LevelType.AMBASSADOR_ACHIEVER_MEMBER
                ),
                ambassadorAgentModel = AmbassadorConciergeAgentModel(
                        customerId = "id",
                        agentName = "name",
                        agentEmail = "email",
                        agentNumber = "number",
                        agentSupportTime = "time"
                )
        )

        every {
            contentResolver.getString(R.string.AMBASSADOR_CONCIERGE_HEADER)
        } returns "amb header"

        every {
            contentResolver.getString(R.string.AMBASSADOR_ANYTIME_TEAM_TITLE)
        } returns "amb anytime title"

        every {
            contentResolver.getString(R.string.CALL_AMBASSADOR_SUPPORT_TITLE)
        } returns "amb support title"

        every {
            contentResolver.getString(R.string.EMAIL_AMBASSADOR_SUPPORT_TITLE)
        } returns "amb email title"

        every {
            contentResolver.getString(R.string.AMBASSADOR_ANYTIME_SUPPORT_TITLE_BODY)
        } returns "amb anytime body"

        every {
            contentResolver.getString(R.string.ambassador_support_email)
        } returns "amb email"

        every {
            contentResolver.getString(R.string.CALL_AMBASSADOR_CONCIERGE_AGENT_BODY, "name")
        } returns "call name"

        every {
            contentResolver.getString(R.string.EMAIL_AMBASSADOR_CONCIERGE_AGENT_BODY, "name")
        } returns "email name"

        every {
            contentResolver.getString(R.string.AMBASSADOR_CONCIERGE_HEADER_BODY)
        } returns "amb header body"

        // when
        setupViewModel()

        val ambSupportTileItem = currentState.ambassadorSupportInfo!!.personalSupportItem!!
        val anytimeAmbSupportTileItem = currentState.ambassadorSupportInfo!!.anytimeSupportItem!!

        // then
        ambSupportTileItem.title isEqualTo "name"
        ambSupportTileItem.numberForAgentName isEqualTo "call name"
        ambSupportTileItem.emailForAgentName isEqualTo "email name"
        ambSupportTileItem.numberToCallAgent isEqualTo "number"
        ambSupportTileItem.emailToAgent isEqualTo "email"

        anytimeAmbSupportTileItem.title isEqualTo "amb anytime title"
        anytimeAmbSupportTileItem.numberForAgentName isEqualTo "amb support title"
        anytimeAmbSupportTileItem.emailForAgentName isEqualTo "amb email title"
        anytimeAmbSupportTileItem.emailToAgent isEqualTo "amb email"
    }

    @Test
    fun `given user is titanium but not from north america when building support page then titanium service tiles are not shown`() {
        // given

        Locale.setDefault(Locale.CHINA)

        setupInitialMocks(
                userRewardsModel = DataDefaults.defaultData<UserRewardsModel>().copy(
                        currentLevelType = RewardLevelTypes.LevelType.TITANIUM_ACHIEVER_MEMBER
                )
        )
        // when
        setupViewModel()

        val supportTileItemList = currentState.supportItems

        Locale.setDefault(Locale.US)

        // then
        supportTileItemList.containsInstanceOf(AccountHubSupportTileItemTypes.TITANIUM_SUPPORT).isFalse()
    }

    @Test
    fun `given user is titanium when building support page then ambassador service tiles are not shown and titanium tile is shown`() {
        // given
        setupInitialMocks(
                userRewardsModel = DataDefaults.defaultData<UserRewardsModel>().copy(
                    currentLevelType = RewardLevelTypes.LevelType.TITANIUM_ACHIEVER_MEMBER
                )
        )

        // when
        setupViewModel()

        val supportTileItemList = currentState.supportItems

        // then
        currentState.ambassadorSupportInfo isEqualTo null
        supportTileItemList.containsInstanceOf(AccountHubSupportTileItemTypes.TITANIUM_SUPPORT).isTrue()
        val titaniumSupportItem = supportTileItemList[1]

        titaniumSupportItem.tileType isEqualTo AccountHubSupportTileItemTypes.TITANIUM_SUPPORT
        titaniumSupportItem.tileText isEqualTo R.string.TITANIUM_SERVICE
        titaniumSupportItem.endIcon isEqualTo R.drawable.ic_call_10
        titaniumSupportItem.bodyPhoneNumber isEqualTo "titaniumTollFree"
    }

    @Test
    fun `given user is basic member when building support page then tiles have correct copy`() {
        // given

        setupInitialMocks()

        // when
        setupViewModel()

        val supportTileItemList = currentState.supportItems

        // then
        assertEquals(AccountHubSupportTileItemTypes.VISIT_HELP_CENTER, supportTileItemList[0].tileType)
        assertEquals(R.string.VISIT_HELP_CENTER_TEXT, supportTileItemList[0].tileText)
    }

    @Test
    fun `given the user clicks on a support tile item when sending the event then verify the event is captured`() {
        // given
        setupInitialMocks()

        setupViewModel()

        val supportTileItem = AccountHubSupportTileItem(
                tileType = AccountHubSupportTileItemTypes.FEEDBACK,
                tileText = -1
        )

        // when
        viewModel.onSupportTileItemClicked(supportTileItem)

        // then
        verifyEvent(AccountHubSupportEvent.SupportTileClicked(supportTileItem))
    }

    @Test
    fun `given the user clicks the back button when sending the event then verify the event is captured`() {
        // given
        setupInitialMocks()

        setupViewModel()

        // when
        viewModel.onBackButtonClicked()

        // then
        verifyEvent(AccountHubSupportEvent.OnBackClicked)
    }

    @Test
    fun `given the user clicks the concierge agent card when sending the event then verify the event is capture`() {
        // given
        setupInitialMocks()

        setupViewModel()

        // when
        viewModel.makeConciergeAgentSupportRequest(emailOrNumber = "")

        // then
        verifyEvent(
                AccountHubSupportEvent.MakeAmbSupportRequest("")
        )
    }

    @Test
    fun `given viewmodel is initialized when getting the help center url then the url is correct`() {
        // given
        setupInitialMocks()

        setupViewModel()

        // when
        val helpCenterUrl = viewModel.getHelpCenterUrl()

        // then
        helpCenterUrl isEqualTo "memberSupportUrl"
    }

    private fun setupInitialMocks(
            userRewardsModel: UserRewardsModel = DataDefaults.defaultData(),
            ambassadorAgentModel: AmbassadorConciergeAgentModel = DataDefaults.defaultData()
    ) {
        every {
            authManager.customerIdOrEmpty
        } returns "id"

        coEvery {
            userRepository.rewards
        } returns userRewardsModelState

        coEvery {
            userRewardsModelState.observeUser()
        } returns flowOf(
                LoadingState.Success(
                        userRewardsModel
                )
        )

        coEvery {
            ambassadorPreferencesRepository.getAgentInfo().observedAmbassadorService()
        } returns flowOf(
                LoadingState.Success(
                       ambassadorAgentModel
                )
        )

        coEvery {
            configRepository.config()
        } returns flowOf(
                DataDefaults.defaultData<ConfigModel>().copy(
                        mobileNativeAppLinks = mapOf(
                                Pair(ConfigModelKeys.KEY_CONTACT_MEMBER_SUPPORT_URL, "memberSupportUrl"),
                                Pair(ConfigModelKeys.KEY_REWARDS_TITANIUM_TOLL_FREE_NUMBER, "titaniumTollFree"),
                        ),
                        mNativeAppPhoneNumbers = mapOf(
                                Pair("${ConfigModelKeys.CURRENT_LOCALE}${Locale.getDefault().country}", "helpCenterPhone"),
                                Pair("${ConfigModelKeys.KEY_REWARDS_TITANIUM_DIRECT_NUMBER}_${Locale.getDefault().country}", "titaniumDirect"),
                                Pair(ConfigModelKeys.KEY_REWARDS_AMBASSADOR_TOLL_FREE_NUMBER, "ambTollFree"),
                                Pair(ConfigModelKeys.KEY_REWARDS_AMBASSADOR_DIRECT_NUMBER, "ambDirect")
                        )
                )
        )

        MainApplication.instance = mainApplication
    }

    /**
     * Used to tell if the list of support items contains an instance of a particular item type
     */
    private fun List<AccountHubSupportTileItem>.containsInstanceOf(
        tileItemType: AccountHubSupportTileItemTypes
    ): Boolean {
        var doesContain = false
        for (item in this) {
            if (item.tileType == tileItemType) {
                doesContain = true
            }
        }
        return doesContain
    }
}
