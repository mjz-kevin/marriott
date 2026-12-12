package com.marriott.mrt.v10.features.trips.sub_features.service_options.view_model

import androidx.annotation.StringRes
import com.marriott.mrt.R
import com.marriott.mrt.v10.features.trips.sub_features.service_options.view_model.adapter_model.ServiceOptionsItem

data class ServiceOptionsState(
        var pageTitle: String = "",
        val selectionCount: Int = 0,
        val serviceOptionItems: List<ServiceOptionsItem> = emptyList(),
        @StringRes
        val submitRequestButtonTextResourceId: Int = R.string.STAY_SERVICES_SUBMIT_BUTTON_TITLE,
        @StringRes
        val loadingButtonTextResourceId: Int = R.string.STAY_SERVICES_SUBMIT_LOADING_TITLE,
        val isRequestAdditional: Boolean = false,
        val isSubmitButtonLoading: Boolean = false
)
