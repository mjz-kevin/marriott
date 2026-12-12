package com.marriott.mrt.v10.features.loyalty.sub_features.account_activity.missing_stay_bill.viewmodel

sealed interface AccountActivityMissingStayBillIntent {
    data object OnCloseClicked : AccountActivityMissingStayBillIntent
    data object OnMissingStayRequestFormClicked : AccountActivityMissingStayBillIntent
    data object OnContactUsClicked : AccountActivityMissingStayBillIntent
}
