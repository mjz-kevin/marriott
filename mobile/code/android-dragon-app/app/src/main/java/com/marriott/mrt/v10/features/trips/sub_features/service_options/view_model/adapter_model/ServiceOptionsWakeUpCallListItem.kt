package com.marriott.mrt.v10.features.trips.sub_features.service_options.view_model.adapter_model

import com.marriott.components.generic_adapter.GenericItemActionCallback
import java.util.Date

/**
 * ServiceOptionsWakeUpCallListItem is a UI Component for used for showing the WakeUp call time
 *
 */
data class ServiceOptionsWakeUpCallListItem(
        val hintText: String?,
        val wakeUpCallTime: String? = null,
        var wakeUpCallDateTimeForAPI: Date,
        val subCategoryText: String,
        val actions: ServiceOptionsWakeUpCallActions
) : ServiceOptionsItem {
    fun getItemActionCallback() = actions
}

interface ServiceOptionsWakeUpCallActions : GenericItemActionCallback {
    fun onWakeUpCallClicked()
}
