package com.marriott.mrt.v10.features.loyalty.sub_features.account_activity.view_model

import androidx.annotation.StringRes
import androidx.lifecycle.viewModelScope
import com.marriott.mrt.R
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.vm.MarriottBaseViewModel
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModelKeys
import com.marriott.mrt.v10.core.persistence.models.config.getFullMobileNativeAppLink
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.persistence.models.user.AccountActivityDetails
import com.marriott.mrt.v10.core.persistence.models.user.AccountActivityType
import com.marriott.mrt.v10.core.persistence.models.user.AccountDateType
import com.marriott.mrt.v10.core.persistence.models.user.UserAccountActivityModel
import com.marriott.mrt.v10.core.repositories.booking.BookingRepository
import com.marriott.mrt.v10.core.repositories.config.ConfigRepository
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.repositories.observe
import com.marriott.mrt.v10.core.repositories.properties.PropertyRepository
import com.marriott.mrt.v10.core.repositories.properties.observeProperties
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.util.DateUtils.calculateNumberOfNights
import com.marriott.mrt.v10.core.util.RewardLevelTypes
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.core.util.filterTerminalValues
import com.marriott.mrt.v10.features.loyalty.sub_features.account_activity.adapter_models.AccountActivityItem
import com.marriott.mrt.v10.features.loyalty.sub_features.account_activity.adapter_models.AccountActivityMonthlyBalanceItem
import com.marriott.mrt.v10.features.loyalty.sub_features.account_activity.hotel_bill.AccountActivityAnalytics
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale
import javax.inject.Inject
import kotlin.math.abs

@HiltViewModel
class AccountActivityViewModel @Inject constructor(
        private val userRepository: UserRepository,
        private val propertyRepository: PropertyRepository,
        private val configRepository: ConfigRepository,
        private val featureFlagRepository: FeatureFlagRepository,
        private val bookingRepository: BookingRepository,
        private val dateResolver: MRTDateResolver,
        private val contentResolver: MRTContentResolver,
        private val analytics: AccountActivityAnalytics
) : MarriottBaseViewModel<AccountActivityViewState, AccountActivityViewModelEvent>(analytics) {

    companion object {

        private const val ORDERED = "ordered"
        private const val CANCELED = "canceled"
        private const val ACCOUNT_ACTIVITY_ACTION_COUNT = 2

        val typeFilters: List<AccountActivityType> = listOf(
                AccountActivityDetails.ACTIVITY_TYPE_ALL,
                AccountActivityDetails.ACTIVITY_TYPE_REWARD,
                AccountActivityDetails.ACTIVITY_TYPE_STAY,
                AccountActivityDetails.ACTIVITY_TYPE_BONUS,
                AccountActivityDetails.ACTIVITY_TYPE_AWARDS,
                AccountActivityDetails.ACTIVITY_TYPE_TRANSFER,
                AccountActivityDetails.ACTIVITY_TYPE_BADGE,
                AccountActivityDetails.ACTIVITY_TYPE_OTHER,
                AccountActivityDetails.ACTIVITY_TYPE_ADDITIONS,
                AccountActivityDetails.ACTIVITY_TYPE_DEDUCTIONS,
                AccountActivityDetails.ACTIVITY_TYPE_QUALIFYING,
        )
    }

    private val monthDateYearFormatter by lazy {
        dateResolver.getDateFormatter(R.string.DATE_MONTH_DAY_YEAR_FULL)
    }

    private val activityDateFormat by lazy {
        dateResolver.getDateFormatter(R.string.DATE_MONTH_DAY_YEAR_SHORT)
    }

    private val apiDefaultFormatter by lazy {
        dateResolver.getDateFormatter(R.string.API_DEFAULT_FORMAT)
    }

    private val pointFormatter = NumberFormat.getInstance(Locale.getDefault())
    private val marshaCodeNameMap: HashMap<String, String> = HashMap()

    init {
        viewModelScope.launch {
            userRepository.rewards.observe().collect {
                val points = it.successValue()?.availablePoints?.let {
                    pointFormatter.format(it)
                } ?: "-"
                val currentLevelType = it.successValue()?.currentLevelType
                updateState {
                    copy(
                            totalPoints = points,
                            currentLevelType = currentLevelType ?: currentState.currentLevelType,
                            isLoadingRewards = false
                    )
                }
                (currentLevelType ?: currentState.currentLevelType)?.let {
                    checkForStatusBarColors(it)
                }
            }
        }

        viewModelScope.launch {

            //Check for Share flag
            val globalShareFeatureFlag = featureFlagRepository.isFlagEnabled(
                    FeatureFlagEntry.CONTEXT_MENU_GLOBAL
            )
            val increaseAccountActivityFeatureFlag = featureFlagRepository.isFlagEnabled(
                    FeatureFlagEntry.MRT_INCREASE_ACCOUNT_ACTIVITY_HISTORY_FEATURE
            )

            val dateFilterTypes = DateFilter.entries.toList().drop(
                    if (increaseAccountActivityFeatureFlag) 0 else 1
            )

            val missingStayRequestUrl =
                    configRepository.config().first().getFullMobileNativeAppLink(
                            key = ConfigModelKeys.KEY_MISSING_PAST_STAY_URL,
                            contentResolver = contentResolver
                    )

            updateState {
                copy(
                        dateFilterTypes = dateFilterTypes,
                        selectedDateFilter = dateFilterTypes.first(),
                        isContextMenuFlagEnabled = globalShareFeatureFlag,
                        missingStayRequestUrl = missingStayRequestUrl
                )
            }

            userRepository.accountActivity.observe().collect { state ->
                state.successValue()?.let {
                    processUserAccountActivity(it)
                } ?: run {
                    updateState { copy(nightsThisYear = "-") }
                }
            }
        }
    }


    override fun buildInitialState() = AccountActivityViewState()

    private suspend fun processUserAccountActivity(userAccountActivity: UserAccountActivityModel) {
        val marshaCodeNameMap = loadMarshaCodeMameMap(userAccountActivity)
        val monthlyBalances = userAccountActivity.monthlyBalances.mapNotNull { balance ->
            AccountActivityMonthlyBalanceItem(
                    month = activityDateFormat.format(balance.startDate ?: return@mapNotNull null),
                    startingBalance = balance.startingPointsBalance.toString(),
                    pointsEarned = balance.pointsEarned.toString(),
                    endingBalance = balance.endingPointsBalance.toString(),
            )
        }
        val activityItems = getActivities(
                userAccountActivity, currentState.selectedDateFilter,
                currentState.selectedFilterType
        )
        val nightsThisYear = userAccountActivity.nightsThisYear.toString()

        updateState {
            copy(
                    marshaCodeNameMap = marshaCodeNameMap,
                    monthlyBalanceList = monthlyBalances,
                    activityList = activityItems,
                    nightsThisYear = nightsThisYear,
                    isLoadingAccountActivity = false,
                    userAccountActivity = userAccountActivity
            )
        }
    }

    /**
     * Contents, including headers and footers, of activity list view (a RecyclerView).
     * Filtering options affect the contents, which come from [accountActivity].
     */
    private fun getActivities(
            activity: UserAccountActivityModel, selectedDateFilter: DateFilter,
            selectedFilterType: AccountActivityType
    ): List<AccountActivityItem> {
        val activityList = activity.details.filter { details ->
            val dateFilterMatches = selectedDateFilter.type?.let {
                details.matchesDateFilter(it)
            } == true
            details.matchesTypeFilter(selectedFilterType) && dateFilterMatches
        }.map { accountActivityDetails ->
            val isHotelStay = accountActivityDetails.type.code.equals(
                    AccountActivityDetails.ACTIVITY_TYPE_STAY,
                    true
            )
            val isAward = accountActivityDetails.type.code.equals(
                    AccountActivityDetails.ACTIVITY_TYPE_AWARDS,
                    ignoreCase = true
            )
            val title = getTitle(
                    accountActivityDetails,
                    accountActivityDetails.propertyId,
                    accountActivityDetails.description
            )
            val awardsOrNightsPointsDescription = if (accountActivityDetails.type.code.equals(
                        AccountActivityDetails.ACTIVITY_TYPE_AWARDS, ignoreCase = true
                )
            ) {
                getAwardsDescription(accountActivityDetails)
            } else {
                getNumberOfNightsAndPointsDescription(accountActivityDetails)
            }
            val awardDescription = getAwardActionsDescription(accountActivityDetails)
            val displayDate = getDisplayDate(accountActivityDetails)

            mapToAccountActivityItem(
                    accountActivityDetails,
                    title,
                    awardsOrNightsPointsDescription,
                    awardDescription,
                    displayDate,
                    isHotelStay,
                    isAward
            )
        }
        return activityList
    }

    fun processIntent(intent: AccountActivityIntent) {
        when (intent) {
            AccountActivityIntent.ShareClicked -> onClickShareButton()
            is AccountActivityIntent.TypeFilterSelected -> setSelectedTypeFilter(intent.type)
            is AccountActivityIntent.DateFilterSelected -> setSelectedDateFilter(intent.dateFilter)
            AccountActivityIntent.Refresh -> onRefresh()
            is AccountActivityIntent.StayAgainClicked -> onClickStayAgain(intent.propertyId)
            AccountActivityIntent.MissingStayOrBillHeaderClicked -> onMissingStayOrBillHeaderClick()
            AccountActivityIntent.MissingStayClicked -> onClickMissingStay()
            is AccountActivityIntent.ActivityClicked -> onClickShowDetails(intent.item)
            AccountActivityIntent.NavigateBack -> onClickNavigateBack()
        }
    }

    fun onMissingStayOrBillHeaderClick() {
        analytics.trackMissingStayOrBillClick()
        sendEvent(AccountActivityViewModelEvent.NavigateToMissingStayOrBillFragment)
    }

    fun onClickMissingStay() {
        currentState.missingStayRequestUrl?.let {
            sendEvent(AccountActivityViewModelEvent.OnMissingStayRequestClicked(it))
        }
    }

    fun onClickShowDetails(item: AccountActivityItem) {
        if (item.isHotelStay) {
            sendEvent(AccountActivityViewModelEvent.OnShowDetailsClicked(item))
        } else if (!item.typeCode.equals(AccountActivityDetails.ACTIVITY_TYPE_OTHER, true) &&
            !item.typeCode.equals(AccountActivityDetails.ACTIVITY_TYPE_TRANSFER, true)
        ) {
            sendEvent(AccountActivityViewModelEvent.OnShowCancelledStayDetailsClicked(item))
        }
    }

    fun onClickStayAgain(propertyId: String) {
        analytics.trackStayAgainClick()
        viewModelScope.launch {
            bookingRepository.clearBooking()
            sendEvent(AccountActivityViewModelEvent.OnStayAgainClicked(propertyId))
        }
    }

    fun onClickNavigateBack() {
        sendEvent(AccountActivityViewModelEvent.OnNavigateBack)
    }

    /**
     * Share User Rewards information
     */
    fun onClickShareButton() {
        sendEvent(AccountActivityViewModelEvent.OnShareClicked)
    }

    fun onRefresh() {
        updateState { copy(isLoadingAccountActivity = true, isLoadingRewards = true) }
        userRepository.rewards.forceUpdate()
        userRepository.accountActivity.forceUpdate()
    }

    fun setSelectedDateFilter(dateFilter: DateFilter) {
        val activities = currentState.userAccountActivity?.let {
            getActivities(
                    it, dateFilter, currentState.selectedFilterType
            )
        } ?: currentState.activityList
        updateState { copy(selectedDateFilter = dateFilter, activityList = activities) }
        analytics.trackOpenMonthlyDropDown(contentResolver.getString(dateFilter.labelResId))
    }

    fun setSelectedTypeFilter(type: AccountActivityType) {
        val activities = currentState.userAccountActivity?.let {
            getActivities(
                    it, currentState.selectedDateFilter, type
            )
        } ?: currentState.activityList
        updateState { copy(selectedFilterType = type, activityList = activities) }
        analytics.trackOpenTypeDropDown(contentResolver.getString(type.toStringRes()))
    }

    private fun mapToAccountActivityItem(
            accountActivityDetails: AccountActivityDetails,
            title: String,
            awardsOrNightsPointsDescription: String,
            awardDescription: String,
            displayDate: String,
            isHotelStay: Boolean,
            isAward: Boolean
    ) =
            AccountActivityItem(
                    date = activityDateFormat.format(accountActivityDetails.postDate),
                    postDate = monthDateYearFormatter.format(accountActivityDetails.postDate),
                    displayStartDate = displayDate,
                    startDate = apiDefaultFormatter.format(accountActivityDetails.startDate)
                            .orEmpty(),
                    endDate = apiDefaultFormatter.format(
                            accountActivityDetails.endDate
                                    ?: 0
                    )
                            .orEmpty(),
                    noOfNights = accountActivityDetails.startDate.calculateNumberOfNights(
                            accountActivityDetails.endDate,
                            0
                    ),
                    base = accountActivityDetails.activity?.let {
                        pointFormatter.format(
                                it.baseEarning
                        )
                    }.getOrDefault(),
                    bonus = accountActivityDetails.activity?.let {
                        "+${
                            pointFormatter.format(
                                    it.eliteEarning
                            )
                        }"
                    }.getOrDefault(),
                    typeCode = accountActivityDetails.type.code,
                    pointsEarned = accountActivityDetails.pointsEarned,
                    pointsFormat = if (accountActivityDetails.pointsEarned >= 0) {
                        R.string.FORMATTED_POINTS_EARNED
                    } else {
                        R.string.FORMATTED_POINTS_DEDUCTED
                    },
                    extraEarning = accountActivityDetails.activity?.extraEarning.getOrDefault(0),
                    title = title,
                    description = if (marshaCodeNameMap[accountActivityDetails.propertyId].getOrDefault()
                                .isNotEmpty() && !isHotelStay && !isAward
                    ) accountActivityDetails.description else null,
                    pointsValue = pointFormatter.format(abs(accountActivityDetails.pointsEarned)),
                    awardsOrNightsPointsDescription = awardsOrNightsPointsDescription,
                    typeDescription = getTypeDescription(accountActivityDetails),
                    propertyId = accountActivityDetails.propertyId.getOrDefault(),
                    isHotelStay = isHotelStay,
                    isCancelledStay = wasCancelled(accountActivityDetails),
                    canceledDate = getCanceledDateInformation(accountActivityDetails),
                    orderedDate = getOrderedDateInformation(accountActivityDetails),
                    isQualifyingItem = accountActivityDetails.activity?.isQualifyingActivity.getOrDefault(
                            false
                    ),
                    awardCount = accountActivityDetails.awardActivity?.count.getOrDefault(),
                    awardDescription = awardDescription
            )

    private fun getTypeDescription(accountActivityDetails: AccountActivityDetails): String {
        return if (wasCancelled(accountActivityDetails)) {
            contentResolver.getString(R.string.CANCELLED)
        } else {
            accountActivityDetails.type.description.getOrDefault()
        }
    }

    private fun wasCancelled(accountActivityDetails: AccountActivityDetails): Boolean {
        if ((accountActivityDetails.activity == null) ||
            (accountActivityDetails.activity.actions.count() < ACCOUNT_ACTIVITY_ACTION_COUNT)
        ) {
            return false
        }

        val orderedList = accountActivityDetails.activity.actions.filter { it.type.code == ORDERED }
        val canceledList =
                accountActivityDetails.activity.actions.filter { it.type.code == CANCELED }

        if (orderedList.count() == canceledList.count()) {
            val orderedTotalEarning = orderedList.firstOrNull()?.totalEarning.getOrDefault()
            val canceledTotalEarning = canceledList.firstOrNull()?.totalEarning.getOrDefault()

            return (orderedTotalEarning.plus(canceledTotalEarning) == 0)
        }
        return false
    }

    private suspend fun loadMarshaCodeMameMap(
            model: UserAccountActivityModel
    ): Map<String, String> {
        val marshaCodes = model.details.mapNotNull { it.propertyId }
        if (marshaCodes.isEmpty()) return emptyMap()

        // add logs to analyze APP-57873
        CrashReporter.leaveBreadcrumbMessageForPropertyList(
            this.javaClass.simpleName,
            "loadMarshaCodeMameMap>marshaCodes",
            marshaCodes
        )
        return propertyRepository.getPropertyInformation(marshaCodes)
                .observeProperties(marshaCodes.size)
                .filterTerminalValues().first().successValue()?.associate {
                    it.propertyCode to it.propertyName
                } ?: emptyMap()
    }

    private fun getCanceledDateInformation(
            accountActivityDetails: AccountActivityDetails
    ): String? {
        var canceledDate: String? = null
        accountActivityDetails.activity?.let { activity ->
            activity.actions.map {
                if (it.type.code == CANCELED) {
                    canceledDate = "" +
                            monthDateYearFormatter.format(it.actionDate) +
                            " " +
                            NumberFormat.getInstance(Locale.getDefault()).format(it.totalEarning)
                    if (it.totalEarning != 0 && accountActivityDetails.type.code.equals(
                                AccountActivityDetails.ACTIVITY_TYPE_BONUS, true
                        ).not()
                    ) {
                        canceledDate = it.type.description.plus(" ").plus(canceledDate)
                    }
                }
            }
        }
        return canceledDate
    }

    private fun getOrderedDateInformation(accountActivityDetails: AccountActivityDetails): String? {
        var orderedDate: String? = null
        accountActivityDetails.activity?.let { activity ->
            activity.actions.map {
                if (it.type.code == ORDERED) {
                    orderedDate = "" +
                            monthDateYearFormatter.format(it.actionDate) +
                            " " +
                            NumberFormat.getInstance(Locale.getDefault()).format(it.totalEarning)
                    if (it.totalEarning != 0 && accountActivityDetails.type.code.equals(
                                AccountActivityDetails.ACTIVITY_TYPE_BONUS, true
                        ).not()
                    ) {
                        orderedDate = it.type.description.plus(" ").plus(orderedDate)
                    }
                }
            }
        }
        return orderedDate
    }

    private fun checkForStatusBarColors(currentLevelType: String) {
        when (currentLevelType) {
            RewardLevelTypes.LevelType.BASIC_MRD_MEMBER,
            RewardLevelTypes.LevelType.BASIC_MGD_MEMBER -> {
                sendEvent(AccountActivityViewModelEvent.ChangeStatusBarIconColors)
            }
        }
    }

    /**
     * This function returns property name or account activity description based on the activity type code
     *
     * @param accountActivityDetails data model to check the type code
     * @param propertyId Property Id
     * @param description Account activity description
     */
    private fun getTitle(
            accountActivityDetails: AccountActivityDetails,
            propertyId: String?,
            description: String
    ): String {
        val userPropertyName = accountActivityDetails.type.code.equals(AccountActivityDetails.ACTIVITY_TYPE_STAY, true) ||
                accountActivityDetails.type.code.equals(AccountActivityDetails.ACTIVITY_TYPE_REWARD, true) ||
                accountActivityDetails.type.code.equals(AccountActivityDetails.ACTIVITY_TYPE_AWARDS, true)
        if (userPropertyName) {
            return marshaCodeNameMap[propertyId] ?: description
        }
        return description
    }

    /**
     * This function returns description for loyalty activity type
     *
     * @param accountActivityDetails data model to data from to form description string
     */
    private fun getNumberOfNightsAndPointsDescription(
            accountActivityDetails: AccountActivityDetails
    ): String {
        val points = pointFormatter.format(abs(accountActivityDetails.pointsEarned))
        val nights = accountActivityDetails.startDate.calculateNumberOfNights(
                accountActivityDetails.endDate,
                0
        )

        val pointsFormat = if (accountActivityDetails.pointsEarned >= 0) {
            R.string.FORMATTED_POINTS_EARNED
        } else {
            R.string.FORMATTED_POINTS_DEDUCTED
        }
        val pointsText = String.format(contentResolver.getString(pointsFormat, points))

        return contentResolver.getQuantityString(
                R.plurals.CAPITAL_NIGHTS_PLURAL, nights, nights
        ) + " • " + pointsText
    }

    /**
     * This function returns description for loyalty award activity type
     *
     * @param accountActivityDetails data model to take description from
     */
    private fun getAwardsDescription(accountActivityDetails: AccountActivityDetails): String {
        var awardDescription = ""
        accountActivityDetails.awardActivity?.let {
            awardDescription = it.awardType?.description.getOrDefault()
            if (it.awardActions.isNotEmpty()) {
                awardDescription = awardDescription.plus(" • ")
                        .plus(it.count)
                        .plus(" ")
                        .plus(it.awardActions.first().description)
            }
        }
        return awardDescription
    }

    /**
     * This function returns description for loyalty award activity actions type
     *
     * @param accountActivityDetails data model to take description from
     */
    private fun getAwardActionsDescription(accountActivityDetails: AccountActivityDetails) =
            if (accountActivityDetails.awardActivity?.awardActions?.isNotEmpty() == true) {
                accountActivityDetails.awardActivity.awardActions.first().description
            } else {
                ""
            }

    /**
     * This function returns display date for different activities
     *
     * @param accountActivityDetails data model to take date from
     */
    private fun getDisplayDate(accountActivityDetails: AccountActivityDetails) =
            if (accountActivityDetails.awardActivity?.awardActions?.isNotEmpty() == true) {
                monthDateYearFormatter.format(accountActivityDetails.postDate)
                        .orEmpty()
            } else {
                monthDateYearFormatter.format(accountActivityDetails.startDate)
                        .orEmpty()
            }

    enum class DateFilter(@StringRes val labelResId: Int, val type: AccountDateType?) {
        LAST_24_MONTHS(R.string.DATE_FILTER_LAST_24, AccountActivityDetails.DATE_TYPE_24_MONTHS),
        LAST_12_MONTHS(R.string.DATE_FILTER_LAST_12, AccountActivityDetails.DATE_TYPE_12_MONTHS),
        LAST_6_MONTHS(R.string.DATE_FILTER_LAST_6, AccountActivityDetails.DATE_TYPE_6_MONTHS),
        LAST_3_MONTHS(R.string.DATE_FILTER_LAST_3, AccountActivityDetails.DATE_TYPE_3_MONTHS),
        CURRENT_MONTH(
                R.string.DATE_FILTER_THIS_MONTH, AccountActivityDetails.DATE_TYPE_CURRENT_MONTH
        ),
        CURRENT_YEAR(R.string.DATE_FILTER_THIS_YEAR, AccountActivityDetails.DATE_TYPE_CURRENT_YEAR),
        MONTHLY_BALANCES(R.string.DATE_FILTER_MONTHLY_BALANCES, null)
    }
}

internal fun AccountActivityType.toStringRes(): Int {
    return when (this) {
        AccountActivityDetails.ACTIVITY_TYPE_REWARD -> R.string.DATE_FILTER_TYPE_REWARDS
        AccountActivityDetails.ACTIVITY_TYPE_STAY -> R.string.DATE_FILTER_TYPE_HOTEL_STAY
        AccountActivityDetails.ACTIVITY_TYPE_BONUS -> R.string.DATE_FILTER_TYPE_BONUS
        AccountActivityDetails.ACTIVITY_TYPE_AWARDS -> R.string.DATE_FILTER_TYPE_AWARDS
        AccountActivityDetails.ACTIVITY_TYPE_TRANSFER -> R.string.DATE_FILTER_TYPE_TRANSFER
        AccountActivityDetails.ACTIVITY_TYPE_BADGE -> R.string.DATE_FILTER_TYPE_BADGE
        AccountActivityDetails.ACTIVITY_TYPE_OTHER -> R.string.DATE_FILTER_TYPE_OTHER
        AccountActivityDetails.ACTIVITY_TYPE_ADDITIONS -> R.string.DATE_FILTER_TYPE_ALL_ADDITIONS
        AccountActivityDetails.ACTIVITY_TYPE_DEDUCTIONS -> R.string.DATE_FILTER_TYPE_ALL_DEDUCTIONS
        AccountActivityDetails.ACTIVITY_TYPE_QUALIFYING -> R.string.DATE_FILTER_TYPE_QUALIFYING
        else -> R.string.DATE_FILTER_TYPE_ALL
    }
}
