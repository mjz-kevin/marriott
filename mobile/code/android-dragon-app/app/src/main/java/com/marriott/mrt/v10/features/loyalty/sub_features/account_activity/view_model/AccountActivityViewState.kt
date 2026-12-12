package com.marriott.mrt.v10.features.loyalty.sub_features.account_activity.view_model

import com.marriott.mrt.v10.core.persistence.models.user.AccountActivityDetails
import com.marriott.mrt.v10.core.persistence.models.user.AccountActivityType
import com.marriott.mrt.v10.core.persistence.models.user.UserAccountActivityModel
import com.marriott.mrt.v10.features.loyalty.sub_features.account_activity.adapter_models.AccountActivityItem
import com.marriott.mrt.v10.features.loyalty.sub_features.account_activity.adapter_models.AccountActivityMonthlyBalanceItem

data class AccountActivityViewState(
        val isLoadingRewards: Boolean = true,
        val isLoadingAccountActivity: Boolean = true,
        val totalPoints: String? = null,
        val nightsThisYear: String? = null,
        val dateFilterTypes: List<AccountActivityViewModel.DateFilter> = emptyList(),
        val selectedDateFilter: AccountActivityViewModel.DateFilter = AccountActivityViewModel.DateFilter.LAST_12_MONTHS,
        val selectedFilterType: AccountActivityType = AccountActivityDetails.ACTIVITY_TYPE_ALL,
        val currentLevelType: String? = null,
        val activityList: List<AccountActivityItem> = emptyList(),
        val monthlyBalanceList: List<AccountActivityMonthlyBalanceItem> = emptyList(),
        val isContextMenuFlagEnabled: Boolean = false,
        val marshaCodeNameMap: Map<String, String> = emptyMap(),
        val missingStayRequestUrl: String? = null,
        val userAccountActivity: UserAccountActivityModel? = null
) {
    val isLoading: Boolean
        get() = isLoadingAccountActivity || isLoadingRewards
}
