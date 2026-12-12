package com.marriott.mrt.v10.features.loyalty.sub_features.account_activity

import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core_test.DataDefaults.defaultData
import com.marriott.mrt.core_test.DataDefaults.registerDefaultValue
import com.marriott.mrt.core_test.MarriottBaseViewModelTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModel
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModelKeys
import com.marriott.mrt.v10.core.persistence.models.config.getFullMobileNativeAppLink
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.persistence.models.user.AccountActivityDetails
import com.marriott.mrt.v10.core.persistence.models.user.AccountActivityDetails.Companion.ACTIVITY_TYPE_BADGE
import com.marriott.mrt.v10.core.persistence.models.user.AccountActivityDetails.LoyaltyAwardActivity
import com.marriott.mrt.v10.core.persistence.models.user.MonthlyBalance
import com.marriott.mrt.v10.core.persistence.models.user.UserAccountActivityModel
import com.marriott.mrt.v10.core.persistence.models.user.UserRewardsModel
import com.marriott.mrt.v10.core.repositories.booking.BookingRepository
import com.marriott.mrt.v10.core.repositories.config.ConfigRepository
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.repositories.observe
import com.marriott.mrt.v10.core.repositories.properties.PropertyRepository
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.util.RewardLevelTypes
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.features.loyalty.sub_features.account_activity.adapter_models.AccountActivityItem
import com.marriott.mrt.v10.features.loyalty.sub_features.account_activity.hotel_bill.AccountActivityAnalytics
import com.marriott.mrt.v10.features.loyalty.sub_features.account_activity.view_model.AccountActivityViewModel
import com.marriott.mrt.v10.features.loyalty.sub_features.account_activity.view_model.AccountActivityViewModelEvent
import com.marriott.mrt.v10.features.loyalty.sub_features.account_activity.view_model.AccountActivityViewState
import com.marriott.mrt.v10.model.property.PropertyInfoModel
import com.marriott.mrt.v10.utils.mockModelStateSuccess
import io.mockk.coEvery
import io.mockk.every
import io.mockk.justRun
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.mockkStatic
import io.mockk.unmockkAll
import io.mockk.verify
import kotlinx.coroutines.flow.flowOf
import org.junit.Test
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class AccountActivityViewModelTest :
    MarriottBaseViewModelTest<AccountActivityViewState, AccountActivityViewModelEvent, AccountActivityViewModel>() {
    private val userRepository: UserRepository = mockk(relaxed = true)
    private val propertyRepository: PropertyRepository = mockk(relaxed = true)
    private val configRepository: ConfigRepository = mockk(relaxed = true)
    private val featureFlagRepository: FeatureFlagRepository = mockk(relaxed = true)
    private val bookingRepository: BookingRepository = mockk(relaxed = true)
    private val dateResolver: MRTDateResolver = mockk(relaxed = true)
    private val contentResolver: MRTContentResolver = mockk(relaxed = true)
    private val analytics: AccountActivityAnalytics = mockk(relaxed = true)
    private lateinit var monthDateYearFormatter: SimpleDateFormat
    private lateinit var activityDateFormat: SimpleDateFormat
    private lateinit var apiDefaultFormatter: SimpleDateFormat
    override fun viewModelProvider(): AccountActivityViewModel = AccountActivityViewModel(
            userRepository,
            propertyRepository,
            configRepository,
            featureFlagRepository,
            bookingRepository,
            dateResolver,
            contentResolver,
            analytics
    )

    override fun setup() {
        super.setup()
        mockkStatic(ConfigModel::getFullMobileNativeAppLink)
        registerDefaultValue(Date::class, Date())
        mockkObject(RewardLevelTypes)
        setupConfigModelMocks()
        setupAccountActivityData()
        setupStringResources()
        setupDateFormatters()
    }

    override fun tearDown() {
        super.tearDown()
        unmockkAll()
    }

    @Test
    fun `given account activity is loaded when initial build state is checked then correct state should be maintained`() {
        //given
        setupViewModel()
        //when
        val initialState = viewModel.buildInitialState()
        //then
        initialState.isLoading isEqualTo true
        initialState.totalPoints isEqualTo null
        initialState.nightsThisYear isEqualTo null
        initialState.isContextMenuFlagEnabled isEqualTo false
    }

    @Test
    fun `given account activity is loaded when user clicks on MissingStayOrBillHeader then verify NavigateToMissingStayOrBillFragment event`() {
        //given
        setupViewModel()
        //when
        viewModel.onMissingStayOrBillHeaderClick()
        //then
        verifyEvent(AccountActivityViewModelEvent.NavigateToMissingStayOrBillFragment)
        verify { analytics.trackMissingStayOrBillClick() }
    }

    @Test
    fun `given account activity is loaded when user click on missing stay link then event to open url in webview should be triggered`() {
        //given
        setupViewModel()
        //when
        viewModel.onClickMissingStay()
        //then
        verifyEvent(AccountActivityViewModelEvent.OnMissingStayRequestClicked("www.marriott.com"))
    }

    @Test
    fun `given account activity is loaded when user click on item with hotel stay then OnShowDetailsClicked event should be triggered `() {
        //given
        setupViewModel()
        //when
        val accountActivityItem = defaultData<AccountActivityItem>().copy(isHotelStay = true)
        viewModel.onClickShowDetails(accountActivityItem)
        //then
        verifyEvent(AccountActivityViewModelEvent.OnShowDetailsClicked(accountActivityItem))
    }

    @Test
    fun `given account activity is loaded when user click on item which is neither transfer nor other then OnShowCancelledStayDetailsClicked event should be triggered `() {
        //given
        setupViewModel()
        //when
        val accountActivityItem =
                defaultData<AccountActivityItem>().copy(typeCode = ACTIVITY_TYPE_BADGE)
        viewModel.onClickShowDetails(accountActivityItem)
        //then
        verifyEvent(
                AccountActivityViewModelEvent.OnShowCancelledStayDetailsClicked(accountActivityItem)
        )
    }

    @Test
    fun `given account activity is loaded when user click on stay again button then stay again event should be triggered`() {
        //given
        setupViewModel()
        //when
        viewModel.onClickStayAgain("ABCDE")
        //then
        verifyEvent(
                AccountActivityViewModelEvent.OnStayAgainClicked("ABCDE")
        )
    }

    @Test
    fun `given account activity is loaded when user click on share button then share event should be triggered`() {
        //given
        setupViewModel()
        //when
        viewModel.onClickShareButton()
        //then
        verifyEvent(AccountActivityViewModelEvent.OnShareClicked)
    }

    @Test
    fun `given account activity is loaded when user click on back button then back event should be triggered`() {
        //given
        setupViewModel()
        //when
        viewModel.onClickNavigateBack()
        //then
        verifyEvent(AccountActivityViewModelEvent.OnNavigateBack)
    }

    @Test
    fun `given forceUpdate just runs when calling onRefresh then verify method call`() {
        //given
        justRun { userRepository.rewards.forceUpdate() }
        justRun { userRepository.accountActivity.forceUpdate() }

        //when
        setupViewModel()
        viewModel.onRefresh()

        //then
        verify {
            userRepository.rewards.forceUpdate()
        }
        verify {
            userRepository.accountActivity.forceUpdate()
        }
    }

    @Test
    fun `given account activity is loaded when date filter is selected then date filter text should be changed accordingly`() {
        //given
        setupViewModel()
        //when
        viewModel.setSelectedDateFilter(currentState.dateFilterTypes[0])
        currentState.selectedDateFilter.labelResId isEqualTo R.string.DATE_FILTER_LAST_24
        viewModel.setSelectedDateFilter(currentState.dateFilterTypes[1])
        currentState.selectedDateFilter.labelResId isEqualTo R.string.DATE_FILTER_LAST_12
        viewModel.setSelectedDateFilter(currentState.dateFilterTypes[2])
        currentState.selectedDateFilter.labelResId isEqualTo R.string.DATE_FILTER_LAST_6
        viewModel.setSelectedDateFilter(currentState.dateFilterTypes[3])
        currentState.selectedDateFilter.labelResId isEqualTo R.string.DATE_FILTER_LAST_3
        viewModel.setSelectedDateFilter(currentState.dateFilterTypes[4])
        currentState.selectedDateFilter.labelResId isEqualTo R.string.DATE_FILTER_THIS_MONTH
        viewModel.setSelectedDateFilter(currentState.dateFilterTypes[5])
        currentState.selectedDateFilter.labelResId isEqualTo R.string.DATE_FILTER_THIS_YEAR
        viewModel.setSelectedDateFilter(currentState.dateFilterTypes[6])
        currentState.selectedDateFilter.labelResId isEqualTo R.string.DATE_FILTER_MONTHLY_BALANCES
    }

    @Test
    fun `given account activity is loaded when type filter is selected then type filter text should be changed accordingly`() {
        //given
        setupViewModel()
        //when
        //then
        viewModel.setSelectedTypeFilter(AccountActivityViewModel.typeFilters[0])
        currentState.selectedFilterType isEqualTo AccountActivityDetails.ACTIVITY_TYPE_ALL
        viewModel.setSelectedTypeFilter(AccountActivityViewModel.typeFilters[1])
        currentState.selectedFilterType isEqualTo AccountActivityDetails.ACTIVITY_TYPE_REWARD
        viewModel.setSelectedTypeFilter(AccountActivityViewModel.typeFilters[2])
        currentState.selectedFilterType isEqualTo AccountActivityDetails.ACTIVITY_TYPE_STAY
        viewModel.setSelectedTypeFilter(AccountActivityViewModel.typeFilters[3])
        currentState.selectedFilterType isEqualTo AccountActivityDetails.ACTIVITY_TYPE_BONUS
        viewModel.setSelectedTypeFilter(AccountActivityViewModel.typeFilters[4])
        currentState.selectedFilterType isEqualTo AccountActivityDetails.ACTIVITY_TYPE_AWARDS
        viewModel.setSelectedTypeFilter(AccountActivityViewModel.typeFilters[5])
        currentState.selectedFilterType isEqualTo AccountActivityDetails.ACTIVITY_TYPE_TRANSFER
        viewModel.setSelectedTypeFilter(AccountActivityViewModel.typeFilters[6])
        currentState.selectedFilterType isEqualTo AccountActivityDetails.ACTIVITY_TYPE_BADGE
        viewModel.setSelectedTypeFilter(AccountActivityViewModel.typeFilters[7])
        currentState.selectedFilterType isEqualTo AccountActivityDetails.ACTIVITY_TYPE_OTHER
        viewModel.setSelectedTypeFilter(AccountActivityViewModel.typeFilters[8])
        currentState.selectedFilterType isEqualTo AccountActivityDetails.ACTIVITY_TYPE_ADDITIONS
        viewModel.setSelectedTypeFilter(AccountActivityViewModel.typeFilters[9])
        currentState.selectedFilterType isEqualTo AccountActivityDetails.ACTIVITY_TYPE_DEDUCTIONS
        viewModel.setSelectedTypeFilter(AccountActivityViewModel.typeFilters[10])
        currentState.selectedFilterType isEqualTo AccountActivityDetails.ACTIVITY_TYPE_QUALIFYING
    }

    private fun setupAccountActivityData(
            globalShareFeatureFlag: Boolean = true,
            increaseAccountActivityFeatureFlag: Boolean = true,
            currentLevelType: String = "",
            userAccountActivityModel: UserAccountActivityModel = defaultData<UserAccountActivityModel>().copy(
                    customerId = "custId",
                    nightsThisYear = 10,
                    monthlyBalances = listOf(defaultData<MonthlyBalance>()),
                    details = listOf(
                            defaultData<AccountActivityDetails>().copy(
                                    _startDate = 1717686501,
                                    _postDate = 1717686501,
                                    _endDate = null,
                                    description = "PointSaver Redemption Rate",
                                    type = AccountActivityDetails.Type(
                                            code = "RWD EVENT",
                                            description = "Rewards"
                                    ),
                                    propertyId = "ABCDE",
                                    activity = defaultData<AccountActivityDetails.LoyaltyActivity>().copy(
                                            isQualifyingActivity = false,
                                            actions = listOf(
                                                    AccountActivityDetails.Action(
                                                            _actionDate = 1717686501,
                                                            type = AccountActivityDetails.Type(
                                                                    code = "canceled",
                                                                    description = "Canceled"
                                                            )
                                                    ),
                                                    AccountActivityDetails.Action(
                                                            _actionDate = 1717686501,
                                                            type = AccountActivityDetails.Type(
                                                                    code = "ordered",
                                                                    description = "Ordered"
                                                            )
                                                    )
                                            )

                                    ),
                                    awardActivity = defaultData<LoyaltyAwardActivity>().copy(
                                            awardType = AccountActivityDetails.Type(
                                                    code = "mrt_rewards",
                                                    description = "MRT Rewards"
                                            ),
                                            awardActions = listOf(
                                                    AccountActivityDetails.Type(
                                                            code = "awardActionCode1",
                                                            description = "awardActionCode1 description"
                                                    ),
                                                    AccountActivityDetails.Type(
                                                            code = "awardActionCode2",
                                                            description = "awardActionCode2 description"
                                                    )
                                            )
                                    )
                            )
                    )
            )
    ) {
        coEvery {
            featureFlagRepository.isFlagEnabled(
                    FeatureFlagEntry.CONTEXT_MENU_GLOBAL
            )
        } returns globalShareFeatureFlag
        coEvery {
            featureFlagRepository.isFlagEnabled(
                    FeatureFlagEntry.MRT_INCREASE_ACCOUNT_ACTIVITY_HISTORY_FEATURE
            )
        } returns increaseAccountActivityFeatureFlag
        coEvery {
            userRepository.accountActivity.observe()
        } returns flowOf(LoadingState.Success(userAccountActivityModel))
        coEvery { userRepository.rewards.observe() } returns flowOf(
                LoadingState.Success(
                        defaultData<UserRewardsModel>().copy(
                                availablePoints = 1000,
                                currentLevelType = currentLevelType
                        )
                )
        )
        mockkPropertyModel()
    }

    private fun mockkPropertyModel() {
        every {
            propertyRepository.getPropertyInformation(listOf("ABCDE"), any(), any())
        } returns mockModelStateSuccess(
                listOf(
                        defaultData<PropertyInfoModel>().copy(
                                propertyCode = "ABCDE",
                                propertyName = "Test Property"
                        )
                )
        )
    }

    private fun setupStringResources() {
        every {
            contentResolver.getString(R.string.DATE_FILTER_LAST_24)
        } returns "Last 24 months"

        every {
            contentResolver.getString(R.string.DATE_FILTER_LAST_12)
        } returns "Last 12 months"

        every {
            contentResolver.getString(R.string.DATE_FILTER_LAST_6)
        } returns "Last 6 months"

        every {
            contentResolver.getString(R.string.DATE_FILTER_LAST_3)
        } returns "Last 3 months"

        every {
            contentResolver.getString(R.string.DATE_FILTER_THIS_MONTH)
        } returns "Current month"

        every {
            contentResolver.getString(R.string.DATE_FILTER_THIS_YEAR)
        } returns "Current year"

        every {
            contentResolver.getString(R.string.DATE_FILTER_MONTHLY_BALANCES)
        } returns "Monthly Balances"

        every {
            contentResolver.getString(R.string.DATE_FILTER_TYPE_ALL)
        } returns "All Types"

        every {
            contentResolver.getString(R.string.DATE_FILTER_TYPE_REWARDS)
        } returns "Rewards"

        every {
            contentResolver.getString(R.string.DATE_FILTER_TYPE_HOTEL_STAY)
        } returns "Hotel Stays"

        every {
            contentResolver.getString(R.string.DATE_FILTER_TYPE_BONUS)
        } returns "Bonuses"

        every {
            contentResolver.getString(R.string.DATE_FILTER_TYPE_TRANSFER)
        } returns "Point Transfers"

        every {
            contentResolver.getString(R.string.DATE_FILTER_TYPE_BADGE)
        } returns "Badges"

        every {
            contentResolver.getString(R.string.DATE_FILTER_TYPE_OTHER)
        } returns "Events"

        every {
            contentResolver.getString(R.string.DATE_FILTER_TYPE_ALL_ADDITIONS)
        } returns "All Additions"

        every {
            contentResolver.getString(R.string.DATE_FILTER_TYPE_ALL_DEDUCTIONS)
        } returns "All Deductions"

        every {
            contentResolver.getString(R.string.DATE_FILTER_TYPE_QUALIFYING)
        } returns "All Qualifying"

        every {
            contentResolver.getString(R.string.DATE_FILTER_TYPE_AWARDS)
        } returns "Awards"
    }

    private fun setupDateFormatters() {
        monthDateYearFormatter = SimpleDateFormat("dd MMMM, yyyy", Locale.getDefault())
        activityDateFormat = SimpleDateFormat("dd MMM, yyyy", Locale.getDefault())
        apiDefaultFormatter = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        coEvery {
            dateResolver.getDateFormatter(R.string.DATE_MONTH_DAY_YEAR_FULL)
        } returns monthDateYearFormatter

        coEvery {
            dateResolver.getDateFormatter(R.string.DATE_MONTH_DAY_YEAR_SHORT)
        } returns activityDateFormat

        coEvery {
            dateResolver.getDateFormatter(R.string.API_DEFAULT_FORMAT)
        } returns apiDefaultFormatter
    }

    private fun setupConfigModelMocks() {
        val configModel = defaultData<ConfigModel>().copy(
                primaryKey = ConfigModelKeys.KEY_MISSING_PAST_STAY_URL
        )
        coEvery { configRepository.config() } returns flowOf(configModel)
        every { configModel.getFullMobileNativeAppLink(any(), any()) } returns "www.marriott.com"
    }

}
