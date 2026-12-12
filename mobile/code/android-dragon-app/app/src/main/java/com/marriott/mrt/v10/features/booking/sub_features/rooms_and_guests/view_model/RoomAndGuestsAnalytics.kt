package com.marriott.mrt.v10.features.booking.sub_features.rooms_and_guests.view_model

import com.marriott.mrt.v10.core.analytics.AnalyticsEvent
import com.marriott.mrt.v10.core.analytics.BaseAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalyticsConstants.Common.Value.LINK_DESCRIPTION_APPLY
import com.marriott.mrt.v10.core.analytics.MarriottAnalyticsConstants.Common.Value.LOC_FOOTER
import javax.inject.Inject

class RoomsAndGuestsAnalytics @Inject constructor(marriottAnalytics: MarriottAnalytics) :
    BaseAnalytics(marriottAnalytics) {

    override fun pageName(): String = "Booking Path|Search Options| Room and Guest Selection"


    fun trackCancelButtonClick() {
        marriottAnalytics.trackAction(AnalyticsEvent.ActionCommonClick(pageName = pageName()))
    }

    fun trackApplyButtonClick() {
        marriottAnalytics.trackAction(
                AnalyticsEvent.ActionCommonClick(
                        pageName = pageName(),
                        loc = LOC_FOOTER,
                        linkDescription = LINK_DESCRIPTION_APPLY,
                        action = ACTION_ROOM_GUESTS_BUTTON_CLICK
                )
        )
    }


    companion object TrackingConstants {
        const val ACTION_ROOM_GUESTS_BUTTON_CLICK = "RoomAndGuestsButtonClick"
    }
}
