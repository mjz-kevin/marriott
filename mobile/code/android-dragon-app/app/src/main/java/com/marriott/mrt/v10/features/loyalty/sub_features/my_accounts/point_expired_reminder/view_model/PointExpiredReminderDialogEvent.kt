package com.marriott.mrt.v10.features.loyalty.sub_features.my_accounts.point_expired_reminder.view_model

/**
 * To handle the events related to between PointExpiredReminderDialogFragment and PointExpiredReminderDialogViewModel
 */
sealed class PointExpiredReminderDialogEvent {
    object DismissDialog : PointExpiredReminderDialogEvent()
    data class NavigatorToBookingPage(
        val isMGPLocationSearchRedesignEnabled: Boolean
    ) : PointExpiredReminderDialogEvent()
}
