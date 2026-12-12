package com.marriott.mrt.v10.features.trips.sub_features.service_options.view_model

import java.util.Calendar

sealed class ServiceOptionsEvents {
    object NavigateBack : ServiceOptionsEvents()
    object DisplayNoSelectionInfoMessage : ServiceOptionsEvents()
    object DisplayValetNumberMissingInfoMessage : ServiceOptionsEvents()
    object DisplayWakeUpCallMissingInfoMessage : ServiceOptionsEvents()
    object DisplayServiceRequestSubmissionSuccessMessage : ServiceOptionsEvents()
    object DisplayServiceRequestSubmissionViaChatSuccessMessage : ServiceOptionsEvents()
    data class DisplayServiceRequestSubmissionErrorMessage(val phoneNumber: String) : ServiceOptionsEvents()
    data class NavigateToWakeUpCallTimeDialog(
            val title: String,
            val startDate: Calendar,
            val minTime: Calendar,
            val maxTime: Calendar,
            val default: Calendar?,
            val showSingleDatePicker: Boolean
    ) : ServiceOptionsEvents()
}
