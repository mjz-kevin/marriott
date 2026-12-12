package com.marriott.mrt.v10.features.loyalty.sub_features.settings.payment_information.add_edit.view_model

import com.marriott.mrt.v10.core.analytics.AnalyticsEvent
import com.marriott.mrt.v10.core.analytics.BaseAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalyticsConstants
import javax.inject.Inject

class LoyaltyAddEditPaymentInfoAnalytics @Inject constructor(marriottAnalytics: MarriottAnalytics) :
        BaseAnalytics(marriottAnalytics) {

    override fun pageName(): String? = null

    fun trackPageName(isAddCard: Boolean) {
        marriottAnalytics.trackState(
                AnalyticsEvent.State(if (isAddCard) "Settings|Add Credit Card" else "Edit Credit Card")
        )
    }

    fun trackAddCardDoneClick() {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action("Settings|Add Credit Card", "Add Credit Card").apply {
                    contextData[MarriottAnalyticsConstants.MHR + "addCreditCard"] = MarriottAnalyticsConstants.Common.Value.VAL_1
                }
        )
    }

    fun trackRemoveCardClick() {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action("Edit Credit Card", "Remove Credit Card").apply {
                    contextData[MarriottAnalyticsConstants.MHR + "removeCreditCard"] = MarriottAnalyticsConstants.Common.Value.VAL_1
                }
        )
    }

}
