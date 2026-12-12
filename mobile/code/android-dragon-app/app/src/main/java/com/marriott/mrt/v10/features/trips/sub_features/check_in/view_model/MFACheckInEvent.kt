package com.marriott.mrt.v10.features.trips.sub_features.check_in.view_model

sealed interface MFACheckInEvent {
    object Cancelled : MFACheckInEvent
    object Skipped : MFACheckInEvent
    object Complete : MFACheckInEvent
}
