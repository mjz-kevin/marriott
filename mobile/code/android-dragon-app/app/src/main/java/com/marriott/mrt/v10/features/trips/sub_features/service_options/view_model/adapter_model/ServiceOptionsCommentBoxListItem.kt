package com.marriott.mrt.v10.features.trips.sub_features.service_options.view_model.adapter_model

import androidx.lifecycle.MutableLiveData

/**
 * CommentBoxListItem is a UI Component for entering the comments. The hint text is different for
 * Valet Number edit box
 *
 * @param isValetServiceRequestCategory whether the Service Requests category type is Valet
 */
class ServiceOptionsCommentBoxListItem(
        val isValetServiceRequestCategory: Boolean = false
) : ServiceOptionsItem {
    val commentBoxText = MutableLiveData<String>().apply {
        value = ""
    }
}
