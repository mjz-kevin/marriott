package com.marriott.mrt.v10.features.booking.sub_features.room_preferences.view_model

import com.marriott.mrt.v10.core.analytics.AnalyticsEvent
import com.marriott.mrt.v10.core.analytics.BaseAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalyticsConstants.Common.Key.DYNAMIC_CONTENT
import com.marriott.mrt.v10.core.analytics.MarriottAnalyticsConstants.Common.Value.VAL_1
import com.marriott.mrt.v10.core.analytics.MarriottAnalyticsConstants.MHR
import com.marriott.mrt.v10.model.property.HousekeepingType
import javax.inject.Inject

class RoomPreferencesAnalytics @Inject constructor(
        marriottAnalytics: MarriottAnalytics
) : BaseAnalytics(marriottAnalytics) {

    companion object {
        // Housekeeping
        private const val DYNAMIC_HOUSEKEEPING_PLAN_A_CONTENT = "housekeeping_A,type=book,msg=housekeeping plan a,tag="
        private const val DYNAMIC_HOUSEKEEPING_PLAN_B_CONTENT = "housekeeping_A,type=book,msg=housekeeping plan b,tag="
        private const val DYNAMIC_HOUSEKEEPING_7_DAY_CONTENT = "7-day service,type=book,msg=service will be provided on the 7th,tag="

        const val NUM_DAYS_SEVEN = 7
    }

    override fun pageName(): String = "Booking Path|Review Reservation|Room Preference"

    fun trackHousekeeping(housekeepingType: HousekeepingType, numberOfStayNights: Int) {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(pageName(), "housekeepingImpression").apply {
                    contextData[DYNAMIC_CONTENT] = when {
                        housekeepingType.isPlanA() -> DYNAMIC_HOUSEKEEPING_PLAN_A_CONTENT
                        housekeepingType.isPlanB() -> DYNAMIC_HOUSEKEEPING_PLAN_B_CONTENT
                        else -> ""
                    }
                    contextData[MHR + "mboxMsgImpression"] = VAL_1
                }
        )

        if (housekeepingType.isPlanA() && numberOfStayNights >= NUM_DAYS_SEVEN) {
            marriottAnalytics.trackAction(
                    AnalyticsEvent.Action(pageName(), "housekeepingImpression").apply {
                        contextData[DYNAMIC_CONTENT] = DYNAMIC_HOUSEKEEPING_7_DAY_CONTENT
                        contextData[MHR + "mboxMsgImpression"] = VAL_1
                    }
            )
        }
    }
}
