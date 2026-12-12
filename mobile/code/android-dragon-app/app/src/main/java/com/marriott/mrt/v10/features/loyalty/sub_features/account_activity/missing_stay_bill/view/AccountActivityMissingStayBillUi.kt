package com.marriott.mrt.v10.features.loyalty.sub_features.account_activity.missing_stay_bill.view

import androidx.compose.runtime.Composable
import com.marriott.mrt.bonvoy_components.core.BaseComposeUI
import com.marriott.mrt.v10.features.loyalty.sub_features.account_activity.missing_stay_bill.viewmodel.AccountActivityMissingStayBillIntent

internal object AccountActivityMissingStayBillUi :
    BaseComposeUI<Unit, AccountActivityMissingStayBillIntent>() {

    @Composable
    override fun BuildUI(
        state: Unit,
        processIntent: (AccountActivityMissingStayBillIntent) -> Unit,
    ) {
        AccountActivityMissingStayBillViewContent(
            onCloseClicked = {
                processIntent(AccountActivityMissingStayBillIntent.OnCloseClicked)
            },
            onMissingStayRequestFormClicked = {
                processIntent(AccountActivityMissingStayBillIntent.OnMissingStayRequestFormClicked)
            },
            onContactUsClicked = {
                processIntent(AccountActivityMissingStayBillIntent.OnContactUsClicked)
            },
        )
    }
}
