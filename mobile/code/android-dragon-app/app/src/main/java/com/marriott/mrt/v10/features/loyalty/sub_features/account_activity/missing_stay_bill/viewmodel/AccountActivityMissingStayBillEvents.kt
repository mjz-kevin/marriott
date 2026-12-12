package com.marriott.mrt.v10.features.loyalty.sub_features.account_activity.missing_stay_bill.viewmodel

sealed class AccountActivityMissingStayBillEvents {
    data class NavigateToWebView(val url: String) : AccountActivityMissingStayBillEvents()
    data object NavigateBack : AccountActivityMissingStayBillEvents()
}
