package com.marriott.mrt.v10.features.loyalty.sub_features.account_activity.view_model

import com.marriott.mrt.v10.core.persistence.models.user.AccountActivityType
import com.marriott.mrt.v10.features.loyalty.sub_features.account_activity.adapter_models.AccountActivityItem

sealed class AccountActivityIntent {
    data object ShareClicked : AccountActivityIntent()
    data class TypeFilterSelected(val type: AccountActivityType) : AccountActivityIntent()
    data class DateFilterSelected(val dateFilter: AccountActivityViewModel.DateFilter) : AccountActivityIntent()
    data object Refresh : AccountActivityIntent()
    data class StayAgainClicked(val propertyId: String) : AccountActivityIntent()
    data object MissingStayOrBillHeaderClicked : AccountActivityIntent()
    data object MissingStayClicked : AccountActivityIntent()
    data class ActivityClicked(val item: AccountActivityItem) : AccountActivityIntent()
    data object NavigateBack : AccountActivityIntent()
}
