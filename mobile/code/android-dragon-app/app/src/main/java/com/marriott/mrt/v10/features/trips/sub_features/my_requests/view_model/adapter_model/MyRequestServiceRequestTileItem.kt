package com.marriott.mrt.v10.features.trips.sub_features.my_requests.view_model.adapter_model

import androidx.annotation.DrawableRes
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.marriott.mrt.v10.features.trips.common.adapter_model.ServiceRequestItem

/**
 * Tile used on the My Requests screen which has the details of submitted service requests.
 *
 * @param title
 * @param requestedDateTime date and time when service was requested
 * @param brandCodeForIcon  used to tint icon
 * @param wakeUpCallDateTime date and time of the Wake-Up Call requested
 */
data class MyRequestServiceRequestTileItem(
        val title: String,
        @DrawableRes val iconResourceId: Int? = null,
        val brandCodeForIcon: String?,
        val requestedDateTime: String,
        val wakeUpCallDateTime: String? = null
) : ServiceRequestItem {

    private val _showDivider = MutableLiveData(true)
    val showDividerLD: LiveData<Boolean> = _showDivider

    fun setShowDivider(isVisible: Boolean) {
        _showDivider.value = isVisible
    }
}