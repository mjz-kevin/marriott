package com.marriott.mrt.v10.features.loyalty.sub_features.account_activity.view_model

import com.marriott.mrt.v10.features.loyalty.sub_features.account_activity.adapter_models.AccountActivityItem

sealed class AccountActivityViewModelEvent {
    data class OnShowDetailsClicked(val item: AccountActivityItem) : AccountActivityViewModelEvent()
    data class OnShowCancelledStayDetailsClicked(val item: AccountActivityItem) :
        AccountActivityViewModelEvent()
    data class OnStayAgainClicked(val propertyId: String) : AccountActivityViewModelEvent()
    data object ChangeStatusBarIconColors : AccountActivityViewModelEvent()
    data object OnNavigateBack : AccountActivityViewModelEvent()
    data object OnShareClicked : AccountActivityViewModelEvent()
    data object NavigateToMissingStayOrBillFragment : AccountActivityViewModelEvent()
    data class OnMissingStayRequestClicked(val url: String) : AccountActivityViewModelEvent()
}
