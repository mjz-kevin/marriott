package com.marriott.mrt.v10.features.booking.sub_features.calendar.search.view_model

import com.marriott.mrt.v10.core.analytics.AnalyticsEvent
import com.marriott.mrt.v10.core.analytics.BaseAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalyticsConstants
import com.marriott.mrt.v10.core.analytics.MarriottAnalyticsConstants.MHR
import javax.inject.Inject
import kotlin.apply

class BookingCalendarAnalytics @Inject constructor(marriottAnalytics: MarriottAnalytics) :
    BaseAnalytics(marriottAnalytics) {
    companion object {
        private const val DIALOG_CALENDAR_CANCEL_ACTION = "CancelClick"
        private const val DIALOG_CALENDAR_CANCEL_LOC = "Header"
        private const val DIALOG_CALENDAR_CANCEL_LINK_DESCRIPTION = "Cancel"

        private const val DIALOG_CALENDAR_APPLY_ACTION = "ApplyDatesButtonClick"
        private const val DIALOG_CALENDAR_APPLY_LOC = "Footer"
        private const val DIALOG_CALENDAR_APPLY_LINK_DESCRIPTION = "Apply"
        private const val DIALOG_CALENDAR_APPLY_PARAMETER_FLEX_DATES = "flexibleDatesCheckbox"

    }

    override fun pageName(): String = "Booking Path|Search Calendar"
    override fun allowBatching(): Boolean = true


    fun trackCancelClick() {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(pageName(), DIALOG_CALENDAR_CANCEL_ACTION).apply {
                    uri(DIALOG_CALENDAR_CANCEL_LOC, DIALOG_CALENDAR_CANCEL_LINK_DESCRIPTION)
                }
        )
    }

    fun trackApplyClick(flexDatesChecked: Boolean) {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(pageName(), DIALOG_CALENDAR_APPLY_ACTION).apply {
                    uri(DIALOG_CALENDAR_APPLY_LOC, DIALOG_CALENDAR_APPLY_LINK_DESCRIPTION)
                    contextData[MHR + DIALOG_CALENDAR_APPLY_PARAMETER_FLEX_DATES] =
                            if (flexDatesChecked) MarriottAnalyticsConstants.Common.Value.TRUE_STRING else MarriottAnalyticsConstants.Common.Value.FALSE_STRING
                }
        )
    }
}
